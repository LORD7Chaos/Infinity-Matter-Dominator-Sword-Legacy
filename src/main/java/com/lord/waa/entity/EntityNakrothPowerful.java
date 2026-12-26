package com.lord.waa.entity;

import net.minecraft.world.World;

public class EntityNakrothPowerful extends EntityNakroth {
 public EntityNakrothPowerful(World world) { super(world); }
 @Override public boolean isPowerful() { return true; }
}
