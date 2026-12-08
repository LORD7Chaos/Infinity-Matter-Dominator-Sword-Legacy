package com.lord.waa.command;

import com.lord.waa.Reference;
import com.lord.waa.logic.Procs;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class UltraKillCommand {
 private UltraKillCommand() {}

 @SubscribeEvent
 public static void register(RegisterCommandsEvent event) {
  CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
  d.register(Commands.literal("ultrakill").executes(ctx -> {
   Vec3 p = ctx.getSource().getPosition();
   Procs.ultraKill(ctx.getSource().getLevel(), Math.floor(p.x) + 0.5D, Math.floor(p.y), Math.floor(p.z) + 0.5D);
   return 1;
  }));
 }
}
