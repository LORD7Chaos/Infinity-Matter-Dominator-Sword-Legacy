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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class CrystalOreExcavation {
 private static final Map<UUID, Pending> PENDING = new HashMap<>();
 private static final Map<UUID, Job> JOBS = new HashMap<>();
 private static final Set<UUID> PROCESSING = new HashSet<>();
 private CrystalOreExcavation() {}

 private static final class Pending {
  final Level world; final BlockPos origin; final BlockState original;
  Pending(Level world, BlockPos origin, BlockState original) { this.world = world; this.origin = origin; this.original = original; }
 }

 private static final class Job {
  final Level world; final BlockPos origin; final BlockState original; final Set<ResourceLocation> oreNames;
  final ArrayDeque<BlockPos> queue = new ArrayDeque<>();
  final Set<BlockPos> seen = new HashSet<>();
  int mined;
  Job(Pending pending) {
   this.world = pending.world; this.origin = pending.origin; this.original = pending.original;
   this.oreNames = names(pending.original);
   this.seen.add(origin);
   for (Direction d : Direction.values()) queue.add(origin.relative(d));
  }
 }

 private static Set<ResourceLocation> names(BlockState state) {
  Set<ResourceLocation> found = new HashSet<>();
  state.getTags().forEach(t -> {
   ResourceLocation id = t.location();
   if (id.getNamespace().equals("forge") && id.getPath().startsWith("ores/")) found.add(id);
  });
  return found;
 }

 private static boolean sameOre(Job job, BlockState state) {
  if (state.isAir()) return false;
  if (state == job.original || state.getBlock() == job.original.getBlock()) return true;
  if (job.oreNames.isEmpty()) return false;
  for (ResourceLocation n : names(state)) if (job.oreNames.contains(n)) return true;
  return false;
 }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void onBreak(BlockEvent.BreakEvent event) {
  if (event.getLevel().isClientSide() || event.isCanceled()) return;
  if (!(event.getPlayer() instanceof ServerPlayer)) return;
  ServerPlayer player = (ServerPlayer) event.getPlayer();
  UUID id = player.getUUID();
  if (player.isCreative() || PROCESSING.contains(id) || JOBS.containsKey(id) || PENDING.containsKey(id)) return;
  if (!WaaConfig.crystalPickVeinEnabled()) return;
  ItemStack held = player.getMainHandItem();
  if (held.isEmpty() || held.getItem() != ModItems.get("crystal_pickaxe")) return;
  BlockState state = event.getState();
  if (state.getDestroySpeed(player.level(), event.getPos()) < 0) return;
  if (names(state).isEmpty()) return;
  PENDING.put(id, new Pending(player.level(), event.getPos().immutable(), state));
 }

 @SubscribeEvent
 public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
  if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide() || !(event.player instanceof ServerPlayer)) return;
  ServerPlayer player = (ServerPlayer) event.player;
  UUID id = player.getUUID();
  Pending pending = PENDING.remove(id);
  if (pending != null && pending.world == player.level() && player.level().getBlockState(pending.origin).getBlock() != pending.original.getBlock()) {
   JOBS.put(id, new Job(pending));
  }
  Job job = JOBS.get(id);
  if (job == null) return;
  if (!WaaConfig.crystalPickVeinEnabled() || job.world != player.level() || player.isCreative()) { JOBS.remove(id); return; }
  ItemStack held = player.getMainHandItem();
  if (held.isEmpty() || held.getItem() != ModItems.get("crystal_pickaxe")) { JOBS.remove(id); return; }
  PROCESSING.add(id);
  try {
   int budget = WaaConfig.crystalPickBlocksPerTick();
   int searched = 0;
   int maxDist = WaaConfig.crystalPickMaxDistance();
   while (budget > 0 && searched++ < budget * 24 && !job.queue.isEmpty() && job.mined < WaaConfig.crystalPickMaxBlocks()) {
    BlockPos pos = job.queue.removeFirst();
    if (!job.seen.add(pos)) continue;
    if (Math.abs(pos.getX() - job.origin.getX()) > maxDist || Math.abs(pos.getY() - job.origin.getY()) > maxDist ||
        Math.abs(pos.getZ() - job.origin.getZ()) > maxDist) continue;
    if (!job.world.hasChunkAt(pos)) continue;
    BlockState state = job.world.getBlockState(pos);
    if (!sameOre(job, state)) continue;
    for (Direction d : Direction.values()) job.queue.addLast(pos.relative(d));
    if (state.getDestroySpeed(job.world, pos) < 0 || !job.world.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, held)) continue;
    if (held.isDamageableItem() && held.getDamageValue() >= held.getMaxDamage() - 1) { JOBS.remove(id); return; }
    if (player.gameMode.destroyBlock(pos)) { job.mined++; budget--; }
    if (held.isEmpty() || held.getItem() != ModItems.get("crystal_pickaxe")) { JOBS.remove(id); return; }
   }
  } finally {
   PROCESSING.remove(id);
  }
  if (job.queue.isEmpty() || job.mined >= WaaConfig.crystalPickMaxBlocks()) JOBS.remove(id);
 }

 @SubscribeEvent
 public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
  UUID id = event.getEntity().getUUID();
  PENDING.remove(id); JOBS.remove(id); PROCESSING.remove(id);
 }
}
