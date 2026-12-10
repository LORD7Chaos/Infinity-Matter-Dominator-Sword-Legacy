package com.lord.waa.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

@Mod.EventBusSubscriber(modid = "waa", value = Side.CLIENT)
public final class FinalChaoticRedLightningRenderer {
 private static final int BOLT_COUNT = 10;
 private static final int SEGMENTS = 12;
 private static final long DURATION_TICKS = 14L;
 private static final int MAX_EFFECTS = 100;
 private static final List<Flash> ACTIVE = new ArrayList<Flash>();
 private static net.minecraft.world.World activeWorld;

 private FinalChaoticRedLightningRenderer() {}

 public static void add(double sx, double sy, double sz, double tx, double ty, double tz, long seed, boolean white) {
  Minecraft mc = Minecraft.getMinecraft();
  if (mc.world == null) return;
  if (activeWorld != mc.world) {
   ACTIVE.clear();
   activeWorld = mc.world;
  }
  if (ACTIVE.size() >= MAX_EFFECTS) ACTIVE.remove(0);
  ACTIVE.add(new Flash(new Vec3d(sx, sy, sz), new Vec3d(tx, ty, tz),
      seed, mc.world.getTotalWorldTime(), white));
 }

 @SubscribeEvent
 public static void render(RenderWorldLastEvent event) {
  Minecraft mc = Minecraft.getMinecraft();
  if (mc.world == null || mc.getRenderViewEntity() == null) {
   ACTIVE.clear();
   activeWorld = null;
   return;
  }
  if (mc.world != activeWorld) {
   ACTIVE.clear();
   activeWorld = mc.world;
   return;
  }
  if (ACTIVE.isEmpty()) return;

  long now = mc.world.getTotalWorldTime();
  Iterator<Flash> iter = ACTIVE.iterator();
  while (iter.hasNext()) {
   Flash flash = iter.next();
   if (now < flash.startTick || now - flash.startTick >= DURATION_TICKS) iter.remove();
  }
  if (ACTIVE.isEmpty()) return;

  float partial = event.getPartialTicks();
  Entity camera = mc.getRenderViewEntity();
  double camX = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partial;
  double camY = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partial;
  double camZ = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partial;

  boolean textureEnabled = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
  boolean lightingEnabled = GL11.glIsEnabled(GL11.GL_LIGHTING);
  boolean blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
  boolean lineSmoothEnabled = GL11.glIsEnabled(GL11.GL_LINE_SMOOTH);
  boolean depthWriteEnabled = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
  float previousLineWidth = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
  int blendSrcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
  int blendDstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
  int blendSrcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
  int blendDstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);

  GlStateManager.pushMatrix();
  try {
   GlStateManager.translate(-camX, -camY, -camZ);
   GlStateManager.disableTexture2D();
   GlStateManager.disableLighting();
   GlStateManager.enableBlend();
   GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE,
       GL11.GL_ONE, GL11.GL_ONE);
   GlStateManager.depthMask(false);
   GL11.glEnable(GL11.GL_LINE_SMOOTH);
   for (Flash flash : ACTIVE) {
    float life = (now - flash.startTick + partial) / (float) DURATION_TICKS;
    float alpha = Math.max(0.0F, 1.0F - life);
    for (int i = 0; i < BOLT_COUNT; i++) {
     if (flash.white) {
      drawBolt(flash, i, 4.0F, 0.52F, 0.66F, 0.82F, alpha * 0.38F);
      drawBolt(flash, i, 2.0F, 1.0F, 1.0F, 1.0F, alpha);
     } else {
      drawBolt(flash, i, 4.0F, 0.95F, 0.03F, 0.08F, alpha * 0.40F);
      drawBolt(flash, i, 2.0F, 1.0F, 0.2F, 0.22F, alpha);
     }
    }
   }
  } finally {
   GL11.glLineWidth(previousLineWidth);
   if (lineSmoothEnabled) GL11.glEnable(GL11.GL_LINE_SMOOTH);
   else GL11.glDisable(GL11.GL_LINE_SMOOTH);
   GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   GlStateManager.depthMask(depthWriteEnabled);
   GlStateManager.tryBlendFuncSeparate(blendSrcRgb, blendDstRgb,
       blendSrcAlpha, blendDstAlpha);
   if (blendEnabled) GlStateManager.enableBlend();
   else GlStateManager.disableBlend();
   if (lightingEnabled) GlStateManager.enableLighting();
   else GlStateManager.disableLighting();
   if (textureEnabled) GlStateManager.enableTexture2D();
   else GlStateManager.disableTexture2D();
   GlStateManager.popMatrix();
  }
 }

 private static void drawBolt(Flash flash, int number, float lineWidth,
                              float red, float green, float blue, float alpha) {
  Random random = new Random(flash.seed ^ (0x9E3779B97F4A7C15L * (number + 1L)));
  double dx = flash.end.x - flash.start.x;
  double dy = flash.end.y - flash.start.y;
  double dz = flash.end.z - flash.start.z;
  double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
  if (length < 0.001D) return;
  Vec3d forward = new Vec3d(dx / length, dy / length, dz / length);
  Vec3d reference = Math.abs(forward.y) < 0.9D ? new Vec3d(0.0D, 1.0D, 0.0D) : new Vec3d(1.0D, 0.0D, 0.0D);
  Vec3d right = forward.crossProduct(reference).normalize();
  Vec3d up = forward.crossProduct(right).normalize();
  double phase = number * Math.PI * 2.0D / BOLT_COUNT;
  double fan = 0.13D;
  double sx = flash.start.x + (Math.cos(phase) * right.x + Math.sin(phase) * up.x) * fan;
  double sy = flash.start.y + (Math.cos(phase) * right.y + Math.sin(phase) * up.y) * fan;
  double sz = flash.start.z + (Math.cos(phase) * right.z + Math.sin(phase) * up.z) * fan;
  double ex = flash.end.x + (random.nextDouble() - 0.5D) * 0.45D;
  double ey = flash.end.y + (random.nextDouble() - 0.5D) * 0.65D;
  double ez = flash.end.z + (random.nextDouble() - 0.5D) * 0.45D;

  GL11.glLineWidth(lineWidth);
  GlStateManager.color(red, green, blue, alpha);
  GL11.glBegin(GL11.GL_LINE_STRIP);
  for (int segment = 0; segment <= SEGMENTS; segment++) {
   double t = segment / (double) SEGMENTS;
   double envelope = Math.sin(Math.PI * t);
   double offsetA = (random.nextDouble() - 0.5D) * envelope * 0.58D;
   double offsetB = (random.nextDouble() - 0.5D) * envelope * 0.58D;
   GL11.glVertex3d(
       sx + (ex - sx) * t + right.x * offsetA + up.x * offsetB,
       sy + (ey - sy) * t + right.y * offsetA + up.y * offsetB,
       sz + (ez - sz) * t + right.z * offsetA + up.z * offsetB);
  }
  GL11.glEnd();
 }

 private static final class Flash {
  private final Vec3d start, end;
  private final long seed, startTick;
  private final boolean white;
  private Flash(Vec3d start, Vec3d end, long seed, long startTick, boolean white) {
   this.start = start; this.end = end; this.seed = seed; this.startTick = startTick;
   this.white = white;
  }
 }
}
