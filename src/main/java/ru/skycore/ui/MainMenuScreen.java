package ru.skycore.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredNeClass;
import ru.skycore.recovered.RecoveredNhClass;
import ru.skycore.recovered.RecoveredPiClass;
import ru.skycore.recovered.RecoveredRuClass;
import ru.skycore.recovered.RecoveredRvClass;
import ru.skycore.recovered.RecoveredRwClass;
import ru.skycore.recovered.RecoveredUrClass;
import ru.skycore.recovered.RecoveredUsClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.ui.hud.HudPanelStyle;

public final class MainMenuScreen extends Screen {
   private static final long GREETING_HOLD_MS = 700L;
   private float altViewportHeight;
   private static final Identifier[] BACKGROUNDS = new Identifier[]{Identifier.parse("skycore:textures/gui/background.png")};
   private static final Identifier MICROSOFT_ICON = Identifier.parse("skycore:textures/gui/microsoft.png");
   private long lastFrame;
   private long quoteAt;
   private final Map<String, Float> altHover;
   private static final int BUTTON_IDLE = 184549375;
   private static final long TYPE_CHAR_MS = 26L;
   private final List<MainMenuScreen.AltRowMotion> altRows;
   private String highlightedAlt;
   private boolean nickFocused;
   private static final long ENTER_MS = 620L;
   private static final long GREETING_ERASE_MS = 1650L;
   private float altScrollTarget;
   private static final Identifier RUSSIAN_FLAG = Identifier.parse("skycore:textures/gui/language/russian.png");
   private float altSearchFocus;
   private static final Identifier ENGLISH_FLAG = Identifier.parse("skycore:textures/gui/language/english.png");
   private static final Identifier[] LANGUAGE_PROMPTS = new Identifier[]{
      Identifier.parse("skycore:textures/gui/language/choose_your_language.png"), Identifier.parse("skycore:textures/gui/language/choose_your_language_ru.png")
   };
   private float nickHover;
   private static final MainMenuScreen.QuoteLine QUOTE_TOP = new MainMenuScreen.QuoteLine(
      new MainMenuScreen.QuotePart("Sky", true), new MainMenuScreen.QuotePart(" above the noise.", false)
   );
   private static final long STAGGER_MS = 70L;
   private float altSearchHover;
   private String revealAlt;
   private static final int EXIT_HOVER = -50373;
   private float microsoftHover;
   private static final int BORDER_IDLE = 218103807;
   private long openedAt;
   private static final int QUOTE_BASE = -419430401;
   private static final float MICROSOFT_BUTTON_WIDTH = 106.0F;
   private boolean microsoftSigningIn;
   private String altSearch;
   private static final int TEXT_IDLE = -1275068417;
   private final float[] languageHover;
   private long altRandomPressedAt;
   private final RecoveredUsClass changelog;
   private float addButtonHover;
   private float altEmptyFade;
   private static final int TEXT_HOVER = -1;
   private final float[] hover;
   private String nickBuffer;
   private static final int GREETING_FRAME_COUNT = 48;
   private boolean altSearchFocused;
   private long highlightUntil;
   private long altAnimAt;
   private final RecoveredUrClass atmosphere = new RecoveredUrClass();
   private float altScroll;
   private static final MainMenuScreen.QuoteLine QUOTE_BOTTOM = new MainMenuScreen.QuoteLine(
      new MainMenuScreen.QuotePart("Core", true), new MainMenuScreen.QuotePart(" stays quiet.", false)
   );
   private static final MainMenuScreen.QuoteLine QUOTE_ALT_TOP = new MainMenuScreen.QuoteLine(
      new MainMenuScreen.QuotePart("Alts", true), new MainMenuScreen.QuotePart(" lined up.", false)
   );
   private float altMaxScroll;
   private final float[] socialHover;
   private boolean altAnimToAlt;
   private static final long GREETING_DRAW_MS = 1650L;
   private static final long TYPE_LINE_GAP_MS = 280L;
   private static final MainMenuScreen.QuoteLine QUOTE_ALT_BOTTOM = new MainMenuScreen.QuoteLine(
      new MainMenuScreen.QuotePart("Session", true), new MainMenuScreen.QuotePart(" is yours.", false)
   );
   private float randomNameHover;
   private String microsoftStatus;
   private float frameDelta;
   private long altAddPressedAt;
   private float altNickFocus;
   private static final float BACKGROUND_ASPECT = 1.7768332F;
   private final List<MainMenuScreen.MenuRegion> regions;
   private static final Identifier[][] GREETING_FRAMES = new Identifier[][]{greetingFrames("en"), greetingFrames("ru"), greetingFrames("pl")};
   private static final long ALT_TRANSITION_MS = 620L;
   private boolean quoteAlt;
   private static final long TYPE_START_MS = 320L;
   private static final int EXIT_IDLE = -1711276033;
   private boolean altView;

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      double var3 = var1.x();
      double var5 = var1.y();
      int var7 = var1.button();
      if (RecoveredUuClass.hasSavedSelection() && !this.altView && this.altBlend() < 0.05F && this.changelog.click(var3, var5, var7)) {
         return true;
      }

