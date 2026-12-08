package com.lord.waa.logic;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class Unlocks {
 private Unlocks() {}
 public static void grantEverything(ServerPlayer p) {
  MinecraftServer server = p.getServer();
  if (server == null) return;
  run(server, "recipe give " + p.getGameProfile().getName() + " *");
  run(server, "advancement grant " + p.getGameProfile().getName() + " everything");
 }

 private static void run(MinecraftServer server, String command) {
  CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput();
  try {
   server.getCommands().performPrefixedCommand(source, command);
  } catch (RuntimeException ignored) {
  }
 }
}
