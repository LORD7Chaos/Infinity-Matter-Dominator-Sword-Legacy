package com.lord.waa.item;

import com.lord.waa.entity.EntityNakroth;
import com.lord.waa.registry.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class NakrothSummoner extends Item {
 private final boolean powerful;

 public NakrothSummoner(boolean powerful) {
  super(new Item.Properties().stacksTo(1));
  this.powerful = powerful;
 }

 @Override
 public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
  ItemStack stack = player.getItemInHand(hand);
  if (level.isClientSide()) return InteractionResultHolder.success(stack);
  if (level.getDifficulty() == Difficulty.PEACEFUL) {
   player.displayClientMessage(Component.translatable("message.waa.nakroth.peaceful"), true);
   return InteractionResultHolder.fail(stack);
  }
  EntityNakroth boss = (powerful ? ModEntities.NAKROTH_POWERFUL : ModEntities.NAKROTH).get().create(level);
  if (boss == null) return InteractionResultHolder.fail(stack);
  boss.moveTo(player.getX(), Math.min(player.getY() + 6.0D, level.getMaxBuildHeight() - 3.0D), player.getZ(),
      player.getYRot() + 180.0F, 0.0F);
  if (!level.addFreshEntity(boss)) return InteractionResultHolder.fail(stack);
  if (!player.getAbilities().instabuild) stack.shrink(1);
  return InteractionResultHolder.success(stack);
 }
}
