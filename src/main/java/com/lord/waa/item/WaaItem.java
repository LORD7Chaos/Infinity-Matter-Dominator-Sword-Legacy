package com.lord.waa.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.lord.waa.logic.ItemHooks;
import com.lord.waa.registry.Specs.ItemSpec;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class WaaItem extends Item {
 private static final String CHAOTIC_ATTACK_SPEED_TAG = "WaaChaoticAttackSpeed";
 private static final String CHAOTIC_WAS_SELECTED_TAG = "WaaChaoticWasSelected";
 private static final Set<String> CUSTOM_RENDER = Set.of("charged_i_m_dominator", "chaotic_ingot", "final_chaotic_matter_ingot", "void_infinity_final_antimatter_black_hole_annihilator_rifle", "mini_black_hole", "black_hole", "big_black_hole", "chaotic_infinity_matter_dominator_sword");
 private final ItemSpec spec;

 public WaaItem(ItemSpec spec) {
  super(props(spec));
  this.spec = spec;
 }

 private static Item.Properties props(ItemSpec s) {
  Item.Properties p = new Item.Properties().stacksTo(s.stack).rarity(Rarity.valueOf(s.rarity));
  if (s.fireproof) p = p.fireResistant();
  return p;
 }

 public String id() { return spec.id; }

 @Override public boolean isFoil(ItemStack stack) { return spec.glint || super.isFoil(stack); }

 @Override
 public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
  Multimap<Attribute, AttributeModifier> base = super.getAttributeModifiers(slot, stack);
  if (slot != EquipmentSlot.MAINHAND) return base;
  ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
  b.putAll(base);
  if (spec.damage != 0) b.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", spec.damage, AttributeModifier.Operation.ADDITION));
  if ("final_chaotic_matter_sword".equals(spec.id) || "chaotic_infinity_matter_dominator_sword".equals(spec.id)) {
   int speed = 1;
   CompoundTag tag = stack.getTag();
   if (tag != null && tag.contains(CHAOTIC_ATTACK_SPEED_TAG, 3)) speed = Math.max(1, Math.min(100, tag.getInt(CHAOTIC_ATTACK_SPEED_TAG)));
   b.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", speed - 4.0D, AttributeModifier.Operation.ADDITION));
  } else if (spec.speed != 0) {
   b.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", spec.speed, AttributeModifier.Operation.ADDITION));
  }
  return b.build();
 }

 @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return spec.tool ? 128000.0F : super.getDestroySpeed(stack, state); }
 @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return spec.tool || super.isCorrectToolForDrops(stack, state); }
 @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return slotChanged || oldStack.getItem() != newStack.getItem(); }

 @Override
 public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
  ItemStack stack = player.getItemInHand(hand);
  if (!level.isClientSide()) ItemHooks.rightClick(spec.id, stack, level, player);
  return InteractionResultHolder.success(stack);
 }

 @Override
 public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
  if (!attacker.level().isClientSide()) ItemHooks.hit(spec.id, stack, target, attacker);
  return true;
 }

 @Override
 public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
  super.inventoryTick(stack, level, entity, slot, selected);
  if (level.isClientSide()) return;
  if (entity instanceof Player && ("final_chaotic_matter_sword".equals(spec.id) || "chaotic_infinity_matter_dominator_sword".equals(spec.id))) {
   CompoundTag tag = stack.getOrCreateTag();
   if (selected) {
    if (!tag.getBoolean(CHAOTIC_WAS_SELECTED_TAG)) {
     tag.putInt(CHAOTIC_ATTACK_SPEED_TAG, 1 + level.random.nextInt(100));
     tag.putBoolean(CHAOTIC_WAS_SELECTED_TAG, true);
    }
   } else {
    if (tag.getBoolean(CHAOTIC_WAS_SELECTED_TAG)) tag.putBoolean(CHAOTIC_WAS_SELECTED_TAG, false);
    if (!tag.contains(CHAOTIC_ATTACK_SPEED_TAG, 3)) tag.putInt(CHAOTIC_ATTACK_SPEED_TAG, 1 + level.random.nextInt(100));
   }
  }
  if (entity instanceof LivingEntity) ItemHooks.tick(spec.id, stack, level, (LivingEntity) entity, selected);
 }

 @Override
 public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
  if (!level.isClientSide()) ItemHooks.blockDestroyed(spec.id, stack, level, pos, entity);
  return true;
 }

 @Override
 public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
  if (!entity.level().isClientSide()) ItemHooks.swing(spec.id, stack, entity);
  return false;
 }

 @Override
 public void initializeClient(Consumer<IClientItemExtensions> consumer) {

  consumer.accept(new IClientItemExtensions() {
   private BlockEntityWithoutLevelRenderer renderer;
   @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
    ItemSpec currentSpec = WaaItem.this.spec;
    if (currentSpec == null || !CUSTOM_RENDER.contains(currentSpec.id)) {
     return IClientItemExtensions.super.getCustomRenderer();
    }
    if (renderer == null) renderer = com.lord.waa.client.WaaItemRenderer.forItem(currentSpec.id);
    return renderer;
   }
  });
 }
}
