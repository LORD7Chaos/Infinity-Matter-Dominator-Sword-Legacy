package com.lord.waa.logic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeMod;

public final class GodAttributes {
 private GodAttributes() {}
 private static final UUID HEALTH = UUID.fromString("5a7d1d10-7a11-4f0e-9a41-000000000001");
 private static final UUID ARMOR = UUID.fromString("5a7d1d10-7a11-4f0e-9a41-000000000002");
 private static final UUID TOUGHNESS = UUID.fromString("5a7d1d10-7a11-4f0e-9a41-000000000003");
 private static final UUID REACH = UUID.fromString("5a7d1d10-7a11-4f0e-9a41-000000000004");
 private static final UUID ENTITY_REACH = UUID.fromString("5a7d1d10-7a11-4f0e-9a41-000000000005");
 private static final int GRACE_TICKS = 10;

 private static final Map<UUID, Integer> LAST = new HashMap<>();

 public static void apply(Player p, boolean full) {
  put(p.getAttribute(Attributes.MAX_HEALTH), HEALTH, "Waa god mode", 980.0D);
  if (full) {
   put(p.getAttribute(Attributes.ARMOR), ARMOR, "Waa god mode", 1000.0D);
   put(p.getAttribute(Attributes.ARMOR_TOUGHNESS), TOUGHNESS, "Waa god mode", 20.0D);
   put(p.getAttribute(ForgeMod.BLOCK_REACH.get()), REACH, "Waa reach", 995.0D);
   put(p.getAttribute(ForgeMod.ENTITY_REACH.get()), ENTITY_REACH, "Waa reach", 995.0D);
  }
  LAST.put(p.getUUID(), p.tickCount);
 }

 private static void put(AttributeInstance inst, UUID id, String name, double amount) {
  if (inst == null || inst.getModifier(id) != null) return;
  inst.addTransientModifier(new AttributeModifier(id, name, amount, AttributeModifier.Operation.ADDITION));
 }

 public static void maintain(Player p) {
  Integer last = LAST.get(p.getUUID());
  if (last == null) return;
  int now = p.tickCount;
  if (now >= last && now - last <= GRACE_TICKS) return;
  remove(p);
  LAST.remove(p.getUUID());
 }

 public static void remove(Player p) {
  strip(p.getAttribute(Attributes.MAX_HEALTH), HEALTH);
  strip(p.getAttribute(Attributes.ARMOR), ARMOR);
  strip(p.getAttribute(Attributes.ARMOR_TOUGHNESS), TOUGHNESS);
  strip(p.getAttribute(ForgeMod.BLOCK_REACH.get()), REACH);
  strip(p.getAttribute(ForgeMod.ENTITY_REACH.get()), ENTITY_REACH);
  if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
 }

 public static void forget(Player p) { LAST.remove(p.getUUID()); }

 private static void strip(AttributeInstance inst, UUID id) {
  if (inst != null && inst.getModifier(id) != null) inst.removeModifier(id);
 }

 public static void cleanLegacy(Player p) {
  reset(p.getAttribute(Attributes.ATTACK_SPEED), 2147483647.0D, 4.0D);
  reset(p.getAttribute(Attributes.ATTACK_DAMAGE), 2147483647.0D, 1.0D);
  reset(p.getAttribute(Attributes.ARMOR), 2147483647.0D, 0.0D);
  reset(p.getAttribute(Attributes.ARMOR_TOUGHNESS), 2147483647.0D, 0.0D);
  reset(p.getAttribute(Attributes.MAX_HEALTH), 1000.0D, 20.0D);
  reset(p.getAttribute(ForgeMod.BLOCK_REACH.get()), 10000.0D, 4.5D);
  reset(p.getAttribute(ForgeMod.ENTITY_REACH.get()), 10000.0D, 3.0D);
  if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
 }

 private static void reset(AttributeInstance inst, double bad, double normal) {
  if (inst != null && inst.getBaseValue() == bad) inst.setBaseValue(normal);
 }
}
