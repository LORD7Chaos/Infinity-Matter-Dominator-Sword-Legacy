package com.lord.waa.client;

import com.lord.waa.entity.EntityNakroth;
import com.lord.waa.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class RenderNakroth extends RenderBiped<EntityNakroth> {
 private static final ResourceLocation TEXTURE = new ResourceLocation("waa", "textures/entity/nakroth.png");

 public RenderNakroth(RenderManager manager) {
  super(manager, new ModelBiped(), 0.5F);
  this.layerRenderers.removeIf(layer -> (Object) layer instanceof LayerHeldItem);
  this.addLayer(new LayerNakrothBlades((ModelBiped) this.mainModel));
 }

 @Override protected ResourceLocation getEntityTexture(EntityNakroth entity) { return TEXTURE; }

 @Override
 protected void preRenderCallback(EntityNakroth entity, float partialTicks) {
  if (entity.isPowerful()) GlStateManager.scale(1.4F, 1.4F, 1.4F);
 }

 @Override
 public void doRender(EntityNakroth entity, double x, double y, double z, float yaw, float partialTicks) {
  super.doRender(entity, x, y, z, yaw, partialTicks);
  if (entity.isPowerful() && entity.isEntityAlive()) renderOrbit(entity, x, y, z, partialTicks);
 }

 private void renderOrbit(EntityNakroth entity, double x, double y, double z, float partialTicks) {
  ItemStack blade = new ItemStack(ModItems.get("nakroth_blade"));
  int count = EntityNakroth.POWERFUL_ORBIT_BLADES;
  double size = 1.4D;
  double time = entity.ticksExisted + partialTicks;
  for (int i = 0; i < count; i++) {
   double angle = time * 0.085D + i * Math.PI * 2.0D / count;
   GlStateManager.pushMatrix();
   GlStateManager.translate(x + Math.cos(angle) * EntityNakroth.ORBIT_RADIUS * size,
       y + 1.12D * size + Math.sin(time * 0.085D + i * 2.2D) * 0.12D,
       z + Math.sin(angle) * EntityNakroth.ORBIT_RADIUS * size);
   GlStateManager.rotate((float) Math.toDegrees(-angle) + 90.0F, 0.0F, 1.0F, 0.0F);
   GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
   GlStateManager.scale(2.0F, 2.0F, 2.0F);
   Minecraft.getMinecraft().getRenderItem().renderItem(blade, ItemCameraTransforms.TransformType.NONE);
   GlStateManager.popMatrix();
  }
 }
}
