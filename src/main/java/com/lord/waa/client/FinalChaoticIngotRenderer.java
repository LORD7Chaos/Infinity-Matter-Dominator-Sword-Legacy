package com.lord.waa.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class FinalChaoticIngotRenderer extends TileEntityItemStackRenderer {
 private static final String SPRITE = "waa:items/final_chaotic_matter_ingot";
 private static final ResourceLocation TEXTURE = new ResourceLocation("waa", "textures/items/final_chaotic_matter_ingot.png");
 private static final float DEPTH = 1.0F / 16.0F;
 private IBakedModel guiModel;
 private boolean[][] mask;
 private int width = 16;
 private int height = 16;

 public void setGuiModel(IBakedModel model) {
  guiModel = model;
 }

 @Override
 public void renderByItem(ItemStack stack) {
  if (stack.isEmpty() || guiModel == null) return;

  Minecraft mc = Minecraft.getMinecraft();
  TextureAtlasSprite sprite = mc.getTextureMapBlocks().getAtlasSprite(SPRITE);
  if (sprite == null) return;
  if (mask == null) loadMask(mc);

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
   GL11.glScalef(0.95F, 0.95F, 0.95F);
   GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

   GL11.glEnable(GL11.GL_TEXTURE_2D);
   GL11.glDisable(GL11.GL_CULL_FACE);
   GL11.glDisable(GL11.GL_LIGHTING);
   GL11.glEnable(GL11.GL_ALPHA_TEST);
   GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
   GL11.glEnable(GL11.GL_DEPTH_TEST);
   GL11.glDepthMask(true);
   GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
   drawIngot(sprite);
  } finally {
   GL11.glPopMatrix();
   GL11.glPopAttrib();
  }
 }

 private void loadMask(Minecraft mc) {
  try (IResource res = mc.getResourceManager().getResource(TEXTURE)) {
   BufferedImage image = ImageIO.read(res.getInputStream());
   if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) throw new IOException("Invalid ingot texture");
   width = image.getWidth();
   height = image.getHeight();
   boolean[][] pixels = new boolean[height][width];
   for (int row = 0; row < height; row++) {
    for (int col = 0; col < width; col++) {
     pixels[row][col] = ((image.getRGB(col, row) >>> 24) & 255) >= 128;
    }
   }
   mask = pixels;
  } catch (IOException ex) {
   width = height = 16;
   mask = new boolean[16][16];
   for (int row = 0; row < height; row++) {
    for (int col = 0; col < width; col++) mask[row][col] = true;
   }
  }
 }

 private void drawIngot(TextureAtlasSprite sprite) {
  final double near = 0.5D - DEPTH / 2.0D;
  final double far = 0.5D + DEPTH / 2.0D;
  final double u0 = sprite.getMinU();
  final double u1 = sprite.getMaxU();
  final double v0 = sprite.getMinV();
  final double v1 = sprite.getMaxV();

  BufferBuilder b = Tessellator.getInstance().getBuffer();
  b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);

  vertex(b, 0, 0, far, u0, v1, 0, 0, 1);
  vertex(b, 1, 0, far, u1, v1, 0, 0, 1);
  vertex(b, 1, 1, far, u1, v0, 0, 0, 1);
  vertex(b, 0, 1, far, u0, v0, 0, 0, 1);

  vertex(b, 1, 0, near, u1, v1, 0, 0, -1);
  vertex(b, 0, 0, near, u0, v1, 0, 0, -1);
  vertex(b, 0, 1, near, u0, v0, 0, 0, -1);
  vertex(b, 1, 1, near, u1, v0, 0, 0, -1);

  for (int row = 0; row < height; row++) {
   double top = 1.0D - (double) row / height;
   double bottom = 1.0D - (double) (row + 1) / height;
   for (int col = 0; col < width; col++) {
    if (!mask[row][col]) continue;
    double left = (double) col / width;
    double right = (double) (col + 1) / width;
    double u = u0 + (u1 - u0) * (col + 0.5D) / width;
    double v = v0 + (v1 - v0) * (row + 0.5D) / height;

    if (!visible(col - 1, row)) {
     vertex(b, left, bottom, near, u, v, -1, 0, 0);
     vertex(b, left, bottom, far, u, v, -1, 0, 0);
     vertex(b, left, top, far, u, v, -1, 0, 0);
     vertex(b, left, top, near, u, v, -1, 0, 0);
    }
    if (!visible(col + 1, row)) {
     vertex(b, right, bottom, far, u, v, 1, 0, 0);
     vertex(b, right, bottom, near, u, v, 1, 0, 0);
     vertex(b, right, top, near, u, v, 1, 0, 0);
     vertex(b, right, top, far, u, v, 1, 0, 0);
    }
    if (!visible(col, row - 1)) {
     vertex(b, left, top, far, u, v, 0, 1, 0);
     vertex(b, right, top, far, u, v, 0, 1, 0);
     vertex(b, right, top, near, u, v, 0, 1, 0);
     vertex(b, left, top, near, u, v, 0, 1, 0);
    }
    if (!visible(col, row + 1)) {
     vertex(b, left, bottom, near, u, v, 0, -1, 0);
     vertex(b, right, bottom, near, u, v, 0, -1, 0);
     vertex(b, right, bottom, far, u, v, 0, -1, 0);
     vertex(b, left, bottom, far, u, v, 0, -1, 0);
    }
   }
  }
  Tessellator.getInstance().draw();
 }

 private boolean visible(int x, int y) {
  return x >= 0 && x < width && y >= 0 && y < height && mask[y][x];
 }

 private static void vertex(BufferBuilder b, double x, double y, double z, double u, double v, float nx, float ny, float nz) {
  b.pos(x, y, z).tex(u, v).normal(nx, ny, nz).endVertex();
 }
}
