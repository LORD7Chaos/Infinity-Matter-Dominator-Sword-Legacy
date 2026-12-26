package com.lord.waa.entity;

import com.lord.waa.registry.ModDamageTypes;
import com.lord.waa.registry.ModEntities;
import com.lord.waa.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class EntityNakrothArrow extends AbstractArrow implements ItemSupplier {
 private boolean powerful;

 public EntityNakrothArrow(EntityType<? extends EntityNakrothArrow> type, Level level) { super(type, level); }

 public EntityNakrothArrow(Level level, LivingEntity shooter, boolean powerful) {
  super(ModEntities.NAKROTH_ORB.get(), shooter, level);
  this.powerful = powerful;
  this.pickup = Pickup.DISALLOWED;
  this.setBaseDamage(1.0D);
 }

 @Override protected ItemStack getPickupItem() { return ItemStack.EMPTY; }
 @Override public ItemStack getItem() { return new ItemStack(ModItems.get("nakroth_orb")); }

 @Override
 protected void doPostHurtEffects(LivingEntity living) {
  super.doPostHurtEffects(living);
  living.invulnerableTime = 0;
  living.hurt(ModDamageTypes.nakroth(this.level(), this, this.getOwner()),
      (powerful ? 80.0F : 32.0F) * EntityNakroth.DAMAGE_MULTIPLIER);
  int level = powerful ? 2 : 0;
  living.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, level));
  living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, level));
  living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, level));
  if (powerful) living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
 }

 @Override
 public void tick() {
  super.tick();
  if (!this.level().isClientSide() && (this.inGround || this.tickCount > 200)) this.discard();
 }

 @Override public void addAdditionalSaveData(CompoundTag c) { super.addAdditionalSaveData(c); c.putBoolean("Powerful", powerful); }
 @Override public void readAdditionalSaveData(CompoundTag c) { super.readAdditionalSaveData(c); powerful = c.getBoolean("Powerful"); }
}
