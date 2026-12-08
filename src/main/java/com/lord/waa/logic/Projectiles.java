package com.lord.waa.logic;

import com.lord.waa.config.WaaConfig;
import com.lord.waa.entity.EntityWaaArrow;
import com.lord.waa.registry.ModEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Projectiles {
 private Projectiles() {}
 public static final int BULLET = 0, DESTROYER_OF_CHUNIBYO = 1, DIVINE_ARROW = 2, DIVINE_POWER = 3, EVOLVED_DIVINE_P = 4,
   ANNIHILATOR = 5, DESTROYER = 6, MATTER_ARROW = 7, GRENADE = 8;
 public static final String[] ITEM = {"chunibyo_bullet", "destroyer_of_chunibyo", "divine_arrow", "divinepower", "evolved_divine_p",
   "infinity_annihilator", "infinity_destroyer", "infinitymatterarrow", "infinitymattergrenade"};

 public static void shoot(Level w, LivingEntity shooter, int kind, float power, double damage, int knockback) {
  if (w.isClientSide()) return;
  EntityWaaArrow a = new EntityWaaArrow(w, shooter, kind);
  Vec3 look = shooter.getLookAngle();
  a.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
  a.shoot(look.x, look.y, look.z, power * 2.0F, 0.0F);
  a.setBaseDamage(damage);
  a.setKnockback(knockback);
  a.pickup = AbstractArrow.Pickup.DISALLOWED;
  w.addFreshEntity(a);
 }

 public static void hitEntity(int kind, EntityWaaArrow arrow, Entity hit, LivingEntity shooter) {
  Level w = arrow.level();
  if (w.isClientSide()) return;
  double x = hit.getX(), y = hit.getY(), z = hit.getZ();
  switch (kind) {
   case BULLET:
    Fx.void3(hit); Fx.hp0(hit); Fx.ext(hit); Fx.killReject(hit);
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 5000, null, false)) { Fx.void3(o); Fx.hp0(o); Fx.ext(o); Fx.killReject(o); }
    break;
   case DESTROYER_OF_CHUNIBYO:
    Fx.void2(hit); Fx.ext(hit); Fx.hp0(hit); Fx.killReject(hit);
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 40.5, null, false)) { Fx.void2(o); Fx.ext(o); Fx.hp0(o); Fx.killReject(o); }
    Fx.explode(w, x, y, z, 8.0F, true);
    break;
   case DIVINE_ARROW:
    Fx.void2(hit); Fx.ext(hit); Fx.hp0(hit);
    break;
   case DIVINE_POWER:
    divinePowerBlast(w, x, y, z);
    break;
   case EVOLVED_DIVINE_P:
    Fx.void2(hit);
    break;
   case ANNIHILATOR:
    Fx.void2(hit); Fx.ext(hit); Fx.hp0(hit); Fx.killReject(hit);
    Fx.explode(w, x, y, z, 40.0F, true);
    break;
   case DESTROYER:
    Fx.void2(hit); Fx.ext(hit); Fx.hp0(hit); Fx.killReject(hit);
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 121.5, null, false)) { Fx.void2(o); Fx.ext(o); Fx.hp0(o); Fx.killReject(o); }
    Fx.explode(w, x, y, z, 12.0F, true);
    break;
   case MATTER_ARROW:
    for (int i = 0; i < 5; i++) hit.hurt(w.damageSources().generic(), Float.POSITIVE_INFINITY);
    for (int i = 0; i < 6; i++) hit.hurt(w.damageSources().magic(), Float.POSITIVE_INFINITY);
    Fx.hp0(hit);
    break;
   case GRENADE:
    Fx.hp0(hit); Fx.eff(hit, ModEffects.REJECT.get(), Fx.LONG, 255);
    for (int i = 0; i < 10; i++) hit.hurt(w.damageSources().generic(), Float.POSITIVE_INFINITY);
    if (hit instanceof Player) Fx.explode(w, x, y, z, 30.0F, true);
    break;
   default: break;
  }
 }

 public static void hitBlock(int kind, EntityWaaArrow arrow, double x, double y, double z, LivingEntity shooter) {
  Level w = arrow.level();
  if (w.isClientSide()) return;
  switch (kind) {
   case BULLET:
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 5000, shooter, true)) { Fx.void3(o); Fx.hp0(o); Fx.ext(o); Fx.killReject(o); }
    Fx.effectAll();
    break;
   case DESTROYER_OF_CHUNIBYO:
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 40.5, null, false)) { Fx.void3(o); Fx.hp0(o); Fx.void3(o); }
    Fx.explode(w, x, y, z, 8.0F, true);
    break;
   case DIVINE_ARROW:
    Fx.explode(w, x, y, z, 8.0F, false);
    Fx.lightning(w, x, y, z, 10);
    break;
   case DIVINE_POWER:
    divinePowerBlast(w, x, y, z);
    break;
   case ANNIHILATOR:
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 5000, null, false)) { Fx.void3(o); Fx.hp0(o); Fx.void3(o); Fx.killReject(o); }
    Fx.explode(w, x, y, z, 40.0F, true);
    Fx.lightning(w, x, y, z, 5);
    break;
   case DESTROYER:
    for (LivingEntity o : Fx.nearLiving(w, x, y, z, 121.5, null, false)) { Fx.void3(o); Fx.killReject(o); Fx.hp0(o); }
    Fx.explode(w, x, y, z, 12.0F, true);
    break;
   case GRENADE:
    Fx.explode(w, x, y, z, 40.0F, true);
    break;
   default: break;
  }
 }

 private static void divinePowerBlast(Level w, double x, double y, double z) {
  Fx.explode(w, x, y, z, 40.0F, true);
  for (Entity o : Fx.near(w, x, y, z, 50)) o.hurt(w.damageSources().generic(), Float.POSITIVE_INFINITY);
  Fx.lightning(w, x, y, z, 8);
 }

 public static void flightTick(int kind, EntityWaaArrow arrow) {
  if (arrow.level().isClientSide()) return;
  if (kind == MATTER_ARROW) arrow.setNoGravity(true);
  if (kind == GRENADE) {
   arrow.setNoGravity(true);
   if (WaaConfig.grenadeFlightExplosions() && arrow.tickCount % WaaConfig.grenadeFlightInterval() == 0)
    Fx.explode(arrow.level(), arrow.getX(), arrow.getY(), arrow.getZ(), 40.0F, true);
  }
 }
}
