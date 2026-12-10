package com.lord.waa.logic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class HeldWeaponEffects {
 private HeldWeaponEffects() {}
 private static final int DURATION = 8;
 private static final Map<UUID, State> STATES = new HashMap<>();

 private static final class Owned {
  final int amplifier;
  final int started;
  int tick;
  final MobEffectInstance prior;
  Owned(int amplifier, int tick, MobEffectInstance prior) {
   this.amplifier = amplifier; this.tick = tick; this.started = tick; this.prior = prior;
  }
 }

 private static final class State {
  final Map<MobEffect, Owned> effects = new HashMap<>();
  boolean flyingGranted;
  boolean editGranted;
  boolean immunityGranted;
  boolean legacyDetected;
 }

 private static State state(Player player) {
  return STATES.computeIfAbsent(player.getUUID(), ignored -> new State());
 }

 public static void grant(LivingEntity living, MobEffect effect, int amplifier, boolean ambient) {
  if (living.level().isClientSide() || effect == null) return;
  if (!(living instanceof Player player)) {
   living.addEffect(new MobEffectInstance(effect, DURATION, amplifier, ambient, false));
   return;
  }
  State state = state(player);
  Owned previous = state.effects.get(effect);
  MobEffectInstance current = player.getEffect(effect);
  if (previous == null) {
   boolean oldWaaBuff = current != null && current.getAmplifier() == amplifier
      && current.getDuration() >= 50000 && current.isAmbient() == ambient;
   if (oldWaaBuff) state.legacyDetected = true;
   if (current != null && current.getAmplifier() >= amplifier && current.getDuration() > DURATION + 2 && !oldWaaBuff) return;
   previous = new Owned(amplifier, player.tickCount,
      current == null || oldWaaBuff || current.getDuration() <= DURATION + 2 ? null : new MobEffectInstance(current));
   state.effects.put(effect, previous);
  } else if (previous.amplifier != amplifier) {
   restore(player, effect, previous);
   state.effects.remove(effect);
   grant(player, effect, amplifier, ambient);
   return;
  }
  previous.tick = player.tickCount;
  if (current != null && (current.getAmplifier() != amplifier || current.getDuration() > DURATION + 2))
   player.removeEffect(effect);
  player.addEffect(new MobEffectInstance(effect, DURATION, amplifier, ambient, false));
 }

 public static void abilities(Player player, boolean allowFlight, boolean allowEdit, boolean immune) {
  if (player.level().isClientSide()) return;
  State state = state(player);
  boolean changed = false;
  if (state.legacyDetected && !player.isCreative() && !player.isSpectator()) {
   if (allowFlight && player.getAbilities().mayfly) state.flyingGranted = true;
   if (allowEdit && player.getAbilities().mayBuild) state.editGranted = true;
   if (immune && player.getAbilities().invulnerable) state.immunityGranted = true;
  }
  if (allowFlight && !player.getAbilities().mayfly) {
   player.getAbilities().mayfly = true;
   state.flyingGranted = true;
   changed = true;
  }
  if (allowEdit && !player.getAbilities().mayBuild) {
   player.getAbilities().mayBuild = true;
   state.editGranted = true;
   changed = true;
  }
  if (immune && !player.getAbilities().invulnerable) {
   player.getAbilities().invulnerable = true;
   state.immunityGranted = true;
   changed = true;
  }
  if (changed) player.onUpdateAbilities();
 }

 private static void restore(Player player, MobEffect effect, Owned granted) {
  MobEffectInstance current = player.getEffect(effect);
  if (current != null && current.getAmplifier() == granted.amplifier && current.getDuration() <= DURATION + 2) {
   player.removeEffect(effect);
   if (granted.prior != null) {
    int remaining = granted.prior.getDuration() - Math.max(0, player.tickCount - granted.started);
    if (remaining > 0) player.addEffect(new MobEffectInstance(effect, remaining,
      granted.prior.getAmplifier(), granted.prior.isAmbient(), granted.prior.isVisible()));
   }
  }
 }

 private static void restoreAbilities(Player player, State state) {
  if (!player.isCreative() && !player.isSpectator()) {
   boolean changed = false;
   if (state.flyingGranted) {
    player.getAbilities().mayfly = false;
    player.getAbilities().flying = false;
    changed = true;
   }
   if (state.editGranted) { player.getAbilities().mayBuild = false; changed = true; }
   if (state.immunityGranted) { player.getAbilities().invulnerable = false; changed = true; }
   if (changed) player.onUpdateAbilities();
  }
 }

 public static void tick(Player player) {
  State state = STATES.get(player.getUUID());
  if (state == null) return;
  boolean holding = ItemHooks.isBuffWeaponHeld(player);
  Iterator<Map.Entry<MobEffect, Owned>> it = state.effects.entrySet().iterator();
  while (it.hasNext()) {
   Map.Entry<MobEffect, Owned> entry = it.next();
   if (!holding || player.tickCount - entry.getValue().tick > 2) {
    restore(player, entry.getKey(), entry.getValue());
    it.remove();
   }
  }
  if (!holding) {
   restoreAbilities(player, state);
   STATES.remove(player.getUUID());
  }
 }

 public static boolean isTransitioning(Player player) {
  return STATES.containsKey(player.getUUID()) && !ItemHooks.isBuffWeaponHeld(player);
 }

 public static void clear(Player player) {
  State state = STATES.remove(player.getUUID());
  if (state == null) return;
  for (Map.Entry<MobEffect, Owned> entry : state.effects.entrySet()) restore(player, entry.getKey(), entry.getValue());
  restoreAbilities(player, state);
 }
}
