package com.lord.waa.registry;

import com.lord.waa.Reference;
import com.lord.waa.entity.EntityChaoticDragon;
import com.lord.waa.entity.EntityNakroth;
import com.lord.waa.entity.EntityNakrothArrow;
import com.lord.waa.entity.EntityWaaArrow;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
 private ModEntities() {}
 public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Reference.MOD_ID);
 public static final RegistryObject<EntityType<EntityWaaArrow>> ARROW = ENTITIES.register("projectile", () ->
   EntityType.Builder.<EntityWaaArrow>of(EntityWaaArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("waa:projectile"));
 public static final RegistryObject<EntityType<EntityChaoticDragon>> CHAOTIC_DRAGON = ENTITIES.register("chaotic_dragon", () ->
   EntityType.Builder.<EntityChaoticDragon>of(EntityChaoticDragon::new, MobCategory.MONSTER).fireImmune().sized(16.0F, 8.0F).clientTrackingRange(16).build("waa:chaotic_dragon"));
 public static final RegistryObject<EntityType<EntityNakroth>> NAKROTH = ENTITIES.register("nakroth", () ->
   EntityType.Builder.<EntityNakroth>of(EntityNakroth::new, MobCategory.MONSTER).fireImmune().sized(0.6F, 1.8F).clientTrackingRange(10).build("waa:nakroth"));
 public static final RegistryObject<EntityType<EntityNakroth>> NAKROTH_POWERFUL = ENTITIES.register("nakroth_powerful", () ->
   EntityType.Builder.<EntityNakroth>of(EntityNakroth::new, MobCategory.MONSTER).fireImmune().sized(0.84F, 2.52F).clientTrackingRange(10).build("waa:nakroth_powerful"));
 public static final RegistryObject<EntityType<EntityNakrothArrow>> NAKROTH_ORB = ENTITIES.register("nakroth_orb", () ->
   EntityType.Builder.<EntityNakrothArrow>of(EntityNakrothArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build("waa:nakroth_orb"));
 public static void register(IEventBus bus) { ENTITIES.register(bus); }

 @SubscribeEvent
 public static void attributes(EntityAttributeCreationEvent e) {
  e.put(CHAOTIC_DRAGON.get(), EntityChaoticDragon.createAttributes().build());
  e.put(NAKROTH.get(), EntityNakroth.createAttributes().build());
  e.put(NAKROTH_POWERFUL.get(), EntityNakroth.createAttributes().build());
 }
}
