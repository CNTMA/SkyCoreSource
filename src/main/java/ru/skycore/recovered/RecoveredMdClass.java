package ru.skycore.recovered;

import it.unimi.dsi.fastutil.Hash.Strategy;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import ru.skycore.mixin.GuiGraphicsExtractorMixin_j;

public final class RecoveredMdClass {
   private final Object2ObjectOpenCustomHashMap<ItemStack, RecoveredMdClass.Entry> entries;
   private long tick;
   private Object level;
   private boolean showGlint;
   private Object player;
   private static final Strategy<ItemStack> STACKS = new RecoveredMdClass.Anonymous1();

   public RecoveredMdClass() {
      this.entries = new Object2ObjectOpenCustomHashMap(STACKS);
      this.tick = Long.MIN_VALUE;
   }

   public void clear() {
      this.entries.clear();
      this.level = null;
      this.player = null;
      this.tick = Long.MIN_VALUE;
   }

   public void draw(GuiGraphicsExtractor var1, ItemStack var2, boolean var3) {
      if (!var2.isEmpty()) {
         Minecraft var4 = Minecraft.getInstance();
         long var5 = var4.level == null ? 0L : var4.level.getGameTime();
         if (this.level != var4.level || this.player != var4.player || this.tick != var5 || this.showGlint != var3) {
            this.entries.clear();
            this.level = var4.level;
            this.player = var4.player;
            this.tick = var5;
            this.showGlint = var3;
         }

         Identifier var7 = (Identifier)var2.get(DataComponents.ITEM_MODEL);
         ItemModel var8 = var7 == null ? null : var4.getModelManager().getItemModel(var7);
         RecoveredMdClass.Entry var9 = (RecoveredMdClass.Entry)this.entries.get(var2);
         if (var9 == null || var9.model != var8 || var9.state.isAnimated()) {
            ItemStack var10 = var2.copy();
            ItemStack var11 = iconStack(var10, var3);
            TrackingItemStackRenderState var12 = new TrackingItemStackRenderState();
            var4.getItemModelResolver().updateForTopItem(var12, var11, ItemDisplayContext.GUI, var4.level, var4.player, 0);
            var9 = new RecoveredMdClass.Entry(var8, var12);
            if (this.entries.size() >= 512) {
               this.entries.clear();
            }

            this.entries.put(var10, var9);
         }

         ((GuiGraphicsExtractorMixin_j)var1).getGuiRenderState().addItem(new GuiItemRenderState(new Matrix3x2f(var1.pose()), var9.state, 0, 0, null));
      }
   }

   public static ItemStack iconStack(ItemStack var0, boolean var1) {
      if (!var1 && var0.hasFoil()) {
         ItemStack var2 = var0.copy();
         var2.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
         return var2;
      } else {
         return var0;
      }
   }

   public static class Anonymous1 implements Strategy<ItemStack> {
      public Anonymous1() {
      }

      public int hashCode(ItemStack var1) {
         return var1 == null ? 0 : 31 * ItemStack.hashItemAndComponents(var1) + var1.getCount();
      }

      public boolean equals(ItemStack var1, ItemStack var2) {
         return var1 == var2 || var1 != null && var2 != null && ItemStack.matches(var1, var2);
      }
   }

   public record Entry(Object model, TrackingItemStackRenderState state) {
      public Entry {
      }
   }
}
