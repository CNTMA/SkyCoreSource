package ru.skycore.recovered;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;
import ru.skycore.input.KeyInput;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.setting.Setting;
import ru.skycore.setting.StringSetting;

public final class RecoveredVmClass {
   private static final float OPTION_H = 21.0F;
   private static final float FIELD_PAD = 10.0F;
   private static final float ROW = 28.0F;
   private static final float VALUE = 10.5F;
   private static final float KNOB = 11.0F;
   private static final float ICON = 9.5F;
   private static final float FIELD_R = 8.0F;
   private static final float TOGGLE_H = 14.0F;
   public static final String CLEAR = "\u0000clear";
   public static final float ROW_GAP = 5.0F;
   private static final float FIELD_H = 23.0F;
   private static final float TRACK_H = 4.0F;
   private static final float LABEL = 11.5F;

   private static void label(RecoveredVmClass.Context var0, Setting<?> var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 11.5F * var5;
      String var9 = RecoveredVnClass.ellipsize(RecoveredUuClass.text(var1.getName()), var8, 600, Math.max(0.0F, var4));
      RecoveredVnClass.text(var2, var3, var8, var9, labelColor(var0, var7), 600, var6);
   }

   private static void dropdownChevron(float var0, float var1, int var2, float var3, float var4) {
      GuiGraphicsExtractor var5 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var5 != null && !(var4 <= 0.001F)) {
         Matrix3x2fStack var6 = var5.pose();
         float var7 = 3.0F * var3;
         float var8 = 1.15F * var3;
         float var9 = (float)Math.hypot(var7, var7);
         int var10 = RecoveredVnClass.alpha(var2, var4);

         for (int var14 : new int[]{-1, 1}) {
            var6.pushMatrix();

            try {
               var6.translate(var0 + var14 * var7 * 0.5F, var1);
               var6.rotate(var14 * (float) -Math.PI / 4.0F);
               RecoveredMfClass.rect(-var9 * 0.5F - var8 * 0.5F, -var8 * 0.5F, var9 + var8, var8).radius(var8 * 0.5F).color(var10).hudGlow(false).draw();
            } finally {
               var6.popMatrix();
            }
         }
      }
   }

   private static void renderColor(RecoveredVmClass.Context var0, ColorSetting var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 28.0F * var5;
      float var9 = var3 + var8 * 0.5F;
      float var10 = controlWidth(var4);
      float var11 = var2 + var4 - var10;
      float var12 = 23.0F * var5;
      float var13 = var9 - var12 * 0.5F;
      label(var0, var1, var2, var9, var11 - var2 - 10.0F * var5, var5, var6, var7);
      int var14 = var1.get();
      int var15 = var1.hasAlpha() ? var14 : var14 | 0xFF000000;
      String var16 = var1.hasAlpha() ? "#" + String.format(Locale.ROOT, "%08X", var14) : "#" + String.format(Locale.ROOT, "%06X", var14 & 16777215);
      float var17 = hover(var0, "color-hover:" + id(var1), var0.hovered(var11, var13, var10, var12));
      field(var0, var11, var13, var10, var12, var17, 0.0F, var5, var6);
      RecoveredVnClass.text(var11 + 10.0F * var5, var9, 10.5F * var5, var16, fieldText(var0, var7, var17), 500, var6);
      float var18 = 12.0F * var5;
      float var19 = var11 + var10 - 10.0F * var5 * 0.6F - var18;
      float var20 = var9 - var18 * 0.5F;
      if (var15 >>> 24 < 255) {
         RecoveredMfClass.rect(var19, var20, var18, var18).color(RecoveredVnClass.alpha(-7697782, var6)).radius(var18 * 0.5F).draw();
      }

      RecoveredMfClass.rect(var19, var20, var18, var18)
         .color(RecoveredVnClass.alpha(var15, var6))
         .border(RecoveredVnClass.line(var5), RecoveredVnClass.alpha(RecoveredVnClass.mix(654311423, 1728053247, var17), var6))
         .radius(var18 * 0.5F)
         .draw();
      var0.hit(RecoveredVlClass.COLOR, var1, null, var11, var13, var10, var12);
   }

   private static void renderBoolean(RecoveredVmClass.Context var0, BooleanSetting var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 28.0F * var5;
      float var9 = var3 + var8 * 0.5F;
      float var10 = 14.0F * var5;
      float var11 = RecoveredVnClass.toggleWidth(var10);
      label(var0, var1, var2, var9, var4 - var11 - 12.0F * var5, var5, var6, var7);
      float var12 = var0.motion("bool:" + id(var1), var1.get() ? 1.0F : 0.0F);
      float var13 = hover(var0, "bool-hover:" + id(var1), var0.hovered(var2, var3, var4, var8));
      RecoveredVnClass.toggle(var2 + var4 - var11, var9 - var10 * 0.5F, var10, var12, var13, var0.accent(), var6 * (0.55F + 0.45F * var7));
      var0.hit(RecoveredVlClass.BOOLEAN, var1, null, var2, var3, var4, var8);
   }

   private static void renderDropdown(
      RecoveredVmClass.Context var0,
      Setting<?> var1,
      List<String> var2,
      Predicate<String> var3,
      String var4,
      String var5,
      RecoveredVlClass var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12
   ) {
      float var13 = 28.0F * var10;
      float var14 = var8 + var13 * 0.5F;
      float var15 = controlWidth(var9);
      float var16 = var7 + var9 - var15;
      float var17 = 23.0F * var10;
      float var18 = var14 - var17 * 0.5F;
      float var19 = 10.5F * var10;
      float var20 = dropdownProgress(var0, var1);
      float var21 = optionsHeight(var2.size()) * var10 * var20;
      String var22 = id(var1);
      float var23 = 0.0F;
      if (var5 != null) {
         var23 = RecoveredVnClass.width(var2.size() + " / " + var2.size(), var19, 500) + 10.0F * var10;
         var0.animatedValue("dd-count:" + var22, var5, var0.tertiary(), var16 - 10.0F * var10, var14, var19, 4.0F * var10, var11, true);
      }

      label(var0, var1, var7, var14, var16 - var7 - 10.0F * var10 - var23, var10, var11, var12);
      float var24 = hover(var0, "dd-hover:" + var22, var0.hovered(var16, var18, var15, var17));
      field(var0, var16, var18, var15, var17 + var21, Math.max(var24, var20), 0.0F, var10, var11);
      float var25 = var15 - 20.0F * var10 - 14.0F * var10;
      int var26 = var4 != null && !var4.isEmpty() ? 1 : 0;
      String var27 = RecoveredVnClass.ellipsize(var26 != 0 ? var4 : RecoveredUuClass.text("None"), var19, 500, var25);
      var0.animatedValue(
         "dd-value:" + var22,
         var27,
         var26 != 0 ? fieldText(var0, var12, var24) : var0.tertiary(),
         var16 + 10.0F * var10,
         var14,
         var19,
         4.0F * var10,
         var11,
         false
      );
      dropdownChevron(var16 + var15 - 12.0F * var10, var14, RecoveredVnClass.mix(var0.tertiary(), var0.secondary(), Math.max(var24, var20)), var10, var11);
      var0.hit(var6, var1, null, var16, var18, var15, var17);
      if (!(var20 <= 0.01F)) {
         RecoveredMfClass.pushScissor(var16, var18 + var17, var15, var21);

         try {
            float var28 = 21.0F * var10;
            float var29 = var18 + var17 + 1.0F * var10 - (1.0F - var20) * 4.0F * var10;
            int var30 = var0.openDropdown() == var1 && var20 > 0.6F ? 1 : 0;

            for (int var31 = 0; var31 < var2.size(); var31++) {
               String var32 = var2.get(var31);
               float var33 = var29 + var28 * 0.5F;
               String var34 = var22 + ":" + var32;
               float var35 = Math.min(var31 * 0.055F, 0.27F);
               float var36 = var11 * RecoveredVnClass.clamp((var20 - var35) / (1.0F - var35), 0.0F, 1.0F);
               float var37 = RecoveredVnClass.clamp(var0.motion("dd-opt:" + var34, var3.test(var32) ? 1.0F : 0.0F), 0.0F, 1.0F);
               float var38 = hover(var0, "dd-opt-hover:" + var34, var30 != 0 && var0.hovered(var16, var29, var15, var28));
               if (Math.max(var38, var37) > 0.01F) {
                  RecoveredMfClass.rect(var16 + 4.0F * var10, var29 + 1.0F * var10, var15 - 8.0F * var10, var28 - 2.0F * var10)
                     .color(
                        RecoveredVnClass.alpha(
                           RecoveredVnClass.mix(RecoveredVnClass.alpha(318767103, var38), RecoveredVnClass.alpha(var0.accent(), 0.15F), var37), var36
                        )
                     )
                     .radius(5.0F * var10)
                     .hudGlow(false)
                     .draw();
               }

               int var39 = RecoveredVnClass.mix(RecoveredVnClass.mix(var0.tertiary(), var0.secondary(), 0.25F), var0.secondary(), var38);
               String var40 = RecoveredVnClass.ellipsize(RecoveredUuClass.text(var32), var19, 500, var15 - 20.0F * var10 - 16.0F * var10);
               RecoveredVnClass.text(var16 + 10.0F * var10, var33, var19, var40, RecoveredVnClass.mix(var39, accentText(var0), var37), 500, var36);
               if (var37 > 0.01F) {
                  fieldIcon("n", var16 + var15 - 13.0F * var10, var33, accentText(var0), var10 * (0.65F + 0.25F * var37), var36 * var37);
               }

               if (var30 != 0) {
                  var0.hit(var6, var1, var32, var16, var29, var15, var28);
               }

               var29 += var28;
            }
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   public static float rawHeight(RecoveredVmClass.Context var0, Setting<?> var1) {
      if (!(var1 instanceof ModeSetting) && !(var1 instanceof ModeSetSetting)) {
         return var1 instanceof ActionSetting ? 30.0F : 28.0F;
      }

      int var2 = var1 instanceof ModeSetting var3 ? var3.getModes().size() : ((ModeSetSetting)var1).getModes().size();
      return 28.0F + optionsHeight(var2) * dropdownProgress(var0, var1);
   }

   private static float hover(RecoveredVmClass.Context var0, String var1, boolean var2) {
      return RecoveredVnClass.clamp(var0.motion(var1, var2 ? 1.0F : 0.0F), 0.0F, 1.0F);
   }

   private static float optionsHeight(int var0) {
      return 6.0F + var0 * 21.0F;
   }

   private static void field(RecoveredVmClass.Context var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      RecoveredVnClass.glass(
         var1,
         var2,
         var3,
         var4,
         8.0F * var7,
         184549375,
         318767103,
         Math.max(var5, var6 * 0.6F),
         234881023,
         RecoveredVnClass.mix(486539263, RecoveredVnClass.alpha(var0.accent(), 0.7F), var6),
         false,
         var7,
         var8
      );
   }

   public static void render(RecoveredVmClass.Context var0, Setting<?> var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (!(var6 <= 0.001F)) {
         if (var1 instanceof ActionSetting var8) {
            renderButton(var0, var8, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof BooleanSetting var9) {
            renderBoolean(var0, var9, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof NumberSetting var10) {
            renderNumber(var0, var10, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof ModeSetting var11) {
            String var16 = RecoveredUuClass.text(var11.get());
            renderDropdown(var0, var11, var11.getModes(), var11::is, var16, null, RecoveredVlClass.MODE, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof ModeSetSetting var12) {
            ArrayList var22 = new ArrayList();

            for (String var18 : var12.getModes()) {
               if (var12.isSelected(var18)) {
                  var22.add(RecoveredUuClass.text(var18));
               }
            }

            String var23 = var22.isEmpty() ? null : String.join(", ", var22);
            String var24 = var22.size() + " / " + var12.getModes().size();
            renderDropdown(var0, var12, var12.getModes(), var12::isSelected, var23, var24, RecoveredVlClass.MULTI, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof StringSetting var13) {
            renderString(var0, var13, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof ColorSetting var14) {
            renderColor(var0, var14, var2, var3, var4, var5, var6, var7);
         } else if (var1 instanceof KeybindSetting var15) {
            renderKeybind(var0, var15, var2, var3, var4, var5, var6, var7);
         }
      }
   }

   public static float dropdownProgress(RecoveredVmClass.Context var0, Setting<?> var1) {
      return RecoveredVnClass.clamp(var0.motion("dd:" + id(var1), var0.openDropdown() == var1 ? 1.0F : 0.0F), 0.0F, 1.0F);
   }

   private static int labelColor(RecoveredVmClass.Context var0, float var1) {
      return RecoveredVnClass.mix(var0.secondary(), var0.primary(), var1);
   }

   private static int accentText(RecoveredVmClass.Context var0) {
      return RecoveredVnClass.mix(var0.accent(), -1, 0.35F);
   }

   public static float controlWidth(float var0) {
      return var0 * 0.54F;
   }

   private static void renderButton(RecoveredVmClass.Context var0, ActionSetting var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 30.0F * var5;
      float var9 = var3 + var8 * 0.5F;
      float var10 = 25.0F * var5;
      float var11;
      float var12;
      if (var1.hasSeparateLabel()) {
         var12 = controlWidth(var4);
         var11 = var2 + var4 - var12;
         label(var0, var1, var2, var9, var11 - var2 - 10.0F * var5, var5, var6, var7);
      } else {
         var12 = var4;
         var11 = var2;
      }

      float var13 = var9 - var10 * 0.5F;
      float var14 = hover(var0, "btn-hover:" + id(var1), var0.hovered(var11, var13, var12, var10));
      int var15 = RecoveredVnClass.mix(RecoveredVnClass.alpha(var0.accent(), 0.78F), var0.accent(), var14);
      RecoveredMfClass.rect(var11, var13, var12, var10)
         .color(RecoveredVnClass.alpha(RecoveredVnClass.mix(RecoveredVnClass.alpha(var15, 0.55F), var15, var7), var6))
         .radius(8.0F * var5 + 1.0F * var5)
         .hudGlow(false)
         .draw();
      float var16 = 10.5F * var5;
      String var17 = RecoveredVnClass.ellipsize(RecoveredUuClass.text(var1.getActionLabel()), var16, 600, var12 - 16.0F * var5);
      RecoveredVnClass.textCenter(var11 + var12 * 0.5F, var9, var16, var17, RecoveredVnClass.mix(-419430401, -1, var14), 600, var6);
      var0.hit(RecoveredVlClass.BUTTON, var1, null, var11, var13, var12, var10);
   }

   private RecoveredVmClass() {
   }

   private static void fieldIcon(String var0, float var1, float var2, int var3, float var4, float var5) {
      RecoveredVnClass.icon(RecoveredMzClass.clickGuiIcons(), var0, var1, var2, 9.5F * var4, var3, var5);
   }

   private static int fieldText(RecoveredVmClass.Context var0, float var1, float var2) {
      return RecoveredVnClass.mix(RecoveredVnClass.mix(var0.secondary(), var0.primary(), 0.35F * var1), var0.primary(), var2);
   }

   private static void renderKeybind(RecoveredVmClass.Context var0, KeybindSetting var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 28.0F * var5;
      float var9 = var3 + var8 * 0.5F;
      float var10 = controlWidth(var4);
      float var11 = var2 + var4 - var10;
      float var12 = 23.0F * var5;
      float var13 = var9 - var12 * 0.5F;
      label(var0, var1, var2, var9, var11 - var2 - 10.0F * var5, var5, var6, var7);
      int var14 = var0.bindingSetting() == var1 ? 1 : 0;
      int var15 = var1.get() != null && var1.get() != -1 ? 1 : 0;
      float var16 = RecoveredVnClass.clamp(var0.motion("bind-focus:" + id(var1), var14 != 0 ? 1.0F : 0.0F), 0.0F, 1.0F);
      float var17 = hover(var0, "bind-hover:" + id(var1), var0.hovered(var11, var13, var10, var12));
      field(var0, var11, var13, var10, var12, var17, var16, var5, var6);
      float var18 = 10.5F * var5;
      if (var14 != 0) {
         RecoveredVnClass.text(var11 + 10.0F * var5, var9, var18, RecoveredUuClass.text("Press a key..."), accentText(var0), 500, var6);
      } else if (var15 != 0) {
         RecoveredVnClass.text(var11 + 10.0F * var5, var9, var18, RecoveredUuClass.text(KeyInput.name(var1.get())), fieldText(var0, var7, var17), 500, var6);
      } else {
         RecoveredVnClass.text(var11 + 10.0F * var5, var9, var18, RecoveredUuClass.text("None"), var0.tertiary(), 500, var6);
      }

      float var19 = var11 + var10 - 12.0F * var5;
      var0.hit(RecoveredVlClass.KEYBIND, var1, null, var11, var13, var10, var12);
      if (var15 != 0 && var14 == 0) {
         float var20 = hover(var0, "bind-clear:" + id(var1), var0.hovered(var19 - 9.0F * var5, var13, 18.0F * var5, var12));
         fieldIcon("m", var19, var9, RecoveredVnClass.mix(var0.tertiary(), -38037, var20), var5, var6);
         RecoveredMfClass.rect(var19 - 11.0F * var5, var9 - 5.0F * var5, RecoveredVnClass.line(var5), 10.0F * var5)
            .color(RecoveredVnClass.alpha(352321535, var6))
            .draw();
         fieldIcon("k", var19 - 22.0F * var5, var9, RecoveredVnClass.mix(var0.tertiary(), var0.secondary(), var17), var5, var6);
         var0.hit(RecoveredVlClass.KEYBIND, var1, "\u0000clear", var19 - 10.0F * var5, var13, 20.0F * var5, var12);
      } else {
         fieldIcon("k", var19, var9, RecoveredVnClass.mix(RecoveredVnClass.mix(var0.tertiary(), var0.secondary(), var17), accentText(var0), var16), var5, var6);
      }
   }

   private static String formatBound(NumberSetting var0, double var1) {
      byte var3 = 0;
      double var4 = var0.getStep();
      if (var4 > 0.0 && var4 < 1.0) {
         String var6 = BigDecimal.valueOf(var4).stripTrailingZeros().toPlainString();
         int var7 = var6.indexOf(46);
         var3 = (byte)(var7 < 0 ? 0 : var6.length() - var7 - 1);
      }

      return String.format(Locale.ROOT, "%." + var3 + "f", var1) + var0.getSuffix();
   }

   private static void renderString(RecoveredVmClass.Context var0, StringSetting var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 28.0F * var5;
      float var9 = var3 + var8 * 0.5F;
      float var10 = controlWidth(var4);
      float var11 = var2 + var4 - var10;
      float var12 = 23.0F * var5;
      float var13 = var9 - var12 * 0.5F;
      float var14 = 10.5F * var5;
      int var15 = var0.editingString() == var1 ? 1 : 0;
      String var16 = var15 != 0 ? var0.stringBuffer() : var1.get();
      if (var16 == null) {
         var16 = "";
      }

      String var17 = var16.length() + " / " + var1.getMaxLength();
      float var18 = RecoveredVnClass.width(var17, var14, 500) + 10.0F * var5;
      RecoveredVnClass.textRight(var11 - 10.0F * var5, var9, var14, var17, var0.tertiary(), 500, var6);
      label(var0, var1, var2, var9, var11 - var2 - 10.0F * var5 - var18, var5, var6, var7);
      float var19 = RecoveredVnClass.clamp(var0.motion("str-focus:" + id(var1), var15 != 0 ? 1.0F : 0.0F), 0.0F, 1.0F);
      float var20 = hover(var0, "str-hover:" + id(var1), var0.hovered(var11, var13, var10, var12));
      field(var0, var11, var13, var10, var12, var20, var19, var5, var6);
      fieldIcon("l", var11 + var10 - 12.0F * var5, var9, RecoveredVnClass.mix(var0.tertiary(), accentText(var0), var19), var5, var6);
      float var21 = var11 + 10.0F * var5;
      float var22 = var10 - 20.0F * var5 - 16.0F * var5;
      RecoveredMfClass.pushScissor(var11 + 4.0F * var5, var13, var10 - 8.0F * var5, var12);

      try {
         if (var15 != 0) {
            String var23 = RecoveredVnClass.tail(var16, var14, 500, var22 - 3.0F * var5);
            RecoveredVnClass.text(var21, var9, var14, var23, var0.primary(), 500, var6);
            if (var0.caretVisible()) {
               float var24 = var21 + RecoveredVnClass.width(var23, var14, 500) + 1.5F * var5;
               RecoveredMfClass.rect(var24, var9 - 5.5F * var5, Math.max(1.0F, var5), 11.0F * var5).color(RecoveredVnClass.alpha(var0.accent(), var6)).draw();
            }
         } else if (var16.isEmpty()) {
            RecoveredVnClass.text(var21, var9, var14, RecoveredUuClass.text("Type..."), var0.tertiary(), 500, var6);
         } else {
            RecoveredVnClass.text(var21, var9, var14, RecoveredVnClass.ellipsize(var16, var14, 500, var22), fieldText(var0, var7, var20), 500, var6);
         }
      } finally {
         RecoveredMfClass.popScissor();
      }

      var0.hit(RecoveredVlClass.STRING, var1, null, var11, var13, var10, var12);
   }

   private static String id(Object var0) {
      return Integer.toHexString(System.identityHashCode(var0));
   }

   private static void renderNumber(RecoveredVmClass.Context var0, NumberSetting var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      float var8 = 28.0F * var5;
      float var9 = var3 + var8 * 0.5F;
      float var10 = controlWidth(var4);
      float var11 = var2 + var4 - var10;
      label(var0, var1, var2, var9, var11 - var2 - 10.0F * var5, var5, var6, var7);
      float var12 = 10.5F * var5;
      String var13 = var1.formatValue() + var1.getSuffix();
      float var14 = Math.max(
         RecoveredVnClass.width(var13, var12, 600),
         Math.max(RecoveredVnClass.width(formatBound(var1, var1.getMin()), var12, 600), RecoveredVnClass.width(formatBound(var1, var1.getMax()), var12, 600))
      );
      boolean var15 = var0.sliderActive(var1);
      float var16 = 11.0F * var5;
      float var17 = var11 + var14 + 10.0F * var5 + var16 * 0.5F;
      float var18 = Math.max(10.0F * var5, var2 + var4 - var16 * 0.5F - var17);
      float var19 = hover(var0, "num-hover:" + id(var1), var15 || var0.hovered(var17 - var16, var9 - 9.0F * var5, var18 + var16 * 2.0F, 18.0F * var5));
      RecoveredVnClass.text(
         var11, var9, var12, var13, RecoveredVnClass.mix(fieldText(var0, var7, 0.0F), accentText(var0), Math.max(var19 * 0.7F, var15 ? 1.0F : 0.0F)), 600, var6
      );
      float var20 = RecoveredVnClass.clamp(var0.motion("num:" + id(var1), (float)var1.ratio()), 0.0F, 1.0F);
      float var21 = 4.0F * var5;
      float var22 = var9 - var21 * 0.5F;
      RecoveredMfClass.rect(var17, var22, var18, var21)
         .color(RecoveredVnClass.alpha(RecoveredVnClass.mix(318767103, 452984831, var19), var6))
         .radius(var21 * 0.5F)
         .draw();
      float var23 = var18 * var20;
      int var24 = RecoveredVnClass.mix(RecoveredVnClass.alpha(var0.accent(), 0.55F), var0.accent(), var7);
      if (var23 > 0.5F) {
         RecoveredMfClass.rect(var17, var22, var23, var21).color(RecoveredVnClass.alpha(var24, var6)).radius(var21 * 0.5F).draw();
      }

      float var25 = var16 * (1.0F + 0.1F * var19);
      float var26 = var17 + var23 - var25 * 0.5F;
      float var27 = var9 - var25 * 0.5F;
      RecoveredMfClass.rect(var26, var27, var25, var25).color(RecoveredVnClass.alpha(var24, var6)).radius(var25 * 0.5F).draw();
      float var28 = var25 - 4.0F * var5;
      RecoveredMfClass.rect(var26 + (var25 - var28) * 0.5F, var27 + (var25 - var28) * 0.5F, var28, var28)
         .color(RecoveredVnClass.alpha(-1, var6))
         .radius(var28 * 0.5F)
         .draw();
      var0.hit(RecoveredVlClass.NUMBER, var1, null, var17, var9 - 9.0F * var5, var18, 18.0F * var5);
   }

   public interface Context {
      int tertiary();

      StringSetting editingString();

      String stringBuffer();

      float motion(String var1, float var2);

      boolean sliderActive(Setting<?> var1);

      KeybindSetting bindingSetting();

      boolean caretVisible();

      void animatedValue(String var1, String var2, int var3, float var4, float var5, float var6, float var7, float var8, boolean var9);

      int primary();

      void hit(RecoveredVlClass var1, Object var2, String var3, float var4, float var5, float var6, float var7);

      Setting<?> openDropdown();

      boolean hovered(float var1, float var2, float var3, float var4);

      int secondary();

      int accent();
   }
}
