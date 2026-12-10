package com.lord.waa.logic;

import com.lord.waa.registry.ModItems;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = "waa")
public final class FinalChaoticSwordOrbitDamage {
 private static final double RADIUS = 1.35D;
 private static final double SPIN_SPEED = 0.085D;
 private static final double FULL_TURN = Math.PI * 2.0D;
 private static final double HALF_WIDTH = 0.65D;
 private static final double HALF_HEIGHT = 0.35D;
 private static final double MAX_DAMAGE = 5_000_000_000_000.0D;
 private static final long HIT_COOLDOWN = 10L;
 private static final Map<EntityLivingBase, Long> LAST_HIT = new WeakHashMap<EntityLivingBase, Long>();

 private FinalChaoticSwordOrbitDamage() {}

 private static float randomDamage(World world) {
  return (float) (1.0D + world.rand.nextDouble() * (MAX_DAMAGE - 1.0D));
 }

 @SubscribeEvent
 public static void onLivingHurt(LivingHurtEvent event) {
  if (event.getEntityLiving().world.isRemote) return;
  Entity source = event.getSource().getTrueSource();
  if (!(source instanceof EntityPlayer) || event.getSource().getImmediateSource() != source) return;
  EntityPlayer player = (EntityPlayer) source;
  Item original = ModItems.get("final_chaotic_matter_sword");
  Item merged = ModItems.get("chaotic_infinity_matter_dominator_sword");
  if (player.getHeldItemMainhand().getItem() != original && player.getHeldItemMainhand().getItem() != merged) return;
  event.setAmount(randomDamage(player.world));
 }

 @SubscribeEvent
 public static void playerTick(TickEvent.PlayerTickEvent event) {
  if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
  EntityPlayer player = event.player;
  if (!player.isEntityAlive() || player.isSpectator()) return;
  Item merged = ModItems.get("chaotic_infinity_matter_dominator_sword");
  Item original = ModItems.get("final_chaotic_matter_sword");
  Item sword = (merged != null && (player.getHeldItemMainhand().getItem() == merged || player.getHeldItemOffhand().getItem() == merged)) ? merged : original;
  if (sword == null || (player.getHeldItemMainhand().getItem() != sword && player.getHeldItemOffhand().getItem() != sword)) return;
  int count = sword == merged ? 6 : 3;

  double time = player.ticksExisted;
  long worldTime = player.world.getTotalWorldTime();
  DamageSource source = DamageSource.causePlayerDamage(player);
  for (int i = 0; i < count; i++) {
   double angle = time * SPIN_SPEED + i * FULL_TURN / count;
   double x = player.posX + Math.cos(angle) * RADIUS;
   double y = player.posY + 1.12D + Math.sin(time * 0.085D + i * 2.2D) * 0.12D;
   double z = player.posZ + Math.sin(angle) * RADIUS;
   AxisAlignedBB hitbox = new AxisAlignedBB(x - HALF_WIDTH, y - HALF_HEIGHT, z - HALF_WIDTH,
                                            x + HALF_WIDTH, y + HALF_HEIGHT, z + HALF_WIDTH);
   List<EntityLivingBase> targets = player.world.getEntitiesWithinAABB(EntityLivingBase.class, hitbox);
   for (EntityLivingBase target : targets) {
    if (target == player || !target.isEntityAlive()) continue;
    Long lastHit = LAST_HIT.get(target);
    if (lastHit != null && worldTime >= lastHit && worldTime - lastHit < HIT_COOLDOWN) continue;
    if (target.attackEntityFrom(source, randomDamage(player.world))) LAST_HIT.put(target, worldTime);
   }
  }
 }
}
