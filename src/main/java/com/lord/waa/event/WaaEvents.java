package com.lord.waa.event;

import com.lord.waa.logic.GodAttributes;
import com.lord.waa.logic.HeldWeaponEffects;
import com.lord.waa.logic.Procs;
import com.lord.waa.logic.VoidRiflePower;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import com.lord.waa.registry.ModItems;
import com.lord.waa.registry.ModPotions;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;

@Mod.EventBusSubscriber(modid = "waa")
public final class WaaEvents {
 private WaaEvents() {}

 @SubscribeEvent(priority = EventPriority.HIGHEST)
 public static void onAttacked(LivingAttackEvent event) {
  EntityLivingBase v = event.getEntityLiving();
  if (v.world.isRemote) return;
  if (VoidRiflePower.isHeld(v)) {
   event.setCanceled(true);
   return;
  }
  if (v.isPotionActive(ModPotions.EVOLVED_POWER)) Procs.evolvedPowerAttacked(v);
  if (v instanceof EntityPlayer && !event.getSource().canHarmInCreative()
      && com.lord.waa.logic.GodProtection.isProtected((EntityPlayer) v)) event.setCanceled(true);
 }

 @SubscribeEvent(priority = EventPriority.HIGHEST)
 public static void onHurt(LivingHurtEvent event) {
  if (!event.getEntityLiving().world.isRemote && VoidRiflePower.isHeld(event.getEntityLiving())) {
   event.setAmount(0.0F);
  }
 }

 @SubscribeEvent(priority = EventPriority.HIGHEST)
 public static void onDamage(LivingDamageEvent event) {
  if (!event.getEntityLiving().world.isRemote && VoidRiflePower.isHeld(event.getEntityLiving())) {
   event.setAmount(0.0F);
  }
 }

 @SubscribeEvent
 public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
  if (event.getWorld().isRemote) return;
  ItemStack held = event.getEntityPlayer().getHeldItemMainhand();
  if (held.isEmpty() || held.getItem() != ModItems.get("dominator_infinity")) return;
  BlockPos pos = event.getPos();
  event.getWorld().destroyBlock(pos, false);
  Procs.dominatorBreak3(event.getWorld(), pos);
 }

 @SubscribeEvent
 public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
  if (e.phase == TickEvent.Phase.END && e.side.isServer()) {
   HeldWeaponEffects.tick(e.player);
   GodAttributes.maintain(e.player);
  }
 }

 @SubscribeEvent
 public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { GodAttributes.cleanLegacy(e.player); }

 @SubscribeEvent
 public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { HeldWeaponEffects.clear(e.player); GodAttributes.forget(e.player); GodAttributes.cleanLegacy(e.player); }

 @SubscribeEvent
 public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { HeldWeaponEffects.clear(e.player); GodAttributes.forget(e.player); }
}
