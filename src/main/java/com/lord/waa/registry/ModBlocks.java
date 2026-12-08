package com.lord.waa.registry;

import com.lord.waa.Reference;
import com.lord.waa.block.ChaoticDragonRitualStone;
import com.lord.waa.block.WaaBlock;
import com.lord.waa.block.WaaCrop;
import com.lord.waa.registry.Specs.BlockSpec;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
 private ModBlocks() {}
 public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Reference.MOD_ID);
 private static final Map<String, RegistryObject<Block>> MAP = new LinkedHashMap<>();
 public static final String[] CROPS = {"finallium", "infinity_crystal", "chaos", "ultimate_crystal"};

 private static void reg(String id, Supplier<Block> s) { MAP.put(id, BLOCKS.register(id, s)); }

 private static Block finalliumBlock(float hardness, MapColor color) {
  return new Block(BlockBehaviour.Properties.of().mapColor(color).sound(SoundType.METAL).strength(hardness, 1200.0F).requiresCorrectToolForDrops());
 }

 static {
  for (BlockSpec s : Specs.BLOCKS) reg(s.id, () -> new WaaBlock(s));
  reg("chaotic_dragon_ritual_stone", ChaoticDragonRitualStone::new);
  reg("finallium_debris", () -> finalliumBlock(30.0F, MapColor.COLOR_BROWN));
  reg("finallium_block", () -> finalliumBlock(50.0F, MapColor.COLOR_GRAY));
  if (ModList.get().isLoaded("mysticalagriculture")) {
   for (String c : CROPS) reg(c + "_crop", () -> new WaaCrop(c));
  }
 }

 public static Block get(String id) { RegistryObject<Block> o = MAP.get(id); return o == null ? null : o.get(); }
 public static Map<String, RegistryObject<Block>> all() { return MAP; }
 public static boolean isCrop(String id) { return id.endsWith("_crop"); }
 public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
