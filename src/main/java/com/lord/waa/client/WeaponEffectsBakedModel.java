package com.lord.waa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.model.BakedModelWrapper;

public final class WeaponEffectsBakedModel extends BakedModelWrapper<BakedModel> {
 private final boolean guiOnly;

 public WeaponEffectsBakedModel(BakedModel original, boolean guiOnly) {
  super(original);
  this.guiOnly = guiOnly;
 }

 @Override
 public boolean isCustomRenderer() { return true; }

 @Override
 public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
  BakedModel transformed = originalModel.applyTransform(context, poseStack, leftHand);
  return guiOnly && context != ItemDisplayContext.GUI ? transformed : this;
 }
}
