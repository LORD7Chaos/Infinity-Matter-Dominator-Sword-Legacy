package com.lord.waa.logic;

import com.lord.waa.config.WaaConfig;
import com.lord.waa.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class Fx {
 private Fx() {}
 public static final float MAXI = (float) Integer.MAX_VALUE;
 public static final int LONG = 1000000;

 public static void void2(Entity e) {
  DamageSource s = e.damageSources().fellOutOfWorld();
  e.hurt(s, Float.POSITIVE_INFINITY);
  e.hurt(s, Float.POSITIVE_INFINITY);
 }
 public static void void3(Entity e) {
  e.hurt(e.damageSources().fellOutOfWorld(), MAXI);
  void2(e);
 }
 public static void generic(Entity e, int times) { for (int i = 0; i < times; i++) e.hurt(e.damageSources().generic(), Float.POSITIVE_INFINITY); }
 public static void magic(Entity e, int times) { for (int i = 0; i < times; i++) e.hurt(e.damageSources().magic(), Float.POSITIVE_INFINITY); }

 public static void hp0(Entity e) { if (e instanceof LivingEntity) ((LivingEntity) e).setHealth(0.0F); }
 public static void ext(Entity e) { e.clearFire(); }
 public static void fall(Entity e) { e.fallDistance = MAXI; }

 public static void setDead(Entity e) {
  if (e instanceof ServerPlayer) ((ServerPlayer) e).kill();
  else if (!(e instanceof Player)) e.discard();
 }

 public static void eff(Entity e, MobEffect p, int duration, int amp) {
  if (e instanceof LivingEntity) ((LivingEntity) e).addEffect(new MobEffectInstance(p, duration, amp, false, false));
 }
 public static void effAmbient(Entity e, MobEffect p, int duration, int amp) {
  if (e instanceof LivingEntity) ((LivingEntity) e).addEffect(new MobEffectInstance(p, duration, amp, true, false));
 }
 public static void unEff(Entity e, MobEffect p) { if (e instanceof LivingEntity && p != null) ((LivingEntity) e).removeEffect(p); }
 public static void killReject(Entity e) {
  eff(e, ModEffects.KILL.get(), LONG, 255);
  eff(e, ModEffects.REJECT.get(), LONG, 255);
 }
 public static void fullKill(Entity e) { ext(e); void2(e); hp0(e); killReject(e); }

 public static List<Entity> near(Level w, double x, double y, double z, double r) {
  r = WaaConfig.radius(r);
  List<Entity> out = new ArrayList<>();
  if (!(w instanceof ServerLevel)) return out;
  List<Entity> all = new ArrayList<>();
  for (Entity e : ((ServerLevel) w).getAllEntities()) all.add(e);
  for (Entity e : all) {
   if (Math.abs(e.getX() - x) <= r && Math.abs(e.getY() - y) <= r && Math.abs(e.getZ() - z) <= r) out.add(e);
  }
  return out;
 }
 public static List<LivingEntity> nearLiving(Level w, double x, double y, double z, double r, Entity except, boolean includePlayers) {
  List<LivingEntity> out = new ArrayList<>();
  for (Entity e : near(w, x, y, z, r)) {
   if (!(e instanceof LivingEntity) || e == except) continue;
   if (!includePlayers && e instanceof Player) continue;
   out.add((LivingEntity) e);
  }
  return out;
 }
 public static List<Entity> allNonPlayers() {
  List<Entity> out = new ArrayList<>();
  MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
  if (server == null) return out;
  for (ServerLevel w : server.getAllLevels()) for (Entity e : w.getAllEntities()) if (!(e instanceof Player)) out.add(e);
  return out;
 }
 public static void effectAll() {
  for (Entity e : allNonPlayers()) if (e instanceof LivingEntity) killReject(e);
 }

 public static void lightning(Level w, double x, double y, double z, int n) {
  for (int i = 0; i < n; i++) {
   LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(w);
   if (bolt == null) return;
   bolt.moveTo(x, y, z);
   bolt.setVisualOnly(true);
   w.addFreshEntity(bolt);
  }
 }
 public static void explode(Level w, double x, double y, double z, float power, boolean destroy) {
  if (w.isClientSide()) return;
  if (destroy) Boom.explode(w, x, y, z, power);
  else w.explode(null, x, y, z, power, false, Level.ExplosionInteraction.NONE);
 }
 public static void particle(Level w, ParticleOptions t, double x, double y, double z, int n, double dx, double dy, double dz, double speed) {
  if (w instanceof ServerLevel) ((ServerLevel) w).sendParticles(t, x, y, z, n, dx, dy, dz, speed);
 }
 public static void sound(Level w, double x, double y, double z, SoundEvent s, float vol, float pitch) {
  if (s != null) w.playSound(null, x, y, z, s, SoundSource.NEUTRAL, vol, pitch);
 }

 public static void xpMax(Player p) {
  if (p.experienceLevel != Integer.MAX_VALUE) {
   p.experienceLevel = Integer.MAX_VALUE;
   p.totalExperience = Integer.MAX_VALUE;
   p.experienceProgress = 0.0F;
  }
 }
 public static void abilities(Player p, boolean allowFlying, boolean allowEdit, boolean disableDamage) {
  boolean changed = false;
  if (allowFlying && !p.getAbilities().mayfly) { p.getAbilities().mayfly = true; changed = true; }
  if (allowEdit && !p.getAbilities().mayBuild) { p.getAbilities().mayBuild = true; changed = true; }
  if (disableDamage) {
   p.getPersistentData().putBoolean(GodProtection.TAG, true);
   changed |= GodProtection.keepTargetable(p);
  }
  if (changed) p.onUpdateAbilities();
 }
}
