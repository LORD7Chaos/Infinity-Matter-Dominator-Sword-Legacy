package com.lord.waa.client;

import net.minecraft.client.renderer.entity.RenderDragon;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.ResourceLocation;

public class RenderChaoticDragon extends RenderDragon {
 private static final ResourceLocation TEXTURE = new ResourceLocation("waa", "textures/entity/chaotic_dragon.png");

 public RenderChaoticDragon(RenderManager manager) {
  super(manager);
 }

 @Override
 protected ResourceLocation getEntityTexture(EntityDragon entity) {
  return TEXTURE;
 }
}
