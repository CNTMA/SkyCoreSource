package ru.skycore.ui.recovered;

import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import ru.skycore.config.ConfigManager;
import ru.skycore.input.KeyInput;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.CosmeticsModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredObClass;
import ru.skycore.recovered.RecoveredPkClass;
import ru.skycore.recovered.RecoveredUiClass;
import ru.skycore.recovered.RecoveredUlClass;
import ru.skycore.recovered.RecoveredUoClass;
import ru.skycore.recovered.RecoveredUpClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredUwClass;
import ru.skycore.recovered.RecoveredVoClass;
import ru.skycore.recovered.RecoveredVqClass;
import ru.skycore.recovered.RecoveredVrClass;
import ru.skycore.recovered.RecoveredVsClass;
import ru.skycore.recovered.RecoveredVtClass;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.setting.Setting;
import ru.skycore.setting.StringSetting;
import ru.skycore.theme.Theme;
import ru.skycore.theme.ThemeManager;

public class RecoveredVpClass extends Screen implements RecoveredVsClass {
   private float pickerX;
   private boolean cosmeticRotationDragging;
   private RecoveredVpClass.DockSide navPreview;
   private long cosmeticTabChangedAt;
   private final Map<Object, RecoveredVpClass.MotionState> motionStates;
   private boolean pickerClosing;
   private RecoveredUoClass pickerDrag;
   public float cosmeticRotationTarget;
   private float animatedScale;
   private float navAnimatedX;
   private float scrollVelocity;
   private static final long PICKER_OPEN_MS = 180L;
   private static final int FAVORITE = -473745;
   private final long openedAt;
   private static final int DANGER = -1604983;
   private String configNameBuffer;
   public float maxScroll;
   private int frameMouseX;
   public float targetScroll;
   private float navVerticalBlend;
   private float cosmeticRotation;
   private final ThemeManager themes;
   private int cosmeticPreviewBottom;
   private boolean navDragging;
   private int frameMouseY;
   private static final float COSMETIC_PREVIEW_MAX_WIDTH = 560.0F;
   private final Map<Object, Long> pulses;
   private String stringBuffer;
   private final Map<String, RecoveredVpClass.MotionState> namedStates;
   private final Map<String, Long> configAppearAt;
   private Module bindingModule;
   private Setting openDropdown;
   private long pickerAnimationAt;
   private static final String SKYCORE_LOGO = "a";
   private KeybindSetting bindingSetting;
   private int cosmeticPreviewRight;
   private final ClickGUIModule clickGui;
   private final Map<Setting<?>, RecoveredVrClass> settingElements = new IdentityHashMap<>();
   private final boolean cosmeticsWindow;
   private float cosmeticSwordTo;
   private RecoveredUpClass cosmeticRotationRegion;
   private static final float COSMETIC_PREVIEW_MIN_WIDTH = 320.0F;
   private float pickerY;
   public String search;
   private long closingAt;
   private float closingGuiFrom;
   private int cosmeticPreviewLeft;
   private static final long MODULE_STAGGER_MS = 72L;
   private final List<RecoveredUpClass> regions = new ArrayList<>();
   private static final long PICKER_CLOSE_MS = 160L;
   private float pickerSaturation;
   private float pickerValue;
   private CosmeticsModule.EquippedSnapshot cosmeticUndoSnapshot;
   private final Screen returnScreen;
   private static final int MODULE_STAGGER_LIMIT = 7;
   private double navPressY;
   private float navAnimatedY;
   private static final Identifier AVATAR = RecoveredPkClass.TEXTURE;
   private RecoveredVpClass.DockSide categoryDock;
   private static final long MODULE_FLY_MS = 540L;
   public float scroll;
   private long lastAnimationFrame;
   private int animationFrame;
   private RecoveredUpClass activeSliderRegion;
   private boolean cosmeticPreviewEntity;
   private String pickerHex;
   private float cosmeticSwordFrom;
   private float navAnimatedW;
   private static final Map<RecoveredVpClass.View, Float> rememberedScroll = new EnumMap<>(RecoveredVpClass.View.class);
   private static final long OPEN_MS = 300L;
   private static final float COSMETIC_PREVIEW_RIGHT_PAD = 10.0F;
   private boolean closing;
   private boolean embeddedInMenu;
   private StringSetting editingString;
   private String moduleColumnLayoutKey;
   private int cosmeticPreviewScale;
   private final ModuleRegistry modules;
   private static RecoveredVpClass.View rememberedView = RecoveredVpClass.View.COMBAT;
   private long viewChangedAt;
   private float cosmeticPreviewSpan;
   private static final long CONFIG_CACHE_MS = 750L;
   private final RecoveredUwClass cosmetica;
   private static final long CLOSE_MS = 240L;
   private boolean pickerHexFocused;
   private RecoveredVpClass.View selectedView;
   private String cosmeticNav;
   private List<ConfigManager.ProfileInfo> cachedConfigProfiles;
   private float animationDelta;
   private float navAnimatedH;
   private float cosmeticPreviewPanelWidth;
   private int cosmeticPreviewTop;
   private double navPressX;
   private NumberSetting activeSlider;
   private float pickerHue;
   private static final float COSMETIC_PREVIEW_GAP = 22.0F;
   private long configProfilesCachedAt;
   private boolean navPressActive;
   private final Map<Module, Integer> moduleColumns;
   private boolean configNameFocused;
   private RecoveredVpClass.View navPressedView;
   private float pickerAlpha;
   private final Map<String, Long> configDeleteAt;
   private final ConfigManager config;
   private RecoveredVpClass.PickerTarget pickerTarget;
   private boolean searchFocused;

   private int currentPickerRgb() {
      return Color.HSBtoRGB(this.pickerHue, this.pickerSaturation, this.pickerValue);
   }

   @Override
   public int elevatedColor() {
      int var1 = shiftRgb(this.guiSolidBase(), 5);
      return this.transparentStyle() ? withAlphaByte(var1, this.guiAlpha(112)) : var1;
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.frameMouseX = var2;
      this.frameMouseY = var3;
      this.cosmeticPreviewEntity = false;
      this.renderFrame(var1, this.minecraft.getDeltaTracker());
      if (this.cosmeticPreviewEntity) {
         this.extractCosmeticPreview(
            var1,
            this.cosmeticPreviewLeft,
            this.cosmeticPreviewTop,
            this.cosmeticPreviewRight,
            this.cosmeticPreviewBottom,
            this.cosmeticPreviewScale,
            this.cosmeticRotation
         );
      }
   }

   private RecoveredUpClass findRegion(RecoveredUoClass var1) {
      for (int var2 = this.regions.size() - 1; var2 >= 0; var2--) {
         RecoveredUpClass var3 = this.regions.get(var2);
         if (var3.kind() == var1) {
            return var3;
         }
      }

      return null;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      long var9 = Minecraft.getInstance().getWindow().handle();
      if (GLFW.glfwGetKey(var9, 341) != 1 && GLFW.glfwGetKey(var9, 345) != 1) {
         float var21 = this.currentScale();
         float var22 = this.logicalGuiWidth() * var21;
         float var23 = this.logicalGuiHeight() * var21;
         float var24 = this.embeddedInMenu ? Math.min(this.width * 0.64F, this.width - var22 - 12.0F) : (this.width - var22) * 0.5F;
         float var15 = (this.height - var23) * 0.5F;
         float var16 = var24 + 8.0F * var21;
         float var17 = var15 + 54.0F * var21;
         if (contains(var1, var3, var16, var17, 976.0F * var21, 642.0F * var21)) {
            this.targetScroll = clamp(this.targetScroll - (float)var7 * 52.0F * var21, 0.0F, this.maxScroll);
            return true;
         } else {
            return false;
         }
      } else {
         RecoveredUpClass var11 = this.findRegion(var1, var3);
         boolean var12 = this.isOverGui(var1, var3);
         if (this.pickerTarget == null && !this.closing && var7 != 0.0 && var12 && var11 != null && var11.kind() == RecoveredUoClass.NUMBER) {
            ((NumberSetting)var11.target()).step(var7 > 0.0 ? 1 : -1);
            this.config.save();
            return true;
         }

         if (this.pickerTarget == null && !this.closing) {
            if (var7 != 0.0) {
               NumberSetting var13 = this.clickGui.renderFactor();
               double var14 = Math.max(0.35, Math.min(0.75, var13.get() + var7 * 0.02));
               var13.set(Math.round(var14 * 100.0) / 100.0);
               this.config.save();
            }

            return true;
         } else {
            return true;
         }
      }
   }

   public boolean keyPressed(KeyEvent var1) {
      int var2 = var1.key();
      if (this.bindingModule == null && this.bindingSetting == null) {
         if (this.pickerHexFocused) {
            if (var2 == 256) {
               this.pickerHexFocused = false;
               return true;
            }

            if (var2 == 257) {
               this.commitPickerHex();
               return true;
            }

            if (var2 == 259 && !this.pickerHex.isEmpty()) {
               this.pickerHex = this.pickerHex.substring(0, this.pickerHex.length() - 1);
               return true;
            }
         }

         if (this.editingString != null) {
            if (var2 == 256) {
               this.editingString = null;
               this.stringBuffer = "";
               return true;
            }

            if (var2 == 257) {
               this.commitStringEdit();
               return true;
            }

            if (var2 == 259 && !this.stringBuffer.isEmpty()) {
               this.stringBuffer = this.stringBuffer.substring(0, this.stringBuffer.length() - 1);
               return true;
            }
         }

         if (this.configNameFocused) {
            if (var2 == 259 && !this.configNameBuffer.isEmpty()) {
               this.configNameBuffer = this.configNameBuffer.substring(0, this.configNameBuffer.length() - 1);
               return true;
            }

            if (var2 == 257) {
               if (!this.configNameBuffer.isBlank()) {
                  String var3 = this.configNameBuffer.trim().toLowerCase(Locale.ROOT);
                  if (this.config.saveProfile(this.configNameBuffer)) {
                     this.configAppearAt.put(var3, System.nanoTime());
                     this.invalidateConfigProfiles();
                     this.configNameBuffer = "";
                     this.configNameFocused = false;
                  }
               }

               return true;
            }

            if (var2 == 256) {
               this.configNameFocused = false;
               return true;
            }
         }

         if (this.searchFocused) {
            if (var2 == 259 && !this.search.isEmpty()) {
               this.search = this.search.substring(0, this.search.length() - 1);
               this.targetScroll = 0.0F;
               return true;
            }

            if (var2 == 257) {
               this.searchFocused = false;
               return true;
            }

            if (var2 == 256 && !this.search.isEmpty()) {
               this.search = "";
               this.targetScroll = 0.0F;
               return true;
            }
         }

         if (var2 != 256 && var2 != this.clickGui.getKeyBind()) {
            return super.keyPressed(var1);
         }

         if (this.pickerTarget != null) {
            this.closePicker();
            return true;
         }

         if (this.openDropdown != null) {
            this.openDropdown = null;
            return true;
         }

         if (this.embeddedInMenu) {
            return false;
         }

         this.startClose();
         return true;
      } else {
         this.finishBinding(var2 != 256 && var2 != 261 ? var2 : -1);
         return true;
      }
   }

   private int scrollTrackColor() {
      return this.transparentStyle() ? withAlphaByte(shiftRgb(this.guiSolidBase(), 3), this.guiAlpha(56)) : this.surfaceColor();
   }

   public void renderCosmeticCard(
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      String var9,
      String var10,
      String var11,
      Identifier var12,
      boolean var13,
      boolean var14,
      float var15,
      float var16
   ) {
      RecoveredMfClass.rect(var1, var2, var3, var4).color(alpha(this.surfaceColor(), var16)).radius(16.0F * var15).draw();
      float var17 = var1 + 16.0F * var15;
      float var18 = var2 + 16.0F * var15;
      RecoveredMfClass.pushScissor(var17, var18, var5, var5);

      try {
         if (var10 != null) {
            CosmeticsModule var19 = this.modules.get(CosmeticsModule.class).orElse(null);
            if (var19 != null) {
               var19.renderer().renderGuiPreview(var10, var17, var18, var5, var16 * 0.88F, var14);
            }
         } else if (var12 != null) {
            this.renderCosmeticThumb(var17, var18, var5, var12, var16 * 0.78F);
         }
      } finally {
         RecoveredMfClass.popScissor();
      }

      RecoveredMfClass.rect(var1 + 1.0F * var15, var2 + var7, var3 - 2.0F * var15, 1.0F * var15).color(alpha(this.elevatedColor(), var16)).draw();
      int var32 = var13 ? this.primaryColor() : this.secondaryColor();
      this.text(var1 + 16.0F * var15, var2 + var8 + 15.0F * var15, 12.0F, this.ellipsize(var11, 118.0F * var15, 12.0F * var15, 500), var32, 500, var15, var16);
      float var20 = 20.0F * var15;
      float var21 = 12.0F * var15;
      float var22 = var1 + var3 - 16.0F * var15 - var20;
      float var23 = var2 + var8 + 14.0F * var15;
      float var24 = this.cosmeticToggleProgress(var9, var13);
      RecoveredMfClass.rect(var22, var23, var20, var21)
         .color(alpha(mixColor(this.fieldColor(), this.accentColor(), var24), var16))
         .radius(512.0F * var15)
         .draw();
      float var25 = 8.0F * var15;
      float var26 = var22 + (2.0F + var24 * 8.0F) * var15;
      RecoveredMfClass.rect(var26, var23 + 2.0F * var15, var25, var25)
         .color(alpha(mixColor(this.quaternaryColor(), this.primaryColor(), var24), var16))
         .radius(512.0F * var15)
         .draw();
   }

   @Override
   public float pulse(Object var1) {
      Long var2 = this.pulses.get(var1);
      if (var2 == null) {
         return 0.0F;
      } else {
         float var3 = clamp((float)elapsedMs(var2) / 220.0F, 0.0F, 1.0F);
         if (var3 >= 1.0F) {
            this.pulses.remove(var1);
            return 0.0F;
         } else {
            return (float)Math.sin(Math.PI * var3);
         }
      }
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (this.navPressActive) {
         if (this.embeddedInMenu) {
            return true;
         }

         double var13 = var1.x() - this.navPressX;
         double var8 = var1.y() - this.navPressY;
         if (!this.navDragging && var13 * var13 + var8 * var8 > 64.0) {
            this.navDragging = true;
         }

         if (this.navDragging) {
            this.navPreview = this.snapCandidate(var1.x(), var1.y());
         }

         return true;
      } else {
         if (this.cosmeticRotationDragging && this.cosmeticRotationRegion != null) {
            this.updateCosmeticRotation(this.cosmeticRotationRegion, var1.x());
            return true;
         }

         if (this.activeSlider != null && this.activeSliderRegion != null) {
            this.updateSlider(this.activeSliderRegion, var1.x());
            return true;
         }

         if (this.pickerDrag != null) {
            RecoveredUpClass var6 = this.findRegion(this.pickerDrag);
            if (var6 != null) {
               this.updatePicker(var6, var1.x(), var1.y());
               return true;
            }
         }

         return false;
      }
   }

