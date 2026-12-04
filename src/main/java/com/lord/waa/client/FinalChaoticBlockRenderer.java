package com.lord.waa.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public final class FinalChaoticBlockRenderer extends TileEntityItemStackRenderer {
 private static final String SPRITE = "waa:blocks/final_chaotic_matter_block";

 @Override
 public void renderByItem(ItemStack stack) {
  if (stack.isEmpty()) return;
  Minecraft mc = Minecraft.getMinecraft();
  TextureAtlasSprite sprite = mc.getTextureMapBlocks().getAtlasSprite(SPRITE);
  if (sprite == null) return;

  double t = (System.nanoTime() % 3600000000000L) / 1000000000.0D;
  float x = (float) ((t * 97.0D + Math.sin(t * 1.7D) * 43.0D) % 360.0D);
  float y = (float) ((t * 131.0D + Math.sin(t * 0.83D + 1.0D) * 51.0D) % 360.0D);
  float z = (float) ((t * 173.0D + Math.cos(t * 1.21D) * 39.0D) % 360.0D);

  GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
  GL11.glPushMatrix();
  try {
   GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   GL11.glRotatef(y, 0.0F, 1.0F, 0.0F);
   GL11.glRotatef(x, 1.0F, 0.0F, 0.0F);
   GL11.glRotatef(z, 0.0F, 0.0F, 1.0F);
   GL11.glScalef(0.984F, 0.984F, 0.984F);
   GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

   GL11.glEnable(GL11.GL_TEXTURE_2D);
   GL11.glDisable(GL11.GL_CULL_FACE);
   GL11.glDisable(GL11.GL_LIGHTING);
   GL11.glEnable(GL11.GL_ALPHA_TEST);
   GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
   GL11.glEnable(GL11.GL_DEPTH_TEST);
   GL11.glDepthMask(true);
   GL11.glColor4f(1F, 1F, 1F, 1F);
   mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
   drawCube(sprite);
  } finally {
   GL11.glPopMatrix();
   GL11.glPopAttrib();
  }
 }

 private static void drawCube(TextureAtlasSprite s) {
  double u0 = s.getMinU(), u1 = s.getMaxU();
  double v0 = s.getMinV(), v1 = s.getMaxV();
  BufferBuilder b = Tessellator.getInstance().getBuffer();
  b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);

  vertex(b, 0, 0, 1, u0, v1, 0, 0, 1);
  vertex(b, 1, 0, 1, u1, v1, 0, 0, 1);
  vertex(b, 1, 1, 1, u1, v0, 0, 0, 1);
  vertex(b, 0, 1, 1, u0, v0, 0, 0, 1);

  vertex(b, 1, 0, 0, u0, v1, 0, 0, -1);
  vertex(b, 0, 0, 0, u1, v1, 0, 0, -1);
  vertex(b, 0, 1, 0, u1, v0, 0, 0, -1);
  vertex(b, 1, 1, 0, u0, v0, 0, 0, -1);

  vertex(b, 0, 0, 0, u0, v1, -1, 0, 0);
  vertex(b, 0, 0, 1, u1, v1, -1, 0, 0);
  vertex(b, 0, 1, 1, u1, v0, -1, 0, 0);
  vertex(b, 0, 1, 0, u0, v0, -1, 0, 0);

  vertex(b, 1, 0, 1, u0, v1, 1, 0, 0);
  vertex(b, 1, 0, 0, u1, v1, 1, 0, 0);
  vertex(b, 1, 1, 0, u1, v0, 1, 0, 0);
  vertex(b, 1, 1, 1, u0, v0, 1, 0, 0);

  vertex(b, 0, 1, 1, u0, v1, 0, 1, 0);
  vertex(b, 1, 1, 1, u1, v1, 0, 1, 0);
  vertex(b, 1, 1, 0, u1, v0, 0, 1, 0);
  vertex(b, 0, 1, 0, u0, v0, 0, 1, 0);

  vertex(b, 0, 0, 0, u0, v1, 0, -1, 0);
  vertex(b, 1, 0, 0, u1, v1, 0, -1, 0);
  vertex(b, 1, 0, 1, u1, v0, 0, -1, 0);
  vertex(b, 0, 0, 1, u0, v0, 0, -1, 0);
  Tessellator.getInstance().draw();
 }

 private static void vertex(BufferBuilder b, double x, double y, double z, double u, double v, float nx, float ny, float nz) {
  b.pos(x, y, z).tex(u, v).normal(nx, ny, nz).endVertex();
 }
}
