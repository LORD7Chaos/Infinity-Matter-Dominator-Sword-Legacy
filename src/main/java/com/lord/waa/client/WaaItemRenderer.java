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

  if (id.equals("mini_black_hole") || id.equals("black_hole") || id.equals("big_black_hole")) {
   drawBlackHole(ps, buffer, time, id.equals("mini_black_hole") ? 0 : id.equals("black_hole") ? 1 : 2);
   return;
  }
  ps.pushPose();
  if (gui && starItem) {
   VertexConsumer vc = buffer.getBuffer(RenderType.guiOverlay());
   drawStar(vc, ps, time, id.equals("chaotic_ingot"));
   drawRays(vc, ps, time);
  }
  if (gui && id.equals("chaotic_infinity_matter_dominator_sword")) {
   VertexConsumer vc = buffer.getBuffer(RenderType.guiOverlay());
   drawDarkCircle(vc, ps, time);
   drawDarkRays(vc, ps, time);
   if (buffer instanceof MultiBufferSource.BufferSource batch) batch.endBatch(RenderType.guiOverlay());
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
  boolean originalTransformApplied = id.equals("void_infinity_final_antimatter_black_hole_annihilator_rifle")
    || id.equals("chaotic_infinity_matter_dominator_sword");
  Minecraft.getInstance().getItemRenderer().render(stack,
    originalTransformApplied || gui ? ItemDisplayContext.NONE : ctx, left, ps, buffer, light, overlay, model);
  if (id.equals("void_infinity_final_antimatter_black_hole_annihilator_rifle")) drawVoidRifleRings(ps, buffer, time, ctx);
  ps.popPose();
 }

 private static void drawBlackHole(PoseStack ps, MultiBufferSource buffer, float time, int tier) {
  ps.pushPose();
  ps.translate(0.5F, 0.5F, 0.5F);
  float scale = 0.83F + tier * 0.12F;
  ps.scale(scale, scale, scale);
  VertexConsumer vc = buffer.getBuffer(RenderType.guiOverlay());
  Matrix4f m = ps.last().pose();
  for (int layer = 12; layer >= 0; --layer) {
   float inside = 0.20F + layer * 0.0135F;
   float outside = inside + 0.021F;
   float alpha = 0.25F + (12 - layer) / 12.0F * 0.70F;
   float brilliance = 0.60F + 0.40F * (float) Math.sin(time * 3.0F + layer * 0.28F);
   planarRing(vc, m, inside, outside, 0.015F, 1.0F * brilliance, 0.38F * brilliance, 0.07F, alpha, 0.0F);
  }
  ps.mulPose(Axis.XP.rotationDegrees(65.0F));
  ps.mulPose(Axis.ZP.rotationDegrees(time * 30.0F));
  for (int i = 0; i < 8; ++i) {
   float r = 0.22F + i * 0.03F;
   planarRing(vc, ps.last().pose(), r, r + 0.028F, 0.004F, 0.92F, 0.32F + i * 0.018F, 0.05F, 0.48F, 0.0F);
  }
  ps.mulPose(Axis.ZP.rotationDegrees(-time * 30.0F));
  ps.mulPose(Axis.XP.rotationDegrees(-65.0F));
  disk(vc, ps.last().pose(), 0.205F, -0.008F, 0.007F, 0.005F, 0.012F, 1.0F);
  planarRing(vc, ps.last().pose(), 0.204F, 0.225F, 0.016F, 0.95F, 0.60F, 0.18F, 0.95F, 0.0F);
  ps.popPose();
 }

 private static void drawVoidRifleRings(PoseStack ps, MultiBufferSource buffer, float time, ItemDisplayContext context) {
  VertexConsumer vc = buffer.getBuffer(RenderType.guiOverlay());
  ps.pushPose();
  float ringScale = context == ItemDisplayContext.GUI ? 1.16F : context == ItemDisplayContext.GROUND ? 0.82F : 1.0F;
  ps.scale(ringScale, ringScale, ringScale);
  float[] z = {-0.55F, 0.0F, 0.57F};
  float[] radii = {0.22F, 0.26F, 0.20F};
  float[] speed = {95.0F, -110.0F, 125.0F};
  for (int i = 0; i < z.length; ++i) {
   ps.pushPose();
   ps.translate(0.0F, 0.0F, z[i]);
   ps.mulPose(Axis.ZP.rotationDegrees(time * speed[i]));
   ps.mulPose(Axis.XP.rotationDegrees(12.0F));
   drawVoidRing(vc, ps.last().pose(), time, radii[i], radii[i] + 0.04F, 0.90F, 0.03F, 0.12F);
   ps.popPose();
  }
  ps.pushPose();
  ps.mulPose(Axis.XP.rotationDegrees(90.0F));
  ps.mulPose(Axis.YP.rotationDegrees(10.0F));
  ps.mulPose(Axis.ZP.rotationDegrees(time * 42.0F));
  ps.scale(1.38F, 1.0F, 1.0F);
  drawVoidRing(vc, ps.last().pose(), time, 0.54F, 0.80F, 0.88F, 0.02F, 0.10F);
  ps.popPose();
  ps.popPose();
 }

 private static void drawVoidRing(VertexConsumer vc, Matrix4f m, float time,
                                  float inner, float outer, float opacity, float innerGray, float outerGray) {
  for (int pass = 0; pass < 2; ++pass) {
   float expand = pass == 0 ? 0.06F : 0.0F;
   float alpha = pass == 0 ? opacity * 0.45F : opacity;
   for (int i = 0; i < 96; ++i) {
    double a = i * 2.0D * Math.PI / 96.0D;
    double b = (i + 1) * 2.0D * Math.PI / 96.0D;
    float pulseA = 0.82F + 0.18F * (float) Math.sin(a * 6.0D + time * 6.0D);
    float pulseB = 0.82F + 0.18F * (float) Math.sin(b * 6.0D + time * 6.0D);
    ringQuad(vc, m, inner - expand, outer + expand, a, b,
      innerGray, outerGray, alpha * 0.35F * pulseA, alpha * pulseA,
      alpha * 0.35F * pulseB, alpha * pulseB);
   }
  }
  // In 1.12.2 the outer line is 4.5px and the inner line is 2.8px.
  // On modern Forge the outline is approximated as narrow polygon bands.
  planarRing(vc, m, outer - 0.010F, outer + 0.010F, 0.001F, outerGray, outerGray, outerGray, 0.95F, 0.0F);
  planarRing(vc, m, inner - 0.006F, inner + 0.006F, 0.0015F, 0.11F, 0.12F, 0.15F, 0.96F, 0.0F);
 }

 private static void ringQuad(VertexConsumer vc, Matrix4f m, float inner, float outer,
                              double a, double b, float core, float edge,
                              float innerAlphaA, float outerAlphaA, float innerAlphaB, float outerAlphaB) {
  float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
  float cb = (float) Math.cos(b), sb = (float) Math.sin(b);
  vc.vertex(m, ca * inner, sa * inner, 0.0F).color(core, core, core, innerAlphaA).endVertex();
  vc.vertex(m, ca * outer, sa * outer, 0.0F).color(edge, edge, edge, outerAlphaA).endVertex();
  vc.vertex(m, cb * outer, sb * outer, 0.0F).color(edge, edge, edge, outerAlphaB).endVertex();
  vc.vertex(m, cb * inner, sb * inner, 0.0F).color(core, core, core, innerAlphaB).endVertex();
  vc.vertex(m, cb * inner, sb * inner, 0.0F).color(core, core, core, innerAlphaB).endVertex();
  vc.vertex(m, cb * outer, sb * outer, 0.0F).color(edge, edge, edge, outerAlphaB).endVertex();
  vc.vertex(m, ca * outer, sa * outer, 0.0F).color(edge, edge, edge, outerAlphaA).endVertex();
  vc.vertex(m, ca * inner, sa * inner, 0.0F).color(core, core, core, innerAlphaA).endVertex();
 }

 private static void planarRing(VertexConsumer vc, Matrix4f m, float inner, float outer, float z,
                                float red, float green, float blue, float alpha, float unused) {
  for (int i = 0; i < 96; ++i) {
   double a = i * Math.PI * 2.0D / 96.0D;
   double b = (i + 1) * Math.PI * 2.0D / 96.0D;
   quad(vc, m,
     (float) Math.cos(a) * inner, (float) Math.sin(a) * inner,
     (float) Math.cos(a) * outer, (float) Math.sin(a) * outer,
     (float) Math.cos(b) * outer, (float) Math.sin(b) * outer,
     (float) Math.cos(b) * inner, (float) Math.sin(b) * inner,
     z, red, green, blue, alpha, alpha, alpha, alpha);
  }
 }

 private static void disk(VertexConsumer vc, Matrix4f m, float radius, float z,
                          float red, float green, float blue, float alpha) {
  for (int i = 0; i < 96; ++i) {
   double a = i * Math.PI * 2.0D / 96.0D;
   double b = (i + 1) * Math.PI * 2.0D / 96.0D;
   quad(vc, m, 0.0F, 0.0F,
     (float) Math.cos(a) * radius, (float) Math.sin(a) * radius,
     (float) Math.cos(b) * radius, (float) Math.sin(b) * radius,
     0.0F, 0.0F, z, red, green, blue, alpha, alpha, alpha, alpha);
  }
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

 private static void drawDarkCircle(VertexConsumer vc, PoseStack ps, float time) {
  ps.pushPose();
  ps.translate(0.5F, 0.5F, 0.02F);
  Matrix4f m = ps.last().pose();
  for (int i = 0; i < 64; i++) {
   double a = i * Math.PI * 2.0D / 64.0D;
   double b = (i + 1) * Math.PI * 2.0D / 64.0D;
   float ca = (float) Math.cos(a) * 0.46F, sa = (float) Math.sin(a) * 0.46F;
   float cb = (float) Math.cos(b) * 0.46F, sb = (float) Math.sin(b) * 0.46F;
   vc.vertex(m, 0.0F, 0.0F, 0.0F).color(0.01F, 0.01F, 0.02F, 0.75F).endVertex();
   vc.vertex(m, ca, sa, 0.0F).color(0.12F, 0.12F, 0.15F, 0.15F).endVertex();
   vc.vertex(m, cb, sb, 0.0F).color(0.12F, 0.12F, 0.15F, 0.15F).endVertex();
   vc.vertex(m, 0.0F, 0.0F, 0.0F).color(0.01F, 0.01F, 0.02F, 0.75F).endVertex();
  }
  ps.mulPose(Axis.ZP.rotationDegrees(time * -20.0F));
  m = ps.last().pose();
  for (int i = 0; i < 64; i++) {
   double a = i * Math.PI * 2.0D / 64.0D;
   double b = (i + 1) * Math.PI * 2.0D / 64.0D;
   float shade = 0.16F + 0.11F * (float) (0.5D + 0.5D * Math.sin(a * 2.0D + time * 0.6F));
   ringSegment(vc, m, 0.40F, 0.42F, a, b, shade, shade, shade, 0.90F);
  }
  ps.popPose();
 }

 private static void drawDarkRays(VertexConsumer vc, PoseStack ps, float time) {
  ps.pushPose();
  ps.translate(0.5F, 0.5F, 0.1F);
  ps.mulPose(Axis.ZP.rotationDegrees(time * 8.0F));
  Matrix4f m = ps.last().pose();
  for (float[] ray : RAYS) {
   double angle = Math.toRadians(ray[0]);
   float pulse = 0.55F + 0.45F * (float) Math.sin(time * ray[5] + ray[4]);
   float length = ray[1] * pulse * 0.55F;
   float width = ray[2];
   float shade = (18.0F + 50.0F * (0.5F + 0.5F * (float) Math.sin(time * 1.5F + ray[4]))) / 255.0F;
   float alpha = 220.0F / 255.0F * pulse;
   float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
   float nx = -sin * width, ny = cos * width;
   float sx = cos * 0.015F, sy = sin * 0.015F;
   float tx = cos * length, ty = sin * length;
   quad(vc, m, sx - nx, sy - ny, tx - nx * 0.12F, ty - ny * 0.12F,
     tx + nx * 0.12F, ty + ny * 0.12F, sx + nx, sy + ny, 0.0F,
     shade, shade, Math.min(1.0F, shade + 3.0F / 255.0F), alpha, 0.0F, 0.0F, alpha);
  }
  ps.popPose();
 }

 private static void ringSegment(VertexConsumer vc, Matrix4f m, float inner, float outer,
                                 double a, double b, float r, float g, float blue, float alpha) {
  quad(vc, m,
    (float) Math.cos(a) * outer, (float) Math.sin(a) * outer,
    (float) Math.cos(a) * inner, (float) Math.sin(a) * inner,
    (float) Math.cos(b) * inner, (float) Math.sin(b) * inner,
    (float) Math.cos(b) * outer, (float) Math.sin(b) * outer,
    0.01F, r, g, blue, alpha, alpha, alpha, alpha);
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
