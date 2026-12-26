package com.lord.waa.client;

import com.lord.waa.entity.EntityNakroth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;

public class LayerNakrothBlades implements LayerRenderer<EntityNakroth> {
 private static final float DEGREES_PER_TICK = 45.0F;
 private final ModelBiped model;

 public LayerNakrothBlades(ModelBiped model) { this.model = model; }

 @Override
 public void doRenderLayer(EntityNakroth entity, float limbSwing, float limbSwingAmount, float partialTicks,
     float ageInTicks, float netHeadYaw, float headPitch, float scale) {
  spin(entity.getHeldItemMainhand(), EnumHandSide.RIGHT, ageInTicks * DEGREES_PER_TICK);
  spin(entity.getHeldItemOffhand(), EnumHandSide.LEFT, ageInTicks * DEGREES_PER_TICK + 180.0F);
 }

 private void spin(ItemStack stack, EnumHandSide side, float angle) {
  if (stack.isEmpty()) return;
  GlStateManager.pushMatrix();
  model.postRenderArm(0.0625F, side);
  GlStateManager.translate(side == EnumHandSide.RIGHT ? -0.19F : 0.19F, 0.625F, 0.0F);
  GlStateManager.rotate(angle % 360.0F, 1.0F, 0.0F, 0.0F);
  GlStateManager.scale(3.0F, 3.0F, 3.0F);
  GlStateManager.translate(0.0F, 0.2708F, 0.1406F);
  Minecraft.getMinecraft().getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.NONE);
  GlStateManager.popMatrix();
 }

 @Override public boolean shouldCombineTextures() { return false; }
}
