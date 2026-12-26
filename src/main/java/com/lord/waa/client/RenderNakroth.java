package com.lord.waa.client;

import com.lord.waa.Reference;
import com.lord.waa.entity.EntityNakroth;
import com.lord.waa.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class RenderNakroth extends HumanoidMobRenderer<EntityNakroth, HumanoidModel<EntityNakroth>> {
 public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Reference.MOD_ID, "nakroth"), "main");
 private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/entity/nakroth.png");
 private final ItemRenderer itemRenderer;

 /** The texture uses the old 64x32 layout. */
 public static LayerDefinition createLayer() {
  return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 32);
 }

 public RenderNakroth(EntityRendererProvider.Context context) {
  super(context, new HumanoidModel<>(context.bakeLayer(LAYER)), 0.5F);
  this.itemRenderer = context.getItemRenderer();
  this.layers.removeIf(layer -> layer instanceof ItemInHandLayer);
  this.addLayer(new LayerNakrothBlades(this, this.itemRenderer));
 }

 @Override public ResourceLocation getTextureLocation(EntityNakroth entity) { return TEXTURE; }

 @Override
 protected void scale(EntityNakroth entity, PoseStack pose, float partialTick) {
  if (entity.isPowerful()) pose.scale(1.4F, 1.4F, 1.4F);
 }

 @Override
 public void render(EntityNakroth entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
  super.render(entity, yaw, partialTick, pose, buffers, light);
  if (entity.isPowerful() && entity.isAlive()) renderOrbit(entity, partialTick, pose, buffers, light);
 }

 private void renderOrbit(EntityNakroth entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
  ItemStack blade = new ItemStack(ModItems.get("nakroth_blade"));
  int count = EntityNakroth.POWERFUL_ORBIT_BLADES;
  double size = 1.4D;
  double time = entity.tickCount + partialTick;
  for (int i = 0; i < count; i++) {
   double angle = time * 0.085D + i * Math.PI * 2.0D / count;
   pose.pushPose();
   pose.translate(Math.cos(angle) * EntityNakroth.ORBIT_RADIUS * size,
       1.12D * size + Math.sin(time * 0.085D + i * 2.2D) * 0.12D,
       Math.sin(angle) * EntityNakroth.ORBIT_RADIUS * size);
   pose.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(-angle) + 90.0F));
   pose.mulPose(Axis.XP.rotationDegrees(90.0F));
   pose.scale(2.0F, 2.0F, 2.0F);
   itemRenderer.renderStatic(blade, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), 0);
   pose.popPose();
  }
 }
}
