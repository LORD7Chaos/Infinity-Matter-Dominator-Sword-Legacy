package com.lord.waa.client;

import com.lord.waa.Reference;
import com.lord.waa.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT)
public final class FinalChaoticSwordOrbit {
 private static final double RADIUS = 1.35D;
 private static final double FULL_TURN = Math.PI * 2.0D;
 private static final double SPIN_SPEED = 0.085D;

 private FinalChaoticSwordOrbit() {}

 private static boolean holding(Player player) {
  Item sword = ModItems.get("final_chaotic_matter_sword");
  Item merged = ModItems.get("chaotic_infinity_matter_dominator_sword");
  return sword != null && (player.getMainHandItem().getItem() == sword || player.getOffhandItem().getItem() == sword
   || player.getMainHandItem().getItem() == merged || player.getOffhandItem().getItem() == merged);
 }

 @SubscribeEvent
 public static void onPlayerRender(RenderPlayerEvent.Post event) {
  Player player = event.getEntity();
  Minecraft mc = Minecraft.getInstance();
  if (player.isInvisible() || !holding(player)) return;
  if (player == mc.player && mc.options.getCameraType() == CameraType.FIRST_PERSON) return;
  renderOrbit(player, event.getPoseStack(), event.getMultiBufferSource(), event.getPartialTick(), 0.0D, 0.0D, 0.0D, event.getPackedLight());
 }

 @SubscribeEvent
 public static void onWorldRender(RenderLevelStageEvent event) {
  if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
  Minecraft mc = Minecraft.getInstance();
  if (mc.player == null || mc.options.getCameraType() != CameraType.FIRST_PERSON || !holding(mc.player)) return;
  float partial = event.getPartialTick();
  Player player = mc.player;
  Vec3 cam = event.getCamera().getPosition();
  double px = player.xo + (player.getX() - player.xo) * partial;
  double py = player.yo + (player.getY() - player.yo) * partial;
  double pz = player.zo + (player.getZ() - player.zo) * partial;
  MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
  renderOrbit(player, event.getPoseStack(), buffers, partial, px - cam.x, py - cam.y, pz - cam.z, LightTexture.FULL_BRIGHT);
  buffers.endBatch();
 }

 private static void renderOrbit(Player player, PoseStack ps, MultiBufferSource buffer, float partial, double x, double y, double z, int light) {
  Item merged = ModItems.get("chaotic_infinity_matter_dominator_sword");
  boolean advanced = player.getMainHandItem().getItem() == merged || player.getOffhandItem().getItem() == merged;
  Item item = advanced ? merged : ModItems.get("final_chaotic_matter_sword");
  if (item == null) return;
  int count = advanced ? 6 : 3;
  Minecraft mc = Minecraft.getInstance();
  ItemStack display = new ItemStack(item);
  double time = player.tickCount + partial;
  for (int i = 0; i < count; i++) {
   double angle = time * SPIN_SPEED + i * FULL_TURN / count;
   double sx = x + Math.cos(angle) * RADIUS;
   double sy = y + 1.12D + Math.sin(time * 0.085D + i * 2.2D) * 0.12D;
   double sz = z + Math.sin(angle) * RADIUS;
   ps.pushPose();
   ps.translate(sx, sy, sz);
   ps.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(-angle) + 90.0F));
   ps.mulPose(Axis.XP.rotationDegrees(90.0F));
   ps.mulPose(Axis.ZP.rotationDegrees(45.0F));
   mc.getItemRenderer().renderStatic(display, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, ps, buffer, mc.level, 0);
   ps.popPose();
  }
 }
}
