package com.lord.waa;

import com.lord.waa.config.WaaConfig;
import com.lord.waa.network.Net;
import com.lord.waa.registry.ModBlocks;
import com.lord.waa.registry.ModEffects;
import com.lord.waa.registry.ModEnchantments;
import com.lord.waa.registry.ModEntities;
import com.lord.waa.registry.ModItems;
import com.lord.waa.registry.ModTabs;
import com.lord.waa.registry.ModTiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Reference.MOD_ID)
public class WaaMod {
 public WaaMod(FMLJavaModLoadingContext context) {
  IEventBus bus = context.getModEventBus();
  context.registerConfig(ModConfig.Type.COMMON, WaaConfig.SPEC);
  ModBlocks.register(bus);
  ModItems.register(bus);
  ModEffects.register(bus);
  ModEnchantments.register(bus);
  ModEntities.register(bus);
  ModTabs.register(bus);
  bus.addListener(this::commonSetup);
 }

 private void commonSetup(FMLCommonSetupEvent event) {
  event.enqueueWork(() -> {
   ModTiers.registerSorting();
   Net.init();
  });
 }
}
