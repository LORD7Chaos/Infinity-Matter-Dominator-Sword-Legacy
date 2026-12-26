package com.lord.waa.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityNakrothArrow extends EntityArrow {
 private boolean powerful;

 public EntityNakrothArrow(World world) { super(world); }

 public EntityNakrothArrow(World world, EntityLivingBase shooter, boolean powerful) {
  super(world, shooter);
  this.powerful = powerful;
  this.pickupStatus = PickupStatus.DISALLOWED;
  this.setDamage(1.0D);
 }

 @Override protected ItemStack getArrowStack() { return ItemStack.EMPTY; }

 @Override
 protected void arrowHit(EntityLivingBase living) {
  super.arrowHit(living);
  living.hurtResistantTime = 0;
  living.attackEntityFrom(DamageSource.causeArrowDamage(this, this.shootingEntity).setDamageBypassesArmor(),
      (powerful ? 80.0F : 32.0F) * EntityNakroth.DAMAGE_MULTIPLIER);
  int level = powerful ? 2 : 0;
  living.addPotionEffect(new PotionEffect(MobEffects.WITHER, 100, level));
  living.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, level));
  living.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 100, level));
  if (powerful) living.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 60, 0));
 }

 @Override
 public void onUpdate() {
  super.onUpdate();
  if (!this.world.isRemote && (this.inGround || this.ticksExisted > 200)) this.setDead();
 }

 @Override public void writeEntityToNBT(NBTTagCompound c) { super.writeEntityToNBT(c); c.setBoolean("Powerful", powerful); }
 @Override public void readEntityFromNBT(NBTTagCompound c) { super.readEntityFromNBT(c); powerful = c.getBoolean("Powerful"); }
}
