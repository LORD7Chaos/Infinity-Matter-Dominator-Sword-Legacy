package com.lord.waa.logic;

import com.lord.waa.item.WaaItem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "waa")
public final class TierDamage {
 private static final long TRILLION = 1_000_000_000_000L;
 private static final Map<String, Long> TRILLIONS = new HashMap<String, Long>();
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

 public static long trillions(ItemStack stack) {
  if (stack.isEmpty() || !(stack.getItem() instanceof WaaItem)) return 0L;
  Long value = TRILLIONS.get(((WaaItem) stack.getItem()).id());
  return value == null ? 0L : value;
 }

 @SubscribeEvent
 public static void onLivingHurt(LivingHurtEvent event) {
  if (event.getEntityLiving().world.isRemote) return;
  DamageSource source = event.getSource();
  Entity attacker = source.getTrueSource();
  if (!(attacker instanceof EntityPlayer) || source.getImmediateSource() != attacker || !"player".equals(source.getDamageType())) return;
  long value = trillions(((EntityPlayer) attacker).getHeldItemMainhand());
  if (value > 0L) event.setAmount((float) value * (float) TRILLION);
 }
}
