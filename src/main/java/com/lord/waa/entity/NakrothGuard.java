package com.lord.waa.entity;

import com.lord.waa.Reference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Keeps live bosses in the world, gives players a moment after (re)joining, and scales boss damage. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class NakrothGuard {
 private NakrothGuard() {}
 private static final Map<UUID, EntityNakroth> LIVE = new HashMap<>();

 private static final String GRACE_TAG = "WaaNakrothGraceUntil";
 private static final int GRACE_TICKS = 15 * 20;

 static boolean hasGrace(Player player) {
  return player.getPersistentData().getLong(GRACE_TAG) > player.level().getGameTime();
 }

 private static void grantGrace(Player player) {
  player.getPersistentData().putLong(GRACE_TAG, player.level().getGameTime() + GRACE_TICKS);
 }

 @SubscribeEvent
 public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) { grantGrace(event.getEntity()); }

 @SubscribeEvent
 public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) { grantGrace(event.getEntity()); }

 @SubscribeEvent(priority = EventPriority.HIGHEST)
 public static void onAttack(LivingAttackEvent event) {
  if (event.getEntity() instanceof Player player && event.getSource().getEntity() instanceof EntityNakroth
      && hasGrace(player)) event.setCanceled(true);
 }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void scaleBossDamage(LivingDamageEvent event) {
  if (event.getEntity() instanceof EntityNakroth boss) {
   event.setAmount((float) (event.getAmount() * (boss.getMaxHealth() / boss.effectiveHealth())));
  }
 }

 static void track(EntityNakroth boss) { LIVE.put(boss.getUUID(), boss); }

 @SubscribeEvent
 public static void onLevelTick(TickEvent.LevelTickEvent event) {
  if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || LIVE.isEmpty()) return;
  for (EntityNakroth boss : new ArrayList<>(LIVE.values())) {
   if (boss.level() != level) continue;
   Entity.RemovalReason reason = boss.getRemovalReason();
   if (boss.isDefeated() || (reason != null && !reason.shouldDestroy())) LIVE.remove(boss.getUUID());
   else if (reason != null) restore(level, boss);
  }
 }

 private static void restore(ServerLevel level, EntityNakroth old) {
  CompoundTag data = old.saveWithoutId(new CompoundTag());
  old.discardForRestore();
  @SuppressWarnings("unchecked")
  EntityNakroth copy = (EntityNakroth) old.getType().create(level);
  if (copy == null) return;
  copy.load(data);
  copy.restoreHealth(old.trustedHealth());
  LIVE.put(copy.getUUID(), copy);
  level.addFreshEntity(copy);
 }

 @SubscribeEvent
 public static void onLevelUnload(LevelEvent.Unload event) {
  LIVE.values().removeIf(boss -> boss.level() == event.getLevel());
 }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void onDrops(LivingDropsEvent event) {
  if (event.getEntity() instanceof EntityNakroth) event.getDrops().clear();
 }
}
