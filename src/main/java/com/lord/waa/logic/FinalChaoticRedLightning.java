package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.network.Net;
import com.lord.waa.registry.ModItems;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class FinalChaoticRedLightning {
 private static final double RADIUS = 10.0D;
 private static final int BOLTS_PER_TARGET = 10;
 private static final int COOLDOWN_TICKS = 20;
 private static final float BOLT_DAMAGE = 20.0F;
 private static final int MAX_TARGETS = 64;

 private FinalChaoticRedLightning() {}

 @SubscribeEvent
 public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
  if (event.getLevel().isClientSide()) return;
  Item sword = ModItems.get("final_chaotic_matter_sword");
  ItemStack stack = event.getItemStack();
  if (sword != null && !stack.isEmpty() && (stack.getItem() == sword || stack.getItem() == ModItems.get("chaotic_infinity_matter_dominator_sword"))) cast(event.getLevel(), event.getEntity(), stack);
 }

 private static boolean isEnemy(LivingEntity target, Player player) {
  if (target instanceof Player) return false;
  if (target instanceof Enemy || target instanceof EnderDragon) return true;
  if (target instanceof Mob && ((Mob) target).getTarget() == player) return true;
  return target.getLastHurtByMob() == player;
 }

 private static boolean withinRange(Player player, LivingEntity target) {
  AABB bb = target.getBoundingBox();
  double eyeY = player.getY() + player.getEyeHeight();
  double px = Mth.clamp(player.getX(), bb.minX, bb.maxX);
  double py = Mth.clamp(eyeY, bb.minY, bb.maxY);
  double pz = Mth.clamp(player.getZ(), bb.minZ, bb.maxZ);
  double dx = player.getX() - px, dy = eyeY - py, dz = player.getZ() - pz;
  return dx * dx + dy * dy + dz * dz <= RADIUS * RADIUS;
 }

 private static void broadcast(Level world, Player player, Net.RedLightningMessage msg) {
  Net.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(player.getX(), player.getY(), player.getZ(), 64.0D, world.dimension())), msg);
 }

 public static void cast(Level world, Player player, ItemStack held) {
  if (world.isClientSide() || !player.isAlive() || player.isSpectator()) return;
  Item sword = ModItems.get("final_chaotic_matter_sword");
  if (held.isEmpty()) return;
  Item used = held.getItem();
  if (used != sword && used != ModItems.get("chaotic_infinity_matter_dominator_sword")) return;
  if (player.getCooldowns().isOnCooldown(used)) return;
  boolean white = used == ModItems.get("chaotic_infinity_matter_dominator_sword");

  AABB searchBox = player.getBoundingBox().inflate(RADIUS);
  List<LivingEntity> nearby = world.getEntitiesOfClass(LivingEntity.class, searchBox);
  Vec3 look = player.getLookAngle();
  Vec3 start = player.getEyePosition(1.0F).add(look.x * 0.65D, look.y * 0.65D - 0.18D, look.z * 0.65D);
  int found = 0;

  for (LivingEntity target : nearby) {
   if (target == player || !target.isAlive() || !isEnemy(target, player) || !withinRange(player, target)) continue;
   double tx = target.getX(), ty = target.getY() + target.getBbHeight() * 0.65D, tz = target.getZ();
   broadcast(world, player, new Net.RedLightningMessage(start.x, start.y, start.z, tx, ty, tz, world.random.nextLong(), white));
   for (int i = 0; i < BOLTS_PER_TARGET && target.isAlive(); i++) {
    target.invulnerableTime = 0;
    DamageSource damage = world.damageSources().playerAttack(player);
    if (target instanceof EnderDragon) {
     EnderDragon dragon = (EnderDragon) target;
     dragon.hurt(dragon.head, damage, BOLT_DAMAGE);
    } else {
     target.hurt(damage, BOLT_DAMAGE);
    }
   }
   found++;
   if (found >= MAX_TARGETS) break;
  }

  if (found == 0) {
   Vec3 end = start.add(look.x * 4.0D, look.y * 4.0D, look.z * 4.0D);
   broadcast(world, player, new Net.RedLightningMessage(start.x, start.y, start.z, end.x, end.y, end.z, world.random.nextLong(), white));
  }

  player.getCooldowns().addCooldown(used, COOLDOWN_TICKS);
  world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, found > 0 ? 0.65F : 0.2F, 1.55F);
 }
}
