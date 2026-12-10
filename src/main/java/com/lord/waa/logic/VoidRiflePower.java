package com.lord.waa.logic;

import com.lord.waa.registry.ModItems;
import com.lord.waa.network.Net;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "waa")
public final class VoidRiflePower {
 private static final double LIGHTNING_RADIUS = 25.0D;
 private static final double LIGHTNING_RADIUS_SQUARED = LIGHTNING_RADIUS * LIGHTNING_RADIUS;
 private static final String RIFLE_ID = "void_infinity_final_antimatter_black_hole_annihilator_rifle";

 private VoidRiflePower() {}

 @SubscribeEvent
 public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
  if (!event.getWorld().isRemote) {
   cast(event.getWorld(), event.getEntityPlayer(), event.getEntityPlayer().getHeldItem(event.getHand()));
  }
 }

 public static boolean isHeld(EntityLivingBase living) {
  if (!(living instanceof EntityPlayer)) return false;
  EntityPlayer player = (EntityPlayer) living;
  Item rifle = ModItems.get(RIFLE_ID);
  if (rifle == null) return false;
  ItemStack main = player.getHeldItemMainhand();
  ItemStack off = player.getHeldItemOffhand();
  return (!main.isEmpty() && main.getItem() == rifle)
      || (!off.isEmpty() && off.getItem() == rifle);
 }

 public static void cast(World world, EntityPlayer player, ItemStack held) {
  if (world.isRemote || !player.isEntityAlive() || player.isSpectator() || held.isEmpty()) return;
  Item rifle = ModItems.get(RIFLE_ID);
  if (rifle == null || held.getItem() != rifle || player.getCooldownTracker().hasCooldown(rifle)) return;
  player.getCooldownTracker().setCooldown(rifle, 1);

  AxisAlignedBB area = player.getEntityBoundingBox().grow(LIGHTNING_RADIUS);
  List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, area);
  for (EntityLivingBase target : targets) {
   if (target == player || !target.isEntityAlive() || target.isDead || isHeld(target)) continue;
   double dx = target.posX - player.posX;
   double dy = (target.posY + target.height * 0.5D) - (player.posY + player.height * 0.5D);
   double dz = target.posZ - player.posZ;
   if (dx * dx + dy * dy + dz * dz > LIGHTNING_RADIUS_SQUARED) continue;

   double strikeY = target.posY + target.height * 0.55D;
   world.addWeatherEffect(new EntityLightningBolt(world, target.posX, target.posY, target.posZ, true));
   if (Net.CHANNEL != null) {
    Net.CHANNEL.sendToAllAround(new Net.RedLightningMessage(
        target.posX + world.rand.nextDouble() * 2.0D - 1.0D, strikeY + 12.0D,
        target.posZ + world.rand.nextDouble() * 2.0D - 1.0D,
        target.posX, strikeY, target.posZ, world.rand.nextLong(), true),
        new NetworkRegistry.TargetPoint(world.provider.getDimension(), target.posX, target.posY, target.posZ, 64.0D));
   }
   target.hurtResistantTime = 0;
   DamageSource damage = DamageSource.causePlayerDamage(player);
   target.attackEntityFrom(damage, Float.MAX_VALUE);
   if (target.isEntityAlive()) target.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
   if (target.isEntityAlive()) target.setHealth(0.0F);
  }

  for (int i = 0; i < 3; i++) {
   Projectiles.shoot(world, player, Projectiles.BULLET, 1.0F, Fx.MAXI, 1);
   Projectiles.shoot(world, player, Projectiles.BULLET, 1.0F, 1.0E308D, 1);
   Projectiles.shoot(world, player, Projectiles.BULLET, 1.0F, Double.POSITIVE_INFINITY, 1);
  }
 }
}
