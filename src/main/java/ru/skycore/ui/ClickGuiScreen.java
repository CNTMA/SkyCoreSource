package ru.skycore.ui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import ru.skycore.config.ConfigManager;
import ru.skycore.input.KeyInput;
import ru.skycore.integration.IrcClient;
import ru.skycore.integration.IrcHistory;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.misc.IRCModule;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredPkClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.recovered.RecoveredUhClass;
import ru.skycore.recovered.RecoveredUiClass;
import ru.skycore.recovered.RecoveredUjClass;
import ru.skycore.recovered.RecoveredUlClass;
import ru.skycore.recovered.RecoveredUoClass;
import ru.skycore.recovered.RecoveredUpClass;
import ru.skycore.recovered.RecoveredUtClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredUyClass;
import ru.skycore.recovered.RecoveredUzClass;
import ru.skycore.recovered.RecoveredVaClass;
import ru.skycore.recovered.RecoveredWmClass;
import ru.skycore.recovered.RecoveredWzClass;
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
import ru.skycore.ui.hud.WatermarkHud;

public final class ClickGuiScreen extends Screen implements RecoveredUzClass {
   private static final int SURFACE_ENABLED = 100663295;
   private final Map<Module, ClickGuiScreen.MotionState> moduleEnableStates;
   private static final Identifier AVATAR = RecoveredPkClass.TEXTURE;
   private final Map<String, ClickGuiScreen.MotionState> namedStates;
   private float profileOnlineScrollTrackY;
   private static final float PROFILE_POPUP_MIN_CENTER = 0.12F;
   private static final Object COLOR_ACCENT = new Object();
   private boolean profileIrcScrollDragging;
   private float profileIrcScrollThumbH;
   private float profileOnlineListX;
   private float profileIrcScroll;
   private final ClickGUIModule clickGui;
   private float profileFriendsScrollThumbH;
   private float lastScale;
   private float profileOnlineScroll;
   private float profileIrcMessagesY;
   private boolean pickerClosing;
   private static final Object COLOR_BASE = new Object();
   private static final int KNOB_OFF = 1040187391;
   private static final Object COLOR_PRIMARY = new Object();
   private static final int MODULE_DISABLED = 67108863;
   private boolean closing;
   private final Map<Module, ClickGuiScreen.MotionState> moduleOpenStates;
   private ClickGuiScreen.PickerTarget pickerTarget;
   private static final float PROFILE_POPUP_SCREEN_FILL = 0.78F;
   private float profileIrcMessagesW;
   private float profileIrcMessagesX;
   private float profileFriendsScroll;
   private static final int CHIP_BORDER = 318767103;
   private long pickerAnimationAt;
   private float profileOnlineListH;
   private String profileIrcDmLabel;
   private StringSetting editingString;
   private float animationDelta;
   private final List<RecoveredUpClass> regions;
   private static final int BORDER = 234881023;
   private final List<ClickGuiScreen.PanelState> panels;
   private static final float PROFILE_FRIENDS_CHAT_MIN_WIDTH = 118.0F;
   private long profilePopupOpenedAt;
   private final ConfigManager config;
   private final Map<Object, Integer> displayedColors;
   private static final long CLOSE_MS = 320L;
   private Module bindingModule;
   private final long openedAt;
   private String profileSelectedFriend;
   private boolean profileFriendsScrollDragging;
   private static final int SURFACE = 100663295;
   private float profileFriendsScrollTrackH;
   private float profileFriendsListX;
   private boolean searchFocused;
   private final Map<Setting<?>, ClickGuiScreen.MotionState> settingStates;
   private final ThemeManager themes;
   private static final int MODULE_ENABLED = 100663295;
   private static final int FIELD = 67108863;
   private static final int TEXT_TERTIARY = 2063597567;
   private float profileFriendMenuX;
   private static final float PROFILE_POPUP_MAX_SCALE = 1.35F;
   private NumberSetting activeSlider;
   private String profileSelectedOnline;
   private final Map<Theme, ClickGuiScreen.MotionState> themeStates;
   private float pickerY;
   private float profilePopupCenterY;
   private float closingGuiFrom;
   private String profileIrcDmPeer;
   private float pickerX;
   private static final Object COLOR_SECONDARY = new Object();
   private final ModuleRegistry modules;
   private float pickerHue;
   private float pickerValue;
   private static final Object COLOR_TERTIARY = new Object();
   private static final float PROFILE_POPUP_MIN_SCALE = 0.45F;
   private String profileIrcDraft;
   private static final Object COLOR_HUD = new Object();
   private float profileOnlineScrollThumbH;
   private float pickerAlpha;
   private float dragOffsetX;
   private int animationFrame;
   private float profileFriendMenuW;
   private float profileIrcMaxScroll;
   private static final int CHIP_IDLE = 117440511;
   private static final int SWITCH_OFF = 184549375;
   private float profileFriendsListH;
   private boolean windowFocused;
   private float renderScaleVelocity;
   private static final long OPEN_MS = 360L;
   private float profileOnlineScrollDragOffset;
   private static final int TEXT_SECONDARY = -1191182337;
   private static final long MAC_SPRING_MS = 220L;
   private static final Object COLOR_GUI = new Object();
   private float animatedScale;
   private boolean profilePopupOpen;
   private static final float PROFILE_FRIENDS_CHAT_GAP = 6.0F;
   private float profileFriendsListY;
   private final Map<Setting<?>, RecoveredUyClass> settingElements = new IdentityHashMap<>();
   private float pickerSaturation;
   private float profileIrcMessagesH;
   private float profileFriendsListW;
   private boolean embeddedInMenu;
   private float profileFriendsScrollTrackY;
   private static final long MAC_SEARCH_MS = 320L;
   private RecoveredUoClass pickerDrag;
   private static final float PROFILE_POPUP_HEIGHT_RATIO = 0.94F;
   private float profileFriendsMaxScroll;
   private float profileIrcScrollDragOffset;
   private ClickGuiScreen.PanelState draggingPanel;
   private static final long PICKER_OPEN_MS = 180L;
   private float profileFriendMenuH;
   private boolean profileOnlineScrollDragging;
   private float profileOnlineScrollTrackH;
   private float profileOnlineListW;
   private long embeddedOpenedAt;
   private float profileFriendMenuY;
   private RecoveredUpClass activeSliderRegion;
   private final Set<Module> expanded;
   private float profileIrcScrollTrackY;
   private String themeNameBuffer;
   private static final float PROFILE_POPUP_MAX_CENTER = 0.88F;
   private static final long MAC_PANEL_MS = 300L;
   private float profilePopupCenterX;
   private float profilePopupScale;
   private boolean themeNameFocused;
   private float profileFriendsScrollDragOffset;
   private boolean profileIrcInputFocused;
   private RecoveredUtClass.Tab profileTab;
   private static final int SEPARATOR = 100663295;
   private long lastAnimationFrame;
   private static final int TEXT_QUATERNARY = 1040187391;
   private float dragOffsetY;
   private long closingAt;
   private static final int TEXT_PRIMARY = -1;
   private boolean pickerHexFocused;
   private String stringBuffer;
   private String pickerHex;
   private static final float PROFILE_POPUP_WIDTH_SCREEN = 0.48F;
   private float profileOnlineMaxScroll;
   private float profileOnlineListY;
   private String search;
   private static final long PICKER_CLOSE_MS = 160L;
   private float profileIrcScrollTrackH;
   private KeybindSetting bindingSetting;
   private static final int FIELD_ACTIVE = 704643071;
   private GuiGraphicsExtractor frameExtractor;
   private static final long MAC_STAGGER_MS = 40L;

   private float targetScale() {
      if (this.embeddedInMenu) {
         float var1 = this.panels.isEmpty() ? Category.values().length * 232.0F : this.panels.size() * 232.0F;
         return Math.min(0.48F, Math.min((this.width * 0.44F - 24.0F) / var1, (this.height - 55.0F) / (654.0F + RecoveredUjClass.footerHeight())));
      } else {
         return RecoveredUjClass.fitScale(this.width, this.height, this.clickGui.renderFactor().get().floatValue());
      }
   }

   private void applyPickerColor() {
      if (this.pickerTarget != null) {
         int var1 = Color.HSBtoRGB(this.pickerHue, this.pickerSaturation, this.pickerValue) & 16777215;
         int var2 = this.pickerTarget.hasAlpha() ? Math.round(this.pickerAlpha * 255.0F) : 255;
         this.pickerTarget.set(var2 << 24 | var1);
      }
   }

   @Override
   public StringSetting editingString() {
      return this.editingString;
   }

   private int animatedThemeColor(Object var1, int var2) {
      Integer var3 = this.displayedColors.get(var1);
      if (var3 == null) {
         this.displayedColors.put(var1, var2);
         return var2;
      } else {
         float var4 = 1.0F - (float)Math.pow(8.0E-8F, this.animationDelta);
         int var5 = mixColor(var3, var2, var4);
         this.displayedColors.put(var1, var5);
         return var5;
      }
   }

   private float settingRawHeight(Setting<?> var1) {
      return this.elementFor(var1).rawHeight();
   }

   private String formatProfileIrcLine(IrcHistory.Entry var1, float var2, float var3) {
      if (var1 == null) {
         return "";
      }

      String var4 = switch (var1.type()) {
         case PUBLIC -> var1.author() + ": " + var1.message();
         case DM -> RecoveredUuClass.text("DM ") + (var1.peer() == null ? "?" : var1.peer()) + ": " + var1.message();
         case SYSTEM -> var1.message();
      };
      return this.truncateText(var4, var2, var3);
   }

   private void renderSetting(Setting<?> var1, float var2, float var3, float var4, float var5, float var6, ClickGuiScreen.PanelState var7, float var8) {
      this.elementFor(var1).render(this, var2, var3, var4, var5, var6, var7, var8);
   }

