package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class CrystalTreeFelling {
 private static final int MAX_LOGS = 256;
 private static final int MAX_LEAVES = 512;
 private static final Map<UUID, Pending> PENDING = new HashMap<>();
 private static final Set<UUID> PROCESSING = new HashSet<>();
 private CrystalTreeFelling() {}

 private static final class Pending {
  final Level world; final BlockPos origin;
  Pending(Level w, BlockPos pos) { world = w; origin = pos; }
 }

 private static boolean log(BlockState state) { return state.is(BlockTags.LOGS); }
 private static boolean leaves(BlockState state) { return state.is(BlockTags.LEAVES); }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void onBreak(BlockEvent.BreakEvent event) {
  if (event.getLevel().isClientSide() || event.isCanceled()) return;
  if (!(event.getPlayer() instanceof ServerPlayer)) return;
  ServerPlayer player = (ServerPlayer) event.getPlayer();
  if (player.isCreative() || PROCESSING.contains(player.getUUID())) return;
  ItemStack held = player.getMainHandItem();
  if (held.isEmpty() || held.getItem() != ModItems.get("crystal_axe")) return;
  if (!log(event.getState())) return;
  PENDING.put(player.getUUID(), new Pending(player.level(), event.getPos().immutable()));
 }

 @SubscribeEvent
 public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
  if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
  Pending pending = PENDING.remove(event.player.getUUID());
  if (pending == null || pending.world != event.player.level() || !(event.player instanceof ServerPlayer)) return;
  ServerPlayer player = (ServerPlayer) event.player;
  if (log(player.level().getBlockState(pending.origin))) return;
  ItemStack held = player.getMainHandItem();
  if (held.isEmpty() || held.getItem() != ModItems.get("crystal_axe")) return;
  PROCESSING.add(player.getUUID());
  try { fell(player, pending.origin, held); }
  finally { PROCESSING.remove(player.getUUID()); }
 }

 private static void fell(ServerPlayer player, BlockPos origin, ItemStack axe) {
  Level world = player.level();
  ArrayDeque<BlockPos> queue = new ArrayDeque<>();
  Set<BlockPos> found = new HashSet<>();
  List<BlockPos> logs = new ArrayList<>();
  for (BlockPos p : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(1, 1, 1))) {
   if (log(world.getBlockState(p))) queue.add(p.immutable());
  }
  while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
   BlockPos pos = queue.poll();
   if (!found.add(pos) || !world.hasChunkAt(pos) || !log(world.getBlockState(pos))) continue;
   logs.add(pos);
   for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
    if (x == 0 && y == 0 && z == 0) continue;
    BlockPos next = pos.offset(x, y, z);
    if (!found.contains(next) && world.hasChunkAt(next) && log(world.getBlockState(next))) queue.add(next);
   }
  }
  if (logs.isEmpty()) return;
  Set<BlockPos> leafSet = new HashSet<>();
  for (BlockPos logPos : logs) {
   for (BlockPos pos : BlockPos.betweenClosed(logPos.offset(-2, -2, -2), logPos.offset(2, 2, 2))) {
    if (leafSet.size() >= MAX_LEAVES) break;
    if (world.hasChunkAt(pos) && leaves(world.getBlockState(pos))) leafSet.add(pos.immutable());
   }
  }
  if (leafSet.isEmpty()) return;
  logs.sort((a, b) -> Integer.compare(a.getY(), b.getY()));
  for (BlockPos pos : logs) if (!breakOne(player, axe, pos)) return;
  for (BlockPos pos : leafSet) if (!breakOne(player, axe, pos)) return;
 }

 private static boolean breakOne(ServerPlayer player, ItemStack axe, BlockPos pos) {
  if (axe.isEmpty() || axe.getItem() != ModItems.get("crystal_axe")) return false;
  if (axe.isDamageableItem() && axe.getDamageValue() >= axe.getMaxDamage() - 1) return false;
  Level world = player.level();
  if (!world.hasChunkAt(pos)) return true;
  BlockState state = world.getBlockState(pos);
  if (!log(state) && !leaves(state)) return true;
  if (state.getDestroySpeed(world, pos) < 0 || !world.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, axe)) return true;
  if (!MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(world, pos, state, player))) {
   if (world.destroyBlock(pos, true)) axe.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
  }
  return true;
 }
}
