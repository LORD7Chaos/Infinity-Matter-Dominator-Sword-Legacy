package com.lord.waa.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CrystalHoe extends HoeItem {
 public CrystalHoe(Tier tier, int damage, float speed, Item.Properties props) { super(tier, damage, speed, props); }

 @Override
 public InteractionResult useOn(UseOnContext ctx) {
  Player player = ctx.getPlayer();
  if (player == null || !player.isShiftKeyDown()) return super.useOn(ctx);
  Level level = ctx.getLevel();
  BlockPos pos = ctx.getClickedPos();
  BlockState state = level.getBlockState(pos);
  Block block = state.getBlock();
  if (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT_PATH || block == Blocks.DIRT) return InteractionResult.PASS;
  if (block instanceof NetherWartBlock) {
   if (state.getValue(NetherWartBlock.AGE) >= 3) return InteractionResult.PASS;
   if (!level.isClientSide()) {
    level.setBlock(pos, state.setValue(NetherWartBlock.AGE, 3), 3);
    level.levelEvent(1505, pos, 0);
   }
   return InteractionResult.sidedSuccess(level.isClientSide());
  }
  if (!(block instanceof BonemealableBlock)) return InteractionResult.PASS;
  BonemealableBlock growable = (BonemealableBlock) block;
  if (!growable.isValidBonemealTarget(level, pos, state, level.isClientSide())) return InteractionResult.PASS;
  if (level instanceof ServerLevel server) {
   for (int step = 0; step < 64; step++) {
    BlockState current = server.getBlockState(pos);
    Block currentBlock = current.getBlock();
    if (!(currentBlock instanceof BonemealableBlock) || currentBlock == Blocks.GRASS_BLOCK) break;
    BonemealableBlock g = (BonemealableBlock) currentBlock;
    if (!g.isValidBonemealTarget(server, pos, current, false)) break;
    g.performBonemeal(server, server.random, pos, current);
    if (server.getBlockState(pos) == current) break;
   }
   server.levelEvent(1505, pos, 0);
  }
  return InteractionResult.sidedSuccess(level.isClientSide());
 }
}
