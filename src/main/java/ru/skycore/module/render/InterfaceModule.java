package ru.skycore.module.render;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.ui.hud.ArmorHudHud;
import ru.skycore.ui.hud.BindsHud;
import ru.skycore.ui.hud.CooldownsHud;
import ru.skycore.ui.hud.HotbarHud;
import ru.skycore.ui.hud.HotkeysHud;
import ru.skycore.ui.hud.InformationHud;
import ru.skycore.ui.hud.MediaPlayerHud;
import ru.skycore.ui.hud.NotificationsHud;
import ru.skycore.ui.hud.PotionsHud;
import ru.skycore.ui.hud.StafflistHud_ly;
import ru.skycore.ui.hud.TargetHudHud;
import ru.skycore.ui.hud.WatermarkHud;

public final class InterfaceModule extends Module {
   private final ModeSetting armorStyle;
   private final CooldownsHud cooldowns;
   private final Map<String, NumberSetting> sizes;
   private final ModeSetting invertColorsMode;
   private final BooleanSetting watermarkPing;
   private final WatermarkHud watermark;
   private final HotkeysHud hotkeys;
   private final BooleanSetting mediaPauseBindEnabled;
   private final MediaPlayerHud mediaPlayer;
   private final BooleanSetting glow;
   private final KeybindSetting mediaPauseBind;
   private final ModeSetting targetStyle;
   private final NotificationsHud notifications;
   private final HotbarHud hotbar;
   private final StafflistHud_ly staffList;
   private final BindsHud binds;
   private final ArmorHudHud armorHud;
   private final BooleanSetting watermarkUser;
   private final ModeSetting watermarkPosition;
   private final PotionsHud potions;
   private final BooleanSetting watermarkFps;
   private final Map<String, BooleanSetting> customSizes;
   private final InformationHud information;
   private final BooleanSetting hotkeyIcons;
   private final ModeSetSetting elements = this.add(
      new ModeSetSetting(
         "Elements",
         List.of(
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
         ),
         Set.of(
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
         )
      )
   );
   private final BooleanSetting invertColors;
   private final BooleanSetting blur;
   private final TargetHudHud targetHud;
   private final NumberSetting size;

   public boolean isHotkeysEnabled() {
      return this.isEnabled() && this.elements.isSelected("Hotkeys");
   }

   public boolean showWatermarkFps() {
      return this.watermarkFps.get();
   }

   public boolean isStaffListEnabled() {
      return this.isEnabled() && this.elements.isSelected("StaffList");
   }

   public boolean isHotbarEnabled() {
      return this.isEnabled() && this.elements.isSelected("Hotbar");
   }

   public BooleanSetting invertColorsSetting() {
      return this.invertColors;
   }

   public HotkeysHud hotkeys() {
      return this.hotkeys;
   }

   public ModeSetting armorStyleSetting() {
      return this.armorStyle;
   }

   public CooldownsHud cooldowns() {
      return this.cooldowns;
   }

   public PotionsHud potions() {
      return this.potions;
   }

   public TargetHudHud targetHud() {
      return this.targetHud;
   }

   public boolean isBindsEnabled() {
      return this.isEnabled() && this.elements.isSelected("Binds");
   }

   @Native
   public boolean isInformationEnabled() {
      return this.isEnabled() ? this.elements.isSelected("Information") : false;
   }

   public StafflistHud_ly staffList() {
      return this.staffList;
   }

   @Native
   public boolean isArmorHudEnabled() {
      return this.isEnabled() ? this.elements.isSelected("ArmorHUD") : false;
   }

