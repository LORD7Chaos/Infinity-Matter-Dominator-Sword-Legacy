package com.lord.waa.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public final class VoidRifleRenderer extends TileEntityItemStackRenderer {
 private ItemCameraTransforms.TransformType currentType = ItemCameraTransforms.TransformType.GUI;
 private IBakedModel currentModel;

 public void setPerspective(ItemCameraTransforms.TransformType type, IBakedModel model) {
  currentType = type;
  currentModel = model;
 }

 @Override
 public void renderByItem(ItemStack stack) {
  if (stack.isEmpty() || currentModel == null) return;
  float time = (System.currentTimeMillis() % 1000000L) / 1000.0F;
  GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
  GL11.glPushMatrix();
  try {
   GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   Minecraft.getMinecraft().getRenderItem().renderItem(stack, currentModel);
   GL11.glDisable(GL11.GL_TEXTURE_2D);
   GL11.glDisable(GL11.GL_LIGHTING);
   GL11.glDisable(GL11.GL_CULL_FACE);
   GL11.glEnable(GL11.GL_BLEND);
   GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
   GL11.glDepthMask(false);
   float guiScale = currentType == ItemCameraTransforms.TransformType.GUI ? 1.16F :
                    currentType == ItemCameraTransforms.TransformType.GROUND ? 0.82F : 1.0F;
   GL11.glScalef(guiScale, guiScale, guiScale);
   drawVerticalRing(-0.55F, 0.22F, time * 95.0F);
   drawVerticalRing(0.00F, 0.26F, -time * 110.0F);
   drawVerticalRing(0.57F, 0.20F, time * 125.0F);
   drawSaturnRing(time * 42.0F);
  } finally {
   GL11.glPopMatrix();
   GL11.glPopAttrib();
  }
 }

 private void drawVerticalRing(float z, float radius, float angle) {
  GL11.glPushMatrix();
  try {
   GL11.glTranslatef(0.0F, 0.0F, z);
   GL11.glRotatef(angle, 0.0F, 0.0F, 1.0F);
   GL11.glRotatef(12.0F, 1.0F, 0.0F, 0.0F);
   drawRing(radius, radius + 0.04F, 0.90F, 0.03F, 0.03F, 0.12F, 0.12F, 0.12F);
  } finally {
   GL11.glPopMatrix();
  }
 }

 private void drawSaturnRing(float angle) {
  GL11.glPushMatrix();
  try {
   GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
   GL11.glRotatef(10.0F, 0.0F, 1.0F, 0.0F);
   GL11.glRotatef(angle, 0.0F, 0.0F, 1.0F);
   GL11.glScalef(1.38F, 1.0F, 1.0F);
   drawRing(0.54F, 0.80F, 0.88F, 0.02F, 0.02F, 0.10F, 0.10F, 0.10F);
  } finally {
   GL11.glPopMatrix();
  }
 }

 private void drawRing(float inner, float outer, float coreAlpha, float glowR, float glowG, float edgeR, float edgeG, float edgeB) {
  for (int pass = 0; pass < 2; pass++) {
   float expand = pass == 0 ? 0.06F : 0.0F;
   float alpha = pass == 0 ? coreAlpha * 0.45F : coreAlpha;
   GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
   for (int i = 0; i <= 96; i++) {
    double a = Math.PI * 2.0D * i / 96.0D;
    float c = (float)Math.cos(a);
    float s = (float)Math.sin(a);
    float pulse = 0.82F + 0.18F * (float)Math.sin(a * 6.0D + System.currentTimeMillis() * 0.006D);
    GL11.glColor4f(glowR, glowG, glowG, alpha * 0.35F * pulse);
    GL11.glVertex3f(c * (inner - expand), s * (inner - expand), 0.0F);
    GL11.glColor4f(edgeR, edgeG, edgeB, alpha * pulse);
    GL11.glVertex3f(c * (outer + expand), s * (outer + expand), 0.0F);
   }
   GL11.glEnd();
  }

  GL11.glLineWidth(4.5F);
  GL11.glBegin(GL11.GL_LINE_LOOP);
  for (int i = 0; i < 96; i++) {
   double a = Math.PI * 2.0D * i / 96.0D;
   GL11.glColor4f(edgeR, edgeG, edgeB, 0.95F);
   GL11.glVertex3d(Math.cos(a) * outer, Math.sin(a) * outer, 0.0D);
  }
  GL11.glEnd();

  GL11.glLineWidth(2.8F);
  GL11.glBegin(GL11.GL_LINE_LOOP);
  for (int i = 0; i < 96; i++) {
   double a = Math.PI * 2.0D * i / 96.0D;
   GL11.glColor4f(0.11F, 0.12F, 0.15F, 0.96F);
   GL11.glVertex3d(Math.cos(a) * inner, Math.sin(a) * inner, 0.0D);
  }
  GL11.glEnd();
 }
}
