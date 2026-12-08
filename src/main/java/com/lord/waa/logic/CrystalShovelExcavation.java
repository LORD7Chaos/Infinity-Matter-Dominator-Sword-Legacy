package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.config.WaaConfig;

import com.lord.waa.registry.ModItems;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class CrystalShovelExcavation {
 private static final Map<UUID, Integer> SIZES = new HashMap<>();
 private static final Map<UUID, Pending> PENDING = new HashMap<>();
 private static final Map<UUID, Job> JOBS = new HashMap<>();
 private static final Set<UUID> PROCESSING = new HashSet<>();
 private CrystalShovelExcavation() {}

 private static final class Pending {
  final Level world; final BlockPos origin; final BlockState state; final Direction side; final int size;
  Pending(Level world, BlockPos origin, BlockState state, Direction side, int size) {
   this.world = world; this.origin = origin; this.state = state; this.side = side; this.size = size;
  }
 }

 private static final class Job {
  final Level world;
  final ArrayDeque<BlockPos> positions = new ArrayDeque<>();
  Job(Pending pending) {
   world = pending.world;
   int radius = pending.size / 2;
   for (int a = -radius; a <= radius; a++) {
    for (int b = -radius; b <= radius; b++) {
     BlockPos p;
     if (pending.side.getAxis() == Direction.Axis.Y) p = pending.origin.offset(a, 0, b);
     else if (pending.side.getAxis() == Direction.Axis.X) p = pending.origin.offset(0, a, b);
     else p = pending.origin.offset(a, b, 0);
     if (!p.equals(pending.origin)) positions.addLast(p);
    }
   }
  }
 }

 public static boolean isShovelBlock(BlockState state) { return state.is(BlockTags.MINEABLE_WITH_SHOVEL); }

 public static void changeSize(ServerPlayer player, int direction) {
  if (!WaaConfig.crystalShovelEnabled() || direction == 0 ||
      player.getMainHandItem().getItem() != ModItems.get("crystal_shovel") || !player.isShiftKeyDown()) return;
  UUID id = player.getUUID();
  int current = SIZES.containsKey(id) ? SIZES.get(id) : 3;
  int[] options = {3, 5, 9};
  int index = current == 9 ? 2 : current == 5 ? 1 : 0;
  index = (index + (direction > 0 ? 1 : 2)) % 3;
  SIZES.put(id, options[index]);
  player.displayClientMessage(Component.literal("Crystal Shovel: " + options[index] + "x" + options[index]), true);
 }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void onBreak(BlockEvent.BreakEvent event) {
  if (event.getLevel().isClientSide() || event.isCanceled() || !WaaConfig.crystalShovelEnabled()) return;
  if (!(event.getPlayer() instanceof ServerPlayer)) return;
  ServerPlayer player = (ServerPlayer) event.getPlayer();
  UUID id = player.getUUID();
  if (player.isCreative() || PROCESSING.contains(id) || PENDING.containsKey(id) || JOBS.containsKey(id)) return;
  ItemStack held = player.getMainHandItem();
  if (held.isEmpty() || held.getItem() != ModItems.get("crystal_shovel")) return;
  if (!isShovelBlock(event.getState()) || event.getState().getDestroySpeed(player.level(), event.getPos()) < 0) return;
  HitResult hit = player.pick(6.0D, 1.0F, false);
  Direction side;
  if (hit instanceof BlockHitResult && event.getPos().equals(((BlockHitResult) hit).getBlockPos())) side = ((BlockHitResult) hit).getDirection();
  else side = Math.abs(player.getXRot()) > 60 ? Direction.UP : player.getDirection();
  int size = SIZES.containsKey(id) ? SIZES.get(id) : 3;
  PENDING.put(id, new Pending(player.level(), event.getPos().immutable(), event.getState(), side, size));
 }

 @SubscribeEvent
 public static void onTick(TickEvent.PlayerTickEvent event) {
  if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide() || !(event.player instanceof ServerPlayer)) return;
  ServerPlayer player = (ServerPlayer) event.player;
  UUID id = player.getUUID();
  Pending pending = PENDING.remove(id);
  if (pending != null && pending.world == player.level() && player.level().getBlockState(pending.origin) != pending.state) JOBS.put(id, new Job(pending));
  Job job = JOBS.get(id);
  if (job == null) return;
  ItemStack held = player.getMainHandItem();
  if (!WaaConfig.crystalShovelEnabled() || job.world != player.level() || held.isEmpty() ||
      held.getItem() != ModItems.get("crystal_shovel") || player.isCreative()) {
   JOBS.remove(id); return;
  }
  PROCESSING.add(id);
  try {
   int budget = WaaConfig.crystalShovelBlocksPerTick();
   while (budget-- > 0 && !job.positions.isEmpty()) {
    BlockPos pos = job.positions.removeFirst();
    if (!job.world.hasChunkAt(pos)) continue;
    BlockState state = job.world.getBlockState(pos);
    if (!isShovelBlock(state) || state.getDestroySpeed(job.world, pos) < 0 ||
        !job.world.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, held)) continue;
    if (held.isDamageableItem() && held.getDamageValue() >= held.getMaxDamage() - 1) { JOBS.remove(id); return; }
    player.gameMode.destroyBlock(pos);
    if (held.isEmpty() || held.getItem() != ModItems.get("crystal_shovel")) { JOBS.remove(id); return; }
   }
  } finally {
   PROCESSING.remove(id);
  }
  if (job.positions.isEmpty()) JOBS.remove(id);
 }

 @SubscribeEvent
 public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
  UUID id = event.getEntity().getUUID();
  SIZES.remove(id); PENDING.remove(id); JOBS.remove(id); PROCESSING.remove(id);
 }
}
