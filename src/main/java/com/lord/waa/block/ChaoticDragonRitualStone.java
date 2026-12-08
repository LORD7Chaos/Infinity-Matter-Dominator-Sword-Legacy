package com.lord.waa.block;

import com.lord.waa.entity.EntityChaoticDragon;
import com.lord.waa.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public final class ChaoticDragonRitualStone extends Block {
 public ChaoticDragonRitualStone() {
  super(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(6.0F, 250.0F).requiresCorrectToolForDrops());
 }

 @Override
 public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
  if (hand != InteractionHand.MAIN_HAND) return InteractionResult.CONSUME;
  if (level.isClientSide()) return InteractionResult.SUCCESS;
  if (level.getBlockState(pos).getBlock() != this) return InteractionResult.CONSUME;
  level.removeBlock(pos, false);
  double x = pos.getX() + 0.5D, y = pos.getY() + 0.5D, z = pos.getZ() + 0.5D;
  level.explode(null, x, y, z, 2.5F, false, Level.ExplosionInteraction.NONE);
  double spawnY = Math.min(level.getMaxBuildHeight() - 12.0D, y + 14.0D);
  EntityChaoticDragon dragon = new EntityChaoticDragon(ModEntities.CHAOTIC_DRAGON.get(), level);
  dragon.moveTo(x, spawnY, z, player.getYRot(), 0.0F);
  dragon.startChargeAt(player);
  level.addFreshEntity(dragon);
  return InteractionResult.SUCCESS;
 }
}
