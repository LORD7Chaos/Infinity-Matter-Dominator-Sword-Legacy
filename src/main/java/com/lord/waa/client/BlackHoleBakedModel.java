package com.lord.waa.client;

import javax.vecmath.Matrix4f;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraftforge.client.model.BakedModelWrapper;
import org.apache.commons.lang3.tuple.Pair;

public final class BlackHoleBakedModel extends BakedModelWrapper<IBakedModel> {
 public BlackHoleBakedModel(IBakedModel original) { super(original); }

 @Override
 public boolean isBuiltInRenderer() { return true; }

 @Override
 public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
  Pair<? extends IBakedModel, Matrix4f> parent = originalModel.handlePerspective(type);
  return Pair.of(this, parent.getRight());
 }
}
