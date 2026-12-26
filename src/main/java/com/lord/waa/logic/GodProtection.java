package com.lord.waa.logic;

import net.minecraft.entity.player.EntityPlayer;

public final class GodProtection {
 private GodProtection() {}
 public static final String TAG = "WaaGod";

 static boolean keepTargetable(EntityPlayer player) {
  if (player.capabilities.isCreativeMode || player.isSpectator() || !player.capabilities.disableDamage) return false;
  player.capabilities.disableDamage = false;
  return true;
 }

 public static boolean isProtected(EntityPlayer player) {
  return player.getEntityData().getBoolean(TAG) || HeldWeaponEffects.isInvulnerable(player);
 }
}
