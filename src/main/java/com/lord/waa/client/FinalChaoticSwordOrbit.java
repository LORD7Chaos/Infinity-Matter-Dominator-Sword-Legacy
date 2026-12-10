package com.lord.waa.client;

import com.lord.waa.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid = "waa", value = Side.CLIENT)
public final class FinalChaoticSwordOrbit {
 private static final double RADIUS = 1.35D;
 private static final double FULL_TURN = Math.PI * 2.0D;
 private static final double SPIN_SPEED = 0.085D;

 private FinalChaoticSwordOrbit() {}

 private static boolean holding(EntityPlayer player) {
  return activeSword(player) != null;
 }

 private static Item activeSword(EntityPlayer player) {
  Item merged = ModItems.get("chaotic_infinity_matter_dominator_sword");
  if (merged != null && (player.getHeldItemMainhand().getItem() == merged || player.getHeldItemOffhand().getItem() == merged)) return merged;
  Item original = ModItems.get("final_chaotic_matter_sword");
  return original != null && (player.getHeldItemMainhand().getItem() == original || player.getHeldItemOffhand().getItem() == original) ? original : null;
 }

 @SubscribeEvent
 public static void onPlayerRender(RenderPlayerEvent.Post event) {
  EntityPlayer player = event.getEntityPlayer();
  Minecraft mc = Minecraft.getMinecraft();
  if (player.isInvisible() || !holding(player)) return;
  if (player == mc.player && mc.gameSettings.thirdPersonView == 0) return;
  renderOrbit(player, event.getX(), event.getY(), event.getZ(), event.getPartialRenderTick());
 }

 @SubscribeEvent
 public static void onWorldRender(RenderWorldLastEvent event) {
  Minecraft mc = Minecraft.getMinecraft();
  if (mc.player == null || mc.gameSettings.thirdPersonView != 0 || !holding(mc.player)) return;
  Entity camera = mc.getRenderViewEntity();
  if (camera != mc.player) return;
  float partial = event.getPartialTicks();
  EntityPlayer player = mc.player;
  double px = interpolate(player.lastTickPosX, player.posX, partial);
  double py = interpolate(player.lastTickPosY, player.posY, partial);
  double pz = interpolate(player.lastTickPosZ, player.posZ, partial);
  double cx = interpolate(camera.lastTickPosX, camera.posX, partial);
  double cy = interpolate(camera.lastTickPosY, camera.posY, partial);
  double cz = interpolate(camera.lastTickPosZ, camera.posZ, partial);
  renderOrbit(player, px - cx, py - cy, pz - cz, partial);
 }

 private static double interpolate(double before, double after, float partial) {
  return before + (after - before) * partial;
 }

 private static void renderOrbit(EntityPlayer player, double x, double y, double z, float partial) {
  Item item = activeSword(player);
  if (item == null) return;
  int count = item == ModItems.get("chaotic_infinity_matter_dominator_sword") ? 6 : 3;
  Minecraft mc = Minecraft.getMinecraft();
  ItemStack display = new ItemStack(item);
  double time = player.ticksExisted + partial;

  GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_COLOR_BUFFER_BIT);
  GlStateManager.pushMatrix();
  try {
   GlStateManager.enableTexture2D();
   GlStateManager.enableBlend();
   GlStateManager.enableRescaleNormal();
   GlStateManager.enableDepth();
   GlStateManager.depthMask(true);
   RenderHelper.enableStandardItemLighting();
   for (int i = 0; i < count; i++) {
    double angle = time * SPIN_SPEED + i * FULL_TURN / count;
    double sx = x + Math.cos(angle) * RADIUS;
    double sy = y + 1.12D + Math.sin(time * 0.085D + i * 2.2D) * 0.12D;
    double sz = z + Math.sin(angle) * RADIUS;
    GlStateManager.pushMatrix();
    try {
     GlStateManager.translate(sx, sy, sz);
     GlStateManager.rotate((float) Math.toDegrees(-angle) + 90.0F, 0.0F, 1.0F, 0.0F);
     GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
     GlStateManager.rotate(45.0F, 0.0F, 0.0F, 1.0F);
     GlStateManager.scale(1.0F, 1.0F, 1.0F);
     mc.getRenderItem().renderItem(display, ItemCameraTransforms.TransformType.NONE);
    } finally {
     GlStateManager.popMatrix();
    }
   }
  } finally {
   RenderHelper.disableStandardItemLighting();
   GlStateManager.popMatrix();
   GL11.glPopAttrib();
  }
 }
}
