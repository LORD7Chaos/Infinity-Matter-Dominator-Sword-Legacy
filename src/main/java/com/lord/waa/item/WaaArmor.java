package com.lord.waa.item;

import com.lord.waa.Reference;
import com.lord.waa.logic.Procs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WaaArmor extends ArmorItem {
 public static final ArmorMaterial MATERIAL = new WaaArmorMaterial(Reference.MOD_ID + ":infinity", 1024,
   new int[] {1024, 1024, 1024, 1024}, 20, () -> SoundEvents.ARMOR_EQUIP_GENERIC, 10.0F, 5.0F);

 public WaaArmor(ArmorItem.Type type) {
  super(MATERIAL, type, new Item.Properties().fireResistant());
 }

 @Override
 public void onInventoryTick(ItemStack stack, Level level, Player player, int slotIndex, int selectedIndex) {
  if (!level.isClientSide() && getType() == ArmorItem.Type.HELMET && slotIndex == 39) Procs.infinityBodyTick(player);
 }

 @Override
 public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
  return Reference.MOD_ID + ":textures/models/armor/paa_layer_" + (slot == EquipmentSlot.LEGS ? "2" : "1") + ".png";
 }
}
