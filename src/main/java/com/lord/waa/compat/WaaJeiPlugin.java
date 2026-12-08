package com.lord.waa.compat;

import com.lord.waa.Reference;
import com.lord.waa.registry.ModBlocks;
import com.lord.waa.registry.ModItems;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

@JeiPlugin
public final class WaaJeiPlugin implements IModPlugin {
 @Override
 public ResourceLocation getPluginUid() {
  return ResourceLocation.tryBuild(Reference.MOD_ID, "jei_integration");
 }

 @Override
 public void registerRecipes(IRecipeRegistration registration) {
  if (!ModList.get().isLoaded("mysticalagriculture")) return;
  for (String crop : ModBlocks.CROPS) {
   Item seeds = ModItems.get(crop + "_seeds");
   Item essence = ModItems.get(crop + "_essence");
   if (seeds != null) {
    registration.addIngredientInfo(new ItemStack(seeds), VanillaTypes.ITEM_STACK,
        Component.translatable("jei.waa.ma_crop_info"));
   }
   if (essence != null) {
    registration.addIngredientInfo(new ItemStack(essence), VanillaTypes.ITEM_STACK,
        Component.translatable("jei.waa.ma_essence_info"));
   }
  }
 }
}
