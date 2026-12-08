package com.lord.waa.entity;

import com.lord.waa.logic.Projectiles;
import com.lord.waa.registry.ModItems;
import com.lord.waa.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class EntityWaaArrow extends AbstractArrow implements ItemSupplier {
 private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(EntityWaaArrow.class, EntityDataSerializers.INT);

 public EntityWaaArrow(EntityType<? extends EntityWaaArrow> type, Level level) { super(type, level); }

 public EntityWaaArrow(Level level, LivingEntity shooter, int kind) {
  super(ModEntities.ARROW.get(), shooter, level);
  this.entityData.set(KIND, kind);
 }

 @Override protected void defineSynchedData() {
  super.defineSynchedData();
  this.entityData.define(KIND, 0);
 }

 public int kind() { return this.entityData.get(KIND); }

 @Override protected ItemStack getPickupItem() { return ItemStack.EMPTY; }

 @Override
 public ItemStack getItem() {
  int k = Math.max(0, Math.min(Projectiles.ITEM.length - 1, kind()));
  Item item = ModItems.get(Projectiles.ITEM[k]);
  return new ItemStack(item == null ? Items.SNOWBALL : item);
 }

 @Override
 public void tick() {
  super.tick();
  if (!this.level().isClientSide() && !this.isRemoved()) Projectiles.flightTick(kind(), this);
 }

 @Override
 protected void onHitEntity(EntityHitResult result) {
  Entity shooterEntity = this.getOwner();
  if (result.getEntity() == shooterEntity) return;
  super.onHitEntity(result);
  if (this.level().isClientSide()) return;
  LivingEntity shooter = shooterEntity instanceof LivingEntity ? (LivingEntity) shooterEntity : null;
  Projectiles.hitEntity(kind(), this, result.getEntity(), shooter);
  this.discard();
 }

 @Override
 protected void onHitBlock(BlockHitResult result) {
  if (this.level().isClientSide()) { super.onHitBlock(result); return; }
  Entity shooterEntity = this.getOwner();
  LivingEntity shooter = shooterEntity instanceof LivingEntity ? (LivingEntity) shooterEntity : null;
  Projectiles.hitBlock(kind(), this, result.getLocation().x, result.getLocation().y, result.getLocation().z, shooter);
  this.discard();
 }

 @Override public void addAdditionalSaveData(CompoundTag c) { super.addAdditionalSaveData(c); c.putInt("WaaKind", kind()); }
 @Override public void readAdditionalSaveData(CompoundTag c) { super.readAdditionalSaveData(c); this.entityData.set(KIND, c.getInt("WaaKind")); }
}
