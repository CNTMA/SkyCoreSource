package ru.skycore.ui.recovered;

import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.skycore.config.ConfigManager;
import ru.skycore.input.KeyInput;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.CosmeticsModule;
import ru.skycore.module.render.TargetESPModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMoClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredPeClass;
import ru.skycore.recovered.RecoveredPkClass;
import ru.skycore.recovered.RecoveredUhClass;
import ru.skycore.recovered.RecoveredUlClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredUwClass;
import ru.skycore.recovered.RecoveredVlClass;
import ru.skycore.recovered.RecoveredVmClass;
import ru.skycore.recovered.RecoveredVnClass;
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
import ru.skycore.ui.hud.HudPanelStyle;
import ru.skycore.ui.hud.WatermarkHud;

public final class RecoveredVkClass extends Screen implements RecoveredVmClass.Context {
   private RecoveredVlClass pickerDrag;
   private long cosmeticNavChangedAt;
   private static final float CARD_GAP = 10.0F;
   private static final String TARGET_ESP = "target_esp";
   private boolean closing;
   private float contentW;
   private final Map<String, RecoveredVkClass.ValueTransition> valueTransitions;
   private long pickerAnimationAt;
   private static final float COL_GAP = 10.0F;
   private float dragOffsetX;
   private static final float CARD_PAD = 14.0F;
   private static final long PICKER_OPEN_MS = 180L;
   private static float windowOffsetY;
   private float cosmeticCatalogWidth;
   private static final long OPEN_MS = 300L;
   private float cosmeticPreviewAmount;
   private String themeNameBuffer;
   private String previousBreadcrumbGlyph;
   private static final float PAD = 14.0F;
   private boolean searchFocused;
   private String pickerHex;
   private final Map<EntityRenderState, RecoveredVkClass.CosmeticPreviewRequest> cosmeticStates;
   private static final float TOPBAR = 56.0F;
   private long lastFrame;
   private float pickerValue;
   private String previousBreadcrumbTitle;
   private float scrollVelocity;
   private final ThemeManager themes;
   private double mouseY;
   private final List<GuiEntityRenderer> cosmeticRendererPool;
   private final Map<String, RecoveredVkClass.Motion> motions;
   private float renderedScroll;
   private static final float COSMETIC_FOOTER_H = 36.0F;
   private float cosmeticPreviewRotationTarget;
   private Module bindingModule;
   private boolean pickerHexFocused;
   private float closingFrom;
   private boolean cosmeticPreviewOpen;
   private static final float WIDTH = 860.0F;
   private float cosmeticPreviewRotation;
   private NumberSetting activeSlider;
   private Object expandedCosmetic;
   private String cosmeticNav;
   private Setting<?> openDropdown;
   private static final float HEIGHT = 560.0F;
   private boolean cosmeticsPage;
   private RecoveredVkClass.PickerTarget pickerTarget;
   private final Map<String, Float> espCardTimes;
   private float maxScroll;
   private static final long PAGE_TRANSITION_MS = 230L;
   private float pickerSaturation;
   private float outgoingScroll;
   private final long openedAt;
   private float delta;
   private String breadcrumbGlyph;
   private String stringBuffer;
   private RecoveredVkClass.ContentPage outgoingPage;
   private float contentY;
   private RemotePlayer cosmeticPlayer;
   private static final Identifier AVATAR = RecoveredPkClass.TEXTURE;
   private static final Object THEMES_PAGE = new Object();
   private final RecoveredUwClass cosmetica;
   private RecoveredVkClass.Region activeSliderRegion;
   private static final long PICKER_CLOSE_MS = 150L;
   private boolean themeNameFocused;
   private boolean themesPage;
   private static final long VALUE_TRANSITION_MS = 150L;
   private String breadcrumbTitle;
   private static boolean lastThemesPage;
   private long breadcrumbChangedAt;
   private float outgoingOpacity;
   private static final float RADIUS = 16.0F;
   private float pickerAlpha;
   private float dragOffsetY;
   private boolean pickerClosing;
   private static final float CARD_W = 380.0F;
   private int frame;
   private float scroll;
   private float pickerHue;
   private static final float PICKER_W = 200.0F;
   private double mouseX;
   private float contentX;
   private final ConfigManager config;
   private final ModuleRegistry modules;
   private KeybindSetting bindingSetting;
   private StringSetting editingString;
   private final List<RecoveredVkClass.CosmeticPreviewRequest> cosmeticPreviews;
   private static float windowOffsetX;
   private float contentH;
   private static final float SIDEBAR = 62.0F;
   private static final float COSMETIC_PREVIEW_W = 258.0F;
   private long closingAt;
   private static final Object COSMETICS_PAGE = new Object();
   private RecoveredVkClass.ContentPage page;
   private static final Object LOGO_BUTTON = new Object();
   private static final long CLOSE_MS = 220L;
   private boolean cosmeticPreviewDragging;
   private float pickerX;
   private static final Object SEARCH_PAGE = new Object();
   private static final Object BINDS_PAGE = new Object();
   private int contentHitStart;
   private float pickerY;
   private final List<RecoveredVkClass.Region> regions = new ArrayList<>();
   private Category category;
   private static final Object LANGUAGE_BUTTON = new Object();
   private float targetScroll;
   private int contentHitEnd;
   private final ClickGUIModule clickGui;
   private static final String[] THEME_SLOTS = new String[]{"Brand", "Text", "Secondary", "Tertiary", "Background HUD", "Background ClickGui"};
   private boolean suppressContentInput;
   private static Category lastCategory = Category.COMBAT;
   private static final Set<Module> COLLAPSED = Collections.newSetFromMap(new IdentityHashMap<>());
   private static final Identifier BARITONE_SKIN = Identifier.parse("skycore:textures/entity/baritone_preview.png");
   private String search;
   private static final PlayerSkin PREVIEW_SKIN = new PlayerSkin(new ResourceTexture(BARITONE_SKIN, BARITONE_SKIN), null, null, PlayerModelType.SLIM, false);
   private final Map<EntityRenderState, GuiEntityRenderer> cosmeticRenderers;
   private final Map<String, RecoveredPeClass> espPreviews;
   private boolean draggingWindow;
   private static final float CONTENT_INSET = 7.0F;
   private long pageChangedAt;
   private static final long BREADCRUMB_DRUM_MS = 220L;

   public float catalogPreviewOpacity(EntityRenderState var1) {
      RecoveredVkClass.CosmeticPreviewRequest var2 = this.cosmeticStates.get(var1);
      return var2 == null ? 1.0F : var2.opacity();
   }

   private String hexForColor(int var1) {
      return this.pickerTarget != null && !this.pickerTarget.hasAlpha()
         ? String.format(Locale.ROOT, "%06X", var1 & 16777215)
         : String.format(Locale.ROOT, "%08X", var1);
   }

   private void renderCosmeticPlayerCard(
      Object var1, String var2, boolean var3, int var4, int var5, float var6, float var7, float var8, float var9, float var10, float var11, float var12
   ) {
      int var13 = var4 / var5;
      int var14 = var4 % var5;
      float var15 = this.cosmeticNavChangedAt == 0L ? 1.0F : RecoveredVnClass.clamp((float)(this.lastFrame - this.cosmeticNavChangedAt) / 3.0E8F, 0.0F, 1.0F);
      float var16 = this.suppressContentInput ? 1.0F : Math.min(this.pageProgress(), var15);
      float var17 = Math.min(var4 * 0.045F, 0.36F);
      float var18 = smoothstep(RecoveredVnClass.clamp((var16 - var17) / Math.max(0.01F, 1.0F - var17), 0.0F, 1.0F));
      float var19 = var6 + var14 * (var8 + var10) + (var14 - 1) * 7.0F * var11 * (1.0F - var18);
      float var20 = var7 + var13 * (var9 + var10) + 18.0F * var11 * (1.0F - var18);
      ScreenRectangle var21 = RecoveredMfClass.activeScissor();
      if (var21 != null && !(var20 + var9 < var21.top()) && !(var20 > var21.bottom())) {
         boolean var22 = this.hovered(var19, var20, var8, var9);
         float var23 = RecoveredVnClass.clamp(this.motion("cosmetic-card:" + var1.hashCode(), var22 ? 1.0F : 0.0F), 0.0F, 1.0F);
         float var24 = RecoveredVnClass.clamp(this.motion("cosmetic-selected:" + var1.hashCode(), var3 ? 1.0F : 0.0F), 0.0F, 1.0F);
         var20 -= var23 * 3.0F * var11;
         RecoveredVnClass.glass(
            var19,
            var20,
            var8,
            var9,
            14.0F * var11,
            RecoveredVnClass.mix(184549375, 452984831, var23),
            RecoveredVnClass.alpha(this.accent(), 0.15F),
            var24,
            RecoveredVnClass.mix(234881023, 654311423, var23),
            RecoveredVnClass.alpha(this.accent(), 0.75F),
            false,
            var11,
            var12 * var18
         );
         float var25 = var19 + 8.0F * var11;
         float var26 = var20 + 8.0F * var11;
         float var27 = var8 - 16.0F * var11;
         float var28 = var9 - 42.0F * var11;
         RecoveredMfClass.rect(var25, var26, var27, var28).color(RecoveredVnClass.alpha(268435456, var12 * var18)).radius(11.0F * var11).draw();
         RecoveredMfClass.rect(var25 + var27 * 0.22F, var26 + var28 - 11.0F * var11, var27 * 0.56F, 1.5F * var11)
            .color(RecoveredVnClass.alpha(this.accent(), var12 * var18 * (0.16F + var24 * 0.18F)))
            .radius(2.0F * var11)
            .draw();
         if (var18 > 0.02F && var12 * var18 > 0.01F) {
            int var29 = Math.round(var25 + 3.0F * var11);
            int var30 = Math.round(var26 + 3.0F * var11);
            int var31 = Math.round(var25 + var27 - 3.0F * var11);
            int var32 = Math.round(var26 + var28 - 3.0F * var11);
            int var33 = Math.max(var29, var21.left());
            int var34 = Math.max(var30, var21.top());
            int var35 = Math.min(var31, var21.right());
            int var36 = Math.min(var32, var21.bottom());
            if (var35 > var33 && var36 > var34 && var31 > var29 && var32 > var30) {
               float var37 = var1 instanceof RecoveredVkClass.EspEntry var38 ? (var38.name().equals("Deadheads") ? 5.2F : 2.8F) : 2.0F;
               if (var1 instanceof RecoveredUwClass.Entry var45 && var45.category().equals("wings")) {
                  var37 = 3.6F;
               }

               float var46 = Math.max(1.0F, Math.min(var27 * 0.88F / var37, var28 * 0.43F)) * (0.8F + 0.2F * var18);
               float var39 = (float)(this.lastFrame - this.openedAt) / 1.0E9F;
               int var40 = var1 instanceof RecoveredUwClass.Entry var41 && (var41.category().equals("wings") || var41.category().equals("backpacks")) ? 1 : 0;
               float var47 = (var40 != 0 ? 145.0F : 18.0F) + 9.0F * (float)Math.sin(var39 * 0.85F + var4 * 0.17F) + 15.0F * var23;
               float var42 = -1.0F;
               if (var1 instanceof RecoveredVkClass.EspEntry var43) {
                  var42 = this.espCardTimes.getOrDefault(var43.name(), 0.0F);
                  if (var22) {
                     var42 += this.delta;
                  }

                  this.espCardTimes.put(var43.name(), var42);
                  var47 = 18.0F + 9.0F * (float)Math.sin(var42 * 0.85F + var4 * 0.17F);
               }

               this.cosmeticPreviews
                  .add(
                     new RecoveredVkClass.CosmeticPreviewRequest(
                        var1, var29, var30, var31, var32, var33, var34, var35, var36, var46, var47, var12 * var18, var42
                     )
                  );
            }
         }

         RecoveredVnClass.text(
            var19 + 10.0F * var11,
            var20 + var9 - 18.0F * var11,
            9.5F * var11,
            RecoveredVnClass.ellipsize(var2, 9.5F * var11, 600, var8 - 34.0F * var11),
            this.primary(),
            600,
            var12 * var18
         );
         if (var24 > 0.01F) {
            RecoveredVnClass.icon(
               RecoveredMzClass.clickGuiIcons(),
               "n",
               var19 + var8 - 15.0F * var11,
               var20 + var9 - 17.0F * var11,
               (9.0F + 2.0F * var24) * var11,
               this.accent(),
               var12 * var18 * var24
            );
         }

         this.hit(RecoveredVlClass.COSMETIC, var1, null, var19, var20, var8, var9);
      }
   }

   private int currentPickerRgb() {
      return Color.HSBtoRGB(this.pickerHue, this.pickerSaturation, this.pickerValue) & 16777215;
   }

   private void closePicker() {
      if (this.pickerTarget != null && !this.pickerClosing) {
         if (this.pickerHexFocused) {
            this.commitPickerHex();
         }

         this.pickerClosing = true;
         this.pickerAnimationAt = System.nanoTime();
         this.pickerDrag = null;
         this.config.save();
      }
   }

   public void init() {
      this.cancelPointer();
   }

