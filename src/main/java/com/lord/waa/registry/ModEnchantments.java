package com.lord.waa.registry;

import com.lord.waa.Reference;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEnchantments {
 private ModEnchantments() {}
 public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, Reference.MOD_ID);
 public static final RegistryObject<Enchantment> IMMEDIATE_MINING = ENCHANTMENTS.register("immediatemining", () ->
   new Enchantment(Enchantment.Rarity.COMMON, EnchantmentCategory.BREAKABLE, new EquipmentSlot[] {EquipmentSlot.MAINHAND}) {
    @Override public int getMaxLevel() { return 1; }
    @Override public int getMinCost(int level) { return 1; }
    @Override public int getMaxCost(int level) { return 100; }
    @Override public boolean isTreasureOnly() { return true; }
    @Override public boolean canApplyAtEnchantingTable(ItemStack stack) { return false; }
   });
 public static void register(IEventBus bus) { ENCHANTMENTS.register(bus); }
}
