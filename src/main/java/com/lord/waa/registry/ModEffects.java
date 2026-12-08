package com.lord.waa.registry;

import com.lord.waa.Reference;
import com.lord.waa.effect.WaaEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
 private ModEffects() {}
 public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Reference.MOD_ID);
 public static final RegistryObject<MobEffect> CHAOTIC_WITHER = EFFECTS.register("chaotic_wither", () -> new WaaEffect("chaotic_wither"));
 public static final RegistryObject<MobEffect> DIVINE_POWER = EFFECTS.register("divine_power", () -> new WaaEffect("divine_power"));
 public static final RegistryObject<MobEffect> EVOLVED_POWER = EFFECTS.register("evolved_infinity_final_ultimate_divine_end_dominator_power",
   () -> new WaaEffect("evolved_infinity_final_ultimate_divine_end_dominator_power"));
 public static final RegistryObject<MobEffect> KILL = EFFECTS.register("kill", () -> new WaaEffect("kill"));
 public static final RegistryObject<MobEffect> REJECT = EFFECTS.register("reject", () -> new WaaEffect("reject"));
 public static void register(IEventBus bus) { EFFECTS.register(bus); }
}
