package com.lord.waa.registry;

import com.lord.waa.Reference;
import com.lord.waa.item.CrystalHoe;
import com.lord.waa.item.WaaArmor;
import com.lord.waa.item.WaaArmorMaterial;
import com.lord.waa.item.WaaBlockItem;
import com.lord.waa.item.WaaFood;
import com.lord.waa.item.WaaItem;
import com.lord.waa.registry.Specs.ItemSpec;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.HoeItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
 private ModItems() {}
 public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Reference.MOD_ID);
 private static final Map<String, RegistryObject<Item>> MAP = new LinkedHashMap<>();

 public static final Map<String, Integer> TAB_OF = new LinkedHashMap<>();

 public static final WaaArmorMaterial FINALLIUM_ARMOR = new WaaArmorMaterial(Reference.MOD_ID + ":finallium", 37,
   new int[] {3, 6, 8, 3}, 15, () -> SoundEvents.ARMOR_EQUIP_DIAMOND, 3.0F, 0.0F);

 private static void reg(String id, Supplier<Item> s) { MAP.put(id, ITEMS.register(id, s)); }
 private static Item.Properties p() { return new Item.Properties(); }

 static {
  for (ItemSpec s : Specs.ITEMS) {
   if (s.tab >= 0) TAB_OF.put(s.id, s.tab);
   switch (s.id) {
    case "crystal_pickaxe": reg(s.id, () -> new PickaxeItem(ModTiers.CRYSTAL_PICK, 1, -2.8F, p())); break;
    case "crystal_axe": reg(s.id, () -> new AxeItem(ModTiers.CRYSTAL_AXE, 1.0F, -3.0F, p())); break;
    case "crystal_shovel": reg(s.id, () -> new ShovelItem(ModTiers.CRYSTAL_SHOVEL, 1.5F, -3.0F, p())); break;
    case "crystal_hoe": reg(s.id, () -> new CrystalHoe(ModTiers.CRYSTAL_HOE, 0, 17.0F, p())); break;
    default: reg(s.id, () -> new WaaItem(s));
   }
  }
  reg("infinity_helmet", () -> new WaaArmor(ArmorItem.Type.HELMET));
  reg("infinity_chestplate", () -> new WaaArmor(ArmorItem.Type.CHESTPLATE));
  reg("infinity_leggings", () -> new WaaArmor(ArmorItem.Type.LEGGINGS));
  reg("infinity_boots", () -> new WaaArmor(ArmorItem.Type.BOOTS));
  reg("infinity_matter_apple", WaaFood::new);
  TAB_OF.put("infinity_matter_apple", 3);

  reg("finallium_scrap", () -> new Item(p()));
  reg("finallium_ingot", () -> new Item(p()));
  reg("finallium_sword", () -> new SwordItem(ModTiers.FINALLIUM, 3, -2.4F, p()));
  reg("finallium_pickaxe", () -> new PickaxeItem(ModTiers.FINALLIUM, 1, -2.8F, p()));
  reg("finallium_axe", () -> new AxeItem(ModTiers.FINALLIUM, 6.0F, -3.0F, p()));
  reg("finallium_shovel", () -> new ShovelItem(ModTiers.FINALLIUM, 1.5F, -3.0F, p()));
  reg("finallium_hoe", () -> new HoeItem(ModTiers.FINALLIUM, 0, 1.0F, p()));
  reg("finallium_helmet", () -> new ArmorItem(FINALLIUM_ARMOR, ArmorItem.Type.HELMET, p()));
  reg("finallium_chestplate", () -> new ArmorItem(FINALLIUM_ARMOR, ArmorItem.Type.CHESTPLATE, p()));
  reg("finallium_leggings", () -> new ArmorItem(FINALLIUM_ARMOR, ArmorItem.Type.LEGGINGS, p()));
  reg("finallium_boots", () -> new ArmorItem(FINALLIUM_ARMOR, ArmorItem.Type.BOOTS, p()));

  reg("nakroth_summoner", () -> new com.lord.waa.item.NakrothSummoner(false));
  reg("nakroth_summoner_powerful", () -> new com.lord.waa.item.NakrothSummoner(true));
  reg("black_dragon_heart", () -> new Item(p()));
  TAB_OF.put("nakroth_summoner", 3);
  TAB_OF.put("nakroth_summoner_powerful", 3);
  TAB_OF.put("black_dragon_heart", 3);
  reg("nakroth_blade", () -> new Item(p()));
  reg("nakroth_orb", () -> new Item(p()));

  if (ModList.get().isLoaded("mysticalagriculture")) {
   for (String c : ModBlocks.CROPS) {
    reg(c + "_essence", () -> new Item(p()));
    reg(c + "_seeds", () -> new ItemNameBlockItem(ModBlocks.get(c + "_crop"), p()));
   }
  }

  for (Map.Entry<String, RegistryObject<net.minecraft.world.level.block.Block>> e : ModBlocks.all().entrySet()) {
   String id = e.getKey();
   if (ModBlocks.isCrop(id)) continue;
   RegistryObject<net.minecraft.world.level.block.Block> block = e.getValue();
   boolean spinning = id.equals("final_chaotic_matter_block");
   reg(id, () -> new WaaBlockItem(block.get(), p(), spinning));
   if (!id.startsWith("finallium_")) TAB_OF.put(id, 3);
  }
 }

 public static Item get(String id) { RegistryObject<Item> o = MAP.get(id); return o == null ? null : o.get(); }
 public static Map<String, RegistryObject<Item>> all() { return MAP; }
 public static void register(IEventBus bus) { ITEMS.register(bus); }
}
