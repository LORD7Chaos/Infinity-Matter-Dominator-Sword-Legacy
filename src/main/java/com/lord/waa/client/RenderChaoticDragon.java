package com.lord.waa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

public final class RenderChaoticDragon extends EnderDragonRenderer {
    private static final ResourceLocation VANILLA_SKIN =
            ResourceLocation.tryBuild("minecraft", "textures/entity/enderdragon/dragon.png");
    private static final ResourceLocation VANILLA_EYES =
            ResourceLocation.tryBuild("minecraft", "textures/entity/enderdragon/dragon_eyes.png");
    private static final ResourceLocation VANILLA_EXPLOSION =
            ResourceLocation.tryBuild("minecraft", "textures/entity/enderdragon/dragon_exploding.png");
    private static final ResourceLocation CUSTOM_SKIN =
            ResourceLocation.tryBuild("waa", "textures/entity/chaotic_dragon_custom.png");
    private static final ResourceLocation CUSTOM_GLOW =
            ResourceLocation.tryBuild("waa", "textures/entity/chaotic_dragon_custom_emissive.png");

    private static final RenderType VANILLA_BODY_TYPE = RenderType.entityCutoutNoCull(VANILLA_SKIN);
    private static final RenderType VANILLA_DECAL_TYPE = RenderType.entityDecal(VANILLA_SKIN);
    private static final RenderType VANILLA_EYES_TYPE = RenderType.eyes(VANILLA_EYES);
    private static final RenderType VANILLA_DEATH_TYPE = RenderType.dragonExplosionAlpha(VANILLA_EXPLOSION);
    private static final RenderType CUSTOM_BODY_TYPE = RenderType.entityCutoutNoCull(CUSTOM_SKIN);
    private static final RenderType CUSTOM_DECAL_TYPE = RenderType.entityDecal(CUSTOM_SKIN);
    private static final RenderType CUSTOM_EYES_TYPE = RenderType.eyes(CUSTOM_GLOW);
    private static final RenderType CUSTOM_DEATH_TYPE = RenderType.dragonExplosionAlpha(CUSTOM_SKIN);

    public RenderChaoticDragon(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EnderDragon dragon, float yaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        MultiBufferSource skinBuffers = requested -> {
            if (requested == VANILLA_BODY_TYPE || requested == RenderType.entityCutoutNoCull(VANILLA_SKIN, false)) {
                return buffers.getBuffer(CUSTOM_BODY_TYPE);
            }
            if (requested == VANILLA_DECAL_TYPE) {
                return buffers.getBuffer(CUSTOM_DECAL_TYPE);
            }
            if (requested == VANILLA_EYES_TYPE)
                return buffers.getBuffer(CUSTOM_EYES_TYPE);
            if (requested == VANILLA_DEATH_TYPE)
                return buffers.getBuffer(CUSTOM_DEATH_TYPE);
            return buffers.getBuffer(requested);
        };
        super.render(dragon, yaw, partialTick, poseStack, skinBuffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EnderDragon dragon) {
        return CUSTOM_SKIN;
    }
}
