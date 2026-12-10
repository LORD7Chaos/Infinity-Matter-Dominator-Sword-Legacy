package com.lord.waa.client;

import com.lord.waa.Reference;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT)
public final class FinalChaoticRedLightningRenderer {
 private static final int BOLT_COUNT = 10;
 private static final int SEGMENTS = 12;
 private static final long DURATION_TICKS = 14L;
 private static final int MAX_EFFECTS = 100;
 private static final List<Flash> ACTIVE = new ArrayList<>();
 private static ClientLevel activeWorld;

 private FinalChaoticRedLightningRenderer() {}

 public static void add(double sx, double sy, double sz, double tx, double ty, double tz, long seed, boolean white) {
  Minecraft mc = Minecraft.getInstance();
  if (mc.level == null) return;
  if (activeWorld != mc.level) { ACTIVE.clear(); activeWorld = mc.level; }
  if (ACTIVE.size() >= MAX_EFFECTS) ACTIVE.remove(0);
  ACTIVE.add(new Flash(new Vec3(sx, sy, sz), new Vec3(tx, ty, tz), seed, mc.level.getGameTime(), white));
 }

 @SubscribeEvent
 public static void render(RenderLevelStageEvent event) {
  if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
  Minecraft mc = Minecraft.getInstance();
  if (mc.level == null) { ACTIVE.clear(); activeWorld = null; return; }
  if (mc.level != activeWorld) { ACTIVE.clear(); activeWorld = mc.level; return; }
  if (ACTIVE.isEmpty()) return;
  long now = mc.level.getGameTime();
  Iterator<Flash> it = ACTIVE.iterator();
  while (it.hasNext()) { Flash f = it.next(); if (now < f.startTick || now - f.startTick >= DURATION_TICKS) it.remove(); }
  if (ACTIVE.isEmpty()) return;

  float partial = event.getPartialTick();
  Camera camera = event.getCamera();
  Vec3 cam = camera.getPosition();
  PoseStack ps = event.getPoseStack();
  MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
  VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
  ps.pushPose();
  ps.translate(-cam.x, -cam.y, -cam.z);
  Matrix4f m = ps.last().pose();
  for (Flash flash : ACTIVE) {
   float life = (now - flash.startTick + partial) / (float) DURATION_TICKS;
   float alpha = Math.max(0.0F, 1.0F - life);
   for (int i = 0; i < BOLT_COUNT; i++) {
    drawBolt(vc, m, flash, i, 0.030F, 0.95F, flash.white ? 0.95F : 0.03F, flash.white ? 1.0F : 0.08F, alpha * 0.40F);
    drawBolt(vc, m, flash, i, 0.012F, 1.0F, flash.white ? 1.0F : 0.2F, flash.white ? 1.0F : 0.22F, alpha);
   }
  }
  ps.popPose();
  buffers.endBatch(RenderType.lightning());
 }

 private static void ribbon(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 side, float r, float g, float bl, float alpha) {
  vc.vertex(m, (float) (a.x - side.x), (float) (a.y - side.y), (float) (a.z - side.z)).color(r, g, bl, alpha).endVertex();
  vc.vertex(m, (float) (a.x + side.x), (float) (a.y + side.y), (float) (a.z + side.z)).color(r, g, bl, alpha).endVertex();
  vc.vertex(m, (float) (b.x + side.x), (float) (b.y + side.y), (float) (b.z + side.z)).color(r, g, bl, alpha).endVertex();
  vc.vertex(m, (float) (b.x - side.x), (float) (b.y - side.y), (float) (b.z - side.z)).color(r, g, bl, alpha).endVertex();
 }

 private static void drawBolt(VertexConsumer vc, Matrix4f m, Flash flash, int number, float halfWidth, float red, float green, float blue, float alpha) {
  Random random = new Random(flash.seed ^ (0x9E3779B97F4A7C15L * (number + 1L)));
  double dx = flash.end.x - flash.start.x, dy = flash.end.y - flash.start.y, dz = flash.end.z - flash.start.z;
  double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
  if (length < 0.001D) return;
  Vec3 forward = new Vec3(dx / length, dy / length, dz / length);
  Vec3 reference = Math.abs(forward.y) < 0.9D ? new Vec3(0.0D, 1.0D, 0.0D) : new Vec3(1.0D, 0.0D, 0.0D);
  Vec3 right = forward.cross(reference).normalize();
  Vec3 up = forward.cross(right).normalize();
  double phase = number * Math.PI * 2.0D / BOLT_COUNT;
  double fan = 0.13D;
  double sx = flash.start.x + (Math.cos(phase) * right.x + Math.sin(phase) * up.x) * fan;
  double sy = flash.start.y + (Math.cos(phase) * right.y + Math.sin(phase) * up.y) * fan;
  double sz = flash.start.z + (Math.cos(phase) * right.z + Math.sin(phase) * up.z) * fan;
  double ex = flash.end.x + (random.nextDouble() - 0.5D) * 0.45D;
  double ey = flash.end.y + (random.nextDouble() - 0.5D) * 0.65D;
  double ez = flash.end.z + (random.nextDouble() - 0.5D) * 0.45D;
  Vec3 sideA = right.scale(halfWidth), sideB = up.scale(halfWidth);
  Vec3 previous = null;
  for (int segment = 0; segment <= SEGMENTS; segment++) {
   double t = segment / (double) SEGMENTS;
   double envelope = Math.sin(Math.PI * t);
   double offsetA = (random.nextDouble() - 0.5D) * envelope * 0.58D;
   double offsetB = (random.nextDouble() - 0.5D) * envelope * 0.58D;
   Vec3 point = new Vec3(sx + (ex - sx) * t + right.x * offsetA + up.x * offsetB,
                         sy + (ey - sy) * t + right.y * offsetA + up.y * offsetB,
                         sz + (ez - sz) * t + right.z * offsetA + up.z * offsetB);
   if (previous != null) {
    ribbon(vc, m, previous, point, sideA, red, green, blue, alpha);
    ribbon(vc, m, previous, point, sideB, red, green, blue, alpha);
   }
   previous = point;
  }
 }

 private static final class Flash {
  private final Vec3 start, end;
  private final long seed, startTick;
  private final boolean white;
  private Flash(Vec3 start, Vec3 end, long seed, long startTick, boolean white) { this.start = start; this.end = end; this.seed = seed; this.startTick = startTick; this.white = white; }
 }
}
