package ru.skycore.ui.recovered;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class RecoveredUnClass extends Screen {
   private final List<RecoveredUnClass.Page> pages;
   private static final int PANEL_HEIGHT = 76;
   private int ticks;
   private int index;
   private static final int PANEL_WIDTH = 176;
   private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");

   public void tick() {
      this.ticks++;
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void turn(int var1) {
      this.index = Math.floorMod(this.index + var1, this.pages.size());
      this.ticks = 0;
   }

   public void init() {
      if (this.pages.size() > 1) {
         int var1 = this.panelTop() + 76 + 2;
         this.addRenderableWidget(Button.builder(Component.literal("‹"), var1x -> this.turn(-1)).bounds(this.width / 2 - 24, var1, 22, 18).build());
         this.addRenderableWidget(Button.builder(Component.literal("›"), var1x -> this.turn(1)).bounds(this.width / 2 + 2, var1, 24, 18).build());
      }
   }

   private void slot(GuiGraphicsExtractor var1, int var2, int var3, ItemStack var4, int var5, int var6) {
      if (!var4.isEmpty()) {
         var1.item(var4, var2, var3);
         var1.itemDecorations(this.font, var4, var2, var3);
         if (var5 >= var2 && var5 < var2 + 16 && var6 >= var3 && var6 < var3 + 16) {
            var1.fill(var2, var3, var2 + 16, var3 + 16, -2130706433);
            var1.setTooltipForNextFrame(this.font, var4, var5, var6);
         }
      }
   }

   public RecoveredUnClass(List<RecoveredUnClass.Page> var1) {
      super(Component.translatable("container.crafting"));
      this.pages = List.copyOf(var1);
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      int var5 = (this.width - 176) / 2;
      int var6 = this.panelTop();
      RecoveredUnClass.Page var7 = this.pages.get(this.index);
      var1.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, var5, var6, 0.0F, 0.0F, 176, 72, 256, 256);
      var1.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, var5, var6 + 72, 0.0F, 162.0F, 176, 4, 256, 256);
      var1.text(this.font, this.getTitle(), var5 + 29, var6 + 6, -12566464, false);

      for (int var8 = 0; var8 < var7.slots().size(); var8++) {
         List<ItemStack> var9 = var7.slots().get(var8);
         if (!var9.isEmpty()) {
            ItemStack var10 = var9.get(Math.floorMod(this.ticks / 24, var9.size()));
            this.slot(var1, var5 + 30 + var8 % var7.rowWidth() * 18, var6 + 17 + var8 / var7.rowWidth() * 18, var10, var2, var3);
         }
      }

      this.slot(var1, var5 + 124, var6 + 35, var7.result(), var2, var3);
      super.extractRenderState(var1, var2, var3, var4);
   }

   private int panelTop() {
      return (this.height - 76 - (this.pages.size() > 1 ? 20 : 0)) / 2;
   }

   public record Page(String name, ItemStack result, int rowWidth, List<List<ItemStack>> slots) {
      public Page {
      }
   }
}
