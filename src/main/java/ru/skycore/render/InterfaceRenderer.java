package ru.skycore.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.lwjgl.glfw.GLFW;
import ru.skycore.client.SkycoreClient;
import ru.skycore.config.ConfigManager;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.misc.StaffListModule;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredLpClass;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.ui.DragManager;
import ru.skycore.ui.DraggableElement;

public final class InterfaceRenderer {
   private final ClickGUIModule clickGuiModule;
   private final Map<String, Float> animatedSizes;
   private int lastScreenHeight;
   private final ConfigManager config;
   private float snapGuideX;
   private float snapGuideAlphaX;
   private long lastFrameAt;
   private final Set<String> appliedPositions;
   private final ModuleRegistry modules;
   private final RecoveredLpClass editor;
   private float snapGuideY;
   private int lastScreenWidth;
   private final DragManager draggables = new DragManager();
   private float snapGuideAlphaY;
   private final InterfaceModule interfaceModule;

   private void reprojectIfNeeded(int var1, int var2) {
      if (this.lastScreenWidth < 0 || this.lastScreenHeight < 0) {
         this.lastScreenWidth = var1;
         this.lastScreenHeight = var2;
      } else if (var1 != this.lastScreenWidth || var2 != this.lastScreenHeight) {
         for (DraggableElement var4 : this.draggables.all()) {
            if (var4.movable()) {
               float var5 = Math.max(1.0F, this.lastScreenWidth - var4.width());
               float var6 = Math.max(1.0F, this.lastScreenHeight - var4.height());
               float var7 = clamp(var4.targetX() / var5, 0.0F, 1.0F);
               float var8 = clamp(var4.targetY() / var6, 0.0F, 1.0F);
               float var9 = Math.max(0.0F, var1 - var4.width());
               float var10 = Math.max(0.0F, var2 - var4.height());
               var4.setPosition(var7 * var9, var8 * var10);
            }
         }

         this.lastScreenWidth = var1;
         this.lastScreenHeight = var2;
      }
   }

