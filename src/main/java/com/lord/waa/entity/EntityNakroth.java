package com.lord.waa.entity;

import com.lord.waa.network.Net;
import com.lord.waa.registry.ModItems;
import java.lang.reflect.Field;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackRanged;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityFlyHelper;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public class EntityNakroth extends EntityMob implements IRangedAttackMob {
 public static final float DAMAGE_MULTIPLIER = 30_000_000.0F;
 private static final double BLADE_MAX_DAMAGE = 5_000_000_000_000.0D;
 private static final double LIGHTNING_RADIUS = 10.0D;
 private static final float BOLT_DAMAGE = 20.0F;
 public static final double ORBIT_RADIUS = 1.35D;
 public static final int POWERFUL_ORBIT_BLADES = 9;
 private final BossInfoServer bossInfo;
 private Entity meleeAttacker;
 private long meleeTime;
 private boolean damaging;
 private boolean loading;
 private boolean replaced;
 private float trustedHealth;

 public EntityNakroth(World world) {
  super(world);
  this.setSize(isPowerful() ? 0.84F : 0.6F, isPowerful() ? 2.52F : 1.8F);
  this.bossInfo = new BossInfoServer(
      new TextComponentTranslation("entity.waa." + (isPowerful() ? "nakroth_powerful" : "nakroth") + ".name"),
      isPowerful() ? BossInfo.Color.PURPLE : BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10);
  this.experienceValue = 0;
  this.isImmuneToFire = true;
  this.moveHelper = new EntityFlyHelper(this);
  this.setNoGravity(true);
  this.enablePersistence();
  this.setHealth(this.getMaxHealth());
  if (ModItems.get("nakroth_blade") != null) {
   this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(ModItems.get("nakroth_blade")));
   this.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, new ItemStack(ModItems.get("nakroth_blade")));
  }
  this.setDropChance(EntityEquipmentSlot.MAINHAND, 0.0F);
  this.setDropChance(EntityEquipmentSlot.OFFHAND, 0.0F);
 }

 public boolean isPowerful() { return false; }

 @Override
 protected PathNavigate createNavigator(World world) { return new PathNavigateFlying(this, world); }

 @Override
 protected void initEntityAI() {
  this.tasks.addTask(1, new EntityAILeapAtTarget(this, 0.8F));
  this.tasks.addTask(2, new EntityAIAttackRanged(this, 1.25D, 20, 24.0F));
 }

 @Override
 protected void applyEntityAttributes() {
  super.applyEntityAttributes();
  double health = isPowerful() ? 5_000_000_000_000_000.0D : 100_000_000_000_000.0D;
  expandHealthLimit();
  this.getAttributeMap().registerAttribute(SharedMonsterAttributes.FLYING_SPEED);
  this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(health);
  this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(20.0D);
  this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(isPowerful() ? 100.0D : 40.0D);
  this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.35D);
  this.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).setBaseValue(0.6D);
  this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64.0D);
  this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
 }

 private static void expandHealthLimit() {
  try {
   Field maximum = ObfuscationReflectionHelper.findField(RangedAttribute.class, "field_111118_b");
   RangedAttribute attribute = (RangedAttribute) SharedMonsterAttributes.MAX_HEALTH;
   if (maximum.getDouble(attribute) < 5_000_000_000_000_000.0D) maximum.setDouble(attribute, 5_000_000_000_000_000.0D);
  } catch (ReflectiveOperationException ex) {
   throw new IllegalStateException("Cannot extend Nakroth health attribute cap", ex);
  }
 }


 @Override
 public boolean hitByEntity(Entity attacker) {
  if (attacker instanceof EntityPlayer) {
   meleeAttacker = attacker;
   meleeTime = this.world.getTotalWorldTime();
  }
  return false;
 }

 @Override
 public boolean attackEntityFrom(DamageSource source, float amount) {
  if (this.world.isRemote) return super.attackEntityFrom(source, amount);
  boolean melee = meleeAttacker != null && source.getImmediateSource() == meleeAttacker
      && "player".equals(source.getDamageType()) && meleeTime == this.world.getTotalWorldTime();
  if (!melee) return false;
  meleeAttacker = null;
  return super.attackEntityFrom(source, Float.isNaN(amount) ? this.getMaxHealth() : amount);
 }

 @Override
 protected void damageEntity(DamageSource source, float amount) {
  damaging = true;
  try {
   super.damageEntity(source, amount);
  } finally {
   damaging = false;
  }
 }

 @Override
 public void setHealth(float health) {
  if (!this.world.isRemote && !loading) {
   if (Float.isNaN(health)) return;
   if (health < this.getHealth() && !damaging) return;
  }
  super.setHealth(health);
  if (!this.world.isRemote) trustedHealth = this.getHealth();
 }

 @Override
 public void readEntityFromNBT(NBTTagCompound compound) {
  loading = true;
  try {
   super.readEntityFromNBT(compound);
  } finally {
   loading = false;
  }
 }

 @Override
 public void setDead() {
  if (this.world.isRemote || replaced || isDefeated()) super.setDead();
 }

 @Override public void onKillCommand() {}
 @Override public Entity changeDimension(int dimension) { return this; }
 @Override public Entity changeDimension(int dimension, ITeleporter teleporter) { return this; }

 public boolean isDefeated() { return trustedHealth <= 0.0F; }

 void discard() {
  replaced = true;
  bossInfo.setVisible(false);
 }

 void restoreHealth(float health) {
  trustedHealth = health;
  super.setHealth(health);
 }

 float trustedHealth() { return trustedHealth; }

 @Override
 public void onAddedToWorld() {
  super.onAddedToWorld();
  if (!this.world.isRemote) NakrothGuard.track(this);
 }

 @Override public boolean isPotionApplicable(PotionEffect effect) { return false; }
 @Override public void setNoGravity(boolean noGravity) { super.setNoGravity(true); }

 @Override
 public void attackEntityWithRangedAttack(EntityLivingBase target, float distanceFactor) {
  if (!isValidPrey(target)) return;
  int shots = isPowerful() ? 3 : 1;
  for (int i = 0; i < shots; i++) {
   EntityNakrothArrow arrow = new EntityNakrothArrow(this.world, this, isPowerful());
   double x = target.posX - this.posX;
   double z = target.posZ - this.posZ;
   double y = target.posY + target.getEyeHeight() - 1.1D - arrow.posY;
   arrow.shoot(x, y + Math.sqrt(x * x + z * z) * 0.2D, z, 1.6F, i == 0 ? 1.0F : 8.0F);
   this.world.spawnEntity(arrow);
  }
  this.playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1.0F, 0.6F);
 }

 @Override
 public void setSwingingArms(boolean swinging) {}

 @Override
 public void onLivingUpdate() {
  super.onLivingUpdate();
  if (this.world.isRemote) return;
  bossInfo.setPercent(Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
  if (this.getHealth() < trustedHealth) super.setHealth(trustedHealth);
  if (!this.isEntityAlive()) return;
  updateTarget();
  bladeEffects();
  EntityLivingBase target = this.getAttackTarget();
  if (target == null || !target.isEntityAlive()) return;
  if (this.ticksExisted % (isPowerful() ? 60 : 100) == 0 || this.getDistanceSq(target) > 256.0D) {
   if (this.ticksExisted % 10 == 0) teleportNear(target);
  }
  if (this.ticksExisted % 10 == 0 && this.getDistanceSq(target) < 9.0D) this.attackEntityAsMob(target);
  if (isPowerful() && this.ticksExisted % 100 == 0 && this.canEntityBeSeen(target)) {
   this.world.addWeatherEffect(new net.minecraft.entity.effect.EntityLightningBolt(
       this.world, target.posX, target.posY, target.posZ, true));
   strike(target, 60.0F * DAMAGE_MULTIPLIER);
  }
  if (this.ticksExisted % 20 == 0) this.heal(isPowerful() ? 500.0F : 100.0F);
 }

 private boolean strike(EntityLivingBase target, float amount) {
  target.hurtResistantTime = 0;
  return target.attackEntityFrom(DamageSource.causeMobDamage(this).setDamageBypassesArmor(), amount);
 }

 private float bladeDamage() {
  float random = (float) (1.0D + this.rand.nextDouble() * (BLADE_MAX_DAMAGE - 1.0D));
  float base = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
  return Math.max(random, base * DAMAGE_MULTIPLIER);
 }

 @Override
 public boolean attackEntityAsMob(Entity target) {
  return target instanceof EntityLivingBase && strike((EntityLivingBase) target, bladeDamage());
 }

 private void bladeEffects() {
  if (this.ticksExisted % 10 != 0) return;
  double orbit = ORBIT_RADIUS * (isPowerful() ? 1.4D : 1.0D) + 0.65D;
  boolean lightning = this.ticksExisted % 20 == 0;
  for (EntityPlayer player : new java.util.ArrayList<EntityPlayer>(this.world.playerEntities)) {
   if (!isValidPrey(player)) continue;
   double distance = this.getDistanceSq(player);
   if (isPowerful() && distance <= orbit * orbit) strike(player, bladeDamage());
   if (!lightning || distance > LIGHTNING_RADIUS * LIGHTNING_RADIUS || !this.canEntityBeSeen(player)) continue;
   Net.CHANNEL.sendToAllAround(
       new Net.RedLightningMessage(this.posX, this.posY + this.height * 0.65D, this.posZ,
           player.posX, player.posY + player.height * 0.65D, player.posZ, this.rand.nextLong(), isPowerful()),
       new NetworkRegistry.TargetPoint(this.world.provider.getDimension(), this.posX, this.posY, this.posZ, 64.0D));
   this.playSound(SoundEvents.ENTITY_LIGHTNING_THUNDER, 0.65F, 1.55F);
   strike(player, BOLT_DAMAGE * DAMAGE_MULTIPLIER);
  }
 }

 @Override
 protected void onDeathUpdate() {
  if (!this.world.isRemote) {
   if (!isDefeated()) {
    super.setHealth(trustedHealth);
    this.deathTime = 0;
    return;
   }
   bossInfo.setVisible(false);
  }
  super.onDeathUpdate();
 }

 @Override protected boolean canDropLoot() { return false; }
 @Override protected void dropEquipment(boolean recentlyHit, int looting) {}

 private boolean isValidPrey(EntityLivingBase target) {
  if (!(target instanceof EntityPlayer) || !target.isEntityAlive() || target.world != this.world) return false;
  EntityPlayer player = (EntityPlayer) target;
  return !player.isCreative() && !player.isSpectator() && !NakrothGuard.hasGrace(player) && this.getDistanceSq(player) <= 128.0D * 128.0D;
 }

 private void updateTarget() {
  if (isValidPrey(this.getAttackTarget()) && this.ticksExisted % 20 != 0) return;
  EntityPlayer nearest = null;
  for (EntityPlayer player : this.world.playerEntities) {
   if (isValidPrey(player) && (nearest == null || this.getDistanceSq(player) < this.getDistanceSq(nearest))) nearest = player;
  }
  this.setAttackTarget(nearest);
  if (nearest == null) {
   this.getNavigator().clearPath();
   this.motionX = this.motionY = this.motionZ = 0.0D;
  }
 }

 private void teleportNear(EntityLivingBase target) {
  for (int attempt = 0; attempt < 16; attempt++) {
   double angle = this.rand.nextDouble() * Math.PI * 2.0D;
   double radius = 3.0D + this.rand.nextDouble() * 4.0D;
   double x = target.posX + Math.cos(angle) * radius;
   double y = target.posY + this.rand.nextInt(4);
   double z = target.posZ + Math.sin(angle) * radius;
   if (!this.world.getCollisionBoxes(this, this.getEntityBoundingBox().offset(x - this.posX, y - this.posY, z - this.posZ)).isEmpty()) continue;
   teleportEffects();
   this.setPositionAndUpdate(x, y, z);
   this.getNavigator().clearPath();
   teleportEffects();
   return;
  }
 }

 private void teleportEffects() {
  ((WorldServer) this.world).spawnParticle(EnumParticleTypes.PORTAL, this.posX, this.posY + this.height * 0.5D, this.posZ,
      60, 0.5D, 1.0D, 0.5D, 0.2D);
  this.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
 }

 @Override
 protected void collideWithEntity(Entity other) {
  if (!(other instanceof EntityPlayer) || !NakrothGuard.hasGrace((EntityPlayer) other)) super.collideWithEntity(other);
 }

 @Override
 public void applyEntityCollision(Entity other) {
  if (!(other instanceof EntityPlayer) || !NakrothGuard.hasGrace((EntityPlayer) other)) super.applyEntityCollision(other);
 }

 @Override public void fall(float distance, float damageMultiplier) {}
 @Override protected boolean canDespawn() { return false; }
 @Override public boolean isNonBoss() { return false; }

 @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_ENDERDRAGON_AMBIENT; }
 @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_WITHER_HURT; }
 @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WITHER_DEATH; }

 @Override
 public void addTrackingPlayer(EntityPlayerMP player) {
  super.addTrackingPlayer(player);
  bossInfo.addPlayer(player);
 }

 @Override
 public void removeTrackingPlayer(EntityPlayerMP player) {
  super.removeTrackingPlayer(player);
  bossInfo.removePlayer(player);
 }
}
