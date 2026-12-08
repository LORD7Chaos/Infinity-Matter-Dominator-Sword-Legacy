package com.lord.waa.item;

import com.lord.waa.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class WaaFood extends Item {
 public WaaFood() {
  super(new Item.Properties().rarity(Rarity.EPIC).food(new FoodProperties.Builder().nutrition(1000).saturationMod(1000.0F).alwaysEat().build()));
 }

 @Override public int getUseDuration(ItemStack stack) { return 1; }

 @Override
 public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
  ItemStack result = super.finishUsingItem(stack, level, entity);
  if (!level.isClientSide()) entity.addEffect(new MobEffectInstance(ModEffects.DIVINE_POWER.get(), 1000000, 255, false, false));
  return result;
 }
}
