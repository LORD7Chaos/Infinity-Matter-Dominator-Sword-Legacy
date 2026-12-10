package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.registry.ModItems;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class FinalChaoticSwordOrbitDamage {
 private static final double RADIUS = 1.35D;
 private static final double SPIN_SPEED = 0.085D;
 private static final double FULL_TURN = Math.PI * 2.0D;
 private static final double HALF_WIDTH = 0.65D;
 private static final double HALF_HEIGHT = 0.35D;
 private static final double MAX_DAMAGE = 5_000_000_000_000.0D;
 private static final long HIT_COOLDOWN = 10L;
 private static final Map<LivingEntity, Long> LAST_HIT = new WeakHashMap<>();

 private FinalChaoticSwordOrbitDamage() {}

 private static float randomDamage(Level world) {
  return (float) (1.0D + world.random.nextDouble() * (MAX_DAMAGE - 1.0D));
 }

 @SubscribeEvent
 public static void onLivingHurt(LivingHurtEvent event) {
  if (event.getEntity().level().isClientSide()) return;
  Entity source = event.getSource().getEntity();
  if (!(source instanceof Player) || event.getSource().getDirectEntity() != source) return;
  Player player = (Player) source;
  Item sword = ModItems.get("final_chaotic_matter_sword");
  if (sword == null || (player.getMainHandItem().getItem() != sword && player.getMainHandItem().getItem() != ModItems.get("chaotic_infinity_matter_dominator_sword"))) return;
  event.setAmount(randomDamage(player.level()));
 }

 @SubscribeEvent
 public static void playerTick(TickEvent.PlayerTickEvent event) {
  if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
  Player player = event.player;
  if (!player.isAlive() || player.isSpectator()) return;
  Item sword = ModItems.get("final_chaotic_matter_sword");
  Item merged = ModItems.get("chaotic_infinity_matter_dominator_sword");
  boolean advanced = player.getMainHandItem().getItem() == merged || player.getOffhandItem().getItem() == merged;
  if (sword == null || (!advanced && player.getMainHandItem().getItem() != sword && player.getOffhandItem().getItem() != sword)) return;
  int count = advanced ? 6 : 3;

  double time = player.tickCount;
  long worldTime = player.level().getGameTime();
  DamageSource source = player.level().damageSources().playerAttack(player);
  for (int i = 0; i < count; i++) {
   double angle = time * SPIN_SPEED + i * FULL_TURN / count;
   double x = player.getX() + Math.cos(angle) * RADIUS;
   double y = player.getY() + 1.12D + Math.sin(time * 0.085D + i * 2.2D) * 0.12D;
   double z = player.getZ() + Math.sin(angle) * RADIUS;
   AABB hitbox = new AABB(x - HALF_WIDTH, y - HALF_HEIGHT, z - HALF_WIDTH, x + HALF_WIDTH, y + HALF_HEIGHT, z + HALF_WIDTH);
   List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, hitbox);
   for (LivingEntity target : targets) {
    if (target == player || !target.isAlive()) continue;
    Long lastHit = LAST_HIT.get(target);
    if (lastHit != null && worldTime >= lastHit && worldTime - lastHit < HIT_COOLDOWN) continue;
    if (target.hurt(source, randomDamage(player.level()))) LAST_HIT.put(target, worldTime);
   }
  }
 }
}
