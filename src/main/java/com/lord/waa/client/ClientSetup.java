package com.lord.waa.client;

import com.lord.waa.Reference;
import com.lord.waa.network.Net;
import com.lord.waa.registry.ModEntities;
import com.lord.waa.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClientSetup {
 private ClientSetup() {}

 private static final String[] NAMES = {"bug_strike", "change_gamemode_a", "change_gamemode_c", "change_gamemode_s", "change_gamemode_spectator",
   "destroyer_of_all", "end", "evolved_infinity_final_ultimate_divine_end_dominator_attack", "infinity_killer", "twoeigattack"};
 private static final int[] CODES = {GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_I, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_L, GLFW.GLFW_KEY_O,
   GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_V};
 private static final KeyMapping[] KEYS = new KeyMapping[10];
 private static final char[] RAINBOW_COLORS = {'c', '6', 'e', 'a', 'b', '9', 'd', '5'};
 private static final String[] BEWLR_IDS = {"charged_i_m_dominator", "chaotic_ingot", "final_chaotic_matter_ingot", "final_chaotic_matter_block", "mini_black_hole", "black_hole", "big_black_hole", "void_infinity_final_antimatter_black_hole_annihilator_rifle", "chaotic_infinity_matter_dominator_sword"};

 @Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
 public static final class ModBus {
  @SubscribeEvent
  public static void keys(RegisterKeyMappingsEvent e) {
   for (int i = 0; i < KEYS.length; i++) {
    KEYS[i] = new KeyMapping("key." + Reference.MOD_ID + "." + NAMES[i], CODES[i], "key.categories.waa");
    e.register(KEYS[i]);
   }
  }

  @SubscribeEvent
  public static void bakedModels(ModelEvent.ModifyBakingResult e) {
   wrapWeapon(e, "void_infinity_final_antimatter_black_hole_annihilator_rifle", false);
   wrapWeapon(e, "chaotic_infinity_matter_dominator_sword", true);
  }

  private static void wrapWeapon(ModelEvent.ModifyBakingResult event, String id, boolean guiOnly) {
   ModelResourceLocation key = new ModelResourceLocation(new ResourceLocation(Reference.MOD_ID, id), "inventory");
   BakedModel model = event.getModels().get(key);
   if (model != null && !(model instanceof WeaponEffectsBakedModel)) {
    event.getModels().put(key, new WeaponEffectsBakedModel(model, guiOnly));
   }
  }

  @SubscribeEvent
  public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
   e.registerEntityRenderer(ModEntities.ARROW.get(), ThrownItemRenderer::new);
   e.registerEntityRenderer(ModEntities.CHAOTIC_DRAGON.get(), RenderChaoticDragon::new);
   e.registerEntityRenderer(ModEntities.NAKROTH.get(), RenderNakroth::new);
   e.registerEntityRenderer(ModEntities.NAKROTH_POWERFUL.get(), RenderNakroth::new);
   e.registerEntityRenderer(ModEntities.NAKROTH_ORB.get(), ThrownItemRenderer::new);
  }

  @SubscribeEvent
  public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
   e.registerLayerDefinition(RenderNakroth.LAYER, RenderNakroth::createLayer);
  }

  @SubscribeEvent
  public static void models(ModelEvent.RegisterAdditional e) {
   for (String id : BEWLR_IDS) e.register(WaaItemRenderer.baseModelOf(id));
  }
 }

 @Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT)
 public static final class ForgeBus {
  @SubscribeEvent
  public static void onClientTick(TickEvent.ClientTickEvent e) {
   if (e.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null || Net.CHANNEL == null) return;
   for (int i = 0; i < KEYS.length; i++) {
    while (KEYS[i] != null && KEYS[i].consumeClick()) Net.CHANNEL.sendToServer(new Net.KeyMessage(i));
   }
  }

  @SubscribeEvent
  public static void onMouseWheel(InputEvent.MouseScrollingEvent e) {
   Minecraft mc = Minecraft.getInstance();
   if (e.getScrollDelta() == 0 || mc.player == null || mc.screen != null || !mc.player.isShiftKeyDown()) return;
   if (mc.player.getMainHandItem().getItem() != ModItems.get("crystal_shovel") || Net.CHANNEL == null) return;
   e.setCanceled(true);
   Net.CHANNEL.sendToServer(new Net.ShovelModeMessage(e.getScrollDelta() > 0 ? 1 : -1));
  }

  @SubscribeEvent
  public static void onItemTooltip(ItemTooltipEvent event) {
   List<Component> lines = event.getToolTip();
   if (lines == null || lines.isEmpty()) return;
   for (Component line : lines) fixEnchantLevels(line);
   ItemStack stack = event.getItemStack();
   if (stack.isEmpty()) return;
   net.minecraft.resources.ResourceLocation registry = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
   if (registry != null && Reference.MOD_ID.equals(registry.getNamespace())) removeAttackSpeed(lines);
   long trillions = com.lord.waa.logic.TierDamage.trillions(stack);
   if (trillions > 0L) {
    describeTierDamage(stack, lines, trillions);
    return;
   }
   if (stack.getItem() == ModItems.get("void_infinity_final_antimatter_black_hole_annihilator_rifle")) {
    String[] keys = {"shot", "lightning", "invulnerable", "buffs", "buffs2"};
    net.minecraft.ChatFormatting[] colors = {ChatFormatting.WHITE, ChatFormatting.GRAY, ChatFormatting.WHITE, ChatFormatting.DARK_GRAY, ChatFormatting.GRAY};
    for (int i = 0; i < keys.length; i++) lines.add(i + 1, Component.translatable("tooltip.waa.void_rifle." + keys[i]).withStyle(colors[i]));
    return;
   }
   if (stack.getItem() == ModItems.get("final_chaotic_matter_sword") || stack.getItem() == ModItems.get("chaotic_infinity_matter_dominator_sword")) {
    chaoticSword(lines, stack.getItem() == ModItems.get("chaotic_infinity_matter_dominator_sword")); return;
   }
   if (stack.getItem() != ModItems.get("charged_i_m_dominator")) return;

   String title = ChatFormatting.stripFormatting(I18n.get("item.waa.charged_i_m_dominator"));
   lines.set(0, Component.literal(rainbow(title)));
   String damage = I18n.get("attribute.name.generic.attack_damage");
   String speed = I18n.get("attribute.name.generic.attack_speed");
   for (int i = 1; i < lines.size(); i++) {
    String plain = lines.get(i).getString();
    if (plain.contains(damage)) lines.set(i, Component.literal(rainbow("Infinity") + " \u00A77" + damage));
    else if (plain.contains(speed)) lines.set(i, Component.literal(rainbow("Infinity") + " \u00A77" + speed));
   }
  }
 }

 private static void fixEnchantLevels(Component c) {
  List<Component> siblings = c.getSiblings();
  for (int i = 0; i < siblings.size(); i++) {
   Component s = siblings.get(i);
   if (s.getContents() instanceof TranslatableContents tc && tc.getKey().startsWith("enchantment.level.") && !I18n.exists(tc.getKey())) {
    siblings.set(i, Component.literal(tc.getKey().substring("enchantment.level.".length())).withStyle(s.getStyle()));
   } else {
    fixEnchantLevels(s);
   }
  }
 }

 private static String rainbow(String plain) {
  if (plain == null) return "";
  int shift = (int) ((System.currentTimeMillis() / 120L) % RAINBOW_COLORS.length);
  StringBuilder result = new StringBuilder(plain.length() * 3);
  int index = 0;
  for (int i = 0; i < plain.length(); i++) {
   char c = plain.charAt(i);
   if (c == ' ') { result.append(c); continue; }
   result.append('\u00A7').append(RAINBOW_COLORS[(index++ + shift) % RAINBOW_COLORS.length]).append(c);
  }
  return result.append(ChatFormatting.RESET).toString();
 }

 private static String plain(String text) {
  String stripped = ChatFormatting.stripFormatting(text);
  return stripped == null ? "" : stripped.trim().toLowerCase(java.util.Locale.ROOT);
 }

 private static String plain(Component line) { return plain(line.getString()); }

 private static boolean mentions(String plain, String attributeKey, String english) {
  return plain.contains(english) || plain.contains(I18n.get(attributeKey).toLowerCase(java.util.Locale.ROOT));
 }

 private static boolean isMainHandHeader(String plain) {
  return "when in main hand:".equals(plain) || plain.equals(plain(I18n.get("item.modifiers.mainhand")));
 }

 /** Drops attack speed from both the vanilla attribute block and the hand-written lore. */
 private static void removeAttackSpeed(List<Component> lines) {
  for (int i = lines.size() - 1; i > 0; i--) {
   if (mentions(plain(lines.get(i)), "attribute.name.generic.attack_speed", "attack speed")) lines.remove(i);
  }
  for (int i = lines.size() - 1; i > 0; i--) {
   if (isMainHandHeader(plain(lines.get(i))) && (i + 1 >= lines.size() || plain(lines.get(i + 1)).isEmpty())) lines.remove(i);
  }
 }

 /** Writes the real hit damage in the same style as the weapon's lore of powers. */
 private static void describeTierDamage(ItemStack stack, List<Component> lines, long trillions) {
  for (int i = lines.size() - 1; i > 0; i--) {
   String text = plain(lines.get(i));
   if (isMainHandHeader(text) || mentions(text, "attribute.name.generic.attack_damage", "attack damage")) lines.remove(i);
  }
  int index = lines.size();
  boolean dominator = false;
  net.minecraft.nbt.CompoundTag display = stack.getTagElement("display");
  if (display != null && display.contains("Lore", 9)) {
   net.minecraft.nbt.ListTag lore = display.getList("Lore", 8);
   for (int l = lore.size() - 1; l >= 0 && index == lines.size(); l--) {
    Component line = Component.Serializer.fromJson(lore.getString(l));
    if (line == null || plain(line).isEmpty()) continue;
    for (int i = lines.size() - 1; i > 0; i--) {
     if (plain(lines.get(i)).equals(plain(line))) { index = i + 1; break; }
    }
   }
   dominator = !lore.isEmpty() && lore.getString(0).contains("Dominator Power");
  }
  String label = I18n.get("tooltip.waa.tier_damage");
  String amount = damageAmount(trillions);
  lines.add(index, Component.literal(dominator
      ? "\u00A74\u00A7l" + label + "\u00A7r\u00A77 \u00A7r\u00A7f\u00A7l\u00A7o" + amount
      : "\u00A77" + label.toUpperCase(java.util.Locale.ROOT) + " \u00A7r\u00A74\u00A7l" + amount.toUpperCase(java.util.Locale.ROOT)));
 }

 /** 2500 trillion reads as "2,5 quadrillion", with the Russian plural forms from the lang file. */
 private static String damageAmount(long trillions) {
  double value = trillions;
  int power = 12;
  while (value >= 1000.0D) { value /= 1000.0D; power += 3; }
  long whole = (long) value;
  String form;
  if (value != whole) form = "few";
  else if (whole % 10 == 1 && whole % 100 != 11) form = "one";
  else if (whole % 10 >= 2 && whole % 10 <= 4 && (whole % 100 < 12 || whole % 100 > 14)) form = "few";
  else form = "many";
  String number = value == whole ? Long.toString(whole)
      : Double.toString(value).replace(".", I18n.get("tooltip.waa.decimal"));
  return number + " " + I18n.get("tooltip.waa.unit." + power + "." + form);
 }

 private static boolean isMainHandLine(Component line, String mainHand) { return line.getString().trim().equals(mainHand.trim()); }

 private static void chaoticSword(List<Component> lines, boolean combined) {
  String title = ChatFormatting.stripFormatting(I18n.get(combined ? "item.waa.chaotic_infinity_matter_dominator_sword" : "item.waa.final_chaotic_matter_sword"));
  lines.set(0, combined ? Component.literal(rainbow(title)) : Component.literal(title).withStyle(ChatFormatting.DARK_RED));
  String damage = I18n.get("attribute.name.generic.attack_damage");
  String speed = I18n.get("attribute.name.generic.attack_speed");
  String mainHand = I18n.get("item.modifiers.mainhand");
  for (int i = lines.size() - 1; i > 0; i--) {
   String plain = lines.get(i).getString();
   if (plain.contains(damage) || plain.contains(speed)) lines.remove(i);
  }
  int mainHandIndex = -1;
  for (int i = 0; i < lines.size(); i++) if (isMainHandLine(lines.get(i), mainHand)) { mainHandIndex = i; break; }
  if (mainHandIndex < 0) {
   lines.add(Component.empty());
   lines.add(Component.literal(mainHand).withStyle(ChatFormatting.GRAY));
   mainHandIndex = lines.size() - 1;
  }
  int descriptionIndex = mainHandIndex;
  if (mainHandIndex > 0 && lines.get(mainHandIndex - 1).getString().isEmpty()) descriptionIndex--;
  lines.add(descriptionIndex++, Component.literal(I18n.get("tooltip.waa.final_chaotic_matter_sword.flavor")));
  lines.add(descriptionIndex++, Component.literal(I18n.get("tooltip.waa.final_chaotic_matter_sword.damage_info")));
  if (descriptionIndex == mainHandIndex + 2) lines.add(descriptionIndex, Component.empty());
  for (int i = 0; i < lines.size(); i++) {
   if (isMainHandLine(lines.get(i), mainHand)) {
    lines.add(i + 1, Component.literal(I18n.get("tooltip.waa.final_chaotic_matter_sword.damage")));
    break;
   }
  }
 }
}
