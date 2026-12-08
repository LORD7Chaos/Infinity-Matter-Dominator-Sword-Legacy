package com.lord.waa.block;

import com.lord.waa.registry.ModItems;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.ICropProvider;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public class WaaCrop extends CropBlock implements ICropProvider {
 private final String name;

 public WaaCrop(String name) {
  super(BlockBehaviour.Properties.copy(Blocks.WHEAT));
  this.name = name;
 }

 @Override
 public Crop getCrop() {
  return MysticalAgricultureAPI.getCropRegistry().getCropById(ResourceLocation.tryBuild("waa", name));
 }

 @Override
 public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
  return false;
 }

 private Item seed() { return ModItems.get(name + "_seeds"); }
 private Item crop() { return ModItems.get(name + "_essence"); }

 @Override protected ItemLike getBaseSeedId() { return seed(); }

 @Override
 public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
  List<ItemStack> drops = new ArrayList<>();
  RandomSource rand = builder.getLevel().getRandom();
  if (isMaxAge(state)) {
   drops.add(new ItemStack(seed()));
   drops.add(new ItemStack(crop(), 1 + rand.nextInt(2)));
   if (rand.nextInt(8) == 0) drops.add(new ItemStack(seed()));
   if (ModList.get().isLoaded("mysticalagriculture") && rand.nextInt(20) == 0) {
    ResourceLocation id = ResourceLocation.tryBuild("mysticalagriculture", "fertilized_essence");
    if (ForgeRegistries.ITEMS.containsKey(id)) drops.add(new ItemStack(ForgeRegistries.ITEMS.getValue(id)));
   }
  } else {
   drops.add(new ItemStack(seed()));
  }
  return drops;
 }
}
