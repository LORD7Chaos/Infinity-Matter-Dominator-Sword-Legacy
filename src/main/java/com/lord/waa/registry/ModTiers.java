package com.lord.waa.registry;

import com.lord.waa.Reference;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

public final class ModTiers {
 private ModTiers() {}
 private static TagKey<Block> tag(String n) { return BlockTags.create(ResourceLocation.tryBuild(Reference.MOD_ID, n)); }

 public static final Tier FINALLIUM = new ForgeTier(4, 2031, 9.0F, 4.0F, 15, tag("needs_finallium_tool"), () -> Ingredient.EMPTY);
 public static final Tier CRYSTAL_PICK = new ForgeTier(20, 5000, 100.0F, 5.0F, 15, tag("needs_crystal_pick_tool"), () -> Ingredient.EMPTY);
 public static final Tier CRYSTAL_AXE = new ForgeTier(20, 5000, 100.0F, 28.0F, 20, tag("needs_crystal_axe_tool"), () -> Ingredient.EMPTY);
 public static final Tier CRYSTAL_SHOVEL = new ForgeTier(20, 5000, 100.0F, 5.0F, 20, tag("needs_crystal_shovel_tool"), () -> Ingredient.EMPTY);
 public static final Tier CRYSTAL_HOE = new ForgeTier(20, 50000, 100.0F, 20.0F, 20, tag("needs_crystal_hoe_tool"), () -> Ingredient.EMPTY);

 public static void registerSorting() {
  TierSortingRegistry.registerTier(FINALLIUM, ResourceLocation.tryBuild(Reference.MOD_ID, "finallium"), List.of(Tiers.NETHERITE), List.of());
  Tier previous = FINALLIUM;
  String[] names = {"crystal_pick", "crystal_axe", "crystal_shovel", "crystal_hoe"};
  Tier[] tiers = {CRYSTAL_PICK, CRYSTAL_AXE, CRYSTAL_SHOVEL, CRYSTAL_HOE};
  for (int i = 0; i < tiers.length; i++) {
   TierSortingRegistry.registerTier(tiers[i], ResourceLocation.tryBuild(Reference.MOD_ID, names[i]), List.of(previous), List.of());
   previous = tiers[i];
  }
 }
}
