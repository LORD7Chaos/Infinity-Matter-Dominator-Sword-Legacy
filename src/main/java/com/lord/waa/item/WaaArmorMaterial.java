package com.lord.waa.item;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public class WaaArmorMaterial implements ArmorMaterial {
 private static final int[] BASE_DURABILITY = {13, 15, 16, 11};
 private final String name;
 private final int durabilityMultiplier;
 private final int[] defense;
 private final int enchantability;
 private final Supplier<SoundEvent> sound;
 private final float toughness, knockbackResistance;

 public WaaArmorMaterial(String name, int durabilityMultiplier, int[] defense, int enchantability, Supplier<SoundEvent> sound, float toughness, float knockbackResistance) {
  this.name = name; this.durabilityMultiplier = durabilityMultiplier; this.defense = defense; this.enchantability = enchantability;
  this.sound = sound; this.toughness = toughness; this.knockbackResistance = knockbackResistance;
 }

 private static int index(ArmorItem.Type type) {
  switch (type) {
   case BOOTS: return 0;
   case LEGGINGS: return 1;
   case CHESTPLATE: return 2;
   default: return 3;
  }
 }

 @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY[index(type)] * durabilityMultiplier; }
 @Override public int getDefenseForType(ArmorItem.Type type) { return defense[index(type)]; }
 @Override public int getEnchantmentValue() { return enchantability; }
 @Override public SoundEvent getEquipSound() { return sound.get(); }
 @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
 @Override public String getName() { return name; }
 @Override public float getToughness() { return toughness; }
 @Override public float getKnockbackResistance() { return knockbackResistance; }
}
