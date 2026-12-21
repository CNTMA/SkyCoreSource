package ru.skycore.ui.recovered;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.skycore.module.render.DuplisheModule;

public final class RecoveredNlClass extends Screen {
   private final DuplisheModule scene;

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -1334837248);
      String var5 = this.getTitle().getString();
      String var6 = "Мама-птица сбила вас на питбайке";
      var1.text(this.font, var5, (this.width - this.font.width(var5)) / 2, this.height / 2 - 35, -1, true);
      var1.text(this.font, var6, (this.width - this.font.width(var6)) / 2, this.height / 2 - 10, -1, true);
      super.extractRenderState(var1, var2, var3, var4);
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void init() {
      this.addRenderableWidget(
         Button.builder(Component.literal("Вернуться"), var1 -> this.onClose()).bounds(this.width / 2 - 100, this.height / 2 + 35, 200, 20).build()
      );
   }

   public void onClose() {
      this.scene.setEnabled(false);
      this.minecraft.setScreenAndShow(null);
   }

   public RecoveredNlClass(DuplisheModule var1) {
      super(Component.literal("Вы умерли!"));
      this.scene = var1;
   }
}
