package ru.skycore.ui.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import ru.skycore.config.ConfigManager;
import ru.skycore.input.KeyInput;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredUhClass;
import ru.skycore.recovered.RecoveredUlClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.Setting;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.hud.HotkeysHud;

public final class RecoveredUmClass extends Screen {
   private static final float PAD = 8.0F;
   private float maxScroll;
   private final List<RecoveredUmClass.Hit> hits = new ArrayList<>();
   private static final float HEADER = 25.0F;
   private final ConfigManager config;
   private final ModuleRegistry modules;
   private final ThemeManager themes;
   private Module bindingModule;
   private KeybindSetting bindingSetting;
   private final long openedAt = System.nanoTime();
   private static final float ROW = 15.0F;
   private static final float GROUP_GAP = 14.0F;
   private final ClickGUIModule clickGui;
   private float scroll;

   private List<RecoveredUmClass.Row> settingRows() {
      ArrayList var1 = new ArrayList();

      for (Module var3 : this.modules.getModules()) {
         if (!(var3 instanceof ClickGUIModule)) {
            for (Setting var5 : var3.getSettings()) {
               if (var5 instanceof KeybindSetting var6 && var5.isVisible() && (var6.get() != -1 || var6 == this.bindingSetting)) {
                  var1.add(new RecoveredUmClass.Row(var3, var6, var3.getName(), RecoveredUuClass.text(var6.getName()), var6.get()));
               }
            }
         }
      }

      return var1;
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (this.bindingModule == null && this.bindingSetting == null) {
         if (var1.button() == 0) {
            for (RecoveredUmClass.Hit var4 : this.hits) {
               if (var4.contains(var1.x(), var1.y())) {
                  if (var4.row().setting() != null) {
                     this.bindingSetting = var4.row().setting();
                  } else {
                     this.bindingModule = var4.row().module();
                  }

                  return true;
               }
            }
         }

         return super.mouseClicked(var1, var2);
      } else {
         this.finishBinding(1000 + var1.button());
         return true;
      }
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      RecoveredMhClass.enter2D(var1, this.minecraft.getDeltaTracker());
      RecoveredMfClass.beginFrame();
      InterfaceModule var5 = this.modules.get(InterfaceModule.class).orElse(null);
      if (var5 != null) {
         RecoveredMfClass.setHudSuperellipse(true);
         RecoveredMfClass.setHudPanelStyle(false, var5.glowEnabled());
      }

      try {
         this.drawPanel();
         RecoveredMfClass.flush();
      } finally {
         RecoveredMfClass.setHudSuperellipse(false);
         RecoveredMfClass.setHudPanelStyle(true, false);
         RecoveredMhClass.exit2D();
      }
   }

   public boolean keyPressed(KeyEvent var1) {
      int var2 = var1.key();
      if (this.bindingModule == null && this.bindingSetting == null) {
         if (var2 == 256) {
            this.onClose();
            return true;
         } else {
            return super.keyPressed(var1);
         }
      } else {
         this.finishBinding(var2 != 256 && var2 != 261 ? var2 : -1);
         return true;
      }
   }

