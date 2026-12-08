package com.lord.waa.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class WaaConfig {
 private WaaConfig() {}
 public static final ForgeConfigSpec SPEC;
 private static final ForgeConfigSpec.IntValue MAX_AREA_RADIUS, UNLOCK_INTERVAL, EXPL_MAX_RADIUS, EXPL_BLOCKS, EXPL_SCAN, EXPL_JOBS, GRENADE_INTERVAL,
   SHOVEL_BLOCKS, PICK_MAX, PICK_BLOCKS, PICK_DIST;
 private static final ForgeConfigSpec.BooleanValue GRENADE_EXPL, KEEP_INV, EXPL_DROPS, SHOVEL_ON, PICK_ON;

 static {
  ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
  b.push("safety");
  MAX_AREA_RADIUS = b.comment("0 = original radii (no cap).").defineInRange("maxAreaRadius", 0, 0, 100000);
  GRENADE_EXPL = b.comment("Original behaviour: grenade explodes every flight tick.").define("grenadeFlightExplosions", true);
  b.pop();
  b.push("performance");
  UNLOCK_INTERVAL = b.comment("Original = 1 (every tick). 20 is visually identical and far cheaper.").defineInRange("unlockIntervalTicks", 20, 1, 1200);
  b.pop();
  b.push("explosions");
  EXPL_MAX_RADIUS = b.comment("Max radius (blocks) of weapon explosions. Radius = power * 0.9, capped by this.").defineInRange("explosionMaxRadius", 24, 3, 48);
  EXPL_BLOCKS = b.comment("Blocks removed per tick per world.").defineInRange("explosionBlocksPerTick", 4000, 100, 200000);
  EXPL_SCAN = b.comment("Block positions checked per tick per world.").defineInRange("explosionScanPerTick", 30000, 1000, 1000000);
  EXPL_JOBS = b.comment("Max simultaneous weapon explosions per dimension.").defineInRange("explosionMaxJobs", 16, 1, 200);
  EXPL_DROPS = b.comment("Blocks destroyed by weapon explosions drop items (lag).").define("explosionDrops", false);
  GRENADE_INTERVAL = b.comment("Flying grenade explodes every N ticks (1 = original).").defineInRange("grenadeFlightInterval", 5, 1, 100);
  b.pop();
  b.push("crystal_shovel_excavation");
  SHOVEL_ON = b.comment("Excavate a 3x3, 5x5 or 9x9 area with the Crystal Shovel.").define("enabled", true);
  SHOVEL_BLOCKS = b.comment("Extra blocks harvested per player per tick.").defineInRange("blocksPerTick", 8, 1, 81);
  b.pop();
  b.push("crystal_pick_vein");
  PICK_ON = b.comment("Break connected ore veins with the Crystal Pickaxe.").define("enabled", true);
  PICK_MAX = b.comment("Maximum extra ore blocks per vein.").defineInRange("maxBlocks", 64, 1, 1024);
  PICK_BLOCKS = b.comment("Extra blocks harvested per player per tick.").defineInRange("blocksPerTick", 8, 1, 64);
  PICK_DIST = b.comment("Maximum reach of a vein from the first ore block (in each axis).").defineInRange("maxDistance", 12, 1, 32);
  b.pop();
  b.push("gamerules");
  KEEP_INV = b.comment("Original behaviour: keepInventory is forced on.").define("godModeSetsKeepInventory", true);
  b.pop();
  SPEC = b.build();
 }

 public static int maxAreaRadius() { return MAX_AREA_RADIUS.get(); }
 public static boolean grenadeFlightExplosions() { return GRENADE_EXPL.get(); }
 public static int unlockIntervalTicks() { return UNLOCK_INTERVAL.get(); }
 public static boolean godModeSetsKeepInventory() { return KEEP_INV.get(); }
 public static int explosionMaxRadius() { return EXPL_MAX_RADIUS.get(); }
 public static int explosionBlocksPerTick() { return EXPL_BLOCKS.get(); }
 public static int explosionScanPerTick() { return EXPL_SCAN.get(); }
 public static int explosionMaxJobs() { return EXPL_JOBS.get(); }
 public static boolean explosionDrops() { return EXPL_DROPS.get(); }
 public static int grenadeFlightInterval() { return GRENADE_INTERVAL.get(); }
 public static boolean crystalShovelEnabled() { return SHOVEL_ON.get(); }
 public static int crystalShovelBlocksPerTick() { return SHOVEL_BLOCKS.get(); }
 public static boolean crystalPickVeinEnabled() { return PICK_ON.get(); }
 public static int crystalPickMaxBlocks() { return PICK_MAX.get(); }
 public static int crystalPickBlocksPerTick() { return PICK_BLOCKS.get(); }
 public static int crystalPickMaxDistance() { return PICK_DIST.get(); }

 public static double radius(double r) {
  int m = maxAreaRadius();
  return (m > 0 && r > m) ? m : r;
 }
}
