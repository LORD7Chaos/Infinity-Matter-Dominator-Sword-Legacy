package com.lord.waa.effect;

import com.lord.waa.logic.Procs;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class WaaEffect extends MobEffect {
 private final String id;

 public WaaEffect(String id) {
  super(MobEffectCategory.BENEFICIAL, 0x000000);
  this.id = id;
 }

 public String id() { return id; }

 @Override public boolean isDurationEffectTick(int duration, int amplifier) { return true; }

 @Override public void applyEffectTick(LivingEntity entity, int amplifier) { Procs.potionTick(id, entity); }

 @Override
 public void addAttributeModifiers(LivingEntity entity, AttributeMap map, int amplifier) {
  super.addAttributeModifiers(entity, map, amplifier);
  Procs.potionStart(id, entity);
 }
}
