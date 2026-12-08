package com.lord.waa.block;

import com.lord.waa.registry.Specs.BlockSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.core.Direction;

public class WaaBlock extends Block {
 private final BlockSpec spec;

 public WaaBlock(BlockSpec spec) {
  super(props(spec));
  this.spec = spec;
 }

 private static BlockBehaviour.Properties props(BlockSpec s) {
  BlockBehaviour.Properties p = BlockBehaviour.Properties.of()
    .mapColor(s.iron ? MapColor.METAL : MapColor.STONE)
    .sound(s.metal ? SoundType.METAL : SoundType.STONE)
    .strength(s.hardness, s.resistance)
    .lightLevel(state -> s.light);
  if (s.requiresTool) p = p.requiresCorrectToolForDrops();
  if (s.transparent || s.nonOpaque) p = p.noOcclusion();
  return p;
 }

 @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return spec.transparent; }
 @Override public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) { return spec.transparent ? 1.0F : super.getShadeBrightness(state, level, pos); }
 @Override public boolean isSignalSource(BlockState state) { return spec.powered; }
 @Override public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) { return spec.powered ? 15 : 0; }
 @Override public PushReaction getPistonPushReaction(BlockState state) { return spec.noPush ? PushReaction.BLOCK : super.getPistonPushReaction(state); }
}
