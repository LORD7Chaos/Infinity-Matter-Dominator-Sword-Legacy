package com.lord.waa.block;

import com.lord.waa.Reference;
import com.lord.waa.entity.EntityChaoticDragon;
import com.lord.waa.registry.ModTabs;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ChaoticDragonRitualStone extends Block {
 public ChaoticDragonRitualStone() {
  super(Material.ROCK);
  setRegistryName(Reference.MOD_ID, "chaotic_dragon_ritual_stone");
  setTranslationKey(Reference.MOD_ID + ".chaotic_dragon_ritual_stone");
  setHardness(6.0F);
  setResistance(250.0F);
  setSoundType(SoundType.STONE);
  setHarvestLevel("pickaxe", 2);
  setCreativeTab(ModTabs.TABS[3]);
 }

 @Override
 public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
     EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
  if (hand != EnumHand.MAIN_HAND) return true;
  if (world.isRemote) return true;
  if (world.getBlockState(pos).getBlock() != this) return true;
  world.setBlockToAir(pos);
  double x = pos.getX() + 0.5D;
  double y = pos.getY() + 0.5D;
  double z = pos.getZ() + 0.5D;
  world.newExplosion(null, x, y, z, 2.5F, false, false);
  double spawnY = Math.min(world.getActualHeight() - 12.0D, y + 14.0D);
  EntityChaoticDragon dragon = new EntityChaoticDragon(world);
  dragon.setLocationAndAngles(x, spawnY, z, player.rotationYaw, 0.0F);
  dragon.getPhaseManager().setPhase(net.minecraft.entity.boss.dragon.phase.PhaseList.CHARGING_PLAYER);
  dragon.getPhaseManager().getPhase(net.minecraft.entity.boss.dragon.phase.PhaseList.CHARGING_PLAYER)
      .setTarget(new net.minecraft.util.math.Vec3d(player.posX, player.posY + 2.0D, player.posZ));
  world.spawnEntity(dragon);
  return true;
 }
}