   private float drawRows(List<RecoveredUmClass.Row> var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      for (RecoveredUmClass.Row var10 : var1) {
         if (var3 + 15.0F * var7 >= var5 && var3 <= var5 + var6) {
            if (this.binding(var10)) {
               float var11 = 2.0F * var7;
               RecoveredMfClass.rect(var2 + 4.0F * var7, var3 - var11, var4 - 8.0F * var7, 14.0F * var7)
                  .color(opacity(this.themes.accent(), var8 * 0.16F))
                  .radius(6.0F * var7)
                  .draw();
            }

            float var22 = var3;
            String var12 = RecoveredUhClass.category(var10.module().getCategory());
            float var13 = RecoveredMzClass.clickGuiIcons().getWidth(var12, 10.0F * var7);
            RecoveredMfClass.text(var2 + 9.0F * var7, var22 - 6.2F * var7, 10.0F * var7, var12)
               .font(RecoveredMzClass.clickGuiIcons())
               .color(opacity(this.themes.accent(), var8))
               .draw();
            float var14 = var2 + 8.0F * var7 + var13 + 4.5F * var7;
            if (var10.owner() != null) {
               String var15 = var10.owner() + " - ";
               RecoveredMfClass.text(var14, var22, 10.0F * var7, var15).font(RecoveredMzClass.hudRegular()).color(opacity(-1, var8 * 0.5F)).draw();
               var14 += RecoveredMzClass.hudRegular().getWidth(var15, 10.0F * var7);
            }

            RecoveredMfClass.text(var14, var22, 10.0F * var7, var10.label()).font(RecoveredMzClass.hudRegular()).color(opacity(-1, var8)).draw();
            String var23 = this.keyLabel(var10);
            float var16 = RecoveredMzClass.hudRegular().getWidth(var23, 10.0F * var7);
            RecoveredMfClass.text(var2 + var4 - 8.0F * var7 - var16, var22, 10.0F * var7, var23)
               .font(RecoveredMzClass.hudRegular())
               .color(opacity(-1, var8 * 0.6F))
               .draw();
            float var17 = Math.max(var3, var5);
            float var18 = Math.min(var3 + 15.0F * var7, var5 + var6);
            this.hits.add(new RecoveredUmClass.Hit(var2, var17, var4, var18 - var17, var10));
         }

         var3 += 15.0F * var7;
      }

      return var3;
   }

   private void drawPanel() {
      this.hits.clear();
      List<RecoveredUmClass.Row> var1 = this.moduleRows();
      List<RecoveredUmClass.Row> var2 = this.settingRows();
      int var3 = !var1.isEmpty() && !var2.isEmpty() ? 1 : 0;
      int var4 = var1.size() + var2.size();
      InterfaceModule var5 = this.modules.get(InterfaceModule.class).orElse(null);
      float var6 = Math.max(0.6666667F, this.minecraft.getWindow().getGuiScale() / 3.0F) * 0.45F / 0.5F * (var5 == null ? 1.0F : var5.size("Hotkeys"));
      float var7 = 112.0F * var6;
      var7 = Math.max(
         var7,
         32.0F * var6 + RecoveredMzClass.hudRegular().getWidth("Client Binds", 10.0F * var6) + RecoveredMzClass.csGuiIcons().getWidth("\ue004", 12.0F * var6)
      );

      for (Object recoveredElement176 : var1) {
         RecoveredUmClass.Row var9 = (RecoveredUmClass.Row)recoveredElement176;
         var7 = Math.max(var7, this.rowWidth(var9, var6));
      }

      for (Object recoveredElement180 : var2) {
         RecoveredUmClass.Row var26 = (RecoveredUmClass.Row)recoveredElement180;
         var7 = Math.max(var7, this.rowWidth(var26, var6));
      }

      var7 = Math.min(var7, this.width - 20.0F);
      float var25 = (22.0F + Math.max(0, var4 - 1) * 15.0F) * var6 + (var3 != 0 ? 14.0F * var6 : 0.0F);
      float var27 = Math.min(var25, Math.max(15.0F * var6, this.height - 25.0F * var6 - 20.0F));
      this.maxScroll = Math.max(0.0F, var25 - var27);
      this.scroll = Math.max(0.0F, Math.min(this.scroll, this.maxScroll));
      float var10 = 25.0F * var6 + var27;
      float var11 = (this.width - var7) * 0.5F;
      float var12 = (this.height - var10) * 0.5F;
      float var13 = Math.min(1.0F, (float)(System.nanoTime() - this.openedAt) / 1.8E8F);
      float var14 = var13 * var13 * (3.0F - 2.0F * var13);
      var12 += (1.0F - var14) * 10.0F * var6;
      RecoveredMfClass.rect(0.0F, 0.0F, this.width, this.height).color(opacity(-16777216, 0.15F * var14)).draw();
      HotkeysHud.drawPanel(var11, var12, var7, 25.0F * var6, var10, 10.0F * var6, var6, 1.0F, var14);
      RecoveredMfClass.text(var11 + 11.0F * var6, var12 + 7.5F * var6, 10.0F * var6, "Client Binds")
         .font(RecoveredMzClass.hudRegular())
         .color(opacity(-1, var14))
         .draw();
      float var15 = 12.0F * var6;
      float var16 = RecoveredMzClass.csGuiIcons().getWidth("\ue004", var15);
      RecoveredMfClass.text(var11 + var7 - 12.0F * var6 - var16, var12 + 6.5F * var6, var15, "\ue004")
         .font(RecoveredMzClass.csGuiIcons())
         .color(opacity(this.themes.accent(), var14))
         .draw();
      float var17 = var12 + 25.0F * var6;
      RecoveredMfClass.pushScissor(var11, var17, var7, var27);

      try {
         float var18 = var17 + 6.0F * var6 - this.scroll;
         if (var4 == 0) {
            RecoveredMfClass.text(var11 + 8.0F * var6, var18 + 2.0F * var6, 10.0F * var6, RecoveredUuClass.text("No binds assigned"))
               .font(RecoveredMzClass.hudRegular())
               .color(opacity(-1, var14 * 0.5F))
               .draw();
         }

         var18 = this.drawRows(var1, var11, var18, var7, var17, var27, var6, var14);
         if (var3 != 0) {
            var18 += 4.5F * var6;
            RecoveredMfClass.rect(var11 + 8.0F * var6, var18, var7 - 16.0F * var6, Math.max(0.5F, var6 * 0.5F)).color(opacity(-1, var14 * 0.12F)).draw();
            var18 += 9.5F * var6;
         }

         this.drawRows(var2, var11, var18, var7, var17, var27, var6, var14);
      } finally {
         RecoveredMfClass.popScissor();
      }
   }