   private float renderThemesPage(float var1, float var2, float var3, float var4, float var5) {
      float var6 = var2;
      float var7 = 10.0F * var4;
      RecoveredVnClass.text(var1 + 2.0F * var4, var6 + 6.0F * var4, var7, RecoveredUuClass.text("Themes"), this.tertiary(), 600, var5);
      var6 += 20.0F * var4;
      List<Theme> var8 = this.themes.themes();
      byte var9 = 3;
      float var10 = 10.0F * var4;
      float var11 = (var3 - var10 * (var9 - 1)) / var9;
      float var12 = 44.0F * var4;

      for (int var13 = 0; var13 < var8.size(); var13++) {
         Theme var14 = var8.get(var13);
         float var15 = var1 + var13 % var9 * (var11 + var10);
         float var16 = var6 + var13 / var9 * (var12 + var10);
         boolean var17 = this.themes.currentId().equalsIgnoreCase(var14.id());
         float var18 = RecoveredVnClass.clamp(this.motion("theme:" + var14.id(), var17 ? 1.0F : 0.0F), 0.0F, 1.0F);
         boolean var19 = this.hovered(var15, var16, var11, var12);
         float var20 = RecoveredVnClass.clamp(this.motion("theme-hover:" + var14.id(), var19 ? 1.0F : 0.0F), 0.0F, 1.0F);
         RecoveredVnClass.glass(
            var15,
            var16,
            var11,
            var12,
            11.0F * var4,
            RecoveredVnClass.mix(184549375, 452984831, var20),
            RecoveredVnClass.alpha(this.accent(), 0.12F),
            var18,
            RecoveredVnClass.mix(234881023, 654311423, var20),
            RecoveredVnClass.alpha(this.accent(), 0.6F),
            false,
            var4,
            var5
         );
         float var21 = 14.0F * var4;
         RecoveredMfClass.rect(var15 + 14.0F * var4, var16 + (var12 - var21) * 0.5F, var21, var21)
            .color(RecoveredVnClass.alpha(var14.accent() | 0xFF000000, var5))
            .radius(var21 * 0.5F)
            .draw();
         String var22 = this.themes.isBuiltin(var14.id()) ? RecoveredUuClass.text(var14.name()) : var14.name();
         float var23 = 11.0F * var4;
         RecoveredVnClass.text(
            var15 + 36.0F * var4,
            var16 + var12 * 0.5F,
            var23,
            RecoveredVnClass.ellipsize(var22, var23, 600, var11 - 48.0F * var4),
            RecoveredVnClass.mix(this.secondary(), this.primary(), var18),
            600,
            var5
         );
         this.hit(RecoveredVlClass.THEME, var14, var14.id(), var15, var16, var11, var12);
      }

      int var34 = (var8.size() + var9 - 1) / var9;
      var6 += var34 * var12 + Math.max(0, var34 - 1) * var10 + 18.0F * var4;
      RecoveredVnClass.text(var1 + 2.0F * var4, var6 + 6.0F * var4, var7, RecoveredUuClass.text("Colors"), this.tertiary(), 600, var5);
      var6 += 20.0F * var4;
      boolean var35 = this.themes.isBuiltin(this.themes.currentId());
      float var36 = 32.0F * var4;
      float var37 = THEME_SLOTS.length * var36 + 12.0F * var4 + (var35 ? 24.0F * var4 : 0.0F);
      RecoveredVnClass.glass(var1, var6, var3, var37, 14.0F * var4, 150994943, 150994943, 0.0F, 234881023, 234881023, false, var4, var5);
      float var38 = var6 + 6.0F * var4;

      for (int var39 = 0; var39 < THEME_SLOTS.length; var39++) {
         int var41 = var39 + 1;
         float var43 = var38 + var36 * 0.5F;
         int var45 = var35 && var41 != 6 ? 0 : 1;
         float var47 = var45 != 0 ? var5 : var5 * 0.55F;
         int var49 = var45 != 0 && this.hovered(var1, var38, var3, var36) ? 1 : 0;
         if (var49 != 0) {
            RecoveredMfClass.rect(var1 + 4.0F * var4, var38, var3 - 8.0F * var4, var36)
               .color(RecoveredVnClass.alpha(150994943, var5))
               .radius(8.0F * var4)
               .draw();
         }

         RecoveredVnClass.text(var1 + 14.0F * var4, var43, 11.0F * var4, RecoveredUuClass.text(THEME_SLOTS[var39]), this.primary(), 500, var47);
         int var24 = this.themes.slot(var41);
         String var25 = "#" + String.format(Locale.ROOT, var41 == 1 ? "%06X" : "%08X", var41 == 1 ? var24 & 16777215 : var24);
         float var26 = 13.0F * var4;
         float var27 = var1 + var3 - 14.0F * var4 - var26;
         RecoveredVnClass.textRight(var27 - 10.0F * var4, var43, 10.0F * var4, var25, this.secondary(), 500, var47);
         RecoveredMfClass.rect(var27, var43 - var26 * 0.5F, var26, var26)
            .color(RecoveredVnClass.alpha(var24 | 0xFF000000, var47))
            .border(RecoveredVnClass.line(var4) * 1.5F, RecoveredVnClass.alpha(1090519039, var47))
            .radius(var26 * 0.5F)
            .draw();
         if (var45 != 0) {
            this.hit(RecoveredVlClass.THEME_SLOT, var41, null, var1, var38, var3, var36);
         }

         var38 += var36;
      }

      if (var35) {
         RecoveredVnClass.text(
            var1 + 14.0F * var4,
            var38 + 10.0F * var4,
            9.5F * var4,
            RecoveredUuClass.text("Create a preset below to edit other colors"),
            this.tertiary(),
            500,
            var5
         );
      }

      var6 += var37 + 18.0F * var4;
      RecoveredVnClass.text(var1 + 2.0F * var4, var6 + 6.0F * var4, var7, RecoveredUuClass.text("New preset"), this.tertiary(), 600, var5);
      var6 += 20.0F * var4;
      float var40 = 32.0F * var4;
      float var42 = var40;
      float var44 = var3 - var42 - 8.0F * var4;
      float var46 = RecoveredVnClass.clamp(this.motion("theme-name-hover", this.hovered(var1, var6, var44, var40) ? 1.0F : 0.0F), 0.0F, 1.0F);
      float var48 = RecoveredVnClass.clamp(this.motion("theme-name-focus", this.themeNameFocused ? 1.0F : 0.0F), 0.0F, 1.0F);
      RecoveredVnClass.glass(
         var1,
         var6,
         var44,
         var40,
         8.0F * var4,
         184549375,
         452984831,
         Math.max(var46, var48),
         234881023,
         RecoveredVnClass.mix(654311423, RecoveredVnClass.alpha(this.accent(), 0.6F), var48),
         false,
         var4,
         var5
      );
      float var50 = var6 + var40 * 0.5F;
      float var51 = 10.5F * var4;
      if (this.themeNameBuffer.isEmpty() && !this.themeNameFocused) {
         RecoveredVnClass.text(var1 + 12.0F * var4, var50, var51, RecoveredUuClass.text("Name..."), this.tertiary(), 500, var5);
      } else {
         String var52 = RecoveredVnClass.tail(
            this.themeNameBuffer + (this.themeNameFocused && this.caretVisible() ? "_" : ""), var51, 500, var44 - 24.0F * var4
         );
         RecoveredVnClass.text(var1 + 12.0F * var4, var50, var51, var52, this.primary(), 500, var5);
      }

      this.hit(RecoveredVlClass.THEME_NAME, this, null, var1, var6, var44, var40);
      float var53 = var1 + var44 + 8.0F * var4;
      boolean var54 = this.hovered(var53, var6, var42, var40);
      RecoveredMfClass.rect(var53, var6, var42, var40)
         .color(RecoveredVnClass.alpha(var54 ? this.accent() : RecoveredVnClass.alpha(this.accent(), 0.8F), var5))
         .radius(8.0F * var4)
         .draw();
      RecoveredVnClass.textCenter(var53 + var42 * 0.5F, var50, 15.0F * var4, "+", -15855855, 600, var5);
      this.hit(RecoveredVlClass.THEME_ADD, this, null, var53, var6, var42, var40);
      var6 += var40;
      return (var6 - var2) / var4;
   }

   private void cancelPointer() {
      this.cosmeticPreviewDragging = false;
      this.draggingWindow = false;
      this.activeSlider = null;
      this.activeSliderRegion = null;
      this.pickerDrag = null;
   }

   public void tick() {
      if (this.minecraft != null) {
         if (!this.minecraft.isWindowActive()) {
            this.cancelPointer();
         }

         if (!this.closing && !this.clickGui.usesImprovedInterface()) {
            this.startClose();
            this.minecraft.setScreenAndShow(RecoveredUlClass.create(this.modules, this.themes, this.config, this.clickGui));
         }
      }
   }

   private TargetESPModule espModule() {
      return this.modules.get(TargetESPModule.class).orElseThrow();
   }

   private void commitPickerHex() {
      this.pickerHexFocused = false;
      if (this.pickerTarget != null) {
         try {
            String var1 = this.pickerHex.replace("#", "").trim();
            if (var1.isEmpty()) {
               return;
            }

            long var2 = Long.parseUnsignedLong(var1, 16);
            int var4 = var1.length() <= 6 ? 0xFF000000 | (int)var2 : (int)var2;
            this.pickerTarget.set(var4);
            int var5 = this.pickerTarget.get();
            float[] var6 = Color.RGBtoHSB(var5 >> 16 & 0xFF, var5 >> 8 & 0xFF, var5 & 0xFF, null);
            this.pickerHue = var6[0];
            this.pickerSaturation = var6[1];
            this.pickerValue = var6[2];
            this.pickerAlpha = (var5 >>> 24 & 0xFF) / 255.0F;
            this.config.save();
         } catch (NumberFormatException var7) {
         }
      }
   }

   public boolean keyPressed(KeyEvent var1) {
      int var2 = var1.key();
      if (this.bindingModule == null && this.bindingSetting == null) {
         if (this.pickerHexFocused) {
            if (var2 == 256) {
               this.pickerHexFocused = false;
            } else if (var2 == 257 || var2 == 335) {
               this.commitPickerHex();
            } else if (var2 == 259 && !this.pickerHex.isEmpty()) {
               this.pickerHex = this.pickerHex.substring(0, this.pickerHex.length() - 1);
            }

            return true;
         } else if (this.editingString != null) {
            if (var2 == 256) {
               this.editingString = null;
               this.stringBuffer = "";
            } else if (var2 == 257 || var2 == 335) {
               this.commitStringEdit();
            } else if (var2 == 259 && !this.stringBuffer.isEmpty()) {
               this.stringBuffer = this.stringBuffer.substring(0, this.stringBuffer.length() - 1);
            }

            return true;
         } else if (this.themeNameFocused) {
            if (var2 == 256) {
               this.themeNameFocused = false;
            } else if (var2 == 257 || var2 == 335) {
               this.addThemePreset();
            } else if (var2 == 259 && !this.themeNameBuffer.isEmpty()) {
               this.themeNameBuffer = this.themeNameBuffer.substring(0, this.themeNameBuffer.length() - 1);
            }

            return true;
         } else if (!this.searchFocused) {
            if (var2 == 70 && this.isControlDown()) {
               this.searchFocused = true;
               return true;
            } else if (var2 != 256 && var2 != this.clickGui.getKeyBind()) {
               return super.keyPressed(var1);
            } else if (this.cosmeticPreviewOpen) {
               this.closeCosmeticPreview();
               return true;
            } else if (this.openDropdown != null) {
               this.openDropdown = null;
               return true;
            } else if (this.pickerTarget != null && !this.pickerClosing) {
               this.closePicker();
               return true;
            } else {
               this.startClose();
               return true;
            }
         } else {
            if (var2 == 256) {
               if (this.search.isEmpty()) {
                  this.searchFocused = false;
               } else {
                  this.setSearch("");
               }
            } else if (var2 == 257 || var2 == 335) {
               this.searchFocused = false;
            } else if (var2 == 259 && !this.search.isEmpty()) {
               this.setSearch(this.search.substring(0, this.search.offsetByCodePoints(this.search.length(), -1)));
            }

            return true;
         }
      } else {
         this.finishBinding(var2 != 256 && var2 != 261 ? var2 : -1);
         return true;
      }
   }

   private void releaseEspPreviews() {
      this.espPreviews.values().forEach(RecoveredPeClass::close);
      this.espPreviews.clear();
      this.espCardTimes.clear();
   }