   private void renderProfileIrcChat(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var11 = 2.0F * var6;
      float var12 = var2 - var11 * 2.0F;
      float var13 = 12.0F * var6;
      int var14 = this.profileIrcDmPeer != null && !this.profileIrcDmPeer.isBlank() ? 1 : 0;
      String var15 = this.profileIrcDmLabel != null && !this.profileIrcDmLabel.isBlank() ? this.profileIrcDmLabel : this.profileIrcDmPeer;
      String var16 = var14 != 0 ? "Личный: " + var15 : "Общий чат";
      float var17 = var1 + var11;
      if (var14 != 0) {
         float var18 = 18.0F * var6;
         RecoveredMfClass.rect(var1 + var11, var3 - 1.0F * var6, var18, var13 + 2.0F * var6)
            .color(alpha(100663295, var7))
            .border(Math.max(0.5F, var6), alpha(234881023, var7))
            .radius(5.0F * var6)
            .draw();
         RecoveredMfClass.text(var1 + var11 + 5.0F * var6, var3, 10.0F * var6, "←")
            .font(RecoveredMzClass.forWeight(600))
            .color(alpha(this.secondaryColor(), var7))
            .draw();
         this.regions
            .add(new RecoveredUpClass(RecoveredUoClass.PROFILE_IRC_BACK, this, null, var1 + var11, var3 - 1.0F * var6, var18, var13 + 2.0F * var6, null));
         var17 = var1 + var11 + var18 + 4.0F * var6;
      }

      RecoveredMfClass.text(var17, var3, var13, var16).font(RecoveredMzClass.forWeight(500)).color(alpha(this.secondaryColor(), var7)).draw();
      boolean var56 = IrcClient.isUserEnabled();
      boolean var19 = IrcClient.isConnected();
      String var20 = !var56 ? "выкл." : (var19 ? "онлайн" : "…");
      int var21 = !var56 ? this.tertiaryColor() : (var19 ? -8527974 : this.secondaryColor());
      float var22 = 10.0F * var6;
      float var23 = RecoveredMzClass.forWeight(500).getWidth(var20, var22);
      RecoveredMfClass.text(var1 + var2 - var11 - var23, var3 + 1.0F * var6, var22, var20)
         .font(RecoveredMzClass.forWeight(500))
         .color(alpha(var21, var7))
         .draw();
      float var24 = 30.0F * var6;
      float var25 = 6.0F * var6;
      float var26 = var5 - var24;
      float var27 = var4;
      float var28 = var26 - var25;
      float var29 = var28 - var27;
      if (!(var29 <= 8.0F * var6)) {
         List<IrcHistory.Entry> var30 = IrcHistory.snapshotForView(this.profileIrcDmPeer);
         float var31 = 15.5F * var6 * this.profilePopupScale;
         float var32 = var31 + 7.0F * var6;
         ArrayList var33 = new ArrayList();

         for (Object recoveredElement312 : var30) {
            IrcHistory.Entry var35 = (IrcHistory.Entry)recoveredElement312;
            var33.add(this.formatProfileIrcLine(var35, var12, var31));
         }

         if (var33.isEmpty()) {
            var33.add(var14 != 0 ? "Напишите первое сообщение" : "Сообщения IRC появятся здесь");
         }

         float var57 = var33.size() * var32;
         this.profileIrcMaxScroll = Math.max(0.0F, var57 - var29);
         float var58 = this.profileIrcScroll = clamp(this.profileIrcScroll, 0.0F, this.profileIrcMaxScroll);
         float var36 = 5.0F * var6;
         float var37 = 4.0F * var6;
         float var38 = var12 - var36 - var37;
         float var39 = var1 + var11 + var38 + var36;
         float var40 = var27;
         this.profileIrcMessagesX = var1 + var11;
         this.profileIrcMessagesY = var27;
         this.profileIrcMessagesW = var12;
         this.profileIrcMessagesH = var29;
         this.profileIrcScrollTrackY = var40;
         this.profileIrcScrollTrackH = var29;
         RecoveredMfClass.pushScissor(var1 + var11, var27, var38, var29);

         try {
            float var41 = var27 - var58;

            for (int var42 = 0; var42 < var33.size(); var42++) {
               String var43 = (String)var33.get(var42);
               if (!(var41 + var32 < var27) && !(var41 > var28)) {
                  IrcHistory.Entry var44 = var42 < var30.size() ? var30.get(var42) : null;
                  int var45 = this.profileIrcLineColor(var44, var42 >= var30.size());
                  this.text(var1 + var11, var41, 15.5F * this.profilePopupScale, var43, var45, 500, var6, var7);
                  var41 += var32;
               } else {
                  var41 += var32;
               }
            }
         } finally {
            RecoveredMfClass.popScissor();
         }

         RecoveredMfClass.rect(var39, var40, var37, var29).color(alpha(184549375, var7)).radius(var37 * 0.5F).draw();
         int var59 = this.profileIrcMaxScroll > 0.5F && var57 > 0.0F ? 1 : 0;
         float var60 = 20.0F * var6;
         int var8;
         float var9;
         float var10;
         if (var59 != 0) {
            var10 = Math.max(var60, var29 * (var29 / var57));
            float var61 = Math.max(0.0F, var29 - var10);
            var9 = var40 + var58 / this.profileIrcMaxScroll * var61;
            var8 = 872415231;
         } else {
            var10 = var29;
            var9 = var40;
            var8 = 419430399;
         }

         this.profileIrcScrollThumbH = var10;
         RecoveredMfClass.rect(var39, var9, var37, var10).color(alpha(var8, var7)).radius(var37 * 0.5F).draw();
         Object var62 = new Object();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_IRC_SCROLL, var62, "track", var39, var40, var37, var29, null));
         if (var59 != 0) {
            this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_IRC_SCROLL, var62, "thumb", var39, var9, var37, var10, null));
         }

         float var63 = var24;
         float var64 = var12 - var63 - 4.0F * var6;
         float var46 = var1 + var11;
         int var47 = this.profileIrcInputFocused ? 100663295 : 100663295;
         RecoveredMfClass.rect(var46, var26, var64, var24)
            .color(alpha(var47, var7))
            .border(Math.max(0.5F, var6), alpha(234881023, var7))
            .radius(7.0F * var6)
            .draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_IRC_INPUT, this, null, var46, var26, var64, var24, null));
         String var48 = this.profileIrcDraft;
         String var49 = var48.isEmpty() ? (this.profileIrcInputFocused ? "" : (var14 != 0 ? "Личное сообщение…" : "Сообщение…")) : var48;
         int var50 = var48.isEmpty() && !this.profileIrcInputFocused ? this.tertiaryColor() : this.primaryColor();
         float var51 = 13.5F * this.profilePopupScale;
         this.text(var46 + 8.0F * var6, var26 + (var24 - var51) * 0.5F - 0.5F * var6, 13.5F, var49, var50, 500, var6, var7);
         float var52 = var46 + var64 + 4.0F * var6;
         RecoveredMfClass.rect(var52, var26, var63, var24)
            .color(alpha(100663295, var7))
            .border(Math.max(0.5F, var6), alpha(this.accentColor(), var7 * 0.85F))
            .radius(7.0F * var6)
            .draw();
         float var53 = RecoveredMzClass.forWeight(600).getWidth("→", 14.0F * var6);
         RecoveredMfClass.text(var52 + (var63 - var53) * 0.5F, var26 + (var24 - 14.0F * var6) * 0.5F, 14.0F * var6, "→")
            .font(RecoveredMzClass.forWeight(600))
            .color(alpha(this.primaryColor(), var7))
            .draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_IRC_SEND, this, null, var52, var26, var63, var24, null));
      }
   }

   private static float circOut(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      float var1 = var0 - 1.0F;
      return (float)Math.sqrt(Math.max(0.0F, 1.0F - var1 * var1));
   }

   @Override
   public int primaryColor() {
      return this.animatedThemeColor(COLOR_PRIMARY, this.themes.textPrimary());
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static int multiplyAlpha(int var0, float var1) {
      return alpha(var0, var1);
   }

   private List<String> profileFriendsForDisplay() {
      return new ArrayList<>(RecoveredUeClass.INSTANCE.getFriends());
   }

   @Override
   public int accentColor() {
      return this.animatedThemeColor(COLOR_ACCENT, this.themes.accent());
   }

   public void enableMenuEmbedding() {
      this.embeddedInMenu = true;
      this.embeddedOpenedAt = System.nanoTime();
   }

   public boolean blocksMovementInput() {
      return this.embeddedInMenu
         || this.closing
         || this.searchFocused
         || this.themeNameFocused
         || this.profileIrcInputFocused
         || this.pickerHexFocused
         || this.editingString != null
         || this.bindingModule != null
         || this.bindingSetting != null;
   }

   @Override
   public void addHit(RecoveredUoClass var1, Object var2, String var3, float var4, float var5, float var6, float var7, Object var8) {
      this.regions.add(new RecoveredUpClass(var1, var2, var3, var4, var5, var6, var7, var8));
   }

   private void renderThemes(ClickGuiScreen.PanelState var1, float var2, float var3, float var4, float var5) {
      float var7 = var2 + 8.0F * var4;
      float var6;
      float var8 = var6 = var3 + 8.0F * var4 - var1.scroll;
      float var9 = 208.0F * var4;
      String[] var10 = new String[]{"Brand", "Text", "Secondary", "Tertiary", "Background HUD", "Background ClickGui"};

      for (int var11 = 0; var11 < var10.length; var11++) {
         int var12 = var11 + 1;
         RecoveredMfClass.rect(var7, var6, var9, 42.0F * var4)
            .color(alpha(100663295, var5))
            .border(Math.max(0.5F, var4), alpha(234881023, var5))
            .radius(8.0F * var4)
            .draw();
         this.text(var7 + 16.0F * var4, var6 + 14.0F * var4, 11.0F, RecoveredUuClass.text(var10[var11]), this.secondaryColor(), 500, var4, var5);
         float var13 = 12.0F * var4;
         RecoveredMfClass.rect(var7 + var9 - 16.0F * var4 - var13, var6 + 15.0F * var4, var13, var13)
            .color(alpha(this.displayedSlot(var12), var5))
            .radius(var13 * 0.5F)
            .draw();
         if (!this.isBuiltinThemeSelected()) {
            this.regions.add(new RecoveredUpClass(RecoveredUoClass.THEME_SLOT, var12, null, var7, var6, var9, 42.0F * var4, var1));
         }

         var6 += 50.0F * var4;
      }

      float var20 = var3 + 349.0F * var4 - var1.scroll;
      RecoveredMfClass.rect(var2, var20, 224.0F * var4, Math.max(0.5F, var4)).color(alpha(100663295, var5)).draw();
      var6 = var20 + 9.0F * var4;
      int var21 = this.themes.themes().size();

      for (int var22 = 0; var22 < var21; var22++) {
         Theme var14 = this.themes.themes().get(var22);
         boolean var15 = this.themes.currentId().equalsIgnoreCase(var14.id());
         float var16 = this.motion(this.themeStates, var14, var15);
         RecoveredMfClass.rect(var7, var6, var9, 42.0F * var4)
            .color(alpha(mixColor(100663295, 100663295, var16), var5))
            .border(Math.max(0.5F, var4), alpha(234881023, var5))
            .radius(8.0F * var4)
            .draw();
         this.text(
            var7 + 16.0F * var4,
            var6 + 14.0F * var4,
            11.0F,
            this.themes.isBuiltin(var14.id()) ? RecoveredUuClass.text(var14.name()) : var14.name(),
            mixColor(this.secondaryColor(), this.primaryColor(), var16),
            500,
            var4,
            var5
         );
         float var17 = 12.0F * var4;
         RecoveredMfClass.rect(var7 + var9 - 16.0F * var4 - var17, var6 + 15.0F * var4, var17, var17)
            .color(alpha(mixColor(var14.accent() | 0xFF000000, this.accentColor(), var16), var5))
            .radius(var17 * 0.5F)
            .draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.THEME, var14, var14.id(), var7, var6, var9, 42.0F * var4, var1));
         var6 += 50.0F * var4;
      }

      float var23 = 158.0F * var4;
      RecoveredMfClass.rect(var7, var6, var23, 42.0F * var4)
         .color(alpha(this.themeNameFocused ? 704643071 : 100663295, var5))
         .border(Math.max(0.5F, var4), alpha(234881023, var5))
         .radius(8.0F * var4)
         .draw();
      this.iconText(var7 + 16.0F * var4, var6 + 15.0F * var4, 10.0F, "l", this.tertiaryColor(), var4, var5);
      String var24 = this.themeNameBuffer.isEmpty() && !this.themeNameFocused
         ? RecoveredUuClass.text("Name...")
         : this.themeNameBuffer + (this.themeNameFocused ? "_" : "");
      this.text(
         var7 + 34.0F * var4, var6 + 14.0F * var4, 11.0F, var24, this.themeNameBuffer.isEmpty() ? this.tertiaryColor() : this.secondaryColor(), 500, var4, var5
      );
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.THEME_NAME, this.themes, null, var7, var6, var23, 42.0F * var4, var1));
      float var25 = var7 + 166.0F * var4;
      RecoveredMfClass.rect(var25, var6, 42.0F * var4, 42.0F * var4)
         .color(alpha(100663295, var5))
         .border(Math.max(0.5F, var4), alpha(234881023, var5))
         .radius(8.0F * var4)
         .draw();
      this.text(var25 + 16.0F * var4, var6 + 11.0F * var4, 16.0F, "+", this.tertiaryColor(), 500, var4, var5);
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.THEME_ADD, this.themes, null, var25, var6, 42.0F * var4, 42.0F * var4, var1));
      float var19;
      float var26 = Math.max(0.0F, (var19 = var6 + 50.0F * var4) - var8);
      float var27 = 608.0F * var4 - 16.0F * var4;
      var1.maxScroll = Math.max(0.0F, var26 - var27);
      var1.targetScroll = clamp(var1.targetScroll, 0.0F, var1.maxScroll);
   }

   private void updateWindowState() {
      if (this.minecraft != null) {
         boolean var1 = this.minecraft.isWindowActive();
         if (!var1) {
            this.cancelPointerInteractions();
         } else if (!this.windowFocused && this.width >= 32 && this.height >= 32) {
            this.cancelPointerInteractions();
            this.animatedScale = this.targetScale();
            this.renderScaleVelocity = 0.0F;
            this.lastScale = this.animatedScale;
            if (!this.panelLayoutFits(this.animatedScale)) {
               this.resetPanelLayout(this.animatedScale);
            }

            for (ClickGuiScreen.PanelState var3 : this.panels) {
               var3.x = var3.targetX;
               var3.y = var3.targetY;
               var3.velocityX = 0.0F;
               var3.velocityY = 0.0F;
            }

            this.lastAnimationFrame = System.nanoTime();
         }

         this.windowFocused = var1;
         if (var1
            && (
               this.draggingPanel != null
                  || this.activeSlider != null
                  || this.pickerDrag != null
                  || this.profileFriendsScrollDragging
                  || this.profileOnlineScrollDragging
                  || this.profileIrcScrollDragging
            )
            && GLFW.glfwGetMouseButton(this.minecraft.getWindow().handle(), 0) != 1) {
            this.cancelPointerInteractions();
            this.config.save();
         }
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (!this.closing && this.minecraft.isWindowActive()) {
         if (this.profilePopupOpen && var7 != 0.0 && !this.isShiftDown() && !this.isControlDown()) {
            if (this.profileTab == RecoveredUtClass.Tab.FRIENDS) {
               if (this.profileFriendsMaxScroll > 0.0F && this.isProfileFriendsListHovered(var1, var3)) {
                  this.profileFriendsScroll = clamp(this.profileFriendsScroll - (float)var7 * 28.0F, 0.0F, this.profileFriendsMaxScroll);
                  return true;
               }

               if (this.profileOnlineMaxScroll > 0.0F && this.isProfileOnlineListHovered(var1, var3)) {
                  this.profileOnlineScroll = clamp(this.profileOnlineScroll - (float)var7 * 28.0F, 0.0F, this.profileOnlineMaxScroll);
                  return true;
               }
            }

            if (this.profileIrcMaxScroll > 0.0F && this.isProfileIrcMessagesHovered(var1, var3)) {
               this.profileIrcScroll = clamp(this.profileIrcScroll - (float)var7 * 28.0F, 0.0F, this.profileIrcMaxScroll);
               return true;
            }
         }

         if (this.profilePopupOpen && var7 != 0.0) {
            if (this.isShiftDown()) {
               this.profilePopupCenterY = clamp(this.profilePopupCenterY - (float)var7 * 0.015F, 0.12F, 0.88F);
               this.persistProfileWindow();
               return true;
            }

            if (this.isControlDown()) {
               this.profilePopupScale = clamp(this.profilePopupScale + (float)var7 * 0.05F, 0.45F, 1.35F);
               this.persistProfileWindow();
               return true;
            }
         }

         if (this.isControlDown()) {
            ClickGuiScreen.PanelState var14 = this.findHoveredPanel(var1, var3);
            RecoveredUpClass var15 = this.findRegion(var1, var3);
            if (!this.profilePopupOpen
               && this.pickerTarget == null
               && !this.closing
               && var7 != 0.0
               && var14 != null
               && var15 != null
               && var15.panel() == var14
               && var15.kind() == RecoveredUoClass.NUMBER) {
               ((NumberSetting)var15.target()).step(var7 > 0.0 ? 1 : -1);
               this.config.save();
               return true;
            }

            if (var14 == null && var15 == null && !this.profilePopupOpen && this.pickerTarget == null && !this.closing && this.draggingPanel == null) {
               if (var7 != 0.0) {
                  NumberSetting var16 = this.clickGui.renderFactor();
                  double var17 = Math.max(0.35, Math.min(0.75, var16.get() + var7 * 0.02));
                  var16.set(Math.round(var17 * 100.0) / 100.0);
                  this.config.save();
               }

               return true;
            } else {
               return true;
            }
         } else {
            float var9 = this.currentScale();

            for (int var10 = this.panels.size() - 1; var10 >= 0; var10--) {
               ClickGuiScreen.PanelState var11 = this.panels.get(var10);
               float var12 = var11.y + 46.0F * var9;
               if (contains(var1, var3, var11.x, var12, 224.0F * var9, 608.0F * var9)) {
                  var11.targetScroll = clamp(var11.targetScroll - (float)var7 * 34.0F * var9, 0.0F, var11.maxScroll);
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private void renderColorPicker(float var1, float var2) {
      ClickGuiScreen.PickerTarget var4 = this.pickerTarget;
      if (var4 != null && !(var2 <= 0.001F)) {
         float var5 = 192.0F * var1;
         float var6 = 208.0F * var1;
         this.pickerX = clamp(this.pickerX, 4.0F, Math.max(4.0F, this.width - var5 - 4.0F));
         this.pickerY = clamp(this.pickerY, 4.0F, Math.max(4.0F, this.height - var6 - 4.0F));
         RecoveredMfClass.rect(this.pickerX, this.pickerY, var5, var6)
            .color(alpha(this.baseColor(), var2))
            .border(Math.max(0.5F, var1), alpha(234881023, var2))
            .radius(16.0F * var1)
            .blur(36.0F * var1, var2 * var2)
            .draw();
         float var7 = this.pickerX + 16.0F * var1;
         float var8 = this.pickerY + 16.0F * var1;
         float var9 = 160.0F * var1;
         float var10 = 96.0F * var1;
         int var11 = 0xFF000000 | Color.HSBtoRGB(this.pickerHue, 1.0F, 1.0F) & 16777215;
         RecoveredMfClass.rect(var7, var8, var9, var10)
            .color(alpha(-1, var2), alpha(var11, var2), alpha(var11, var2), alpha(-1, var2))
            .radius(8.0F * var1)
            .draw();
         RecoveredMfClass.rect(var7, var8, var9, var10).color(0, 0, alpha(-16777216, var2), alpha(-16777216, var2)).radius(8.0F * var1).draw();
         float var12 = 6.0F * var1;
         float var13 = var7 + this.pickerSaturation * var9 - var12 * 0.5F;
         float var14 = var8 + (1.0F - this.pickerValue) * var10 - var12 * 0.5F;
         RecoveredMfClass.rect(var13, var14, var12, var12).color(16777215).border(Math.max(0.5F, var1), alpha(-1, var2)).radius(var12 * 0.5F).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_SV, this.pickerTarget, null, var7, var8, var9, var10, null));
         float var15 = this.pickerY + 124.0F * var1;
         this.renderHueTrack(var7, var15, var9, 6.0F * var1, var2);
         float var16 = var7 + this.pickerHue * var9 - 2.0F * var1;
         RecoveredMfClass.rect(var16, var15 - 2.0F * var1, 4.0F * var1, 10.0F * var1).color(alpha(-1, var2)).radius(2.0F * var1).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_HUE, this.pickerTarget, null, var7, var15 - 4.0F * var1, var9, 14.0F * var1, null));
         float var17 = this.pickerY + 144.0F * var1;
         this.renderChecker(var7, var17, var9, 6.0F * var1, var1, var2);
         int var3;
         int var18 = var3 = this.currentPickerRgb() & 16777215;
         int var19 = 0xFF000000 | var3;
         RecoveredMfClass.rect(var7, var17, var9, 6.0F * var1)
            .color(alpha(var18, var2), alpha(var19, var2), alpha(var19, var2), alpha(var18, var2))
            .radius(3.0F * var1)
            .draw();
         float var20 = clamp(var7 + this.pickerAlpha * var9 - 2.0F * var1, var7 - 2.0F * var1, var7 + var9 - 2.0F * var1);
         RecoveredMfClass.rect(var20, var17 - 2.0F * var1, 4.0F * var1, 10.0F * var1).color(alpha(-1, var2)).radius(2.0F * var1).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_ALPHA, this.pickerTarget, null, var7, var17 - 4.0F * var1, var9, 14.0F * var1, null));
         float var21 = this.pickerY + 164.0F * var1;
         RecoveredMfClass.rect(var7, var21, var9, 28.0F * var1)
            .color(alpha(this.pickerHexFocused ? 704643071 : 67108863, var2))
            .border(Math.max(0.5F, var1), alpha(234881023, var2))
            .radius(8.0F * var1)
            .draw();
         String var22 = this.pickerHexFocused ? this.pickerHex : this.hexForColor(var4.get());
         this.text(var7 + 8.0F * var1, var21 + 8.0F * var1, 10.0F, var22, this.secondaryColor(), 500, var1, var2);
         float var23 = 12.0F * var1;
         RecoveredMfClass.rect(var7 + var9 - 20.0F * var1, var21 + 8.0F * var1, var23, var23).color(alpha(var4.get(), var2)).radius(var23 * 0.5F).draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PICKER_HEX, this.pickerTarget, null, var7, var21, var9, 28.0F * var1, null));
      }
   }

   private RecoveredUyClass elementFor(Setting<?> var1) {
      return this.settingElements.computeIfAbsent(var1, RecoveredVaClass::create);
   }

   private static float macTravel(float var0) {
      float var1 = 1.0F - clamp(var0, 0.0F, 1.0F);
      float var2 = var1 * var1 * (3.0F - 2.0F * var1);
      float var3 = Math.min(1.0F, var2 * 1.2F);
      float var4 = var2 * 0.7F;
      return clamp((var3 + var4) * 0.5F, 0.0F, 1.0F);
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

   private void renderProfileOnlineActionButton(float var1, float var2, float var3, float var4, float var5, float var6, String var7, String var8, String var9) {
      RecoveredMfClass.rect(var1 + 4.0F * var5, var2, var3 - 8.0F * var5, var4)
         .color(alpha(100663295, var6 * 0.65F))
         .border(Math.max(0.5F, var5), alpha(234881023, var6))
         .radius(6.0F * var5)
         .draw();
      float var10 = RecoveredMzClass.forWeight(500).getWidth(var7, 11.0F * var5);
      RecoveredMfClass.text(var1 + (var3 - var10) * 0.5F, var2 + (var4 - 11.0F * var5) * 0.5F, 11.0F * var5, var7)
         .font(RecoveredMzClass.forWeight(500))
         .color(alpha(this.primaryColor(), var6))
         .draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_ONLINE_ACTION, var9, var8, var1, var2, var3, var4, null));
   }

   private void startProfileDmWithSiteUser(String var1) {
      if (var1 != null && !var1.isBlank()) {
         this.profileIrcDmLabel = var1.trim();
         this.profileIrcDmPeer = var1.trim();
         this.profileIrcScroll = 0.0F;
         this.profileIrcInputFocused = true;
      }
   }

   private void renderProfileOnlineActionMenu(float var1, float var2, float var3) {
      if (this.profileSelectedOnline != null) {
         float var4 = this.profileFriendMenuX;
         float var5 = this.profileFriendMenuY;
         float var6 = this.profileFriendMenuW;
         float var7 = 28.0F * var1;
         float var8 = 4.0F * var1;
         RecoveredMfClass.rect(var4, var5, var6, this.profileFriendMenuH)
            .color(alpha(100663295, var2))
            .border(Math.max(0.5F, var1), alpha(this.accentColor(), var2 * 0.85F))
            .radius(var3)
            .draw();
         this.renderProfileOnlineActionButton(var4, var5, var6, var7, var1, var2, "Написать", "write", this.profileSelectedOnline);
         this.renderProfileOnlineActionButton(var4, var5 + var7 + var8, var6, var7, var1, var2, "Добавить в друзей", "add_friend", this.profileSelectedOnline);
      }
   }

   private void renderProfileMemberListSection(
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      List<String> var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      float var19,
      RecoveredUoClass var20,
      RecoveredUoClass var21,
      boolean var22,
      String var23
   ) {
      float var29 = var7 - var6;
      if (!(var29 <= 0.0F)) {
         if (var10.isEmpty() && var22) {
            this.text(
               var1 + var2,
               var6 + 6.0F * var8,
               11.0F * this.profilePopupScale,
               "ПКМ по игроку в «В сети» — добавить в друзья",
               this.tertiaryColor(),
               500,
               var8,
               var9
            );
         } else if (var10.isEmpty()) {
            this.text(
               var1 + var2,
               var6 + 6.0F * var8,
               11.0F * this.profilePopupScale,
               RecoveredWmClass.hasPresenceData() ? "Сейчас никого нет в сети" : "Ожидание данных с сервера…",
               this.tertiaryColor(),
               500,
               var8,
               var9
            );
         } else {
            float var30 = var10.size() * var12 + (var10.size() - 1) * var11;
            float var31 = Math.max(0.0F, var30 - var29);
            float var28;
            if (var22) {
               this.profileFriendsMaxScroll = var31;
               var28 = this.profileFriendsScroll = clamp(this.profileFriendsScroll, 0.0F, var31);
               this.profileFriendsListX = var1 + var2;
               this.profileFriendsListY = var6;
               this.profileFriendsListW = var3 + var4 + var5;
               this.profileFriendsListH = var29;
               this.profileFriendsScrollTrackY = var6;
               this.profileFriendsScrollTrackH = var29;
            } else {
               this.profileOnlineMaxScroll = var31;
               var28 = this.profileOnlineScroll = clamp(this.profileOnlineScroll, 0.0F, var31);
               this.profileOnlineListX = var1 + var2;
               this.profileOnlineListY = var6;
               this.profileOnlineListW = var3 + var4 + var5;
               this.profileOnlineListH = var29;
               this.profileOnlineScrollTrackY = var6;
               this.profileOnlineScrollTrackH = var29;
            }

            float var32 = var1 + var2 + var3 + var4;
            float var33 = var6;
            float var34 = var29;
            float var35 = var1 + var2;
            RecoveredMfClass.pushScissor(var35, var6, var3, var29);

            try {
               for (int var36 = 0; var36 < var10.size(); var36++) {
                  String var37 = var10.get(var36);
                  float var38 = var6 - var28 + var36 * (var12 + var11);
                  if (!(var38 + var12 < var6) && !(var38 > var7)) {
                     int var39 = var23 != null && var23.equalsIgnoreCase(var37) ? 1 : 0;
                     int var40 = var39 != 0 ? 100663295 : 100663295;
                     int var41 = var39 != 0 ? alpha(this.accentColor(), var9) : alpha(234881023, var9);
                     RecoveredMfClass.rect(var35, var38, var3, var12).color(alpha(var40, var9)).border(Math.max(0.5F, var8), var41).radius(var18).draw();
                     float var42 = var35 + var13;
                     float var43 = var38 + var14;
                     RecoveredMfClass.texture(var42, var43, var15, var15, AVATAR).radius(var15 * 0.5F).draw();
                     this.text(
                        var42 + var15 + var16,
                        var43 + (var15 - var17) * 0.5F - 0.5F * var8,
                        17.0F * this.profilePopupScale,
                        var37,
                        this.primaryColor(),
                        500,
                        var8,
                        var9
                     );
                     this.regions.add(new RecoveredUpClass(var20, var37, null, var35, var38, var3, var12, null));
                  }
               }
            } finally {
               RecoveredMfClass.popScissor();
            }

            RecoveredMfClass.rect(var32, var33, var5, var34).color(alpha(184549375, var9)).radius(var5 * 0.5F).draw();
            float var431 = 22.0F * var8;
            int var27 = var31 > 0.5F && var30 > 0.0F ? 1 : 0;
            int var24;
            float var25;
            float var26;
            if (var27 != 0) {
               var26 = Math.max(var431, var34 * (var29 / var30));
               float var48 = Math.max(0.0F, var34 - var26);
               var25 = var33 + var28 / var31 * var48;
               var24 = 872415231;
            } else {
               var26 = var34;
               var25 = var33;
               var24 = 419430399;
            }

            if (var22) {
               this.profileFriendsScrollThumbH = var26;
            } else {
               this.profileOnlineScrollThumbH = var26;
            }

            RecoveredMfClass.rect(var32, var25, var5, var26).color(alpha(var24, var9)).radius(var5 * 0.5F).draw();
            Object var49 = new Object();
            this.regions.add(new RecoveredUpClass(var21, var49, "track", var32, var33, var5, var34, null));
            if (var27 != 0) {
               this.regions.add(new RecoveredUpClass(var21, var49, "thumb", var32, var25, var5, var26, null));
            }
         }
      }
   }

   public void renderEmbedded(GuiGraphicsExtractor var1) {
      if (this.embeddedInMenu && this.width >= 32 && this.height >= 32) {
         this.updateAnimationClock();
         this.updateRenderScale();
         this.reprojectForScaleChange();
         this.frameExtractor = var1;

         try {
            this.regions.clear();
            this.updatePanelMotion();
            this.updateScrollMotion();
            this.animationFrame++;
            float var2 = this.currentScale();

            for (int var3 = 0; var3 < this.panels.size(); var3++) {
               this.renderPanel(this.panels.get(var3), var2, this.panelAnimation(var3));
            }

            if (this.pickerTarget != null) {
               this.renderColorPicker(var2, this.pickerAnimation());
            }

            if (this.profilePopupOpen) {
               this.renderProfilePopup(var2, this.globalAnimation());
            }
         } finally {
            this.frameExtractor = null;
         }
      }
   }

   private float footerBaseY(float var1) {
      float var2 = (654.0F + RecoveredUjClass.footerHeight()) * var1;
      float var3 = (this.height - var2) * 0.5F;
      return var3 + 654.0F * var1 + 8.0F * var1;
   }

   private void sendProfileIrcDraft() {
      String var1 = this.profileIrcDraft.trim();
      if (!var1.isEmpty()) {
         if (!IrcClient.isUserEnabled()) {
            IrcHistory.addSystem("IRC выключен. Включите модуль IRC или кнопку «Включить общий чат».");
         } else {
            if (this.profileIrcDmPeer != null && !this.profileIrcDmPeer.isBlank()) {
               IrcClient.sendDm(this.profileIrcDmPeer, var1);
            } else {
               IrcClient.sendMessage(var1);
            }

            this.profileIrcDraft = "";
         }
      }
   }

   private void renderPanel(ClickGuiScreen.PanelState var1, float var2, float var3) {
      if (var3 <= 0.001F) {
         var1.renderWidth = 0.0F;
         var1.renderHeight = 0.0F;
      } else {
         float var7 = clamp(var3, 0.0F, 1.0F);
         float var8 = 0.72F + 0.28F * var7 * var7;
         float var9 = var2 * var8;
         float var10 = 224.0F * var9;
         float var11 = 654.0F * var9;
         float var12 = 224.0F * var2;
         float var13 = 654.0F * var2;
         float var14 = var1.x + var12 * 0.5F;
         float var15 = var1.y + var13 * 0.5F;
         float var16 = macTravel(var7);
         float var17 = this.embeddedInMenu ? var14 : this.width * 0.5F;
         float var18 = this.height + 50.0F * var2;
         float var19 = var14 + (var17 - var14) * var16;
         float var20 = var15 + (var18 - var15) * var16;
         float var21 = this.embeddedInMenu ? 0.0F : this.panelSpring(var1);
         float var4;
         float var5;
         float var6;
         if (var21 != 0.0F && (var6 = (float)Math.sqrt((var5 = var14 - var17) * var5 + (var4 = var15 - var18) * var4)) > 0.001F) {
            var19 += var5 / var6 * var21 * 5.0F * var2;
            var20 += var4 / var6 * var21 * 5.0F * var2;
         }

         float var22 = var19 - var10 * 0.5F;
         float var23 = var20 - var11 * 0.5F;
         var1.renderX = var22;
         var1.renderY = var23;
         var1.renderWidth = var10;
         var1.renderHeight = var11;
         float var24 = 46.0F * var9;
         float var25 = 16.0F * var9;
         float var26 = this.shellAnimation(var3);
         RecoveredMfClass.rect(var22, var23, var10, var11)
            .color(alpha(this.baseColor(), var26))
            .border(Math.max(0.5F, var9), alpha(234881023, var26))
            .radius(var25)
            .blur(36.0F * var9, this.blurAnimation(var3))
            .draw();
         RecoveredMfClass.rect(var22, var23, var10, var24).color(alpha(100663295, var3)).radius(var25, var25, 0.0F, 0.0F).draw();
         RecoveredMfClass.rect(var22 + var9, var23 + var24 - Math.max(0.5F, var9), var10 - 2.0F * var9, Math.max(0.5F, var9))
            .color(alpha(100663295, var3))
            .draw();
         String var27 = var1.category == null ? RecoveredUuClass.text("Themes") : var1.category.displayName();
         String var28 = var1.category == null ? "h" : RecoveredUhClass.category(var1.category);
         float var29 = textWidthApprox(var27, 12.0F, var9);
         float var30 = 12.0F * var9 + 8.0F * var9 + var29;
         float var31 = var22 + (var10 - var30) * 0.5F;
         this.iconText(var31, var23 + 15.0F * var9, 12.0F, var28, this.accentColor(), var9, var3);
         this.text(var31 + 20.0F * var9, var23 + 16.0F * var9, 12.0F, var27, this.primaryColor(), 600, var9, var3);
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.HEADER, var1, null, var22, var23, var10, var24, var1));
         float var32 = var23 + var24;
         RecoveredMfClass.pushScissor(var22, var32, var10, var11 - var24);

         try {
            if (var1.category == null) {
               this.renderThemes(var1, var22, var32, var9, var3);
            } else {
               this.renderModules(var1, var22, var32, var9, var3);
            }
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   private boolean isProfileOnlineListHovered(double var1, double var3) {
      return contains(var1, var3, this.profileOnlineListX, this.profileOnlineListY, this.profileOnlineListW, this.profileOnlineListH);
   }

   private float currentScale() {
      return this.animatedScale > 0.0F ? this.animatedScale : this.targetScale();
   }

   private void updateScrollMotion() {
      float var1 = clamp(this.animationDelta, 0.004166667F, 0.05F);
      float var2 = 14.0F;
      float var3 = (float)Math.exp(-var2 * var1);

      for (ClickGuiScreen.PanelState var5 : this.panels) {
         float var6 = var5.scroll - var5.targetScroll;
         float var7 = (var5.scrollVelocity + var2 * var6) * var1;
         var5.scrollVelocity = (var5.scrollVelocity - var2 * var7) * var3;
         var5.scroll = var5.targetScroll + (var6 + var7) * var3;
         if (Math.abs(var5.targetScroll - var5.scroll) < 0.01F && Math.abs(var5.scrollVelocity) < 0.05F) {
            var5.scroll = var5.targetScroll;
            var5.scrollVelocity = 0.0F;
         }
      }
   }

   private boolean panelLayoutFits(float var1) {
      float var2 = 224.0F * var1;
      float var3 = 654.0F * var1;

      for (int var4 = 0; var4 < this.panels.size(); var4++) {
         ClickGuiScreen.PanelState var5 = this.panels.get(var4);
         if (!Float.isFinite(var5.targetX)
            || !Float.isFinite(var5.targetY)
            || var5.targetX < -0.01F
            || var5.targetY < -0.01F
            || var5.targetX + var2 > this.width + 0.01F
            || var5.targetY + var3 > this.height + 0.01F) {
            return false;
         }

         for (int var6 = 0; var6 < var4; var6++) {
            ClickGuiScreen.PanelState var7 = this.panels.get(var6);
            if (var5.targetX < var7.targetX + var2 - 0.01F
               && var5.targetX + var2 > var7.targetX + 0.01F
               && var5.targetY < var7.targetY + var3 - 0.01F
               && var5.targetY + var3 > var7.targetY + 0.01F) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public float motionNamed(String var1, float var2) {
      ClickGuiScreen.MotionState var3 = this.namedStates.computeIfAbsent(var1, var1x -> new ClickGuiScreen.MotionState(var2));
      var3.update(var2, this.animationDelta, this.animationFrame);
      return var3.value;
   }

   private void updateSlider(RecoveredUpClass var1, double var2) {
      NumberSetting var4 = (NumberSetting)var1.target();
      double var5 = (var2 - var1.x()) / Math.max(1.0F, var1.w());
      var4.setRatio(var5);
   }

   private void iconText(float var1, float var2, float var3, String var4, int var5, float var6, float var7, float var8) {
      this.iconText(var1, var2, var3, var4, var5, var6, var7);
   }

   private String truncateText(String var1, float var2, float var3) {
      if (var1 != null && !var1.isEmpty()) {
         if (RecoveredMzClass.forWeight(500).getWidth(var1, var3) <= var2) {
            return var1;
         }

         String var4 = "…";
         String var5 = var1;

         while (var5.length() > 1 && RecoveredMzClass.forWeight(500).getWidth(var5 + var4, var3) > var2) {
            var5 = var5.substring(0, var5.length() - 1);
         }

         return var5 + var4;
      } else {
         return "";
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

   private RecoveredUpClass findRegion(RecoveredUoClass var1) {
      for (int var2 = this.regions.size() - 1; var2 >= 0; var2--) {
         RecoveredUpClass var3 = this.regions.get(var2);
         if (var3.kind() == var1) {
            return var3;
         }
      }

      return null;
   }

   private void renderProfilePopup(float var1, float var2) {
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_DISMISS, this, null, 0.0F, 0.0F, this.width, this.height, null));
      float var3 = clamp((float)elapsedMs(this.profilePopupOpenedAt) / 280.0F, 0.0F, 1.0F);
      float var4 = circOut(var3);
      float var5 = Math.min(this.width, this.height) * 0.78F;
      float var6 = 0.94F + 0.06F * var4;
      float var7 = this.width * 0.48F * this.profilePopupScale * var6;
      float var8 = var5 * this.profilePopupScale * 0.94F * var6;
      float var9 = this.width * this.profilePopupCenterX;
      float var10 = this.height * this.profilePopupCenterY;
      float var11 = var9 - var7 * 0.5F;
      float var12 = var10 - var8 * 0.5F;
      float var13 = 16.0F * var1 * this.profilePopupScale;
      float var14 = Math.max(var4, 0.85F);
      RecoveredMfClass.rect(var11, var12, var7, var8)
         .color(alpha(this.baseColor(), var14))
         .border(Math.max(0.5F, var1), alpha(234881023, var14))
         .radius(var13)
         .blur(36.0F * var1 * this.profilePopupScale, var4)
         .draw();
      String var15 = WatermarkHud.displayUsername();
      float var16 = 58.0F * var1 * this.profilePopupScale;
      float var17 = 23.0F * var1 * this.profilePopupScale;
      float var18 = 12.0F * var1;
      float var19 = 18.0F * var1;
      float var20 = 16.0F * var1;
      float var21 = var12 + var20;
      RecoveredMfClass.texture(var11 + var19, var21, var16, var16, AVATAR).radius(var16 * 0.5F).draw();
      this.text(
         var11 + var19 + var16 + var18,
         var21 + (var16 - var17) * 0.5F - 1.0F * var1,
         23.0F * this.profilePopupScale,
         var15,
         this.primaryColor(),
         600,
         var1,
         var4
      );
      String var22 = RecoveredUuClass.text("Ctrl + scroll — size   |   Shift + scroll — move up/down");
      float var23 = 9.5F * var1;
      float var24 = RecoveredMzClass.forWeight(500).getWidth(var22, var23);
      float var25 = var12 + var8 - 18.0F * var1;
      float var26 = var25 - 10.0F * var1 - 22.0F * var1;
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_POPUP, this, null, var11, var12, var7, var8, null));
      this.renderProfileFriendsList(var11, var7, var1, var4, var19, var21 + var16, var26);
      RecoveredMfClass.text(var11 + (var7 - var24) * 0.5F, var25, var23, var22)
         .font(RecoveredMzClass.forWeight(500))
         .color(alpha(this.tertiaryColor(), var4))
         .draw();
      this.renderProfilePopupControls(var11, var12, var7, var1, var4, var25);
   }

   public void onClose() {
      if (!this.embeddedInMenu) {
         this.startClose();
      }
   }

   private void saveAll() {
      float var1 = this.currentScale();

      for (ClickGuiScreen.PanelState var3 : this.panels) {
         this.savePanelPosition(var3, var1);
      }

      this.config.save();
   }

   private boolean isBuiltinThemeSelected() {
      return this.themes.isBuiltin(this.themes.currentId());
   }

   private void renderProfileFriendsList(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (this.profileTab == RecoveredUtClass.Tab.FRIENDS) {
         float var8 = var5;
         float var9 = var2 - var8 * 2.0F;
         float var10 = 6.0F * var3;
         float var11 = 8.0F * var3;
         float var12 = 5.0F * var3;
         float var13 = 118.0F * var3 * this.profilePopupScale;
         float var14 = var6 + 14.0F * var3;
         float var15 = 12.0F * var3;
         RecoveredMfClass.text(var1 + var8, var14, var15, "Список друзей:")
            .font(RecoveredMzClass.forWeight(500))
            .color(alpha(this.secondaryColor(), var4))
            .draw();
         List<String> var16 = this.profileFriendsForDisplay();
         List<String> var17 = this.profileOnlineForDisplay();
         float var18 = var14 + var15 + 10.0F * var3;
         float var19 = 8.0F * var3;
         float var20 = 40.0F * var3 * this.profilePopupScale;
         float var21 = 17.0F * var3 * this.profilePopupScale;
         float var22 = 10.0F * var3;
         float var23 = 5.0F * var3;
         float var24 = 12.0F * var3;
         float var25 = 14.0F * var3;
         float var26 = 8.0F * var3;
         float var27 = var20 + var23 * 2.0F;
         float var28 = 0.0F;

         for (Object recoveredElement1281 : var16) {
            String var30 = (String)recoveredElement1281;
            var28 = Math.max(var28, RecoveredMzClass.forWeight(500).getWidth(var30, var21));
         }

         for (Object recoveredElement1285 : var17) {
            String var46 = (String)recoveredElement1285;
            var28 = Math.max(var28, RecoveredMzClass.forWeight(500).getWidth(var46, var21));
         }

         float var45 = var22 + var20 + var24 + var28 + var25;
         float var47 = Math.max(60.0F * var3, var9 - var11 - var12 - var10 - var13);
         float var31 = Math.min(var47, var45);
         float var32 = var31 + var11 + var12;
         float var33 = var1 + var8 + var32 + var10;
         float var34 = Math.max(var13, var9 - var32 - var10);
         float var35 = var7 - 12.0F * var3;
         float var36 = 12.0F * var3;
         float var37 = 10.0F * var3;
         float var38 = var35 - var18 - var36 - var15 - var37;
         if (!(var38 <= var27 * 2.0F)) {
            float var39 = var38 * 0.58F;
            float var40 = var18 + var39;
            float var41 = var40 + var36;
            float var42 = var41 + var15 + var37;
            float var43 = var1 + var8 + var32 + var10 * 0.5F - Math.max(0.5F, var3 * 0.5F);
            RecoveredMfClass.rect(var43, var18, Math.max(1.0F, var3), var35 - var18).color(alpha(234881023, var4 * 0.85F)).draw();
            this.renderProfileMemberListSection(
               var1,
               var8,
               var31,
               var11,
               var12,
               var18,
               var40,
               var3,
               var4,
               var16,
               var19,
               var27,
               var22,
               var23,
               var20,
               var24,
               var21,
               var26,
               var25,
               RecoveredUoClass.PROFILE_FRIEND,
               RecoveredUoClass.PROFILE_FRIENDS_SCROLL,
               true,
               this.profileSelectedFriend
            );
            RecoveredMfClass.text(var1 + var8, var41, var15, "В сети:").font(RecoveredMzClass.forWeight(500)).color(alpha(this.secondaryColor(), var4)).draw();
            this.renderProfileMemberListSection(
               var1,
               var8,
               var31,
               var11,
               var12,
               var42,
               var35,
               var3,
               var4,
               var17,
               var19,
               var27,
               var22,
               var23,
               var20,
               var24,
               var21,
               var26,
               var25,
               RecoveredUoClass.PROFILE_ONLINE,
               RecoveredUoClass.PROFILE_ONLINE_SCROLL,
               false,
               this.profileSelectedOnline
            );
            this.renderProfileIrcChat(var33, var34, var14, var18, var35, var3, var4);
            if (this.profileSelectedFriend != null) {
               this.renderProfileFriendActionMenu(var3, var4, var26);
            }

            if (this.profileSelectedOnline != null) {
               this.renderProfileOnlineActionMenu(var3, var4, var26);
            }
         }
      }
   }

   public ClickGuiScreen(ModuleRegistry var1, ThemeManager var2, ConfigManager var3, ClickGUIModule var4) {
      super(Component.literal("Skycore ClickGUI"));
      this.panels = new ArrayList<>();
      this.regions = new ArrayList<>();
      this.expanded = new HashSet<>();
      this.moduleEnableStates = new IdentityHashMap<>();
      this.moduleOpenStates = new IdentityHashMap<>();
      this.settingStates = new IdentityHashMap<>();
      this.themeStates = new IdentityHashMap<>();
      this.namedStates = new HashMap<>();
      this.displayedColors = new IdentityHashMap<>();
      this.openedAt = System.nanoTime();
      this.lastAnimationFrame = System.nanoTime();
      this.animationDelta = 0.016666668F;
      this.stringBuffer = "";
      this.search = "";
      this.themeNameBuffer = "";
      this.profilePopupScale = 1.0F;
      this.profilePopupCenterX = 0.5F;
      this.profilePopupCenterY = 0.565F;
      this.profileTab = RecoveredUtClass.Tab.FRIENDS;
      this.profileIrcDraft = "";
      this.closingGuiFrom = 1.0F;
      this.lastScale = -1.0F;
      this.animatedScale = -1.0F;
      this.windowFocused = true;
      this.pickerHex = "";
      this.modules = var1;
      this.themes = var2;
      this.config = var3;
      this.clickGui = var4;
   }

   @Override
   public String stringBuffer() {
      return this.stringBuffer;
   }

   private void closePicker() {
      if (this.pickerTarget != null && !this.pickerClosing) {
         this.pickerClosing = true;
         this.pickerAnimationAt = System.nanoTime();
         this.pickerHexFocused = false;
         this.pickerDrag = null;
      }
   }

   private void updatePanelMotion() {
      float var1 = Math.min(this.animationDelta, 0.016666668F);

      for (ClickGuiScreen.PanelState var3 : this.panels) {
         int var4 = var3 == this.draggingPanel ? 1 : 0;
         float var5 = var4 != 0 ? 108.0F : 105.0F;
         float var6 = var4 != 0 ? 11.5F : 13.0F;
         float var7 = (var3.targetX - var3.x) * var5 - var3.velocityX * var6;
         float var8 = (var3.targetY - var3.y) * var5 - var3.velocityY * var6;
         var3.velocityX += var7 * var1;
         var3.velocityY += var8 * var1;
         var3.x = var3.x + var3.velocityX * var1;
         var3.y = var3.y + var3.velocityY * var1;
         if (Math.abs(var3.targetX - var3.x) < 0.01F && Math.abs(var3.velocityX) < 0.02F) {
            var3.x = var3.targetX;
            var3.velocityX = 0.0F;
         }

         if (Math.abs(var3.targetY - var3.y) < 0.01F && Math.abs(var3.velocityY) < 0.02F) {
            var3.y = var3.targetY;
            var3.velocityY = 0.0F;
         }
      }
   }

   private float ease(float var1) {
      if (this.clickGui.transition().is("Linear")) {
         return var1;
      }

      if (this.clickGui.transition().is("Ease Out")) {
         float var6 = 1.0F - var1;
         return 1.0F - var6 * var6 * var6;
      }

      if (var1 < 0.5F) {
         return 4.0F * var1 * var1 * var1;
      }

      float var2 = -2.0F * var1 + 2.0F;
      return 1.0F - var2 * var2 * var2 * 0.5F;
   }

   private float pickerAnimation() {
      if (this.pickerTarget == null) {
         return 0.0F;
      }

      if (this.pickerClosing) {
         float var1 = 1.0F - clamp((float)elapsedMs(this.pickerAnimationAt) / 160.0F, 0.0F, 1.0F);
         if (var1 <= 0.0F) {
            this.pickerTarget = null;
            this.pickerClosing = false;
            return 0.0F;
         } else {
            return this.ease(var1);
         }
      } else {
         return this.ease(clamp((float)elapsedMs(this.pickerAnimationAt) / 180.0F, 0.0F, 1.0F));
      }
   }

   private RecoveredUpClass findRegion(double var1, double var3) {
      for (int var5 = this.regions.size() - 1; var5 >= 0; var5--) {
         RecoveredUpClass var6 = this.regions.get(var5);
         if (contains(var1, var3, var6.x(), var6.y(), var6.w(), var6.h())) {
            return var6;
         }
      }

      return null;
   }

   public boolean menuHit(double var1, double var3) {
      return this.findRegion(var1, var3) != null;
   }

   private int displayedSlot(int var1) {
      return switch (var1) {
         case 1 -> this.accentColor();
         case 2 -> this.primaryColor();
         case 3 -> this.secondaryColor();
         case 4 -> this.tertiaryColor();
         case 5 -> this.animatedThemeColor(COLOR_HUD, this.themes.backgroundHud());
         case 6 -> this.animatedThemeColor(COLOR_GUI, this.themes.backgroundGui());
         default -> this.themes.slot(var1);
      };
   }

   public static boolean stabilizeOpeningBlur() {
      Minecraft var2 = Minecraft.getInstance();
      Screen var1;
      if (var2 != null && (var1 = var2.gui.screen()) instanceof ClickGuiScreen) {
         ClickGuiScreen var0 = (ClickGuiScreen)var1;
         if (!var0.closing) {
            return elapsedMs(var0.openedAt) < 760L || var0.profilePopupStabilizeBlur();
         }
      }

      return false;
   }

   private static float easeOutBack(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      float var1 = 1.22F;
      float var2 = var1 + 1.0F;
      float var3 = var0 - 1.0F;
      return 1.0F + var2 * var3 * var3 * var3 + var1 * var3 * var3;
   }

   private float globalAnimation() {
      if (this.closing) {
         float var5 = clamp((float)elapsedMs(this.closingAt) / 320.0F, 0.0F, 1.0F);
         return this.closingGuiFrom * (1.0F - var5 * var5 * var5);
      } else {
         float var1 = clamp((float)elapsedMs(this.openedAt) / 320.0F, 0.0F, 1.0F);
         return circOut(var1);
      }
   }

   private static int mixColor(int var0, int var1, float var2) {
      var2 = clamp(var2, 0.0F, 1.0F);
      int var3 = Math.round((var0 >>> 24 & 0xFF) + ((var1 >>> 24 & 0xFF) - (var0 >>> 24 & 0xFF)) * var2);
      int var4 = Math.round((var0 >>> 16 & 0xFF) + ((var1 >>> 16 & 0xFF) - (var0 >>> 16 & 0xFF)) * var2);
      int var5 = Math.round((var0 >>> 8 & 0xFF) + ((var1 >>> 8 & 0xFF) - (var0 >>> 8 & 0xFF)) * var2);
      int var6 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   private void commitPickerHex() {
      if (this.pickerTarget == null) {
         this.pickerHexFocused = false;
      } else {
         try {
            String var1 = this.pickerHex.replace("#", "").trim();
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
         } catch (Exception var7) {
         }

         this.pickerHexFocused = false;
      }
   }

   private void updateRenderScale() {
      float var1 = this.targetScale();
      if (this.animatedScale <= 0.0F) {
         this.animatedScale = var1;
         this.renderScaleVelocity = 0.0F;
      } else {
         float var2 = Math.min(this.animationDelta, 0.022222223F);
         float var3 = (var1 - this.animatedScale) * 150.0F - this.renderScaleVelocity * 18.0F;
         this.renderScaleVelocity += var3 * var2;
         this.animatedScale = this.animatedScale + this.renderScaleVelocity * var2;
         if (Math.abs(var1 - this.animatedScale) < 5.0E-5F && Math.abs(this.renderScaleVelocity) < 5.0E-4F) {
            this.animatedScale = var1;
            this.renderScaleVelocity = 0.0F;
         }
      }
   }

   private boolean isShiftDown() {
      if (this.minecraft == null) {
         return false;
      }

      long var1 = this.minecraft.getWindow().handle();
      return KeyInput.isPressed(var1, 340) || KeyInput.isPressed(var1, 344);
   }

   private static float textWidthApprox(String var0, float var1, float var2) {
      return var0.length() * var1 * 0.52F * var2;
   }

   private float moduleHeight(Module var1, float var2) {
      int var3 = 0;
      float var4 = 0.0F;

      for (Setting var6 : var1.getSettings()) {
         if (var6.isVisible()) {
            var3++;
            var4 += this.settingRawHeight(var6);
         }
      }

      int var12 = var3 + 1;
      float var13 = 32.0F + var4 + 16.0F + Math.max(0, var12 - 1) * 25.0F;
      float var7 = 1.0F + var13;
      float var8 = this.motionModuleOpen(var1, this.expanded.contains(var1));
      return (42.0F + var7 * var8) * var2;
   }

   private static int themeSwatch(int var0, boolean var1) {
      if (var1) {
         return -4194399;
      }

      return switch (var0) {
         case 0 -> 2063576993;
         case 1 -> 2063582625;
         case 2 -> 2063592609;
         case 3 -> -4194399;
         case 4 -> -10388481;
         default -> 2063597567;
      };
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
      } else if (this.themeNameFocused && this.themeNameBuffer.length() < 24) {
         this.themeNameBuffer = this.themeNameBuffer + var2;
         return true;
      } else if (this.searchFocused && this.search.length() < 64) {
         this.search = this.search + var2;
         return true;
      } else if (this.profileIrcInputFocused && this.profileIrcDraft.length() < 256) {
         this.profileIrcDraft = this.profileIrcDraft + var2;
         return true;
      } else {
         return false;
      }
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   private void resetPanelLayout(float var1) {
      for (ClickGuiScreen.PanelState var3 : this.panels) {
         this.resetPanelPosition(var3, var1);
         var3.x = var3.targetX;
         var3.y = var3.targetY;
         var3.velocityX = 0.0F;
         var3.velocityY = 0.0F;
         var3.renderWidth = 0.0F;
         var3.renderHeight = 0.0F;
      }
   }

   private void renderProfileFriendActionMenu(float var1, float var2, float var3) {
      if (this.profileSelectedFriend != null) {
         float var4 = this.profileFriendMenuX;
         float var5 = this.profileFriendMenuY;
         float var6 = this.profileFriendMenuW;
         float var7 = 28.0F * var1;
         float var8 = 4.0F * var1;
         RecoveredMfClass.rect(var4, var5, var6, this.profileFriendMenuH)
            .color(alpha(100663295, var2))
            .border(Math.max(0.5F, var1), alpha(this.accentColor(), var2 * 0.85F))
            .radius(var3)
            .draw();
         this.renderProfileFriendActionButton(var4, var5, var6, var7, var1, var2, "Написать", "write", this.profileSelectedFriend);
         this.renderProfileFriendActionButton(var4, var5 + var7 + var8, var6, var7, var1, var2, "Удалить из друзей", "remove", this.profileSelectedFriend);
      }
   }

   @Override
   public int tertiaryColor() {
      return this.animatedThemeColor(COLOR_TERTIARY, this.themes.textTertiary());
   }

   private ClickGuiScreen.PanelState findHoveredPanel(double var1, double var3) {
      for (int var5 = this.panels.size() - 1; var5 >= 0; var5--) {
         ClickGuiScreen.PanelState var6 = this.panels.get(var5);
         if (var6.renderWidth > 0.0F && var6.renderHeight > 0.0F && contains(var1, var3, var6.renderX, var6.renderY, var6.renderWidth, var6.renderHeight)) {
            return var6;
         }
      }

      return null;
   }

   @Override
   public int secondaryColor() {
      return this.animatedThemeColor(COLOR_SECONDARY, this.themes.textSecondary());
   }

   private int profileIrcLineColor(IrcHistory.Entry var1, boolean var2) {
      if (!var2 && var1 != null) {
         return switch (var1.type()) {
            case PUBLIC -> this.secondaryColor();
            case DM -> -3561217;
            case SYSTEM -> this.tertiaryColor();
         };
      } else {
         return this.tertiaryColor();
      }
   }

   private void cancelPointerInteractions() {
      if (this.draggingPanel != null) {
         this.draggingPanel.targetX = this.draggingPanel.x;
         this.draggingPanel.targetY = this.draggingPanel.y;
         this.draggingPanel.velocityX = 0.0F;
         this.draggingPanel.velocityY = 0.0F;
      }

      this.draggingPanel = null;
      this.activeSlider = null;
      this.activeSliderRegion = null;
      this.pickerDrag = null;
      this.profileFriendsScrollDragging = false;
      this.profileOnlineScrollDragging = false;
      this.profileIrcScrollDragging = false;
      this.setDragging(false);
      this.regions.clear();
   }

   private void setProfileIrcScrollFromThumbCenter(float var1, RecoveredUpClass var2) {
      if (!(this.profileIrcMaxScroll <= 0.0F) && !(var2.h() <= 0.0F)) {
         float var3 = this.profileIrcScrollThumbH;
         float var4 = Math.max(0.0F, var2.h() - var3);
         if (var4 <= 0.0F) {
            this.profileIrcScroll = 0.0F;
         } else {
            float var5 = "track".equals(var2.value()) ? var1 - var3 * 0.5F : var1 - this.profileIrcScrollDragOffset;
            var5 = clamp(var5, var2.y(), var2.y() + var4);
            this.profileIrcScroll = (var5 - var2.y()) / var4 * this.profileIrcMaxScroll;
         }
      }
   }

   private void renderProfilePopupActionButton(float var1, float var2, float var3, float var4, float var5, float var6, RecoveredUtClass.Action var7) {
      float var8 = var2;
      RecoveredMfClass.rect(var1, var8, var3, var4)
         .color(alpha(100663295, var6))
         .border(Math.max(1.0F, var5), alpha(234881023, var6))
         .radius(6.0F * var5)
         .draw();
      float var9 = RecoveredMzClass.forWeight(500).getWidth(var7.label(), 11.0F * var5);
      RecoveredMfClass.text(var1 + (var3 - var9) * 0.5F, var8 + (var4 - 11.0F * var5) * 0.5F, 11.0F * var5, var7.label())
         .font(RecoveredMzClass.forWeight(500))
         .color(alpha(this.secondaryColor(), var6))
         .draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_ACTION, var7, null, var1, var8, var3, var4, null));
   }

   private void renderProfileFriendActionButton(float var1, float var2, float var3, float var4, float var5, float var6, String var7, String var8, String var9) {
      RecoveredMfClass.rect(var1 + 4.0F * var5, var2, var3 - 8.0F * var5, var4)
         .color(alpha(100663295, var6 * 0.65F))
         .border(Math.max(0.5F, var5), alpha(234881023, var6))
         .radius(6.0F * var5)
         .draw();
      float var10 = RecoveredMzClass.forWeight(500).getWidth(var7, 11.0F * var5);
      RecoveredMfClass.text(var1 + (var3 - var10) * 0.5F, var2 + (var4 - 11.0F * var5) * 0.5F, 11.0F * var5, var7)
         .font(RecoveredMzClass.forWeight(500))
         .color(alpha(this.primaryColor(), var6))
         .draw();
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_FRIEND_ACTION, var9, var8, var1, var2, var3, var4, null));
   }

   private float motionModuleOpen(Module var1, boolean var2) {
      ClickGuiScreen.MotionState var3 = this.moduleOpenStates.computeIfAbsent(var1, var1x -> new ClickGuiScreen.MotionState(var2 ? 1.0F : 0.0F));
      var3.updateCustom(var2 ? 1.0F : 0.0F, this.animationDelta, this.animationFrame, 120.0F, 20.0F);
      return var3.value;
   }

   @Override
   public void iconText(float var1, float var2, float var3, String var4, int var5, float var6, float var7) {
      RecoveredMfClass.text(var1, var2 - 5.5F * var6, var3 * var6, var4).font(RecoveredMzClass.clickGuiIcons()).color(alpha(var5, var7)).draw();
   }

   private void renderModule(ClickGuiScreen.PanelState var1, Module var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var9 = 42.0F * var7;
      float var10 = 8.0F * var7;
      boolean var11 = this.expanded.contains(var2);
      float var12 = this.motionModuleOpen(var2, var11);
      float var13 = this.motion(this.moduleEnableStates, var2, var2.isEnabled());
      RecoveredMfClass.rect(var3, var4, var5, var6).color(alpha(67108863, var8)).border(Math.max(0.5F, var7), alpha(234881023, var8)).radius(var10).draw();
      RecoveredMfClass.rect(var3, var4, var5, var9)
         .color(alpha(mixColor(67108863, 100663295, var13), var8))
         .radius(var10, var10, var12 > 0.01F ? 0.0F : var10, var12 > 0.01F ? 0.0F : var10)
         .draw();
      int var14 = mixColor(-1191182337, -1, var13);
      String var15 = this.bindingModule == var2 ? RecoveredUuClass.text("Enter the key...") : var2.getName();
      this.text(var3 + 16.0F * var7, var4 + 14.0F * var7, 11.0F, var15, var14, 500, var7, var8);
      float var16 = 18.0F * var7;
      float var17 = 12.0F * var7;
      float var18 = var3 + var5 - 16.0F * var7 - var16;
      float var19 = var4 + (var9 - var17) * 0.5F;
      RecoveredMfClass.rect(var18, var19, var16, var17)
         .color(alpha(mixColor(184549375, this.accentColor(), var13), var8))
         .border(Math.max(0.5F, var7), alpha(234881023, var8))
         .radius(var17 * 0.5F)
         .draw();
      float var20 = 8.0F * var7;
      float var21 = var18 + 2.0F * var7 + (var16 - 4.0F * var7 - var20) * var13;
      RecoveredMfClass.rect(var21, var19 + 2.0F * var7, var20, var20).color(alpha(mixColor(1040187391, -15855859, var13), var8)).radius(var20 * 0.5F).draw();
      float var22 = 12.0F * var7;
      float var23 = var18 - 8.0F * var7 - var22;
      this.iconText(
         var23, var4 + 14.0F * var7 - var12 * 0.75F * var7, 11.0F, "j", mixColor(this.tertiaryColor(), this.accentColor(), var12 * var13), var7, var8, var12
      );
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.MODULE, var2, null, var3, var4, var5, var9, var1));
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.EXPAND, var2, null, var23 - 2.0F * var7, var4, var22 + 4.0F * var7, var9, var1));
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.MODULE, var2, null, var18 - 2.0F * var7, var4, var16 + 4.0F * var7, var9, var1));
      if (!(var12 <= 0.002F)) {
         float var24 = var4 + var9;
         RecoveredMfClass.rect(var3 + var7, var24, var5 - 2.0F * var7, Math.max(0.5F, var7)).color(alpha(100663295, var8)).draw();
         float var25 = var3 + 16.0F * var7;
         float var26 = var5 - 32.0F * var7;
         float var27 = var24 + 17.0F * var7;
         float var28 = smoothstep(clamp((var12 - 0.12F) / 0.88F, 0.0F, 1.0F));
         RecoveredMfClass.pushScissor(var3, var24, var5, Math.max(0.0F, var6 - var9));

         try {
            ArrayList var29 = new ArrayList();

            for (Setting var31 : var2.getSettings()) {
               if (var31.isVisible()) {
                  var29.add(var31);
               }
            }

            for (int var37 = 0; var37 < var29.size(); var37++) {
               Setting var38 = (Setting)var29.get(var37);
               this.renderSetting(var38, var25, var27 - (1.0F - var28) * 7.0F * var7, var26, var7, var8 * var28, var1, var13);
               float var32 = this.settingHeight(var38, var7);
               float var33 = var27 + var32 + 12.0F * var7;
               RecoveredMfClass.rect(var25, var33, var26, Math.max(0.5F, var7)).color(alpha(100663295, var8)).radius(512.0F * var7).draw();
               var27 = var33 + 13.0F * var7;
            }

            this.renderModuleBind(var2, var25, var27 - (1.0F - var28) * 7.0F * var7, var26, var7, var8 * var28, var1, var13);
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (!this.closing && this.minecraft.isWindowActive()) {
         float var7 = this.currentScale();
         if (this.draggingPanel != null) {
            float var8 = 224.0F * var7;
            float var9 = 654.0F * var7;
            this.draggingPanel.targetX = clamp((float)var1.x() - this.dragOffsetX, 0.0F, Math.max(0.0F, this.width - var8));
            this.draggingPanel.targetY = clamp((float)var1.y() - this.dragOffsetY, 0.0F, Math.max(0.0F, this.height - var9));
            return true;
         } else if (this.activeSlider != null && this.activeSliderRegion != null) {
            this.updateSlider(this.activeSliderRegion, var1.x());
            return true;
         } else {
            RecoveredUpClass var6;
            if (this.pickerDrag != null && (var6 = this.findRegion(this.pickerDrag)) != null) {
               this.updatePicker(var6, var1.x(), var1.y());
               return true;
            } else if (this.profileFriendsScrollDragging) {
               this.applyProfileScrollDrag((float)var1.y(), false);
               return true;
            } else if (this.profileOnlineScrollDragging) {
               this.applyProfileScrollDrag((float)var1.y(), true);
               return true;
            } else if (this.profileIrcScrollDragging) {
               this.applyProfileIrcScrollDrag((float)var1.y());
               return true;
            } else {
               return false;
            }
         }
      } else {
         this.cancelPointerInteractions();
         return false;
      }
   }

   public void finishMenuEmbedding() {
      this.commitStringEdit();
      this.cancelPointerInteractions();
      this.config.save();
   }

   private ClickGuiScreen.PanelState panelOf(RecoveredUpClass var1) {
      return (ClickGuiScreen.PanelState)var1.panel();
   }

   private boolean matchesFriendLogin(String var1, String var2) {
      return var1 != null && var2 != null ? var1.equalsIgnoreCase(var2) || this.resolveIrcLoginForFriend(var1).equalsIgnoreCase(var2) : false;
   }

   private float panelAnimation(int var1) {
      if (this.embeddedInMenu) {
         long var9 = (this.panels.size() - 1 - var1) * 50L;
         float var4 = clamp((float)(elapsedMs(this.embeddedOpenedAt) - var9) / 440.0F, 0.0F, 1.0F);
         return circOut(var4);
      }

      if (this.closing) {
         return this.globalAnimation();
      }

      float var2 = (this.panels.size() - 1) * 0.5F;
      long var3 = Math.round(Math.abs(var1 - var2) * 40.0F);
      float var5 = clamp((float)(elapsedMs(this.openedAt) - var3) / 300.0F, 0.0F, 1.0F);
      return circOut(var5);
   }

   @Override
   public KeybindSetting bindingSetting() {
      return this.bindingSetting;
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (!this.closing && this.minecraft.isWindowActive()) {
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
               this.commitStringEdit();
               return false;
            }

            if (var8.panel() != null) {
               this.bringToFront(this.panelOf(var8));
            }

            if (this.profilePopupOpen
               && this.profileSelectedFriend != null
               && var7 == 0
               && var8.kind() != RecoveredUoClass.PROFILE_FRIEND
               && var8.kind() != RecoveredUoClass.PROFILE_FRIEND_ACTION) {
               this.profileSelectedFriend = null;
            }

            if (this.profilePopupOpen
               && this.profileSelectedOnline != null
               && var8.kind() != RecoveredUoClass.PROFILE_ONLINE
               && var8.kind() != RecoveredUoClass.PROFILE_ONLINE_ACTION) {
               this.profileSelectedOnline = null;
            }

            switch (var8.kind()) {
               case LANGUAGE:
                  if (var7 == 0 && !this.closing) {
                     this.commitStringEdit();
                     RecoveredUuClass.toggle();
                  }

                  return true;
               case HEADER:
                  if (this.embeddedInMenu) {
                     return true;
                  } else if (var7 == 2) {
                     this.resetPanelPosition(this.panelOf(var8), this.currentScale());
                     this.config.save();
                     return true;
                  } else {
                     if (var7 != 0) {
                        return false;
                     }

                     this.draggingPanel = this.panelOf(var8);
                     this.dragOffsetX = (float)var3 - this.panelOf(var8).x;
                     this.dragOffsetY = (float)var5 - this.panelOf(var8).y;
                     ClickGuiScreen.PanelState var24 = this.panelOf(var8);
                     var24.targetX = var24.x;
                     var24.targetY = var24.y;
                     return true;
                  }
               case MODULE:
               case EXPAND:
                  Module var23 = (Module)var8.target();
                  if (var7 == 2) {
                     this.bindingModule = var23;
                     return true;
                  } else if (var7 == 1) {
                     if (this.expanded.add(var23)) {
                        return true;
                     }

                     this.expanded.remove(var23);
                     return true;
                  } else {
                     if (var7 != 0) {
                        return true;
                     }

                     var23.toggle();
                     this.config.save();
                     return true;
                  }
               case BUTTON:
                  if (var7 != 0) {
                     return true;
                  }

                  ((ActionSetting)var8.target()).press();
                  return true;
               case BOOLEAN:
                  if (var7 != 0) {
                     return false;
                  }

                  ((BooleanSetting)var8.target()).toggle();
                  this.config.save();
                  return true;
               case NUMBER:
                  if (var7 != 0) {
                     return false;
                  }

                  this.activeSlider = (NumberSetting)var8.target();
                  this.activeSliderRegion = var8;
                  this.updateSlider(var8, var3);
                  return true;
               case MODE:
                  if (var7 != 0) {
                     return false;
                  }

                  ((ModeSetting)var8.target()).set(var8.value());
                  this.config.save();
                  return true;
               case MULTI:
                  if (var7 != 0) {
                     return false;
                  }

                  ((ModeSetSetting)var8.target()).toggle(var8.value());
                  this.config.save();
                  return true;
               case STRING:
                  if (var7 != 0) {
                     return false;
                  }

                  this.editingString = (StringSetting)var8.target();
                  this.stringBuffer = this.editingString.get();
                  this.searchFocused = false;
                  return true;
               case COLOR:
                  if (var7 != 0) {
                     return false;
                  } else {
                     ColorSetting var22 = (ColorSetting)var8.target();
                     if (this.pickerTarget instanceof ClickGuiScreen.SettingPickerTarget var37 && var37.setting == var22 && !this.pickerClosing) {
                        this.closePicker();
                        return true;
                     }

                     this.openPicker(new ClickGuiScreen.SettingPickerTarget(this, var22), var8.x() + var8.w() + 4.0F, var8.y());
                     return true;
                  }
               case KEYBIND:
                  if (var7 != 0) {
                     return false;
                  } else {
                     Object var21 = var8.target();
                     if (var21 instanceof Module) {
                        Module var33;
                        this.bindingModule = var33 = (Module)var21;
                        return true;
                     }

                     this.bindingSetting = (KeybindSetting)var8.target();
                     return true;
                  }
               case THEME:
                  if (var7 == 0) {
                     this.themes.select(var8.value());
                     this.config.save();
                     return true;
                  } else if (var7 != 1) {
                     return false;
                  } else {
                     if (!this.themes.removeCustom(var8.value())) {
                        return true;
                     }

                     this.themeStates.keySet().removeIf(var1x -> var1x.id().equalsIgnoreCase(var8.value()));
                     this.config.save();
                     return true;
                  }
               case THEME_ACCENT:
               case THEME_SLOT:
                  if (var7 != 0) {
                     return false;
                  } else if (this.isBuiltinThemeSelected()) {
                     return true;
                  } else {
                     int var20;
                     if (var8.target() instanceof Integer var35) {
                        var20 = var35;
                     } else {
                        var20 = 1;
                     }

                     int var36 = var20;
                     if (this.pickerTarget instanceof ClickGuiScreen.ThemeSlotPickerTarget var12 && var12.slot == var36 && !this.pickerClosing) {
                        this.closePicker();
                        return true;
                     }

                     this.openPicker(new ClickGuiScreen.ThemeSlotPickerTarget(this, var36), var8.x() + var8.w() + 4.0F, var8.y());
                     return true;
                  }
               case THEME_NAME:
                  if (var7 != 0) {
                     return false;
                  }

                  this.themeNameFocused = true;
                  this.searchFocused = false;
                  this.commitStringEdit();
                  return true;
               case THEME_ADD:
                  if (var7 != 0) {
                     return false;
                  } else {
                     if (this.themes.addPreset(this.themeNameBuffer) == null) {
                        return true;
                     }

                     this.themeNameBuffer = "";
                     this.themeNameFocused = false;
                     this.config.save();
                     return true;
                  }
               case SEARCH:
                  if (var7 != 0) {
                     return false;
                  }

                  this.searchFocused = true;
                  this.commitStringEdit();
                  return true;
               case PROFILE:
                  if (var7 != 0) {
                     return false;
                  }

                  this.openProfilePopup();
                  return true;
               case PROFILE_DISMISS:
                  if (var7 != 0) {
                     return false;
                  }

                  this.closeProfilePopup();
                  return true;
               case PROFILE_POPUP:
                  return true;
               case PROFILE_TAB:
                  if (var7 != 0) {
                     return false;
                  } else {
                     Object var30 = var8.target();
                     if (!(var30 instanceof RecoveredUtClass.Tab)) {
                        return false;
                     }

                     RecoveredUtClass.Tab var19;
                     this.profileTab = var19 = (RecoveredUtClass.Tab)var30;
                     return true;
                  }
               case PROFILE_ACTION:
                  if (var7 != 0) {
                     return false;
                  } else {
                     if (var8.target() instanceof RecoveredUtClass.Action var29) {
                        if ("Включить общий чат".equals(var29.label())) {
                           IRCModule.INSTANCE.setEnabled(true);
                           return true;
                        }

                        if (!"Выключить общий чат".equals(var29.label())) {
                           return true;
                        }

                        IRCModule.INSTANCE.setEnabled(false);
                        return true;
                     }

                     return true;
                  }
               case PROFILE_IRC_INPUT:
                  if (var7 != 0) {
                     return false;
                  }

                  this.profileIrcInputFocused = true;
                  this.searchFocused = false;
                  this.commitStringEdit();
                  return true;
               case PROFILE_IRC_SEND:
                  if (var7 != 0) {
                     return false;
                  }

                  this.sendProfileIrcDraft();
                  return true;
               case PROFILE_IRC_BACK:
                  if (var7 != 0) {
                     return false;
                  }

                  this.profileIrcDmPeer = null;
                  this.profileIrcDmLabel = null;
                  this.profileIrcScroll = 0.0F;
                  return true;
               case PROFILE_IRC_SCROLL:
                  if (var7 != 0) {
                     return false;
                  } else if ("thumb".equals(var8.value()) && this.profileIrcMaxScroll > 0.0F) {
                     this.profileIrcScrollDragging = true;
                     this.profileIrcScrollDragOffset = (float)var5 - var8.y();
                     return true;
                  } else if (!"track".equals(var8.value())) {
                     return true;
                  } else {
                     if (!(this.profileIrcMaxScroll > 0.0F)) {
                        return true;
                     }

                     this.setProfileIrcScrollFromThumbCenter((float)var5, var8);
                     return true;
                  }
               case PROFILE_ONLINE:
                  if (var7 != 1) {
                     return true;
                  } else {
                     if (var8.target() instanceof String var28) {
                        this.profileSelectedOnline = var28;
                        this.profileSelectedFriend = null;
                        this.openProfileOnlineActionMenu(var8);
                        return true;
                     }

                     return true;
                  }
               case PROFILE_ONLINE_ACTION:
                  if (var7 != 0) {
                     return false;
                  } else {
                     if (var8.target() instanceof String var27) {
                        String var28 = var8.value();
                        if ("write".equals(var28)) {
                           this.startProfileDmWithSiteUser(var27);
                           this.profileSelectedOnline = null;
                           return true;
                        }

                        if (!"add_friend".equals(var28)) {
                           return true;
                        }

                        RecoveredUeClass.INSTANCE.add(var27);
                        this.profileSelectedOnline = null;
                        return true;
                     }

                     return false;
                  }
               case PROFILE_FRIEND:
                  if (var7 != 0) {
                     return false;
                  } else {
                     if (var8.target() instanceof String var26) {
                        this.profileSelectedOnline = null;
                        if (this.profileSelectedFriend != null && this.profileSelectedFriend.equalsIgnoreCase(var26)) {
                           this.profileSelectedFriend = null;
                           return true;
                        }

                        this.profileSelectedFriend = var26;
                        this.openProfileFriendActionMenu(var8);
                        return true;
                     }

                     return false;
                  }
               case PROFILE_FRIEND_ACTION:
                  if (var7 != 0) {
                     return false;
                  } else {
                     if (var8.target() instanceof String var25) {
                        String var25x = var8.value();
                        if ("write".equals(var25x)) {
                           this.startProfileDmWithFriend(var25);
                           this.profileSelectedFriend = null;
                           return true;
                        }

                        if (!"remove".equals(var25x)) {
                           return true;
                        }

                        RecoveredUeClass.INSTANCE.remove(var25);
                        if (var25.equalsIgnoreCase(this.profileSelectedFriend)) {
                           this.profileSelectedFriend = null;
                        }

                        if (!var25.equalsIgnoreCase(this.profileIrcDmPeer) && !this.matchesFriendLogin(var25, this.profileIrcDmPeer)) {
                           return true;
                        }

                        this.profileIrcDmPeer = null;
                        this.profileIrcDmLabel = null;
                        this.profileIrcScroll = 0.0F;
                        return true;
                     }

                     return false;
                  }
               case PROFILE_FRIENDS_SCROLL:
               case PROFILE_ONLINE_SCROLL:
                  if (var7 != 0) {
                     return false;
                  } else {
                     int var10 = var8.kind() == RecoveredUoClass.PROFILE_ONLINE_SCROLL ? 1 : 0;
                     float var9 = var10 != 0 ? this.profileOnlineMaxScroll : this.profileFriendsMaxScroll;
                     if ("thumb".equals(var8.value()) && var9 > 0.0F) {
                        if (var10 != 0) {
                           this.profileOnlineScrollDragging = true;
                           this.profileOnlineScrollDragOffset = (float)var5 - var8.y();
                           return true;
                        }

                        this.profileFriendsScrollDragging = true;
                        this.profileFriendsScrollDragOffset = (float)var5 - var8.y();
                        return true;
                     } else if (!"track".equals(var8.value())) {
                        return true;
                     } else {
                        if (!(var9 > 0.0F)) {
                           return true;
                        }

                        this.setProfileScrollFromThumbCenter((float)var5, var8, var10 != 0);
                        return true;
                     }
                  }
               case PICKER_SV:
               case PICKER_HUE:
               case PICKER_ALPHA:
                  if (var7 != 0) {
                     return false;
                  }

                  this.pickerDrag = var8.kind();
                  this.updatePicker(var8, var3, var5);
                  return true;
               case PICKER_HEX:
                  if (var7 != 0) {
                     return false;
                  }

                  this.pickerHexFocused = true;
                  this.pickerHex = this.hexForColor(this.pickerTarget.get());
                  return true;
               default:
                  return false;
            }
         } else {
            this.finishBinding(1000 + var7);
            return true;
         }
      } else {
         return false;
      }
   }

   private String hexForColor(int var1) {
      return this.pickerTarget != null && !this.pickerTarget.hasAlpha()
         ? String.format(Locale.ROOT, "%06X", var1 & 16777215)
         : String.format(Locale.ROOT, "%08X", var1);
   }

   private boolean isProfileIrcMessagesHovered(double var1, double var3) {
      return contains(var1, var3, this.profileIrcMessagesX, this.profileIrcMessagesY, this.profileIrcMessagesW, this.profileIrcMessagesH);
   }

   private float footerMotionOffset(float var1, float var2) {
      float var3 = clamp(var2, 0.0F, 1.0F);
      return (1.0F - var3) * 180.0F * var1;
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
            if (var15 > 0.0F && var12 > 0.0F) {
               int var16 = (var10 + var13 & 1) == 0 ? -11184811 : -5592406;
               RecoveredMfClass.rect(var14, var11, var15, var12).color(alpha(var16, var6)).draw();
            }
         }
      }
   }

   private void openProfileOnlineActionMenu(RecoveredUpClass var1) {
      float var2 = this.currentScale();
      float var3 = var1.w();
      float var4 = 28.0F * var2;
      float var5 = 4.0F * var2;
      this.profileFriendMenuW = var3;
      this.profileFriendMenuH = var4 * 2.0F + var5;
      this.profileFriendMenuX = var1.x();
      this.profileFriendMenuY = var1.y() + var1.h() + var5;
   }

   @Override
   public float motion(Object var1, float var2) {
      return this.motion(this.settingStates, (Setting<?>)var1, var2);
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

   private void reprojectForScaleChange() {
      float var1 = this.currentScale();
      if (!(this.lastScale <= 0.0F) && !(Math.abs(var1 - this.lastScale) < 1.0E-4F)) {
         this.cancelPointerInteractions();
         this.resetPanelLayout(var1);
         this.lastScale = var1;
      } else {
         this.lastScale = var1;
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void renderModuleBind(Module var1, float var2, float var3, float var4, float var5, float var6, ClickGuiScreen.PanelState var7, float var8) {
      float var9 = this.motionNamed("module-bind:" + System.identityHashCode(var1), this.bindingModule == var1 ? 1.0F : 0.0F);
      float var10 = smoothstep(clamp(var8, 0.0F, 1.0F));
      float var11 = smoothstep(clamp(var6, 0.0F, 1.0F));
      float var12 = (1.0F - var11) * 3.0F * var5;
      this.text(var2, var3 + var12, 11.0F, RecoveredUuClass.text("Keybind"), mixColor(-1191182337, -1, var10), 500, var5, var6);
      String var13 = RecoveredUuClass.text(KeyInput.name(var1.getKeyBind()));
      String var14 = this.bindingModule == var1 ? "..." : var13;
      float var15 = RecoveredMzClass.forWeight(500).getWidth(var13, 10.0F * var5);
      float var16 = Math.max(16.0F * var5, var15 + 8.0F * var5);
      float var17 = 0.9F + 0.1F * var11;
      float var18 = var16 * var17;
      float var19 = var2 + var4 - var18;
      float var20 = var3 - var5 + var12;
      int var21 = var1.getKeyBind() != -1 ? 1 : 0;
      int var22 = var21 != 0 ? 16777215 : 100663295;
      int var23 = var21 != 0 ? this.accentColor() : 184549375;
      int var24 = var21 != 0 ? 352321535 : 234881023;
      int var25 = var21 != 0 ? alpha(this.accentColor(), 0.18F) : 234881023;
      int var26 = -1191182337;
      int var27 = var21 != 0 ? -15855859 : -1191182337;
      int var28 = mixColor(var22, var23, var10);
      int var29 = mixColor(var24, var25, var10);
      int var30 = mixColor(var26, var27, var10);
      if (var9 > 0.02F) {
         var29 = mixColor(var29, this.accentColor(), var9 * (0.18F + 0.32F * var10));
         var28 = mixColor(var28, this.accentColor(), var9 * 0.08F);
      }

      RecoveredMfClass.rect(var19, var20, var18, 16.0F * var5)
         .color(alpha(var28, var6))
         .border(Math.max(0.5F, var5), alpha(var29, var6))
         .radius(4.0F * var5)
         .draw();
      float var31 = RecoveredMzClass.forWeight(500).getWidth(var14, 10.0F * var5);
      this.text(var19 + (var18 - var31) * 0.5F, var3 + var5 + var12, 10.0F, var14, var30, 500, var5, var6);
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.KEYBIND, var1, null, var19, var20 - 2.0F * var5, var18, 20.0F * var5, var7));
   }

   private void openPicker(ClickGuiScreen.PickerTarget var1, float var2, float var3) {
      this.pickerTarget = var1;
      this.pickerClosing = false;
      this.pickerAnimationAt = System.nanoTime();
      this.pickerX = var2;
      this.pickerY = var3;
      int var4 = var1.get();
      float[] var5 = Color.RGBtoHSB(var4 >> 16 & 0xFF, var4 >> 8 & 0xFF, var4 & 0xFF, null);
      this.pickerHue = var5[0];
      this.pickerSaturation = var5[1];
      this.pickerValue = var5[2];
      this.pickerAlpha = var1.hasAlpha() ? (var4 >>> 24 & 0xFF) / 255.0F : 1.0F;
      this.pickerHexFocused = false;
   }

   private List<String> profileOnlineForDisplay() {
      LinkedHashSet var1 = new LinkedHashSet();
      String var2 = RecoveredWzClass.resolveUsername().trim();

      for (RecoveredWmClass.Session var4 : RecoveredWmClass.getOnlineSessions()) {
         String var5 = var4.login == null ? "" : var4.login.trim();
         if (!var5.isBlank() && !var5.equalsIgnoreCase(var2)) {
            var1.add(var5);
         }
      }

      for (String var10 : RecoveredWmClass.getOnlineUsers()) {
         String var11;
         if (var10 != null && !var10.isBlank() && !(var11 = var10.trim()).equalsIgnoreCase(var2)) {
            var1.add(var11);
         }
      }

      return new ArrayList<>(var1);
   }

   private void commitStringEdit() {
      if (this.editingString != null) {
         this.editingString.set(this.stringBuffer);
         this.editingString = null;
         this.stringBuffer = "";
         this.config.save();
      }
   }

   private boolean isControlDown() {
      if (this.minecraft == null) {
         return false;
      }

      long var1 = this.minecraft.getWindow().handle();
      return KeyInput.isPressed(var1, 341) || KeyInput.isPressed(var1, 345);
   }

   private void startProfileDmWithFriend(String var1) {
      this.startProfileDmWithSiteUser(this.resolveIrcLoginForFriend(var1));
      this.profileIrcDmLabel = var1;
   }

   private void persistProfileWindow() {
      this.config.setProfileWindow(this.profilePopupScale, this.profilePopupCenterX, this.profilePopupCenterY);
      this.config.save();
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

         if (this.themeNameFocused) {
            if (var2 == 259 && !this.themeNameBuffer.isEmpty()) {
               this.themeNameBuffer = this.themeNameBuffer.substring(0, this.themeNameBuffer.length() - 1);
               return true;
            }

            if (var2 == 257) {
               if (this.themes.addPreset(this.themeNameBuffer) != null) {
                  this.themeNameBuffer = "";
                  this.config.save();
               }

               this.themeNameFocused = false;
               return true;
            }

            if (var2 == 256) {
               this.themeNameFocused = false;
               return true;
            }
         }

         if (this.searchFocused) {
            if (var2 == 259 && !this.search.isEmpty()) {
               this.search = this.search.substring(0, this.search.length() - 1);
               return true;
            }

            if (var2 == 257) {
               this.searchFocused = false;
               return true;
            }

            if (var2 == 256 && !this.search.isEmpty()) {
               this.search = "";
               return true;
            }
         }

         if (this.profileIrcInputFocused) {
            if (var2 == 259 && !this.profileIrcDraft.isEmpty()) {
               this.profileIrcDraft = this.profileIrcDraft.substring(0, this.profileIrcDraft.length() - 1);
               return true;
            }

            if (var2 == 257) {
               this.sendProfileIrcDraft();
               return true;
            }

            if (var2 == 256) {
               this.profileIrcInputFocused = false;
               return true;
            }
         }

         if (var2 != 256 && var2 != this.clickGui.getKeyBind()) {
            return super.keyPressed(var1);
         }

         if (var2 == 256 && this.profilePopupOpen) {
            this.closeProfilePopup();
            return true;
         }

         if (this.pickerTarget != null) {
            this.closePicker();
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

   private void bringToFront(ClickGuiScreen.PanelState var1) {
      if (var1 != null && this.panels.get(this.panels.size() - 1) != var1) {
         this.panels.remove(var1);
         this.panels.add(var1);
      }
   }

   public void init() {
      this.cancelPointerInteractions();
      if (this.width >= 32 && this.height >= 32) {
         float var1 = this.targetScale();
         this.animatedScale = var1;
         this.renderScaleVelocity = 0.0F;
         this.lastScale = var1;
         this.lastAnimationFrame = System.nanoTime();
         if (!this.panels.isEmpty()) {
            this.resetPanelLayout(var1);
         } else {
            for (Category var5 : Category.values()) {
               ClickGuiScreen.PanelState var6 = new ClickGuiScreen.PanelState(
                  var5.name().toLowerCase(Locale.ROOT),
                  var5,
                  RecoveredUjClass.panelX(this.width, var1, var5.ordinal()),
                  RecoveredUjClass.panelY(this.height, var1)
               );
               if (!this.embeddedInMenu) {
                  this.applySavedPosition(var6, var1);
               }

               this.panels.add(var6);
            }

            if (!this.embeddedInMenu) {
               ClickGuiScreen.PanelState var10 = new ClickGuiScreen.PanelState(
                  "themes", null, RecoveredUjClass.panelX(this.width, var1, -1), RecoveredUjClass.panelY(this.height, var1)
               );
               this.applySavedPosition(var10, var1);
               this.panels.add(0, var10);
            }

            if (this.embeddedInMenu || !this.panelLayoutFits(var1)) {
               this.resetPanelLayout(var1);
            }
         }
      }
   }

   private float shellAnimation(float var1) {
      return this.closing ? this.blurAnimation(var1) : var1;
   }

   private int baseColor() {
      return this.animatedThemeColor(COLOR_BASE, this.themes.base());
   }

   private void startClose() {
      if (!this.closing) {
         this.closingGuiFrom = this.globalAnimation();

         for (ClickGuiScreen.PanelState var2 : this.panels) {
            var2.targetX = var2.x;
            var2.targetY = var2.y;
            var2.velocityX = 0.0F;
            var2.velocityY = 0.0F;
         }

         this.closing = true;
         this.closingAt = System.nanoTime();
         this.searchFocused = false;
         this.commitStringEdit();
         this.draggingPanel = null;
         this.activeSlider = null;
         this.activeSliderRegion = null;
         this.pickerDrag = null;
         this.saveAll();
      }
   }

   private void applySavedPosition(ClickGuiScreen.PanelState var1, float var2) {
      ConfigManager.PanelPosition var3 = this.config.getPanelPosition(var1.id);
      if (var3 != null) {
         float var4 = Math.max(0.0F, this.width - 224.0F * var2);
         float var5 = Math.max(0.0F, this.height - 654.0F * var2);
         var1.x = clamp(var3.x(), 0.0F, 1.0F) * var4;
         var1.y = clamp(var3.y(), 0.0F, 1.0F) * var5;
         var1.targetX = var1.x;
         var1.targetY = var1.y;
         var1.velocityX = 0.0F;
         var1.velocityY = 0.0F;
      }
   }

   private static boolean contains(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 <= var4 + var6 && var2 <= var5 + var7;
   }

   private void applyProfileScrollDrag(float var1, boolean var2) {
      float var3 = var2 ? this.profileOnlineScrollTrackY : this.profileFriendsScrollTrackY;
      float var4 = var2 ? this.profileOnlineScrollTrackH : this.profileFriendsScrollTrackH;
      float var5 = var2 ? this.profileOnlineScrollThumbH : this.profileFriendsScrollThumbH;
      float var6 = var2 ? this.profileOnlineMaxScroll : this.profileFriendsMaxScroll;
      float var7 = var2 ? this.profileOnlineScrollDragOffset : this.profileFriendsScrollDragOffset;
      float var8 = Math.max(0.0F, var4 - var5);
      if (!(var8 <= 0.0F)) {
         float var9 = clamp(var1 - var7, var3, var3 + var8);
         float var10 = (var9 - var3) / var8 * var6;
         if (var2) {
            this.profileOnlineScroll = var10;
         } else {
            this.profileFriendsScroll = var10;
         }
      }
   }

   private void closeProfilePopup() {
      if (this.profilePopupOpen) {
         this.profilePopupOpen = false;
         this.profileIrcInputFocused = false;
         this.profileIrcDmPeer = null;
         this.profileIrcDmLabel = null;
         this.profileSelectedFriend = null;
         this.profileSelectedOnline = null;
         this.persistProfileWindow();
      }
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      this.profileFriendsScrollDragging = false;
      this.profileOnlineScrollDragging = false;
      this.profileIrcScrollDragging = false;
      if (this.draggingPanel != null) {
         this.savePanelPosition(this.draggingPanel, this.currentScale());
         this.config.save();
         this.draggingPanel = null;
      }

      if (this.activeSlider != null) {
         this.config.save();
         this.activeSlider = null;
         this.activeSliderRegion = null;
      }

      if (this.pickerDrag != null) {
         this.config.save();
         this.pickerDrag = null;
      }

      return true;
   }

   private RecoveredUpClass findRegionForTarget(RecoveredUoClass var1, Object var2) {
      for (int var3 = this.regions.size() - 1; var3 >= 0; var3--) {
         RecoveredUpClass var4 = this.regions.get(var3);
         if (var4.kind() == var1 && var4.target() == var2) {
            return var4;
         }
      }

      return null;
   }

   private void openProfilePopup() {
      ConfigManager.ProfileWindowState var1 = this.config.profileWindow();
      this.profilePopupScale = var1.scale();
      this.profilePopupCenterX = var1.centerX();
      this.profilePopupCenterY = var1.centerY();
      this.profileFriendsScroll = 0.0F;
      this.profileFriendsScrollDragging = false;
      this.profileOnlineScroll = 0.0F;
      this.profileOnlineScrollDragging = false;
      this.profileIrcScroll = 0.0F;
      this.profileIrcScrollDragging = false;
      this.profileIrcInputFocused = false;
      this.profileIrcDmPeer = null;
      this.profileIrcDmLabel = null;
      this.profileSelectedFriend = null;
      this.profileSelectedOnline = null;
      this.profilePopupOpen = true;
      this.profilePopupOpenedAt = System.nanoTime();
      IrcClient.ensureRecentMessagesLoaded();
   }

   private void renderFrame(GuiGraphicsExtractor var1, DeltaTracker var2) {
      this.updateWindowState();
      if (this.width >= 32 && this.height >= 32) {
         this.updateAnimationClock();
         if (!this.closing || elapsedMs(this.closingAt) < 320L) {
            this.updateRenderScale();
            this.reprojectForScaleChange();
            this.frameExtractor = var1;
            RecoveredMhClass.enter2D(var1, var2);
            RecoveredMfClass.beginFrame();

            try {
               this.regions.clear();
               this.updatePanelMotion();
               this.updateScrollMotion();
               this.animationFrame++;
               float var3 = this.currentScale();
               float var4 = this.globalAnimation();
               if (this.profilePopupOpen) {
                  this.renderProfilePopup(var3, var4);
               } else {
                  for (int var5 = 0; var5 < this.panels.size(); var5++) {
                     this.renderPanel(this.panels.get(var5), var3, this.panelAnimation(var5));
                  }

                  this.renderSearch(var3, var4);
               }

               if (!this.profilePopupOpen && this.pickerTarget != null) {
                  float var12 = Math.min(this.pickerAnimation(), var4);
                  if (this.pickerTarget != null && var12 > 0.001F) {
                     this.renderColorPicker(var3, var12);
                  }
               }

               this.regions.add(RecoveredUiClass.render(this.width, var3, var4, this.themes));
               RecoveredMfClass.flush();
            } finally {
               this.frameExtractor = null;
               RecoveredMhClass.exit2D();
            }
         } else if (this.minecraft != null && this.minecraft.gui.screen() == this) {
            this.minecraft.setScreenAndShow(null);
         }
      }
   }

   public boolean profilePopupStabilizeBlur() {
      return this.profilePopupOpen && elapsedMs(this.profilePopupOpenedAt) < 760L;
   }

   private static long elapsedMs(long var0) {
      return (System.nanoTime() - var0) / 1000000L;
   }

   public void tick() {
      this.updateWindowState();
      if (!this.closing && !this.embeddedInMenu && this.minecraft != null && !this.clickGui.usesNewInterface()) {
         this.startClose();
         this.minecraft.setScreenAndShow(RecoveredUlClass.create(this.modules, this.themes, this.config, this.clickGui));
      }
   }

   private static float smoothstep(float var0) {
      if ((var0 = clamp(var0, 0.0F, 1.0F)) < 0.5F) {
         return 4.0F * var0 * var0 * var0;
      }

      float var1 = -2.0F * var0 + 2.0F;
      return 1.0F - var1 * var1 * var1 * 0.5F;
   }

   private float blurAnimation(float var1) {
      return !this.closing ? 1.0F : smoothstep(clamp(var1 / 0.12F, 0.0F, 1.0F));
   }

   private boolean isProfileFriendsListHovered(double var1, double var3) {
      return contains(var1, var3, this.profileFriendsListX, this.profileFriendsListY, this.profileFriendsListW, this.profileFriendsListH);
   }

   private String resolveIrcLoginForFriend(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.trim();

         for (String var4 : this.profileOnlineForDisplay()) {
            if (var4.equalsIgnoreCase(var2)) {
               return var4;
            }
         }

         String var8 = RecoveredWmClass.resolveSiteLogin(var1);
         return var8 != null && !var8.isBlank() ? var8.trim() : var2;
      } else {
         return "";
      }
   }

   private void updateAnimationClock() {
      long var1 = System.nanoTime();
      this.animationDelta = clamp((float)(var1 - this.lastAnimationFrame) / 1.0E9F, 0.004166667F, 0.05F);
      this.lastAnimationFrame = var1;
   }

   private void openProfileFriendActionMenu(RecoveredUpClass var1) {
      float var2 = this.currentScale();
      float var3 = var1.w();
      float var4 = 28.0F * var2;
      float var5 = 4.0F * var2;
      float var6 = var4 * 2.0F + var5;
      this.profileFriendMenuW = var3;
      this.profileFriendMenuH = var6;
      this.profileFriendMenuX = var1.x();
      this.profileFriendMenuY = var1.y() + var1.h() + var5;
   }

   private void savePanelPosition(ClickGuiScreen.PanelState var1, float var2) {
      float var3 = Math.max(1.0F, this.width - 224.0F * var2);
      float var4 = Math.max(1.0F, this.height - 654.0F * var2);
      this.config.setPanelPosition(var1.id, clamp(var1.targetX / var3, 0.0F, 1.0F), clamp(var1.targetY / var4, 0.0F, 1.0F));
   }

   private void resetPanelPosition(ClickGuiScreen.PanelState var1, float var2) {
      if (var1 != null) {
         if (this.embeddedInMenu) {
            int var3 = var1.category == null ? 0 : var1.category.ordinal();
            float var4 = this.panels.size() * 232.0F * var2 - 8.0F * var2;
            float var5 = Math.max(this.width * 0.455F, this.width - var4 - this.width * 0.095F);
            var1.targetX = var5 + var3 * 232.0F * var2;
            var1.targetY = (this.height - 654.0F * var2) * 0.5F - 14.0F * var2;
         } else {
            var1.targetX = RecoveredUjClass.panelX(this.width, var2, var1.category == null ? -1 : var1.category.ordinal());
            var1.targetY = RecoveredUjClass.panelY(this.height, var2);
         }
      }
   }

   private void applyProfileIrcScrollDrag(float var1) {
      float var2 = Math.max(0.0F, this.profileIrcScrollTrackH - this.profileIrcScrollThumbH);
      if (!(var2 <= 0.0F)) {
         float var3 = clamp(var1 - this.profileIrcScrollDragOffset, this.profileIrcScrollTrackY, this.profileIrcScrollTrackY + var2);
         this.profileIrcScroll = (var3 - this.profileIrcScrollTrackY) / var2 * this.profileIrcMaxScroll;
      }
   }

   private int currentPickerRgb() {
      return Color.HSBtoRGB(this.pickerHue, this.pickerSaturation, this.pickerValue) & 16777215;
   }

   @Override
   public void text(float var1, float var2, float var3, String var4, int var5, int var6, float var7, float var8) {
      RecoveredMfClass.text(var1, var2, var3 * var7, var4).weight(var6).color(alpha(var5, var8)).draw();
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   private static String formatNumber(double var0) {
      return Math.abs(var0 - Math.rint(var0)) < 1.0E-5
         ? Long.toString(Math.round(var0))
         : String.format(Locale.ROOT, "%.2f", var0).replaceAll("0+$", "").replaceAll("\\.$", "");
   }

   private void renderSearch(float var1, float var2) {
      float var3 = clamp(var2, 0.0F, 1.0F);
      float var4 = 0.85F + var3 * 0.15F;
      float var5 = var1 * var4;
      float var6 = 224.0F * var5;
      float var7 = 40.0F * var5;
      float var8 = this.footerBaseY(var1);
      float var9 = 40.0F * var1;
      float var10 = this.embeddedInMenu ? this.width * 0.745F : this.width * 0.5F;
      float var11 = var8 + var9 * 0.5F + this.footerMotionOffset(var1, var2);
      float var12 = var10 - var6 * 0.5F;
      float var13 = var11 - var7 * 0.5F;
      float var14 = this.shellAnimation(var2);
      RecoveredMfClass.rect(var12, var13, var6, var7)
         .color(alpha(this.baseColor(), var14))
         .border(Math.max(0.5F, var5), alpha(234881023, var2))
         .radius(15.0F * var5)
         .blur(18.0F * var5, this.blurAnimation(var2))
         .draw();
      String var15 = this.search.isEmpty() ? RecoveredUuClass.text("Search modules") : this.search;
      this.text(var12 + 12.0F * var5, var13 + 13.0F * var5, 11.0F, var15, this.search.isEmpty() ? this.tertiaryColor() : this.secondaryColor(), 500, var5, var2);
      this.regions.add(new RecoveredUpClass(RecoveredUoClass.SEARCH, this, null, var12, var13, var6, var7, null));
   }

   private float settingHeight(Setting<?> var1, float var2) {
      return this.elementFor(var1).height(var2);
   }

   private void renderProfilePopupControls(float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = 16.0F * var4;
      float var8 = var3 - var7 * 2.0F;
      float var9 = 22.0F * var4;
      float var10 = 10.0F * var4;
      float var11 = 23.0F * var4;
      float var12 = 6.0F * var4;
      float var13 = var6 - var10 - var9;
      RecoveredUtClass.Tab[] var14 = RecoveredUtClass.Tab.values();
      float var15 = 6.0F * var4;
      float var16 = 0.0F;
      float[] var17 = new float[var14.length];

      for (int var18 = 0; var18 < var14.length; var18++) {
         var17[var18] = RecoveredMzClass.forWeight(500).getWidth(RecoveredUuClass.text(var14[var18].label()), 10.0F * var4) + 14.0F * var4;
         var16 += var17[var18];
      }

      float var27;
      float var28 = var1 + (var3 - (var27 = var16 + var15 * (var14.length - 1))) * 0.5F;

      for (int var19 = 0; var19 < var14.length; var19++) {
         RecoveredUtClass.Tab var20 = var14[var19];
         float var21 = var17[var19];
         int var22 = this.profileTab == var20 ? 1 : 0;
         int var23 = var22 != 0 ? 100663295 : 117440511;
         int var24 = var22 != 0 ? alpha(this.accentColor(), var5) : alpha(318767103, var5);
         RecoveredMfClass.rect(var28, var13, var21, var9).color(alpha(var23, var5)).border(Math.max(0.5F, var4), var24).radius(6.0F * var4).draw();
         float var25 = RecoveredMzClass.forWeight(500).getWidth(RecoveredUuClass.text(var20.label()), 10.0F * var4);
         RecoveredMfClass.text(var28 + (var21 - var25) * 0.5F, var13 + (var9 - 10.0F * var4) * 0.5F, 10.0F * var4, RecoveredUuClass.text(var20.label()))
            .font(RecoveredMzClass.forWeight(500))
            .color(alpha(var22 != 0 ? this.primaryColor() : this.secondaryColor(), var5))
            .draw();
         this.regions.add(new RecoveredUpClass(RecoveredUoClass.PROFILE_TAB, var20, null, var28, var13, var21, var9, null));
         var28 += var21 + var15;
      }

      List<RecoveredUtClass.Action> var29 = RecoveredUtClass.actionsFor(this.profileTab);
      int var30 = var29.size();
      float var31 = var30 * var11 + Math.max(0, var30 - 1) * var12;
      float var32 = var13 - var10;
      float var33 = var32 - var31;

      for (Object recoveredElement3134 : var29) {
         RecoveredUtClass.Action var35 = (RecoveredUtClass.Action)recoveredElement3134;
         this.renderProfilePopupActionButton(var1 + var7, var33, var8, var11, var4, var5, var35);
         var33 += var11 + var12;
      }
   }

   private void setProfileScrollFromThumbCenter(float var1, RecoveredUpClass var2, boolean var3) {
      float var4 = var3 ? this.profileOnlineMaxScroll : this.profileFriendsMaxScroll;
      if (!(var4 <= 0.0F) && !(var2.h() <= 0.0F)) {
         float var6 = var3 ? this.profileOnlineScrollThumbH : this.profileFriendsScrollThumbH;
         float var7 = var3 ? this.profileOnlineScrollDragOffset : this.profileFriendsScrollDragOffset;
         float var8 = Math.max(0.0F, var2.h() - var6);
         if (var8 <= 0.0F) {
            if (var3) {
               this.profileOnlineScroll = 0.0F;
            } else {
               this.profileFriendsScroll = 0.0F;
            }
         } else {
            float var9 = "track".equals(var2.value()) ? var1 - var6 * 0.5F : var1 - var7;
            var9 = clamp(var9, var2.y(), var2.y() + var8);
            float var10 = (var9 - var2.y()) / var8 * var4;
            if (var3) {
               this.profileOnlineScroll = var10;
            } else {
               this.profileFriendsScroll = var10;
            }
         }
      }
   }

   private <T> float motion(Map<T, ClickGuiScreen.MotionState> var1, T var2, boolean var3) {
      return this.motion(var1, var2, var3 ? 1.0F : 0.0F);
   }

   private void renderModules(ClickGuiScreen.PanelState var1, float var2, float var3, float var4, float var5) {
      float var7 = 8.0F * var4;
      float var8 = var2 + var7;
      float var6;
      float var9 = var6 = var3 + var7 - var1.scroll;
      float var10 = 208.0F * var4;
      int var11 = 0;

      for (Module var13 : this.modules.getByCategory(var1.category)) {
         if (this.matchesSearch(var13)) {
            float var14 = this.moduleHeight(var13, var4);
            if (var6 + var14 >= var3 && var6 <= var3 + 608.0F * var4) {
               this.renderModule(var1, var13, var8, var6, var10, var14, var4, var5);
            }

            var6 += var14 + 8.0F * var4;
            var11++;
         }
      }

      float var18 = Math.max(0.0F, var6 - var9 - 8.0F * var4);
      float var19 = 608.0F * var4 - var7 * 2.0F;
      var1.maxScroll = Math.max(0.0F, var18 - var19);
      var1.targetScroll = clamp(var1.targetScroll, 0.0F, var1.maxScroll);
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.renderFrame(var1, this.minecraft.getDeltaTracker());
   }

   private float panelSpring(ClickGuiScreen.PanelState var1) {
      if (this.closing) {
         return 0.0F;
      } else {
         int var2 = this.panels.indexOf(var1);
         if (var2 < 0) {
            return 0.0F;
         } else {
            float var3 = (this.panels.size() - 1) * 0.5F;
            long var4 = Math.round(Math.abs(var2 - var3) * 40.0F);
            long var6 = elapsedMs(this.openedAt) - var4 - 300L;
            if (var6 > 0L && var6 < 220L) {
               float var8 = (float)var6 / 220.0F;
               return (float)(Math.sin(Math.PI * var8) * Math.exp(-2.6F * var8));
            } else {
               return 0.0F;
            }
         }
      }
   }

   private boolean matchesSearch(Module var1) {
      if (this.search.isBlank()) {
         return true;
      }

      String var2 = this.search.toLowerCase(Locale.ROOT);
      return var1.getName().toLowerCase(Locale.ROOT).contains(var2)
         || var1.getDescription().toLowerCase(Locale.ROOT).contains(var2)
         || RecoveredUuClass.text(var1.getDescription()).toLowerCase(Locale.ROOT).contains(var2)
         || RecoveredUuClass.text(var1.getCategory().displayName()).toLowerCase(Locale.ROOT).contains(var2);
   }

   private <T> float motion(Map<T, ClickGuiScreen.MotionState> var1, T var2, float var3) {
      ClickGuiScreen.MotionState var4 = var1.computeIfAbsent(var2, var1x -> new ClickGuiScreen.MotionState(var3));
      var4.update(var3, this.animationDelta, this.animationFrame);
      return var4.value;
   }

   public static final class MotionState {
      private int frame = Integer.MIN_VALUE;
      private float velocity;
      private float value;

      private MotionState(float var1) {
         this.value = var1;
      }

      private void updateCustom(float var1, float var2, int var3, float var4, float var5) {
         if (this.frame != var3) {
            this.frame = var3;
            float var6 = (var1 - this.value) * var4 - this.velocity * var5;
            this.velocity += var6 * var2;
            this.value = this.value + this.velocity * var2;
            if (Math.abs(var1 - this.value) < 5.0E-4F && Math.abs(this.velocity) < 0.002F) {
               this.value = var1;
               this.velocity = 0.0F;
            }

            this.value = ClickGuiScreen.clamp(this.value, -0.08F, 1.08F);
         }
      }

      private void update(float var1, float var2, int var3) {
         this.updateCustom(var1, var2, var3, 285.0F, 29.0F);
      }
   }

   public static final class PanelState {
      private float scroll;
      private final Category category;
      private float targetY;
      private float targetScroll;
      private float targetX;
      private float renderWidth;
      private float y;
      private float velocityX;
      private float renderX;
      private float maxScroll;
      private float velocityY;
      private float scrollVelocity;
      private float renderHeight;
      private float renderY;
      private float x;
      private final String id;

      private PanelState(String var1, Category var2, float var3, float var4) {
         this.id = var1;
         this.category = var2;
         this.x = var3;
         this.y = var4;
         this.targetX = var3;
         this.targetY = var4;
      }
   }

   public interface PickerTarget {
      void set(int var1);

      boolean hasAlpha();

      int get();
   }

   public static final class SettingPickerTarget implements ClickGuiScreen.PickerTarget {
      private final ColorSetting setting;

      private SettingPickerTarget(ClickGuiScreen param1, ColorSetting nullx) {
         Objects.requireNonNull(param1);
         super();
         this.setting = nullx;
      }

      @Override
      public void set(int var1) {
         this.setting.set(var1);
      }

      @Override
      public boolean hasAlpha() {
         return this.setting.hasAlpha();
      }

      @Override
      public int get() {
         return this.setting.get();
      }
   }

   public static final class ThemeSlotPickerTarget implements ClickGuiScreen.PickerTarget {
      private final ClickGuiScreen this$0;
      private final int slot;

      @Override
      public int get() {
         return this.this$0.themes.slot(this.slot);
      }

      @Override
      public boolean hasAlpha() {
         return this.slot != 1;
      }

      @Override
      public void set(int var1) {
         this.this$0.themes.setSlot(this.slot, var1);
      }

      private ThemeSlotPickerTarget(ClickGuiScreen param1, int nullx) {
         Objects.requireNonNull(param1);
         this.this$0 = param1;
         super();
         this.slot = nullx;
      }
   }
}
