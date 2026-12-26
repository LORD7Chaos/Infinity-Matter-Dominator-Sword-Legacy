package com.lord.waa.logic;

import com.lord.waa.Reference;
import com.lord.waa.item.WaaItem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Melee damage of the "get" weapon chain, one step per crafting tier. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class TierDamage {
 private static final long TRILLION = 1_000_000_000_000L;
 private static final Map<String, Long> TRILLIONS = new HashMap<>();
 static {
  TRILLIONS.put("the_obliterator", 10L);
  TRILLIONS.put("nameless", 15L);
  TRILLIONS.put("chunibyo_weapon", 50L);
  TRILLIONS.put("chunibyo_weapon_infinity", 100L);
  TRILLIONS.put("chunibyo_rifle", 250L);
  TRILLIONS.put("annihilator", 1_000L);
  TRILLIONS.put("infinity_final_antimatter_annihilator_rifle", 2_500L);
  TRILLIONS.put("the_sword_of_end", 5_000L);
  TRILLIONS.put("the_weapon_of_end", 5_000L);
  TRILLIONS.put("the_weapon_of_end_god", 15_000L);
  TRILLIONS.put("the_weapon_of_end_infinity_god", 50_000L);
  TRILLIONS.put("dominator", 250_000L);
  TRILLIONS.put("dominator_infinity", 1_000_000L);
 }

 private TierDamage() {}

 /** Damage in trillions, or 0 for items outside the chain. */
 public static long trillions(ItemStack stack) {
  if (stack.isEmpty() || !(stack.getItem() instanceof WaaItem weapon)) return 0L;
  Long value = TRILLIONS.get(weapon.id());
  return value == null ? 0L : value;
 }

 @SubscribeEvent(priority = EventPriority.LOWEST)
 public static void onLivingHurt(LivingHurtEvent event) {
  if (event.getEntity().level().isClientSide()) return;
  DamageSource source = event.getSource();
  if (!(source.getEntity() instanceof Player player) || source.getDirectEntity() != player || !source.is(DamageTypes.PLAYER_ATTACK)) return;
  long value = trillions(player.getMainHandItem());
  if (value > 0L) event.setAmount((float) value * (float) TRILLION);
 }
}