   @Override
   public boolean sliderActive(Setting<?> var1) {
      return this.activeSlider == var1;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   private float renderModulesPage(List<Module> var1, float var2, float var3, float var4, float var5, float var6) {
      if (var1.isEmpty()) {
         float var23 = this.contentY + this.contentH * 0.5F;
         RecoveredVnClass.textCenter(
            this.contentX + this.contentW * 0.5F,
            var23 + 8.0F * (1.0F - var6) * var4,
            11.0F * var4,
            RecoveredUuClass.text("Nothing found"),
            this.tertiary(),
            500,
            var5 * var6
         );
         return 0.0F;
      }

      float[] var7 = new float[2];
      float[] var8 = new float[2];
      float var9 = this.contentY;
      float var10 = this.contentY + this.contentH;

      for (int var11 = 0; var11 < var1.size(); var11++) {
         Module var12 = var1.get(var11);
         int var13 = var7[0] <= var7[1] ? 0 : 1;
         float var14 = this.cardHeight(var12);
         float var15 = Math.min(var11 / 2 * 0.075F, 0.3F);
         float var16 = RecoveredVnClass.clamp((var6 - var15) / (1.0F - var15), 0.0F, 1.0F);
         float var17 = (this.contentW / var4 - 28.0F - 10.0F) * 0.5F;
         float var18 = var2 + var13 * (var17 + 10.0F) * var4;
         float var19 = var3 + (var8[var13] + 12.0F * (1.0F - var16)) * var4;
         if (var16 > 0.002F && var19 + var14 * var4 >= var9 && var19 <= var10) {
            this.renderCard(var12, var18, var19, var17 * var4, var14 * var4, var4, var5 * var16);
         }

         var7[var13] += this.headerHeight(var12) + 10.0F;
         var8[var13] += var14 + 10.0F;
      }

      return Math.max(var8[0], var8[1]) - 10.0F;
   }

   @Override
   public int accent() {
      return this.themes.accent();
   }

   public void onClose() {
      this.startClose();
   }

   private void updateSlider(RecoveredVkClass.Region var1, double var2) {
      ((NumberSetting)var1.target).setRatio((var2 - var1.x) / Math.max(1.0F, var1.w));
   }

   private float headerHeight(Module var1) {
      return this.hasDescription(var1) ? 50.0F : 40.0F;
   }

   private void updateScrollMotion() {
      float var1 = RecoveredVnClass.clamp(this.delta, 0.004166667F, 0.05F);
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

   private void setSearch(String var1) {
      if (!this.search.equals(var1)) {
         this.search = var1;
         this.targetScroll = 0.0F;
         this.openDropdown = null;
         this.invalidateContentHits();
      }
   }

   private RecoveredVkClass.Region findRegion(double var1, double var3) {
      for (int var5 = this.regions.size() - 1; var5 >= 0; var5--) {
         RecoveredVkClass.Region var6 = this.regions.get(var5);
         if (contains(var1, var3, var6.x, var6.y, var6.w, var6.h)
            && !(var6.target instanceof Setting var7 && !var7.isVisible())
            && (var6.value == null || var6.kind != RecoveredVlClass.MODE && var6.kind != RecoveredVlClass.MULTI || var6.target == this.openDropdown)) {
            return var6;
         }
      }

      return null;
   }

   public void extractRenderState(final GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.mouseX = var2;
      this.mouseY = var3;
      this.cosmeticPreviews.clear();
      this.cosmeticStates.clear();
      this.cosmeticRenderers.clear();
      this.renderFrame(var1, this.minecraft.getDeltaTracker());
      if (!this.cosmeticPreviews.isEmpty() && this.minecraft.level != null) {
         if (this.cosmeticPlayer == null || this.cosmeticPlayer.level() != this.minecraft.level) {
            this.releaseEspPreviews();

            class Anonymous1 extends RemotePlayer {
               public PlayerSkin getSkin() {
                  return RecoveredVkClass.PREVIEW_SKIN;
               }

               public Anonymous1(RecoveredVkClass param1, ClientLevel nullx, final GameProfile nullxx) {
                  super(nullx, nullxx);
               }
            }

            this.cosmeticPlayer = new Anonymous1(
               this, this.minecraft.level, new GameProfile(UUID.fromString("6f6fedb5-31bd-44e5-84a7-5249888721e7"), "baritone")
            );
            this.cosmeticPlayer.setId(-2000000042);
            this.cosmeticPlayer.setPos(0.0, 0.0, 0.0);
            this.cosmeticPlayer.setOldPosAndRot();
            this.cosmeticPlayer.setOnGround(true);
            this.cosmeticPlayer.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            this.cosmeticPlayer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            this.cosmeticPlayer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
            this.cosmeticPlayer.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
         }

         this.cosmeticPlayer.tickCount = (int)((System.nanoTime() - this.openedAt) / 50000000L);
         int var5 = 0;

         for (RecoveredVkClass.CosmeticPreviewRequest var7 : this.cosmeticPreviews) {
            boolean var8 = var7.target() instanceof RecoveredUwClass.SwordEntry;
            this.cosmeticPlayer.setItemSlot(EquipmentSlot.MAINHAND, var8 ? new ItemStack(Items.DIAMOND_SWORD) : ItemStack.EMPTY);
            RecoveredMoClass.beginCatalogPreview(var8 ? (RecoveredUwClass.SwordEntry)var7.target() : null);

            EntityRenderState var9;
            try {
               var9 = this.minecraft.getEntityRenderDispatcher().getRenderer(this.cosmeticPlayer).createRenderState(this.cosmeticPlayer, 1.0F);
            } finally {
               RecoveredMoClass.endCatalogPreview();
            }

            if (var9 instanceof AvatarRenderState var10) {
               var10.shadowPieces.clear();
               var10.outlineColor = 0;
               var10.bodyRot = 180.0F;
               var10.yRot = var10.xRot = 0.0F;
               var10.ageInTicks = var7.animationSeconds() >= 0.0F ? var7.animationSeconds() * 20.0F : (float)(System.nanoTime() - this.openedAt) / 5.0E7F;
               this.cosmeticStates.put(var9, var7);
               if (var5 == this.cosmeticRendererPool.size()) {
                  this.cosmeticRendererPool.add(new GuiEntityRenderer(this.minecraft.getEntityRenderDispatcher()));
               }

               this.cosmeticRenderers.put(var9, this.cosmeticRendererPool.get(var5++));
               var1.enableScissor(var7.clipLeft(), var7.clipTop(), var7.clipRight(), var7.clipBottom());

               try {
                  var1.entity(
                     var9,
                     var7.scale(),
                     new Vector3f(0.0F, var9.boundingBoxHeight * 0.5F, 0.0F),
                     new Quaternionf().rotateZ((float) Math.PI).rotateX(0.1F).rotateY((float)Math.toRadians(var7.rotation())),
                     null,
                     var7.left(),
                     var7.top(),
                     var7.right(),
                     var7.bottom()
                  );
               } finally {
                  var1.disableScissor();
               }
            }
         }
      }
   }

   private static long elapsedMs(long var0) {
      return (System.nanoTime() - var0) / 1000000L;
   }

   private float pickerHeight() {
      return this.pickerTarget != null && this.pickerTarget.hasAlpha() ? 206.0F : 188.0F;
   }

   private static float smootherstep(float var0) {
      var0 = RecoveredVnClass.clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * var0 * (var0 * (var0 * 6.0F - 15.0F) + 10.0F);
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      int var2 = this.activeSlider == null && this.pickerDrag == null ? 0 : 1;
      this.cancelPointer();
      if (var2 != 0) {
         this.config.save();
      }

      return true;
   }

   private void renderBarKnob(float var1, float var2, int var3, float var4, float var5) {
      float var6 = 12.0F * var4;
      RecoveredMfClass.rect(var1 - var6 * 0.5F, var2 - var6 * 0.5F, var6, var6)
         .color(RecoveredVnClass.alpha(var3 | 0xFF000000, var5))
         .border(RecoveredVnClass.line(var4) * 2.0F, RecoveredVnClass.alpha(-1, var5))
         .radius(var6 * 0.5F)
         .draw();
   }

   private void invalidateContentHits() {
      this.regions.subList(this.contentHitStart, this.contentHitEnd).clear();
      this.contentHitEnd = this.contentHitStart;
   }

   private void renderChecker(float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = Math.max(2.0F, 4.0F * var5);
      int var8 = Math.max(1, (int)Math.ceil(var3 / var7));
      int var9 = Math.max(1, (int)Math.ceil(var4 / var7));
      RecoveredMfClass.pushScissor(var1, var2, var3, var4);

      try {
         for (int var10 = 0; var10 < var9; var10++) {
            for (int var11 = 0; var11 < var8; var11++) {
               float var12 = var1 + var11 * var7;
               float var13 = var2 + var10 * var7;
               int var14 = (var10 + var11 & 1) == 0 ? -11184811 : -5592406;
               RecoveredMfClass.rect(var12, var13, Math.min(var7, var1 + var3 - var12), Math.min(var7, var2 + var4 - var13))
                  .color(RecoveredVnClass.alpha(var14, var6))
                  .draw();
            }
         }
      } finally {
         RecoveredMfClass.popScissor();
      }
   }

   private void focusCosmeticPreview(Object var1) {
      if (var1 != null && (!this.cosmeticPreviewOpen || !var1.equals(this.expandedCosmetic))) {
         this.expandedCosmetic = var1;
         this.cosmeticPreviewOpen = true;
         this.cosmeticPreviewDragging = false;
         this.cosmeticPreviewRotationTarget = var1 instanceof RecoveredUwClass.Entry var2
               && (var2.category().equals("wings") || var2.category().equals("backpacks"))
            ? 145.0F
            : 18.0F;
         if (this.cosmeticPreviewAmount < 0.01F) {
            this.cosmeticPreviewRotation = this.cosmeticPreviewRotationTarget;
         }
      }
   }

   private void renderCosmeticFooter(float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var2 + var4 - 12.7F * var5;
      String var8 = RecoveredUuClass.isRussian() ? "ПКМ" : "RMB";
      float var9 = 34.0F * var5;
      float var10 = var1 + 14.0F * var5;
      RecoveredVnClass.glass(var10, var7 - 9.0F * var5, var9, 18.0F * var5, 6.0F * var5, 0.0F, false, var5, var6);
      RecoveredVnClass.textCenter(var10 + var9 * 0.5F, var7, 9.0F * var5, var8, this.accent(), 700, var6);
      RecoveredVnClass.text(var10 + var9 + 8.0F * var5, var7, 10.0F * var5, "— Preview", this.primary(), 600, var6);
      RecoveredVnClass.textRight(
         var1 + var3 - 18.0F * var5,
         var7,
         9.0F * var5,
         "target_esp".equals(this.cosmeticNav)
            ? (RecoveredUuClass.isRussian() ? "ЛКМ — выбрать эффект" : "LMB — select effect")
            : (RecoveredUuClass.isRussian() ? "ЛКМ — надеть / снять" : "LMB — equip / unequip"),
         this.secondary(),
         500,
         var6
      );
   }

   private float targetScale() {
      float var1 = this.clickGui.renderFactor().get().floatValue();
      if (!Float.isFinite(var1)) {
         var1 = 0.5F;
      }

      var1 = RecoveredVnClass.clamp(var1 * 1.1F, 0.38F, 0.83F);
      float var2 = Math.min((this.width - 16.0F) / 860.0F, (this.height - 16.0F) / 560.0F);
      return Math.max(0.1F, Math.min(var1, var2));
   }

   private static float smoothstep(float var0) {
      var0 = RecoveredVnClass.clamp(var0, 0.0F, 1.0F);
      if (var0 < 0.5F) {
         return 4.0F * var0 * var0 * var0;
      }

      float var1 = -2.0F * var0 + 2.0F;
      return 1.0F - var1 * var1 * var1 * 0.5F;
   }

   @Override
   public int secondary() {
      return this.themes.textSecondary();
   }

   private void startClose() {
      if (!this.closing) {
         this.closingFrom = this.globalAnimation();
         this.closing = true;
         this.closingAt = System.nanoTime();
         this.commitStringEdit();
         if (this.pickerHexFocused) {
            this.commitPickerHex();
         }

         this.searchFocused = false;
         this.themeNameFocused = false;
         this.cancelPointer();
         lastCategory = this.category;
         lastThemesPage = this.themesPage;
         this.config.save();
      }
   }

   private void clampWindowOffset(float var1) {
      float var2 = Math.max(0.0F, (this.width - 860.0F * var1) * 0.5F);
      float var3 = Math.max(0.0F, (this.height - 560.0F * var1) * 0.5F);
      windowOffsetX = RecoveredVnClass.clamp(windowOffsetX, -var2, var2);
      windowOffsetY = RecoveredVnClass.clamp(windowOffsetY, -var3, var3);
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (this.closing) {
         return false;
      }

      double var6 = var1.x();
      double var8 = var1.y();
      if (this.cosmeticPreviewDragging) {
         this.cosmeticPreviewRotationTarget += (float)var2 * 1.6F;
         return true;
      }

      if (this.draggingWindow) {
         windowOffsetX = (float)var6 + this.dragOffsetX;
         windowOffsetY = (float)var8 + this.dragOffsetY;
         this.clampWindowOffset(this.targetScale());
         return true;
      }

      if (this.activeSlider != null && this.activeSliderRegion != null) {
         this.updateSlider(this.activeSliderRegion, var6);
         return true;
      }

      if (this.pickerDrag != null) {
         RecoveredVkClass.Region var10 = this.findRegion(this.pickerDrag);
         if (var10 != null) {
            this.updatePicker(var10, var6, var8);
         }

         return true;
      } else {
         return false;
      }
   }

   private List<RecoveredVkClass.EspEntry> targetEspEntries() {
      String var1 = this.search.toLowerCase(Locale.ROOT).trim();
      return this.espModule()
         .catalogEffects()
         .stream()
         .filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).contains(var1) || RecoveredUuClass.text(var1xx).toLowerCase(Locale.ROOT).contains(var1))
         .map(RecoveredVkClass.EspEntry::new)
         .toList();
   }

