package com.lord.waa.client;

import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public final class BlackHoleItemRenderer extends TileEntityItemStackRenderer {
 private static final int ANGLES = 96;
 private static final int RINGS = 18;
 private final int tier;

 public BlackHoleItemRenderer(int tier) { this.tier = tier; }

 @Override
 public void renderByItem(ItemStack stack) {
  if (stack.isEmpty()) return;
  double time = System.currentTimeMillis() * 0.001D;
  float scale = 0.70F + tier * 0.12F;
  GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
  GL11.glPushMatrix();
  try {
   GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   GL11.glScalef(scale, scale, scale);
   GL11.glDisable(GL11.GL_TEXTURE_2D);
   GL11.glDisable(GL11.GL_LIGHTING);
   GL11.glDisable(GL11.GL_CULL_FACE);
   GL11.glDisable(GL11.GL_ALPHA_TEST);
   GL11.glEnable(GL11.GL_BLEND);
   GL11.glShadeModel(GL11.GL_SMOOTH);
   GL11.glEnable(GL11.GL_DEPTH_TEST);
   GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
   GL11.glDepthMask(false);
   halo(time);
   GL11.glDepthMask(true);
   eventHorizon(0.205F);

   GL11.glPushMatrix();
   try {
    GL11.glRotatef(68.0F, 1.0F, 0.0F, 0.0F);
    GL11.glRotatef(12.0F, 0.0F, 0.0F, 1.0F);
    GL11.glDepthMask(false);
    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
    accretionDisk(time);
   } finally {
    GL11.glPopMatrix();
   }

   GL11.glDisable(GL11.GL_DEPTH_TEST);
   GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
   photonRing(time);
   lensingArc(true, time);
   lensingArc(false, time);
  } finally {
   GL11.glPopMatrix();
   GL11.glPopAttrib();
  }
 }

 private void eventHorizon(float radius) {
  for (int lat = 0; lat < 24; lat++) {
   double phi0 = -Math.PI * 0.5D + Math.PI * lat / 24.0D;
   double phi1 = -Math.PI * 0.5D + Math.PI * (lat + 1) / 24.0D;
   GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
   for (int lon = 0; lon <= 48; lon++) {
    double theta = Math.PI * 2.0D * lon / 48.0D;
    spherePoint(radius, phi0, theta);
    spherePoint(radius, phi1, theta);
   }
   GL11.glEnd();
  }
 }

 private void spherePoint(double radius, double phi, double theta) {
  float shade = (float)(0.003D + 0.010D * Math.max(0.0D, Math.cos(phi) * Math.cos(theta)));
  GL11.glColor4f(shade, shade, shade + 0.002F, 1.0F);
  GL11.glVertex3d(radius * Math.cos(phi) * Math.cos(theta),
      radius * Math.sin(phi), radius * Math.cos(phi) * Math.sin(theta));
 }

 private void halo(double time) {
  GL11.glDisable(GL11.GL_DEPTH_TEST);
  for (int i = 0; i < 12; i++) {
   double inner = 0.20D + i * 0.026D;
   double outer = inner + 0.045D;
   float a = (float)(0.22D * (1.0D - i / 12.0D));
   GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
   for (int j = 0; j <= 96; j++) {
    double angle = j * Math.PI * 2.0D / 96.0D;
    double pulse = 0.82D + 0.18D * Math.sin(time * 1.7D + angle * 3.0D + i * 0.6D);
    GL11.glColor4f(0.28F, 0.11F, 0.03F, (float)(a * pulse));
    GL11.glVertex3d(Math.cos(angle) * inner, Math.sin(angle) * inner, -0.21D);
    GL11.glColor4f(0.08F, 0.03F, 0.01F, (float)(a * 0.50D * pulse));
    GL11.glVertex3d(Math.cos(angle) * outer, Math.sin(angle) * outer, -0.21D);
   }
   GL11.glEnd();
  }
  GL11.glEnable(GL11.GL_DEPTH_TEST);
 }

 private void accretionDisk(double time) {
  double spin = time * (1.05D + tier * 0.28D);
  for (int strip = 0; strip < RINGS; strip++) {
   double r0 = 0.225D + strip * (0.245D / RINGS);
   double r1 = 0.225D + (strip + 1) * (0.245D / RINGS);
   GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
   for (int segment = 0; segment <= ANGLES; segment++) {
    double angle = Math.PI * 2.0D * segment / ANGLES;
    diskVertex(r0, angle, spin);
    diskVertex(r1, angle, spin);
   }
   GL11.glEnd();
  }
 }

 private void diskVertex(double radius, double angle, double spin) {
  double innerPeak = Math.exp(-Math.pow((radius - 0.272D) / 0.033D, 2.0D));
  double outerDust = Math.exp(-Math.pow((radius - 0.355D) / 0.095D, 2.0D));
  double doppler = 0.58D + 0.42D * Math.cos(angle - spin * 0.2D);
  double streams = 0.72D + 0.28D * Math.sin(angle * 9.0D - spin * 4.4D + radius * 82.0D);
  double heat = innerPeak * 1.10D + outerDust * 0.34D;
  double bright = heat * doppler * streams;
  GL11.glColor4f(
      (float)Math.min(1.0D, bright * 1.45D),
      (float)Math.min(1.0D, bright * (0.58D + innerPeak * 0.30D)),
      (float)Math.min(0.52D, bright * (0.10D + innerPeak * 0.11D)),
      (float)Math.min(1.0D, 0.30D + heat * 0.72D));
  double warp = 0.008D * Math.sin(angle * 6.0D + spin * 2.0D + radius * 45.0D);
  GL11.glVertex3d(radius * Math.cos(angle), warp, radius * Math.sin(angle));
 }

 private void photonRing(double time) {
  for (int pass = 0; pass < 3; pass++) {
   float width = pass == 0 ? 7.5F : pass == 1 ? 4.2F : 1.8F;
   GL11.glLineWidth(width);
   GL11.glBegin(GL11.GL_LINE_LOOP);
   for (int i = 0; i < 96; i++) {
    double angle = Math.PI * 2.0D * i / 96.0D;
    double brighterSide = 0.62D + 0.38D * Math.cos(angle - time * 0.12D);
    float a = (float)((pass == 0 ? 0.20D : pass == 1 ? 0.42D : 0.88D) * brighterSide);
    GL11.glColor4f(1.0F, 0.67F, 0.22F, a);
    GL11.glVertex3d(Math.cos(angle) * 0.232D, Math.sin(angle) * 0.232D, 0.028D);
   }
   GL11.glEnd();
  }
 }

 private void lensingArc(boolean upper, double time) {
  for (int pass = 0; pass < 2; pass++) {
   GL11.glLineWidth(pass == 0 ? 6.5F : 2.2F);
   GL11.glBegin(GL11.GL_LINE_STRIP);
   for (int i = 0; i <= 80; i++) {
    double x = -0.315D + 0.630D * i / 80.0D;
    double normalized = x / 0.315D;
    double rise = Math.sqrt(Math.max(0.0D, 1.0D - normalized * normalized));
    double y = (upper ? 1.0D : -1.0D) * (0.245D + 0.078D * rise);
    double side = 0.60D + 0.40D * Math.cos(x * 4.0D - time * 0.23D);
    float a = (float)((pass == 0 ? 0.20D : 0.62D) * side * (upper ? 1.0D : 0.58D));
    GL11.glColor4f(1.0F, 0.56F, 0.14F, a);
    GL11.glVertex3d(x, y, 0.015D);
   }
   GL11.glEnd();
  }
 }
}
