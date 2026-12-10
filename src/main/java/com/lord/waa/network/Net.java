package com.lord.waa.network;

import com.lord.waa.Reference;
import com.lord.waa.logic.CrystalShovelExcavation;
import com.lord.waa.logic.KeyActions;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Net {
 private Net() {}
 private static final String PROTOCOL = "2";
 public static SimpleChannel CHANNEL;

 public static void init() {
  CHANNEL = NetworkRegistry.newSimpleChannel(ResourceLocation.tryBuild(Reference.MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
  CHANNEL.registerMessage(0, KeyMessage.class, KeyMessage::encode, KeyMessage::decode, KeyMessage::handle);
  CHANNEL.registerMessage(1, ShovelModeMessage.class, ShovelModeMessage::encode, ShovelModeMessage::decode, ShovelModeMessage::handle);
  CHANNEL.registerMessage(2, RedLightningMessage.class, RedLightningMessage::encode, RedLightningMessage::decode, RedLightningMessage::handle);
 }

 public static final class KeyMessage {
  public final int key;
  public KeyMessage(int key) { this.key = key; }
  public static void encode(KeyMessage m, FriendlyByteBuf buf) { buf.writeInt(m.key); }
  public static KeyMessage decode(FriendlyByteBuf buf) { return new KeyMessage(buf.readInt()); }
  public static void handle(KeyMessage m, Supplier<NetworkEvent.Context> ctx) {
   NetworkEvent.Context c = ctx.get();
   c.enqueueWork(() -> { ServerPlayer p = c.getSender(); if (p != null) KeyActions.perform(p, m.key); });
   c.setPacketHandled(true);
  }
 }

 public static final class ShovelModeMessage {
  public final int direction;
  public ShovelModeMessage(int direction) { this.direction = direction; }
  public static void encode(ShovelModeMessage m, FriendlyByteBuf buf) { buf.writeInt(m.direction); }
  public static ShovelModeMessage decode(FriendlyByteBuf buf) { return new ShovelModeMessage(buf.readInt()); }
  public static void handle(ShovelModeMessage m, Supplier<NetworkEvent.Context> ctx) {
   NetworkEvent.Context c = ctx.get();
   c.enqueueWork(() -> { ServerPlayer p = c.getSender(); if (p != null) CrystalShovelExcavation.changeSize(p, m.direction); });
   c.setPacketHandled(true);
  }
 }

 public static final class RedLightningMessage {
  public final double sx, sy, sz, tx, ty, tz;
  public final long seed;
  public final boolean white;
  public RedLightningMessage(double sx, double sy, double sz, double tx, double ty, double tz, long seed) {
   this(sx, sy, sz, tx, ty, tz, seed, false);
  }
  public RedLightningMessage(double sx, double sy, double sz, double tx, double ty, double tz, long seed, boolean white) {
   this.sx = sx; this.sy = sy; this.sz = sz; this.tx = tx; this.ty = ty; this.tz = tz; this.seed = seed; this.white = white;
  }
  public static void encode(RedLightningMessage m, FriendlyByteBuf buf) {
   buf.writeDouble(m.sx); buf.writeDouble(m.sy); buf.writeDouble(m.sz);
   buf.writeDouble(m.tx); buf.writeDouble(m.ty); buf.writeDouble(m.tz);
   buf.writeLong(m.seed);
   buf.writeBoolean(m.white);
  }
  public static RedLightningMessage decode(FriendlyByteBuf buf) {
   return new RedLightningMessage(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readLong(), buf.readBoolean());
  }
  public static void handle(RedLightningMessage m, Supplier<NetworkEvent.Context> ctx) {
   NetworkEvent.Context c = ctx.get();
   c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
     com.lord.waa.client.FinalChaoticRedLightningRenderer.add(m.sx, m.sy, m.sz, m.tx, m.ty, m.tz, m.seed, m.white)));
   c.setPacketHandled(true);
  }
 }
}
