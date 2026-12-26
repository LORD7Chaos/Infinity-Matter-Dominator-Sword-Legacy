package com.lord.waa.logic;

import net.minecraft.world.entity.player.Player;

/**
 * God mode blocks damage itself instead of setting abilities.invulnerable, because mobs never
 * target an invulnerable player.
 */
public final class GodProtection {
 private GodProtection() {}
 public static final String TAG = "WaaGod";

 /** Clears the flag older versions set, so mobs can see the player again. */
 static boolean keepTargetable(Player player) {
  if (player.isCreative() || player.isSpectator() || !player.getAbilities().invulnerable) return false;
  player.getAbilities().invulnerable = false;
  return true;
 }

 public static boolean isProtected(Player player) {
  return player.getPersistentData().getBoolean(TAG) || HeldWeaponEffects.isInvulnerable(player);
 }
}
