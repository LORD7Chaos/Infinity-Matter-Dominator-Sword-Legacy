package com.lord.waa.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class ItemHooks {
 private ItemHooks() {}

 public static boolean isBuffWeaponHeld(Player p) {
  return isBuffWeapon(p.getMainHandItem()) || isBuffWeapon(p.getOffhandItem());
 }

 private static boolean isBuffWeapon(ItemStack stack) {
  if (stack.isEmpty() || !(stack.getItem() instanceof com.lord.waa.item.WaaItem weapon)) return false;
  switch (weapon.id()) {
   case "annihilator": case "chunibyo_rifle": case "chunibyo_weapon_infinity":
   case "chunibyo_weapon": case "dominator_infinity": case "i_m_divine_evolved":
   case "i_m_divine": case "infinity_final_antimatter_annihilator_rifle":
   case "void_infinity_final_antimatter_black_hole_annihilator_rifle":
   case "dominator": case "i_m_final": case "i_m_destruction": case "i_m_ultimate":
   case "chaotic_infinity_matter_dominator_sword": case "charged_i_m_dominator":
   case "i_m_dominator": case "nameless": case "the_obliterator":
   case "the_sword_of_end": case "the_weapon_of_end_god":
   case "the_weapon_of_end": case "the_weapon_of_end_infinity_god":
   case "destroyer_of_matter": return true;
   default: return false;
  }
 }

 public static void rightClick(String id, ItemStack stack, Level w, Player p) {
  switch (id) {
   case "annihilator": Procs.annihilatorRC(w, p); break;
   case "chaoticsword": Procs.chaoticRC(w, p); break;
   case "chunibyo_rifle":
   case "infinity_final_antimatter_annihilator_rifle": Procs.rifleRC(w, p); break;
   case "void_infinity_final_antimatter_black_hole_annihilator_rifle": VoidRiflePower.cast(w, p, stack); break;
   case "chunibyo_weapon_infinity":
   case "chunibyo_weapon": Procs.chunibyoRC(w, p); break;
   case "dominator_infinity": Procs.erc(w, p, stack); break;
   case "i_m_divine_evolved": Procs.evolvedDivineRC(w, p); break;
   case "extendedchaoticsword": Procs.ec(w, p); break;
   case "final_chaotic_matter_sword": FinalChaoticRedLightning.cast(w, p, stack); break;
   case "chaotic_infinity_matter_dominator_sword":
    FinalChaoticRedLightning.cast(w, p, stack);
    Procs.waaSwordRC(w, p); break;
   case "dominator":
   case "the_sword_of_end":
   case "the_weapon_of_end_god":
   case "the_weapon_of_end":
   case "the_weapon_of_end_infinity_god": Procs.endRC(w, p); break;
   case "i_m_final": Procs.finalRC(w, p); break;
   case "i_m_destruction":
   case "i_m_ultimate":
   case "i_m_dominator":
   case "charged_i_m_dominator": Procs.waaSwordRC(w, p); break;
   case "i_m_divine": Procs.divineRC(w, p); break;
   case "nameless":
   case "the_obliterator": Procs.lastRC(w, p); break;
   default: break;
  }
 }

 public static void hit(String id, ItemStack stack, LivingEntity t, LivingEntity a) {
  switch (id) {
   case "annihilator":
   case "chunibyo_rifle":
   case "chunibyo_weapon_infinity": Procs.ahi(t); break;
   case "chunibyo_weapon": Procs.chunibyoHit(t); break;
   case "dominator_infinity": Procs.eh(t); Procs.esw(a); break;
   case "i_m_divine_evolved": Procs.evolvedDivineHit(t); break;
   case "infinity_final_antimatter_annihilator_rifle":
   case "void_infinity_final_antimatter_black_hole_annihilator_rifle": Procs.ifmarh(t); break;
   case "dominator": Procs.imbsh(t); Procs.imbssw(a); break;
   case "i_m_final": Procs.finalHit(t, a); break;
   case "i_m_divine": Procs.divineHit(t); break;
   case "nameless":
   case "the_obliterator": Procs.lastHit(t, a); break;
   case "the_sword_of_end": Procs.evifmah(t); break;
   case "the_weapon_of_end_god":
   case "the_weapon_of_end":
   case "the_weapon_of_end_infinity_god": Procs.twofhit(t); break;
   default: break;
  }
 }

 public static void tick(String id, ItemStack stack, Level w, LivingEntity e, boolean selected) {
  if (e.getHealth() <= 0.0F) return;
  if (id.startsWith("get") || id.equals("gcwi") || id.equals("gimbs") || id.equals("gtwoeg") || id.equals("gtwoeig") || id.equals("gtwofe") || id.equals("geifudaedsi") || id.equals("right_click_me")) {
   if (e instanceof Player) Vouchers.tick(id, stack, (Player) e);
   return;
  }
  if ("extendedchaoticsword".equals(id)) Procs.extendedChaotic(stack);
  if ("charged_i_m_dominator".equals(id)) Procs.chargedDominatorEnchantments(stack);
  if ("chaotic_infinity_matter_dominator_sword".equals(id)) Procs.chargedDominatorEnchantments(stack, 5);
  boolean held = e instanceof Player player ? player.getMainHandItem() == stack || player.getOffhandItem() == stack : selected;
  if (!held) return;
  switch (id) {
   case "annihilator": if (selected) Procs.handBasic(e); GodMode.AINV.apply(e, stack); break;
   case "chunibyo_rifle": if (selected) Procs.handBasic(e); GodMode.CHRINV.apply(e, stack); break;
   case "chunibyo_weapon_infinity":
   case "chunibyo_weapon": if (selected) Procs.handBasic(e); GodMode.CHWI.apply(e, stack); break;
   case "destroyer_of_matter": Procs.destroyerOfMatterTick(e); break;
   case "dominator_infinity": if (selected) Procs.eha(e); GodMode.EIFUDAEDSI.apply(e, stack); break;
   case "i_m_divine_evolved":
   case "i_m_divine": if (selected) Procs.handBasic(e); GodMode.FINAL.apply(e, stack); break;
   case "extendedchaoticsword": break;
   case "infinity_final_antimatter_annihilator_rifle": if (selected) Procs.handBasic(e); GodMode.IFMARINV.apply(e, stack); break;
   case "void_infinity_final_antimatter_black_hole_annihilator_rifle": Procs.handBasic(e); GodMode.IFMARINV.apply(e, stack); break;
   case "dominator": if (selected) Procs.imbsha(e); GodMode.IMBSINV.apply(e, stack); break;
   case "i_m_final": if (selected) Procs.handBasic(e); GodMode.FINAL.apply(e, stack); break;
   case "i_m_destruction": if (selected) Procs.waaSwordHandTick2(e); Procs.waaSwordHandTick(e); break;
   case "i_m_ultimate": if (selected) Procs.ultimateHandParticles(e); Procs.waaSwordHandTick(e); break;
   case "charged_i_m_dominator":
    if (selected) Procs.waaSwordHandTick2(e);
    Procs.waaSwordHandTick(e); Procs.waaSwordParticles(e);
    break;
   case "chaotic_infinity_matter_dominator_sword":
    Procs.waaSwordHandTick2(e); Procs.waaSwordHandTick(e); Procs.waaSwordParticles(e);
    break;
   case "i_m_dominator":
    if (selected) Procs.waaSwordHandTick2(e);
    Procs.waaSwordHandTick(e); Procs.waaSwordParticles(e);
    break;
   case "nameless":
   case "the_obliterator": if (selected) Procs.handBasic(e); GodMode.LAST.apply(e, stack); break;
   case "the_sword_of_end":
   case "the_weapon_of_end_god":
   case "the_weapon_of_end": if (selected) Procs.handBasic(e); GodMode.EVIFAARINV.apply(e, stack); break;
   case "the_weapon_of_end_infinity_god": if (selected) Procs.twoegha(e); GodMode.TWOEIGINVVV.apply(e, stack); break;
   default: break;
  }
 }

 public static void blockDestroyed(String id, ItemStack stack, Level w, BlockPos pos, LivingEntity e) {
  if (id.equals("dominator_infinity")) Procs.dominatorBreak3(w, pos);
 }

 public static void swing(String id, ItemStack stack, LivingEntity e) {
  if (id.equals("the_weapon_of_end_infinity_god")) Procs.twoegSwing(e);
 }
}
