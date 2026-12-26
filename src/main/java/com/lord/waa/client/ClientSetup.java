package com.lord.waa.client;

import com.lord.waa.Reference;
import com.lord.waa.entity.EntityWaaArrow;
import com.lord.waa.entity.EntityChaoticDragon;
import com.lord.waa.entity.EntityNakroth;
import com.lord.waa.entity.EntityNakrothArrow;
import com.lord.waa.logic.KeyActions;
import com.lord.waa.network.Net;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.MouseEvent;
import com.lord.waa.registry.ModBlocks;
import com.lord.waa.registry.ModItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.block.model.IBakedModel;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

@Mod.EventBusSubscriber(modid = "waa", value = Side.CLIENT)
public final class ClientSetup {
 private ClientSetup() {}

 private static final String[] NAMES = {"bug_strike", "change_gamemode_a", "change_gamemode_c", "change_gamemode_s", "change_gamemode_spectator",
   "destroyer_of_all", "end", "evolved_infinity_final_ultimate_divine_end_dominator_attack", "infinity_killer", "twoeigattack"};
 private static final int[] CODES = {Keyboard.KEY_B, Keyboard.KEY_I, Keyboard.KEY_K, Keyboard.KEY_L, Keyboard.KEY_O,
   Keyboard.KEY_U, Keyboard.KEY_Z, Keyboard.KEY_RETURN, Keyboard.KEY_N, Keyboard.KEY_V};
 private static final KeyBinding[] KEYS = new KeyBinding[10];
 private static final Pattern UNTRANSLATED_ENCHANT_LEVEL = Pattern.compile("enchantment\\.level\\.([A-Za-z0-9_-]+)");
 private static final char[] DARK_COLORS = {'0', '8', '7', '8'};
 private static final char[] RAINBOW_COLORS = {'c', '6', 'e', 'a', 'b', '9', 'd', '5'};

 private static String fixEnchantLevels(String text) {
  Matcher match = UNTRANSLATED_ENCHANT_LEVEL.matcher(text);
  StringBuffer fixed = new StringBuffer();
  while (match.find()) {
   String level = match.group(1);
   String replacement = "INFINITY".equalsIgnoreCase(level)
       ? net.minecraft.client.resources.I18n.format("enchantment.level.INFINITY") : level;
   match.appendReplacement(fixed, Matcher.quoteReplacement(replacement));
  }
  match.appendTail(fixed);
  return fixed.toString();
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
  return result.append(TextFormatting.RESET).toString();
 }

 private static String darkWave(String text) {
  StringBuilder out = new StringBuilder(text.length() * 3);
  double tick = System.currentTimeMillis() / 340.0D;
  for (int i = 0; i < text.length(); i++) {
   char c = text.charAt(i);
   if (c == ' ') { out.append(c); continue; }
   int index = (int)Math.round(1.5D + 1.5D * Math.sin(i * 0.58D - tick));
   index = Math.max(0, Math.min(3, index));
   out.append('\u00A7').append(DARK_COLORS[index]).append(c);
  }
  return out.append(TextFormatting.RESET).toString();
 }

 private static String plain(String line) {
  String text = TextFormatting.getTextWithoutFormattingCodes(line);
  return text == null ? "" : text.trim().toLowerCase(java.util.Locale.ROOT);
 }

 private static boolean mentions(String plain, String attributeKey, String english) {
  return plain.contains(english) || plain.contains(net.minecraft.client.resources.I18n.format(attributeKey).toLowerCase(java.util.Locale.ROOT));
 }

 private static boolean isMainHandHeader(String plain) {
  return "when in main hand:".equals(plain) || plain.equals(plain(net.minecraft.client.resources.I18n.format("item.modifiers.mainhand")));
 }

 private static void removeAttackSpeed(List<String> lines) {
  for (int i = lines.size() - 1; i > 0; i--) {
   if (mentions(plain(lines.get(i)), "attribute.name.generic.attackSpeed", "attack speed")) lines.remove(i);
  }
  for (int i = lines.size() - 1; i > 0; i--) {
   if (isMainHandHeader(plain(lines.get(i))) && (i + 1 >= lines.size() || plain(lines.get(i + 1)).isEmpty())) lines.remove(i);
  }
 }