   private float cosmeticToggleProgress(String var1, boolean var2) {
      return this.motionNamed("cosmetic-toggle:" + var1, var2 ? 1.0F : 0.0F);
   }

   @Override
   public int quaternaryColor() {
      return mixColor(this.guiSolidBase(), this.themes.textTertiary(), 0.52F);
   }

   public void enableMenuEmbedding() {
      this.embeddedInMenu = true;
      this.selectedView = RecoveredVpClass.View.COMBAT;
      this.categoryDock = RecoveredVpClass.DockSide.BOTTOM;
   }

   private void renderHueTrack(float var1, float var2, float var3, float var4, float var5) {
      int[] var6 = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};
      float var7 = var3 / 6.0F;

      for (int var8 = 0; var8 < 6; var8++) {
         RecoveredMfClass.rect(var1 + var8 * var7, var2, var7 + 0.5F, var4)
            .color(alpha(var6[var8], var5), alpha(var6[var8 + 1], var5), alpha(var6[var8 + 1], var5), alpha(var6[var8], var5))
            .radius(var8 == 0 ? var4 * 0.5F : 0.0F, var8 == 5 ? var4 * 0.5F : 0.0F, var8 == 5 ? var4 * 0.5F : 0.0F, var8 == 0 ? var4 * 0.5F : 0.0F)
            .draw();
      }
   }

   private void startClose() {
      if (!this.closing) {
         this.navPressActive = false;
         this.navDragging = false;
         this.navPreview = null;
         this.navPressedView = null;
         if (!this.cosmeticsWindow) {
            rememberedView = this.selectedView;
            rememberedScroll.put(this.selectedView, this.targetScroll);
         }

         this.commitStringEdit();
         this.searchFocused = false;
         this.configNameFocused = false;
         this.openDropdown = null;
         this.closingGuiFrom = this.globalAnimation();
         this.closing = true;
         this.closingAt = System.nanoTime();
         this.config.save();
      }
   }

   private int guiAlpha(int var1) {
      int var2 = this.themes.backgroundGui() >>> 24 & 0xFF;
      return Math.round(var1 * (var2 / 255.0F));
   }

   private void updateScrollMotion() {
      float var1 = clamp(this.animationDelta, 0.004166667F, 0.05F);
      float var2 = 14.0F;
      float var3 = (float)Math.exp(-var2 * var1);
      float var4 = this.scroll - this.targetScroll;
      float var5 = (this.scrollVelocity + var2 * var4) * var1;
      this.scrollVelocity = (this.scrollVelocity - var2 * var5) * var3;
      this.scroll = this.targetScroll + (var4 + var5) * var3;
      if (Math.abs(this.targetScroll - this.scroll) < 0.01F && Math.abs(this.scrollVelocity) < 0.05F) {
         this.scroll = this.targetScroll;
         this.scrollVelocity = 0.0F;
      }
   }

   private void renderCosmeticThumb(float var1, float var2, float var3, Identifier var4, float var5) {
      GuiGraphicsExtractor var6 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var6 != null) {
         float var7 = var1 + var3 * 0.5F;
         float var8 = var2 + var3 * 0.5F;
         float var9 = var3 * 0.88F;
         var6.pose().pushMatrix();

         try {
            var6.pose().translate(var7, var8);
            var6.pose().rotate((float)Math.toRadians(32.0));
            RecoveredMfClass.texture(-var9 * 0.5F, -var9 * 0.5F, var9, var9, var4).color(alpha(-1, var5)).draw();
            RecoveredMfClass.flush();
         } finally {
            var6.pose().popMatrix();
         }
      }
   }

   private void renderSearch(float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = this.motionNamed("search:focus", this.searchFocused ? 1.0F : 0.0F);
      RecoveredMfClass.rect(var1, var2, var3, var4).color(alpha(mixColor(this.surfaceColor(), this.elevatedColor(), var7), var6)).radius(16.0F * var5).draw();
      String var8 = this.search.isEmpty() ? this.localize("Search...") : this.search + (this.searchFocused ? "_" : "");
      this.text(
         var1 + (16.0F + 2.0F * var7) * var5,
         var2 + 12.0F * var5,
         11.0F,
         var8,
         this.search.isEmpty() ? this.secondaryColor() : this.primaryColor(),
         500,
         var5,
         var6
      );
      this.csIconCentered(
         var1 + var3 - (27.0F + var7) * var5, var2, 11.0F * var5, var4, 11.0F, "\ue00e", mixColor(this.tertiaryColor(), this.accentColor(), var7), var5, var6
      );
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.SEARCH, this, (String)null, var1, var2, var3, var4, null));
   }

   private void renderTabGroup(RecoveredVpClass.View[] var1, float var2, float var3, float var4, float var5, boolean var6) {
      float var7 = var2;

      for (RecoveredVpClass.View var11 : var1) {
         String var12 = var11.name();
         float var13 = this.motionNamed("view:" + var12, var11 == this.selectedView ? 1.0F : 0.0F);
         float var14 = this.tabWidth(var11, var4);
         if (var13 > 0.001F) {
            RecoveredMfClass.rect(var7, var3, var14, 38.0F * var4).color(alpha(this.elevatedColor(), var5 * var13)).radius(16.0F * var4).draw();
         }

         float var15 = var7 + (38.0F * var4 - 11.0F * var4) * 0.5F;
         float var16 = var7 + 16.0F * var4;
         float var17 = var15 + (var16 - var15) * var13;
         this.csIconCentered(var17, var3, 11.0F * var4, 38.0F * var4, 11.0F, var11.icon, mixColor(this.tertiaryColor(), this.accentColor(), var13), var4, var5);
         if (var13 > 0.001F) {
            this.text(var7 + 35.0F * var4, var3 + 12.0F * var4, 11.0F, var11.displayLabel(), this.primaryColor(), 500, var4, var5 * var13);
         }

         if (var6) {
            this.regions.add(new RecoveredUpClass(RecoveredUoClass.VIEW, var11, (String)null, var7, var3, var14, 38.0F * var4, null));
         }

         var7 += var14;
      }
   }

   private void selectView(RecoveredVpClass.View var1) {
      if (var1 != this.selectedView) {
         rememberedScroll.put(this.selectedView, this.targetScroll);
         this.selectedView = var1;
         rememberedView = var1;
         this.viewChangedAt = System.nanoTime();
      }

      this.targetScroll = 0.0F;
      this.scroll = 0.0F;
      this.openDropdown = null;
      this.searchFocused = false;
   }

   @Override
   public StringSetting editingString() {
      return this.editingString;
   }

   private void renderCosmeticEquipmentButton(float var1, float var2, float var3, float var4, float var5, float var6, boolean var7, int var8) {
      int var9 = this.cosmeticUndoSnapshot != null ? 1 : 0;
      boolean var10 = contains(this.frameMouseX, this.frameMouseY, var1, var2, var3, var4);
      float var11 = this.motionNamed("cosmetic-equipment-action:hover", var10 ? 1.0F : 0.0F);
      RecoveredMfClass.RectBuilder var12 = RecoveredMfClass.rect(var1, var2, var3, var4)
         .color(alpha(mixColor(var8, this.elevatedColor(), var11 * 0.45F), var6))
         .radius(18.0F * var5);
      if (var7) {
         var12.blur(36.0F * var5, var6 * var6);
      }

      var12.draw();
      String var13 = this.localize(this.cosmeticEquipmentActionLabel(var9 != 0));
      float var14 = 13.0F * var5;
      float var15 = RecoveredMzClass.forWeight(700).getWidth(var13, var14);
      float var16 = RecoveredMzClass.forWeight(700).textHeight(var14);
      RecoveredMfClass.text(var1 + (var3 - var15) * 0.5F, var2 + (var4 - var16) * 0.5F, var14, var13)
         .font(RecoveredMzClass.forWeight(700))
         .color(alpha(mixColor(this.primaryColor(), this.accentColor(), var11 * 0.32F), var6))
         .draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.COSMETIC_EQUIPMENT_ACTION, this, null, var1, var2, var3, var4, null));
   }

   private void updatePicker(RecoveredUpClass var1, double var2, double var4) {
      if (this.pickerTarget != null) {
         if (var1.kind() == RecoveredUoClass.PICKER_SV) {
            this.pickerSaturation = clamp((float)((var2 - var1.x()) / var1.w()), 0.0F, 1.0F);
            this.pickerValue = 1.0F - clamp((float)((var4 - var1.y()) / var1.h()), 0.0F, 1.0F);
         } else if (var1.kind() == RecoveredUoClass.PICKER_HUE) {
            this.pickerHue = clamp((float)((var2 - var1.x()) / var1.w()), 0.0F, 1.0F);
         } else if (var1.kind() == RecoveredUoClass.PICKER_ALPHA) {
            this.pickerAlpha = clamp((float)((var2 - var1.x()) / var1.w()), 0.0F, 1.0F);
         }

         this.applyPickerColor();
      }
   }

   private int guiBaseColor(boolean var1) {
      return var1 ? this.themes.backgroundGui() : withAlphaByte(this.guiSolidBase(), 255);
   }

   private String hexForColor(int var1) {
      return this.pickerTarget != null && this.pickerTarget.hasAlpha()
         ? String.format(Locale.ROOT, "%08X", var1)
         : String.format(Locale.ROOT, "%06X", var1 & 16777215);
   }

   private int descriptionLineCount(String var1, float var2, float var3, int var4) {
      if (var1 != null && !var1.isBlank()) {
         String[] var5 = var1.trim().split("\\s+");
         int var6 = 1;
         StringBuilder var7 = new StringBuilder();

         for (String var11 : var5) {
            String var12 = var7.length() == 0 ? var11 : var7 + " " + var11;
            if (!(RecoveredMzClass.forWeight(400).getWidth(var12, var3) <= var2) && var7.length() != 0) {
               if (var6 < var4) {
                  var6++;
                  var7.setLength(0);
                  var7.append(var11);
               }
            } else {
               if (var7.length() > 0) {
                  var7.append(' ');
               }

               var7.append(var11);
            }
         }

         return Math.min(var6, var4);
      } else {
         return 0;
      }
   }

   private static boolean contains(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 <= var4 + var6 && var2 <= var5 + var7;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   private int togglerOffColor() {
      return this.fieldColor();
   }

   public RecoveredUpClass findRegion(double var1, double var3) {
      for (int var5 = this.regions.size() - 1; var5 >= 0; var5--) {
         RecoveredUpClass var6 = this.regions.get(var5);
         if (isFixedHeaderRegion(var6.kind()) && contains(var1, var3, var6.x(), var6.y(), var6.w(), var6.h())) {
            return var6;
         }
      }

      for (int var10 = this.regions.size() - 1; var10 >= 0; var10--) {
         RecoveredUpClass var11 = this.regions.get(var10);
         if (contains(var1, var3, var11.x(), var11.y(), var11.w(), var11.h())) {
            return var11;
         }
      }

      return null;
   }

   @Override
   public int secondaryColor() {
      return this.themes.textSecondary();
   }

   @Override
   public KeybindSetting bindingSetting() {
      return this.bindingSetting;
   }

   @Override
   public int fieldActiveColor() {
      int var1 = shiftRgb(this.guiSolidBase(), 14);
      return this.transparentStyle() ? withAlphaByte(var1, this.guiAlpha(114)) : var1;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   @Override
   public float motion(Object var1, float var2) {
      RecoveredVpClass.MotionState var3 = this.motionStates.computeIfAbsent(var1, var1x -> new RecoveredVpClass.MotionState(var2));
      var3.update(var2, this.animationDelta, this.animationFrame);
      return var3.value;
   }

   private float moduleBaseRawHeight(Module var1) {
      return this.moduleRawHeight(var1, false);
   }

   private void renderCategoryNavigation(float var1, float var2, float var3, float var4, float var5, float var6) {
      RecoveredVpClass.View[] var7 = new RecoveredVpClass.View[]{
         RecoveredVpClass.View.COMBAT, RecoveredVpClass.View.MOVEMENT, RecoveredVpClass.View.RENDER, RecoveredVpClass.View.PLAYER, RecoveredVpClass.View.MISC
      };
      RecoveredVpClass.View[] var8 = new RecoveredVpClass.View[]{RecoveredVpClass.View.AUTOBUY, RecoveredVpClass.View.CONFIGS, RecoveredVpClass.View.COSMETICS};
      RecoveredVpClass.DockSide var9 = this.navDragging && this.navPreview != null ? this.navPreview : this.categoryDock;
      int var10 = var9 != RecoveredVpClass.DockSide.LEFT && var9 != RecoveredVpClass.DockSide.RIGHT ? 0 : 1;
      float var11 = 5.0F * var5;
      float var12 = 8.0F * var5;
      float var13 = 38.0F * var5;
      float var14 = this.tabGroupWidth(var7, var5);
      float var15 = this.tabGroupWidth(var8, var5);
      float var16 = var7.length * var13;
      float var17 = var8.length * var13;
      float var18 = var14 + var12 + var15 + var11 * 2.0F;
      float var19 = var13 + var11 * 2.0F;
      float var20 = var13 + var11 * 2.0F;
      float var21 = var16 + var12 + var17 + var11 * 2.0F;
      float var22 = 12.0F * var5;
      float var23 = var10 != 0 ? var20 : var18;
      float var24 = var10 != 0 ? var21 : var19;
      float var25;
      float var26;
      switch (var9) {
         case LEFT:
            var25 = var1 + (var3 - var23) * 0.5F;
            var26 = var2 - var22 - var24;
            break;
         case BOTTOM:
         default:
            var25 = var1 + (var3 - var23) * 0.5F;
            var26 = var2 + var4 + var22;
            break;
         case TOP:
            var25 = var1 - var22 - var23;
            var26 = var2 + (var4 - var24) * 0.5F;
            break;
         case RIGHT:
            var25 = var1 + var3 + var22;
            var26 = var2 + (var4 - var24) * 0.5F;
      }

      var25 = clamp(var25, 3.0F, Math.max(3.0F, this.width - var23 - 3.0F));
      var26 = clamp(var26, 3.0F, Math.max(3.0F, this.height - var24 - 3.0F));
      float var27 = 1.0F - (float)Math.exp(-11.0F * this.animationDelta);
      if (!Float.isFinite(this.navAnimatedX)) {
         this.navAnimatedX = var25;
         this.navAnimatedY = var26;
         this.navAnimatedW = var23;
         this.navAnimatedH = var24;
         this.navVerticalBlend = var10 != 0 ? 1.0F : 0.0F;
      } else {
         this.navAnimatedX = this.navAnimatedX + (var25 - this.navAnimatedX) * var27;
         this.navAnimatedY = this.navAnimatedY + (var26 - this.navAnimatedY) * var27;
         this.navAnimatedW = this.navAnimatedW + (var23 - this.navAnimatedW) * var27;
         this.navAnimatedH = this.navAnimatedH + (var24 - this.navAnimatedH) * var27;
         float var28 = var10 != 0 ? 1.0F : 0.0F;
         this.navVerticalBlend = this.navVerticalBlend + (var28 - this.navVerticalBlend) * var27;
      }

      float var41 = this.navAnimatedX;
      float var29 = this.navAnimatedY;
      float var30 = this.navAnimatedW;
      float var31 = this.navAnimatedH;
      boolean var32 = this.transparentStyle();
      RecoveredMfClass.RectBuilder var33 = RecoveredMfClass.rect(var41, var29, var30, var31).color(alpha(this.guiBaseColor(var32), var6)).radius(24.0F * var5);
      if (var32) {
         var33.blur(36.0F * var5, var6 * var6);
      }

      var33.draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.NAV_DOCK, this, null, var41, var29, var30, var31, null));
      float var34 = var6 * (1.0F - smoothstep(this.navVerticalBlend));
      float var35 = var6 * smoothstep(this.navVerticalBlend);
      if (var34 > 0.002F) {
         float var36 = var18 - var11 * 2.0F;
         float var37 = var41 + (var30 - var36) * 0.5F;
         float var38 = var29 + (var31 - var13) * 0.5F;
         RecoveredMfClass.rect(var37, var38, var14, var13).color(alpha(this.surfaceColor(), var34)).radius(16.0F * var5).draw();
         this.renderTabGroup(var7, var37, var38, var5, var34, this.navVerticalBlend < 0.5F);
         var37 += var14 + var12;
         RecoveredMfClass.rect(var37, var38, var15, var13).color(alpha(this.surfaceColor(), var34)).radius(16.0F * var5).draw();
         this.renderTabGroup(var8, var37, var38, var5, var34, this.navVerticalBlend < 0.5F);
      }

      if (var35 > 0.002F) {
         float var42 = var21 - var11 * 2.0F;
         float var44 = var41 + (var30 - var13) * 0.5F;
         float var45 = var29 + (var31 - var42) * 0.5F;
         RecoveredMfClass.rect(var44, var45, var13, var16).color(alpha(this.surfaceColor(), var35)).radius(16.0F * var5).draw();
         this.renderVerticalTabGroup(var7, var44, var45, var5, var35, this.navVerticalBlend >= 0.5F);
         var45 += var16 + var12;
         RecoveredMfClass.rect(var44, var45, var13, var17).color(alpha(this.surfaceColor(), var35)).radius(16.0F * var5).draw();
         this.renderVerticalTabGroup(var8, var44, var45, var5, var35, this.navVerticalBlend >= 0.5F);
      }
   }

   @Override
   public float motionNamed(String var1, float var2) {
      RecoveredVpClass.MotionState var3 = this.namedStates.computeIfAbsent(var1, var1x -> new RecoveredVpClass.MotionState(var2));
      var3.update(var2, this.animationDelta, this.animationFrame);
      return var3.value;
   }

   public void init() {
      this.animatedScale = this.targetScale();
      this.scroll = this.cosmeticsWindow ? 0.0F : rememberedScroll.getOrDefault(this.selectedView, 0.0F);
      this.targetScroll = this.scroll;
      this.maxScroll = 0.0F;
   }

   private float moduleRawHeight(Module var1) {
      return this.moduleRawHeight(var1, true);
   }

   public void renderCosmeticHeaderTabs(float var1, float var2, float var3, float var4) {
      float var5 = 38.0F * var3;
      String[] var6 = new String[]{"head", "wings", "backpacks", "arms", "legs", "pets", "swords"};
      String[] var7 = new String[]{"Head", "Wings", "Backpacks", "Arms", "Legs", "Pets", "Swords"};
      String[] var8 = new String[]{"\ue001", "\ue001", "\ue001", "\ue001", "\ue001", "\ue001", "\ue010"};
      float[] var9 = new float[var6.length];
      float[] var10 = new float[var6.length];
      float var11 = 0.0F;

      for (int var12 = 0; var12 < var6.length; var12++) {
         float var13 = var6[var12].equals(this.cosmeticNav) ? 1.0F : 0.0F;
         var9[var12] = this.motionNamed("cosmetic-nav:" + var6[var12], var13);
         float var14 = RecoveredMzClass.forWeight(500).getWidth(this.localize(var7[var12]), 11.0F * var3);
         var10[var12] = 38.0F * var3 + (13.0F * var3 + var14) * var9[var12];
         var11 += var10[var12];
      }

      RecoveredMfClass.rect(var1, var2, var11, var5).color(alpha(this.surfaceColor(), var4)).radius(16.0F * var3).draw();
      float var19 = var1;

      for (int var20 = 0; var20 < var6.length; var20++) {
         float var21 = var9[var20];
         float var15 = var10[var20];
         if (var21 > 0.001F) {
            RecoveredMfClass.rect(var19, var2, var15, var5).color(alpha(this.elevatedColor(), var4 * var21)).radius(16.0F * var3).draw();
         }

         float var16 = var19 + 13.5F * var3;
         float var17 = var19 + 16.0F * var3;
         float var18 = var16 + (var17 - var16) * var21;
         this.csIconCentered(var18, var2, 11.0F * var3, var5, 11.0F, var8[var20], mixColor(this.tertiaryColor(), this.accentColor(), var21), var3, var4);
         if (var21 > 0.001F) {
            this.text(var19 + 35.0F * var3, var2 + 12.0F * var3, 11.0F, this.localize(var7[var20]), this.primaryColor(), 500, var3, var4 * var21);
         }

         this.regions.add(new RecoveredUpClass(RecoveredUoClass.COSMETIC_NAV, var6[var20], null, var19, var2, var15, var5, null));
         var19 += var15;
      }
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      if (this.navPressActive && var1.button() == 0) {
         RecoveredVpClass.DockSide var2 = this.navDragging ? this.snapCandidate(var1.x(), var1.y()) : null;
         if (this.navDragging) {
            if (var2 != null && var2 != this.categoryDock) {
               this.categoryDock = var2;
               this.config.setCategoryDock(var2.name());
               this.config.save();
            }
         } else if (this.navPressedView != null) {
            this.selectView(this.navPressedView);
         }

         this.navPressActive = false;
         this.navDragging = false;
         this.navPressedView = null;
         this.navPreview = null;
         return true;
      } else {
         if (this.activeSlider != null) {
            this.config.save();
            this.activeSlider = null;
            this.activeSliderRegion = null;
         }

         if (this.cosmeticRotationDragging && var1.button() == 0) {
            this.cosmeticRotationDragging = false;
            this.cosmeticRotationRegion = null;
         }

         if (this.pickerDrag != null) {
            this.config.save();
            this.pickerDrag = null;
         }

         return true;
      }
   }

   private float settingRawHeight(Setting<?> var1) {
      float var2 = this.elementFor(var1).rawHeight();
      if (var1 instanceof ModeSetting var3) {
         float var9 = this.motion(var1, this.openDropdown == var1 ? 1.0F : 0.0F);
         return var2 + (4.0F + var3.getModes().size() * 24.0F) * var9;
      } else if (var1 instanceof ModeSetSetting var4) {
         float var5 = this.motion(var1, this.openDropdown == var1 ? 1.0F : 0.0F);
         return var2 + (4.0F + var4.getModes().size() * 24.0F) * var5;
      } else {
         return var2;
      }
   }

   private float tabGroupWidth(RecoveredVpClass.View[] var1, float var2) {
      float var3 = 0.0F;

      for (RecoveredVpClass.View var7 : var1) {
         var3 += this.tabWidth(var7, var2);
      }

      return var3;
   }

   private void commitStringEdit() {
      if (this.editingString != null) {
         this.editingString.set(this.stringBuffer);
         this.editingString = null;
         this.stringBuffer = "";
         this.config.save();
      }
   }

   private RecoveredVpClass.DockSide snapCandidate(double var1, double var3) {
      if (this.width > 0 && this.height > 0) {
         double var5 = (var1 - this.width * 0.5) / this.width;
         double var7 = (var3 - this.height * 0.5) / this.height;
         if (Math.abs(var5) >= Math.abs(var7)) {
            return var5 < 0.0 ? RecoveredVpClass.DockSide.LEFT : RecoveredVpClass.DockSide.RIGHT;
         } else {
            return var7 < 0.0 ? RecoveredVpClass.DockSide.TOP : RecoveredVpClass.DockSide.BOTTOM;
         }
      } else {
         return this.categoryDock;
      }
   }

   private float logicalGuiWidth() {
      return this.selectedView != RecoveredVpClass.View.COSMETICS ? 992.0F : 1014.0F + this.cosmeticPreviewPanelWidth + 10.0F;
   }

   private float currentScale() {
      return this.animatedScale > 0.0F ? this.animatedScale : this.targetScale();
   }

   private void renderColorPicker(float var1, float var2) {
      RecoveredVpClass.PickerTarget var3 = this.pickerTarget;
      if (var3 != null) {
         float var4 = 192.0F * var1;
         float var5 = 208.0F * var1;
         this.pickerX = clamp(this.pickerX, 4.0F, Math.max(4.0F, this.width - var4 - 4.0F));
         this.pickerY = clamp(this.pickerY, 4.0F, Math.max(4.0F, this.height - var5 - 4.0F));
         RecoveredMfClass.rect(this.pickerX, this.pickerY, var4, var5)
            .color(alpha(this.guiBaseColor(true), var2))
            .radius(16.0F * var1)
            .blur(36.0F * var1, var2)
            .draw();
         float var6 = this.pickerX + 16.0F * var1;
         float var7 = this.pickerY + 16.0F * var1;
         float var8 = 160.0F * var1;
         float var9 = 96.0F * var1;
         int var10 = 0xFF000000 | Color.HSBtoRGB(this.pickerHue, 1.0F, 1.0F) & 16777215;
         RecoveredMfClass.rect(var6, var7, var8, var9)
            .color(alpha(-1, var2), alpha(var10, var2), alpha(var10, var2), alpha(-1, var2))
            .radius(8.0F * var1)
            .draw();
         RecoveredMfClass.rect(var6, var7, var8, var9).color(0, 0, alpha(-16777216, var2), alpha(-16777216, var2)).radius(8.0F * var1).draw();
         float var11 = 6.0F * var1;
         float var12 = var6 + this.pickerSaturation * var8 - var11 * 0.5F;
         float var13 = var7 + (1.0F - this.pickerValue) * var9 - var11 * 0.5F;
         RecoveredMfClass.rect(var12, var13, var11, var11).color(16777215).border(Math.max(0.5F, var1), alpha(-1, var2)).radius(512.0F * var1).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_SV, var3, (String)null, var6, var7, var8, var9, null));
         float var14 = this.pickerY + 124.0F * var1;
         this.renderHueTrack(var6, var14, var8, 6.0F * var1, var2);
         float var15 = var6 + this.pickerHue * var8 - 2.0F * var1;
         RecoveredMfClass.rect(var15, var14 - 2.0F * var1, 4.0F * var1, 10.0F * var1).color(alpha(-1, var2)).radius(2.0F * var1).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_HUE, var3, (String)null, var6, var14 - 4.0F * var1, var8, 14.0F * var1, null));
         float var16 = this.pickerY + 144.0F * var1;
         this.renderChecker(var6, var16, var8, 6.0F * var1, var1, var2);
         int var17 = this.currentPickerRgb() & 16777215;
         RecoveredMfClass.rect(var6, var16, var8, 6.0F * var1)
            .color(alpha(var17, var2), alpha(0xFF000000 | var17, var2), alpha(0xFF000000 | var17, var2), alpha(var17, var2))
            .radius(3.0F * var1)
            .draw();
         float var18 = clamp(var6 + this.pickerAlpha * var8 - 2.0F * var1, var6 - 2.0F * var1, var6 + var8 - 2.0F * var1);
         RecoveredMfClass.rect(var18, var16 - 2.0F * var1, 4.0F * var1, 10.0F * var1).color(alpha(-1, var2)).radius(2.0F * var1).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_ALPHA, var3, (String)null, var6, var16 - 4.0F * var1, var8, 14.0F * var1, null));
         float var19 = this.pickerY + 164.0F * var1;
         RecoveredMfClass.rect(var6, var19, var8, 28.0F * var1).color(alpha(this.fieldColor(), var2)).radius(12.0F * var1).draw();
         String var20 = this.pickerHexFocused ? this.pickerHex : this.hexForColor(var3.get());
         this.text(var6 + 12.0F * var1, var19 + 8.0F * var1, 10.0F, var20, this.primaryColor(), 500, var1, var2);
         float var21 = 12.0F * var1;
         RecoveredMfClass.rect(var6 + var8 - 24.0F * var1, var19 + 8.0F * var1, var21, var21).color(alpha(var3.get(), var2)).radius(512.0F * var1).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_HEX, var3, (String)null, var6, var19, var8, 28.0F * var1, null));
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void renderHeader(float var1, float var2, float var3, float var4) {
      float var5 = 18.0F * var3;
      float var6 = RecoveredMzClass.skycoreNew().getWidth("a", var5);
      float var7 = RecoveredMzClass.skycoreNew().textHeight(var5);
      float var8 = var1 + (976.0F * var3 - var6) * 0.5F;
      RecoveredMfClass.text(var8, var2 + (38.0F * var3 - var7) * 0.5F, var5, "a")
         .font(RecoveredMzClass.skycoreNew())
         .color(alpha(this.accentColor(), var4))
         .draw();
      float var9 = var1 + 976.0F * var3;
      float var10 = 38.0F * var3;
      var9 -= var10;
      RecoveredMfClass.rect(var9, var2, var10, var10).color(alpha(this.surfaceColor(), var4)).radius(16.0F * var3).draw();
      float var11 = 30.0F * var3;
      RecoveredMfClass.texture(var9 + 4.0F * var3, var2 + 4.0F * var3, var11, var11, AVATAR).color(alpha(-1, var4)).radius(12.0F * var3).draw();
      var9 -= 8.0F * var3;
      float var12 = 192.0F * var3;
      var9 -= var12;
      if (!this.embeddedInMenu) {
         this.renderSearch(var9, var2, var12, 38.0F * var3, var3, var4);
      }

      if (this.selectedView == RecoveredVpClass.View.COSMETICS) {
         this.renderCosmeticHeaderTabs(var1, var2, var3, var4);
      }

      if (this.selectedView == RecoveredVpClass.View.CONFIGS) {
         float var13 = 160.0F * var3;
         this.renderConfigInput(var1, var2, var13, 38.0F * var3, var3, var4);
      }
   }

   private static int shiftRgb(int var0, int var1) {
      int var2 = Math.max(0, Math.min(255, (var0 >>> 16 & 0xFF) + var1));
      int var3 = Math.max(0, Math.min(255, (var0 >>> 8 & 0xFF) + var1));
      int var4 = Math.max(0, Math.min(255, (var0 & 0xFF) + var1));
      return var0 & 0xFF000000 | var2 << 16 | var3 << 8 | var4;
   }

   private void updateCosmeticRotation(RecoveredUpClass var1, double var2) {
      float var4 = clamp((float)((var2 - var1.x()) / Math.max(1.0F, var1.w())), 0.0F, 1.0F);
      this.cosmeticRotationTarget = -180.0F + var4 * 360.0F;
   }

   private void applyPickerColor() {
      if (this.pickerTarget != null) {
         int var1 = Color.HSBtoRGB(this.pickerHue, this.pickerSaturation, this.pickerValue) & 16777215;
         int var2 = this.pickerTarget.hasAlpha() ? Math.round(this.pickerAlpha * 255.0F) : 255;
         this.pickerTarget.set(var2 << 24 | var1);
         this.pickerHex = this.hexForColor(this.pickerTarget.get());
      }
   }

   private void renderFrame(GuiGraphicsExtractor var1, DeltaTracker var2) {
      this.updateAnimationClock();
      if (!this.closing || elapsedMs(this.closingAt) < 240L) {
         this.updateCosmeticPreviewMotion();
         this.updateRenderScale();
         this.updateScrollMotion();
         this.animationFrame++;
         RecoveredMhClass.enter2D(var1, var2);
         RecoveredMfClass.beginFrame();

         try {
            this.regions.clear();
            float var3 = this.globalAnimation();
            int var4 = Math.round(38.25F * clamp(var3, 0.0F, 1.0F));
            if (var4 > 0) {
               RecoveredMfClass.rect(0.0F, 0.0F, this.width, this.height).color(var4 << 24).draw();
            }

            this.renderGui(this.currentScale(), var3);
            if (this.pickerTarget != null) {
               float var5 = Math.min(this.pickerAnimation(), var3);
               if (var5 > 0.001F) {
                  this.renderColorPicker(this.currentScale(), var5);
               }
            }

            this.regions.add(RecoveredUiClass.render(this.width, this.currentScale(), var3, this.themes));
            RecoveredMfClass.flush();
         } finally {
            RecoveredMhClass.exit2D();
         }
      } else if (this.minecraft != null && this.minecraft.gui.screen() == this) {
         this.minecraft.setScreenAndShow(this.returnScreen);
      }
   }

   private void closePicker() {
      if (this.pickerTarget != null && !this.pickerClosing) {
         this.pickerClosing = true;
         this.pickerAnimationAt = System.nanoTime();
         this.pickerHexFocused = false;
         this.pickerDrag = null;
      }
   }

   @Override
   public int surfaceColor() {
      int var1 = shiftRgb(this.guiSolidBase(), 3);
      return this.transparentStyle() ? withAlphaByte(var1, this.guiAlpha(80)) : var1;
   }

   public void finishMenuEmbedding() {
      this.commitStringEdit();
      this.config.save();
   }

   private static long elapsedMs(long var0) {
      return (System.nanoTime() - var0) / 1000000L;
   }

   private void finishBinding(int var1) {
      if (this.bindingModule != null) {
         this.bindingModule.setKeyBind(var1);
         this.bindingModule = null;
         this.config.save();
      }

      if (this.bindingSetting != null) {
         this.bindingSetting.set(var1);
         this.bindingSetting = null;
         this.config.save();
      }
   }

   private float moduleHeaderRawHeight(Module var1) {
      String var2 = this.localize(var1.getDescription());
      if (var2 != null && !var2.isBlank()) {
         int var3 = this.descriptionLineCount(var2, 284.67F, 11.0F, 2);
         return 54.0F + var3 * 14.0F;
      } else {
         return 46.0F;
      }
   }

   @Override
   public String localize(String var1) {
      return RecoveredUuClass.text(var1);
   }

   public void renderCosmetics(float var1, float var2, float var3, float var4) {
      float var5 = this.viewTransition();
      float var6 = (1.0F - var5) * 12.0F * var3;
      float var7 = 186.8F * var3;
      float var8 = 233.8F * var3;
      float var9 = 8.0F * var3;
      float var10 = 154.8F * var3;
      float var11 = 186.8F * var3;
      float var12 = 186.8F * var3;
      float var13 = 187.8F * var3;
      float var14 = var2 - this.scroll + var6;
      byte var15 = 5;
      boolean var16 = "swords".equals(this.cosmeticNav);
      int var17;
      if (var16) {
         List<RecoveredUwClass.SwordEntry> var18 = this.cosmetica.swords(this.search);
         var17 = var18.size();

         for (int var19 = 0; var19 < var18.size(); var19++) {
            RecoveredUwClass.SwordEntry var20 = var18.get(var19);
            int var21 = var19 / var15;
            int var22 = var19 % var15;
            float var23 = var1 + var22 * (var7 + var9);
            float var24 = var14 + var21 * (var8 + var9);
            int var25 = var24 + var8 >= var2 && var24 <= var2 + 642.0F * var3 ? 1 : 0;
            if (var25 != 0) {
               float var26 = this.cosmeticCardAppearance("sword:" + var20.name(), true);
               float var27 = var24 + (1.0F - var26) * 12.0F * var3;
               boolean var28 = this.cosmetica.isSwordSelected(var20);
               int var29 = var25 != 0 && contains(this.frameMouseX, this.frameMouseY, var23, var27, var7, var8) ? 1 : 0;
               this.renderCosmeticCard(
                  var23,
                  var27,
                  var7,
                  var8,
                  var10,
                  var11,
                  var12,
                  var13,
                  "sword:" + var20.name(),
                  null,
                  var20.displayName(),
                  var20.texture(),
                  var28,
                  var29 != 0 || var28,
                  var3,
                  var4 * var5 * var26
               );
               if (var25 != 0 && var26 > 0.2F) {
                  this.regions.add(new RecoveredUpClass(RecoveredUoClass.COSMETIC, var20, null, var23, var27, var7, var8, null));
               }
            }
         }
      } else {
         List<RecoveredUwClass.Entry> var30 = this.cosmetica.entries(this.cosmeticNav, this.search);
         var17 = var30.size();

         for (int var32 = 0; var32 < var30.size(); var32++) {
            RecoveredUwClass.Entry var34 = var30.get(var32);
            int var35 = var32 / var15;
            int var36 = var32 % var15;
            float var37 = var1 + var36 * (var7 + var9);
            float var38 = var14 + var35 * (var8 + var9);
            int var39 = var38 + var8 >= var2 && var38 <= var2 + 642.0F * var3 ? 1 : 0;
            if (var39 != 0) {
               float var40 = this.cosmeticCardAppearance("accessory:" + var34.id(), true);
               float var41 = var38 + (1.0F - var40) * 12.0F * var3;
               boolean var42 = this.cosmetica.isSelected(var34);
               int var43 = var39 != 0 && contains(this.frameMouseX, this.frameMouseY, var37, var41, var7, var8) ? 1 : 0;
               this.renderCosmeticCard(
                  var37,
                  var41,
                  var7,
                  var8,
                  var10,
                  var11,
                  var12,
                  var13,
                  "accessory:" + var34.id(),
                  var34.id(),
                  var34.displayName(),
                  var34.texture(),
                  var42,
                  var43 != 0 || var42,
                  var3,
                  var4 * var5 * var40
               );
               if (var39 != 0 && var40 > 0.2F) {
                  this.regions.add(new RecoveredUpClass(RecoveredUoClass.COSMETIC, var34, null, var37, var41, var7, var8, null));
               }
            }
         }
      }

      int var31 = (var17 + var15 - 1) / var15;
      float var33 = var31 <= 0 ? 0.0F : var31 * var8 + Math.max(0, var31 - 1) * var9;
      this.maxScroll = Math.max(0.0F, var33 - 642.0F * var3);
      this.targetScroll = clamp(this.targetScroll, 0.0F, this.maxScroll);
   }

   public String cosmeticEquipmentActionLabel(boolean var1) {
      return var1 ? "Restore cosmetics" : "Reset cosmetics";
   }

   private static int alpha(int var0, float var1) {
      return RecoveredVqClass.alpha(var0, var1);
   }

   public float cosmeticPreviewSpan() {
      CosmeticsModule var1 = this.modules.get(CosmeticsModule.class).orElse(null);
      return var1 == null ? 2.0F : var1.equippedPreviewSpan();
   }

   private void ensureStableModuleColumns(List<Module> var1) {
      StringBuilder var2 = new StringBuilder(this.selectedView.name())
         .append('|')
         .append(this.search == null ? "" : this.search.toLowerCase(Locale.ROOT))
         .append('|')
         .append(var1.size());

      for (Module var4 : var1) {
         var2.append(':').append(System.identityHashCode(var4));
      }

      String var11 = var2.toString();
      if (!var11.equals(this.moduleColumnLayoutKey) || this.moduleColumns.size() != var1.size()) {
         this.moduleColumns.clear();
         float[] var12 = new float[]{0.0F, 0.0F, 0.0F};

         for (Module var6 : var1) {
            int var7 = minIndex(var12);
            this.moduleColumns.put(var6, var7);
            var12[var7] += this.moduleBaseRawHeight(var6) + 8.0F;
         }

         this.moduleColumnLayoutKey = var11;
      }
   }

   private void renderModules(float var1, float var2, float var3, float var4) {
      ArrayList var5 = new ArrayList();
      if (!this.search.isBlank()) {
         for (Module var7 : this.modules.getModules()) {
            if (!(var7 instanceof CosmeticsModule) && this.matchesSearch(var7)) {
               var5.add(var7);
            }
         }
      } else if (this.selectedView.category != null) {
         var5.addAll(this.modules.getByCategory(this.selectedView.category));
         var5.removeIf(var0 -> var0 instanceof CosmeticsModule);
      }

      float var26 = this.viewTransition();
      float var27 = (1.0F - var26) * 12.0F * var3;
      float var8 = 316.66666F * var3;
      float var9 = 8.0F * var3;
      this.ensureStableModuleColumns(var5);
      float[] var10 = new float[]{var2 - this.scroll, var2 - this.scroll, var2 - this.scroll};
      int[] var11 = new int[3];
      long var12 = elapsedMs(this.openedAt);

      for (Object recoveredElement1376 : var5) {
         Module var15 = (Module)recoveredElement1376;
         int var16 = this.moduleColumns.getOrDefault(var15, 0);
         float var17 = var1 + var16 * (var8 + var9);
         float var18 = var10[var16];
         float var19 = this.moduleRawHeight(var15) * var3;
         if (var18 + var19 >= var2 && var18 <= var2 + 642.0F * var3) {
            Object var20 = Integer.valueOf((int)(var11[var16]++));
            float var21 = this.closing ? 1.0F : moduleFlyProgress(var12, (Integer)var20);
            if (var21 > 0.001F) {
               float var22 = 1.0F - var21;
               float var23 = var16 == 0 ? -88.0F : (var16 == 2 ? 88.0F : 0.0F);
               float var24 = var17 + var23 * var22 * var3;
               float var25 = var18 + var27 + (135.0F + Math.min((Integer)var20, 7) * 19.0F) * var22 * var3;
               this.renderModule(var15, var24, var25, var8, var19, var3, var4 * var26 * var21);
            }
         }

         var10[var16] += var19 + 8.0F * var3;
      }

      float var28 = Math.max(var10[0], Math.max(var10[1], var10[2])) + this.scroll;
      float var29 = Math.max(0.0F, var28 - var2 - 8.0F * var3);
      float var30 = 642.0F * var3;
      this.maxScroll = Math.max(0.0F, var29 - var30);
      this.targetScroll = clamp(this.targetScroll, 0.0F, this.maxScroll);
   }

   @Override
   public String stringBuffer() {
      return this.stringBuffer;
   }

   private int separatorColor() {
      return this.transparentStyle() ? withAlphaByte(shiftRgb(this.guiSolidBase(), 10), this.guiAlpha(56)) : this.fieldColor();
   }

   private float themePresetsRawHeight() {
      int var1 = (this.themes.themes().size() + 1) / 2;
      return 22.0F + var1 * 24.0F + Math.max(0, var1 - 1) * 4.0F;
   }

   @Override
   public int tertiaryColor() {
      return this.themes.textTertiary();
   }

   private int guiSolidBase() {
      return 0xFF000000 | this.themes.backgroundGui() & 16777215;
   }

   private int moduleDisabledColor() {
      return this.surfaceColor();
   }

   public String cosmeticPreviewSubtitle() {
      return "Equipped look";
   }

   private void drawDescription(String var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (var1 != null && !var1.isBlank()) {
         String[] var8 = var1.trim().split("\\s+");
         StringBuilder var9 = new StringBuilder();
         StringBuilder var10 = new StringBuilder();

         for (String var14 : var8) {
            String var15 = var9.length() == 0 ? var14 : var9 + " " + var14;
            if (var10.length() == 0 && RecoveredMzClass.forWeight(400).getWidth(var15, 11.0F * var5) <= var4) {
               if (var9.length() > 0) {
                  var9.append(' ');
               }

               var9.append(var14);
            } else {
               if (var10.length() > 0) {
                  var10.append(' ');
               }

               var10.append(var14);
            }
         }

         this.text(var2, var3, 11.0F, var9.toString(), var7, 400, var5, var6);
         if (var10.length() > 0) {
            String var19 = var10.toString();

            while (RecoveredMzClass.forWeight(400).getWidth(var19, 11.0F * var5) > var4 && var19.length() > 3) {
               var19 = var19.substring(0, var19.length() - 2);
            }

            if (!var19.equals(var10.toString())) {
               var19 = var19 + "…";
            }

            this.text(var2, var3 + 14.0F * var5, 11.0F, var19, var7, 400, var5, var6);
         }
      }
   }

   private int moduleEnabledColor() {
      return this.elevatedColor();
   }

   private void renderTabGroup(RecoveredVpClass.View[] var1, float var2, float var3, float var4, float var5) {
      this.renderTabGroup(var1, var2, var3, var4, var5, true);
   }

   public static RecoveredVpClass forCosmetics(ModuleRegistry var0, ThemeManager var1, ConfigManager var2, ClickGUIModule var3, Screen var4) {
      return new RecoveredVpClass(var0, var1, var2, var3, true, var4);
   }

   private void renderConfigCard(ConfigManager.ProfileInfo var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      String var9 = var1.name();
      int var10 = this.config.activeProfile() != null && this.config.activeProfile().equalsIgnoreCase(var9) ? 1 : 0;
      boolean var11 = var1.favorite();
      float var12 = this.motionNamed("config-active:" + var9, var10 != 0 ? 1.0F : 0.0F);
      float var13 = this.motionNamed("config-favorite:" + var9, var11 ? 1.0F : 0.0F);
      int var14 = mixColor(this.moduleDisabledColor(), this.moduleEnabledColor(), var12);
      RecoveredMfClass.rect(var2, var3, var4, var5).color(alpha(var14, var7)).radius(16.0F * var6).draw();
      int var15 = mixColor(this.secondaryColor(), this.primaryColor(), var12);
      int var16 = mixColor(this.tertiaryColor(), this.secondaryColor(), var12);
      this.text(var2 + 16.0F * var6, var3 + 16.0F * var6, 12.0F, var9, var15, 500, var6, var7);
      this.text(var2 + 16.0F * var6, var3 + 38.0F * var6, 11.0F, this.localize("by ") + var1.author(), var16, 400, var6, var7);
      float var17 = 20.0F * var6;
      float var18 = 12.0F * var6;
      float var19 = var2 + var4 - 16.0F * var6 - var17;
      float var20 = var3 + 17.0F * var6;
      RecoveredMfClass.rect(var19, var20, var17, var18)
         .color(alpha(mixColor(this.togglerOffColor(), this.accentColor(), var12), var7))
         .radius(512.0F * var6)
         .draw();
      float var21 = 8.0F * var6;
      RecoveredMfClass.rect(var19 + 2.0F * var6 + 8.0F * var6 * var12, var20 + 2.0F * var6, var21, var21)
         .color(alpha(mixColor(this.quaternaryColor(), this.primaryColor(), var12), var7))
         .radius(512.0F * var6)
         .draw();
      float var22 = var19 - 8.0F * var6 - 12.0F * var6;
      float var23 = var22 - 4.0F * var6 - 12.0F * var6;
      this.csIconCentered(
         var23,
         var3 + 13.0F * var6,
         12.0F * var6,
         20.0F * var6,
         10.0F + 2.0F * var13,
         "\ue00f",
         mixColor(this.tertiaryColor(), -473745, var13),
         var6,
         var7 * (1.0F - var13 * 0.45F)
      );
      if (var13 > 0.01F) {
         this.csIconCentered(var23, var3 + 13.0F * var6, 12.0F * var6, 20.0F * var6, 9.0F + 3.0F * var13, "\ue008", -473745, var6, var7 * var13);
      }

      this.csIconCentered(
         var22,
         var3 + (13.0F + var8 * 2.0F) * var6,
         12.0F * var6,
         20.0F * var6,
         12.0F - var8 * 2.0F,
         "\ue011",
         mixColor(var12 > 0.5F ? -1604983 : this.quaternaryColor(), -1604983, var8),
         var6,
         var7
      );
      if (var8 < 0.01F) {
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.CONFIG_LOAD, var9, (String)null, var2, var3, var4, var5, null));
         this.regions
            .add(new RecoveredUpClass(RecoveredUoClass.CONFIG_FAVORITE, var9, (String)null, var23, var3 + 13.0F * var6, 12.0F * var6, 20.0F * var6, null));
         this.regions
            .add(new RecoveredUpClass(RecoveredUoClass.CONFIG_DELETE, var9, (String)null, var22, var3 + 13.0F * var6, 12.0F * var6, 20.0F * var6, null));
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.CONFIG_LOAD, var9, (String)null, var19, var20 - 4.0F * var6, var17, 20.0F * var6, null));
      }
   }

   private boolean isInterface(Module var1) {
      return var1 != null && "Interface".equalsIgnoreCase(var1.getName());
   }

   @Override
   public boolean dropdownOpen(Setting var1) {
      return this.openDropdown == var1;
   }

   public boolean charTyped(CharacterEvent var1) {
      if (!var1.isAllowedChatCharacter()) {
         return false;
      }

      String var2 = var1.codepointAsString();
      if (this.pickerHexFocused) {
         for (int var3 = 0; var3 < var2.length(); var3++) {
            char var4 = var2.charAt(var3);
            if (Character.digit(var4, 16) >= 0 && this.pickerHex.length() < 8) {
               String var5 = this.pickerHex;
               this.pickerHex = var5 + Character.toUpperCase(var4);
            }
         }

         return true;
      } else if (this.editingString != null) {
         if (this.stringBuffer.length() < this.editingString.getMaxLength()) {
            this.stringBuffer = this.stringBuffer + var2;
         }

         return true;
      } else if (this.configNameFocused && this.configNameBuffer.length() < 32) {
         this.configNameBuffer = this.configNameBuffer + var2;
         return true;
      } else if (this.searchFocused && this.search.length() < 64) {
         this.search = this.search + var2;
         this.targetScroll = 0.0F;
         return true;
      } else {
         return false;
      }
   }

   private void renderThemePresets(float var1, float var2, float var3, float var4, float var5) {
      this.text(var1, var2, 11.0F, this.localize("Themes"), this.primaryColor(), 500, var4, var5);
      float var6 = 8.0F * var4;
      float var7 = (var3 - var6) * 0.5F;
      List<Theme> var8 = this.themes.themes();

      for (int var9 = 0; var9 < var8.size(); var9++) {
         Theme var10 = var8.get(var9);
         float var11 = var1 + var9 % 2 * (var7 + var6);
         float var12 = var2 + (22.0F + var9 / 2 * 28.0F) * var4;
         float var13 = this.motionNamed("theme-preset:" + var10.id(), this.themes.currentId().equals(var10.id()) ? 1.0F : 0.0F);
         RecoveredMfClass.rect(var11, var12, var7, 24.0F * var4)
            .color(alpha(mixColor(this.fieldColor(), var10.accent(), var13 * 0.25F), var5))
            .radius(6.0F * var4)
            .draw();
         RecoveredMfClass.rect(var11 + 8.0F * var4, var12 + 7.0F * var4, 10.0F * var4, 10.0F * var4)
            .color(alpha(var10.accent(), var5))
            .radius(5.0F * var4)
            .draw();
         String var14 = this.themes.isBuiltin(var10.id()) ? this.localize(var10.name()) : var10.name();
         this.text(
            var11 + 24.0F * var4,
            var12 + 6.0F * var4,
            10.0F,
            this.ellipsize(var14, var7 - 30.0F * var4, 10.0F * var4, 500),
            mixColor(this.secondaryColor(), this.primaryColor(), var13),
            500,
            var4,
            var5
         );
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.THEME, var10, var10.id(), var11, var12, var7, 24.0F * var4, null));
      }
   }

   private static int minIndex(float[] var0) {
      int var1 = 0;

      for (int var2 = 1; var2 < var0.length; var2++) {
         if (var0[var2] < var0[var1]) {
            var1 = var2;
         }
      }

      return var1;
   }

   private boolean isOverGui(double var1, double var3) {
      float var5 = clamp(this.globalAnimation(), 0.0F, 1.0F);
      float var6 = this.currentScale();
      float var7 = var6 * (0.92F + 0.08F * var5);
      float var8 = this.logicalGuiWidth() * var7;
      float var9 = this.logicalGuiHeight() * var7;
      float var10 = this.embeddedInMenu ? Math.min(this.width * 0.64F, this.width - var8 - 12.0F) : (this.width - var8) * 0.5F;
      float var11 = (this.height - var9) * 0.5F + (1.0F - var5) * 22.0F * var6;
      return contains(var1, var3, var10, var11, var8, var9);
   }

   public void renderEmbedded() {
      if (this.embeddedInMenu && this.width >= 32 && this.height >= 32) {
         this.updateAnimationClock();
         this.updateRenderScale();
         this.updateScrollMotion();
         this.animationFrame++;
         this.regions.clear();
         float var1 = this.globalAnimation();
         this.renderGui(this.currentScale(), var1);
         if (this.pickerTarget != null) {
            float var2 = Math.min(this.pickerAnimation(), var1);
            if (var2 > 0.001F) {
               this.renderColorPicker(this.currentScale(), var2);
            }
         }
      }
   }

   public void tick() {
      if (!this.embeddedInMenu && !this.cosmeticsWindow && !this.closing && this.minecraft != null && !this.clickGui.usesLegacyInterface()) {
         this.startClose();
         this.minecraft.setScreenAndShow(RecoveredUlClass.create(this.modules, this.themes, this.config, this.clickGui));
      }
   }

   @Override
   public int trackColor() {
      int var1 = shiftRgb(this.guiSolidBase(), 14);
      return this.transparentStyle() ? withAlphaByte(var1, this.guiAlpha(130)) : var1;
   }

   private void renderThemeColorRow(int var1, String var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.text(var3, var4, 11.0F, this.localize(var2), mixColor(this.secondaryColor(), this.primaryColor(), var8), 500, var6, var7);
      this.text(var3, var4 + 16.0F * var6, 10.0F, this.localize("Interface color"), this.secondaryColor(), 400, var6, var7);
      float var9 = 87.0F * var6;
      float var10 = 22.0F * var6;
      float var11 = var3 + var5 - var9;
      float var12 = var4 - 4.0F * var6;
      float var13 = this.pulse(var1);
      RecoveredMfClass.rect(var11, var12, var9, var10)
         .color(alpha(mixColor(this.fieldColor(), this.accentColor(), var13 * 0.16F), var7))
         .radius(8.0F * var6)
         .draw();
      int var14 = this.themes.slot(var1);
      String var15 = String.format(Locale.ROOT, "%06X", var14 & 16777215);
      this.text(var11 + 6.0F * var6, var12 + 4.0F * var6, 11.0F, "#", this.secondaryColor(), 400, var6, var7);
      this.text(var11 + 14.0F * var6, var12 + 4.0F * var6, 11.0F, var15, this.primaryColor(), 500, var6, var7);
      float var16 = (12.0F + var13) * var6;
      RecoveredMfClass.rect(var11 + var9 - (18.0F + var13 * 0.5F) * var6, var12 + (5.0F - var13 * 0.5F) * var6, var16, var16)
         .color(alpha(var14, var7))
         .radius(512.0F * var6)
         .draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.THEME_SLOT, var1, (String)null, var11, var12, var9, var10, null));
   }

   @Override
   public void iconText(float var1, float var2, float var3, String var4, int var5, float var6, float var7) {
      RecoveredMfClass.text(var1, var2 - 5.5F * var6, var3 * var6, var4).font(RecoveredMzClass.clickGuiIcons()).color(alpha(var5, var7)).draw();
   }

   private void updateCosmeticPreviewMotion() {
      float var1 = 320.0F;
      float var2 = 2.0F;
      if (this.selectedView == RecoveredVpClass.View.COSMETICS) {
         var2 = this.cosmeticPreviewSpan();
         var1 = clamp(96.0F + var2 * 76.0F, 320.0F, 560.0F);
      }

      this.cosmeticPreviewSpan = var2;
      float var3 = 1.0F - (float)Math.pow(2.0E-4F, this.animationDelta);
      this.cosmeticPreviewPanelWidth = this.cosmeticPreviewPanelWidth + (var1 - this.cosmeticPreviewPanelWidth) * var3;
      if (Math.abs(var1 - this.cosmeticPreviewPanelWidth) < 0.05F) {
         this.cosmeticPreviewPanelWidth = var1;
      }

      float var4 = 1.0F - (float)Math.pow(2.0E-6F, this.animationDelta);
      this.cosmeticRotation = this.cosmeticRotation + (this.cosmeticRotationTarget - this.cosmeticRotation) * var4;
      if (Math.abs(this.cosmeticRotationTarget - this.cosmeticRotation) < 0.02F) {
         this.cosmeticRotation = this.cosmeticRotationTarget;
      }
   }

   private void renderScrollBar(float var1, float var2, float var3, float var4) {
      float var5 = var1 + 974.0F * var3;
      float var6 = 634.0F * var3;
      RecoveredMfClass.rect(var5, var2, 2.0F * var3, var6).color(alpha(this.surfaceColor(), var4)).radius(512.0F * var3).draw();
      if (!(this.maxScroll <= 0.5F)) {
         float var7 = 642.0F * var3;
         float var8 = var7 + this.maxScroll;
         float var9 = Math.max(28.0F * var3, var6 * (var7 / var8));
         float var10 = clamp(this.scroll / this.maxScroll, 0.0F, 1.0F);
         float var11 = var2 + (var6 - var9) * var10;
         RecoveredMfClass.rect(var5, var11, 2.0F * var3, var9).color(alpha(this.elevatedColor(), var4)).radius(512.0F * var3).draw();
      }
   }

   private float pickerAnimation() {
      if (this.pickerTarget == null) {
         return 0.0F;
      }

      long var1 = elapsedMs(this.pickerAnimationAt);
      if (this.pickerClosing) {
         float var3 = clamp((float)var1 / 160.0F, 0.0F, 1.0F);
         if (var3 >= 1.0F) {
            this.pickerTarget = null;
            this.pickerClosing = false;
            return 0.0F;
         } else {
            return 1.0F - smoothstep(var3);
         }
      } else {
         return smoothstep(clamp((float)var1 / 180.0F, 0.0F, 1.0F));
      }
   }

   @Override
   public void triggerPulse(Object var1) {
      if (var1 != null) {
         this.pulses.put(var1, System.nanoTime());
      }
   }

   public RecoveredVpClass(ModuleRegistry var1, ThemeManager var2, ConfigManager var3, ClickGUIModule var4, boolean var5, Screen var6) {
      super(Component.literal("Skycore ClickGUI"));
      this.motionStates = new IdentityHashMap<>();
      this.namedStates = new HashMap<>();
      this.pulses = new IdentityHashMap<>();
      this.configDeleteAt = new HashMap<>();
      this.configAppearAt = new HashMap<>();
      this.cachedConfigProfiles = List.of();
      this.moduleColumns = new IdentityHashMap<>();
      this.moduleColumnLayoutKey = "";
      this.navAnimatedX = Float.NaN;
      this.navAnimatedY = Float.NaN;
      this.navAnimatedW = Float.NaN;
      this.navAnimatedH = Float.NaN;
      this.cosmeticNav = "head";
      this.cosmeticPreviewPanelWidth = 320.0F;
      this.cosmeticPreviewSpan = 2.0F;
      this.cosmeticsWindow = var5;
      this.returnScreen = var6;
      this.selectedView = var5 ? RecoveredVpClass.View.COSMETICS : rememberedView;
      this.stringBuffer = "";
      this.search = "";
      this.configNameBuffer = "";
      this.pickerHex = "";
      this.openedAt = System.nanoTime();
      this.lastAnimationFrame = System.nanoTime();
      this.animationDelta = 0.016666668F;
      this.closingGuiFrom = 1.0F;
      this.animatedScale = -1.0F;
      this.modules = var1;
      this.cosmetica = new RecoveredUwClass(var1);
      this.themes = var2;
      this.config = var3;
      this.cosmeticNav = var3.cosmeticSubcategory();
      this.categoryDock = RecoveredVpClass.DockSide.valueOf(var3.categoryDock());
      this.cosmeticSwordFrom = this.cosmeticSwordTo = "swords".equals(this.cosmeticNav) ? 1.0F : 0.0F;
      this.clickGui = var4;
   }

   private void updateRenderScale() {
      float var1 = this.targetScale();
      if (!(this.animatedScale <= 0.0F) && Float.isFinite(this.animatedScale)) {
         float var2 = 1.0F - (float)Math.pow(8.0E-4F, this.animationDelta);
         this.animatedScale = this.animatedScale + (var1 - this.animatedScale) * var2;
         if (Math.abs(var1 - this.animatedScale) < 1.0E-4F) {
            this.animatedScale = var1;
         }
      } else {
         this.animatedScale = var1;
      }
   }

   @Override
   public int accentColor() {
      return this.themes.accent();
   }

   private void renderVerticalTabGroup(RecoveredVpClass.View[] var1, float var2, float var3, float var4, float var5, boolean var6) {
      float var7 = 38.0F * var4;

      for (int var8 = 0; var8 < var1.length; var8++) {
         RecoveredVpClass.View var9 = var1[var8];
         float var10 = var3 + var8 * var7;
         float var11 = this.motionNamed("view:" + var9.name(), var9 == this.selectedView ? 1.0F : 0.0F);
         if (var11 > 0.001F) {
            RecoveredMfClass.rect(var2, var10, var7, var7).color(alpha(this.elevatedColor(), var5 * var11)).radius(16.0F * var4).draw();
         }

         this.csIconCentered(
            var2 + (var7 - 11.0F * var4) * 0.5F,
            var10,
            11.0F * var4,
            var7,
            11.0F,
            var9.icon,
            mixColor(this.tertiaryColor(), this.accentColor(), var11),
            var4,
            var5
         );
         if (var6) {
            this.regions.add(new RecoveredUpClass(RecoveredUoClass.VIEW, var9, null, var2, var10, var7, var7, null));
         }
      }
   }

   private void updateAnimationClock() {
      long var1 = System.nanoTime();
      this.animationDelta = clamp((float)(var1 - this.lastAnimationFrame) / 1.0E9F, 0.004166667F, 0.05F);
      this.lastAnimationFrame = var1;
   }

   private int scrollBarColor() {
      return this.transparentStyle() ? withAlphaByte(shiftRgb(this.guiSolidBase(), 5), 88) : this.elevatedColor();
   }

   private String ellipsize(String var1, float var2, float var3, int var4) {
      if (var1 == null) {
         return "";
      }

      if (RecoveredMzClass.forWeight(var4).getWidth(var1, var3) <= var2) {
         return var1;
      }

      String var5 = "...";
      int var6 = var1.length();

      while (var6 > 0 && RecoveredMzClass.forWeight(var4).getWidth(var1.substring(0, var6) + var5, var3) > var2) {
         var6--;
      }

      return var6 <= 0 ? var5 : var1.substring(0, var6) + var5;
   }

   private boolean matchesSearch(Module var1) {
      if (this.search != null && !this.search.isBlank()) {
         String var2 = this.search.toLowerCase(Locale.ROOT);
         return var1.getName().toLowerCase(Locale.ROOT).contains(var2)
            || var1.getDescription().toLowerCase(Locale.ROOT).contains(var2)
            || this.localize(var1.getDescription()).toLowerCase(Locale.ROOT).contains(var2)
            || var1.getCategory().displayName().toLowerCase(Locale.ROOT).contains(var2)
            || this.localize(var1.getCategory().displayName()).toLowerCase(Locale.ROOT).contains(var2);
      } else {
         return true;
      }
   }

   private void openPicker(RecoveredVpClass.PickerTarget var1, float var2, float var3) {
      this.pickerTarget = var1;
      this.pickerClosing = false;
      this.pickerAnimationAt = System.nanoTime();
      this.pickerX = var2;
      this.pickerY = var3;
      int var4 = var1.get();
      float[] var5 = Color.RGBtoHSB(var4 >> 16 & 0xFF, var4 >> 8 & 0xFF, var4 & 0xFF, (float[])null);
      this.pickerHue = var5[0];
      this.pickerSaturation = var5[1];
      this.pickerValue = var5[2];
      this.pickerAlpha = var1.hasAlpha() ? (var4 >>> 24 & 0xFF) / 255.0F : 1.0F;
      this.pickerHexFocused = false;
      this.pickerHex = this.hexForColor(var4);
   }

   public static boolean stabilizeOpeningBlur() {
      Minecraft var0 = Minecraft.getInstance();
      return var0 != null && var0.gui.screen() instanceof RecoveredVpClass var2 && !var2.closing ? elapsedMs(var2.openedAt) < 760L : false;
   }

   private float logicalGuiHeight() {
      return this.selectedView == RecoveredVpClass.View.COSMETICS ? 758.0F : 704.0F;
   }

   private static float smoothstep(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private void updateSlider(RecoveredUpClass var1, double var2) {
      NumberSetting var4 = (NumberSetting)var1.target();
      double var5 = (var2 - var1.x()) / Math.max(1.0F, var1.w());
      var4.setRatio(var5);
   }

   public RecoveredVpClass(ModuleRegistry var1, ThemeManager var2, ConfigManager var3, ClickGUIModule var4) {
      this(var1, var2, var3, var4, false, null);
   }

   private float ease(float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      return 1.0F - (1.0F - var1) * (1.0F - var1);
   }

   public void onClose() {
      if (!this.embeddedInMenu) {
         if (!this.cosmeticsWindow) {
            rememberedView = this.selectedView;
         }

         this.startClose();
      }
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   private void renderChecker(float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = Math.max(2.0F, 3.0F * var5);
      int var8 = Math.max(1, (int)Math.ceil(var3 / var7));
      int var9 = Math.max(1, (int)Math.ceil(var4 / var7));

      for (int var10 = 0; var10 < var9; var10++) {
         float var11 = var2 + var10 * var7;
         float var12 = Math.min(var7, var2 + var4 - var11);

         for (int var13 = 0; var13 < var8; var13++) {
            float var14 = var1 + var13 * var7;
            float var15 = Math.min(var7, var1 + var3 - var14);
            int var16 = (var10 + var13 & 1) == 0 ? -11184811 : -5592406;
            if (var15 > 0.0F && var12 > 0.0F) {
               RecoveredMfClass.rect(var14, var11, var15, var12).color(alpha(var16, var6)).draw();
            }
         }
      }
   }

   @Override
   public void text(float var1, float var2, float var3, String var4, int var5, int var6, float var7, float var8) {
      RecoveredMfClass.text(var1, var2, var3 * var7, var4).font(RecoveredMzClass.forWeight(var6)).color(alpha(var5, var8)).draw();
   }

   private List<ConfigManager.ProfileInfo> configProfiles() {
      if (this.configProfilesCachedAt == 0L || elapsedMs(this.configProfilesCachedAt) >= 750L) {
         this.cachedConfigProfiles = List.copyOf(this.config.listProfileInfos());
         this.configProfilesCachedAt = System.nanoTime();
      }

      return this.cachedConfigProfiles;
   }

   @Override
   public int primaryColor() {
      return this.themes.textPrimary();
   }

   @Override
   public boolean transparentStyle() {
      return this.clickGui.style().is("Transparent");
   }

   private void renderCosmeticPreviewPanel(float var1, float var2, float var3, float var4) {
      float var5 = var1 + 1014.0F * var3;
      float var6 = var2 + 54.0F * var3;
      float var7 = this.cosmeticPreviewPanelWidth * var3;
      float var8 = 642.0F * var3;
      float var9 = 14.0F * var3;
      boolean var10 = this.clickGui.style().is("Transparent");
      int var11 = this.guiBaseColor(var10);
      RecoveredMfClass.RectBuilder var12 = RecoveredMfClass.rect(var5, var2, var7, 46.0F * var3).color(alpha(var11, var4)).radius(18.0F * var3);
      if (var10) {
         var12.blur(36.0F * var3, var4 * var4);
      }

      var12.draw();
      String var13 = "skycoreclient.xyz";
      float var14 = 13.0F * var3;
      float var15 = RecoveredMzClass.forWeight(700).getWidth(var13, var14);
      float var16 = RecoveredMzClass.forWeight(700).textHeight(var14);
      RecoveredMfClass.text(var5 + (var7 - var15) * 0.5F, var2 + (46.0F * var3 - var16) * 0.5F, var14, var13)
         .font(RecoveredMzClass.forWeight(700))
         .color(alpha(this.primaryColor(), var4))
         .draw();
      RecoveredMfClass.RectBuilder var17 = RecoveredMfClass.rect(var5, var6, var7, var8).color(alpha(var11, var4)).radius(18.0F * var3);
      if (var10) {
         var17.blur(36.0F * var3, var4 * var4);
      }

      var17.draw();
      RecoveredMfClass.rect(var5 + var9, var6 + 13.0F * var3, 4.0F * var3, 18.0F * var3).color(alpha(this.accentColor(), var4)).radius(4.0F * var3).draw();
      this.text(var5 + 27.0F * var3, var6 + 12.0F * var3, 12.0F, this.localize("Preview"), this.primaryColor(), 600, var3, var4);
      this.text(var5 + 27.0F * var3, var6 + 28.0F * var3, 8.5F, this.localize(this.cosmeticPreviewSubtitle()), this.secondaryColor(), 400, var3, var4);
      String var18 = "LIVE";
      float var19 = RecoveredMzClass.forWeight(600).getWidth(var18, 8.0F * var3) + 14.0F * var3;
      float var20 = var5 + var7 - var9 - var19;
      RecoveredMfClass.rect(var20, var6 + 14.0F * var3, var19, 18.0F * var3).color(alpha(this.accentColor(), var4 * 0.13F)).radius(7.0F * var3).draw();
      this.text(var20 + 7.0F * var3, var6 + 19.0F * var3, 8.0F, var18, this.accentColor(), 600, var3, var4);
      float var21 = var5 + var9;
      float var22 = var6 + 52.0F * var3;
      float var23 = var7 - var9 * 2.0F;
      float var24 = var8 - 126.0F * var3;
      RecoveredMfClass.rect(var21, var22, var23, var24)
         .color(alpha(var11, var4 * 0.42F))
         .radius(14.0F * var3)
         .border(Math.max(0.5F, 0.65F * var3), alpha(this.elevatedColor(), var4 * 0.55F))
         .draw();
      float var25 = Math.min(var23 * 0.62F, 168.0F * var3);
      RecoveredMfClass.rect(var21 + (var23 - var25) * 0.5F, var22 + var24 - 20.0F * var3, var25, 2.0F * var3)
         .color(alpha(this.accentColor(), var4 * 0.17F))
         .radius(8.0F * var3)
         .draw();
      this.cosmeticPreviewLeft = Math.round(var21 + 4.0F * var3);
      this.cosmeticPreviewTop = Math.round(var22 + 4.0F * var3);
      this.cosmeticPreviewRight = Math.round(var21 + var23 - 4.0F * var3);
      this.cosmeticPreviewBottom = Math.round(var22 + var24 - 6.0F * var3);
      float var26 = Math.max(1.0F, this.cosmeticPreviewRight - this.cosmeticPreviewLeft);
      float var27 = Math.max(1.0F, this.cosmeticPreviewBottom - this.cosmeticPreviewTop);
      float var28 = var26 * 0.94F / Math.max(2.0F, this.cosmeticPreviewSpan);
      float var29 = var27 * 0.88F / 2.0F;
      this.cosmeticPreviewScale = Math.max(10, Math.min(96, Math.round(Math.min(var28, var29))));
      this.cosmeticPreviewEntity = true;
      float var30 = var6 + var8 - 48.0F * var3;
      float var31 = var5 + 20.0F * var3;
      float var32 = var7 - 40.0F * var3;
      this.text(var31, var30 - 17.0F * var3, 8.5F, this.localize("Drag to rotate"), this.secondaryColor(), 500, var3, var4);
      RecoveredMfClass.rect(var31, var30, var32, 5.0F * var3).color(alpha(this.elevatedColor(), var4)).radius(6.0F * var3).draw();
      float var33 = clamp((this.cosmeticRotationTarget + 180.0F) / 360.0F, 0.0F, 1.0F);
      float var34 = var31 + var32 * var33;
      RecoveredMfClass.rect(var34 - 6.0F * var3, var30 - 4.0F * var3, 12.0F * var3, 12.0F * var3)
         .color(alpha(this.accentColor(), var4))
         .radius(8.0F * var3)
         .shadow(alpha(this.accentColor(), var4 * 0.34F), 8.0F * var3)
         .draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.COSMETIC_ROTATION, this, null, var31, var30 - 10.0F * var3, var32, 25.0F * var3, null));
      this.renderCosmeticEquipmentButton(var5, var2 + 712.0F * var3, var7, 46.0F * var3, var3, var4, var10, var11);
   }

   private void csIconCentered(float var1, float var2, float var3, float var4, float var5, String var6, int var7, float var8, float var9) {
      float var10 = var5 * var8;
      float var11 = RecoveredMzClass.csGuiIcons().getWidth(var6, var10);
      float var12 = RecoveredMzClass.csGuiIcons().textHeight(var10);
      RecoveredMfClass.text(var1 + (var3 - var11) * 0.5F, var2 + (var4 - var12) * 0.5F, var10, var6)
         .font(RecoveredMzClass.csGuiIcons())
         .color(alpha(var7, var9))
         .draw();
   }

   private void renderConfigInput(float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = this.motionNamed("config-input:focus", this.configNameFocused ? 1.0F : 0.0F);
      RecoveredMfClass.rect(var1, var2, var3, var4).color(alpha(mixColor(this.surfaceColor(), this.elevatedColor(), var7), var6)).radius(16.0F * var5).draw();
      this.csIconCentered(
         var1 + (16.0F + var7) * var5, var2, 11.0F * var5, var4, 11.0F, "\ue00b", mixColor(this.tertiaryColor(), this.accentColor(), var7), var5, var6
      );
      String var8 = this.configNameBuffer.isEmpty() ? this.localize("New config...") : this.configNameBuffer + (this.configNameFocused ? "_" : "");
      this.text(
         var1 + (35.0F + var7) * var5,
         var2 + 12.0F * var5,
         11.0F,
         var8,
         this.configNameBuffer.isEmpty() ? this.secondaryColor() : this.primaryColor(),
         500,
         var5,
         var6
      );
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.CONFIG_NAME, this, (String)null, var1, var2, var3, var4, null));
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.CONFIG_SAVE, this, (String)null, var1, var2, 32.0F * var5, var4, null));
   }

   private static int mixColor(int var0, int var1, float var2) {
      return RecoveredVqClass.mixColor(var0, var1, var2);
   }

   private float globalAnimation() {
      if (this.closing) {
         float var1 = clamp((float)elapsedMs(this.closingAt) / 240.0F, 0.0F, 1.0F);
         return this.closingGuiFrom * (1.0F - this.ease(var1));
      } else {
         return this.ease(clamp((float)elapsedMs(this.openedAt) / 300.0F, 0.0F, 1.0F));
      }
   }

   private static float moduleFlyProgress(long var0, int var2) {
      long var3 = Math.min(var2, 7) * 72L;
      float var5 = clamp((float)(var0 - var3) / 540.0F, 0.0F, 1.0F);
      float var6 = 1.0F - var5;
      float var7 = var6 * var6;
      return 1.0F - var7 * var7;
   }

   private float cosmeticSwordBlend() {
      if (this.cosmeticTabChangedAt == 0L) {
         return this.cosmeticSwordTo;
      }

      float var1 = clamp((float)(System.nanoTime() - this.cosmeticTabChangedAt) / 2.8E8F, 0.0F, 1.0F);
      float var2 = var1 * var1 * (3.0F - 2.0F * var1);
      if (var1 >= 1.0F) {
         this.cosmeticTabChangedAt = 0L;
      }

      return this.cosmeticSwordFrom + (this.cosmeticSwordTo - this.cosmeticSwordFrom) * var2;
   }

   private void invalidateConfigProfiles() {
      this.configProfilesCachedAt = 0L;
   }

   private void commitPickerHex() {
      if (this.pickerTarget != null && !this.pickerHex.isBlank()) {
         try {
            String var1 = this.pickerHex.replace("#", "").trim();
            long var2 = Long.parseLong(var1, 16);
            int var4;
            if (var1.length() <= 6) {
               var4 = 0xFF000000 | (int)var2;
            } else {
               var4 = (int)var2;
            }

            if (!this.pickerTarget.hasAlpha()) {
               var4 |= -16777216;
            }

            this.pickerTarget.set(var4);
            int var5 = this.pickerTarget.get();
            float[] var6 = Color.RGBtoHSB(var5 >> 16 & 0xFF, var5 >> 8 & 0xFF, var5 & 0xFF, (float[])null);
            this.pickerHue = var6[0];
            this.pickerSaturation = var6[1];
            this.pickerValue = var6[2];
            this.pickerAlpha = this.pickerTarget.hasAlpha() ? (var5 >>> 24 & 0xFF) / 255.0F : 1.0F;
            this.config.save();
         } catch (Exception var7) {
         }

         this.pickerHexFocused = false;
      } else {
         this.pickerHexFocused = false;
      }
   }

   private void renderGui(float var1, float var2) {
      if (!(var2 <= 0.001F)) {
         float var3 = clamp(var2, 0.0F, 1.0F);
         float var4 = var1 * (0.92F + 0.08F * var3);
         float var5 = this.logicalGuiWidth() * var4;
         float var6 = this.logicalGuiHeight() * var4;
         float var7 = 704.0F * var4;
         float var8 = this.embeddedInMenu ? Math.min(this.width * 0.64F, this.width - var5 - 12.0F) : (this.width - var5) * 0.5F;
         float var9 = (this.height - var6) * 0.5F + (1.0F - var3) * 22.0F * var1;
         boolean var10 = this.clickGui.style().is("Transparent");
         float var11 = (this.selectedView == RecoveredVpClass.View.COSMETICS ? 992.0F : this.logicalGuiWidth()) * var4;
         float var12 = this.embeddedInMenu ? var2 * 0.58F : var2;
         RecoveredMfClass.RectBuilder var13 = RecoveredMfClass.rect(var8, var9, var11, var7).color(alpha(this.guiBaseColor(var10), var12)).radius(24.0F * var4);
         if (var10) {
            var13.blur(36.0F * var4, var2 * var2);
         }

         var13.draw();
         float var14 = var8 + 8.0F * var4;
         float var15 = var9 + 8.0F * var4;
         float var16 = var14;
         float var17 = var15 + 46.0F * var4;
         this.renderHeader(var14, var15, var4, var2);
         RecoveredMfClass.pushScissor(var14, var17, 976.0F * var4, 642.0F * var4);

         try {
            if (this.selectedView == RecoveredVpClass.View.CONFIGS) {
               this.renderConfigs(var16, var17, var4, var2);
            } else if (this.selectedView == RecoveredVpClass.View.COSMETICS) {
               this.renderCosmetics(var16, var17, var4, var2);
            } else if (this.selectedView != RecoveredVpClass.View.AUTOBUY) {
               this.renderModules(var16, var17, var4, var2);
            } else {
               this.maxScroll = 0.0F;
               this.targetScroll = 0.0F;
            }
         } finally {
            RecoveredMfClass.popScissor();
         }

         if (this.selectedView == RecoveredVpClass.View.COSMETICS) {
            this.renderCosmeticPreviewPanel(var8, var9, var4, var2);
         }

         this.renderScrollBar(var14, var17, var4, var2);
         if (!this.cosmeticsWindow && !this.embeddedInMenu) {
            this.renderCategoryNavigation(var8, var9, var5, var7, var4, var2);
         }
      }
   }

   private float moduleRawHeight(Module var1, boolean var2) {
      List var3 = this.visibleSettings(var1);
      int var4 = this.isInterface(var1) ? 6 : 0;
      int var5 = var3.size() + var4;
      float var6 = this.moduleHeaderRawHeight(var1);
      if (var5 == 0) {
         return var6;
      }

      float var7 = 32.0F;

      for (Object recoveredElement2246 : var3) {
         Setting var9 = (Setting)recoveredElement2246;
         var7 += var2 ? this.settingRawHeight(var9) : this.elementFor(var9).rawHeight();
      }

      var7 += var4 * 28.0F;
      if (var4 > 0) {
         var7 += this.themePresetsRawHeight() + 12.0F;
      }

      var7 += Math.max(0, var5 - 1) * 12.0F;
      return var6 + 1.0F + var7;
   }

   @Override
   public int fieldColor() {
      int var1 = shiftRgb(this.guiSolidBase(), 10);
      return this.transparentStyle() ? withAlphaByte(var1, this.guiAlpha(98)) : var1;
   }

   private float targetScale() {
      return this.embeddedInMenu
         ? Math.min(0.45F, Math.min(this.width * 0.455F / this.logicalGuiWidth(), (this.height - 32.0F) / this.logicalGuiHeight()))
         : RecoveredVoClass.fitScale(this.width, this.height, this.clickGui.renderFactor().get().floatValue(), this.logicalGuiWidth(), this.logicalGuiHeight());
   }

   private static boolean isFixedHeaderRegion(RecoveredUoClass var0) {
      return var0 == RecoveredUoClass.VIEW
         || var0 == RecoveredUoClass.LANGUAGE
         || var0 == RecoveredUoClass.SEARCH
         || var0 == RecoveredUoClass.COSMETIC_NAV
         || var0 == RecoveredUoClass.CONFIG_NAME
         || var0 == RecoveredUoClass.CONFIG_SAVE;
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      double var3 = var1.x();
      double var5 = var1.y();
      int var7 = var1.button();
      if (this.bindingModule == null && this.bindingSetting == null) {
         RecoveredUpClass var8 = this.findRegion(var3, var5);
         if (this.pickerTarget != null && !this.pickerClosing && (var8 == null || !var8.kind().isPicker())) {
            this.closePicker();
         }

         if (var8 == null) {
            this.searchFocused = false;
            this.configNameFocused = false;
            this.openDropdown = null;
            this.commitStringEdit();
            return false;
         }

         switch (var8.kind()) {
            case LANGUAGE:
               if (var7 == 0 && !this.closing) {
                  this.commitStringEdit();
                  RecoveredUuClass.toggle();
                  this.moduleColumnLayoutKey = "";
                  this.config.save();
               }

               return true;
            case VIEW:
            case NAV_DOCK:
               if (this.embeddedInMenu && var8.kind() == RecoveredUoClass.NAV_DOCK) {
                  return true;
               }

               if (var7 == 0 && !this.closing) {
                  this.navPressActive = true;
                  this.navDragging = false;
                  this.navPreview = null;
                  this.navPressedView = var8.kind() == RecoveredUoClass.VIEW ? (RecoveredVpClass.View)var8.target() : null;
                  this.navPressX = var3;
                  this.navPressY = var5;
               }

               return true;
            case MODULE:
            case EXPAND:
               Module var9 = (Module)var8.target();
               if (var7 == 2) {
                  this.bindingModule = var9;
               } else if (var7 == 0) {
                  var9.toggle();
                  this.config.save();
               }

               return true;
            case BUTTON:
               if (var7 == 0) {
                  ActionSetting var24 = (ActionSetting)var8.target();
                  this.triggerPulse(var24);
                  var24.press();
                  this.config.save();
               }

               return true;
            case BOOLEAN:
               if (var7 == 0) {
                  BooleanSetting var23 = (BooleanSetting)var8.target();
                  this.triggerPulse(var23);
                  var23.toggle();
                  this.config.save();
               }

               return true;
            case NUMBER:
               if (var7 == 0) {
                  this.activeSlider = (NumberSetting)var8.target();
                  this.triggerPulse(this.activeSlider);
                  this.activeSliderRegion = var8;
                  this.updateSlider(var8, var3);
               }

               return true;
            case MODE:
               if (var7 == 0) {
                  ModeSetting var22 = (ModeSetting)var8.target();
                  this.triggerPulse(var22);
                  if ("__toggle__".equals(var8.value())) {
                     this.toggleDropdown(var22);
                  } else {
                     var22.set(var8.value());
                     this.openDropdown = null;
                     this.config.save();
                  }
               }

               return true;
            case MULTI:
               if (var7 == 0) {
                  ModeSetSetting var21 = (ModeSetSetting)var8.target();
                  this.triggerPulse(var21);
                  if ("__toggle__".equals(var8.value())) {
                     this.toggleDropdown(var21);
                  } else {
                     var21.toggle(var8.value());
                     this.config.save();
                  }
               }

               return true;
            case STRING:
               if (var7 == 0) {
                  this.editingString = (StringSetting)var8.target();
                  this.triggerPulse(this.editingString);
                  this.stringBuffer = this.editingString.get();
                  this.searchFocused = false;
                  this.configNameFocused = false;
               }

               return true;
            case COLOR:
               if (var7 == 0) {
                  ColorSetting var20 = (ColorSetting)var8.target();
                  this.triggerPulse(var20);
                  this.openPicker(new RecoveredVpClass.SettingPickerTarget(this, var20), var8.x() + var8.w() + 4.0F, var8.y());
               }

               return true;
            case KEYBIND:
               if (var7 == 0) {
                  if (var8.target() instanceof Module var28) {
                     this.bindingModule = var28;
                  } else {
                     this.bindingSetting = (KeybindSetting)var8.target();
                     this.triggerPulse(this.bindingSetting);
                  }
               }

               return true;
            case THEME:
               if (var7 == 0 && this.themes.select(var8.value())) {
                  this.config.save();
               }

               return true;
            case THEME_SLOT:
            case THEME_ACCENT:
               if (var7 == 0) {
                  int var27;
                  if (var8.target() instanceof Integer var29) {
                     var27 = var29;
                  } else {
                     var27 = 1;
                  }

                  int var30 = var27;
                  this.triggerPulse(var30);
                  this.openPicker(new RecoveredVpClass.ThemeSlotPickerTarget(this, var30), var8.x() + var8.w() + 4.0F, var8.y());
               }

               return true;
            case COSMETIC:
               if (var7 == 0) {
                  this.cosmeticUndoSnapshot = null;
                  Object var17 = var8.target();
                  this.triggerPulse(var17);
                  if (var17 instanceof RecoveredUwClass.Entry var26) {
                     this.cosmetica.select(var26);
                  } else if (var17 instanceof RecoveredUwClass.SwordEntry var12) {
                     this.cosmetica.selectSword(var12);
                  }

                  this.config.save();
               }

               return true;
            case COSMETIC_NAV:
               if (var7 == 0 && var8.target() instanceof String var16) {
                  if (!var16.equals(this.cosmeticNav)) {
                     this.cosmeticSwordFrom = this.cosmeticSwordBlend();
                     this.cosmeticSwordTo = "swords".equals(var16) ? 1.0F : 0.0F;
                     this.cosmeticTabChangedAt = System.nanoTime();
                     this.cosmeticNav = var16;
                     this.config.setCosmeticSubcategory(var16);
                     this.config.save();
                  }

                  this.scroll = 0.0F;
                  this.targetScroll = 0.0F;
                  this.maxScroll = 0.0F;
               }

               return true;
            case COSMETIC_ADVANCED:
            case COSMETIC_REFRESH:
               return true;
            case COSMETIC_ROTATION:
               if (var7 == 0) {
                  this.cosmeticRotationDragging = true;
                  this.cosmeticRotationRegion = var8;
                  this.updateCosmeticRotation(var8, var3);
               }

               return true;
            case COSMETIC_EQUIPMENT_ACTION:
               if (var7 == 0) {
                  CosmeticsModule var15 = this.modules.get(CosmeticsModule.class).orElse(null);
                  if (var15 != null) {
                     if (this.cosmeticUndoSnapshot != null) {
                        var15.restoreEquipped(this.cosmeticUndoSnapshot);
                        this.cosmeticUndoSnapshot = null;
                     } else {
                        CosmeticsModule.EquippedSnapshot var11 = var15.equippedSnapshot();
                        var15.clearEquipped();
                        this.cosmeticUndoSnapshot = var11.hasAny() ? var11 : null;
                     }

                     this.config.save();
                  }
               }

               return true;
            case SEARCH:
               if (var7 == 0) {
                  this.searchFocused = true;
                  this.configNameFocused = false;
                  this.commitStringEdit();
               }

               return true;
            case CONFIG_NAME:
               if (var7 == 0) {
                  this.configNameFocused = true;
                  this.searchFocused = false;
                  this.commitStringEdit();
               }

               return true;
            case CONFIG_SAVE:
               if (var7 == 0 && !this.configNameBuffer.isBlank()) {
                  String var14 = this.configNameBuffer.trim().toLowerCase(Locale.ROOT);
                  if (this.config.saveProfile(this.configNameBuffer)) {
                     this.configAppearAt.put(var14, System.nanoTime());
                     this.invalidateConfigProfiles();
                     this.configNameBuffer = "";
                     this.configNameFocused = false;
                  }
               }

               return true;
            case CONFIG_LOAD:
               if (var7 == 0) {
                  this.config.loadProfile((String)var8.target());
               }

               return true;
            case CONFIG_FAVORITE:
               if (var7 == 0) {
                  String var13 = (String)var8.target();
                  this.config.toggleProfileFavorite(var13);
                  this.invalidateConfigProfiles();
               }

               return true;
            case CONFIG_DELETE:
               if (var7 == 0) {
                  String var10 = (String)var8.target();
                  this.configDeleteAt.putIfAbsent(var10, System.nanoTime());
               }

               return true;
            case PICKER_SV:
            case PICKER_HUE:
            case PICKER_ALPHA:
               if (var7 == 0) {
                  this.pickerDrag = var8.kind();
                  this.updatePicker(var8, var3, var5);
               }

               return true;
            case PICKER_HEX:
               if (var7 == 0) {
                  this.pickerHexFocused = true;
                  this.pickerHex = this.hexForColor(this.pickerTarget.get());
               }

               return true;
            default:
               return true;
         }
      } else {
         this.finishBinding(1000 + var7);
         return true;
      }
   }

   private static int withAlphaByte(int var0, int var1) {
      return Math.max(0, Math.min(255, var1)) << 24 | var0 & 16777215;
   }

   private List visibleSettings(Module var1) {
      ArrayList var2 = new ArrayList();

      for (Setting var4 : var1.getSettings()) {
         if (var4.isVisible()) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private void renderConfigs(float var1, float var2, float var3, float var4) {
      this.configDeleteAt.entrySet().removeIf(var1x -> {
         if (elapsedMs(var1x.getValue()) < 180L) {
            return false;
         }

         this.config.deleteProfile(var1x.getKey());
         this.configAppearAt.remove(var1x.getKey());
         this.invalidateConfigProfiles();
         return true;
      });
      ArrayList<ConfigManager.ProfileInfo> var5 = new ArrayList<>(this.configProfiles());
      String var6 = this.search.trim().toLowerCase(Locale.ROOT);
      if (!var6.isEmpty()) {
         var5.removeIf(var1x -> !var1x.name().toLowerCase(Locale.ROOT).contains(var6) && !var1x.author().toLowerCase(Locale.ROOT).contains(var6));
      }

      var5.sort((var0, var1x) -> {
         boolean var2x = var0.favorite();
         boolean var3x = var1x.favorite();
         if (var2x != var3x) {
            return var2x ? -1 : 1;
         } else {
            return String.CASE_INSENSITIVE_ORDER.compare(var0.name(), var1x.name());
         }
      });
      float var7 = this.viewTransition();
      float var8 = (1.0F - var7) * 12.0F * var3;
      float var9 = 235.5F * var3;
      float var10 = 8.0F * var3;
      float[] var11 = new float[]{var2 - this.scroll, var2 - this.scroll, var2 - this.scroll, var2 - this.scroll};

      for (Object recoveredElement2624 : var5) {
         ConfigManager.ProfileInfo var13 = (ConfigManager.ProfileInfo)recoveredElement2624;
         String var14 = var13.name();
         int var15 = minIndex(var11);
         float var16 = var1 + var15 * (var9 + var10);
         float var17 = var11[var15];
         Long var18 = this.configDeleteAt.get(var14);
         float var19 = var18 == null ? 0.0F : smoothstep(clamp((float)elapsedMs(var18) / 180.0F, 0.0F, 1.0F));
         Long var20 = this.configAppearAt.get(var14);
         float var21 = 1.0F;
         if (var20 != null) {
            var21 = smoothstep(clamp((float)elapsedMs(var20) / 220.0F, 0.0F, 1.0F));
            if (var21 >= 0.999F) {
               this.configAppearAt.remove(var14);
            }
         }

         float var22 = Math.max(0.0F, 1.0F - var19);
         float var23 = 68.0F * var3 * var22;
         if (var17 + Math.max(var23, 1.0F) >= var2 && var17 <= var2 + 642.0F * var3) {
            this.renderConfigCard(var13, var16, var17 + var8, var9, Math.max(var23, 1.0F), var3, var4 * var21 * var22 * var7, var19);
         }

         var11[var15] += var23 + 8.0F * var3 * var22;
      }

      float var26 = Math.max(Math.max(var11[0], var11[1]), Math.max(var11[2], var11[3])) + this.scroll;
      float var27 = Math.max(0.0F, var26 - var2 - 8.0F * var3);
      float var28 = 642.0F * var3;
      this.maxScroll = Math.max(0.0F, var27 - var28);
      this.targetScroll = clamp(this.targetScroll, 0.0F, this.maxScroll);
   }

   private float tabWidth(RecoveredVpClass.View var1, float var2) {
      String var3 = var1.name();
      float var4 = this.motionNamed("view:" + var3, var1 == this.selectedView ? 1.0F : 0.0F);
      float var5 = RecoveredMzClass.forWeight(500).getWidth(var1.displayLabel(), 11.0F * var2);
      float var6 = 51.0F * var2 + var5;
      return 38.0F * var2 + (var6 - 38.0F * var2) * var4;
   }

   public void extractCosmeticPreview(GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, float var7) {
      if (this.minecraft != null && this.minecraft.player != null) {
         RecoveredObClass.begin(var7, 0.0F);

         try {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
               var1, var2, var3, var4, var5, var6, 0.0F, (var2 + var4) * 0.5F, (var3 + var5) * 0.5F - 14.0F, this.minecraft.player
            );
         } finally {
            RecoveredObClass.end();
         }
      }
   }

   private RecoveredVrClass elementFor(Setting<?> var1) {
      return this.settingElements.computeIfAbsent(var1, RecoveredVtClass::create);
   }

   public boolean blocksMovementInput() {
      return this.embeddedInMenu
         || this.closing
         || this.searchFocused
         || this.configNameFocused
         || this.pickerHexFocused
         || this.editingString != null
         || this.bindingModule != null
         || this.bindingSetting != null;
   }

   private void renderModule(Module var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = this.motion(var1, var1.isEnabled() ? 1.0F : 0.0F);
      int var9 = mixColor(this.moduleDisabledColor(), this.moduleEnabledColor(), var8);
      float var10 = 16.0F * var6;
      RecoveredMfClass.rect(var2, var3, var4, var5).color(alpha(var9, var7)).radius(var10).draw();
      int var11 = mixColor(this.secondaryColor(), this.primaryColor(), var8);
      this.text(var2 + 16.0F * var6, var3 + 16.0F * var6, 12.0F, var1.getName(), var11, 500, var6, var7);
      float var12 = 20.0F * var6;
      float var13 = 12.0F * var6;
      float var14 = var2 + var4 - 16.0F * var6 - var12;
      float var15 = var3 + 17.0F * var6;
      String var16 = this.bindingModule == var1 ? "..." : this.localize(KeyInput.name(var1.getKeyBind()));
      int var17 = var1.getKeyBind() != -1 ? 1 : 0;
      if (var17 == 0 && this.bindingModule != var1) {
         var16 = this.localize("n/a");
      }

      float var18 = RecoveredMzClass.forWeight(500).getWidth(var16, 10.0F * var6);
      float var19 = var17 != 0 ? 14.0F * var6 : 0.0F;
      float var20 = Math.max(27.0F * var6, var18 + 12.0F * var6 + var19);
      float var21 = 20.0F * var6;
      float var22 = var14 - 8.0F * var6 - var20;
      float var23 = var3 + 13.0F * var6;
      String var24 = var1.getName();
      float var25 = this.motionNamed("module-bind:" + var24, this.bindingModule == var1 ? 1.0F : 0.0F);
      int var26 = var17 != 0 ? this.trackColor() : this.surfaceColor();
      int var27 = var17 != 0 ? this.accentColor() : this.fieldColor();
      int var28 = mixColor(var26, var27, var8);
      if (var25 > 0.0F) {
         var28 = mixColor(var28, var17 != 0 ? this.accentColor() : this.trackColor(), var25);
      }

      RecoveredMfClass.rect(var22, var23, var20, var21).color(alpha(var28, var7)).radius(8.0F * var6).draw();
      float var29 = var18 + var19;
      float var30 = var22 + (var20 - var29) * 0.5F;
      int var31 = var17 != 0 ? this.secondaryColor() : this.tertiaryColor();
      int var32 = var17 != 0 ? this.primaryColor() : this.secondaryColor();
      int var33 = mixColor(var31, var32, var8);
      if (var25 > 0.0F) {
         var33 = mixColor(var33, var17 != 0 ? this.primaryColor() : this.secondaryColor(), var25);
      }

      this.text(var30, var23 + 4.0F * var6, 10.0F, var16, var33, 500, var6, var7);
      if (var17 != 0) {
         this.csIconCentered(
            var30 + var18 + 4.0F * var6,
            var23,
            10.0F * var6,
            var21,
            10.0F,
            "\ue004",
            mixColor(this.tertiaryColor(), this.primaryColor(), Math.max(var8, var25)),
            var6,
            var7
         );
      }

      RecoveredMfClass.rect(var14, var15, var12, var13)
         .color(alpha(mixColor(this.togglerOffColor(), this.accentColor(), var8), var7))
         .radius(512.0F * var6)
         .draw();
      float var34 = 8.0F * var6;
      float var35 = var14 + 2.0F * var6 + (var12 - 4.0F * var6 - var34) * var8;
      RecoveredMfClass.rect(var35, var15 + 2.0F * var6, var34, var34)
         .color(alpha(mixColor(this.quaternaryColor(), this.primaryColor(), var8), var7))
         .radius(512.0F * var6)
         .draw();
      this.drawDescription(
         this.localize(var1.getDescription()),
         var2 + 16.0F * var6,
         var3 + 38.0F * var6,
         var4 - 32.0F * var6,
         var6,
         var7,
         mixColor(this.tertiaryColor(), this.secondaryColor(), var8)
      );
      float var36 = this.moduleHeaderRawHeight(var1);
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.MODULE, var1, (String)null, var2, var3, var4, var36 * var6, null));
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.KEYBIND, var1, (String)null, var22, var23, var20, var21, null));
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.MODULE, var1, (String)null, var14, var15 - 4.0F * var6, var12, 20.0F * var6, null));
      List var37 = this.visibleSettings(var1);
      int var38 = this.isInterface(var1) ? 6 : 0;
      if (!var37.isEmpty() || var38 != 0) {
         float var39 = var3 + var36 * var6;
         RecoveredMfClass.rect(var2 + var6, var39, var4 - 2.0F * var6, Math.max(0.5F, var6)).color(alpha(this.fieldColor(), var7)).draw();
         float var40 = var2 + 16.0F * var6;
         float var41 = var4 - 32.0F * var6;
         float var42 = var39 + 17.0F * var6;

         for (int var43 = 0; var43 < var37.size(); var43++) {
            Setting var44 = (Setting)var37.get(var43);
            float var45 = this.settingRawHeight(var44) * var6;
            RecoveredMfClass.pushScissor(var40, var42 - 8.0F * var6, var41, var45 + 8.0F * var6);

            try {
               this.elementFor(var44).render(this, var40, var42, var41, var6, var7, null, var8);
            } finally {
               RecoveredMfClass.popScissor();
            }

            var42 += var45;
            int var46 = var43 >= var37.size() - 1 && var38 <= 0 ? 0 : 1;
            if (var46 != 0) {
               var42 += 12.0F * var6;
            }
         }

         if (var38 > 0) {
            this.renderThemePresets(var40, var42, var41, var6, var7);
            var42 += (this.themePresetsRawHeight() + 12.0F) * var6;
            String[] var50 = new String[]{"Accent", "Text", "Secondary", "Tertiary", "HUD Background", "GUI Background"};

            for (int var51 = 1; var51 <= 6; var51++) {
               this.renderThemeColorRow(var51, var50[var51 - 1], var40, var42, var41, var6, var7, var8);
               var42 += 28.0F * var6;
               if (var51 < 6) {
                  var42 += 12.0F * var6;
               }
            }
         }
      }
   }

   @Override
   public void addHit(RecoveredUoClass var1, Object var2, String var3, float var4, float var5, float var6, float var7, Object var8) {
      this.regions.add(new RecoveredUpClass(var1, var2, var3, var4, var5, var6, var7, null));
   }

   public boolean menuHit(double var1, double var3) {
      return this.findRegion(var1, var3) != null || this.isOverGui(var1, var3);
   }

   private float cosmeticCardAppearance(String var1, boolean var2) {
      String var3 = "cosmetic-appear:" + var1;
      this.namedStates.computeIfAbsent(var3, var0 -> new RecoveredVpClass.MotionState(0.0F));
      return this.motionNamed(var3, var2 ? 1.0F : 0.0F);
   }

   @Override
   public void toggleDropdown(Setting var1) {
      this.openDropdown = this.openDropdown == var1 ? null : var1;
   }

   private float viewTransition() {
      if (this.viewChangedAt == 0L) {
         return 1.0F;
      }

      float var1 = clamp((float)elapsedMs(this.viewChangedAt) / 250.0F, 0.0F, 1.0F);
      if (var1 >= 1.0F) {
         this.viewChangedAt = 0L;
      }

      return smoothstep(var1);
   }

   public enum DockSide {
      LEFT,
      BOTTOM,
      TOP,
      RIGHT;

      DockSide() {
      }
   }

   public static final class MotionState {
      private float value;
      private int frame = -1;

      private MotionState(float var1) {
         this.value = var1;
      }

      private void update(float var1, float var2, int var3) {
         if (this.frame != var3) {
            this.frame = var3;
            float var4 = 1.0F - (float)Math.exp(-14.0F * var2);
            this.value = this.value + (var1 - this.value) * var4;
            if (Math.abs(var1 - this.value) < 5.0E-4F) {
               this.value = var1;
            }
         }
      }
   }

   public interface PickerTarget {
      int get();

      void set(int var1);

      boolean hasAlpha();
   }

   public static final class SettingPickerTarget implements RecoveredVpClass.PickerTarget {
      private final ColorSetting setting;

      @Override
      public boolean hasAlpha() {
         return this.setting.hasAlpha();
      }

      @Override
      public void set(int var1) {
         this.setting.set(var1);
      }

      @Override
      public int get() {
         return this.setting.get();
      }

      private SettingPickerTarget(RecoveredVpClass param1, ColorSetting nullx) {
         Objects.requireNonNull(param1);
         super();
         this.setting = nullx;
      }
   }

   public static final class ThemeSlotPickerTarget implements RecoveredVpClass.PickerTarget {
      private final RecoveredVpClass this$0;
      private final int slot;

      @Override
      public int get() {
         return this.this$0.themes.slot(this.slot);
      }

      private ThemeSlotPickerTarget(RecoveredVpClass param1, int nullx) {
         Objects.requireNonNull(param1);
         this.this$0 = param1;
         super();
         this.slot = nullx;
      }

      @Override
      public void set(int var1) {
         this.this$0.themes.setSlot(this.slot, var1);
      }

      @Override
      public boolean hasAlpha() {
         return this.slot != 1;
      }
   }

   public enum View {
      PLAYER("Player", "\ue00c", Category.PLAYER),
      AUTOBUY("Autobuy", "\ue002", (Category)null),
      MISC("Misc", "\ue009", Category.MISC),
      COMBAT("Combat", "\ue005", Category.COMBAT),
      COSMETICS("Cosmetics", "\ue007", (Category)null),
      CONFIGS("Configs", "\ue006", (Category)null),
      RENDER("Render", "\ue00d", Category.RENDER),
      MOVEMENT("Movement", "\ue00a", Category.MOVEMENT);

      private final String label;
      private final String icon;
      private final Category category;

      View(String nullxx, String nullxxx, Category nullxxxx) {
         this.label = nullxx;
         this.icon = nullxxx;
         this.category = nullxxxx;
      }

      private static RecoveredVpClass.View[] $values() {
         return new RecoveredVpClass.View[]{COMBAT, MOVEMENT, RENDER, PLAYER, MISC, AUTOBUY, CONFIGS, COSMETICS};
      }

      private String displayLabel() {
         return this.category == null ? RecoveredUuClass.text(this.label) : this.label;
      }
   }
}
