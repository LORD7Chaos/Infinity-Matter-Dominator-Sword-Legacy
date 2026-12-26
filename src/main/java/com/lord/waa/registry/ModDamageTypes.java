package com.lord.waa.registry;

import com.lord.waa.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ModDamageTypes {
 private ModDamageTypes() {}
 public static final ResourceKey<DamageType> NAKROTH =
     ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(Reference.MOD_ID, "nakroth"));

 public static DamageSource nakroth(Level level, Entity direct, Entity cause) {
  return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(NAKROTH), direct, cause);
 }
}
