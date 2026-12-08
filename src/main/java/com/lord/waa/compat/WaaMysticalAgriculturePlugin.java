package com.lord.waa.compat;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.crop.CropTextures;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import com.lord.waa.Reference;
import com.lord.waa.registry.ModBlocks;
import com.lord.waa.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.CropBlock;

@MysticalAgriculturePlugin
public final class WaaMysticalAgriculturePlugin implements IMysticalAgriculturePlugin {
 public WaaMysticalAgriculturePlugin() {}

 @Override
 public void onRegisterCrops(ICropRegistry registry) {
  register(registry, "finallium", "waa:finallium_ingot", 0xBFC3B1);
  register(registry, "infinity_crystal", "waa:infinity_crystal", 0x89DFFF);
  register(registry, "chaos", "waa:chaos_ingot", 0xC13542);
  register(registry, "ultimate_crystal", "waa:ultimatecrystal", 0xF2A8FF);
 }

 private static void register(ICropRegistry registry, String name, String material, int color) {
  Crop crop = new Crop(ResourceLocation.tryBuild(Reference.MOD_ID, name),
      CropTier.FIVE, CropType.RESOURCE, CropTextures.INGOT_CROP_TEXTURES, color,
      LazyIngredient.item(material));

  crop.setCropBlock(() -> (CropBlock) ModBlocks.get(name + "_crop"), false);
  crop.setSeedsItem(() -> (ItemNameBlockItem) ModItems.get(name + "_seeds"), false);
  crop.setEssenceItem(() -> ModItems.get(name + "_essence"), false);

  crop.getRecipeConfig().setSeedCraftingRecipeEnabled(false);
  crop.getRecipeConfig().setSeedInfusionRecipeEnabled(true);
  crop.getRecipeConfig().setSeedReprocessorRecipeEnabled(true);
  registry.register(crop);
 }
}