   public boolean dismissEditorOnEscape() {
      return this.editor.dismissEditorOnEscape();
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private void renderSnapGuides(float var1, int var2, int var3, boolean var4) {
      if (var4) {
         this.snapGuideAlphaX = 0.0F;
         this.snapGuideAlphaY = 0.0F;
      } else {
         boolean var5 = Float.isFinite(this.draggables.guideX());
         boolean var6 = Float.isFinite(this.draggables.guideY());
         float var7 = 1.0F - (float)Math.exp(-14.0F * var1);
         this.snapGuideAlphaX = this.snapGuideAlphaX + ((var5 ? 1.0F : 0.0F) - this.snapGuideAlphaX) * var7;
         this.snapGuideAlphaY = this.snapGuideAlphaY + ((var6 ? 1.0F : 0.0F) - this.snapGuideAlphaY) * var7;
         if (var5) {
            this.snapGuideX = this.draggables.guideX();
         }

         if (var6) {
            this.snapGuideY = this.draggables.guideY();
         }

         int var8 = SkycoreClient.themes().accent() & 16777215;
         if (this.snapGuideAlphaX > 0.01F) {
            int var9 = var8 | Math.round(145.0F * this.snapGuideAlphaX) << 24;
            float var10 = var3 * this.snapGuideAlphaX;
            RecoveredMfClass.rect(this.snapGuideX - 0.5F, (var3 - var10) * 0.5F, 1.0F, var10).color(var9).hudGlow(false).draw();
         }

         if (this.snapGuideAlphaY > 0.01F) {
            int var14 = var8 | Math.round(145.0F * this.snapGuideAlphaY) << 24;
            float var15 = var2 * this.snapGuideAlphaY;
            RecoveredMfClass.rect((var2 - var15) * 0.5F, this.snapGuideY - 0.5F, var15, 1.0F).color(var14).hudGlow(false).draw();
         }
      }
   }

   private List<DraggableElement> activeDraggables() {
      ArrayList var1 = new ArrayList();
      if (this.interfaceModule.isWatermarkEnabled()) {
         var1.add(this.interfaceModule.watermark().draggable());
      }

      if (this.interfaceModule.isInformationEnabled()) {
         var1.add(this.interfaceModule.information().draggable());
      }

      if (this.interfaceModule.isHotkeysEnabled()) {
         var1.add(this.interfaceModule.hotkeys().draggable());
      }

      if (this.interfaceModule.isStaffListEnabled()) {
         var1.add(this.interfaceModule.staffList().draggable());
      }

      if (this.interfaceModule.isBindsEnabled()) {
         var1.add(this.interfaceModule.binds().draggable());
      }

      if (this.interfaceModule.isHotbarEnabled()) {
         var1.add(this.interfaceModule.hotbar().draggable());
      }

      if (this.interfaceModule.isPotionsEnabled()) {
         var1.add(this.interfaceModule.potions().draggable());
      }

      if (this.interfaceModule.isCooldownsEnabled()) {
         var1.add(this.interfaceModule.cooldowns().draggable());
      }

      if (this.interfaceModule.isMediaPlayerEnabled()) {
         var1.add(this.interfaceModule.mediaPlayer().draggable());
      }

      if (this.interfaceModule.isArmorHudEnabled()) {
         var1.add(this.interfaceModule.armorHud().draggable());
      }

      if (this.interfaceModule.isTargetHudEnabled()) {
         var1.add(this.interfaceModule.targetHud().draggable());
      }

      if (this.interfaceModule.isNotificationsEnabled()) {
         var1.add(this.interfaceModule.notifications().draggable());
      }

      return var1;
   }

   private boolean isControlDown(Minecraft var1) {
      long var2 = var1.getWindow().handle();
      return GLFW.glfwGetKey(var2, 341) == 1 || GLFW.glfwGetKey(var2, 345) == 1;
   }

   private double mouseX(Minecraft var1) {
      return var1.mouseHandler.getScaledXPos(var1.getWindow());
   }

   public DragManager draggables() {
      return this.draggables;
   }

   public void applySavedPositions() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.getWindow() != null) {
         int var2 = var1.getWindow().getGuiScaledWidth();
         int var3 = var1.getWindow().getGuiScaledHeight();

         for (DraggableElement var5 : this.draggables.all()) {
            if (var5.movable() && !this.appliedPositions.contains(var5.id()) && !(var5.width() <= 0.0F) && !(var5.height() <= 0.0F)) {
               ConfigManager.DraggablePosition var6 = this.config.getDraggablePosition(var5.id());
               float var7 = var6 == null ? var5.defaultNormalizedX() : var6.x();
               float var8 = var6 == null ? var5.defaultNormalizedY() : var6.y();
               if (var5.axisLock() == DraggableElement.AxisLock.VERTICAL) {
                  var7 = 0.5F;
               } else if (var5.axisLock() == DraggableElement.AxisLock.HORIZONTAL) {
                  var8 = 0.5F;
               }

               float var9 = Math.max(0.0F, var2 - var5.width());
               float var10 = Math.max(0.0F, var3 - var5.height());
               var5.setPosition(clamp(var7, 0.0F, 1.0F) * var9, clamp(var8, 0.0F, 1.0F) * var10);
               this.appliedPositions.add(var5.id());
            }
         }

         this.lastScreenWidth = var2;
         this.lastScreenHeight = var3;
      }
   }

   public InterfaceRenderer(ModuleRegistry var1, ConfigManager var2) {
      this.animatedSizes = new HashMap<>();
      this.lastFrameAt = System.nanoTime();
      this.lastScreenWidth = -1;
      this.lastScreenHeight = -1;
      this.appliedPositions = new HashSet<>();
      this.interfaceModule = var1.get(InterfaceModule.class).orElseThrow();
      this.clickGuiModule = var1.get(ClickGUIModule.class).orElseThrow();
      this.modules = var1;
      this.config = var2;
      this.editor = new RecoveredLpClass(this.interfaceModule, var2);
      this.draggables.register(this.interfaceModule.watermark().draggable());
      this.draggables.register(this.interfaceModule.information().draggable());
      this.draggables.register(this.interfaceModule.hotkeys().draggable());
      this.draggables.register(this.interfaceModule.staffList().draggable());
      this.draggables.register(this.interfaceModule.binds().draggable());
      this.draggables.register(this.interfaceModule.hotbar().draggable());
      this.draggables.register(this.interfaceModule.potions().draggable());
      this.draggables.register(this.interfaceModule.cooldowns().draggable());
      this.draggables.register(this.interfaceModule.mediaPlayer().draggable());
      this.draggables.register(this.interfaceModule.armorHud().draggable());
      this.draggables.register(this.interfaceModule.targetHud().draggable());
      this.draggables.register(this.interfaceModule.notifications().draggable());
      Module.addToggleListener((var1x, var2x) -> this.interfaceModule.notifications().onModuleToggle(var1x, var2x));
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.level != null && var3.player != null) {
         int var4 = var3.getWindow().getGuiScaledWidth();
         int var5 = var3.getWindow().getGuiScaledHeight();
         this.reprojectIfNeeded(var4, var5);
         long var6 = System.nanoTime();
         float var8 = clamp((float)(var6 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
         this.lastFrameAt = var6;
         if (this.draggables.active() != null) {
            if (var3.gui.screen() instanceof ChatScreen) {
               this.draggables.dragTo(this.mouseX(var3), this.mouseY(var3), var4, var5, !this.isControlDown(var3), this.activeDraggables());
            } else {
               DraggableElement var9 = this.draggables.endDrag();
               if (var9 != null) {
                  this.savePosition(var9, var4, var5);
               }
            }
         }

         this.draggables.updateMotion(var8, var4, var5);
         boolean var36 = this.interfaceModule.isWatermarkEnabled();
         boolean var10 = this.interfaceModule.isInformationEnabled();
         boolean var11 = this.interfaceModule.isHotkeysEnabled();
         boolean var12 = this.interfaceModule.isStaffListEnabled();
         boolean var13 = this.interfaceModule.isBindsEnabled();
         boolean var14 = this.interfaceModule.isHotbarEnabled();
         boolean var15 = this.interfaceModule.isPotionsEnabled();
         boolean var16 = this.interfaceModule.isCooldownsEnabled();
         boolean var17 = this.interfaceModule.isMediaPlayerEnabled();
         boolean var18 = this.interfaceModule.isArmorHudEnabled();
         boolean var19 = this.interfaceModule.isTargetHudEnabled();
         boolean var20 = this.interfaceModule.isNotificationsEnabled();
         if (var20) {
            this.interfaceModule.notifications().tick(var3.player);
         } else {
            this.interfaceModule.notifications().tick(null);
         }

         if (var36 || var10 || var11 || var12 || var17 || var13 || var14 || var15 || var16 || var18 || var19 || var20) {
            boolean var21 = var3.gui.screen() instanceof ChatScreen;
            GuiGraphicsExtractor var22 = new GuiGraphicsExtractor(var3, var1, (int)Math.round(this.mouseX(var3)), (int)Math.round(this.mouseY(var3)));
            RecoveredMhClass.enter2D(var22, var2);
            RecoveredMfClass.beginFrame();
            RecoveredMfClass.setHudSuperellipse(true);
            RecoveredMfClass.setHudPanelStyle(false, this.interfaceModule.glowEnabled());

            try {
               RecoveredMfClass.setHudGlowColor(0);
               RecoveredMfClass.setHudIconGlowColor(0);
               this.renderSnapGuides(var8, var4, var5, this.isControlDown(var3));
               float var23 = this.interfaceScale(var3);

               for (String var25 : List.of(
                  "Watermark",
                  "Information",
                  "Hotkeys",
                  "StaffList",
                  "MediaPlayer",
                  "Binds",
                  "Hotbar",
                  "Potions",
                  "Cooldowns",
                  "ArmorHUD",
                  "TargetHUD",
                  "Notifications"
               )) {
                  float var26 = this.interfaceModule.size(var25);
                  float var27 = this.animatedSizes.getOrDefault(var25, var26);
                  this.animatedSizes.put(var25, var27 + (var26 - var27) * (1.0F - (float)Math.exp(-var8 * 15.0F)));
               }

               if (var36) {
                  this.interfaceModule.watermark().render(var23 * this.animatedSizes.getOrDefault("Watermark", 1.0F), 1.0F);
               }

               if (var10) {
                  this.interfaceModule.information().render(var23 * this.animatedSizes.getOrDefault("Information", 1.0F), 1.0F, var21);
               }

               if (var11) {
                  this.interfaceModule
                     .hotkeys()
                     .render(
                        var23 * this.animatedSizes.getOrDefault("Hotkeys", 1.0F),
                        1.0F,
                        this.modules.getModules(),
                        var21,
                        this.interfaceModule.hotkeyIconsEnabled()
                     );
               }

               if (var12) {
                  this.modules
                     .get(StaffListModule.class)
                     .ifPresent(
                        var3x -> this.interfaceModule.staffList().render(var23 * this.animatedSizes.getOrDefault("StaffList", 1.0F), 1.0F, var3x, var21)
                     );
               }

               if (var13) {
                  this.interfaceModule.binds().render(var23 * this.animatedSizes.getOrDefault("Binds", 1.0F), 1.0F, this.modules.getModules(), var21);
               }

               if (var14) {
                  RecoveredMfClass.setHudIconGlowColor(0);
                  this.interfaceModule.hotbar().render(var23 * this.animatedSizes.getOrDefault("Hotbar", 1.0F), 1.0F);
                  RecoveredMfClass.setHudIconGlowColor(0);
               }

               if (var15) {
                  this.interfaceModule.potions().render(var23 * this.animatedSizes.getOrDefault("Potions", 1.0F), 1.0F, var21);
               }

               if (var16) {
                  this.interfaceModule.cooldowns().render(var23 * this.animatedSizes.getOrDefault("Cooldowns", 1.0F), 1.0F, var21);
               }

               if (var17) {
                  this.interfaceModule
                     .mediaPlayer()
                     .render(var23 * this.animatedSizes.getOrDefault("MediaPlayer", 1.0F), var21, this.mouseX(var3), this.mouseY(var3));
               }

               if (var18) {
                  this.interfaceModule.armorHud().render(var23 * this.animatedSizes.getOrDefault("ArmorHUD", 1.0F), 1.0F, var21);
               }

               if (var19) {
                  float var37 = var23 * this.animatedSizes.getOrDefault("TargetHUD", 1.0F);
                  RecoveredMfClass.setHudSuperellipse(false);

                  try {
                     this.interfaceModule.targetHud().render(var37, var21);
                  } finally {
                     RecoveredMfClass.setHudSuperellipse(true);
                  }
               }

               if (var20) {
                  this.interfaceModule.notifications().render(var23 * this.animatedSizes.getOrDefault("Notifications", 1.0F), var21, var4);
               }

               if (var21) {
                  this.editor.render(var8, var4, var5);
               } else {
                  this.editor.reset();
               }

               RecoveredMfClass.flush();
               this.applySavedPositions();
            } finally {
               RecoveredMfClass.setHudSuperellipse(false);
               RecoveredMfClass.setHudPanelStyle(true, false);
               RecoveredMfClass.setHudGlowColor(0);
               RecoveredMfClass.setHudIconGlowColor(0);
               RecoveredMhClass.exit2D();
            }
         }
      }
   }

   private float interfaceScale(Minecraft var1) {
      float var2 = Math.max(0.6666667F, var1.getWindow().getGuiScale() / 3.0F);
      return var2 * 0.45F / 0.5F;
   }

   public void onMouseButton(MouseButtonInfo var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.gui.screen() instanceof ChatScreen) {
         double var4 = this.mouseX(var3);
         double var6 = this.mouseY(var3);
         if (var1.button() == 1 && var2 == 1) {
            this.editor.reset();
            List<DraggableElement> var19 = this.activeDraggables();

            for (int var20 = var19.size() - 1; var20 >= 0; var20--) {
               DraggableElement var21 = var19.get(var20);
               if (var21.contains(var4, var6)) {
                  this.editor.open(var21.id(), var4, var6, var3.getWindow().getGuiScaledWidth(), var3.getWindow().getGuiScaledHeight());
                  break;
               }
            }
         } else if (var1.button() == 0 && (!this.interfaceModule.isMediaPlayerEnabled() || !this.interfaceModule.mediaPlayer().mouse(var4, var6, var2 == 1))) {
            if (var2 == 0) {
               this.editor.releaseSize();
            }

            if (var2 == 1 && this.editor.isVisible()) {
               if (this.editor.contains(var4, var6)) {
                  this.editor.click(var4, var6);
               } else {
                  this.editor.close();
               }
            } else if (!this.editor.isDraggingSize()) {
               int var8 = var3.getWindow().getGuiScaledWidth();
               int var9 = var3.getWindow().getGuiScaledHeight();
               double var10 = this.mouseX(var3);
               double var12 = this.mouseY(var3);
               List<DraggableElement> var14 = this.activeDraggables();
               if (var2 == 1) {
                  this.draggables.beginDrag(var10, var12, var14);
               } else if (var2 == 0) {
                  DraggableElement var15 = this.draggables.endDrag();
                  if (var15 != null) {
                     this.savePosition(var15, var8, var9);
                  }
               }
            }
         }
      }
   }

   private double mouseY(Minecraft var1) {
      return var1.mouseHandler.getScaledYPos(var1.getWindow());
   }

   public boolean onMouseScroll(long var1, double var3) {
      Minecraft var5 = Minecraft.getInstance();
      if (var1 == var5.getWindow().handle() && var5.gui.screen() instanceof ChatScreen) {
         return this.interfaceModule.isMediaPlayerEnabled() && this.interfaceModule.mediaPlayer().seekScroll(this.mouseX(var5), this.mouseY(var5), var3)
            ? true
            : this.editor.scrollSize(this.mouseX(var5), this.mouseY(var5), var3);
      } else {
         return false;
      }
   }

   private void savePosition(DraggableElement var1, int var2, int var3) {
      float var4 = var1.normalizedTargetX(var2);
      float var5 = var1.normalizedTargetY(var3);
      if (var1.axisLock() == DraggableElement.AxisLock.VERTICAL) {
         var4 = 0.5F;
      } else if (var1.axisLock() == DraggableElement.AxisLock.HORIZONTAL) {
         var5 = 0.5F;
      }

      this.config.setDraggablePosition(var1.id(), var4, var5);
      this.config.save();
   }
}
