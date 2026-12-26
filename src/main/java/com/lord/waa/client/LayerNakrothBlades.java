package com.lord.waa.client;

import com.lord.waa.entity.EntityNakroth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Nakroth's held blades spin in his hands, like a laser saber. */
public final class LayerNakrothBlades extends RenderLayer<EntityNakroth, HumanoidModel<EntityNakroth>> {
 private static final float DEGREES_PER_TICK = 45.0F;
 private final ItemRenderer itemRenderer;

 public LayerNakrothBlades(RenderLayerParent<EntityNakroth, HumanoidModel<EntityNakroth>> parent, ItemRenderer itemRenderer) {
  super(parent);
  this.itemRenderer = itemRenderer;
 }

 @Override
 public void render(PoseStack pose, MultiBufferSource buffers, int light, EntityNakroth entity, float limbSwing,
     float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
  spin(pose, buffers, light, entity, entity.getMainHandItem(), HumanoidArm.RIGHT, ageInTicks * DEGREES_PER_TICK);
  spin(pose, buffers, light, entity, entity.getOffhandItem(), HumanoidArm.LEFT, ageInTicks * DEGREES_PER_TICK + 180.0F);
 }

 private void spin(PoseStack pose, MultiBufferSource buffers, int light, EntityNakroth entity, ItemStack stack, HumanoidArm arm, float angle) {
  if (stack.isEmpty()) return;
  pose.pushPose();
  getParentModel().translateToHand(arm, pose);
  pose.translate(arm == HumanoidArm.RIGHT ? -0.19F : 0.19F, 0.625F, 0.0F);
  pose.mulPose(Axis.XP.rotationDegrees(angle % 360.0F));
  pose.scale(3.0F, 3.0F, 3.0F);
  pose.translate(0.0F, 0.2708F, 0.1406F);
  itemRenderer.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), 0);
  pose.popPose();
 }
}
