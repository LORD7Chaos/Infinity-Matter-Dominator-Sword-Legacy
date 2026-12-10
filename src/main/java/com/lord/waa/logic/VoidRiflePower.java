package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.network.Net;
import com.lord.waa.registry.ModItems;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class VoidRiflePower {
 private static final String RIFLE_ID = "void_infinity_final_antimatter_black_hole_annihilator_rifle";
 private static final double RADIUS = 25.0D;
 private static final double RADIUS_SQUARED = RADIUS * RADIUS;
 private VoidRiflePower() {}

 public static boolean isHeld(LivingEntity living) {
  if (!(living instanceof Player player)) return false;
  Item rifle = ModItems.get(RIFLE_ID);
  return rifle != null && (player.getMainHandItem().getItem() == rifle || player.getOffhandItem().getItem() == rifle);
 }

 @SubscribeEvent
 public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
  if (!event.getLevel().isClientSide()) cast(event.getLevel(), event.getEntity(), event.getItemStack());
 }

 public static void cast(Level level, Player player, ItemStack stack) {
  if (!(level instanceof ServerLevel world) || !player.isAlive() || player.isSpectator() || stack.isEmpty()) return;
  Item rifle = ModItems.get(RIFLE_ID);
  if (rifle == null || stack.getItem() != rifle || player.getCooldowns().isOnCooldown(rifle)) return;
  player.getCooldowns().addCooldown(rifle, 1);

  AABB search = player.getBoundingBox().inflate(RADIUS);
  List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, search);
  double py = player.getY() + player.getBbHeight() * 0.5D;
  for (LivingEntity target : targets) {
   if (target == player || !target.isAlive() || isHeld(target)) continue;
   double tx = target.getX(), ty = target.getY() + target.getBbHeight() * 0.5D, tz = target.getZ();
   double dx = tx - player.getX(), dy = ty - py, dz = tz - player.getZ();
   if (dx * dx + dy * dy + dz * dz > RADIUS_SQUARED) continue;

   LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(world);
   if (bolt != null) {
    bolt.moveTo(target.getX(), target.getY(), target.getZ());
    bolt.setVisualOnly(true);
    world.addFreshEntity(bolt);
   }
   if (Net.CHANNEL != null) {
    double startX = tx + level.random.nextDouble() * 2.0D - 1.0D;
    double startZ = tz + level.random.nextDouble() * 2.0D - 1.0D;
    Net.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(tx, ty, tz, 64.0D, level.dimension())),
      new Net.RedLightningMessage(startX, ty + 12.0D, startZ, tx, ty, tz, level.random.nextLong(), true));
   }
   target.invulnerableTime = 0;
   target.hurt(level.damageSources().playerAttack(player), Float.MAX_VALUE);
   if (target.isAlive()) target.hurt(level.damageSources().fellOutOfWorld(), Float.MAX_VALUE);
   if (target.isAlive()) target.setHealth(0.0F);
  }
  for (int i = 0; i < 3; i++) {
   Projectiles.shoot(level, player, Projectiles.BULLET, 1.0F, Fx.MAXI, 1);
   Projectiles.shoot(level, player, Projectiles.BULLET, 1.0F, 1.0E308D, 1);
   Projectiles.shoot(level, player, Projectiles.BULLET, 1.0F, Double.POSITIVE_INFINITY, 1);
  }
  level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.7F, 0.9F);
 }
}
