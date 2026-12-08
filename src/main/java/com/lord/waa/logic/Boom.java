package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.config.WaaConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class Boom {
 private Boom() {}
 private static final class Job {
  final int cx, cy, cz, limit;
  final float power;
  int next;
  Job(int cx, int cy, int cz, int limit, float power) { this.cx = cx; this.cy = cy; this.cz = cz; this.limit = limit; this.power = power; }
 }
 private static final Map<ResourceKey<Level>, List<Job>> JOBS = new HashMap<>();
 private static final Random RAND = new Random();
 private static long[] table;
 private static int tableRadius;

 private static synchronized long[] table(int radius) {
  if (table != null && tableRadius >= radius) return table;
  int r2 = radius * radius;
  long[] tmp = new long[(int) (4.2D * radius * radius * radius) + 64];
  int n = 0;
  for (int dx = -radius; dx <= radius; dx++) for (int dy = -radius; dy <= radius; dy++) for (int dz = -radius; dz <= radius; dz++) {
   int d2 = dx * dx + dy * dy + dz * dz;
   if (d2 > r2) continue;
   tmp[n++] = ((long) d2 << 24) | ((long) (dx + 128) << 16) | ((long) (dy + 128) << 8) | (long) (dz + 128);
  }
  long[] out = Arrays.copyOf(tmp, n);
  Arrays.sort(out);
  table = out;
  tableRadius = radius;
  return out;
 }
 private static int count(long[] t, double r) {
  long key = ((long) Math.floor(r * r) + 1L) << 24;
  int lo = 0, hi = t.length;
  while (lo < hi) { int mid = (lo + hi) >>> 1; if (t[mid] < key) lo = mid + 1; else hi = mid; }
  return lo;
 }

 public static void explode(Level w, double x, double y, double z, float power) {
  if (!(w instanceof ServerLevel) || power <= 0.0F) return;
  int maxR = WaaConfig.explosionMaxRadius();
  double radius = Math.max(3.0D, Math.min(power * 0.9D, maxR));
  long[] t = table(maxR);
  int cx = (int) Math.floor(x), cy = (int) Math.floor(y), cz = (int) Math.floor(z);
  List<Job> list = JOBS.computeIfAbsent(w.dimension(), k -> new ArrayList<>());
  for (Job j : list) {
   if (j.power >= power) {
    double dx = j.cx - cx, dy = j.cy - cy, dz = j.cz - cz;
    double lim = radius * 0.5D;
    if (dx * dx + dy * dy + dz * dz <= lim * lim) return;
   }
  }
  if (list.size() >= WaaConfig.explosionMaxJobs()) return;
  list.add(new Job(cx, cy, cz, count(t, radius), power));
  effects(w, x, y, z, power, radius);
 }

 private static void effects(Level w, double x, double y, double z, float power, double radius) {
  Fx.sound(w, x, y, z, SoundEvents.GENERIC_EXPLODE, 4.0F, 0.7F);
  Fx.particle(w, ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0.0);
  AABB box = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
  for (LivingEntity e : w.getEntitiesOfClass(LivingEntity.class, box)) {
   double d = Math.sqrt(e.distanceToSqr(x, y, z));
   if (d > radius) continue;
   e.hurt(w.damageSources().explosion((net.minecraft.world.level.Explosion) null), (float) (power * 7.0D * (1.0D - d / radius)) + 1.0F);
  }
 }

 @SubscribeEvent
 public static void onLevelTick(TickEvent.LevelTickEvent e) {
  if (e.phase != TickEvent.Phase.END || e.level.isClientSide()) return;
  List<Job> list = JOBS.get(e.level.dimension());
  if (list == null || list.isEmpty()) return;
  Level level = e.level;
  int scanBudget = WaaConfig.explosionScanPerTick(), breakBudget = WaaConfig.explosionBlocksPerTick();
  long[] t = table;
  boolean drops = WaaConfig.explosionDrops() && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS);
  BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
  Iterator<Job> it = list.iterator();
  while (it.hasNext()) {
   Job j = it.next();
   while (j.next < j.limit && scanBudget > 0 && breakBudget > 0) {
    long k = t[j.next++];
    scanBudget--;
    int y = j.cy + (int) ((k >> 8) & 255L) - 128;
    if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) continue;
    mp.set(j.cx + (int) ((k >> 16) & 255L) - 128, y, j.cz + (int) (k & 255L) - 128);
    if (!level.hasChunkAt(mp)) continue;
    BlockState st = level.getBlockState(mp);
    Block b = st.getBlock();
    if (st.isAir()) continue;
    if (st.getDestroySpeed(level, mp) < 0.0F) continue;
    if (b.getExplosionResistance() > j.power * 10.0F) continue;
    if (drops && RAND.nextFloat() < 1.0F / j.power) Block.dropResources(st, level, mp.immutable());
    level.setBlock(mp.immutable(), Blocks.AIR.defaultBlockState(), 3);
    breakBudget--;
   }
   if (j.next >= j.limit) it.remove();
   if (scanBudget <= 0 || breakBudget <= 0) break;
  }
 }

 @SubscribeEvent
 public static void onLevelUnload(LevelEvent.Unload e) {
  if (!e.getLevel().isClientSide() && e.getLevel() instanceof Level) JOBS.remove(((Level) e.getLevel()).dimension());
 }
}