   private String keyLabel(RecoveredUmClass.Row var1) {
      return this.binding(var1) ? "..." : KeyInput.name(var1.key());
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      this.scroll = Math.max(0.0F, Math.min(this.maxScroll, this.scroll - (float)var7 * 24.0F));
      return true;
   }

   private float rowWidth(RecoveredUmClass.Row var1, float var2) {
      String var3 = var1.owner() == null ? var1.label() : var1.owner() + " - " + var1.label();
      return 46.0F * var2
         + RecoveredMzClass.hudRegular().getWidth(var3, 10.0F * var2)
         + RecoveredMzClass.hudRegular().getWidth(this.keyLabel(var1), 10.0F * var2);
   }

   private boolean binding(RecoveredUmClass.Row var1) {
      return var1.setting() == null ? var1.module() == this.bindingModule : var1.setting() == this.bindingSetting;
   }

   public RecoveredUmClass(ModuleRegistry var1, ThemeManager var2, ConfigManager var3, ClickGUIModule var4) {
      super(Component.literal("Client Binds"));
      this.modules = var1;
      this.themes = var2;
      this.config = var3;
      this.clickGui = var4;
   }

   private List<RecoveredUmClass.Row> moduleRows() {
      ArrayList var1 = new ArrayList();

      for (Module var3 : this.modules.getModules()) {
         if (!(var3 instanceof ClickGUIModule) && (var3.getKeyBind() != -1 || var3 == this.bindingModule)) {
            var1.add(new RecoveredUmClass.Row(var3, null, null, var3.getName(), var3.getKeyBind()));
         }
      }

      return var1;
   }

   private static int opacity(int var0, float var1) {
      int var2 = Math.round((var0 >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, var1)));
      return var0 & 16777215 | var2 << 24;
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   private void finishBinding(int var1) {
      if (this.bindingSetting != null) {
         this.bindingSetting.set(var1);
      } else if (this.bindingModule != null) {
         this.bindingModule.setKeyBind(var1);
      }

      this.bindingSetting = null;
      this.bindingModule = null;
      this.config.save();
   }

   public void onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreenAndShow(RecoveredUlClass.create(this.modules, this.themes, this.config, this.clickGui));
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public record Hit(float x, float y, float width, float height, RecoveredUmClass.Row row) {
      public Hit {
      }

      public boolean contains(double var1, double var3) {
         return var1 >= this.x && var1 <= this.x + this.width && var3 >= this.y && var3 <= this.y + this.height;
      }
   }

   public record Row(Module module, KeybindSetting setting, String owner, String label, int key) {
      public Row {
      }
   }
}
