package com.lord.waa.entity;

import com.lord.waa.network.Net;
import com.lord.waa.registry.ModDamageTypes;
import com.lord.waa.registry.ModEntities;
import com.lord.waa.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.network.PacketDistributor;

public final class EntityNakroth extends Monster implements RangedAttackMob {
 public static final float DAMAGE_MULTIPLIER = 30_000_000.0F;
 public static final double REAL_MAX_HEALTH = 1024.0D;
 private static final double NORMAL_HEALTH = 100_000_000_000_000.0D;
 private static final double POWERFUL_HEALTH = 5_000_000_000_000_000.0D;
 private static final double BLADE_MAX_DAMAGE = 5_000_000_000_000.0D;
 private static final double LIGHTNING_RADIUS = 10.0D;
 private static final float BOLT_DAMAGE = 20.0F;
 public static final double ORBIT_RADIUS = 1.35D;
 public static final int POWERFUL_ORBIT_BLADES = 9;

 private final ServerBossEvent bossInfo;
 private Entity meleeAttacker;
 private long meleeTime;
 private boolean damaging;
 private boolean loading;
 private boolean replaced;
 private float trustedHealth;

 public EntityNakroth(EntityType<? extends EntityNakroth> type, Level level) {
  super(type, level);
  this.bossInfo = new ServerBossEvent(
      Component.translatable(isPowerful() ? "entity.waa.nakroth_powerful" : "entity.waa.nakroth"),
      isPowerful() ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
  this.xpReward = 0;
  this.moveControl = new FlyingMoveControl(this, 10, true);
  this.setPersistenceRequired();
  this.setHealth(this.getMaxHealth());
  ItemStack blade = new ItemStack(ModItems.get("nakroth_blade"));
  this.setItemSlot(EquipmentSlot.MAINHAND, blade.copy());
  this.setItemSlot(EquipmentSlot.OFFHAND, blade.copy());
  this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
  this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
 }

 public boolean isPowerful() { return this.getType() == ModEntities.NAKROTH_POWERFUL.get(); }

 /** Health the boss fights with; the real attribute stays within the vanilla 1024 limit. */
 public double effectiveHealth() { return isPowerful() ? POWERFUL_HEALTH : NORMAL_HEALTH; }

 public static AttributeSupplier.Builder createAttributes() {
  return Monster.createMonsterAttributes()
      .add(Attributes.MAX_HEALTH, REAL_MAX_HEALTH)
      .add(Attributes.ARMOR, 20.0D)
      .add(Attributes.ATTACK_DAMAGE, 40.0D)
      .add(Attributes.MOVEMENT_SPEED, 0.35D)
      .add(Attributes.FLYING_SPEED, 0.6D)
      .add(Attributes.FOLLOW_RANGE, 64.0D)
      .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
 }

 @Override
 protected PathNavigation createNavigation(Level level) { return new FlyingPathNavigation(this, level); }

 @Override
 protected void registerGoals() {
  this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4F));
  this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.25D, 20, 24.0F));
 }

 /* Only a weapon's own left-click hit may hurt Nakroth. */

 /** Vanilla calls this from the player's left-click attack, right before the damage. */
 @Override
 public boolean skipAttackInteraction(Entity attacker) {
  if (attacker instanceof Player) {
   meleeAttacker = attacker;
   meleeTime = this.level().getGameTime();
  }
  return false;
 }

 @Override
 public boolean hurt(DamageSource source, float amount) {
  if (this.level().isClientSide()) return false;
  boolean melee = meleeAttacker != null && source.getDirectEntity() == meleeAttacker
      && source.is(DamageTypes.PLAYER_ATTACK) && meleeTime == this.level().getGameTime();
  if (!melee) return false;
  meleeAttacker = null;
  return super.hurt(source, Float.isNaN(amount) ? Float.MAX_VALUE : amount);
 }

 @Override
 protected void actuallyHurt(DamageSource source, float amount) {
  damaging = true;
  try {
   super.actuallyHurt(source, amount);
  } finally {
   damaging = false;
  }
 }

 @Override
 public void setHealth(float health) {
  if (this.level() != null && !this.level().isClientSide() && !loading) {
   if (Float.isNaN(health)) return;
   if (health < this.getHealth() && !damaging) return;
  }
  super.setHealth(health);
  if (this.level() != null && !this.level().isClientSide()) trustedHealth = this.getHealth();
 }

 @Override
 public void readAdditionalSaveData(CompoundTag tag) {
  loading = true;
  try {
   super.readAdditionalSaveData(tag);
  } finally {
   loading = false;
  }
 }

 /* Nakroth leaves the world only by being defeated. NakrothGuard covers removals that skip this. */
 @Override
 public void remove(Entity.RemovalReason reason) {
  if (this.level().isClientSide() || !reason.shouldDestroy() || replaced || isDefeated()) {
   bossInfo.removeAllPlayers();
   super.remove(reason);
  }
 }

 @Override public void kill() {}
 @Override public void die(DamageSource source) { if (this.level().isClientSide() || isDefeated()) super.die(source); }
 @Override public boolean canChangeDimensions() { return false; }
 @Override public Entity changeDimension(ServerLevel level, ITeleporter teleporter) { return this; }

 public boolean isDefeated() { return trustedHealth <= 0.0F; }

 /** Marks this instance as superseded by a restored copy. */
 void discardForRestore() {
  replaced = true;
  bossInfo.removeAllPlayers();
 }

 void restoreHealth(float health) {
  trustedHealth = health;
  super.setHealth(health);
 }

 float trustedHealth() { return trustedHealth; }

 @Override
 public void onAddedToWorld() {
  super.onAddedToWorld();
  if (!this.level().isClientSide()) NakrothGuard.track(this);
 }

 @Override public boolean canBeAffected(MobEffectInstance effect) { return false; }
 @Override public boolean isNoGravity() { return true; }
 @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
 @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}
 @Override public boolean fireImmune() { return true; }

 @Override
 public void performRangedAttack(LivingEntity target, float distanceFactor) {
  if (!isValidPrey(target)) return;
  int shots = isPowerful() ? 3 : 1;
  for (int i = 0; i < shots; i++) {
   EntityNakrothArrow arrow = new EntityNakrothArrow(this.level(), this, isPowerful());
   double x = target.getX() - this.getX();
   double z = target.getZ() - this.getZ();
   double y = target.getEyeY() - 1.1D - arrow.getY();
   arrow.shoot(x, y + Math.sqrt(x * x + z * z) * 0.2D, z, 1.6F, i == 0 ? 1.0F : 8.0F);
   this.level().addFreshEntity(arrow);
  }
  this.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 0.6F);
 }

 @Override
 public void aiStep() {
  super.aiStep();
  if (this.level().isClientSide()) return;
  bossInfo.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
  if (this.getHealth() < trustedHealth) super.setHealth(trustedHealth);
  if (!this.isAlive()) return;
  updateTarget();
  bladeEffects();
  LivingEntity target = this.getTarget();
  if (target == null || !target.isAlive()) return;
  if (this.tickCount % (isPowerful() ? 60 : 100) == 0 || this.distanceToSqr(target) > 256.0D) {
   if (this.tickCount % 10 == 0) teleportNear(target);
  }
  if (this.tickCount % 10 == 0 && this.distanceToSqr(target) < 9.0D) this.doHurtTarget(target);
  if (isPowerful() && this.tickCount % 100 == 0 && this.hasLineOfSight(target)) {
   LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(this.level());
   if (bolt != null) {
    bolt.moveTo(target.getX(), target.getY(), target.getZ());
    bolt.setVisualOnly(true);
    this.level().addFreshEntity(bolt);
   }
   strike(target, 60.0F * DAMAGE_MULTIPLIER);
  }
 }

 /* Bypassing armor also keeps these enormous hits from destroying the player's gear. */
 private boolean strike(LivingEntity target, float amount) {
  target.invulnerableTime = 0;
  return target.hurt(ModDamageTypes.nakroth(this.level(), this, this), amount);
 }

 private float bladeDamage() {
  float random = (float) (1.0D + this.random.nextDouble() * (BLADE_MAX_DAMAGE - 1.0D));
  float base = isPowerful() ? 100.0F : 40.0F;
  return Math.max(random, base * DAMAGE_MULTIPLIER);
 }

 @Override
 public boolean doHurtTarget(Entity target) {
  return target instanceof LivingEntity living && strike(living, bladeDamage());
 }

 /** Red (Powerful Mode: white) lightning like the final sword, plus its orbiting blades in Powerful Mode. */
 private void bladeEffects() {
  if (this.tickCount % 10 != 0) return;
  double orbit = ORBIT_RADIUS * (isPowerful() ? 1.4D : 1.0D) + 0.65D;
  boolean lightning = this.tickCount % 20 == 0;
  for (Player player : new java.util.ArrayList<Player>(this.level().players())) {
   if (!isValidPrey(player)) continue;
   double distance = this.distanceToSqr(player);
   if (isPowerful() && distance <= orbit * orbit) strike(player, bladeDamage());
   if (!lightning || distance > LIGHTNING_RADIUS * LIGHTNING_RADIUS || !this.hasLineOfSight(player)) continue;
   Net.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
           this.getX(), this.getY(), this.getZ(), 64.0D, this.level().dimension())),
       new Net.RedLightningMessage(this.getX(), this.getY() + this.getBbHeight() * 0.65D, this.getZ(),
           player.getX(), player.getY() + player.getBbHeight() * 0.65D, player.getZ(), this.random.nextLong(), isPowerful()));
   this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.65F, 1.55F);
   strike(player, BOLT_DAMAGE * DAMAGE_MULTIPLIER);
  }
 }

 /** Undoes a death forced by writing health directly. */
 @Override
 protected void tickDeath() {
  if (!this.level().isClientSide()) {
   if (!isDefeated()) {
    super.setHealth(trustedHealth);
    this.deathTime = 0;
    return;
   }
   bossInfo.setVisible(false);
  }
  super.tickDeath();
 }

 @Override protected void dropAllDeathLoot(DamageSource source) {}

 private boolean isValidPrey(LivingEntity target) {
  if (!(target instanceof Player player) || !player.isAlive() || player.level() != this.level()) return false;
  return !player.isCreative() && !player.isSpectator() && !NakrothGuard.hasGrace(player) && this.distanceToSqr(player) <= 128.0D * 128.0D;
 }

 /** Always hunts the nearest living survival player, and stops once there is none. */
 private void updateTarget() {
  if (isValidPrey(this.getTarget()) && this.tickCount % 20 != 0) return;
  Player nearest = null;
  for (Player player : this.level().players()) {
   if (isValidPrey(player) && (nearest == null || this.distanceToSqr(player) < this.distanceToSqr(nearest))) nearest = player;
  }
  this.setTarget(nearest);
  if (nearest == null) {
   this.getNavigation().stop();
   this.setDeltaMovement(Vec3.ZERO);
  }
 }

 private void teleportNear(LivingEntity target) {
  for (int attempt = 0; attempt < 16; attempt++) {
   double angle = this.random.nextDouble() * Math.PI * 2.0D;
   double radius = 3.0D + this.random.nextDouble() * 4.0D;
   double x = target.getX() + Math.cos(angle) * radius;
   double y = target.getY() + this.random.nextInt(4);
   double z = target.getZ() + Math.sin(angle) * radius;
   if (!this.level().noCollision(this, this.getBoundingBox().move(x - this.getX(), y - this.getY(), z - this.getZ()))) continue;
   teleportEffects();
   this.teleportTo(x, y, z);
   this.getNavigation().stop();
   teleportEffects();
   return;
  }
 }

 private void teleportEffects() {
  ((ServerLevel) this.level()).sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(),
      60, 0.5D, 1.0D, 0.5D, 0.2D);
  this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
 }

 @Override
 protected void doPush(Entity other) {
  if (!(other instanceof Player player) || !NakrothGuard.hasGrace(player)) super.doPush(other);
 }

 @Override
 public void push(Entity other) {
  if (!(other instanceof Player player) || !NakrothGuard.hasGrace(player)) super.push(other);
 }

 @Override public boolean removeWhenFarAway(double distance) { return false; }
 @Override public void checkDespawn() {}
 @Override protected boolean shouldDespawnInPeaceful() { return false; }

 @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENDER_DRAGON_AMBIENT; }
 @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WITHER_HURT; }
 @Override protected SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }

 @Override
 public void startSeenByPlayer(ServerPlayer player) {
  super.startSeenByPlayer(player);
  bossInfo.addPlayer(player);
 }

 @Override
 public void stopSeenByPlayer(ServerPlayer player) {
  super.stopSeenByPlayer(player);
  bossInfo.removePlayer(player);
 }
}
