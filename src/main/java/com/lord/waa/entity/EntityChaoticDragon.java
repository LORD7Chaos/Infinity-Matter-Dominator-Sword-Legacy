package com.lord.waa.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import com.lord.waa.registry.ModItems;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public final class EntityChaoticDragon extends EnderDragon {

    public static final double EFFECTIVE_HEALTH = 500000.0D;
    private static final double REAL_MAX_HEALTH = 1024.0D;

    private final ServerBossEvent bossInfo = new ServerBossEvent(
            Component.translatable("entity.waa.chaotic_dragon"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public EntityChaoticDragon(EntityType<? extends EnderDragon> type, Level level) {
        super(type, level);

        if (this.getType() != type) {
            throw new IllegalStateException("Waa EnderDragon entity-type patch was not applied. "
                    + "Verify META-INF/coremods.json.");
        }
        this.setHealth(this.getMaxHealth());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, REAL_MAX_HEALTH);
    }

    public void startChargeAt(Player player) {
        this.setFightOrigin(this.blockPosition());
        if (!this.level().isClientSide() && player != null) {
            this.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
            this.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER)
                    .setTarget(player.position().add(0.0D, player.getBbHeight() / 2.0D, 0.0D));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.bossInfo.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0F, 1F));
            this.bossInfo.setVisible(this.isAlive());
        }
    }

    @Override
    protected boolean reallyHurt(DamageSource source, float amount) {
        if (amount > 0.0F && Float.isFinite(amount)) {
            amount = (float)(amount * (this.getMaxHealth() / EFFECTIVE_HEALTH));
        }
        return super.reallyHurt(source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason == Entity.RemovalReason.KILLED && !this.level().isClientSide() && !this.isRemoved()) this.dropHeart();
        this.bossInfo.setVisible(false);
        this.bossInfo.removeAllPlayers();
        super.remove(reason);
    }

    private void dropHeart() {
        ItemEntity heart = this.spawnAtLocation(new ItemStack(ModItems.get("black_dragon_heart")), 1.0F);
        if (heart == null) return;
        heart.setUnlimitedLifetime();
        heart.setInvulnerable(true);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
