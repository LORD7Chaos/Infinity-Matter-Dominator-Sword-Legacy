package com.lord.waa.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = "waa")
public final class NakrothGuard {
 private NakrothGuard() {}
 private static final Map<UUID, EntityNakroth> LIVE = new HashMap<UUID, EntityNakroth>();

 private static final String GRACE_TAG = "WaaNakrothGraceUntil";
 private static final int GRACE_TICKS = 15 * 20;

 static boolean hasGrace(EntityPlayer player) {
  return player.getEntityData().getLong(GRACE_TAG) > player.world.getTotalWorldTime();
 }

 private static void grantGrace(EntityPlayer player) {
  player.getEntityData().setLong(GRACE_TAG, player.world.getTotalWorldTime() + GRACE_TICKS);
 }

 @SubscribeEvent
 public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) { grantGrace(event.player); }

 @SubscribeEvent
 public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) { grantGrace(event.player); }

 @SubscribeEvent(priority = EventPriority.HIGHEST)
 public static void onAttack(LivingAttackEvent event) {
  if (event.getEntityLiving() instanceof EntityPlayer && event.getSource().getTrueSource() instanceof EntityNakroth
      && hasGrace((EntityPlayer) event.getEntityLiving())) event.setCanceled(true);
 }

 static void track(EntityNakroth boss) { LIVE.put(boss.getUniqueID(), boss); }

 @SubscribeEvent
 public static void onWorldTick(TickEvent.WorldTickEvent event) {
  if (event.phase != TickEvent.Phase.END || event.world.isRemote || LIVE.isEmpty()) return;
  World world = event.world;
  for (EntityNakroth boss : new ArrayList<EntityNakroth>(LIVE.values())) {
   if (boss.world != world) continue;
   if (boss.isDefeated() || world.getChunkProvider().getLoadedChunk(
       MathHelper.floor(boss.posX) >> 4, MathHelper.floor(boss.posZ) >> 4) == null) {
    LIVE.remove(boss.getUniqueID());
   } else if (boss.isDead || !world.loadedEntityList.contains(boss)) {
    restore(world, boss);
   }
  }
 }

 private static void restore(World world, EntityNakroth old) {
  NBTTagCompound data = old.writeToNBT(new NBTTagCompound());
  old.discard();
  world.removeEntityDangerously(old);
  EntityNakroth copy = old.isPowerful() ? new EntityNakrothPowerful(world) : new EntityNakroth(world);
  copy.readFromNBT(data);
  copy.restoreHealth(old.trustedHealth());
  copy.forceSpawn = true;
  LIVE.put(copy.getUniqueID(), copy);
  world.spawnEntity(copy);
 }

 @SubscribeEvent
 public static void onWorldUnload(WorldEvent.Unload event) {
  for (Iterator<EntityNakroth> it = LIVE.values().iterator(); it.hasNext();) {
   if (it.next().world == event.getWorld()) it.remove();
  }
 }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void onDrops(LivingDropsEvent event) {
  if (event.getEntityLiving() instanceof EntityNakroth) event.getDrops().clear();
 }
}
