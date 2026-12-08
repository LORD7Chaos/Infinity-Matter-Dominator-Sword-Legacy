package com.lord.waa.registry;

import com.lord.waa.Reference;
import com.lord.waa.logic.Vouchers;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModTabs {
 private ModTabs() {}
 public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Reference.MOD_ID);
 private static final String[] LABELS = {"tabchunibyo_ultimate_weapon", "tabchunibyo_weapon_rifle", "tabchunibyo_weapons", "tabinfinity_matter_dominator_sword"};
 private static final String[] ICONS = {"the_sword_of_end", "get_chunibyo_rifle", "nameless", "i_m_dominator"};
 @SuppressWarnings("unchecked")
 public static final RegistryObject<CreativeModeTab>[] ALL = new RegistryObject[4];

 static {
  for (int i = 0; i < 4; i++) {
   final int index = i;
   ALL[i] = TABS.register(LABELS[i], () -> CreativeModeTab.builder()
     .title(Component.translatable("itemGroup." + LABELS[index]))
     .icon(() -> { Item it = ModItems.get(ICONS[index]); return it == null ? new ItemStack(Items.DIAMOND_SWORD) : new ItemStack(it); })
     .displayItems((params, out) -> {

      Set<Item> hidden = weaponsWithGetVersions();
      for (Map.Entry<String, Integer> e : ModItems.TAB_OF.entrySet()) {
       if (e.getValue() != index) continue;
       Item item = ModItems.get(e.getKey());
       if (item != null && !hidden.contains(item)) out.accept(item);
      }
     }).build());
  }
 }

 private static Set<Item> weaponsWithGetVersions() {
  Set<Item> hidden = new HashSet<>();
  for (String voucherId : Vouchers.ids()) {
   if (voucherId.equals("getinfinityarmor")) continue;
   if (!ModItems.TAB_OF.containsKey(voucherId)) continue;
   if (ModItems.get(voucherId) == null) continue;
   hidden.addAll(Vouchers.given(voucherId).keySet());
  }
  return hidden;
 }

 public static void register(IEventBus bus) { TABS.register(bus); }

 private static void add(BuildCreativeModeTabContentsEvent e, String... ids) {
  for (String id : ids) {
   Item item = ModItems.get(id);
   if (item != null) e.accept(item);
  }
 }

 @SubscribeEvent
 public static void vanillaTabs(BuildCreativeModeTabContentsEvent e) {
  if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
   add(e, "finallium_scrap", "finallium_ingot");
   for (String c : ModBlocks.CROPS) add(e, c + "_essence");
  } else if (e.getTabKey() == CreativeModeTabs.COMBAT) {
   add(e, "finallium_sword", "finallium_helmet", "finallium_chestplate", "finallium_leggings", "finallium_boots");
  } else if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
   add(e, "finallium_pickaxe", "finallium_axe", "finallium_shovel", "finallium_hoe");
  } else if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
   add(e, "finallium_debris", "finallium_block");
  } else if (e.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
   for (String c : ModBlocks.CROPS) add(e, c + "_seeds");
  }
 }
}
