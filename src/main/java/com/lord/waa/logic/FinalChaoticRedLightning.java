package com.lord.waa.logic;

import com.lord.waa.network.Net;
import com.lord.waa.registry.ModItems;
import java.util.List;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

@Mod.EventBusSubscriber(modid = "waa")
public final class FinalChaoticRedLightning {
 private static final double RADIUS = 10.0D;
 private static final int BOLTS_PER_TARGET = 10;
 private static final int COOLDOWN_TICKS = 20;
 private static final float BOLT_DAMAGE = 20.0F;
 private static final int MAX_TARGETS = 64;

 private FinalChaoticRedLightning() {}

 @SubscribeEvent
 public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
  if (event.getWorld().isRemote) return;
  Item sword = ModItems.get("final_chaotic_matter_sword");
  ItemStack stack = event.getItemStack();
  if (!stack.isEmpty() && (stack.getItem() == sword || stack.getItem() == ModItems.get("chaotic_infinity_matter_dominator_sword"))) {
   cast(event.getWorld(), event.getEntityPlayer(), stack);
  }
 }

 private static boolean isEnemy(EntityLivingBase target, EntityPlayer player) {
  if (target instanceof EntityPlayer) return false;
  if (target instanceof IMob || target instanceof EntityDragon) return true;
  if (target instanceof EntityLiving && ((EntityLiving) target).getAttackTarget() == player) return true;
  return target.getRevengeTarget() == player;
 }

 private static boolean withinRange(EntityPlayer player, EntityLivingBase target) {
  AxisAlignedBB bb = target.getEntityBoundingBox();
  double eyeY = player.posY + player.getEyeHeight();
  double px = MathHelper.clamp(player.posX, bb.minX, bb.maxX);
  double py = MathHelper.clamp(eyeY, bb.minY, bb.maxY);
  double pz = MathHelper.clamp(player.posZ, bb.minZ, bb.maxZ);
  double dx = player.posX - px;
  double dy = eyeY - py;
  double dz = player.posZ - pz;
  return dx * dx + dy * dy + dz * dz <= RADIUS * RADIUS;
 }

 public static void cast(World world, EntityPlayer player, ItemStack held) {
  if (world.isRemote || !player.isEntityAlive() || player.isSpectator()) return;
  Item sword = held.isEmpty() ? null : held.getItem();
  if (sword == null || (sword != ModItems.get("final_chaotic_matter_sword") && sword != ModItems.get("chaotic_infinity_matter_dominator_sword")) || player.getCooldownTracker().hasCooldown(sword)) return;

  AxisAlignedBB searchBox = player.getEntityBoundingBox().grow(RADIUS);
  List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class, searchBox);
  Vec3d look = player.getLookVec();
  Vec3d start = player.getPositionEyes(1.0F).add(new Vec3d(look.x * 0.65D, look.y * 0.65D - 0.18D, look.z * 0.65D));
  boolean white = sword == ModItems.get("chaotic_infinity_matter_dominator_sword");
  int found = 0;

  for (EntityLivingBase target : nearby) {
   if (target == player || !target.isEntityAlive() || !isEnemy(target, player) || !withinRange(player, target)) continue;

   double tx = target.posX;
   double ty = target.posY + target.height * 0.65D;
   double tz = target.posZ;
   Net.CHANNEL.sendToAllAround(
       new Net.RedLightningMessage(start.x, start.y, start.z, tx, ty, tz, world.rand.nextLong(), white),
       new NetworkRegistry.TargetPoint(world.provider.getDimension(), player.posX, player.posY, player.posZ, 64.0D));

   for (int i = 0; i < BOLTS_PER_TARGET && target.isEntityAlive(); i++) {
    target.hurtResistantTime = 0;
    DamageSource damage = DamageSource.causePlayerDamage(player);
    if (target instanceof EntityDragon) {
     EntityDragon dragon = (EntityDragon) target;
     dragon.attackEntityFromPart(dragon.dragonPartHead, damage, BOLT_DAMAGE);
    } else {
     target.attackEntityFrom(damage, BOLT_DAMAGE);
    }
   }
   found++;
   if (found >= MAX_TARGETS) break;
  }

  if (found == 0) {
   Vec3d end = start.add(new Vec3d(look.x * 4.0D, look.y * 4.0D, look.z * 4.0D));
   Net.CHANNEL.sendToAllAround(
       new Net.RedLightningMessage(start.x, start.y, start.z, end.x, end.y, end.z, world.rand.nextLong(), white),
       new NetworkRegistry.TargetPoint(world.provider.getDimension(), player.posX, player.posY, player.posZ, 64.0D));
  }

  player.getCooldownTracker().setCooldown(sword, COOLDOWN_TICKS);
  world.playSound(null, player.posX, player.posY, player.posZ,
      SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.PLAYERS, found > 0 ? 0.65F : 0.2F, 1.55F);
 }
}
