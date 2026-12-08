package com.lord.waa.item;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class WaaBlockItem extends BlockItem {
 private final boolean spinning;

 public WaaBlockItem(Block block, Properties props, boolean spinning) {
  super(block, props);
  this.spinning = spinning;
 }

 @Override
 public void initializeClient(Consumer<IClientItemExtensions> consumer) {

  consumer.accept(new IClientItemExtensions() {
   private BlockEntityWithoutLevelRenderer renderer;
   @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
    if (!WaaBlockItem.this.spinning) return IClientItemExtensions.super.getCustomRenderer();
    if (renderer == null) renderer = com.lord.waa.client.WaaItemRenderer.forItem("final_chaotic_matter_block");
    return renderer;
   }
  });
 }
}
