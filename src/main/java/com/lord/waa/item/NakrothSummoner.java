package com.lord.waa.item;

import com.lord.waa.entity.EntityNakroth;
import com.lord.waa.entity.EntityNakrothPowerful;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public final class NakrothSummoner extends Item {
 private final boolean powerful;

 public NakrothSummoner(boolean powerful) {
  this.powerful = powerful;
  setMaxStackSize(1);
 }

 @Override
 public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
  ItemStack stack = player.getHeldItem(hand);
  if (world.isRemote) return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
  if (world.getDifficulty() == EnumDifficulty.PEACEFUL) {
   player.sendStatusMessage(new TextComponentTranslation("message.waa.nakroth.peaceful"), true);
   return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
  }
  EntityNakroth boss = powerful ? new EntityNakrothPowerful(world) : new EntityNakroth(world);
  boss.setLocationAndAngles(player.posX, Math.min(player.posY + 6.0D, world.getActualHeight() - 3.0D), player.posZ,
      player.rotationYaw + 180.0F, 0.0F);
  if (!world.spawnEntity(boss)) return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
  if (!player.capabilities.isCreativeMode) stack.shrink(1);
  return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
 }
}
