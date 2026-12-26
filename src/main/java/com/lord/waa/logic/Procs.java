package com.lord.waa.logic;

import com.lord.waa.registry.ModEffects;
import com.lord.waa.registry.ModEnchantments;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import com.lord.waa.entity.EntityChaoticDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class Procs {
 private Procs() {}

 public static void potionStart(String id, LivingEntity e) { potion(id, e, true); }
 public static void potionTick(String id, LivingEntity e) { potion(id, e, false); }
 private static void potion(String id, LivingEntity e, boolean start) {
  if (e.level().isClientSide() || e.getHealth() <= 0.0F) return;
  if (e instanceof Player player && HeldWeaponEffects.isTransitioning(player)) return;
  switch (id) {
   case "chaotic_wither": e.hurt(e.damageSources().fellOutOfWorld(), start ? 1000.0F : 100.0F); break;
   case "reject": Fx.generic(e, 5); Fx.magic(e, 5); e.setHealth(0.0F); break;
   case "kill": Fx.void2(e); e.setHealth(0.0F); break;
   case "divine_power":
    e.setHealth(1000.0F);
    if (e instanceof Player player && ItemHooks.isBuffWeaponHeld(player)) HeldWeaponEffects.abilities(player, true, true, false);
    break;
   case "evolved_infinity_final_ultimate_divine_end_dominator_power": GodMode.AAA.apply(e, ItemStack.EMPTY); break;
   default: break;
  }
 }

 public static void infinityBodyTick(LivingEntity e) {
  if (e.getHealth() <= 0.0F) return;
  if (e instanceof Player) GodAttributes.apply((Player) e, false);
  e.setHealth(1000.0F);
 }

 public static void evolvedPowerAttacked(LivingEntity victim) {
  Level w = victim.level();
  for (LivingEntity t : Fx.nearLiving(w, victim.getX(), victim.getY(), victim.getZ(), 2500, victim, true)) { Fx.void3(t); Fx.killReject(t); Fx.ext(t); Fx.fall(t); Fx.hp0(t); }
 }

 public static void handBasic(LivingEntity e) {
  e.setHealth(1000.0F);
  Fx.particle(e.level(), ParticleTypes.END_ROD, e.getX(), e.getY(), e.getZ(), 5, 4, 4, 4, 0.4);
 }
 public static void ultimateHandParticles(LivingEntity e) {
  Fx.particle(e.level(), ParticleTypes.PORTAL, e.getX(), e.getY(), e.getZ(), 5, 3, 3, 3, 1.0);
 }
 public static void waaSwordHandTick(LivingEntity e) {
  HeldWeaponEffects.grant(e, MobEffects.DAMAGE_BOOST, 255, true);
  HeldWeaponEffects.grant(e, MobEffects.REGENERATION, 255, true);
  HeldWeaponEffects.grant(e, MobEffects.DAMAGE_RESISTANCE, 255, true);
  HeldWeaponEffects.grant(e, MobEffects.FIRE_RESISTANCE, 255, true);
  HeldWeaponEffects.grant(e, MobEffects.WATER_BREATHING, 255, true);
  HeldWeaponEffects.grant(e, MobEffects.NIGHT_VISION, 255, true);
  HeldWeaponEffects.grant(e, MobEffects.MOVEMENT_SPEED, 6, true);
  HeldWeaponEffects.grant(e, MobEffects.JUMP, 6, true);
  HeldWeaponEffects.grant(e, MobEffects.SATURATION, 255, true);
  if (e instanceof Player) {
   Player p = (Player) e;
   GodAttributes.apply(p, true);
   HeldWeaponEffects.abilities(p, true, false, true);
  }
  e.setHealth(1000.0F);
  e.setNoGravity(false);
 }
 public static void waaSwordParticles(LivingEntity e) {
  Fx.particle(e.level(), ParticleTypes.END_ROD, e.getX(), e.getY(), e.getZ(), 4, 2, 2, 2, 0.0);
  Fx.particle(e.level(), ParticleTypes.WITCH, e.getX(), e.getY(), e.getZ(), 6, 1, 1, 1, 1.0);
  Fx.particle(e.level(), ParticleTypes.PORTAL, e.getX(), e.getY(), e.getZ(), 6, 1, 1, 1, 0.3);
 }
 public static void waaSwordHandTick2(LivingEntity e) {
  Fx.unEff(e, ModEffects.REJECT.get()); Fx.unEff(e, MobEffects.MOVEMENT_SLOWDOWN); Fx.unEff(e, MobEffects.DIG_SLOWDOWN); Fx.unEff(e, MobEffects.CONFUSION);
  Fx.unEff(e, MobEffects.BLINDNESS); Fx.unEff(e, MobEffects.WEAKNESS); Fx.unEff(e, MobEffects.WITHER); Fx.unEff(e, MobEffects.POISON);
  Fx.unEff(e, MobEffects.HUNGER); Fx.unEff(e, MobEffects.UNLUCK);
  e.setHealth(1000.0F);
  e.setNoGravity(false);
 }
 public static void eha(LivingEntity e) {
  Level w = e.level(); e.setHealth(1000.0F);
  for (LivingEntity t : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 3, e, true)) { Fx.void3(t); Fx.hp0(t); }
  for (LivingEntity t : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 500, e, true)) {
   t.setNoGravity(true);
   Fx.eff(t, MobEffects.MOVEMENT_SLOWDOWN, Fx.LONG, 100); Fx.eff(t, MobEffects.DIG_SLOWDOWN, Fx.LONG, 100); Fx.eff(t, MobEffects.WEAKNESS, Fx.LONG, 100);
   Fx.eff(t, ModEffects.CHAOTIC_WITHER.get(), Fx.LONG, 1);
   dominatorDrain(t);
  }
  GodMode.AAA.apply(e, ItemStack.EMPTY);
 }
 public static void imbsha(LivingEntity e) {
  Level w = e.level(); e.setHealth(1000.0F);
  for (LivingEntity t : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 3.5, e, true)) Fx.void3(t);
  for (LivingEntity t : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 500, e, true)) {
   if (t.getMaxHealth() >= 1000000.0F) { Fx.ext(t); Fx.hp0(t); Fx.void3(t); }
   if (t.getMaxHealth() >= 100.0F && t.getMaxHealth() < 1000000.0F) t.setHealth(t.getHealth() - 5.0F);
   if (t.getHealth() != 1.0F) t.setHealth(t.getHealth() - 1.0F);
   if (t.getHealth() == 1.0F) { Fx.ext(t); Fx.void3(t); Fx.hp0(t); }
  }
 }
 private static void dominatorDrain(LivingEntity t) {
  if (t.getMaxHealth() >= 1000000.0F) { Fx.ext(t); Fx.hp0(t); Fx.void3(t); }
  if (t.getMaxHealth() >= 100.0F && t.getMaxHealth() < 1000000.0F) t.setHealth(t.getHealth() - 10.0F);
  if (t.getMaxHealth() < 100.0F) t.setHealth(t.getHealth() - 2.0F);
  if (t.getHealth() == 1.0F) { Fx.ext(t); Fx.void3(t); Fx.hp0(t); Fx.eff(t, ModEffects.KILL.get(), Fx.LONG, 100); Fx.eff(t, ModEffects.REJECT.get(), Fx.LONG, 100); t.fallDistance = 2.14748365E9F; t.setSecondsOnFire(1000000); }
 }
 public static void twoegha(LivingEntity e) {
  Level w = e.level(); e.setHealth(1000.0F);
  for (LivingEntity t : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 3.5, e, true)) Fx.void3(t);
  for (LivingEntity t : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 500, e, true)) {
   Fx.eff(t, MobEffects.WITHER, 2000, 10); Fx.eff(t, MobEffects.POISON, 2000, 10); t.setSecondsOnFire(100);
  }
 }
 public static void extendedChaotic(ItemStack s) {
  if (s.isEnchanted()) return;
  s.enchant(Enchantments.SHARPNESS, 127); s.enchant(Enchantments.SMITE, 127); s.enchant(Enchantments.BANE_OF_ARTHROPODS, 127);
  s.enchant(Enchantments.FIRE_ASPECT, 127); s.enchant(Enchantments.MOB_LOOTING, 10); s.enchant(Enchantments.SWEEPING_EDGE, 3);
 }
 public static void chargedDominatorEnchantments(ItemStack stack) {
  chargedDominatorEnchantments(stack, 1);
 }

 public static void chargedDominatorEnchantments(ItemStack stack, int multiplier) {
  if (stack.isEmpty()) return;
  Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
  Enchantment[] required = {
    Enchantments.SHARPNESS,
    Enchantments.SMITE,
    Enchantments.BANE_OF_ARTHROPODS,
    Enchantments.MOB_LOOTING,
    Enchantments.SWEEPING_EDGE,
    Enchantments.BLOCK_FORTUNE,
    Enchantments.THORNS,
    Enchantments.FIRE_ASPECT,
    Enchantments.POWER_ARROWS
  };
  int[] levels = {256, 256, 256, 100, 256, 100, 100, 256, 256};
  if (multiplier > 1) for (int i = 0; i < levels.length; i++) levels[i] *= multiplier;
  boolean changed = false;
  for (int i = 0; i < required.length; i++) {
   Integer current = enchants.get(required[i]);
   if (current == null || current.intValue() != levels[i]) {
    enchants.put(required[i], levels[i]);
    changed = true;
   }
  }
  if (changed) EnchantmentHelper.setEnchantments(enchants, stack);
 }

 public static void destroyerOfMatterTick(LivingEntity e) {
  HeldWeaponEffects.grant(e, MobEffects.DIG_SPEED, 255, false); HeldWeaponEffects.grant(e, MobEffects.DAMAGE_BOOST, 255, false);
 }

 public static void ahi(LivingEntity t) {
  Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 121.5, null, false)) { Fx.void2(o); Fx.killReject(o); }
 }
 public static void chunibyoHit(LivingEntity t) {
  Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 40.5, null, false)) Fx.void2(o);
 }
 public static void eh(LivingEntity t) {
  Fx.sound(t.level(), t.getX(), t.getY(), t.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 0.0F);
  Fx.ext(t); Fx.void2(t); Fx.hp0(t); Fx.killReject(t); Fx.hp0(t); Fx.fall(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 2500, null, false)) { Fx.void3(o); Fx.killReject(o); Fx.ext(o); Fx.fall(o); Fx.hp0(o); }
 }
 public static void esw(LivingEntity attacker) {
  for (LivingEntity o : Fx.nearLiving(attacker.level(), attacker.getX(), attacker.getY(), attacker.getZ(), 5000, attacker, true)) { Fx.void3(o); Fx.ext(o); Fx.killReject(o); Fx.hp0(o); }
  ultraKill(attacker.level(), attacker.getX(), attacker.getY(), attacker.getZ());
 }
 public static void evifmah(LivingEntity t) {
  Fx.ext(t); Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 364.5, null, false)) { Fx.void3(o); Fx.killReject(o); Fx.ext(o); }
 }
 public static void ifmarh(LivingEntity t) {
  Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 364.5, null, false)) { Fx.void3(o); Fx.killReject(o); Fx.ext(o); Fx.setDead(o); }
 }
 public static void twofhit(LivingEntity t) {
  Fx.ext(t); Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 2500, null, false)) { Fx.void3(o); Fx.killReject(o); Fx.ext(o); Fx.fall(o); Fx.hp0(o); }
 }
 public static void imbsh(LivingEntity t) {
  Fx.ext(t); Fx.void2(t); Fx.hp0(t); Fx.killReject(t); Fx.hp0(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), t.getX(), t.getY(), t.getZ(), 2500, null, false)) { Fx.void3(o); Fx.killReject(o); Fx.ext(o); Fx.fall(o); Fx.hp0(o); }
 }
 public static void imbssw(LivingEntity a) {
  for (LivingEntity o : Fx.nearLiving(a.level(), a.getX(), a.getY(), a.getZ(), 5000, a, true)) { Fx.void3(o); Fx.ext(o); }
 }
 public static void finalHit(LivingEntity t, LivingEntity a) {
  Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), a.getX(), a.getY(), a.getZ(), 3.5, a, true)) Fx.generic(o, 1);
 }
 public static void evolvedDivineHit(LivingEntity t) { Fx.void2(t); Fx.killReject(t); }
 public static void divineHit(LivingEntity t) {
  for (int i = 0; i < 20; i++) {
   Fx.hp0(t); Fx.ext(t); Fx.generic(t, 1); t.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
   t.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
   Fx.eff(t, ModEffects.REJECT.get(), Fx.LONG, 255); t.fallDistance = 2.14748365E9F; t.setSecondsOnFire(1000000); t.setAirSupply(0);
  }
 }
 public static void lastHit(LivingEntity t, LivingEntity a) {
  Fx.void2(t); Fx.hp0(t); Fx.killReject(t);
  for (LivingEntity o : Fx.nearLiving(t.level(), a.getX(), a.getY(), a.getZ(), 13.5, a, true)) Fx.void2(o);
 }
 public static void ultraKill(Level w, double x, double y, double z) {
  for (LivingEntity o : Fx.nearLiving(w, x, y, z, 2500, null, false)) { Fx.ext(o); Fx.void3(o); Fx.killReject(o); Fx.hp0(o); }
 }

 public static void chunibyoRC(Level w, LivingEntity e) {
  Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.AMBIENT_CAVE.get(), 6.0F, 0.0F);
  Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.WITHER_DEATH, 7.0F, 0.0F);
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 2500, e, true)) { Fx.void2(o); Fx.hp0(o); Fx.killReject(o); }
  Fx.ext(e);
  Fx.effectAll();
  if (e instanceof Player) Fx.xpMax((Player) e);
 }
 public static void rifleRC(Level w, LivingEntity e) {
  for (int i = 0; i < 3; i++) {
   Projectiles.shoot(w, e, Projectiles.BULLET, 1.0F, Fx.MAXI, 1);
   Projectiles.shoot(w, e, Projectiles.BULLET, 1.0F, 1.0E308D, 1);
   Projectiles.shoot(w, e, Projectiles.BULLET, 1.0F, Double.POSITIVE_INFINITY, 1);
  }
  chunibyoRC(w, e);
 }
 public static void annihilatorRC(Level w, LivingEntity e) {
  Projectiles.shoot(w, e, Projectiles.GRENADE, 1.0F, Double.POSITIVE_INFINITY, 5);
  for (int i = 0; i < 5; i++) {
   Projectiles.shoot(w, e, Projectiles.BULLET, 1.0F, Fx.MAXI, 1);
   Projectiles.shoot(w, e, Projectiles.BULLET, 1.0F, 1.0E308D, 1);
   Projectiles.shoot(w, e, Projectiles.BULLET, 1.0F, Double.POSITIVE_INFINITY, 1);
  }
  chunibyoRC(w, e);
 }
 public static void chaoticRC(Level w, LivingEntity e) {
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 4.5, e, true)) o.hurt(o.damageSources().generic(), 10000.0F);
 }
 public static void ec(Level w, LivingEntity e) {
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 5.5, e, true)) { o.hurt(o.damageSources().generic(), 100000.0F); Fx.eff(o, ModEffects.CHAOTIC_WITHER.get(), Fx.LONG, 1); }
 }
 public static void endRC(Level w, LivingEntity e) {
  killDragons();
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 5000, e, true)) {
   Fx.particle(w, ParticleTypes.EXPLOSION, o.getX(), o.getY(), o.getZ(), 5, 1, 1, 1, 0.1);
   Fx.setDead(o);
  }
 }

 private static void killDragons() {
  MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
  if (server == null) return;
  for (ServerLevel ww : server.getAllLevels()) {
   for (Entity d : new ArrayList<Entity>(Fx.near(ww, 0, 0, 0, 3.0E7D))) if (d instanceof EnderDragon || d instanceof EntityChaoticDragon) d.kill();
  }
 }
 public static void erc(Level w, LivingEntity e, ItemStack stack) {
  killDragons();
  Projectiles.shoot(w, e, Projectiles.GRENADE, 1.0F, Fx.MAXI, 0);
  Projectiles.shoot(w, e, Projectiles.GRENADE, 1.0F, 1.0E308D, 0);
  Projectiles.shoot(w, e, Projectiles.GRENADE, 1.0F, Double.POSITIVE_INFINITY, 0);
  if (!e.isShiftKeyDown()) {
   Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, 10.0F, 0.0F);
   for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 5000, e, true)) {
    Fx.setDead(o);
    Fx.particle(w, ParticleTypes.EXPLOSION, o.getX(), o.getY(), o.getZ(), 5, 1, 1, 1, 0.1);
   }
  } else {
   Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 1.0F);
   Map<Enchantment, Integer> m = EnchantmentHelper.getEnchantments(stack);
   if (m.containsKey(ModEnchantments.IMMEDIATE_MINING.get())) {
    m.remove(ModEnchantments.IMMEDIATE_MINING.get());
    EnchantmentHelper.setEnchantments(m, stack);
    if (e instanceof Player) ((Player) e).displayClientMessage(Component.translatable("message.waa.immediate_mining.off"), true);
   } else {
    stack.enchant(ModEnchantments.IMMEDIATE_MINING.get(), 1);
    if (e instanceof Player) ((Player) e).displayClientMessage(Component.translatable("message.waa.immediate_mining.on"), true);
    for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 2500, e, false)) { Fx.void3(o); Fx.killReject(o); Fx.ext(o); Fx.fall(o); Fx.hp0(o); }
   }
  }
 }
 public static void evolvedDivineRC(Level w, LivingEntity e) {
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 514, e, true)) {
   o.hurt(o.damageSources().fellOutOfWorld(), Float.POSITIVE_INFINITY); Fx.hp0(o); Fx.void2(o);
  }
  Fx.effectAll();
  if (e instanceof Player) Fx.xpMax((Player) e);
  Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, 10.0F, 0.0F);
  Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.WITHER_DEATH, 10.0F, 0.0F);
 }
 public static void finalRC(Level w, LivingEntity e) {
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 1024, e, true)) {
   Fx.particle(w, ParticleTypes.END_ROD, o.getX(), o.getY(), o.getZ(), 5, 1, 1, 1, 0.1);
   o.hurt(o.damageSources().fellOutOfWorld(), Float.POSITIVE_INFINITY); Fx.hp0(o);
   o.hurt(o.damageSources().fellOutOfWorld(), Float.POSITIVE_INFINITY); Fx.killReject(o);
  }
  Fx.effectAll();
  if (e instanceof Player) Fx.xpMax((Player) e);
 }
 public static void divineRC(Level w, LivingEntity e) {
  Fx.effectAll();
  if (e instanceof Player) Fx.xpMax((Player) e);
  for (Entity o : Fx.near(w, e.getX(), e.getY(), e.getZ(), 256)) Fx.generic(o, 1);
 }
 public static void lastRC(Level w, LivingEntity e) {
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 4999.5, e, true)) {
   Fx.particle(w, ParticleTypes.END_ROD, o.getX(), o.getY(), o.getZ(), 5, 1, 1, 1, 0.1);
   Fx.void2(o); Fx.hp0(o); Fx.killReject(o);
  }
  Fx.effectAll();
  if (e instanceof Player) Fx.xpMax((Player) e);
 }
 public static void waaSwordRC(Level w, LivingEntity e) {
  if (e instanceof Player) Fx.xpMax((Player) e);
  Fx.sound(w, e.getX(), e.getY(), e.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, 10.0F, 0.0F);
  Fx.effectAll();
  for (int i = 0; i < 10; i++) for (Entity o : Fx.near(w, e.getX(), e.getY(), e.getZ(), 256)) Fx.generic(o, 1);
 }
 public static void obliteratorRC(Level w, LivingEntity e) {
  for (Entity o : Fx.near(w, e.getX(), e.getY(), e.getZ(), 50000)) if (!(o instanceof Player)) { Fx.setDead(o); Fx.hp0(o); }
  lastRC(w, e); evolvedDivineRC(w, e); divineRC(w, e); waaSwordRC(w, e);
 }
 public static void twoegSwing(LivingEntity e) {
  Level w = e.level();
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 50, e, true)) {
   Fx.eff(o, MobEffects.MOVEMENT_SLOWDOWN, 100000, 255); Fx.eff(o, MobEffects.WITHER, 100000, 255); Fx.eff(o, MobEffects.DIG_SLOWDOWN, 100000, 255);
   Fx.eff(o, MobEffects.CONFUSION, 100000, 255); Fx.eff(o, MobEffects.BLINDNESS, 100000, 255); Fx.eff(o, MobEffects.HUNGER, 100000, 255);
   Fx.eff(o, MobEffects.WEAKNESS, 100000, 255); Fx.eff(o, MobEffects.POISON, 100000, 255);
  }
  for (LivingEntity o : Fx.nearLiving(w, e.getX(), e.getY(), e.getZ(), 15, e, true)) { o.setSecondsOnFire(100000000); Fx.void3(o); Fx.fall(o); }
 }
 public static void dominatorBreak3(Level w, BlockPos pos) {
  for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
   BlockPos p = pos.offset(dx, dy, dz);
   if (!w.getBlockState(p).isAir()) w.destroyBlock(p, true);
  }
 }
}