   private void renderTopBar(float var1, float var2, float var3, float var4, float var5) {
      float var6 = 56.0F * var4;
      float var7 = var2 + var6 * 0.5F;
      this.hit(RecoveredVlClass.HEADER, this, null, var1, var2, var3, var6);
      RecoveredMfClass.rect(var1, var2 + var6 - RecoveredVnClass.line(var4), var3, RecoveredVnClass.line(var4))
         .color(RecoveredVnClass.alpha(184549375, var5))
         .draw();
      float var8 = 10.5F * var4;
      String var9 = "Skycore";
      int var10 = !this.search.isBlank() ? 1 : 0;
      String var11;
      String var12;
      if (var10 != 0) {
         var11 = RecoveredUuClass.text("Search");
         var12 = "b";
      } else if (this.cosmeticsPage) {
         var11 = RecoveredUuClass.text("Cosmetics");
         var12 = "f";
      } else if (this.themesPage) {
         var11 = RecoveredUuClass.text("Themes");
         var12 = "h";
      } else {
         var11 = RecoveredUuClass.text(this.category.displayName());
         var12 = RecoveredUhClass.category(this.category);
      }

      float var13 = 12.0F * var4;
      float var14 = 12.0F * var4;
      float var15 = RecoveredVnClass.width(var9, var8, 500);
      float var16 = RecoveredVnClass.width(">", var8, 500);
      float var17 = RecoveredVnClass.width(var11, var8, 600);
      if (this.breadcrumbTitle == null) {
         this.breadcrumbTitle = var11;
         this.breadcrumbGlyph = var12;
      } else if (!this.breadcrumbTitle.equals(var11) || !this.breadcrumbGlyph.equals(var12)) {
         this.previousBreadcrumbTitle = this.breadcrumbTitle;
         this.previousBreadcrumbGlyph = this.breadcrumbGlyph;
         this.breadcrumbTitle = var11;
         this.breadcrumbGlyph = var12;
         this.breadcrumbChangedAt = this.lastFrame;
      }

      float var18 = this.previousBreadcrumbTitle == null
         ? 1.0F
         : smootherstep(RecoveredVnClass.clamp((float)(this.lastFrame - this.breadcrumbChangedAt) / 2.2E8F, 0.0F, 1.0F));
      if (var18 >= 1.0F) {
         this.previousBreadcrumbTitle = null;
         this.previousBreadcrumbGlyph = null;
      }

      String var19 = this.previousBreadcrumbTitle;
      String var20 = this.previousBreadcrumbGlyph;
      float var21 = var19 == null ? var17 : RecoveredVnClass.width(var19, var8, 600);
      float var22 = var19 == null ? var17 : var21 + (var17 - var21) * var18;
      float var23 = var13 + var15 + 8.0F * var4 + var16 + 8.0F * var4 + var14 + 6.0F * var4 + var22 + var13;
      float var24 = 28.0F * var4;
      float var25 = var1 + 16.0F * var4;
      float var26 = var7 - var24 * 0.5F;
      RecoveredVnClass.glass(var25, var26, var23, var24, 9.0F * var4, 184549375, 184549375, 0.0F, 318767103, 318767103, false, var4, var5);
      float var27 = var25 + var13;
      RecoveredVnClass.text(var27, var7, var8, var9, this.tertiary(), 500, var5);
      var27 += var15 + 8.0F * var4;
      RecoveredVnClass.text(var27, var7, var8, ">", this.tertiary(), 500, var5 * 0.6F);
      var27 += var16 + 8.0F * var4;
      float var28 = var24 * 0.58F;
      if (var20 != null && var18 < 1.0F) {
         RecoveredMfClass.pushScissor(var27, var26, var14, var24);

         try {
            RecoveredVnClass.icon(
               RecoveredMzClass.clickGuiIcons(), var20, var27 + var14 * 0.5F, var7 - var28 * var18, 11.0F * var4, this.accent(), var5 * (1.0F - var18)
            );
            RecoveredVnClass.icon(
               RecoveredMzClass.clickGuiIcons(), var12, var27 + var14 * 0.5F, var7 + var28 * (1.0F - var18), 11.0F * var4, this.accent(), var5 * var18
            );
         } finally {
            RecoveredMfClass.popScissor();
         }
      } else {
         RecoveredVnClass.icon(RecoveredMzClass.clickGuiIcons(), var12, var27 + var14 * 0.5F, var7, 11.0F * var4, this.accent(), var5);
      }

      var27 += var14 + 6.0F * var4;
      if (var19 != null && var18 < 1.0F) {
         RecoveredMfClass.pushScissor(var27, var26, Math.max(1.0F, var22 + 2.0F * var4), var24);

         try {
            RecoveredVnClass.text(var27, var7 - var28 * var18, var8, var19, this.primary(), 600, var5 * (1.0F - var18));
            RecoveredVnClass.text(var27, var7 + var28 * (1.0F - var18), var8, var11, this.primary(), 600, var5 * var18);
         } finally {
            RecoveredMfClass.popScissor();
         }
      } else {
         RecoveredVnClass.text(var27, var7, var8, var11, this.primary(), 600, var5);
      }

      float var29 = 250.0F * var4;
      float var30 = 30.0F * var4;
      float var31 = var1 + (var3 - var29) * 0.5F;
      float var32 = var7 - var30 * 0.5F;
      float var33 = RecoveredVnClass.clamp(this.motion("search", this.searchFocused ? 1.0F : 0.0F), 0.0F, 1.0F);
      float var34 = RecoveredVnClass.clamp(this.motion("search-hover", this.hovered(var31, var32, var29, var30) ? 1.0F : 0.0F), 0.0F, 1.0F);
      float var35 = var30 * 0.5F;
      if (var33 > 0.01F) {
         float var36 = 3.0F * var4 * var33;
         RecoveredMfClass.rect(var31 - var36, var32 - var36, var29 + var36 * 2.0F, var30 + var36 * 2.0F)
            .color(0)
            .border(RecoveredVnClass.outline(var4), RecoveredVnClass.alpha(RecoveredVnClass.alpha(this.accent(), 0.28F), var5 * var33))
            .radius(var35 + var36)
            .hudGlow(false)
            .draw();
      }

      int var58 = RecoveredVnClass.mix(RecoveredVnClass.mix(285212671, 536870911, var34), RecoveredVnClass.alpha(this.accent(), 0.7F), var33);
      RecoveredVnClass.glass(var31, var32, var29, var30, var35, 184549375, 318767103, Math.max(var34, var33), var58, var58, false, var4, var5);
      RecoveredVnClass.icon(
         RecoveredMzClass.clickGuiIcons(), "b", var31 + 16.0F * var4, var7, 11.0F * var4, RecoveredVnClass.mix(this.tertiary(), this.accent(), var33), var5
      );
      float var37 = 10.5F * var4;
      float var38 = var29 - 42.0F * var4;
      float var39 = var31 + 30.0F * var4;
      if (this.search.isEmpty()) {
         RecoveredVnClass.text(
            var39, var7 - 3.0F * var4 * var33, var37, RecoveredUuClass.text("Search for modules..."), this.tertiary(), 500, var5 * (1.0F - var33)
         );
      }

      String var40 = RecoveredVnClass.tail(this.search, var37, 500, var38 - 3.0F * var4);
      RecoveredVnClass.text(var39, var7, var37, var40, this.primary(), 500, var5);
      if (var33 > 0.01F && this.caretVisible()) {
         float var41 = var39 + RecoveredVnClass.width(var40, var37, 500) + 1.5F * var4;
         RecoveredMfClass.rect(var41, var7 - 5.0F * var4, RecoveredVnClass.line(var4), 10.0F * var4)
            .color(RecoveredVnClass.alpha(this.accent(), var5 * var33))
            .hudGlow(false)
            .draw();
      }

      this.hit(RecoveredVlClass.SEARCH, this, null, var31, var32, var29, var30);
      float var59 = 30.0F * var4;
      float var42 = var1 + var3 - 18.0F * var4 - var59;
      float var43 = var7 - var59 * 0.5F;
      RecoveredMfClass.texture(var42, var43, var59, var59, AVATAR).color(RecoveredVnClass.alpha(-1, var5)).radius(var59 * 0.5F).draw();
      RecoveredMfClass.rect(var42, var43, var59, var59)
         .color(0)
         .border(RecoveredVnClass.line(var4), RecoveredVnClass.alpha(452984831, var5))
         .radius(var59 * 0.5F)
         .draw();
      float var44 = 8.0F * var4;
      RecoveredMfClass.rect(var42 + var59 - var44 + var4, var43 + var59 - var44 + var4, var44, var44)
         .color(RecoveredVnClass.alpha(-12723068, var5))
         .border(RecoveredVnClass.line(var4) * 1.5F, RecoveredVnClass.alpha(-15461096, var5))
         .radius(var44 * 0.5F)
         .draw();
      String var45 = WatermarkHud.displayUsername();
      float var46 = 11.0F * var4;
      float var47 = Math.max(20.0F * var4, var42 - 10.0F * var4 - (var31 + var29 + 12.0F * var4));
      String var48 = RecoveredVnClass.ellipsize(var45, var46, 600, var47);
      RecoveredVnClass.textRight(var42 - 10.0F * var4, var7, var46, var48, this.primary(), 600, var5);
   }

   private float sidebarWidth(float var1) {
      return 62.0F * var1;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (!this.closing && var7 != 0.0) {
         RecoveredVkClass.Region var9 = this.findRegion(var1, var3);
         if (!this.isControlDown()) {
            if (var9 != null && var9.kind.isPicker()) {
               return true;
            } else if (contains(var1, var3, this.contentX, this.contentY, this.contentW, this.contentH)) {
               this.targetScroll = RecoveredVnClass.clamp(this.targetScroll - (float)var7 * 46.0F * this.targetScale(), 0.0F, this.maxScroll);
               return true;
            } else {
               return false;
            }
         } else {
            if (var9 != null && var9.kind == RecoveredVlClass.NUMBER) {
               ((NumberSetting)var9.target).step(var7 > 0.0 ? 1 : -1);
            } else {
               NumberSetting var10 = this.clickGui.renderFactor();
               double var11 = Math.max(0.35, Math.min(0.75, var10.get() + var7 * 0.02));
               var10.set(Math.round(var11 * 100.0) / 100.0);
            }

            this.config.save();
            return true;
         }
      } else {
         return false;
      }
   }

   private void closeCosmeticPreview() {
      this.cosmeticPreviewOpen = false;
      this.cosmeticPreviewDragging = false;
   }

   @Override
   public KeybindSetting bindingSetting() {
      return this.bindingSetting;
   }

   @Override
   public boolean hovered(float var1, float var2, float var3, float var4) {
      if (!this.closing && !this.draggingWindow && !this.suppressContentInput) {
         return !contains(this.mouseX, this.mouseY, var1, var2, var3, var4)
            ? false
            : !RecoveredMfClass.isPointScissored((float)this.mouseX, (float)this.mouseY);
      } else {
         return false;
      }
   }

   private static boolean contains(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 <= var4 + var6 && var2 <= var5 + var7;
   }

   private static void drawValue(String var0, int var1, float var2, float var3, float var4, float var5, boolean var6) {
      if (var6) {
         var2 -= RecoveredVnClass.width(var0, var4, 500);
      }

      RecoveredVnClass.text(var2, var3, var4, var0, var1, 500, var5);
   }

   @Override
   public void hit(RecoveredVlClass var1, Object var2, String var3, float var4, float var5, float var6, float var7) {
      if (!this.suppressContentInput && !(var2 instanceof Setting var8 && !var8.isVisible())) {
         ScreenRectangle var16 = RecoveredMfClass.activeScissor();
         if (var16 != null) {
            float var9 = Math.max(var4, var16.left());
            float var10 = Math.max(var5, var16.top());
            float var11 = Math.min(var4 + var6, var16.right());
            float var12 = Math.min(var5 + var7, var16.bottom());
            if (var11 <= var9 || var12 <= var10) {
               return;
            }

            var4 = var9;
            var5 = var10;
            var6 = var11 - var9;
            var7 = var12 - var10;
         }

         this.regions.add(new RecoveredVkClass.Region(var1, var2, var3, var4, var5, var6, var7));
      }
   }

   private void updatePage() {
      Object var1 = this.cosmeticsPage ? COSMETICS_PAGE : (!this.search.isBlank() ? SEARCH_PAGE : (this.themesPage ? THEMES_PAGE : this.category));
      List<Module> var2 = var1 != THEMES_PAGE && var1 != COSMETICS_PAGE ? this.visibleModules() : List.of();
      if (this.page == null || this.page.section() != var1 || !this.page.modules().equals(var2)) {
         float var3 = this.pageProgress();
         float var4 = var3;
         float var5 = this.outgoingOpacity * (1.0F - var3);
         if (this.outgoingPage != null && !(var4 >= var5)) {
            this.outgoingOpacity = var5;
         } else {
            this.outgoingPage = this.page;
            this.outgoingScroll = this.renderedScroll;
            this.outgoingOpacity = var4;
         }

         this.page = new RecoveredVkClass.ContentPage(var1, List.copyOf(var2));
         this.pageChangedAt = this.lastFrame;
         this.scroll = 0.0F;
         this.targetScroll = 0.0F;
         this.scrollVelocity = 0.0F;
      }
   }

   private boolean isControlDown() {
      if (this.minecraft == null) {
         return false;
      }

      long var1 = this.minecraft.getWindow().handle();
      return KeyInput.isPressed(var1, 341) || KeyInput.isPressed(var1, 345);
   }

   @Override
   public boolean caretVisible() {
      return System.currentTimeMillis() / 500L % 2L == 0L;
   }

   public static boolean stabilizeOpeningBlur() {
      Minecraft var0 = Minecraft.getInstance();
      return var0 != null && var0.gui.screen() instanceof RecoveredVkClass var1 && !var1.closing ? elapsedMs(var1.openedAt) < 760L : false;
   }

   public boolean prepareCatalogPreview(GuiEntityRenderState var1, GuiRenderState var2, FeatureRenderDispatcher var3, int var4) {
      GuiEntityRenderer var5 = this.cosmeticRenderers.get(var1.renderState());
      if (var5 == null) {
         return false;
      }

      var5.prepare(var1, var2, var3, var4);
      return true;
   }

   public void renderCatalogEsp(GuiEntityRenderState var1, int var2) {
      RecoveredVkClass.CosmeticPreviewRequest var3 = this.cosmeticStates.get(var1.renderState());
      if (var3 != null && var3.target() instanceof RecoveredVkClass.EspEntry var4 && this.cosmeticPlayer != null) {
         int var11 = var3.animationSeconds() >= 0.0F ? 1 : 0;
         String var6 = (var11 != 0 ? "card:" : "expanded:") + var4.name();
         RecoveredPeClass var7 = this.espPreviews
            .computeIfAbsent(var6, var2x -> new RecoveredPeClass(this.espModule(), this.cosmeticPlayer, var4.name(), false));
         var7.bind(var1.renderState());
         if (var11 != 0) {
            var7.renderAt(var1, var2, var3.animationSeconds());
         } else {
            var7.render(var1, var2);
         }
      }
   }

   private float cardOpen(Module var1) {
      String var2 = "card:" + Integer.toHexString(System.identityHashCode(var1));
      float var3 = COLLAPSED.contains(var1) ? 0.0F : 1.0F;
      RecoveredVkClass.Motion var4 = this.motions.computeIfAbsent(var2, var1x -> new RecoveredVkClass.Motion(var3));
      var4.update(var3, this.delta, this.frame, 180.0F, 28.0F, 0.0F, 1.0F);
      return RecoveredVnClass.clamp(var4.value, 0.0F, 1.0F);
   }

   private void renderSidebar(float var1, float var2, float var3, float var4, float var5, float var6) {
      RecoveredMfClass.rect(var1 + var6 - RecoveredVnClass.line(var4), var2, RecoveredVnClass.line(var4), var3)
         .color(RecoveredVnClass.alpha(184549375, var5))
         .draw();
      float var7 = 36.0F * var4;
      float var8 = var1 + 13.0F * var4;
      float var9 = var2 + (56.0F * var4 - var7) * 0.5F;
      RecoveredMfClass.rect(var8, var9, var7, var7).color(RecoveredVnClass.alpha(this.accent(), var5)).radius(10.0F * var4).hudGlow(false).draw();
      RecoveredVnClass.icon(RecoveredMzClass.watermarkLogo(), "a", var8 + var7 * 0.5F, var9 + var7 * 0.5F, 17.0F * var4, -15855855, var5);
      float var10 = var2 + 56.0F * var4 + 10.0F * var4;

      for (Category var14 : Category.values()) {
         int var15 = !this.themesPage && !this.cosmeticsPage && this.category == var14 ? 1 : 0;
         this.sidebarButton(
            var14, RecoveredUuClass.text(var14.displayName()), RecoveredUhClass.category(var14), var1, var8, var10, var7, var15 != 0, var4, var5
         );
         var10 += var7 + 8.0F * var4;
      }

      float var19 = var2 + var3 - var7 - 13.0F * var4;
      float var20 = var19 - (var7 + 8.0F * var4) * 2.0F;
      float var21 = var20 - var7 - 8.0F * var4;
      this.sidebarButton(COSMETICS_PAGE, RecoveredUuClass.text("Cosmetics"), "f", var1, var8, var21, var7, this.cosmeticsPage, var4, var5);
      this.languageButton(var1, var8, var20, var7, var4, var5);
      float var22 = var19 - var7 - 8.0F * var4;
      this.sidebarButton(BINDS_PAGE, RecoveredUuClass.text("Binds"), "k", var1, var8, var22, var7, false, var4, var5);
      this.sidebarButton(THEMES_PAGE, RecoveredUuClass.text("Themes"), "h", var1, var8, var19, var7, this.themesPage, var4, var5);
   }