      if (RecoveredUuClass.hasSavedSelection()) {
         for (int var11 = this.regions.size() - 1; var11 >= 0; var11--) {
            MainMenuScreen.MenuRegion var12 = this.regions.get(var11);
            if (contains(var3, var5, var12.x, var12.y, var12.w, var12.h)) {
               if (var7 == 1) {
                  if (var12.action != MainMenuScreen.Action.ALT_ACCOUNT && var12.action != MainMenuScreen.Action.ALT_DELETE) {
                     return false;
                  }

                  this.removeAlt(var12.payload);
                  return true;
               }

               if (var7 != 0) {
                  return false;
               }

               if (var12.action != MainMenuScreen.Action.ALT_SEARCH) {
                  this.altSearchFocused = false;
               }

               if (var12.action != MainMenuScreen.Action.ALT_INPUT) {
                  this.nickFocused = false;
               }

               switch (var12.action) {
                  case SINGLEPLAYER:
                     this.minecraft.setScreenAndShow(new SelectWorldScreen(this));
                     break;
                  case MULTIPLAYER:
                     this.minecraft.setScreenAndShow(new JoinMultiplayerScreen(this));
                     break;
                  case ALT_MANAGER:
                     this.openAltManager();
                     break;
                  case SETTINGS:
                     this.minecraft.setScreenAndShow(new OptionsScreen(this, this.minecraft.options, false));
                     break;
                  case EXIT:
                     this.minecraft.stop();
                     break;
                  case DISCORD:
                     Util.getPlatform().openUri("https://discord.gg/wh8uWjRCwG");
                     break;
                  case TELEGRAM:
                     Util.getPlatform().openUri("https://t.me/skycorexyz");
                     break;
                  case ALT_INPUT:
                     this.nickFocused = true;
                     return true;
                  case ALT_ADD:
                     this.altAddPressedAt = System.nanoTime();
                     this.commitNick();
                     return true;
                  case ALT_RANDOM:
                     this.altRandomPressedAt = System.nanoTime();
                     String var10 = RecoveredRuClass.INSTANCE.randomNickname();
                     if (RecoveredRuClass.INSTANCE.add(var10)) {
                        this.revealNewAlt(var10);
                     }

                     this.nickFocused = false;
                     return true;
                  case ALT_SEARCH:
                     this.altSearchFocused = true;
                     return true;
                  case MICROSOFT_LOGIN:
                     if (!this.microsoftSigningIn) {
                        this.microsoftSigningIn = true;
                        this.microsoftStatus = "Requesting Microsoft login code...";
                        RecoveredRwClass.begin(
                           var1x -> {
                              this.microsoftStatus = var1x.startsWith("Set SKYCORE_MICROSOFT_CLIENT_ID")
                                 ? (RecoveredUuClass.isRussian() ? "Для входа нужен Client ID приложения Microsoft" : "Microsoft app Client ID is required")
                                 : var1x;
                              if (!var1x.startsWith("Microsoft: enter code")) {
                                 this.microsoftSigningIn = false;
                              }
                           },
                           var1x -> {
                              RecoveredRuClass.INSTANCE.addMicrosoft(var1x);
                              this.microsoftSigningIn = false;
                              this.microsoftStatus = "Signed in: " + var1x.name();
                           }
                        );
                     }

                     return true;
                  case ALT_ACCOUNT:
                     this.nickFocused = false;
                     if (!RecoveredRuClass.INSTANCE.select(var12.payload) && RecoveredRuClass.INSTANCE.isMicrosoft(var12.payload)) {
                        this.microsoftStatus = "Sign in to Microsoft again to use this account";
                     }

                     return true;
                  case ALT_DELETE:
                     this.removeAlt(var12.payload);
                     return true;
               }

               return true;
            }
         }

         if (var7 == 0 && this.altBlend() > 0.55F) {
            this.altSearchFocused = false;
            this.nickFocused = false;
         }

         return false;
      } else {
         if (var7 == 0) {
            for (int var8 = this.regions.size() - 1; var8 >= 0; var8--) {
               MainMenuScreen.MenuRegion var9 = this.regions.get(var8);
               if (contains(var3, var5, var9.x, var9.y, var9.w, var9.h)) {
                  if (var9.action == MainMenuScreen.Action.LANGUAGE_RUSSIAN) {
                     this.selectLanguage(true);
                  } else if (var9.action == MainMenuScreen.Action.LANGUAGE_ENGLISH) {
                     this.selectLanguage(false);
                  }

                  return true;
               }
            }
         }

         return true;
      }
   }

   private void renderSnow() {
      for (int var1 = 0; var1 < this.atmosphere.count(this.width, this.height); var1++) {
         RecoveredUrClass.Flake var2 = this.atmosphere.flake(var1, this.width, this.height);
         float var3 = var2.size();
         int var4 = var2.alpha() << 24 | 14545663;
         if (var2.crystal()) {
            RecoveredMfClass.rect(var2.x() - var3 * 0.5F, var2.y() - var3 * 0.13F, var3, var3 * 0.26F).color(var4).radius(var3 * 0.13F).hudGlow(false).draw();
            RecoveredMfClass.rect(var2.x() - var3 * 0.13F, var2.y() - var3 * 0.5F, var3 * 0.26F, var3).color(var4).radius(var3 * 0.13F).hudGlow(false).draw();
         } else {
            RecoveredMfClass.rect(var2.x(), var2.y(), var3, var3).color(var4).radius(var3 * 0.5F).hudGlow(false).draw();
         }
      }
   }

   private static Identifier[] greetingFrames(String var0) {
      Identifier[] var1 = new Identifier[48];

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = Identifier.parse(String.format(Locale.ROOT, "skycore:textures/gui/greeting_frames/%s/frame_%02d.png", var0, var2));
      }

      return var1;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (!RecoveredUuClass.hasSavedSelection()) {
         return true;
      } else if (this.changelog.scroll(var1, var3, var7)) {
         return true;
      } else if (this.altBlend() > 0.45F && this.altMaxScroll > 0.0F) {
         this.revealAlt = null;
         this.altScrollTarget = clamp(this.altScrollTarget - (float)var7 * 28.0F, 0.0F, this.altMaxScroll);
         return true;
      } else {
         return false;
      }
   }

   private void renderAltManager(int var1, int var2, float var3) {
      float var4 = this.panelSpring();
      float var5 = clamp(var3 * 1.15F, 0.0F, 1.0F);
      if (!(var5 <= 0.01F)) {
         float var6 = this.uiScale();
         int var7 = SkycoreClient.themes().accent() | 0xFF000000;
         List<String> var8 = RecoveredRuClass.INSTANCE.alts();
         String var9 = this.altSearch.toLowerCase(Locale.ROOT);
         List<String> var10 = var8.stream().filter(var1x -> var1x.toLowerCase(Locale.ROOT).contains(var9)).toList();
         String var11 = RecoveredRuClass.INSTANCE.selected();
         HashSet var12 = new HashSet<>(var8);
         HashSet var13 = new HashSet<>(var10);
         HashSet var14 = new HashSet();

         for (MainMenuScreen.AltRowMotion var16 : this.altRows) {
            var14.add(var16.name);
         }

         for (Object recoveredElement311 : var8) {
            String var99 = (String)recoveredElement311;
            if (var14.add(var99)) {
               this.altRows.add(new MainMenuScreen.AltRowMotion(var99));
            }
         }

         for (MainMenuScreen.AltRowMotion var100 : this.altRows) {
            var100.visible = var13.contains(var100.name);
            var100.amount = this.altEase(var100.amount, var100.visible ? 1.0F : 0.0F, 16.0F);
            var100.selected = this.altEase(var100.selected, var100.name.equalsIgnoreCase(var11) ? 1.0F : 0.0F, 14.0F);
            var100.highlight = this.altEase(
               var100.highlight, var100.name.equals(this.highlightedAlt) && System.nanoTime() < this.highlightUntil ? 1.0F : 0.0F, 9.0F
            );
         }

         this.altRows.removeIf(var2x -> {
            if (!var12.contains(var2x.name) && !(var2x.amount > 0.0F)) {
               this.altHover.remove(var2x.name.toLowerCase(Locale.ROOT));
               return true;
            } else {
               return false;
            }
         });
         float var98 = 27.5F * var6;
         float var101 = 8.0F * var6 + 1.0F;
         float var17 = 6.0F * var6;
         float var18 = 10.0F * var6;
         float var19 = 9.5F * var6;
         float var20 = 14.0F * var6;
         float var21 = 9.0F * var6;
         float var10000 = 10.0F * var6;
         String var23 = this.nickBuffer.isEmpty() ? (RecoveredUuClass.isRussian() ? "Введите ник..." : "Enter nickname...") : this.nickBuffer;
         float var24 = 176.0F * var6;
         float var25 = var98;
         float var26 = 6.0F * var6;
         float var27 = var24 + 2.0F * (var26 + var25);
         float var28 = (this.width - var27) * 0.5F;
         int var29 = Math.max(1, Math.min(7, Math.min(var8.size(), (int)((this.height - 4.0F * var98 - 28.0F * var6) / (var98 + var17)))));
         float var30 = var29 * var98 + (var29 - 1) * var17;
         if (this.altViewportHeight < 0.0F) {
            this.altViewportHeight = var30;
         } else {
            this.altViewportHeight = this.altEase(this.altViewportHeight, var30, 13.0F);
         }

         var30 = this.altViewportHeight;
         float var31 = var98 * 2.0F + 12.0F * var6 + var17 + var30;
         float var32 = (this.height - var31) * 0.5F + 10.0F * var6;
         float var33 = (1.0F - Math.min(var4, 1.0F)) * 26.0F * var6;
         if (var4 > 1.0F) {
            var33 -= (var4 - 1.0F) * 14.0F * var6;
         }

         int var34 = this.altView && var3 > 0.55F ? 1 : 0;
         float var35 = 1.0F - (float)Math.pow(4.0E-4F, this.frameDelta);
         float var36 = var32;
         float var37 = var36 + var33;
         int var38 = var34 != 0 && contains(var1, var2, var28, var37, var24, var98) ? 1 : 0;
         this.nickHover = this.altEase(this.nickHover, var38 != 0 ? 1.0F : 0.0F, 13.0F);
         this.altNickFocus = this.altEase(this.altNickFocus, this.nickFocused ? 1.0F : 0.0F, 14.0F);
         int var39 = withAlpha(mixColor(mixColor(234881023, 654311423, this.nickHover), var7, this.altNickFocus * 0.75F), var5);
         float var40 = Math.max(0.5F, 0.6F * var6);
         RecoveredMfClass.rect(var28, var37, var24, var98)
            .color(withAlpha(mixColor(184549375, 452984831, Math.max(this.nickHover, this.altNickFocus)), var5))
            .radius(var101)
            .border(var40, var39)
            .blur(12.0F * var6, var5)
            .hudGlow(false)
            .draw();
         float var41 = var37 + (var98 - var19) * 0.5F - 0.5F * var6;
         int var42 = withAlpha(mixColor(-1275068417, -1, this.nickBuffer.isEmpty() ? this.altNickFocus : 1.0F), var5);
         RecoveredMfClass.text(var28 + var18, var41, var19, this.nickBuffer.isEmpty() && this.nickFocused ? "" : var23)
            .font(RecoveredMzClass.expensiveMedium())
            .color(var42)
            .draw();
         if (this.nickFocused) {
            float var43 = var28 + var18 + RecoveredMzClass.expensiveMedium().getWidth(this.nickBuffer, var19) + 2.0F * var6;
            float var44 = 0.55F + 0.45F * (float)Math.cos(System.nanoTime() / 1.7E8);
            RecoveredMfClass.rect(var43, var37 + (var98 - var19) * 0.5F, Math.max(0.6F, var6), var19)
               .color(withAlpha(var7, var5 * this.altNickFocus * var44))
               .hudGlow(false)
               .draw();
         }

         float var103 = var28 + var24 + var26;
         int var104 = var34 != 0 && contains(var1, var2, var103, var37, var25, var98) ? 1 : 0;
         this.addButtonHover = this.addButtonHover + ((var104 != 0 ? 1.0F : 0.0F) - this.addButtonHover) * var35;
         float var45 = clamp(this.addButtonHover + this.altPress(this.altAddPressedAt), 0.0F, 1.0F);
         RecoveredMfClass.rect(var103, var37, var25, var98)
            .color(withAlpha(mixColor(184549375, 452984831, var45), var5))
            .radius(var101)
            .border(var40, withAlpha(mixColor(234881023, 654311423, var45), var5))
            .blur(12.0F * var6, var5)
            .hudGlow(false)
            .draw();
         float var46 = (12.0F + var45 * 0.7F - this.altPress(this.altAddPressedAt) * 2.0F) * var6;
         float var47 = RecoveredMzClass.expensiveMedium().getWidth("+", var46);
         RecoveredMfClass.text(var103 + (var25 - var47) * 0.5F, var37 + (var98 - var46) * 0.5F - 1.0F * var6 - 0.6F, var46, "+")
            .font(RecoveredMzClass.expensiveMedium())
            .color(withAlpha(-1711276033, var5))
            .draw();
         if (var34 != 0) {
            this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.ALT_INPUT, null, var28, var37, var24, var98));
            this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.ALT_ADD, null, var103, var37, var25, var98));
         }

         float var48 = var103 + var25 + var26;
         float var49 = var37;
         int var50 = var34 != 0 && contains(var1, var2, var48, var49, var25, var98) ? 1 : 0;
         this.randomNameHover = this.randomNameHover + ((var50 != 0 ? 1.0F : 0.0F) - this.randomNameHover) * var35;
         float var51 = this.altPress(this.altRandomPressedAt);
         float var52 = clamp(this.randomNameHover + var51, 0.0F, 1.0F);
         RecoveredMfClass.rect(var48, var49, var25, var98)
            .color(withAlpha(mixColor(184549375, 452984831, var52), var5))
            .radius(var101)
            .border(var40, withAlpha(mixColor(234881023, 654311423, var52), var5))
            .blur(12.0F * var6, var5)
            .hudGlow(false)
            .draw();
         float var53 = (12.0F + var52 * 0.8F - var51 * 3.0F) * var6;
         float var54 = var48 + (var25 - var53) * 0.5F;
         float var55 = var49 + (var98 - var53) * 0.5F;
         int var56 = withAlpha(mixColor(-1073741825, var7, var52), var5);
         RecoveredMfClass.rect(var54, var55, var53, var53).color(0).radius(3.0F * var6).border(Math.max(0.65F, var6), var56).hudGlow(false).draw();
         float var57 = 1.8F * var6;

         for (int var58 = 0; var58 < 5; var58++) {
            float var59 = var58 == 4 ? 0.5F : (var58 % 2 == 0 ? 0.26F : 0.74F);
            float var60 = var58 == 4 ? 0.5F : (var58 < 2 ? 0.26F : 0.74F);
            RecoveredMfClass.rect(var54 + var53 * var59 - var57 * 0.5F, var55 + var53 * var60 - var57 * 0.5F, var57, var57)
               .color(var56)
               .radius(var57 * 0.5F)
               .hudGlow(false)
               .draw();
         }

         if (var34 != 0) {
            this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.ALT_RANDOM, null, var48, var49, var25, var98));
         }

         float var105 = var36 + var98 + 12.0F * var6;
         float var106 = var30;
         float var107 = 0.0F;
         float var61 = 0.0F;

         for (MainMenuScreen.AltRowMotion var63 : this.altRows) {
            if (!(var63.amount <= 0.0F)) {
               var107 += (var98 + var17) * var63.amount;
               var61 = var17 * var63.amount;
            }
         }

         this.altMaxScroll = Math.max(0.0F, var107 - var61 - var106);
         float var108 = Math.max(0.0F, var10.size() * (var98 + var17) - var17 - var29 * var98 - (var29 - 1) * var17);
         if (this.revealAlt != null) {
            int var109 = var10.indexOf(this.revealAlt);
            if (var109 >= 0) {
               this.altScrollTarget = clamp((var109 + 1) * (var98 + var17) - var17 - (var29 * var98 + (var29 - 1) * var17), 0.0F, var108);
            }

            this.revealAlt = null;
         }

         this.altScrollTarget = clamp(this.altScrollTarget, 0.0F, Math.max(var108, this.altMaxScroll));
         this.altScroll = clamp(this.altEase(this.altScroll, Math.min(this.altScrollTarget, this.altMaxScroll), 10.0F), 0.0F, this.altMaxScroll);
         float var110 = var27;
         RecoveredMfClass.pushScissor(var28 - 4.0F * var6, var105 + var33 - 2.0F * var6, var110 + 8.0F * var6, var106 + 4.0F * var6);

         try {
            float var64 = 0.0F;

            for (MainMenuScreen.AltRowMotion var66 : this.altRows) {
               if (!(var66.amount <= 0.001F)) {
                  String var67 = var66.name;
                  float var68 = var27;
                  float var69 = var105 + var64 - this.altScroll + var33;
                  float var70 = var98 * var66.amount;
                  var64 += (var98 + var17) * var66.amount;
                  float var71 = var5 * smooth(var66.amount);
                  if (!(var69 + var70 <= var105 + var33) && !(var69 >= var105 + var33 + var106)) {
                     int var72 = var34 != 0
                           && var66.visible
                           && var2 >= var105 + var33
                           && var2 <= var105 + var33 + var106
                           && contains(var1, var2, var28, var69, var68, var70)
                        ? 1
                        : 0;
                     String var73 = var67.toLowerCase(Locale.ROOT);
                     float var74 = this.altHover.getOrDefault(var73, 0.0F);
                     float var75 = Math.max(Math.max(var66.selected, var66.highlight), var72 != 0 ? 1.0F : 0.0F);
                     var74 = this.altEase(var74, var75, 14.0F);
                     this.altHover.put(var73, var74);
                     float var76 = clamp(var74, 0.0F, 1.0F);
                     int var77 = withAlpha(mixColor(184549375, 452984831, var76), var71);
                     int var78 = withAlpha(mixColor(mixColor(234881023, 872415231, var76), var7, Math.max(var66.highlight, var66.selected * 0.45F)), var71);
                     int var79 = withAlpha(mixColor(-1275068417, -1, var76), var71);
                     float var80 = var28 + var68 - var18 - var21;
                     int var81 = var72 != 0 && contains(var1, var2, var80 - 4.0F * var6, var69, var21 + 8.0F * var6, var70) ? 1 : 0;
                     var66.deleteHover = this.altEase(var66.deleteHover, var81 != 0 ? 1.0F : 0.0F, 16.0F);
                     RecoveredMfClass.pushScissor(var28, var69, var68, var70);

                     try {
                        RecoveredMfClass.rect(var28, var69, var68, var98)
                           .color(var77)
                           .radius(var101)
                           .border(var40, var78)
                           .blur(12.0F * var6, var71)
                           .hudGlow(false)
                           .draw();
                        float var82 = 26.0F * var6;
                        RecoveredMfClass.rect(var28 + 0.7F * var6, var69 + 0.7F * var6, var82 - 0.7F * var6, var98 - 1.4F * var6)
                           .color(withAlpha(117440511, var71))
                           .radius(Math.max(0.0F, var101 - 1.0F))
                           .hudGlow(false)
                           .draw();
                        float var83 = var28 + 26.0F * var6 + 7.0F * var6;
                        float var84 = var69 + (var98 - var19) * 0.5F - 0.5F * var6;
                        RecoveredMfClass.text(var83, var84, var19, var67).font(RecoveredMzClass.expensiveMedium()).color(var79).draw();
                        if (RecoveredRuClass.INSTANCE.isMicrosoft(var67)) {
                           float var85 = RecoveredMzClass.expensiveMedium().getWidth(var67, var19);
                           RecoveredMfClass.text(var83 + var85 + 5.0F * var6, var84, var19 * 0.85F, "Microsoft")
                              .font(RecoveredMzClass.expensiveMedium())
                              .color(withAlpha(1728053247, var71))
                              .draw();
                        }

                        float var122 = var28 + (26.0F * var6 - var20) * 0.5F;
                        float var86 = var69 + (var98 - var20) * 0.5F;
                        float var87 = var69 + (var98 - var21) * 0.5F - 2.8F * var6 - 2.5F * var6;
                        RecoveredMfClass.text(var80, var87, var21, "m")
                           .font(RecoveredMzClass.clickGuiIcons())
                           .color(withAlpha(mixColor(mixColor(-1275068417, -1, var76), -50373, var66.deleteHover), var71))
                           .draw();
                        RecoveredPiClass.draw(var122, var86, var20, RecoveredRvClass.skin(var67), var20 * 0.22F, withAlpha(-1, var71));
                     } finally {
                        RecoveredMfClass.popScissor();
                     }

                     if (var34 != 0 && var66.visible && var66.amount > 0.15F) {
                        float var119 = var21 + 8.0F * var6;
                        float var120 = Math.max(var69, var105 + var33);
                        float var121 = Math.min(var69 + var70, var105 + var33 + var106) - var120;
                        if (var121 > 0.0F) {
                           this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.ALT_ACCOUNT, var67, var28, var120, var68, var121));
                           this.regions
                              .add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.ALT_DELETE, var67, var80 - 4.0F * var6, var120, var119, var121));
                        }
                     }
                  }
               }
            }
         } finally {
            RecoveredMfClass.popScissor();
         }

         this.altEmptyFade = this.altEase(this.altEmptyFade, var10.isEmpty() && var107 < var98 * 0.3F ? 1.0F : 0.0F, 12.0F);
         if (this.altEmptyFade > 0.001F) {
            String var111 = RecoveredUuClass.isRussian() ? "Нет аккаунтов" : "No accounts";
            float var113 = RecoveredMzClass.expensiveMedium().getWidth(var111, var19);
            RecoveredMfClass.text(var28 + (var27 - var113) * 0.5F, var105 + var33 + (var106 - var19) * 0.5F, var19, var111)
               .font(RecoveredMzClass.expensiveMedium())
               .color(withAlpha(-1275068417, var5 * this.altEmptyFade))
               .draw();
         }

         float var112 = var105 + var33 + var106 + var17;
         this.altSearchHover = this.altEase(this.altSearchHover, var34 != 0 && contains(var1, var2, var28, var112, var27, var98) ? 1.0F : 0.0F, 13.0F);
         this.altSearchFocus = this.altEase(this.altSearchFocus, this.altSearchFocused ? 1.0F : 0.0F, 14.0F);
         RecoveredMfClass.rect(var28, var112, var27, var98)
            .color(withAlpha(mixColor(184549375, 452984831, Math.max(this.altSearchHover, this.altSearchFocus)), var5))
            .radius(var101)
            .border(var40, withAlpha(mixColor(mixColor(234881023, 654311423, this.altSearchHover), var7, this.altSearchFocus * 0.75F), var5))
            .blur(12.0F * var6, var5)
            .hudGlow(false)
            .draw();
         float var114 = 10.0F * var6;
         RecoveredMfClass.text(var28 + var18, var112 + (var98 - var114) * 0.5F - 7.0F * var6, var114, "b")
            .font(RecoveredMzClass.clickGuiIcons())
            .color(withAlpha(mixColor(-1275068417, var7, this.altSearchFocus), var5))
            .draw();
         String var115 = this.altSearch.isEmpty() && !this.altSearchFocused
            ? (RecoveredUuClass.isRussian() ? "Поиск аккаунтов..." : "Search accounts...")
            : this.altSearch;
         RecoveredMfClass.text(var28 + var18 + 16.0F * var6, var112 + (var98 - var19) * 0.5F - 0.5F * var6, var19, var115)
            .font(RecoveredMzClass.expensiveMedium())
            .color(withAlpha(this.altSearch.isEmpty() ? -1275068417 : -1, var5))
            .draw();
         if (this.altSearchFocused) {
            float var116 = var28 + var18 + 16.0F * var6 + RecoveredMzClass.expensiveMedium().getWidth(this.altSearch, var19) + 2.0F * var6;
            float var117 = 0.55F + 0.45F * (float)Math.cos(System.nanoTime() / 1.7E8);
            RecoveredMfClass.rect(var116, var112 + (var98 - var19) * 0.5F, Math.max(0.6F, var6), var19)
               .color(withAlpha(var7, var5 * this.altSearchFocus * var117))
               .hudGlow(false)
               .draw();
         }

         if (var34 != 0) {
            this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.ALT_SEARCH, null, var28, var112, var27, var98));
         }
      }
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      return var1.button() == 0 && this.changelog.release() ? true : super.mouseReleased(var1);
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   private static int mixColor(int var0, int var1, float var2) {
      var2 = clamp(var2, 0.0F, 1.0F);
      int var3 = Math.round((var0 >>> 24 & 0xFF) + ((var1 >>> 24 & 0xFF) - (var0 >>> 24 & 0xFF)) * var2);
      int var4 = Math.round((var0 >>> 16 & 0xFF) + ((var1 >>> 16 & 0xFF) - (var0 >>> 16 & 0xFF)) * var2);
      int var5 = Math.round((var0 >>> 8 & 0xFF) + ((var1 >>> 8 & 0xFF) - (var0 >>> 8 & 0xFF)) * var2);
      int var6 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   private static float smooth(float var0) {
      float var1 = clamp(var0, 0.0F, 1.0F);
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   private void renderLanguagePrompt(float var1, float var2) {
      long var3 = 4000L;
      long var5 = var3 * LANGUAGE_PROMPTS.length;
      long var7 = var5 <= 0L ? 0L : elapsedMs(this.openedAt) % var5;
      int var9 = (int)Math.min(LANGUAGE_PROMPTS.length - 1, var7 / var3);
      long var22;
      if ((var22 = var3 - 0L) == 0L) {
         int var10000 = 0;
      } else {
         int var10000 = var22 < 0L ? -1 : 1;
      }

      long var10 = var7 % var3;
      float var12;
      if (var10 < 1650L) {
         var12 = smooth(clamp((float)var10 / 1650.0F, 0.0F, 1.0F));
      } else if (var10 < 2350L) {
         var12 = 1.0F;
      } else {
         var12 = 1.0F - smooth(clamp((float)(var10 - 1650L - 700L) / 1650.0F, 0.0F, 1.0F));
      }

      if (!(var12 <= 0.001F)) {
         float var13 = 318.0F * var2;
         float var14 = 106.0F * var2;
         float var15 = (this.width - var13) * 0.5F;
         RecoveredMfClass.pushScissor(var15, var1, var13 * var12, var14);

         try {
            RecoveredMfClass.texture(var15, var1, var13, var14, LANGUAGE_PROMPTS[var9]).color(withAlpha(-1, Math.min(1.0F, var12 * 4.0F))).draw();
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   public void removed() {
      this.changelog.release();
      super.removed();
   }

   private void selectLanguage(boolean var1) {
      if (RecoveredUuClass.selectAndSave(var1)) {
         this.regions.clear();
         long var2 = System.nanoTime();
         this.openedAt = var2;
         this.quoteAt = var2;
      }
   }

   private static boolean contains(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 <= var4 + var6 && var2 <= var5 + var7;
   }

   private void renderSocialIcon(int var1, String var2, MainMenuScreen.Action var3, float var4, float var5, float var6, float var7, int var8, int var9) {
      float var10 = 28.0F * var6;
      int var11 = var7 > 0.7F && !this.changelog.isOpen() && !this.altView ? 1 : 0;
      int var12 = var11 != 0 && contains(var8, var9, var4 - var10 / 2.0F, var5 - var10 / 2.0F, var10, var10) ? 1 : 0;
      float var13 = 1.0F - (float)Math.pow(4.0E-4F, this.frameDelta);
      this.socialHover[var1] = this.socialHover[var1] + ((var12 != 0 ? 1.0F : 0.0F) - this.socialHover[var1]) * var13;
      float var14 = clamp(this.socialHover[var1], 0.0F, 1.0F);
      float var15 = 20.0F * var6 * (1.0F + 0.1F * var14);
      RecoveredNeClass var16 = RecoveredMzClass.socialIcons();
      RecoveredMfClass.text(var16.inkCenteredX(var2, var15, var4), var16.inkCenteredY(var2, var15, var5), var15, var2)
         .font(var16)
         .color(withAlpha(mixColor(-1275068417, -1, var14), var7))
         .draw();
      if (var11 != 0) {
         this.regions.add(new MainMenuScreen.MenuRegion(var3, null, var4 - var10 / 2.0F, var5 - var10 / 2.0F, var10, var10));
      }
   }

   private void drawQuoteLineRight(float var1, float var2, float var3, MainMenuScreen.QuoteLine var4, int var5, int var6) {
      if (var6 > 0) {
         float var7 = measureVisible(var4, var3, var6);
         float var8 = var1 - var7;
         int var9 = var6;

         for (MainMenuScreen.QuotePart var13 : var4.parts) {
            if (var9 <= 0) {
               break;
            }

            String var14 = var13.text.substring(0, Math.min(var9, var13.text.length()));
            if (!var14.isEmpty()) {
               int var15 = var13.accent ? var5 : -419430401;
               RecoveredMfClass.text(var8, var2, var3, var14).font(RecoveredMzClass.expensiveMedium()).color(var15).draw();
               var8 += RecoveredMzClass.expensiveMedium().getWidth(var14, var3);
            }

            var9 -= var13.text.length();
         }
      }
   }

   private void revealNewAlt(String var1) {
      this.altSearch = "";
      this.revealAlt = var1;
      this.highlightedAlt = var1;
      this.highlightUntil = System.nanoTime() + 2500000000L;
   }

   private void renderMenuLogo() {
      float var1 = this.uiScale();
      float var2 = clamp(1.0F - this.altBlend() * 1.15F, 0.0F, 1.0F);
      long var3 = elapsedMs(this.openedAt);
      float var5 = spring(this.enterProgress(var3, -2));
      float var6 = spring(this.enterProgress(var3, -1));
      float var7 = clamp(var5 * 1.15F, 0.0F, 1.0F) * var2;
      float var8 = clamp(var6 * 1.15F, 0.0F, 1.0F) * var2;
      float var9 = (1.0F - Math.min(var5, 1.0F)) * 22.0F * var1;
      float var10 = (1.0F - Math.min(var6, 1.0F)) * 22.0F * var1;
      if (var5 > 1.0F) {
         var9 -= (var5 - 1.0F) * 14.0F * var1;
      }

      if (var6 > 1.0F) {
         var10 -= (var6 - 1.0F) * 14.0F * var1;
      }

      if (!(var7 <= 0.01F) || !(var8 <= 0.01F)) {
         float var11 = 27.5F * var1;
         float var12 = 6.0F * var1;
         float var13 = 4.0F * var11 + 3.0F * var12 + 6.0F * var1 + 17.5F * var1;
         float var14 = (this.height - var13) * 0.5F + 80.0F * var1;
         float var15 = this.width * 0.5F;
         String var16 = "a";
         float var17 = 31.0F * var1;
         float var18 = RecoveredMzClass.skycoreNew().getWidth(var16, var17);
         RecoveredNeClass var19 = RecoveredMzClass.expensiveMedium();
         float var20 = 19.5F * var1;
         String var21 = RecoveredUuClass.isRussian() ? "Больше, чем" : "More than";
         String var22 = RecoveredUuClass.isRussian() ? "просто " : "just a ";
         String var23 = RecoveredUuClass.isRussian() ? "чит" : "cheat";
         float var24 = var19.getWidth(var21, var20);
         float var25 = var19.getWidth(var22, var20);
         float var26 = var19.getWidth(var23, var20);
         Math.max(var24, var25 + var26);
         RecoveredMfClass.text(var15 - var18 * 0.5F, var14 - 113.0F * var1 + var9, var17, var16)
            .font(RecoveredMzClass.skycoreNew())
            .color(withAlpha(-10176513, var7))
            .draw();
         RecoveredNeClass var28 = var19;
         float var29 = var14 - 60.0F * var1 + var10;
         RecoveredMfClass.text(var15 - var24 * 0.5F, var29, var20, var21).font(var28).color(withAlpha(-1, var8)).draw();
         float var30 = var15 - (var25 + var26) * 0.5F;
         RecoveredMfClass.text(var30, var29 + 21.0F * var1, var20, var22).font(var28).color(withAlpha(-1, var8)).draw();
         RecoveredMfClass.text(var30 + var25, var29 + 21.0F * var1, var20, var23).font(var28).color(withAlpha(-10176513, var8)).draw();
      }
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      return var1.button() == 0 && this.changelog.drag(var1.y()) ? true : super.mouseDragged(var1, var2, var4);
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   private void renderLegalNotice(int var1, int var2) {
      if (RecoveredUuClass.hasSavedSelection()) {
         String var3 = RecoveredUuClass.isRussian() ? "SkyCore не имеет отношения к Mojang" : "SkyCore is not affiliated with Mojang";
         String var4 = RecoveredUuClass.isRussian() ? "Все права защищены" : "All rights reserved";
         float var5 = this.uiScale();
         float var6 = clamp(this.altBlend() * 1.15F, 0.0F, 1.0F);
         if (var6 > 0.01F) {
            float var7 = this.panelSpring();
            float var8 = (1.0F - Math.min(var7, 1.0F)) * 20.0F * var5;
            if (var7 > 1.0F) {
               var8 -= (var7 - 1.0F) * 10.0F * var5;
            }

            float var9 = 106.0F * var5 - 12.0F;
            float var10 = 27.5F * var5;
            float var11 = (this.width - var9) * 0.5F;
            float var12 = this.height - 80.0F * var5 + var8;
            int var13 = this.altBlend() > 0.55F ? 1 : 0;
            int var14 = var13 != 0 && contains(var1, var2, var11, var12, var9, var10) ? 1 : 0;
            float var15 = 1.0F - (float)Math.pow(4.0E-4F, this.frameDelta);
            this.microsoftHover = this.microsoftHover + ((var14 != 0 ? 1.0F : 0.0F) - this.microsoftHover) * var15;
            float var16 = clamp(this.microsoftHover, 0.0F, 1.0F);
            RecoveredMfClass.rect(var11, var12, var9, var10)
               .color(withAlpha(mixColor(-1, -1842205, var16), var6))
               .radius(8.0F * var5 + 1.0F)
               .border(Math.max(0.5F, 0.6F * var5), withAlpha(872415231, var6))
               .draw();
            float var17 = 15.0F * var5;
            float var18 = var11 + 10.0F * var5 - 2.2F;
            RecoveredMfClass.texture(var18, var12 + (var10 - var17) * 0.5F, var17, var17, MICROSOFT_ICON).radius(4.0F * var5).color(withAlpha(-1, var6)).draw();
            String var19 = "Microsoft";
            float var20 = 11.0F * var5;
            float var21 = RecoveredMzClass.expensiveMedium().getWidth(var19, var20);
            RecoveredMfClass.text(var11 + (var9 - var21) * 0.5F + 8.0F * var5, var12 + (var10 - var20) * 0.5F - 1.0F * var5, var20, var19)
               .font(RecoveredMzClass.expensiveMedium())
               .color(withAlpha(-15658735, var6))
               .draw();
            if (var13 != 0) {
               this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.MICROSOFT_LOGIN, null, var11, var12, var9, var10));
            }

            if (!this.microsoftStatus.isEmpty()) {
               float var22 = 8.5F * var5;
               float var23 = RecoveredMzClass.expensiveMedium().getWidth(this.microsoftStatus, var22);
               float var24 = (this.width - var23) * 0.5F;
               float var25 = var12 - 20.0F * var5;
               RecoveredMfClass.rect(var24 - 4.0F * var5, var25 - 4.0F * var5, var23 + 8.0F * var5, 15.0F * var5)
                  .color(withAlpha(-937945064, var6))
                  .radius(6.0F * var5)
                  .draw();
               RecoveredMfClass.text(var24, var25 - 1.0F, var22, this.microsoftStatus)
                  .font(RecoveredMzClass.expensiveMedium())
                  .color(withAlpha(-1, var6))
                  .draw();
            }
         }

         float var26 = 8.5F * var5;
         float var27 = 4.0F * var5;
         float var28 = clamp(1.0F - this.altBlend() * 1.15F, 0.0F, 1.0F);
         float var29 = this.height - (17.0F + 25.0F * var28) * var5;
         float var30 = var29 - var26 - var27;
         RecoveredNeClass var31 = RecoveredMzClass.expensiveMedium();
         int var32 = -1929379841;
         RecoveredMfClass.text(this.width * 0.5F, var30, var26, var3).font(var31).align(RecoveredNhClass.CENTER).color(var32).draw();
         RecoveredMfClass.text(this.width * 0.5F, var29, var26, var4).font(var31).align(RecoveredNhClass.CENTER).color(var32).draw();
         if (var28 > 0.01F) {
            float var33 = this.height - 16.0F * var5;
            this.renderSocialIcon(0, "O", MainMenuScreen.Action.DISCORD, this.width * 0.5F - 16.0F * var5, var33, var5, var28, var1, var2);
            this.renderSocialIcon(1, "N", MainMenuScreen.Action.TELEGRAM, this.width * 0.5F + 16.0F * var5, var33, var5, var28, var1, var2);
         }
      }
   }

   private void removeAlt(String var1) {
      if (RecoveredRuClass.INSTANCE.remove(var1) && var1 != null && var1.equals(this.revealAlt)) {
         this.revealAlt = null;
      }
   }

   private static int typedChars(long var0, long var2) {
      return var0 < var2 ? 0 : (int)((var0 - var2) / 26L) + 1;
   }

   private float panelSpring() {
      if (this.altAnimAt == 0L) {
         return this.altView ? 1.0F : 0.0F;
      }

      float var1 = this.transitionSpring();
      return this.altAnimToAlt ? var1 : 1.0F - Math.min(var1, 1.0F);
   }

   private float panelAmount() {
      if (this.altAnimAt == 0L) {
         return this.altView ? 1.0F : 0.0F;
      }

      float var1 = Math.min(this.transitionSpring(), 1.0F);
      return this.altAnimToAlt ? var1 : 1.0F - var1;
   }

   private void setAltSearch(String var1) {
      if (!this.altSearch.equals(var1)) {
         this.altSearch = var1;
         this.altScrollTarget = 0.0F;
         this.revealAlt = null;
      }
   }

   private static long elapsedMs(long var0) {
      return (System.nanoTime() - var0) / 1000000L;
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      this.updateClock();
      this.atmosphere.update(System.nanoTime());
      RecoveredRuClass.INSTANCE.ensureSession();
      RecoveredMhClass.enter2D(var1, this.minecraft.getDeltaTracker());
      RecoveredMfClass.beginFrame();

      try {
         this.regions.clear();
         if (this.openedAt == 0L) {
            long var5 = System.nanoTime();
            this.openedAt = var5;
            this.quoteAt = var5;
         }

         float var13 = this.altBlend();
         this.renderBackgrounds();
         this.renderSnow();
         this.renderMenu(var2, var3, var13);
         this.renderAltManager(var2, var3, var13);
         this.renderMenuLogo();
         this.renderLegalNotice(var2, var3);
         if (RecoveredUuClass.hasSavedSelection() && !this.altView && var13 < 0.05F) {
            this.changelog.draw(this.width, this.height, var2, var3, this.uiScale(), this.frameDelta);
         }

         if (!RecoveredUuClass.hasSavedSelection()) {
            this.renderLanguageSelection(var2, var3);
         }

         RecoveredMfClass.flush();
      } finally {
         RecoveredMhClass.exit2D();
      }
   }

   private static int withAlpha(int var0, float var1) {
      int var2 = Math.round((var0 >>> 24 & 0xFF) * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var2 << 24;
   }

   private void renderMenu(int var1, int var2, float var3) {
      float var4 = this.uiScale();
      int var10000 = SkycoreClient.themes().accent() | 0xFF000000;
      float var6 = this.panelSpring();
      float var7 = clamp(1.0F - var3 * 1.15F, 0.0F, 1.0F);
      if (!(var7 <= 0.01F)) {
         MainMenuScreen.MenuEntry[] var8 = new MainMenuScreen.MenuEntry[]{
            new MainMenuScreen.MenuEntry("Singleplayer", "e", MainMenuScreen.Action.SINGLEPLAYER),
            new MainMenuScreen.MenuEntry("Multiplayer", "g", MainMenuScreen.Action.MULTIPLAYER),
            new MainMenuScreen.MenuEntry("AltManager", "h", MainMenuScreen.Action.ALT_MANAGER),
            new MainMenuScreen.MenuEntry("Settings", "i", MainMenuScreen.Action.SETTINGS)
         };
         RecoveredNeClass var9 = RecoveredMzClass.expensiveMedium();
         float var10 = 27.5F * var4;
         float var11 = 8.0F * var4 + 1.0F;
         float var12 = 6.0F * var4;
         float var13 = 10.0F * var4;
         float var14 = 9.0F * var4;
         float var15 = 9.5F * var4;
         float var16 = 9.5F * var4;
         float var17 = 9.0F * var4;
         float var18 = 6.0F * var4;
         float var19 = var9.getWidth("Exit", var16);
         float var20 = var17 + 6.0F * var4 + var19;
         float var21 = Math.max(var16, var17) + 8.0F * var4;
         float var22 = var8.length * var10 + (var8.length - 1) * var12 + var18 + var21;
         float var23 = (this.height - var22) * 0.5F + 80.0F * var4;
         long var24 = elapsedMs(this.openedAt);
         float var26 = Math.min(var6, 1.0F) * 28.0F * var4;
         if (var6 > 1.0F) {
            var26 += (var6 - 1.0F) * 16.0F * var4;
         }

         for (int var27 = 0; var27 < var8.length; var27++) {
            MainMenuScreen.MenuEntry var28 = var8[var27];
            float var29 = var9.getWidth(var28.label, var15);
            float var30 = 26.0F * var4;
            float var31 = var30 + 7.0F * var4 + var29 + var13;
            float var32 = (this.width - var31) * 0.5F;
            float var33 = spring(this.enterProgress(var24, var27));
            float var34 = (1.0F - Math.min(var33, 1.0F)) * 22.0F * var4;
            if (var33 > 1.0F) {
               var34 -= (var33 - 1.0F) * 14.0F * var4;
            }

            float var35 = clamp(var33 * 1.15F, 0.0F, 1.0F) * var7;
            float var36 = var23 + var34 + var26;
            int var37 = var7 > 0.7F && var3 < 0.2F ? 1 : 0;
            int var38 = var37 != 0 && var35 > 0.55F && contains(var1, var2, var32, var36, var31, var10) ? 1 : 0;
            float var39 = var38 != 0 ? 1.0F : 0.0F;
            float var40 = 1.0F - (float)Math.pow(4.0E-4F, this.frameDelta);
            this.hover[var27] = this.hover[var27] + (var39 - this.hover[var27]) * var40;
            float var41 = clamp(this.hover[var27], 0.0F, 1.0F);
            if (var35 > 0.01F) {
               boolean var42 = HudPanelStyle.transparent();
               int var43 = withAlpha(mixColor(184549375, 452984831, var41), var35);
               int var44 = withAlpha(mixColor(-1275068417, -1, var41), var35);
               RecoveredMfClass.RectBuilder var45 = RecoveredMfClass.rect(var32, var36, var31 + (var42 ? 2.0F : 0.0F), var10)
                  .color(var43)
                  .radius(var11)
                  .border(Math.max(0.5F, 0.6F * var4), withAlpha(234881023, var35))
                  .hudGlow(false);
               if (var42) {
                  var45.blur(HudPanelStyle.blurRadius(var4), var35);
               }

               var45.draw();
               RecoveredMfClass.rect(var32 + 0.7F * var4, var36 + 0.7F * var4, var30 - 0.7F * var4, var10 - 1.4F * var4)
                  .color(withAlpha(117440511, var35))
                  .radius(Math.max(0.0F, var11 - 1.0F))
                  .hudGlow(false)
                  .draw();
               float var46 = var36 + (var10 - var15) * 0.5F - 0.5F * var4;
               RecoveredMfClass.text(var32 + var30 + 7.0F * var4, var46, var15, var28.label).font(var9).color(var44).draw();
               float var47 = var32 + (var30 - var14) * 0.5F;
               float var48 = var36 + var10 * 0.5F - var14 * 0.5F - 6.3F * var4;
               RecoveredMfClass.text(var47, var48, var14, var28.icon).font(RecoveredMzClass.clickGuiIcons()).color(var44).draw();
            }

            if (var37 != 0) {
               this.regions.add(new MainMenuScreen.MenuRegion(var28.action, null, var32, var36, var31, var10));
            }

            var23 += var10 + var12;
         }

         float var49 = spring(this.enterProgress(var24, var8.length));
         float var50 = clamp(var49 * 1.15F, 0.0F, 1.0F) * var7;
         float var51 = (1.0F - Math.min(var49, 1.0F)) * 16.0F * var4;
         if (var49 > 1.0F) {
            var51 -= (var49 - 1.0F) * 10.0F * var4;
         }

         float var52 = (this.width - var20) * 0.5F;
         float var53 = var23 + var18 + 2.0F;
         float var54 = var53 + var51 + var26;
         int var55 = var7 > 0.7F && var50 > 0.55F && contains(var1, var2, var52, var54, var20, var21) ? 1 : 0;
         float var56 = var55 != 0 ? 1.0F : 0.0F;
         float var57 = 1.0F - (float)Math.pow(4.0E-4F, this.frameDelta);
         this.hover[4] = this.hover[4] + (var56 - this.hover[4]) * var57;
         float var58 = clamp(this.hover[4], 0.0F, 1.0F);
         if (var50 > 0.01F) {
            int var59 = withAlpha(mixColor(-1711276033, -50373, var58), var50 * 0.95F);
            float var60 = var54 + (var21 - var17) * 0.5F - 2.6F * var4 - 2.0F;
            float var61 = var54 + (var21 - var16) * 0.5F - 0.4F * var4;
            RecoveredMfClass.text(var52, var60, var17, "m").font(RecoveredMzClass.clickGuiIcons()).color(var59).draw();
            RecoveredMfClass.text(var52 + var17 + 6.0F * var4 - 1.0F, var61, var16, "Exit").font(var9).color(var59).draw();
         }

         if (var7 > 0.7F) {
            this.regions.add(new MainMenuScreen.MenuRegion(MainMenuScreen.Action.EXIT, null, var52, var54, var20, var21));
         }
      }
   }

   private void renderLanguageSelection(int var1, int var2) {
      this.regions.clear();
      RecoveredMfClass.rect(0.0F, 0.0F, this.width, this.height).color(-1476395008).blur(34.0F, 1.0F).hudGlow(false).draw();
      float var3 = Math.max(0.55F, this.uiScale());
      float var4 = 190.0F * var3;
      float var5 = 120.0F * var3;
      float var6 = 42.0F * var3;
      float var7 = var4 * 2.0F + var6;
      float var8 = (this.width - var7) * 0.5F;
      float var9 = (this.height - var5) * 0.5F;
      this.renderLanguageFlag(0, MainMenuScreen.Action.LANGUAGE_RUSSIAN, RUSSIAN_FLAG, var8, var9, var4, var5, 150.0F * var3, 100.0F * var3, var1, var2);
      this.renderLanguageFlag(
         1, MainMenuScreen.Action.LANGUAGE_ENGLISH, ENGLISH_FLAG, var8 + var4 + var6, var9, var4, var5, 180.0F * var3, 90.0F * var3, var1, var2
      );
      this.renderLanguagePrompt(var9 + var5 + 18.0F * var3, var3);
   }

   private float altPress(long var1) {
      if (var1 == 0L) {
         return 0.0F;
      }

      float var3 = clamp((float)elapsedMs(var1) / 230.0F, 0.0F, 1.0F);
      return (float)Math.sin(var3 * Math.PI) * (1.0F - var3);
   }

   private void renderLanguageFlag(
      int var1, MainMenuScreen.Action var2, Identifier var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10, int var11
   ) {
      boolean var12 = contains(var10, var11, var4, var5, var6, var7);
      float var13 = 1.0F - (float)Math.pow(4.0E-4F, this.frameDelta);
      this.languageHover[var1] = this.languageHover[var1] + ((var12 ? 1.0F : 0.0F) - this.languageHover[var1]) * var13;
      float var14 = 1.0F + 0.065F * this.languageHover[var1];
      float var15 = var8 * var14;
      float var16 = var9 * var14;
      float var17 = var4 + (var6 - var15) * 0.5F;
      float var18 = var5 + (var7 - var16) * 0.5F;
      RecoveredMfClass.texture(var17, var18, var15, var16, var3).radius(5.0F * this.uiScale()).draw();
      this.regions.add(new MainMenuScreen.MenuRegion(var2, null, var4, var5, var6, var7));
   }

   private void openAltManager() {
      this.altView = true;
      this.altAnimToAlt = true;
      this.altAnimAt = System.nanoTime();
      this.quoteAlt = true;
      this.quoteAt = System.nanoTime();
      this.nickFocused = false;
      this.nickBuffer = "";
      this.altScroll = this.altScrollTarget = 0.0F;
      this.altSearch = "";
      this.altSearchFocused = false;
      this.revealAlt = this.highlightedAlt = null;
      this.altRows.clear();
      this.altHover.clear();
      this.altViewportHeight = -1.0F;
      this.altEmptyFade = 0.0F;
      this.altNickFocus = this.altSearchFocus = this.altSearchHover = 0.0F;
      this.altAddPressedAt = this.altRandomPressedAt = 0L;
      RecoveredRuClass.INSTANCE.ensureSession();
   }

   private void closeAltManager() {
      this.altView = false;
      this.altSearchFocused = false;
      this.altAnimToAlt = false;
      this.altAnimAt = System.nanoTime();
      this.quoteAlt = false;
      this.quoteAt = System.nanoTime();
      this.nickFocused = false;
      this.nickBuffer = "";
   }

   private static float measureVisible(MainMenuScreen.QuoteLine var0, float var1, int var2) {
      float var3 = 0.0F;
      int var4 = var2;

      for (MainMenuScreen.QuotePart var8 : var0.parts) {
         if (var4 <= 0) {
            break;
         }

         String var9 = var8.text.substring(0, Math.min(var4, var8.text.length()));
         if (!var9.isEmpty()) {
            var3 += RecoveredMzClass.expensiveMedium().getWidth(var9, var1);
         }

         var4 -= var8.text.length();
      }

      return var3;
   }

   private void renderBackgrounds() {
      this.drawBackgroundLayer(BACKGROUNDS[0], 1.0F, 1.0F);
      RecoveredMfClass.rect(0.0F, 0.0F, this.width, this.height).color(Integer.MIN_VALUE).draw();
   }

   private void appendAltSearch(String var1) {
      if (var1 != null) {
         String var2 = this.altSearch + var1.replaceAll("[^A-Za-z0-9_]", "");
         this.setAltSearch(var2.substring(0, Math.min(16, var2.length())));
      }
   }

   private float uiScale() {
      return clamp(Math.min(this.width / 1920.0F, this.height / 1080.0F), 0.45F, 1.0F);
   }

   private void commitNick() {
      String var1 = this.nickBuffer.trim();
      if (RecoveredRuClass.isValidName(var1) && RecoveredRuClass.INSTANCE.add(var1)) {
         RecoveredRuClass.INSTANCE.select(var1);
         this.revealNewAlt(var1);
         this.nickBuffer = "";
      }
   }

   private float transitionSpring() {
      if (this.altAnimAt == 0L) {
         return this.altView ? 1.0F : 0.0F;
      }

      float var1 = clamp((float)elapsedMs(this.altAnimAt) / 620.0F, 0.0F, 1.0F);
      return spring(var1);
   }

   public boolean charTyped(CharacterEvent var1) {
      if (!RecoveredUuClass.hasSavedSelection()) {
         return true;
      }

      if ((this.altView || this.altBlend() > 0.55F) && this.altSearchFocused) {
         if (var1.isAllowedChatCharacter()) {
            this.appendAltSearch(var1.codepointAsString());
         }

         return true;
      } else if ((this.altView || this.altBlend() > 0.55F) && this.nickFocused) {
         this.appendNicknameText(var1.codepointAsString());
         return true;
      } else {
         return super.charTyped(var1);
      }
   }

   public boolean keyPressed(KeyEvent var1) {
      if (!RecoveredUuClass.hasSavedSelection()) {
         return true;
      }

      if (this.changelog.isOpen()) {
         if (var1.key() == 256) {
            this.changelog.close();
         }

         return true;
      } else {
         int var2 = var1.key();
         if (this.altView || this.altBlend() > 0.05F) {
            if (this.altSearchFocused) {
               if (var2 == 256 || var2 == 257 || var2 == 335) {
                  this.altSearchFocused = false;
               } else if (var2 == 259 && !this.altSearch.isEmpty()) {
                  this.setAltSearch(this.altSearch.substring(0, this.altSearch.offsetByCodePoints(this.altSearch.length(), -1)));
               } else if (var2 == 86 && (var1.modifiers() & 2) != 0) {
                  this.appendAltSearch(this.minecraft.keyboardHandler.getClipboard());
               } else if (var2 == 65 && (var1.modifiers() & 2) != 0) {
                  this.setAltSearch("");
               }

               return true;
            }

            if (var2 == 256) {
               if (this.nickFocused && !this.nickBuffer.isEmpty()) {
                  this.nickFocused = false;
                  return true;
               }

               this.closeAltManager();
               return true;
            }

            if (this.nickFocused || this.altBlend() > 0.55F) {
               if (this.nickFocused && var2 == 86 && (var1.modifiers() & 2) != 0) {
                  this.appendNicknameText(this.minecraft.keyboardHandler.getClipboard());
                  return true;
               }

               if (var2 == 257 || var2 == 335) {
                  this.commitNick();
                  return true;
               }

               if (var2 == 259 && !this.nickBuffer.isEmpty()) {
                  this.nickBuffer = this.nickBuffer.substring(0, this.nickBuffer.length() - 1);
                  return true;
               }
            }
         }

         return super.keyPressed(var1);
      }
   }

   private void appendNicknameText(String var1) {
      if (var1 != null && !var1.isEmpty() && this.nickBuffer.length() < 16) {
         StringBuilder var2 = new StringBuilder(this.nickBuffer);
         int var3 = 0;

         while (var3 < var1.length() && var2.length() < 16) {
            int var4 = var1.codePointAt(var3);
            var3 += Character.charCount(var4);
            if (var4 >= 65 && var4 <= 90 || var4 >= 97 && var4 <= 122 || var4 >= 48 && var4 <= 57 || var4 == 95) {
               var2.appendCodePoint(var4);
            }
         }

         this.nickBuffer = var2.toString();
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void updateClock() {
      long var1 = System.nanoTime();
      this.frameDelta = clamp((float)(var1 - this.lastFrame) / 1.0E9F, 0.004166667F, 0.05F);
      this.lastFrame = var1;
   }

   private void drawBackgroundLayer(Identifier var1, float var2, float var3) {
      if (!(var2 <= 0.01F)) {
         float var4 = this.width / Math.max(1.0F, this.height);
         float var5 = 0.0F;
         float var6 = 0.0F;
         float var7 = 1.0F;
         float var8 = 1.0F;
         if (var4 > 1.7768332F) {
            float var9 = 1.7768332F / var4;
            var6 = (1.0F - var9) * 0.5F;
            var8 = 1.0F - var6;
         } else if (var4 < 1.7768332F) {
            float var17 = var4 / 1.7768332F;
            var5 = (1.0F - var17) * 0.5F;
            var7 = 1.0F - var5;
         }

         float var18 = Math.max(1.0F, var3);
         float var10 = (var5 + var7) * 0.5F;
         float var11 = (var6 + var8) * 0.5F;
         float var12 = (var7 - var5) * 0.5F / var18;
         float var13 = (var8 - var6) * 0.5F / var18;
         RecoveredMfClass.texture(0.0F, 0.0F, this.width, this.height, var1)
            .uv(var10 - var12, var11 - var13, var10 + var12, var11 + var13)
            .color(withAlpha(-1, var2))
            .draw();
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static float spring(float var0) {
      float var1 = clamp(var0, 0.0F, 1.0F);
      if (var1 <= 0.0F) {
         return 0.0F;
      }

      if (var1 >= 1.0F) {
         return 1.0F;
      }

      float var2 = 1.70158F;
      float var3 = var2 + 1.0F;
      float var4 = var1 - 1.0F;
      return 1.0F + var3 * var4 * var4 * var4 + var2 * var4 * var4;
   }

   private float enterProgress(long var1, int var3) {
      long var4 = 70L + var3 * 70L;
      return clamp((float)(var1 - var4) / 620.0F, 0.0F, 1.0F);
   }

   private float altEase(float var1, float var2, float var3) {
      float var4 = var1 + (var2 - var1) * (1.0F - (float)Math.exp(-this.frameDelta * var3));
      return Math.abs(var4 - var2) < 0.001F ? var2 : var4;
   }

   private float altBlend() {
      return clamp(this.panelAmount(), 0.0F, 1.0F);
   }

   private static int clampIndex(int var0) {
      return Math.max(0, Math.min(BACKGROUNDS.length - 1, var0));
   }

   public MainMenuScreen() {
      super(Component.literal("Main Menu"));
      this.changelog = new RecoveredUsClass();
      this.regions = new ArrayList<>();
      this.hover = new float[5];
      this.languageHover = new float[2];
      this.socialHover = new float[2];
      this.altHover = new HashMap<>();
      this.lastFrame = System.nanoTime();
      this.frameDelta = 0.016666668F;
      this.nickBuffer = "";
      this.microsoftStatus = "";
      this.altSearch = "";
      this.altRows = new ArrayList<>();
      this.altViewportHeight = -1.0F;
   }

   public void init() {
      long var1 = System.nanoTime();
      this.lastFrame = var1;
      this.openedAt = var1;
      this.quoteAt = var1;
      if (this.altView) {
         this.altAnimToAlt = true;
         this.altAnimAt = var1;
         this.quoteAlt = true;
      } else {
         this.altAnimAt = 0L;
         this.altAnimToAlt = false;
         this.quoteAlt = false;
      }

      for (int var3 = 0; var3 < this.hover.length; var3++) {
         this.hover[var3] = 0.0F;
      }

      String var7 = RecoveredRuClass.INSTANCE.selected();
      if (var7 != null) {
         this.altHover.put(var7.toLowerCase(Locale.ROOT), 1.0F);
      }

      RecoveredRuClass.INSTANCE.ensureSession();
   }

   public enum Action {
      SINGLEPLAYER,
      MULTIPLAYER,
      ALT_MANAGER,
      SETTINGS,
      EXIT,
      DISCORD,
      TELEGRAM,
      ALT_INPUT,
      ALT_ADD,
      ALT_RANDOM,
      ALT_SEARCH,
      MICROSOFT_LOGIN,
      ALT_ACCOUNT,
      ALT_DELETE,
      LANGUAGE_RUSSIAN,
      LANGUAGE_ENGLISH;

      Action() {
      }
   }

   public static final class AltRowMotion {
      public boolean visible;
      public final String name;
      public float selected;
      public float deleteHover;
      public float amount;
      public float highlight;

      public AltRowMotion(String var1) {
         this.name = var1;
      }
   }

   public record MenuEntry(String label, String icon, MainMenuScreen.Action action) {
      public MenuEntry {
      }
   }

   public record MenuRegion(MainMenuScreen.Action action, String payload, float x, float y, float w, float h) {
      public MenuRegion {
      }
   }

   public record QuoteLine(MainMenuScreen.QuotePart... parts) {
      public QuoteLine {
      }

      private int length() {
         int var1 = 0;

         for (MainMenuScreen.QuotePart var5 : this.parts) {
            var1 += var5.text.length();
         }

         return var1;
      }
   }

   public record QuotePart(String text, boolean accent) {
      public QuotePart {
      }
   }
}
