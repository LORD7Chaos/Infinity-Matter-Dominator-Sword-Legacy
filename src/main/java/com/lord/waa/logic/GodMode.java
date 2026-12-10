package com.lord.waa.logic;

import com.lord.waa.config.WaaConfig;
import com.lord.waa.registry.ModEffects;
import com.lord.waa.registry.ModEnchantments;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public final class GodMode {
 public final boolean attributes, haste, soulParticles, removes, chain, xp, strip, unlock, particlesB;
 public final int absorption;
 public final boolean evolved;
 private GodMode(boolean attributes, boolean haste, boolean soulParticles, int absorption, boolean removes, boolean chain, boolean xp, boolean strip, boolean unlock, boolean particlesB, boolean evolved) {
  this.attributes = attributes; this.haste = haste; this.soulParticles = soulParticles; this.absorption = absorption; this.removes = removes;
  this.chain = chain; this.xp = xp; this.strip = strip; this.unlock = unlock; this.particlesB = particlesB; this.evolved = evolved;
 }
 public static final GodMode AINV         = new GodMode(true, true,  true,  19,  true,  true,  true,  true,  false, false, false);
 public static final GodMode CHRINV       = new GodMode(true, false, true,  19,  true,  true,  true,  true,  false, false, false);
 public static final GodMode CHWI         = new GodMode(true, false, true,  19,  true,  true,  true,  false, false, false, false);
 public static final GodMode IFMARINV     = new GodMode(true, true,  true,  19,  true,  true,  true,  true,  true,  false, false);
 public static final GodMode EVIFAARINV   = new GodMode(true, true,  true,  19,  true,  true,  true,  true,  true,  false, false);
 public static final GodMode TWOEIGINVVV  = new GodMode(true, true,  false, 19,  true,  true,  true,  false, true,  false, false);
 public static final GodMode EIFUDAEDSI   = new GodMode(true, true,  false, 255, true,  false, true,  false, true,  true,  true);
 public static final GodMode IMBSINV      = new GodMode(true, true,  false, 255, true,  false, true,  false, true,  true,  false);
 public static final GodMode AAA          = new GodMode(true, true,  false, 255, true,  false, true,  false, true,  false, false);
 public static final GodMode FINAL        = new GodMode(true, false, true,  19,  false, false, false, false, false, false, false);
 public static final GodMode LAST         = new GodMode(true, false, true,  19,  true,  false, false, false, false, false, false);
 public void apply(LivingEntity e, ItemStack stack) {
  Level w = e.level();
  if (w.isClientSide()) return;
  if (e instanceof Player player && HeldWeaponEffects.isTransitioning(player)) return;
  double x = e.getX(), y = e.getY(), z = e.getZ();
  Player p = e instanceof Player ? (Player) e : null;
  if (attributes && p != null) GodAttributes.apply(p, true);
  e.setHealth(1000.0F);
  if (soulParticles) {
   Fx.particle(w, ParticleTypes.END_ROD, x, y, z, 5, 3, 3, 3, 0.0);
   Fx.particle(w, ParticleTypes.PORTAL, x, y, z, 3, 3, 3, 3, 0.0);
  }
  if (particlesB) {
   Fx.particle(w, ParticleTypes.END_ROD, x, y, z, 6, 1, 1, 1, 0.3);
   Fx.particle(w, ParticleTypes.ENCHANT, x, y, z, 6, 1, 1, 1, 1.0);
  }
  heldEffect(e, MobEffects.MOVEMENT_SPEED, 6);
  heldEffect(e, MobEffects.JUMP, 6);
  heldEffect(e, MobEffects.DAMAGE_BOOST, 255);
  heldEffect(e, MobEffects.REGENERATION, 255);
  heldEffect(e, MobEffects.DAMAGE_RESISTANCE, 255);
  heldEffect(e, MobEffects.FIRE_RESISTANCE, 255);
  heldEffect(e, MobEffects.WATER_BREATHING, 255);
  heldEffect(e, MobEffects.NIGHT_VISION, 255);
  heldEffect(e, MobEffects.ABSORPTION, absorption);
  heldEffect(e, MobEffects.SATURATION, 255);
  heldEffect(e, MobEffects.LUCK, 255);
  if (haste) heldEffect(e, MobEffects.DIG_SPEED, 255);
  heldEffect(e, ModEffects.DIVINE_POWER.get(), 255);
  if (evolved) heldEffect(e, ModEffects.EVOLVED_POWER.get(), 255);
  if (p != null) {
   HeldWeaponEffects.abilities(p, true, true, true);
   if (WaaConfig.godModeSetsKeepInventory() && !w.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY) && w instanceof ServerLevel) w.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, ((ServerLevel) w).getServer());
  }
  if (removes) {
   Fx.unEff(e, ModEffects.REJECT.get()); Fx.unEff(e, ModEffects.KILL.get());
   Fx.unEff(e, MobEffects.MOVEMENT_SLOWDOWN); Fx.unEff(e, MobEffects.DIG_SLOWDOWN); Fx.unEff(e, MobEffects.CONFUSION);
   Fx.unEff(e, MobEffects.BLINDNESS); Fx.unEff(e, MobEffects.HUNGER); Fx.unEff(e, MobEffects.POISON);
   Fx.unEff(e, MobEffects.WEAKNESS); Fx.unEff(e, MobEffects.WITHER); Fx.unEff(e, MobEffects.LEVITATION); Fx.unEff(e, MobEffects.UNLUCK);
  }
  if (chain) {
   Procs.waaSwordHandTick(e);
   FINAL.apply(e, stack);
   LAST.apply(e, stack);
  }
  if (p != null) {
   if (xp) Fx.xpMax(p);
   if (unlock && p instanceof ServerPlayer && p.tickCount % WaaConfig.unlockIntervalTicks() == 0) Unlocks.grantEverything((ServerPlayer) p);
  }
  if (strip && stack != null && !stack.isEmpty() && stack.isEnchanted()) stripEnchantments(stack);
 }
 private static void heldEffect(LivingEntity entity, MobEffect effect, int amplifier) {
  HeldWeaponEffects.grant(entity, effect, amplifier, false);
 }

 private static void stripEnchantments(ItemStack stack) {
  Map<Enchantment, Integer> m = EnchantmentHelper.getEnchantments(stack);
  boolean changed = false;
  for (Enchantment en : new ArrayList<Enchantment>(m.keySet())) {
   if (en != ModEnchantments.IMMEDIATE_MINING.get()) { m.remove(en); changed = true; }
  }
  if (changed) EnchantmentHelper.setEnchantments(m, stack);
 }
}
