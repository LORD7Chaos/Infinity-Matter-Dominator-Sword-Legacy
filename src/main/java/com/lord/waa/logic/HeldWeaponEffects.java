package com.lord.waa.logic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public final class HeldWeaponEffects {
 private HeldWeaponEffects() {}
 private static final int DURATION = 8;
 private static final Map<UUID, State> STATES = new HashMap<UUID, State>();

 private static final class Owned {
  final int amplifier;
  int tick;
  final int since;
  final PotionEffect previous;
  Owned(int amplifier, int tick, PotionEffect previous) {
   this.amplifier = amplifier; this.tick = tick; this.since = tick; this.previous = previous;
  }
 }

 private static final class State {
  final Map<Potion, Owned> effects = new HashMap<Potion, Owned>();
  boolean flight, edit, invulnerable, legacyDetected;
 }

 private static State state(EntityPlayer p) {
  State s = STATES.get(p.getUniqueID());
  if (s == null) { s = new State(); STATES.put(p.getUniqueID(), s); }
  return s;
 }

 public static void grant(EntityLivingBase entity, Potion potion, int amplifier, boolean ambient) {
  if (entity.world.isRemote || potion == null) return;
  if (!(entity instanceof EntityPlayer)) {
   entity.addPotionEffect(new PotionEffect(potion, DURATION, amplifier, ambient, false));
   return;
  }
  EntityPlayer player = (EntityPlayer) entity;
  State state = state(player);
  Owned owned = state.effects.get(potion);
  PotionEffect current = player.getActivePotionEffect(potion);
  if (owned == null) {
   // Old versions of these weapons granted 1,000,000-tick buffs.
   // Claim old matching buffs when a WAA weapon is actually equipped, so they no longer linger.
   boolean isDivine = "waa:divine_power".equals(String.valueOf(potion.getRegistryName()));
   boolean oldWaaBuff = current != null && current.getAmplifier() == amplifier
       && current.getDuration() >= 50000 && current.getIsAmbient() == ambient
       && (!isDivine || state.legacyDetected);
   if (oldWaaBuff) state.legacyDetected = true;
   if (current != null && current.getAmplifier() >= amplifier
       && current.getDuration() > DURATION + 2 && !oldWaaBuff) return;
   PotionEffect previous = (current != null && current.getDuration() > DURATION + 2 && !oldWaaBuff)
       ? new PotionEffect(current) : null;
   owned = new Owned(amplifier, player.ticksExisted, previous);
   state.effects.put(potion, owned);
  } else if (owned.amplifier != amplifier) {
   state.effects.remove(potion);
   grant(entity, potion, amplifier, ambient);
   return;
  }
  owned.tick = player.ticksExisted;
  if (current != null && (current.getAmplifier() != amplifier || current.getDuration() > DURATION + 2)) {
   player.removePotionEffect(potion);
  }
  player.addPotionEffect(new PotionEffect(potion, DURATION, amplifier, ambient, false));
 }

 public static void abilities(EntityPlayer player, boolean allowFlying, boolean allowEdit, boolean disableDamage) {
  if (player.world.isRemote) return;
  State state = state(player);
  boolean changed = false;
  if (state.legacyDetected && !player.capabilities.isCreativeMode && !player.isSpectator()) {
   if (allowFlying && player.capabilities.allowFlying) state.flight = true;
   if (allowEdit && player.capabilities.allowEdit) state.edit = true;
   if (disableDamage && player.capabilities.disableDamage) state.invulnerable = true;
  }
  if (allowFlying && !player.capabilities.allowFlying) { state.flight = true; player.capabilities.allowFlying = true; changed = true; }
  if (allowEdit && !player.capabilities.allowEdit) { state.edit = true; player.capabilities.allowEdit = true; changed = true; }
  if (disableDamage && !player.capabilities.disableDamage) { state.invulnerable = true; player.capabilities.disableDamage = true; changed = true; }
  // Ability updates are sent only when one of the values changes.
  if (changed) player.sendPlayerAbilities();
 }

 private static void restoreAbilities(EntityPlayer player, State state) {
  boolean changed = false;
  if (!player.capabilities.isCreativeMode && !player.isSpectator()) {
   if (state.flight && player.capabilities.allowFlying) {
    player.capabilities.allowFlying = false;
    if (player.capabilities.isFlying) player.capabilities.isFlying = false;
    changed = true;
   }
   if (state.edit && player.capabilities.allowEdit) { player.capabilities.allowEdit = false; changed = true; }
   if (state.invulnerable && player.capabilities.disableDamage) { player.capabilities.disableDamage = false; changed = true; }
  }
  if (changed) player.sendPlayerAbilities();
 }

 private static void remove(EntityPlayer player, Potion potion, Owned owned) {
  PotionEffect current = player.getActivePotionEffect(potion);
  if (current != null && current.getAmplifier() == owned.amplifier && current.getDuration() <= DURATION + 2) {
   player.removePotionEffect(potion);
   if (owned.previous != null) {
    int elapsed = Math.max(0, player.ticksExisted - owned.since);
    int duration = owned.previous.getDuration() - elapsed;
    if (duration > 0) player.addPotionEffect(new PotionEffect(potion, duration,
        owned.previous.getAmplifier(), owned.previous.getIsAmbient(), owned.previous.doesShowParticles()));
   }
  }
 }

 public static void tick(EntityPlayer player) {
  State state = STATES.get(player.getUniqueID());
  if (state == null) return;
  boolean hand = ItemHooks.isBuffWeaponHeld(player);
  Iterator<Map.Entry<Potion, Owned>> iterator = state.effects.entrySet().iterator();
  while (iterator.hasNext()) {
   Map.Entry<Potion, Owned> entry = iterator.next();
   if (!hand || player.ticksExisted - entry.getValue().tick > 2) {
    remove(player, entry.getKey(), entry.getValue());
    iterator.remove();
   }
  }
  if (!hand) {
   restoreAbilities(player, state);
   STATES.remove(player.getUniqueID());
  }
 }

 public static boolean isTransitioning(EntityPlayer player) {
  State state = STATES.get(player.getUniqueID());
  return state != null && !ItemHooks.isBuffWeaponHeld(player);
 }

 public static void clear(EntityPlayer player) {
  State state = STATES.remove(player.getUniqueID());
  if (state == null || player.world.isRemote) return;
  for (Map.Entry<Potion, Owned> entry : state.effects.entrySet()) remove(player, entry.getKey(), entry.getValue());
  restoreAbilities(player, state);
 }
}
