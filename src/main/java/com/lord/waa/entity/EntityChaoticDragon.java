package com.lord.waa.entity;

import com.lord.waa.registry.ModItems;
import java.lang.reflect.Field;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.dragon.phase.PhaseChargingPlayer;
import net.minecraft.entity.boss.dragon.phase.PhaseList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;

public class EntityChaoticDragon extends EntityDragon {
 private final BossInfoServer bossInfo = new BossInfoServer(
     new TextComponentTranslation("entity.waa.chaotic_dragon.name"),
     BossInfo.Color.RED, BossInfo.Overlay.PROGRESS);
 private boolean heartDropped;

 private void dropHeart() {
  heartDropped = true;
  if (ModItems.get("black_dragon_heart") == null) return;
  EntityItem heart = this.entityDropItem(new ItemStack(ModItems.get("black_dragon_heart")), 1.0F);
  if (heart == null) return;
  heart.setNoDespawn();
  heart.setEntityInvulnerable(true);
 }

 public EntityChaoticDragon(World world) {
  super(world);
  this.setHealth(this.getMaxHealth());
  this.enablePersistence();
 }

 @Override
 protected void applyEntityAttributes() {
  super.applyEntityAttributes();
  expandHealthLimit();
  this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(500000.0D);
 }

 private static void expandHealthLimit() {
  try {
   Field maximum = ObfuscationReflectionHelper.findField(RangedAttribute.class, "field_111118_b");
   RangedAttribute attribute = (RangedAttribute) SharedMonsterAttributes.MAX_HEALTH;
   if (maximum.getDouble(attribute) < 500000.0D) maximum.setDouble(attribute, 500000.0D);
  } catch (ReflectiveOperationException ex) {
   throw new IllegalStateException("Cannot extend Chaotic Dragon health attribute cap", ex);
  }
 }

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

 @Override
 public void onLivingUpdate() {
  super.onLivingUpdate();
  if (this.world.isRemote) return;
  bossInfo.setPercent(Math.max(0.0F, Math.min(1.0F, this.getHealth() / this.getMaxHealth())));
  if (this.getHealth() <= 0.0F) {
   bossInfo.setVisible(false);
   return;
  }
  if (this.getFightManager() != null || this.ticksExisted % 30 != 0) return;
  EntityPlayer player = this.world.getClosestPlayerToEntity(this, 96.0D);
  if (player == null || player.isSpectator() || player.isCreative()) return;
  if (this.getPhaseManager().getCurrentPhase().getType() == PhaseList.HOVER ||
      this.getPhaseManager().getCurrentPhase().getType() == PhaseList.HOLDING_PATTERN) {
   this.getPhaseManager().setPhase(PhaseList.CHARGING_PLAYER);
  }
  if (this.getPhaseManager().getCurrentPhase().getType() == PhaseList.CHARGING_PLAYER) {
   PhaseChargingPlayer charging = this.getPhaseManager().getPhase(PhaseList.CHARGING_PLAYER);
   charging.setTarget(new Vec3d(player.posX, player.posY + 1.5D, player.posZ));
  }
 }

 @Override
 public void setDead() {
  if (bossInfo != null) bossInfo.setVisible(false);
  if (!this.world.isRemote && !this.isDead && !heartDropped) dropHeart();
  super.setDead();
 }
}
