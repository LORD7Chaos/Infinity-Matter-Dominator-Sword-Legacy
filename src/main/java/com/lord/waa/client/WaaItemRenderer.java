package com.lord.waa.client;

import com.lord.waa.Reference;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class WaaItemRenderer extends BlockEntityWithoutLevelRenderer {
 private static final float STAR_RADIUS = 1.2F;
 private static final float INGOT_STAR_SCALE = 1.0F / 1.5F;
 private static final float STAR_SPEED = -24.0F;
 private static final float RAINBOW_SPEED = 3.0F;
 private static final float[][] RAYS = new float[100][6];
 static {
  Random random = new Random(98765L);
  for (int i = 0; i < RAYS.length; ++i) {
   RAYS[i][0] = random.nextFloat() * 360.0F;
   RAYS[i][1] = 0.6F + random.nextFloat();
   RAYS[i][2] = 0.02F + random.nextFloat() * 0.025F;
   RAYS[i][3] = random.nextFloat();
   RAYS[i][4] = random.nextFloat() * (float) (Math.PI * 2.0);
   RAYS[i][5] = 0.5F + random.nextFloat() * 1.5F;
  }
 }

 private final String id;
 private final ResourceLocation baseModel;

 private WaaItemRenderer(String id) {
  super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
  this.id = id;
  this.baseModel = baseModelOf(id);
 }

 public static ResourceLocation baseModelOf(String id) {
  if (id.equals("final_chaotic_matter_block")) return ResourceLocation.tryBuild(Reference.MOD_ID, "block/final_chaotic_matter_block");
  return ResourceLocation.tryBuild(Reference.MOD_ID, "item/" + id + "_base");
 }

 public static WaaItemRenderer forItem(String id) { return new WaaItemRenderer(id); }

 @Override
 public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buffer, int light, int overlay) {
  BakedModel model = Minecraft.getInstance().getModelManager().getModel(baseModel);
  boolean gui = ctx == ItemDisplayContext.GUI;
  float time = (System.currentTimeMillis() % 1000000L) / 1000.0F;
  boolean starItem = id.equals("charged_i_m_dominator") || id.equals("chaotic_ingot");

  ps.pushPose();
  if (gui && starItem) {
   VertexConsumer vc = buffer.getBuffer(RenderType.guiOverlay());
   drawStar(vc, ps, time, id.equals("chaotic_ingot"));
   drawRays(vc, ps, time);
  }
  ps.translate(0.5F, 0.5F, 0.5F);
  if (gui) {
   if (id.equals("charged_i_m_dominator")) {
    float t = time * 1.25F;
    ps.mulPose(Axis.XP.rotationDegrees((float) Math.sin(t) * 9.0F));
    ps.mulPose(Axis.YP.rotationDegrees((float) Math.sin(t) * 3.5F));
    ps.mulPose(Axis.ZP.rotationDegrees((float) Math.cos(t) * 3.5F));
   } else if (id.equals("final_chaotic_matter_ingot") || id.equals("final_chaotic_matter_block")) {
    double t = (System.nanoTime() % 3600000000000L) / 1000000000.0D;
    float x = (float) ((t * 97.0D + Math.sin(t * 1.7D) * 43.0D) % 360.0D);
    float y = (float) ((t * 131.0D + Math.sin(t * 0.83D + 1.0D) * 51.0D) % 360.0D);
    float z = (float) ((t * 173.0D + Math.cos(t * 1.21D) * 39.0D) % 360.0D);
    ps.mulPose(Axis.YP.rotationDegrees(y));
    ps.mulPose(Axis.XP.rotationDegrees(x));
    ps.mulPose(Axis.ZP.rotationDegrees(z));
    ps.scale(0.95F, 0.95F, 0.95F);
   }
  }
  boolean left = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
  Minecraft.getInstance().getItemRenderer().render(stack, gui ? ItemDisplayContext.NONE : ctx, left, ps, buffer, light, overlay, model);
  ps.popPose();
 }

 private static void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, float z,
                          float r, float g, float b, float a, float a2, float a3, float a4) {
  vc.vertex(m, x1, y1, z).color(r, g, b, a).endVertex();
  vc.vertex(m, x2, y2, z).color(r, g, b, a2).endVertex();
  vc.vertex(m, x3, y3, z).color(r, g, b, a3).endVertex();
  vc.vertex(m, x4, y4, z).color(r, g, b, a4).endVertex();

  vc.vertex(m, x4, y4, z).color(r, g, b, a4).endVertex();
  vc.vertex(m, x3, y3, z).color(r, g, b, a3).endVertex();
  vc.vertex(m, x2, y2, z).color(r, g, b, a2).endVertex();
  vc.vertex(m, x1, y1, z).color(r, g, b, a).endVertex();
 }

 private static void drawStar(VertexConsumer vc, PoseStack ps, float time, boolean ingot) {
  ps.pushPose();
  ps.translate(0.5F, 0.5F, 0.0F);
  ps.mulPose(Axis.ZP.rotationDegrees(time * STAR_SPEED));
  if (ingot) ps.scale(INGOT_STAR_SCALE, INGOT_STAR_SCALE, 1.0F);
  Matrix4f m = ps.last().pose();
  float[] xs = new float[8], ys = new float[8];
  int[] order = {0, 3, 6, 1, 4, 7, 2, 5};
  for (int i = 0; i < 8; ++i) {
   double a = i * Math.PI / 4.0 - Math.PI / 2.0;
   xs[i] = (float) Math.cos(a) * STAR_RADIUS;
   ys[i] = (float) Math.sin(a) * STAR_RADIUS;
  }
  for (int i = 0; i < 8; ++i) {
   int a = order[i], c = order[(i + 1) % 8];
   quad(vc, m, 0, 0, xs[a], ys[a], xs[c], ys[c], xs[c], ys[c], 0.0F, 0.06F, 0.05F, 0.12F, 0.35F, 0.35F, 0.35F, 0.35F);
  }
  int col = java.awt.Color.HSBtoRGB((time * RAINBOW_SPEED) % 1.0F, 0.4F, 0.25F);
  float r = ((col >> 16) & 255) / 255.0F, g = ((col >> 8) & 255) / 255.0F, bl = (col & 255) / 255.0F;
  for (int i = 0; i < 8; ++i) {
   int a = order[i], c = order[(i + 1) % 8];
   float dx = xs[c] - xs[a], dy = ys[c] - ys[a];
   float len = (float) Math.sqrt(dx * dx + dy * dy);
   float nx = -dy / len * 0.015F, ny = dx / len * 0.015F;
   quad(vc, m, xs[a] - nx, ys[a] - ny, xs[c] - nx, ys[c] - ny, xs[c] + nx, ys[c] + ny, xs[a] + nx, ys[a] + ny, 0.001F, r, g, bl, 1.0F, 1.0F, 1.0F, 1.0F);
  }
  ps.popPose();
 }

 private static void drawRays(VertexConsumer vc, PoseStack ps, float time) {
  ps.pushPose();
  ps.translate(0.5F, 0.5F, 0.1F);
  ps.mulPose(Axis.ZP.rotationDegrees(time * 8.0F));
  Matrix4f m = ps.last().pose();
  for (float[] ray : RAYS) {
   double angle = Math.toRadians(ray[0]);
   float pulse = 0.55F + 0.45F * (float) Math.sin(time * ray[5] + ray[4]);
   float length = ray[1] * pulse, width = ray[2];
   int color = java.awt.Color.HSBtoRGB((ray[3] + time * 0.08F) % 1.0F, 1.0F, 1.0F);
   float r = ((color >> 16) & 255) / 255.0F, g = ((color >> 8) & 255) / 255.0F, b = (color & 255) / 255.0F;
   float alpha = 0.86F * pulse;
   float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
   float nx = -sin * width, ny = cos * width;
   float sx = cos * 0.015F, sy = sin * 0.015F;
   float tx = cos * length, ty = sin * length;
   quad(vc, m, sx - nx, sy - ny, tx - nx * 0.12F, ty - ny * 0.12F, tx + nx * 0.12F, ty + ny * 0.12F, sx + nx, sy + ny, 0.0F, r, g, b, alpha, 0.0F, 0.0F, alpha);
  }
  ps.popPose();
 }
}