 private static void describeTierDamage(net.minecraft.item.ItemStack stack, List<String> lines, long trillions) {
  for (int i = lines.size() - 1; i > 0; i--) {
   String text = plain(lines.get(i));
   if (isMainHandHeader(text) || mentions(text, "attribute.name.generic.attackDamage", "attack damage")) lines.remove(i);
  }
  int index = lines.size();
  boolean dominator = false;
  net.minecraft.nbt.NBTTagCompound display = stack.getSubCompound("display");
  if (display != null && display.hasKey("Lore", 9)) {
   net.minecraft.nbt.NBTTagList lore = display.getTagList("Lore", 8);
   for (int l = lore.tagCount() - 1; l >= 0 && index == lines.size(); l--) {
    String wanted = plain(lore.getStringTagAt(l));
    if (wanted.isEmpty()) continue;
    for (int i = lines.size() - 1; i > 0; i--) {
     if (plain(lines.get(i)).equals(wanted)) { index = i + 1; break; }
    }
   }
   dominator = lore.tagCount() > 0 && lore.getStringTagAt(0).contains("Dominator Power");
  }
  String label = net.minecraft.client.resources.I18n.format("tooltip.waa.tier_damage");
  String amount = damageAmount(trillions);
  lines.add(index, dominator
      ? "\u00A74\u00A7l" + label + "\u00A7r\u00A77 \u00A7r\u00A7f\u00A7l\u00A7o" + amount
      : "\u00A77" + label.toUpperCase(java.util.Locale.ROOT) + " \u00A7r\u00A74\u00A7l" + amount.toUpperCase(java.util.Locale.ROOT));
 }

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
      : Double.toString(value).replace(".", net.minecraft.client.resources.I18n.format("tooltip.waa.decimal"));
  return number + " " + net.minecraft.client.resources.I18n.format("tooltip.waa.unit." + power + "." + form);
 }

 @SubscribeEvent
 public static void onItemTooltip(ItemTooltipEvent event) {
  List<String> lines = event.getToolTip();
  if (lines == null || lines.isEmpty()) return;
  for (int i = 0; i < lines.size(); i++) lines.set(i, fixEnchantLevels(lines.get(i)));

  if (event.getItemStack().isEmpty()) return;
  net.minecraft.util.ResourceLocation registry = event.getItemStack().getItem().getRegistryName();
  if (registry != null && "waa".equals(registry.getNamespace())) removeAttackSpeed(lines);
  long trillions = com.lord.waa.logic.TierDamage.trillions(event.getItemStack());
  if (trillions > 0L) {
   describeTierDamage(event.getItemStack(), lines, trillions);
   return;
  }
  if (event.getItemStack().getItem() == ModItems.get("final_chaotic_matter_sword")) {
   String title = net.minecraft.client.resources.I18n.format("item.waa.final_chaotic_matter_sword.name");
   lines.set(0, TextFormatting.DARK_RED + TextFormatting.getTextWithoutFormattingCodes(title));
   String damage = net.minecraft.client.resources.I18n.format("attribute.name.generic.attackDamage");
   String speed = net.minecraft.client.resources.I18n.format("attribute.name.generic.attackSpeed");
   String mainHand = net.minecraft.client.resources.I18n.format("item.modifiers.mainhand");
   for (int i = lines.size() - 1; i > 0; i--) {
    String plain = TextFormatting.getTextWithoutFormattingCodes(lines.get(i));
    if (plain != null && (plain.contains(damage) || plain.contains(speed))) lines.remove(i);
   }
   int mainHandIndex = -1;
   for (int i = 0; i < lines.size(); i++) {
    String plain = TextFormatting.getTextWithoutFormattingCodes(lines.get(i));
    if (plain != null && plain.trim().equals(mainHand.trim())) {
     mainHandIndex = i;
     break;
    }
   }
   if (mainHandIndex < 0) {
    lines.add("");
    lines.add(TextFormatting.GRAY + mainHand);
    mainHandIndex = lines.size() - 1;
   }
   int descriptionIndex = mainHandIndex;
   if (mainHandIndex > 0 && lines.get(mainHandIndex - 1).isEmpty()) descriptionIndex--;
   lines.add(descriptionIndex++, net.minecraft.client.resources.I18n.format("tooltip.waa.final_chaotic_matter_sword.flavor"));
   lines.add(descriptionIndex++, net.minecraft.client.resources.I18n.format("tooltip.waa.final_chaotic_matter_sword.damage_info"));
   if (descriptionIndex == mainHandIndex + 2) lines.add(descriptionIndex, "");
   for (int i = 0; i < lines.size(); i++) {
    String plain = TextFormatting.getTextWithoutFormattingCodes(lines.get(i));
    if (plain != null && plain.trim().equals(mainHand.trim())) {
     lines.add(i + 1, net.minecraft.client.resources.I18n.format("tooltip.waa.final_chaotic_matter_sword.damage"));
     break;
    }
   }
   return;
  }
  if (event.getItemStack().getItem() == ModItems.get("void_infinity_final_antimatter_black_hole_annihilator_rifle")) {
   lines.add(1, TextFormatting.WHITE + net.minecraft.client.resources.I18n.format("tooltip.waa.void_rifle.shot"));
   lines.add(2, TextFormatting.GRAY + net.minecraft.client.resources.I18n.format("tooltip.waa.void_rifle.lightning"));
   lines.add(3, TextFormatting.WHITE + net.minecraft.client.resources.I18n.format("tooltip.waa.void_rifle.invulnerable"));
   lines.add(4, TextFormatting.DARK_GRAY + net.minecraft.client.resources.I18n.format("tooltip.waa.void_rifle.buffs"));
   lines.add(5, TextFormatting.GRAY + net.minecraft.client.resources.I18n.format("tooltip.waa.void_rifle.buffs2"));
   String damage = net.minecraft.client.resources.I18n.format("attribute.name.generic.attackDamage");
   String speed = net.minecraft.client.resources.I18n.format("attribute.name.generic.attackSpeed");
   for (int i = 1; i < lines.size(); i++) {
    String unformatted = TextFormatting.getTextWithoutFormattingCodes(lines.get(i));
    if (unformatted == null) continue;
    if (unformatted.contains(damage)) {
     lines.set(i, TextFormatting.DARK_GRAY + "Void" + TextFormatting.GRAY + " " + damage);
    } else if (unformatted.contains(speed)) {
     lines.set(i, TextFormatting.DARK_GRAY + "Void" + TextFormatting.GRAY + " " + speed);
    }
   }
   return;
  }
  if (event.getItemStack().getItem() == ModItems.get("chaotic_infinity_matter_dominator_sword")) {
   String name = net.minecraft.client.resources.I18n.format("item.waa.chaotic_infinity_matter_dominator_sword.name");
   lines.set(0, darkWave(name));
   for (int i = 1; i < lines.size(); i++) {
    String text = TextFormatting.getTextWithoutFormattingCodes(lines.get(i));
    if (text != null && (text.contains(net.minecraft.client.resources.I18n.format("attribute.name.generic.attackDamage")) || text.contains(net.minecraft.client.resources.I18n.format("attribute.name.generic.attackSpeed")))) {
     lines.set(i, darkWave(text));
    }
   }
   return;
  }
  if (event.getItemStack().getItem() != ModItems.get("charged_i_m_dominator")) return;

  String title = net.minecraft.client.resources.I18n.format("item.waa.charged_i_m_dominator.name");
  lines.set(0, rainbow(title));
  String damage = net.minecraft.client.resources.I18n.format("attribute.name.generic.attackDamage");
  String speed = net.minecraft.client.resources.I18n.format("attribute.name.generic.attackSpeed");
  for (int i = 1; i < lines.size(); i++) {
   String unformatted = TextFormatting.getTextWithoutFormattingCodes(lines.get(i));
   if (unformatted == null) continue;
   if (unformatted.contains(damage)) {
    lines.set(i, rainbow("Infinity") + " " + TextFormatting.GRAY + damage);
   } else if (unformatted.contains(speed)) {
    lines.set(i, rainbow("Infinity") + " " + TextFormatting.GRAY + speed);
   }
  }
 }

 private static final ChargedSwordRenderer MERGED_RENDERER = new ChargedSwordRenderer(false, false, true);
 private static final BlackHoleItemRenderer[] HOLE_RENDERERS = {
     new BlackHoleItemRenderer(0), new BlackHoleItemRenderer(1), new BlackHoleItemRenderer(2)
 };
 private static final ChargedSwordRenderer CHARGED_RENDERER = new ChargedSwordRenderer(false);
 private static final ChargedSwordRenderer INGOT_RENDERER = new ChargedSwordRenderer(true);
 private static final FinalChaoticIngotRenderer FINAL_CHAOTIC_INGOT_RENDERER = new FinalChaoticIngotRenderer();
 private static final FinalChaoticBlockRenderer FINAL_CHAOTIC_BLOCK_RENDERER = new FinalChaoticBlockRenderer();
 private static final VoidRifleRenderer VOID_RIFLE_RENDERER = new VoidRifleRenderer();

 @SubscribeEvent
 public static void models(ModelRegistryEvent e) {
  Item mergedSword = ModItems.get("chaotic_infinity_matter_dominator_sword");
  if (mergedSword != null) mergedSword.setTileEntityItemStackRenderer(MERGED_RENDERER);
  String[] holes = {"mini_black_hole", "black_hole", "big_black_hole"};
  for (int index = 0; index < holes.length; index++) {
   Item hole = ModItems.get(holes[index]);
   if (hole != null) hole.setTileEntityItemStackRenderer(HOLE_RENDERERS[index]);
  }
  Item chargedSword = ModItems.get("charged_i_m_dominator");
  if (chargedSword != null) chargedSword.setTileEntityItemStackRenderer(CHARGED_RENDERER);
  Item chaoticIngot = ModItems.get("chaotic_ingot");
  if (chaoticIngot != null) chaoticIngot.setTileEntityItemStackRenderer(INGOT_RENDERER);
  Item voidRifle = ModItems.get("void_infinity_final_antimatter_black_hole_annihilator_rifle");
  if (voidRifle != null) voidRifle.setTileEntityItemStackRenderer(VOID_RIFLE_RENDERER);
  Item finalChaoticIngot = ModItems.get("final_chaotic_matter_ingot");
  if (finalChaoticIngot != null) finalChaoticIngot.setTileEntityItemStackRenderer(FINAL_CHAOTIC_INGOT_RENDERER);
  Item finalChaoticBlock = Item.getItemFromBlock(ModBlocks.get("final_chaotic_matter_block"));
  if (finalChaoticBlock != null) finalChaoticBlock.setTileEntityItemStackRenderer(FINAL_CHAOTIC_BLOCK_RENDERER);
  for (Item i : ModItems.all().values()) ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
  for (net.minecraft.block.Block b : ModBlocks.all().values()) {
   if (b.getRegistryName().getPath().endsWith("_crop")) continue;
   Item i = Item.getItemFromBlock(b);
   if (i != null) ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(b.getRegistryName(), "inventory"));
  }
  RenderingRegistry.registerEntityRenderingHandler(EntityChaoticDragon.class, new IRenderFactory<EntityChaoticDragon>() {
   @Override public Render<? super EntityChaoticDragon> createRenderFor(RenderManager manager) { return new RenderChaoticDragon(manager); }
  });
  RenderingRegistry.registerEntityRenderingHandler(EntityNakroth.class, new IRenderFactory<EntityNakroth>() {
   @Override public Render<? super EntityNakroth> createRenderFor(RenderManager manager) { return new RenderNakroth(manager); }
  });
  RenderingRegistry.registerEntityRenderingHandler(EntityNakrothArrow.class, new IRenderFactory<EntityNakrothArrow>() {
   @Override public Render<? super EntityNakrothArrow> createRenderFor(RenderManager manager) {
    return new net.minecraft.client.renderer.entity.RenderSnowball<EntityNakrothArrow>(manager, ModItems.get("nakroth_orb"), Minecraft.getMinecraft().getRenderItem());
   }
  });
  RenderingRegistry.registerEntityRenderingHandler(EntityWaaArrow.class, new IRenderFactory<EntityWaaArrow>() {
   @Override public Render<? super EntityWaaArrow> createRenderFor(RenderManager manager) { return new RenderWaaArrow(manager); }
  });
 }

 @SubscribeEvent
 public static void onModelBake(ModelBakeEvent event) {
  wrapGuiModel(event, "charged_i_m_dominator", CHARGED_RENDERER);
  wrapGuiModel(event, "chaotic_infinity_matter_dominator_sword", MERGED_RENDERER);
  wrapVoidRifleModel(event, "void_infinity_final_antimatter_black_hole_annihilator_rifle", VOID_RIFLE_RENDERER);
  for (String hole : new String[]{"mini_black_hole", "black_hole", "big_black_hole"}) {
   ModelResourceLocation loc = new ModelResourceLocation(new ResourceLocation("waa", hole), "inventory");
   IBakedModel original = event.getModelRegistry().getObject(loc);
   if (original != null && !(original instanceof BlackHoleBakedModel))
    event.getModelRegistry().putObject(loc, new BlackHoleBakedModel(original));
  }
  wrapGuiModel(event, "chaotic_ingot", INGOT_RENDERER);
  ModelResourceLocation finalIngotLocation = new ModelResourceLocation(new ResourceLocation("waa", "final_chaotic_matter_ingot"), "inventory");
  IBakedModel finalIngotModel = event.getModelRegistry().getObject(finalIngotLocation);
  if (finalIngotModel != null && !(finalIngotModel instanceof FinalChaoticIngotBakedModel)) {
   event.getModelRegistry().putObject(finalIngotLocation, new FinalChaoticIngotBakedModel(finalIngotModel, FINAL_CHAOTIC_INGOT_RENDERER));
  }
  ModelResourceLocation finalBlockLocation = new ModelResourceLocation(new ResourceLocation("waa", "final_chaotic_matter_block"), "inventory");
  IBakedModel finalBlockModel = event.getModelRegistry().getObject(finalBlockLocation);
  if (finalBlockModel != null && !(finalBlockModel instanceof FinalChaoticBlockBakedModel)) {
   event.getModelRegistry().putObject(finalBlockLocation, new FinalChaoticBlockBakedModel(finalBlockModel));
  }
 }


 private static void wrapVoidRifleModel(ModelBakeEvent event, String itemId, VoidRifleRenderer renderer) {
  ModelResourceLocation location = new ModelResourceLocation(new ResourceLocation("waa", itemId), "inventory");
  IBakedModel original = event.getModelRegistry().getObject(location);
  if (original != null && !(original instanceof VoidRifleBakedModel)) {
   event.getModelRegistry().putObject(location, new VoidRifleBakedModel(original, renderer));
  }
 }

 private static void wrapGuiModel(ModelBakeEvent event, String itemId, ChargedSwordRenderer renderer) {
  ModelResourceLocation location = new ModelResourceLocation(new ResourceLocation("waa", itemId), "inventory");
  IBakedModel original = event.getModelRegistry().getObject(location);
  if (original != null && !(original instanceof ChargedSwordBakedModel)) {
   event.getModelRegistry().putObject(location, new ChargedSwordBakedModel(original, renderer));
  }
 }

 public static void registerKeys() {
  for (int i = 0; i < KEYS.length; i++) {
   KEYS[i] = new KeyBinding("key." + Reference.MOD_ID + "." + NAMES[i], CODES[i], "key.categories.waa");
   ClientRegistry.registerKeyBinding(KEYS[i]);
  }
 }

 @SubscribeEvent
 public static void onMouseWheel(MouseEvent e) {
  if (e.getDwheel() == 0 || Minecraft.getMinecraft().player == null ||
      !Minecraft.getMinecraft().player.isSneaking()) return;
  if (Minecraft.getMinecraft().player.getHeldItemMainhand().getItem() != ModItems.get("crystal_shovel")) return;
  if (Net.CHANNEL == null) return;
  e.setCanceled(true);
  Net.CHANNEL.sendToServer(new Net.ShovelModeMessage(e.getDwheel() > 0 ? 1 : -1));
 }

 @SubscribeEvent
 public static void onKey(InputEvent.KeyInputEvent e) {
  for (int i = 0; i < KEYS.length; i++) {
   if (KEYS[i] != null && KEYS[i].isPressed()) Net.CHANNEL.sendToServer(new Net.KeyMessage(i));
  }
 }
}
