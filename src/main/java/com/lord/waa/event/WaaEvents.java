package com.lord.waa.event;

import com.lord.waa.Reference;
import com.lord.waa.logic.GodAttributes;
import com.lord.waa.logic.Procs;
import com.lord.waa.logic.HeldWeaponEffects;
import com.lord.waa.logic.VoidRiflePower;
import com.lord.waa.registry.ModEffects;
import com.lord.waa.registry.ModItems;
import com.lord.waa.registry.Specs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class WaaEvents {
 private WaaEvents() {}

 @SubscribeEvent(priority = EventPriority.HIGHEST)
 public static void onAttacked(LivingAttackEvent event) {
  LivingEntity v = event.getEntity();
  if (v.level().isClientSide()) return;
  if (VoidRiflePower.isHeld(v)) { event.setCanceled(true); return; }
  if (v.hasEffect(ModEffects.EVOLVED_POWER.get())) Procs.evolvedPowerAttacked(v);
  // Same exceptions as creative mode: the void and /kill still work.
  if (v instanceof Player player && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
      && com.lord.waa.logic.GodProtection.isProtected(player)) event.setCanceled(true);
 }

 @SubscribeEvent(priority = EventPriority.LOW)
 public static void onHurt(LivingHurtEvent event) {
  if (event.getEntity().level().isClientSide()) return;
  if (VoidRiflePower.isHeld(event.getEntity())) { event.setCanceled(true); return; }
  if (!(event.getSource().getEntity() instanceof Player) || event.getSource().getDirectEntity() != event.getSource().getEntity()) return;
  Player p = (Player) event.getSource().getEntity();
  ItemStack held = p.getMainHandItem();
  if (held.isEmpty()) return;
  Double base = Specs.damageOf(held.getItem());
  if (base != null && base > 2047.0D && event.getAmount() < base + 1.0D) event.setAmount((float) (base + 1.0D));
 }

 @SubscribeEvent
 public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
  if (event.getLevel().isClientSide()) return;
  ItemStack held = event.getEntity().getMainHandItem();
  if (held.isEmpty() || held.getItem() != ModItems.get("dominator_infinity")) return;
  BlockPos pos = event.getPos();
  event.getLevel().destroyBlock(pos, false);
  Procs.dominatorBreak3(event.getLevel(), pos);
 }

 @SubscribeEvent
 public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
  if (e.phase == TickEvent.Phase.END && e.side.isServer()) { HeldWeaponEffects.tick(e.player); GodAttributes.maintain(e.player); }
 }

 @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { GodAttributes.cleanLegacy(e.getEntity()); }
 @SubscribeEvent public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { HeldWeaponEffects.clear(e.getEntity()); GodAttributes.forget(e.getEntity()); GodAttributes.cleanLegacy(e.getEntity()); }
 @SubscribeEvent public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { HeldWeaponEffects.clear(e.getEntity()); GodAttributes.forget(e.getEntity()); }
}