   public boolean blocksMovementInput() {
      return this.closing
         || this.searchFocused
         || this.themeNameFocused
         || this.pickerHexFocused
         || this.editingString != null
         || this.bindingModule != null
         || this.bindingSetting != null;
   }

   private boolean hasDescription(Module var1) {
      String var2 = var1.getDescription();
      return var2 != null && !var2.isBlank();
   }

   private List<Module> visibleModules() {
      if (this.search.isBlank()) {
         ArrayList<Module> var8 = new ArrayList<>(this.modules.getByCategory(this.category));
         var8.removeIf(var0 -> var0 instanceof CosmeticsModule);
         return var8;
      }

      String var1 = this.search.toLowerCase(Locale.ROOT).trim();
      ArrayList var2 = new ArrayList();

      for (Module var4 : this.modules.getModules()) {
         if (!(var4 instanceof ClickGUIModule)
            && !(var4 instanceof CosmeticsModule)
            && (var4.getName().toLowerCase(Locale.ROOT).contains(var1) || RecoveredUuClass.text(var4.getDescription()).toLowerCase(Locale.ROOT).contains(var1))
            )
          {
            var2.add(var4);
         }
      }

      return var2;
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
               this.pickerHex = this.pickerHex + Character.toUpperCase(var4);
            }
         }

         return true;
      } else if (this.editingString != null) {
         if (this.stringBuffer.length() < this.editingString.getMaxLength()) {
            this.stringBuffer = this.stringBuffer + var2;
         }

         return true;
      } else if (this.themeNameFocused) {
         if (this.themeNameBuffer.length() < 24) {
            this.themeNameBuffer = this.themeNameBuffer + var2;
         }

         return true;
      } else if (this.searchFocused) {
         if (this.search.length() + var2.length() <= 64) {
            this.setSearch(this.search + var2);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public Setting<?> openDropdown() {
      return this.openDropdown;
   }

   private void renderCard(Module var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      String var8 = Integer.toHexString(System.identityHashCode(var1));
      float var9 = RecoveredVnClass.clamp(this.motion("mod:" + var8, var1.isEnabled() ? 1.0F : 0.0F), 0.0F, 1.0F);
      float var10 = this.cardOpen(var1);
      float var11 = RecoveredVnClass.clamp(this.motion("card-hover:" + var8, this.hovered(var2, var3, var4, var5) ? 1.0F : 0.0F), 0.0F, 1.0F);
      RecoveredVnClass.glass(var2, var3, var4, var5, 14.0F * var6, 150994943, 268435455, var11, 234881023, 486539263, false, var6, var7);
      float var12 = this.headerHeight(var1) * var6;
      boolean var13 = this.hasDescription(var1);
      float var14 = var13 ? var3 + 19.0F * var6 : var3 + var12 * 0.5F;
      float var15 = 14.0F * var6;
      float var16 = 16.0F * var6;
      float var17 = RecoveredVnClass.toggleWidth(var16);
      float var18 = var2 + var4 - var15 - var17;
      float var19 = var14 - var16 * 0.5F;
      float var20 = RecoveredVnClass.clamp(
         this.motion("mod-hover:" + var8, this.hovered(var2, var3, var4, this.headerHeight(var1) * var6) ? 1.0F : 0.0F), 0.0F, 1.0F
      );
      RecoveredVnClass.toggle(var18, var19, var16, var9, var20, this.accent(), var7);
      float var21 = var7 * (0.5F + 0.5F * var9);
      int var22 = this.bindingModule == var1 ? 1 : 0;
      int var23 = var1.getKeyBind() == -1 ? 1 : 0;
      float var24 = var18 - 14.0F * var6;
      String var25 = var22 != 0 ? "..." : (var23 != 0 ? "N/A" : RecoveredUuClass.text(KeyInput.name(var1.getKeyBind())));
      float var26 = 10.0F * var6;
      float var27 = RecoveredVnClass.width(var25, var26, 600);
      float var28 = var24 - 8.0F * var6 - var27 - 6.0F * var6;
      boolean var29 = this.hovered(var28, var14 - 10.0F * var6, var24 + 8.0F * var6 - var28, 20.0F * var6);
      int var30 = var22 != 0 ? this.accent() : (var29 ? this.secondary() : this.tertiary());
      RecoveredVnClass.icon(RecoveredMzClass.clickGuiIcons(), "k", var24, var14, 10.0F * var6, var30, var22 != 0 ? var7 : var21);
      int var31 = var22 != 0 ? this.accent() : (var23 != 0 ? (var29 ? this.secondary() : this.tertiary()) : this.secondary());
      RecoveredVnClass.textRight(var24 - 10.0F * var6, var14, var26, var25, var31, 600, var22 != 0 ? var7 : var21);
      float var32 = var28 - 8.0F * var6 - (var2 + var15);
      float var33 = 12.0F * var6;
      String var34 = RecoveredVnClass.ellipsize(var1.getName(), var33, 600, var32);
      RecoveredVnClass.text(var2 + var15, var14, var33, var34, RecoveredVnClass.mix(this.secondary(), this.primary(), var9), 600, var21);
      if (var13) {
         float var35 = 9.5F * var6;
         String var36 = RecoveredVnClass.ellipsize(RecoveredUuClass.text(var1.getDescription()), var35, 500, var4 - var15 * 2.0F);
         RecoveredVnClass.text(var2 + var15, var3 + 35.0F * var6, var35, var36, this.tertiary(), 500, var21);
      }

      this.hit(RecoveredVlClass.MODULE, var1, null, var2, var3, var4, var12);
      this.hit(RecoveredVlClass.MODULE_BIND, var1, null, var28, var14 - 10.0F * var6, var24 + 8.0F * var6 - var28, 20.0F * var6);
      if (!(var5 <= var12) && !(var10 <= 0.002F)) {
         float var53 = var3 + var12;
         RecoveredMfClass.rect(var2 + var15, var53, var4 - var15 * 2.0F, RecoveredVnClass.line(var6))
            .color(RecoveredVnClass.alpha(184549375, var7 * var10))
            .draw();
         RecoveredMfClass.pushScissor(var2, var53, var4, Math.max(0.0F, var5 - var12));
         boolean var54 = this.suppressContentInput;
         this.suppressContentInput = this.suppressContentInput | COLLAPSED.contains(var1);

         try {
            float var37 = var53 + 8.0F * var6 - (1.0F - var10) * 6.0F * var6;
            int var38 = 0;

            for (Setting var40 : var1.getSettings()) {
               float var41 = this.settingVisibility(var40);
               if (!(var41 <= 0.002F)) {
                  float var42 = RecoveredVmClass.rawHeight(this, var40) * var6;
                  float var43 = Math.min(var38++ * 0.045F, 0.22F);
                  float var44 = var21 * var41 * smoothstep((var10 - var43) / (1.0F - var43));
                  RecoveredMfClass.pushScissor(var2, var37, var4, var42 * var41);

                  try {
                     RecoveredVmClass.render(this, var40, var2 + var15, var37 - 3.0F * (1.0F - var41) * var6, var4 - var15 * 2.0F, var6, var44, var9);
                  } finally {
                     RecoveredMfClass.popScissor();
                  }

                  var37 += (var42 + 5.0F * var6) * var41;
               }
            }
         } finally {
            this.suppressContentInput = var54;
            RecoveredMfClass.popScissor();
         }
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void updatePicker(RecoveredVkClass.Region var1, double var2, double var4) {
      if (this.pickerTarget != null) {
         float var6 = RecoveredVnClass.clamp((float)((var2 - var1.x) / Math.max(1.0F, var1.w)), 0.0F, 1.0F);
         switch (var1.kind) {
            case PICKER_SV:
               this.pickerSaturation = var6;
               this.pickerValue = 1.0F - RecoveredVnClass.clamp((float)((var4 - var1.y) / Math.max(1.0F, var1.h)), 0.0F, 1.0F);
               break;
            case PICKER_HUE:
               this.pickerHue = var6;
               break;
            case PICKER_ALPHA:
               this.pickerAlpha = var6;
               break;
            default:
               return;
         }

         int var7 = this.pickerTarget.hasAlpha() ? Math.round(this.pickerAlpha * 255.0F) : 255;
         this.pickerTarget.set(var7 << 24 | this.currentPickerRgb());
      }
   }

   public Object catalogCosmetic(EntityRenderState var1) {
      RecoveredVkClass.CosmeticPreviewRequest var2 = this.cosmeticStates.get(var1);
      return var2 == null ? null : var2.target();
   }

   private void addThemePreset() {
      if (this.themes.addPreset(this.themeNameBuffer) != null) {
         this.themeNameBuffer = "";
         this.config.save();
      }

      this.themeNameFocused = false;
   }

   private float globalAnimation() {
      if (this.closing) {
         float var6 = RecoveredVnClass.clamp((float)elapsedMs(this.closingAt) / 220.0F, 0.0F, 1.0F);
         return this.closingFrom * (1.0F - var6 * var6 * var6);
      } else {
         float var1 = RecoveredVnClass.clamp((float)elapsedMs(this.openedAt) / 300.0F, 0.0F, 1.0F);
         float var2 = var1 - 1.0F;
         return (float)Math.sqrt(Math.max(0.0F, 1.0F - var2 * var2));
      }
   }

   private float pageProgress() {
      return this.page == null ? 1.0F : this.ease(RecoveredVnClass.clamp((float)(this.lastFrame - this.pageChangedAt) / 2.3E8F, 0.0F, 1.0F));
   }

   private void renderFrame(GuiGraphicsExtractor var1, DeltaTracker var2) {
      if (this.width >= 32 && this.height >= 32) {
         long var3 = System.nanoTime();
         this.delta = RecoveredVnClass.clamp((float)(var3 - this.lastFrame) / 1.0E9F, 0.004166667F, 0.05F);
         this.lastFrame = var3;
         if (!this.closing || elapsedMs(this.closingAt) < 220L) {
            RecoveredMhClass.enter2D(var1, var2);
            RecoveredMfClass.beginFrame();

            try {
               this.regions.clear();
               this.contentHitStart = 0;
               this.contentHitEnd = 0;
               this.frame++;
               this.renderGui();
               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         } else if (this.minecraft != null && this.minecraft.gui.screen() == this) {
            this.minecraft.setScreenAndShow(null);
         }
      }
   }

   private void renderGui() {
      float var1 = this.globalAnimation();
      if (!(var1 <= 0.001F)) {
         float var2 = this.targetScale();
         float var3 = var2 * (0.95F + 0.05F * var1);
         float var4 = 860.0F * var3;
         float var5 = 560.0F * var3;
         this.clampWindowOffset(var2);
         float var6 = this.width * 0.5F + windowOffsetX;
         float var7 = this.height * 0.5F + windowOffsetY + (1.0F - var1) * 14.0F * var2;
         float var8 = var6 - var4 * 0.5F;
         float var9 = var7 - var5 * 0.5F;
         float var10 = this.closing ? smoothstep(RecoveredVnClass.clamp(var1 / 0.15F, 0.0F, 1.0F)) : var1;
         this.hit(RecoveredVlClass.WINDOW, this, null, var8, var9, var4, var5);
         RecoveredMfClass.RectBuilder var11 = RecoveredMfClass.rect(var8, var9, var4, var5)
            .color(HudPanelStyle.transparent() ? HudPanelStyle.background(var10) : HudPanelStyle.solidBackground(var10))
            .radius(16.0F * var3)
            .hudGlow(false);
         float var12 = RecoveredVnClass.clamp(this.motion("window-outline", this.clickGui.showWindowOutline() ? 1.0F : 0.0F), 0.0F, 1.0F);
         if (var12 > 0.002F) {
            var11.border(RecoveredVnClass.outline(var3), RecoveredVnClass.alpha(654311423, var1 * var12));
         }

         if (HudPanelStyle.blur()) {
            var11.blur(HudPanelStyle.blurRadius(var3), var10);
         }

         var11.draw();
         HudPanelStyle.drawInvertedPanel(var8, var9, var4, var5, 16.0F * var3, var10);
         float var13 = this.sidebarWidth(var3);
         this.contentHitStart = this.regions.size();
         this.renderContent(var8, var9, var4, var5, var3, var1, var13);
         this.contentHitEnd = this.regions.size();
         this.renderSidebar(var8, var9, var5, var3, var1, var13);
         this.renderTopBar(var8 + var13, var9, var4 - var13, var3, var1);
         if (this.pickerTarget != null) {
            float var14 = Math.min(this.pickerAnimation(), var1);
            if (var14 > 0.001F) {
               this.renderPicker(var3, var14);
            }
         }
      }
   }

   public void openTargetEspCatalog() {
      this.cosmeticsPage = true;
      this.themesPage = false;
      this.cosmeticNav = "target_esp";
      this.cosmeticNavChangedAt = System.nanoTime();
      this.setSearch("");
      this.searchFocused = false;
      this.closeCosmeticPreview();
      this.scroll = this.targetScroll = this.scrollVelocity = 0.0F;
      this.openDropdown = null;
   }

   public RecoveredVkClass(ModuleRegistry var1, ThemeManager var2, ConfigManager var3, ClickGUIModule var4) {
      super(Component.literal("Skycore ClickGUI"));
      this.motions = new HashMap<>();
      this.valueTransitions = new HashMap<>();
      this.openedAt = System.nanoTime();
      this.lastFrame = System.nanoTime();
      this.delta = 0.016666668F;
      this.mouseX = -1.0;
      this.mouseY = -1.0;
      this.category = lastCategory;
      this.themesPage = lastThemesPage;
      this.cosmeticNav = "head";
      this.espPreviews = new HashMap<>();
      this.espCardTimes = new HashMap<>();
      this.cosmeticPreviews = new ArrayList<>();
      this.cosmeticStates = new IdentityHashMap<>();
      this.cosmeticRenderers = new IdentityHashMap<>();
      this.cosmeticRendererPool = new ArrayList<>();
      this.closingFrom = 1.0F;
      this.search = "";
      this.stringBuffer = "";
      this.themeNameBuffer = "";
      this.pickerHex = "";
      this.modules = var1;
      this.themes = var2;
      this.config = var3;
      this.clickGui = var4;
      this.cosmetica = new RecoveredUwClass(var1);
      COLLAPSED.clear();
      COLLAPSED.addAll(var1.getModules());
   }

   private float settingVisibility(Setting<?> var1) {
      return RecoveredVnClass.clamp(this.motion("row:" + System.identityHashCode(var1), var1.isVisible() ? 1.0F : 0.0F), 0.0F, 1.0F);
   }

   private void renderPicker(float var1, float var2) {
      RecoveredVkClass.PickerTarget var3 = this.pickerTarget;
      float var4 = 200.0F * var1;
      float var5 = this.pickerHeight() * var1;
      this.pickerX = RecoveredVnClass.clamp(this.pickerX, 4.0F, Math.max(4.0F, this.width - var4 - 4.0F));
      this.pickerY = RecoveredVnClass.clamp(this.pickerY, 4.0F, Math.max(4.0F, this.height - var5 - 4.0F));
      float var6 = 0.96F + 0.04F * var2;
      float var7 = this.pickerX + var4 * (1.0F - var6) * 0.5F;
      float var8 = this.pickerY + (1.0F - var2) * 6.0F * var1;
      var4 *= var6;
      float var9 = var1 * var6;
      this.hit(RecoveredVlClass.PICKER, var3, null, var7, var8, var4, var5);
      RecoveredMfClass.rect(var7, var8, var4, var5)
         .color(RecoveredVnClass.alpha(RecoveredVnClass.mix(this.themes.backgroundGui(), -15526889, 0.6F), var2))
         .border(RecoveredVnClass.outline(var1), RecoveredVnClass.alpha(654311423, var2))
         .radius(14.0F * var9)
         .hudGlow(false)
         .blur(36.0F * var9, var2)
         .draw();
      float var10 = var7 + 12.0F * var9;
      float var11 = var4 - 24.0F * var9;
      float var12 = var8 + 12.0F * var9;
      float var13 = 112.0F * var9;
      int var14 = 0xFF000000 | Color.HSBtoRGB(this.pickerHue, 1.0F, 1.0F) & 16777215;
      RecoveredMfClass.rect(var10, var12, var11, var13)
         .color(RecoveredVnClass.alpha(-1, var2), RecoveredVnClass.alpha(var14, var2), RecoveredVnClass.alpha(var14, var2), RecoveredVnClass.alpha(-1, var2))
         .radius(8.0F * var9)
         .draw();
      RecoveredMfClass.rect(var10, var12, var11, var13)
         .color(0, 0, RecoveredVnClass.alpha(-16777216, var2), RecoveredVnClass.alpha(-16777216, var2))
         .radius(8.0F * var9)
         .draw();
      float var15 = 9.0F * var9;
      float var16 = var10 + this.pickerSaturation * var11 - var15 * 0.5F;
      float var17 = var12 + (1.0F - this.pickerValue) * var13 - var15 * 0.5F;
      RecoveredMfClass.rect(var16, var17, var15, var15)
         .color(RecoveredVnClass.alpha(0xFF000000 | this.currentPickerRgb(), var2))
         .border(RecoveredVnClass.line(var9) * 2.0F, RecoveredVnClass.alpha(-1, var2))
         .radius(var15 * 0.5F)
         .draw();
      this.hit(RecoveredVlClass.PICKER_SV, var3, null, var10, var12, var11, var13);
      float var18 = 8.0F * var9;
      float var19 = var12 + var13 + 12.0F * var9;
      this.renderHueTrack(var10, var19, var11, var18, var2);
      this.renderBarKnob(var10 + this.pickerHue * var11, var19 + var18 * 0.5F, var14, var9, var2);
      this.hit(RecoveredVlClass.PICKER_HUE, var3, null, var10, var19 - 4.0F * var9, var11, var18 + 8.0F * var9);
      float var20 = var19 + var18 + 10.0F * var9;
      if (var3.hasAlpha()) {
         this.renderChecker(var10, var20, var11, var18, var9, var2);
         int var21 = this.currentPickerRgb();
         RecoveredMfClass.rect(var10, var20, var11, var18)
            .color(
               RecoveredVnClass.alpha(var21, var2),
               RecoveredVnClass.alpha(0xFF000000 | var21, var2),
               RecoveredVnClass.alpha(0xFF000000 | var21, var2),
               RecoveredVnClass.alpha(var21, var2)
            )
            .radius(var18 * 0.5F)
            .draw();
         this.renderBarKnob(var10 + this.pickerAlpha * var11, var20 + var18 * 0.5F, -1, var9, var2);
         this.hit(RecoveredVlClass.PICKER_ALPHA, var3, null, var10, var20 - 4.0F * var9, var11, var18 + 8.0F * var9);
         var20 += var18 + 10.0F * var9;
      }

      float var26 = 28.0F * var9;
      RecoveredMfClass.rect(var10, var20, var11, var26)
         .color(RecoveredVnClass.alpha(this.pickerHexFocused ? 452984831 : 184549375, var2))
         .border(RecoveredVnClass.line(var1), RecoveredVnClass.alpha(this.pickerHexFocused ? RecoveredVnClass.alpha(this.accent(), 0.6F) : 234881023, var2))
         .radius(7.0F * var9)
         .draw();
      float var22 = var20 + var26 * 0.5F;
      String var23 = this.pickerHexFocused ? this.pickerHex + (this.caretVisible() ? "_" : "") : this.hexForColor(var3.get());
      RecoveredVnClass.text(var10 + 10.0F * var9, var22, 10.0F * var9, "#" + var23, this.primary(), 500, var2);
      float var24 = 14.0F * var9;
      RecoveredMfClass.rect(var10 + var11 - var24 - 8.0F * var9, var22 - var24 * 0.5F, var24, var24)
         .color(RecoveredVnClass.alpha(var3.get(), var2))
         .border(RecoveredVnClass.line(var1), RecoveredVnClass.alpha(1090519039, var2))
         .radius(var24 * 0.5F)
         .draw();
      this.hit(RecoveredVlClass.PICKER_HEX, var3, null, var10, var20, var11, var26);
   }

   @Override
   public void animatedValue(String var1, String var2, int var3, float var4, float var5, float var6, float var7, float var8, boolean var9) {
      RecoveredVkClass.ValueTransition var10 = this.valueTransitions.computeIfAbsent(var1, var2xx -> new RecoveredVkClass.ValueTransition(var2, var3));
      if (!var10.text.equals(var2)) {
         var10.previousText = var10.text;
         var10.previousColor = var10.color;
         var10.text = var2;
         var10.changedAt = this.lastFrame;
      }

      var10.color = var3;
      float var11 = 1.0F;
      if (var10.previousText != null) {
         var11 = this.ease(RecoveredVnClass.clamp((float)(this.lastFrame - var10.changedAt) / 1.5E8F, 0.0F, 1.0F));
         if (var11 < 1.0F) {
            drawValue(var10.previousText, var10.previousColor, var4, var5 - var7 * var11, var6, var8 * (1.0F - var11), var9);
         } else {
            var10.previousText = null;
         }
      }

      drawValue(var2, var3, var4, var5 + var7 * (1.0F - var11), var6, var8 * var11, var9);
   }

   @Override
   public String stringBuffer() {
      return this.stringBuffer;
   }

   private float renderPage(RecoveredVkClass.ContentPage var1, float var2, float var3, float var4, float var5, float var6) {
      if (var1.section() == THEMES_PAGE) {
         return this.renderThemesPage(var2, var3 + 8.0F * (1.0F - var6) * var4, this.contentW - 28.0F * var4, var4, var5 * var6);
      } else {
         return var1.section() == COSMETICS_PAGE
            ? this.renderCosmeticsPage(var2, var3 + 8.0F * (1.0F - var6) * var4, Math.max(1.0F, this.cosmeticCatalogWidth), var4, var5 * var6)
            : this.renderModulesPage(var1.modules(), var2, var3, var4, var5, var6);
      }
   }

   @Override
   public int tertiary() {
      return this.themes.textTertiary();
   }

   private void languageButton(float var1, float var2, float var3, float var4, float var5, float var6) {
      boolean var7 = this.hovered(var2, var3, var4, var4);
      float var8 = RecoveredVnClass.clamp(this.motion("language-hover", var7 ? 1.0F : 0.0F), 0.0F, 1.0F);
      RecoveredVnClass.glass(var2, var3, var4, var4, 11.0F * var5, var8, false, var5, var6);
      String var9 = RecoveredUuClass.isRussian() ? "RU" : "EN";
      RecoveredVnClass.textCenter(
         var2 + var4 * 0.5F, var3 + var4 * 0.5F, 9.5F * var5, var9, RecoveredVnClass.mix(this.secondary(), this.accent(), var8), 700, var6
      );
      this.hit(RecoveredVlClass.CATEGORY, LANGUAGE_BUTTON, null, var2, var3, var4, var4);
   }

   private float cardHeight(Module var1) {
      float var2 = this.headerHeight(var1);
      float var3 = this.cardOpen(var1);
      if (var3 <= 0.002F) {
         return var2;
      }

      float var4 = 0.0F;
      float var5 = 0.0F;

      for (Setting var7 : var1.getSettings()) {
         float var8 = this.settingVisibility(var7);
         if (!(var8 <= 0.002F)) {
            var4 += (RecoveredVmClass.rawHeight(this, var7) + 5.0F) * var8;
            var5 = Math.max(var5, var8);
         }
      }

      return var2 + (var4 + 13.0F * var5) * var3;
   }

   private void renderHueTrack(float var1, float var2, float var3, float var4, float var5) {
      int[] var6 = new int[]{-65536, -256, -16711936, -16711681, -16776961, -65281, -65536};
      float var7 = var3 / 6.0F;
      float var8 = var4 * 0.5F;

      for (int var9 = 0; var9 < 6; var9++) {
         RecoveredMfClass.rect(var1 + var9 * var7, var2, var7 + 0.5F, var4)
            .color(
               RecoveredVnClass.alpha(var6[var9], var5),
               RecoveredVnClass.alpha(var6[var9 + 1], var5),
               RecoveredVnClass.alpha(var6[var9 + 1], var5),
               RecoveredVnClass.alpha(var6[var9], var5)
            )
            .radius(var9 == 0 ? var8 : 0.0F, var9 == 5 ? var8 : 0.0F, var9 == 5 ? var8 : 0.0F, var9 == 0 ? var8 : 0.0F)
            .draw();
      }
   }

   private void renderContent(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = var1 + var7;
      float var9 = var2 + 56.0F * var5;
      this.contentX = var8;
      this.contentY = var9;
      this.contentW = var3 - var7;
      this.contentH = var4 - 56.0F * var5;
      this.updatePage();
      float var10 = this.pageProgress();
      this.updateScrollMotion();
      this.renderedScroll = this.scroll;
      float var11 = var2 + var4 - 7.0F * var5;
      int var12 = this.page.section() == COSMETICS_PAGE ? 1 : 0;
      if (var12 == 0) {
         this.cosmeticPreviewOpen = false;
      }

      float var13 = var12 != 0 && this.cosmeticPreviewOpen ? 1.0F : 0.0F;
      this.cosmeticPreviewAmount = this.cosmeticPreviewAmount + (var13 - this.cosmeticPreviewAmount) * (1.0F - (float)Math.exp(-this.delta * 15.0F));
      if (Math.abs(var13 - this.cosmeticPreviewAmount) < 0.002F) {
         this.cosmeticPreviewAmount = var13;
      }

      float var14 = var12 != 0 ? this.cosmeticPreviewAmount : 0.0F;
      float var15 = 272.0F * var5 * var14;
      float var16 = var1 + var3 - var15;
      this.cosmeticCatalogWidth = this.contentW - var15 - 28.0F * var5;
      if (var12 != 0) {
         var11 -= 36.0F * var5;
      }

      RecoveredMfClass.pushScissor(
         var8, var9 + RecoveredVnClass.line(var5), var16 - var8 - RecoveredVnClass.line(var5), var11 - var9 - RecoveredVnClass.line(var5)
      );

      float var17;
      try {
         float var18 = var8 + 14.0F * var5;
         float var19 = var9 + 14.0F * var5;
         if (this.outgoingPage != null && var10 < 1.0F) {
            this.suppressContentInput = true;

            try {
               this.renderPage(
                  this.outgoingPage, var18, var19 - this.outgoingScroll - 8.0F * var10 * var5, var5, var6 * this.outgoingOpacity * (1.0F - var10), 1.0F
               );
            } finally {
               this.suppressContentInput = false;
            }
         }

         if (var10 >= 1.0F) {
            this.outgoingPage = null;
         }

         var17 = this.renderPage(this.page, var18, var19 - this.scroll, var5, var6, var10);
      } finally {
         RecoveredMfClass.popScissor();
      }

      float var281 = var11 - var9;
      this.maxScroll = Math.max(0.0F, (var17 + 28.0F) * var5 - var281);
      this.targetScroll = RecoveredVnClass.clamp(this.targetScroll, 0.0F, this.maxScroll);
      this.scroll = RecoveredVnClass.clamp(this.scroll, 0.0F, this.maxScroll);
      if (this.maxScroll > 0.5F) {
         float var29 = var281 - 16.0F * var5;
         float var20 = Math.max(24.0F * var5, var29 * (var281 / (var281 + this.maxScroll)));
         float var21 = var9 + 8.0F * var5 + (var29 - var20) * (this.scroll / this.maxScroll);
         RecoveredMfClass.rect(var16 - 6.0F * var5, var21, 3.0F * var5, var20)
            .color(RecoveredVnClass.alpha(536870911, var6 * var10))
            .radius(1.5F * var5)
            .draw();
      }

      if (var12 != 0) {
         if (this.expandedCosmetic != null && var14 > 0.002F) {
            float var30 = var1 + var3 - 14.0F * var5 - 258.0F * var5 * var14;
            this.renderExpandedCosmetic(
               var30, var9 + 14.0F * var5, 258.0F * var5, var11 - var9 - 14.0F * var5 * 2.0F, var16, var1 + var3 - 14.0F * var5, var5, var6 * var10 * var14
            );
         }

         this.renderCosmeticFooter(var8, var11, this.contentW, 36.0F * var5, var5, var6 * var10);
      }
   }

   public void removed() {
      this.releaseEspPreviews();

      for (GuiEntityRenderer var2 : this.cosmeticRendererPool) {
         var2.close();
      }

      this.cosmeticRendererPool.clear();
      this.cosmeticStates.clear();
      this.cosmeticRenderers.clear();
      this.cosmeticPreviews.clear();
      this.cosmeticPlayer = null;
      super.removed();
   }

   private float renderCosmeticsPage(float var1, float var2, float var3, float var4, float var5) {
      String[] var6 = new String[]{"head", "wings", "backpacks", "arms", "legs", "pets", "swords", "target_esp"};
      String[] var7 = new String[]{"Head", "Wings", "Backpacks", "Arms", "Legs", "Pets", "Swords", "TargetESP"};
      float var8 = var1;

      for (int var9 = 0; var9 < var6.length; var9++) {
         boolean var10 = var6[var9].equals(this.cosmeticNav);
         float var11 = RecoveredVnClass.clamp(this.motion("cosmetic-nav:" + var6[var9], var10 ? 1.0F : 0.0F), 0.0F, 1.0F);
         float var12 = this.hovered(var8, var2, 56.0F * var4, 28.0F * var4) ? 1.0F : 0.0F;
         float var13 = Math.max(46.0F * var4, RecoveredVnClass.width(RecoveredUuClass.text(var7[var9]), 9.0F * var4, 600) + 18.0F * var4);
         float var14 = 2.0F * var4 * var11;
         RecoveredVnClass.glass(
            var8,
            var2 - var14,
            var13,
            28.0F * var4,
            10.0F * var4,
            RecoveredVnClass.mix(184549375, RecoveredVnClass.alpha(this.accent(), 0.17F), var11),
            452984831,
            var12,
            RecoveredVnClass.mix(318767103, RecoveredVnClass.alpha(this.accent(), 0.62F), var11),
            RecoveredVnClass.alpha(this.accent(), 0.72F),
            false,
            var4,
            var5
         );
         RecoveredVnClass.textCenter(
            var8 + var13 * 0.5F,
            var2 + 14.0F * var4 - var14,
            9.0F * var4,
            RecoveredUuClass.text(var7[var9]),
            RecoveredVnClass.mix(this.secondary(), this.accent(), var11),
            600,
            var5
         );
         this.hit(RecoveredVlClass.COSMETIC_NAV, var6[var9], null, var8, var2 - var14, var13, 28.0F * var4);
         var8 += var13 + 5.0F * var4;
      }

      float var18 = var2 + 42.0F * var4;
      byte var19 = 3;
      float var20 = 10.0F * var4;
      float var21 = (var3 - var20 * (var19 - 1)) / var19;
      float var22 = 184.0F * var4;
      int var23;
      if ("target_esp".equals(this.cosmeticNav)) {
         List<RecoveredVkClass.EspEntry> var15 = this.targetEspEntries();
         var23 = var15.size();

         for (int var16 = 0; var16 < var15.size(); var16++) {
            RecoveredVkClass.EspEntry var17 = var15.get(var16);
            this.renderCosmeticPlayerCard(
               var17,
               RecoveredUuClass.text(var17.name()),
               this.espModule().selectedEffect().equals(var17.name()),
               var16,
               var19,
               var1,
               var18,
               var21,
               var22,
               var20,
               var4,
               var5
            );
         }
      } else if ("swords".equals(this.cosmeticNav)) {
         List<RecoveredUwClass.SwordEntry> var24 = this.cosmetica.swords(this.search);
         var23 = var24.size();

         for (int var27 = 0; var27 < var24.size(); var27++) {
            RecoveredUwClass.SwordEntry var29 = var24.get(var27);
            this.renderCosmeticPlayerCard(
               var29, var29.displayName(), this.cosmetica.isSwordSelected(var29), var27, var19, var1, var18, var21, var22, var20, var4, var5
            );
         }
      } else {
         List<RecoveredUwClass.Entry> var25 = this.cosmetica.entries(this.cosmeticNav, this.search);
         var23 = var25.size();

         for (int var28 = 0; var28 < var25.size(); var28++) {
            RecoveredUwClass.Entry var30 = var25.get(var28);
            this.renderCosmeticPlayerCard(
               var30, var30.displayName(), this.cosmetica.isSelected(var30), var28, var19, var1, var18, var21, var22, var20, var4, var5
            );
         }
      }

      int var26 = (var23 + var19 - 1) / var19;
      return 42.0F + (var26 == 0 ? 0.0F : var26 * (var22 / var4) + Math.max(0, var26 - 1) * 10.0F);
   }

   private void sidebarButton(Object var1, String var2, String var3, float var4, float var5, float var6, float var7, boolean var8, float var9, float var10) {
      float var11 = RecoveredVnClass.clamp(this.motion("side:" + var2, var8 ? 1.0F : 0.0F), 0.0F, 1.0F);
      boolean var12 = this.hovered(var5, var6, var7, var7);
      float var13 = RecoveredVnClass.clamp(this.motion("side-hover:" + var2, var12 ? 1.0F : 0.0F), 0.0F, 1.0F);
      RecoveredVnClass.glass(
         var5,
         var6,
         var7,
         var7,
         11.0F * var9,
         RecoveredVnClass.mix(184549375, 452984831, var13),
         RecoveredVnClass.alpha(this.accent(), 0.16F),
         var11,
         RecoveredVnClass.mix(234881023, 654311423, var13),
         RecoveredVnClass.alpha(this.accent(), 0.55F),
         false,
         var9,
         var10
      );
      int var14 = RecoveredVnClass.mix(RecoveredVnClass.mix(this.tertiary(), this.secondary(), var13), this.accent(), var11);
      RecoveredVnClass.icon(RecoveredMzClass.clickGuiIcons(), var3, var5 + var7 * 0.5F, var6 + var7 * 0.5F, (13.0F + 1.5F * var11) * var9, var14, var10);
      this.hit(RecoveredVlClass.CATEGORY, var1, null, var5, var6, var7, var7);
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (!this.closing && this.minecraft != null && this.minecraft.isWindowActive()) {
         double var3 = var1.x();
         double var5 = var1.y();
         int var7 = var1.button();
         if (this.bindingModule == null && this.bindingSetting == null) {
            RecoveredVkClass.Region var8 = this.findRegion(var3, var5);
            RecoveredVlClass var9 = var8 == null ? null : var8.kind;
            if (this.pickerTarget != null
               && !this.pickerClosing
               && (var9 == null || !var9.isPicker())
               && var9 != RecoveredVlClass.COLOR
               && var9 != RecoveredVlClass.THEME_SLOT) {
               this.closePicker();
               return true;
            }

            if (this.pickerHexFocused && var9 != RecoveredVlClass.PICKER_HEX) {
               this.commitPickerHex();
            }

            if (var9 != RecoveredVlClass.SEARCH) {
               this.searchFocused = false;
            }

            if (var9 != RecoveredVlClass.THEME_NAME) {
               this.themeNameFocused = false;
            }

            if (this.editingString != null && (var9 != RecoveredVlClass.STRING || var8.target != this.editingString)) {
               this.commitStringEdit();
            }

            if (this.openDropdown != null && (var9 != RecoveredVlClass.MODE && var9 != RecoveredVlClass.MULTI || var8.target != this.openDropdown)) {
               this.openDropdown = null;
            }

            if (var8 == null) {
               return false;
            }

            switch (var9) {
               case PICKER_SV:
               case PICKER_HUE:
               case PICKER_ALPHA:
                  if (var7 != 0) {
                     return true;
                  }

                  this.pickerDrag = var9;
                  this.updatePicker(var8, var3, var5);
                  return true;
               case WINDOW:
               case PICKER:
                  return true;
               case HEADER:
                  if (var7 == 2) {
                     windowOffsetX = 0.0F;
                     windowOffsetY = 0.0F;
                  } else if (var7 == 0) {
                     this.draggingWindow = true;
                     this.dragOffsetX = windowOffsetX - (float)var3;
                     this.dragOffsetY = windowOffsetY - (float)var5;
                  }

                  return true;
               case CATEGORY:
                  if (var7 != 0) {
                     return true;
                  } else if (var8.target == LANGUAGE_BUTTON) {
                     RecoveredUuClass.toggle();
                     return true;
                  } else {
                     if (var8.target == COSMETICS_PAGE) {
                        this.cosmeticsPage = true;
                        this.themesPage = false;
                     } else {
                        if (var8.target == BINDS_PAGE) {
                           this.minecraft.setScreenAndShow(new RecoveredUmClass(this.modules, this.themes, this.config, this.clickGui));
                           return true;
                        }

                        if (var8.target == THEMES_PAGE) {
                           this.cosmeticsPage = false;
                           this.themesPage = true;
                        } else {
                           this.cosmeticsPage = false;
                           this.themesPage = false;
                           this.category = (Category)var8.target;
                        }
                     }

                     this.setSearch("");
                     this.invalidateContentHits();
                     this.scroll = 0.0F;
                     this.targetScroll = 0.0F;
                     lastCategory = this.category;
                     lastThemesPage = this.themesPage;
                     return true;
                  }
               case COSMETIC_NAV:
                  if (var7 == 0 && var8.target instanceof String var21) {
                     if (!var21.equals(this.cosmeticNav)) {
                        this.cosmeticNav = var21;
                        this.cosmeticNavChangedAt = System.nanoTime();
                        if (this.cosmeticPreviewOpen) {
                           Object var25;
                           if ("target_esp".equals(var21)) {
                              List<RecoveredVkClass.EspEntry> var28 = this.targetEspEntries();
                              var25 = var28.stream()
                                 .filter(var1x -> this.espModule().selectedEffect().equals(var1x.name()))
                                 .findFirst()
                                 .orElse(var28.isEmpty() ? null : var28.get(0));
                           } else if ("swords".equals(var21)) {
                              List<RecoveredUwClass.SwordEntry> var29 = this.cosmetica.swords(this.search);
                              var25 = var29.stream().filter(this.cosmetica::isSwordSelected).findFirst().orElse(var29.isEmpty() ? null : var29.get(0));
                           } else {
                              List<RecoveredUwClass.Entry> var30 = this.cosmetica.entries(var21, this.search);
                              var25 = var30.stream().filter(this.cosmetica::isSelected).findFirst().orElse(var30.isEmpty() ? null : var30.get(0));
                           }

                           if (var25 != null) {
                              this.focusCosmeticPreview(var25);
                           } else {
                              this.closeCosmeticPreview();
                           }
                        }
                     }

                     this.config.setCosmeticSubcategory(var21);
                     this.config.save();
                     this.scroll = this.targetScroll = 0.0F;
                     this.invalidateContentHits();
                  }

                  return true;
               case COSMETIC:
               case COSMETIC_PREVIEW_EQUIP:
                  if (var7 == 0) {
                     if (var9 == RecoveredVlClass.COSMETIC && this.cosmeticPreviewOpen) {
                        this.focusCosmeticPreview(var8.target);
                     }

                     if (var8.target instanceof RecoveredUwClass.Entry var20) {
                        this.cosmetica.select(var20);
                     } else if (var8.target instanceof RecoveredUwClass.SwordEntry var23) {
                        this.cosmetica.selectSword(var23);
                     } else if (var8.target instanceof RecoveredVkClass.EspEntry var27) {
                        this.espModule().selectCatalogEffect(var27.name());
                     }

                     this.config.save();
                  } else if (var7 == 1 && var9 == RecoveredVlClass.COSMETIC) {
                     this.openCosmeticPreview(var8.target);
                  }

                  return true;
               case COSMETIC_PREVIEW_CLOSE:
                  if (var7 == 0 || var7 == 1) {
                     this.closeCosmeticPreview();
                  }

                  return true;
               case COSMETIC_PREVIEW_ROTATE:
                  if (var7 == 0 && this.cosmeticPreviewOpen) {
                     this.cosmeticPreviewDragging = true;
                  }

                  return true;
               case SEARCH:
                  if (var7 == 1) {
                     this.setSearch("");
                  }

                  this.searchFocused = true;
                  return true;
               case MODULE:
                  Module var19 = (Module)var8.target;
                  if (var7 == 0) {
                     var19.toggle();
                     this.config.save();
                  } else if (var7 == 1) {
                     if (!COLLAPSED.add(var19)) {
                        COLLAPSED.remove(var19);
                     }

                     this.invalidateContentHits();
                  } else if (var7 == 2) {
                     this.bindingModule = var19;
                  }

                  return true;
               case MODULE_BIND:
                  Module var18 = (Module)var8.target;
                  if (var7 == 1) {
                     var18.setKeyBind(-1);
                     this.config.save();
                  } else {
                     this.bindingModule = var18;
                  }

                  return true;
               case BOOLEAN:
                  if (var7 != 0) {
                     return true;
                  }

                  ((BooleanSetting)var8.target).toggle();
                  this.config.save();
                  return true;
               case NUMBER:
                  if (var7 != 0) {
                     return true;
                  }

                  this.activeSlider = (NumberSetting)var8.target;
                  this.activeSliderRegion = var8;
                  this.updateSlider(var8, var3);
                  return true;
               case MODE:
                  ModeSetting var17 = (ModeSetting)var8.target;
                  if (var8.value == null) {
                     if (var7 == 0) {
                        this.openDropdown = this.openDropdown == var17 ? null : var17;
                     } else if (var7 == 1) {
                        var17.cycle(1);
                        this.config.save();
                     }
                  } else if (var7 == 0) {
                     var17.set(var8.value);
                     this.openDropdown = null;
                     this.config.save();
                  }

                  return true;
               case MULTI:
                  if (var7 != 0) {
                     return true;
                  }

                  ModeSetSetting var16 = (ModeSetSetting)var8.target;
                  if (var8.value == null) {
                     this.openDropdown = this.openDropdown == var16 ? null : var16;
                  } else {
                     var16.toggle(var8.value);
                     this.config.save();
                  }

                  return true;
               case STRING:
                  if (var7 != 0) {
                     return true;
                  }

                  StringSetting var15 = (StringSetting)var8.target;
                  if (this.editingString != var15) {
                     this.editingString = var15;
                     this.stringBuffer = var15.get() == null ? "" : var15.get();
                  }

                  return true;
               case COLOR:
                  if (var7 != 0) {
                     return true;
                  }

                  ColorSetting var14 = (ColorSetting)var8.target;
                  if (this.pickerTarget instanceof RecoveredVkClass.SettingPicker var22 && var22.setting == var14 && !this.pickerClosing) {
                     this.closePicker();
                  } else {
                     this.openPicker(new RecoveredVkClass.SettingPicker(var14), var8);
                  }

                  return true;
               case KEYBIND:
                  if (var7 != 1 && (var7 != 0 || !"\u0000clear".equals(var8.value))) {
                     if (var7 == 0) {
                        this.bindingSetting = (KeybindSetting)var8.target;
                     }
                  } else {
                     ((KeybindSetting)var8.target).set(-1);
                     this.config.save();
                  }

                  return true;
               case BUTTON:
                  if (var7 == 0) {
                     ((ActionSetting)var8.target).press();
                  }

                  return true;
               case THEME:
                  if (var7 == 0) {
                     this.themes.select(var8.value);
                     this.config.save();
                  } else if (var7 == 1 && this.themes.removeCustom(var8.value)) {
                     this.config.save();
                  }

                  return true;
               case THEME_SLOT:
                  if (var7 != 0) {
                     return true;
                  }

                  int var10 = (Integer)var8.target;
                  if (this.pickerTarget instanceof RecoveredVkClass.SlotPicker var11 && var11.slot == var10 && !this.pickerClosing) {
                     this.closePicker();
                  } else {
                     this.openPicker(new RecoveredVkClass.SlotPicker(this, var10), var8);
                  }

                  return true;
               case THEME_NAME:
                  this.themeNameFocused = true;
                  return true;
               case THEME_ADD:
                  if (var7 == 0) {
                     this.addThemePreset();
                  }

                  return true;
               case PICKER_HEX:
                  if (!this.pickerHexFocused && this.pickerTarget != null) {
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
      } else {
         return false;
      }
   }

   private void finishBinding(int var1) {
      if (this.bindingModule != null) {
         this.bindingModule.setKeyBind(var1);
         this.bindingModule = null;
      }

      if (this.bindingSetting != null) {
         this.bindingSetting.set(var1);
         this.bindingSetting = null;
      }

      this.config.save();
   }

   private void renderExpandedCosmetic(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (!(var6 <= var5) && !(var4 <= 0.0F)) {
         Object var9 = this.expandedCosmetic;
         String var10 = var9 instanceof RecoveredUwClass.Entry var13
            ? var13.displayName()
            : (
               var9 instanceof RecoveredUwClass.SwordEntry var12
                  ? var12.displayName()
                  : (var9 instanceof RecoveredVkClass.EspEntry var11 ? RecoveredUuClass.text(var11.name()) : "")
            );
         int var33 = var9 instanceof RecoveredUwClass.Entry var14
            ? (this.cosmetica.isSelected(var14) ? 1 : 0)
            : (
               var9 instanceof RecoveredUwClass.SwordEntry var36
                  ? (this.cosmetica.isSwordSelected(var36) ? 1 : 0)
                  : (var9 instanceof RecoveredVkClass.EspEntry var34 && this.espModule().selectedEffect().equals(var34.name()) ? 1 : 0)
            );
         float var35 = RecoveredVnClass.clamp(var8, 0.0F, 1.0F);
         RecoveredMfClass.pushScissor(var5, var2, var6 - var5, var4);

         try {
            RecoveredVnClass.glass(
               var1,
               var2,
               var3,
               var4,
               16.0F * var7,
               706024988,
               587202559,
               0.0F,
               RecoveredVnClass.alpha(this.accent(), 0.3F),
               RecoveredVnClass.alpha(this.accent(), 0.5F),
               true,
               var7,
               var35
            );
            float var37 = 13.0F * var7;
            RecoveredMfClass.rect(var1 + var37, var2 + var37, 3.0F * var7, 23.0F * var7)
               .color(RecoveredVnClass.alpha(this.accent(), var35))
               .radius(2.0F * var7)
               .draw();
            RecoveredVnClass.text(var1 + var37 + 10.0F * var7, var2 + 18.0F * var7, 12.0F * var7, "Preview", this.primary(), 700, var35);
            RecoveredVnClass.text(
               var1 + var37 + 10.0F * var7,
               var2 + 34.0F * var7,
               9.0F * var7,
               RecoveredVnClass.ellipsize(var10, 9.0F * var7, 500, var3 - 70.0F * var7),
               this.secondary(),
               500,
               var35
            );
            float var38 = var1 + var3 - 35.0F * var7;
            float var15 = var2 + 12.0F * var7;
            RecoveredVnClass.glass(
               var38, var15, 23.0F * var7, 23.0F * var7, 8.0F * var7, this.hovered(var38, var15, 23.0F * var7, 23.0F * var7) ? 1.0F : 0.0F, false, var7, var35
            );
            RecoveredVnClass.textCenter(var38 + 11.5F * var7, var15 + 11.5F * var7, 13.0F * var7, "×", this.primary(), 600, var35);
            this.hit(RecoveredVlClass.COSMETIC_PREVIEW_CLOSE, var9, null, var38, var15, 23.0F * var7, 23.0F * var7);
            float var16 = var1 + var37;
            float var17 = var2 + 52.0F * var7;
            float var18 = var3 - 2.0F * var37;
            float var19 = var4 - 118.0F * var7;
            RecoveredMfClass.rect(var16, var17, var18, var19)
               .color(RecoveredVnClass.alpha(571478040, var35))
               .border(RecoveredVnClass.line(var7), RecoveredVnClass.alpha(234881023, var35))
               .radius(12.0F * var7)
               .draw();
            float var20 = var18 * 0.68F;
            RecoveredMfClass.rect(var16 + (var18 - var20) * 0.5F, var17 + var19 - 17.0F * var7, var20, 2.0F * var7)
               .color(RecoveredVnClass.alpha(this.accent(), var35 * 0.4F))
               .radius(2.0F * var7)
               .draw();
            this.cosmeticPreviewRotation = this.cosmeticPreviewRotation
               + (this.cosmeticPreviewRotationTarget - this.cosmeticPreviewRotation) * (1.0F - (float)Math.exp(-this.delta * 19.0F));
            int var21 = Math.round(var16 + 3.0F * var7);
            int var22 = Math.round(var17 + 3.0F * var7);
            int var23 = Math.round(var16 + var18 - 3.0F * var7);
            int var24 = Math.round(var17 + var19 - 3.0F * var7);
            int var25 = Math.max(var21, (int)Math.ceil(var5));
            int var26 = Math.min(var23, (int)Math.floor(var6));
            if (var26 > var25 && var24 > var22 && var35 > 0.01F) {
               float var27 = var9 instanceof RecoveredVkClass.EspEntry var29
                  ? (var29.name().equals("Deadheads") ? 5.2F : 2.8F)
                  : (var9 instanceof RecoveredUwClass.Entry var28 && var28.category().equals("wings") ? 3.6F : 2.0F);
               float var40 = Math.min(var18 * 0.9F / var27, var19 * 0.43F);
               this.cosmeticPreviews
                  .add(
                     new RecoveredVkClass.CosmeticPreviewRequest(
                        var9,
                        var21,
                        var22,
                        var23,
                        var24,
                        var25,
                        var22,
                        var26,
                        var24,
                        var40 * (0.9F + 0.1F * this.cosmeticPreviewAmount),
                        this.cosmeticPreviewRotation,
                        var35,
                        -1.0F
                     )
                  );
            }

            this.hit(RecoveredVlClass.COSMETIC_PREVIEW_ROTATE, var9, null, var16, var17, var18, var19);
            RecoveredVnClass.textCenter(
               var1 + var3 * 0.5F,
               var2 + var4 - 56.0F * var7,
               9.0F * var7,
               RecoveredUuClass.isRussian() ? "Перетащи, чтобы повернуть" : "Drag to rotate",
               this.secondary(),
               500,
               var35
            );
            float var39 = var2 + var4 - 40.0F * var7;
            RecoveredVnClass.glass(
               var16,
               var39,
               var18,
               27.0F * var7,
               9.0F * var7,
               RecoveredVnClass.alpha(this.accent(), var33 != 0 ? 0.11F : 0.23F),
               RecoveredVnClass.alpha(this.accent(), 0.35F),
               this.hovered(var16, var39, var18, 27.0F * var7) ? 1.0F : 0.0F,
               RecoveredVnClass.alpha(this.accent(), 0.34F),
               RecoveredVnClass.alpha(this.accent(), 0.65F),
               false,
               var7,
               var35
            );
            RecoveredVnClass.textCenter(
               var1 + var3 * 0.5F,
               var39 + 13.5F * var7,
               10.0F * var7,
               var9 instanceof RecoveredVkClass.EspEntry
                  ? (RecoveredUuClass.isRussian() ? (var33 != 0 ? "Выбрано" : "Выбрать") : (var33 != 0 ? "Selected" : "Select"))
                  : (RecoveredUuClass.isRussian() ? (var33 != 0 ? "Снять" : "Надеть") : (var33 != 0 ? "Unequip" : "Equip")),
               this.accent(),
               700,
               var35
            );
            this.hit(RecoveredVlClass.COSMETIC_PREVIEW_EQUIP, var9, null, var16, var39, var18, 27.0F * var7);
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   @Override
   public int primary() {
      return this.themes.textPrimary();
   }

   @Override
   public StringSetting editingString() {
      return this.editingString;
   }

   @Override
   public float motion(String var1, float var2) {
      RecoveredVkClass.Motion var3 = this.motions.computeIfAbsent(var1, var1x -> new RecoveredVkClass.Motion(var2));
      var3.update(var2, this.delta, this.frame);
      return var3.value;
   }

   private void openCosmeticPreview(Object var1) {
      if (this.cosmeticPreviewOpen && var1.equals(this.expandedCosmetic)) {
         this.closeCosmeticPreview();
      } else {
         this.focusCosmeticPreview(var1);
      }
   }

   private void commitStringEdit() {
      if (this.editingString != null) {
         this.editingString.set(this.stringBuffer);
         this.editingString = null;
         this.stringBuffer = "";
         this.config.save();
      }
   }

   private void openPicker(RecoveredVkClass.PickerTarget var1, RecoveredVkClass.Region var2) {
      float var3 = this.targetScale();
      float var4 = 200.0F * var3;
      this.pickerTarget = var1;
      this.pickerClosing = false;
      this.pickerAnimationAt = System.nanoTime();
      float var5 = this.pickerHeight() * var3;
      this.pickerX = var2.x + var2.w - var4;
      this.pickerY = var2.y + var2.h + 6.0F * var3;
      if (this.pickerY + var5 > this.height - 4.0F) {
         this.pickerY = var2.y - var5 - 6.0F * var3;
      }

      int var6 = var1.get();
      float[] var7 = Color.RGBtoHSB(var6 >> 16 & 0xFF, var6 >> 8 & 0xFF, var6 & 0xFF, null);
      this.pickerHue = var7[0];
      this.pickerSaturation = var7[1];
      this.pickerValue = var7[2];
      this.pickerAlpha = var1.hasAlpha() ? (var6 >>> 24 & 0xFF) / 255.0F : 1.0F;
      this.pickerHexFocused = false;
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   private float pickerAnimation() {
      if (this.pickerTarget == null) {
         return 0.0F;
      }

      if (this.pickerClosing) {
         float var1 = 1.0F - RecoveredVnClass.clamp((float)elapsedMs(this.pickerAnimationAt) / 150.0F, 0.0F, 1.0F);
         if (var1 <= 0.0F) {
            this.pickerTarget = null;
            this.pickerClosing = false;
            return 0.0F;
         } else {
            return this.ease(var1);
         }
      } else {
         return this.ease(RecoveredVnClass.clamp((float)elapsedMs(this.pickerAnimationAt) / 180.0F, 0.0F, 1.0F));
      }
   }

   private float ease(float var1) {
      if (this.clickGui.transition().is("Linear")) {
         return var1;
      }

      float var2 = 1.0F - var1;
      return 1.0F - var2 * var2 * var2;
   }

   private RecoveredVkClass.Region findRegion(RecoveredVlClass var1) {
      for (int var2 = this.regions.size() - 1; var2 >= 0; var2--) {
         if (this.regions.get(var2).kind == var1) {
            return this.regions.get(var2);
         }
      }

      return null;
   }

   public record ContentPage(Object section, List<Module> modules) {
      public ContentPage {
      }
   }

   public record CosmeticPreviewRequest(
      Object target,
      int left,
      int top,
      int right,
      int bottom,
      int clipLeft,
      int clipTop,
      int clipRight,
      int clipBottom,
      float scale,
      float rotation,
      float opacity,
      float animationSeconds
   ) {
      public CosmeticPreviewRequest {
      }
   }

   public record EspEntry(String name) {
      public EspEntry {
      }
   }

   public static final class Motion {
      private float value;
      private float velocity;
      private int frame = Integer.MIN_VALUE;

      private Motion(float var1) {
         this.value = var1;
      }

      private void update(float var1, float var2, int var3) {
         this.update(var1, var2, var3, 220.0F, 27.0F, -0.08F, 1.08F);
      }

      private void update(float var1, float var2, int var3, float var4, float var5, float var6, float var7) {
         if (this.frame != var3) {
            this.frame = var3;
            float var8 = (var1 - this.value) * var4 - this.velocity * var5;
            this.velocity += var8 * var2;
            this.value = this.value + this.velocity * var2;
            if (Math.abs(var1 - this.value) < 5.0E-4F && Math.abs(this.velocity) < 0.002F) {
               this.value = var1;
               this.velocity = 0.0F;
            }

            this.value = RecoveredVnClass.clamp(this.value, var6, var7);
         }
      }
   }

   public interface PickerTarget {
      boolean hasAlpha();

      void set(int var1);

      int get();
   }

   public record Region(RecoveredVlClass kind, Object target, String value, float x, float y, float w, float h) {
      public Region {
      }
   }

   public static final class SettingPicker implements RecoveredVkClass.PickerTarget {
      private final ColorSetting setting;

      @Override
      public boolean hasAlpha() {
         return this.setting.hasAlpha();
      }

      @Override
      public int get() {
         return this.setting.get();
      }

      @Override
      public void set(int var1) {
         this.setting.set(var1);
      }

      private SettingPicker(ColorSetting var1) {
         this.setting = var1;
      }
   }

   public static final class SlotPicker implements RecoveredVkClass.PickerTarget {
      private final RecoveredVkClass this$0;
      private final int slot;

      @Override
      public void set(int var1) {
         this.this$0.themes.setSlot(this.slot, var1);
      }

      @Override
      public int get() {
         return this.this$0.themes.slot(this.slot);
      }

      @Override
      public boolean hasAlpha() {
         return this.slot != 1;
      }

      private SlotPicker(RecoveredVkClass param1, int nullx) {
         Objects.requireNonNull(param1);
         this.this$0 = param1;
         super();
         this.slot = nullx;
      }
   }

   public static final class ValueTransition {
      private int previousColor;
      private int color;
      private String text;
      private String previousText;
      private long changedAt;

      private ValueTransition(String var1, int var2) {
         this.text = var1;
         this.color = var2;
      }
   }
}