   public InterfaceModule() {
      super("Interface", "HUD elements", Category.RENDER);
      this.sizes = new LinkedHashMap<>();
      this.size = this.add(new NumberSetting("Size", 1.0, 0.5, 2.0, 0.01));
      this.customSizes = new LinkedHashMap<>();
      this.watermarkUser = this.add(new BooleanSetting("Watermark User", true));
      this.watermarkFps = this.add(new BooleanSetting("Watermark FPS", true));
      this.watermarkPing = this.add(new BooleanSetting("Watermark MS", true));
      this.watermarkPosition = this.add(new ModeSetting("Watermark Position", "Left", "Left", "Center", "Right"));
      this.armorStyle = this.add(new ModeSetting("ArmorHUD Style", "Vertical", "Vertical", "Horizontal"));
      this.targetStyle = this.add(new ModeSetting("TargetHUD Style", "Classic", "Classic", "Bar"));
      this.invertColors = this.add(new BooleanSetting("Invert colors", false));
      this.invertColorsMode = this.add(new ModeSetting("Invert colors mode", "Dark top", "Dark top", "Dark bottom"));
      this.hotkeyIcons = this.add(new BooleanSetting("Иконки", false));
      this.blur = this.add(new BooleanSetting("Blur", true));
      this.glow = this.add(new BooleanSetting("Glow", false));
      this.watermark = new WatermarkHud();
      this.information = new InformationHud();
      this.hotkeys = new HotkeysHud();
      this.staffList = new StafflistHud_ly();
      this.binds = new BindsHud();
      this.hotbar = new HotbarHud();
      this.potions = new PotionsHud();
      this.cooldowns = new CooldownsHud();
      this.mediaPlayer = new MediaPlayerHud();
      this.mediaPauseBindEnabled = this.add(new BooleanSetting("MediaPlayer Pause/Play bind", "Enable a hotkey to pause or resume the current track.", false));
      this.mediaPauseBind = this.add(new KeybindSetting("MediaPlayer Pause/Play key", "Press a key or mouse button to toggle playback.", -1));
      this.armorHud = new ArmorHudHud();
      this.targetHud = new TargetHudHud();
      this.notifications = new NotificationsHud();
      this.invertColorsMode.visibleWhen(this.invertColors::get);
      this.mediaPauseBind.visibleWhen(this.mediaPauseBindEnabled::get);
      SkycoreClient.events()
         .subscribe(
            KeyInputEvent.class,
            var1 -> {
               if (this.isEnabled()
                  && this.mediaPauseBindEnabled.get()
                  && var1.pressed()
                  && var1.client().gui.screen() == null
                  && this.mediaPauseBind.get() != -1
                  && var1.key().key() == this.mediaPauseBind.get()) {
                  this.mediaPlayer.togglePlayback();
               }
            }
         );
      SkycoreClient.events()
         .subscribe(
            MouseInputEvent.class,
            var1 -> {
               if (this.isEnabled()
                  && this.mediaPauseBindEnabled.get()
                  && var1.pressed()
                  && var1.client().gui.screen() == null
                  && this.mediaPauseBind.get() != -1
                  && 1000 + var1.button().button() == this.mediaPauseBind.get()) {
                  this.mediaPlayer.togglePlayback();
               }
            }
         );

      for (String var2 : List.of(
         "Watermark", "Information", "Hotkeys", "StaffList", "MediaPlayer", "Binds", "Hotbar", "Potions", "Cooldowns", "ArmorHUD", "TargetHUD", "Notifications"
      )) {
         this.sizes.put(var2, this.add(new NumberSetting(var2 + " Size", 1.0, 0.5, 2.0, 0.01)));
         this.customSizes.put(var2, this.add(new BooleanSetting(var2 + " Custom size", false)));
      }

      this.watermarkUser.visibleWhen(() -> false);
      this.watermarkFps.visibleWhen(() -> false);
      this.watermarkPing.visibleWhen(() -> false);
      this.watermarkPosition.visibleWhen(() -> false);
      this.targetStyle.visibleWhen(() -> false);
      this.armorStyle.visibleWhen(() -> this.elements.isSelected("ArmorHUD"));
      this.sizes.values().forEach(var0 -> var0.visibleWhen(() -> false));
      this.customSizes.values().forEach(var0 -> var0.visibleWhen(() -> false));
      this.glow.visibleWhen(() -> !this.elements.get().isEmpty());
      this.setEnabled(true);
   }

   public NumberSetting sizeSetting(String var1) {
      return this.sizes.get(var1);
   }

   public ModeSetting watermarkPositionSetting() {
      return this.watermarkPosition;
   }

   public InformationHud information() {
      return this.information;
   }

   public boolean invertColors() {
      return this.invertColors.get();
   }

   public NumberSetting globalSizeSetting() {
      return this.size;
   }

   public BindsHud binds() {
      return this.binds;
   }

   public boolean showWatermarkUser() {
      return this.watermarkUser.get();
   }

   public float size(String var1) {
      NumberSetting var2 = this.sizes.get(var1);
      BooleanSetting var3 = this.customSizes.get(var1);
      return var3 != null && var3.get() && var2 != null ? var2.get().floatValue() : this.size.get().floatValue();
   }

   public boolean hotkeyIconsEnabled() {
      return this.hotkeyIcons.get();
   }

   public BooleanSetting customSizeSetting(String var1) {
      return this.customSizes.get(var1);
   }

   public NotificationsHud notifications() {
      return this.notifications;
   }

   public boolean showWatermarkPing() {
      return this.watermarkPing.get();
   }

   public boolean blurEnabled() {
      return this.isEnabled() && this.blur.get();
   }

   public BooleanSetting watermarkSetting(String var1) {
      return switch (var1) {
         case "User" -> this.watermarkUser;
         case "FPS" -> this.watermarkFps;
         case "MS" -> this.watermarkPing;
         default -> null;
      };
   }

   public ModeSetSetting elements() {
      return this.elements;
   }

   public boolean isPotionsEnabled() {
      return this.isEnabled() && this.elements.isSelected("Potions");
   }

   public boolean isWatermarkEnabled() {
      return this.isEnabled() && this.elements.isSelected("Watermark");
   }

   public boolean isTargetHudEnabled() {
      return this.isEnabled() && this.elements.isSelected("TargetHUD");
   }

   public boolean isNotificationsEnabled() {
      return this.isEnabled() && this.elements.isSelected("Notifications");
   }

   public boolean isCooldownsEnabled() {
      return this.isEnabled() && this.elements.isSelected("Cooldowns");
   }

   public ArmorHudHud armorHud() {
      return this.armorHud;
   }

   public MediaPlayerHud mediaPlayer() {
      return this.mediaPlayer;
   }

   public boolean glowEnabled() {
      return this.isEnabled() && this.glow.get();
   }

   public boolean isMediaPlayerEnabled() {
      return this.isEnabled() && this.elements.isSelected("MediaPlayer");
   }

   public HotbarHud hotbar() {
      return this.hotbar;
   }

   public ModeSetting targetStyleSetting() {
      return this.targetStyle;
   }

   public ModeSetting invertColorsModeSetting() {
      return this.invertColorsMode;
   }

   public WatermarkHud watermark() {
      return this.watermark;
   }

   public boolean invertColorsDarkTop() {
      return this.invertColorsMode.is("Dark top");
   }

   private static int __adl_guard_fadd076a525265f9() {
      return 2032554027;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/render/InterfaceModule", InterfaceModule.class);
   }
}
