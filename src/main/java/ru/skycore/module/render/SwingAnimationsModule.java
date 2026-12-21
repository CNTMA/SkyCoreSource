package ru.skycore.module.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.recovered.RecoveredKbClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class SwingAnimationsModule extends Module {
   public final DoubleSetting sourceTilt;
   public final DoubleSetting hmiStrength;
   public static final SwingAnimationsModule INSTANCE = new SwingAnimationsModule();
   private static final String[] SELF_OFFSET_MODES = new String[]{
      "Smooth", "Static", "Down", "DropDown", "Poke", "Feast", "ToBack", "Block", "Pander", "Slant", "Mode 2"
   };
   public final BooleanSetting eatAnim;
   public final DoubleSetting sourceDuration;
   public final BooleanSetting onlyDuringHit;
   public final DoubleSetting transform;
   public final ModeSetting animationMode = this.add(
      new ModeSetting(
         "Mode",
         "Mode 1",
         "Mode 1",
         "Mode 2",
         "Mode 3",
         "Mode 4",
         "Mode 5",
         "Mode 6",
         "Mode 7",
         "Mode 8",
         "Mode 9",
         "Mode 10",
         "Mode 11",
         "Mode 12",
         "Mode 13",
         "Mode 14",
         "Mode 15",
         "Mode 16",
         "Mode 17",
         "Mode 18",
         "HoldMyItems",
         "3D"
      )
   );
   public final DoubleSetting sourceItemSize;
   public final BooleanSetting show3DOffhand;
   public final DoubleSetting speed;
   public final BooleanSetting swapHands;
   private static final ThreadLocal<Float> CAPTURED_SWING = ThreadLocal.withInitial(() -> 0.0F);
   public final DoubleSetting hmiSmoothing;
   public final DoubleSetting hmiItemSize;
   public final DoubleSetting dropDownSlant;
   public final BooleanSetting hmiChangeSpeed;
   public final BooleanSetting onlyWithAura;
   public final DoubleSetting swingPower;
   private static final ThreadLocal<Float> CAPTURED_EQUIP = ThreadLocal.withInitial(() -> 0.0F);
   public final DoubleSetting swingStrength = this.add(new DoubleSetting("Animation Strength", 1.0, 0.1, 3.0, 0.01));
   public final DoubleSetting sourceSmoothing;
   public final DoubleSetting dropDownCorner = this.add(new DoubleSetting("DropDown Angle", 12.0, 1.0, 360.0, 1.0));
   public final DoubleSetting hmiDuration;

   public boolean isSourceMode() {
      return "Mode 18".equals(this.animationMode.get());
   }

   public boolean shouldSkipEquipOffset(HumanoidArm var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null && this.shouldApplyCustomSwing(capturedSwing()) && (!this.shouldUseVanillaMainHand() || var1 != var2.getMainArm())) {
         HumanoidArm var3 = var2.getMainArm();
         if (this.swapHands.get()) {
            var3 = var3.getOpposite();
         }

         return this.isSelfOffsetMode() && var1 == var3;
      } else {
         return false;
      }
   }

   private boolean isMode(int... var1) {
      for (int var5 : var1) {
         if (this.animationMode.is("Mode " + var5)) {
            return true;
         }
      }

      return false;
   }

   private void applyOverlaySwing(PoseStack var1, float var2, HumanoidArm var3) {
      float var4 = var2;
      float var5 = Mth.sin(Mth.sqrt(var4) * (float) Math.PI);
      int var6 = var3 == HumanoidArm.LEFT ? 1 : 0;
      float var7 = var6 != 0 ? -1.0F : 1.0F;
      var1.scale(0.82F, 0.82F, 0.82F);
      switch (this.resolvedMode()) {
         case "Swipe":
            var1.mulPose(Axis.YP.rotationDegrees(var7 * 45.0F));
            var1.mulPose(Axis.XP.rotationDegrees(var5 * -20.0F));
            var1.mulPose(Axis.ZP.rotationDegrees(var7 * var5 * -20.0F));
            var1.mulPose(Axis.XP.rotationDegrees(var5 * -80.0F));
            var1.translate(var7 * 0.4F, 0.2F, 0.2F);
            var1.translate(var7 * -0.5F, 0.08F, 0.0F);
            var1.mulPose(Axis.YP.rotationDegrees(var7 * 20.0F));
            var1.mulPose(Axis.XP.rotationDegrees(-80.0F));
            var1.mulPose(Axis.YP.rotationDegrees(var7 * 20.0F));
            break;
         case "Soft":
            float var13 = Mth.sin(var4 * var4 * (float) Math.PI);
            var1.mulPose(Axis.YP.rotationDegrees(var7 * (45.0F + var13 * -20.0F)));
            float var14 = Mth.sin(Mth.sqrt(var4) * (float) Math.PI);
            var1.mulPose(Axis.ZP.rotationDegrees(var7 * var14 * -20.0F));
            var1.mulPose(Axis.XP.rotationDegrees(var14 * -this.swingPower.get().floatValue() * 10.0F));
            var1.mulPose(Axis.YP.rotationDegrees(-var7 * 45.0F));
            break;
         case "Thrust":
            var1.translate(var7 * (0.4F - var5 * 0.3F), 0.0F, -var5 * 0.2F);
            var1.mulPose(Axis.YP.rotationDegrees(var7 * 90.0F));
            var1.mulPose(Axis.ZP.rotationDegrees(var7 * -30.0F));
            var1.mulPose(Axis.XP.rotationDegrees(-70.0F - 30.0F * var5));
            break;
         case "Spin":
            var1.mulPose(Axis.XP.rotationDegrees(-360.0F * var4));
            break;
         case "Fade":
            float var12 = Mth.sin(var4 * var4 * (float) Math.PI);
            var1.mulPose(Axis.YP.rotationDegrees(var7 * (45.0F + var12 * -5.0F)));
            float var11 = Mth.sin(Mth.sqrt(var4 * var4) * (float) Math.PI);
            var1.mulPose(Axis.ZP.rotationDegrees(var7 * var11 * -20.0F));
            var1.mulPose(Axis.XP.rotationDegrees(var11 * -(this.swingPower.get().floatValue() * 8.0F)));
            var1.mulPose(Axis.YP.rotationDegrees(-var7 * 45.0F));
            break;
         case "Mod 11":
            float var10 = this.swingPower.get().floatValue() / 6.0F;
            var1.translate(0.0F, 0.1F, 0.0F);
            var1.mulPose(Axis.XP.rotationDegrees(var5 * -80.0F * var10));
            var1.mulPose(Axis.ZP.rotationDegrees(var5 * 45.0F * var10));
            var1.mulPose(Axis.YP.rotationDegrees(var5 * 15.0F * var10));
            var1.translate(0.0F, -0.1F, 0.0F);
      }
   }

   public boolean isHoldMyItems() {
      return this.isHoldMyItemsSelected() && this.shouldApplyAnimation();
   }

   public boolean isHoldMyItemsSelected() {
      return this.animationMode.is("HoldMyItems");
   }

   public void applySelfOffsetSwing(PoseStack var1, float var2, float var3, HumanoidArm var4) {
      int var5 = var4 == HumanoidArm.RIGHT ? 1 : -1;
      float var6 = this.swingStrength.get().floatValue();
      float var7 = Mth.sin(Mth.sqrt(var2) * (float) Math.PI);
      switch (this.resolvedMode()) {
         case "Down":
            var1.translate(var5 * 0.56F, -0.32F, -0.72F);
            var1.mulPose(Axis.YP.rotationDegrees(76 * var5));
            var1.mulPose(Axis.YP.rotationDegrees(var7 * -5.0F * var6));
            var1.mulPose(Axis.XN.rotationDegrees(var7 * -100.0F * var6));
            var1.mulPose(Axis.XP.rotationDegrees(var7 * -155.0F * var6));
            var1.mulPose(Axis.XP.rotationDegrees(-100.0F));
            break;
         case "Poke":
            float var19 = (float)Math.sin(var2 * (Math.PI / 2) * 2.0);
            float var22 = var6 / 3.0F;
            var1.translate(var5 * 0.56F, -0.52F, -0.72F);
            var1.translate(0.0F, 0.0F, var22 * -var19);
            var1.mulPose(Axis.YP.rotationDegrees(75.0F * var5));
            var1.mulPose(Axis.ZP.rotationDegrees((-75.0F * (var6 / 4.0F) * var19 - 60.0F) * var5));
            var1.mulPose(Axis.XP.rotationDegrees(-75.0F));
            break;
         case "Static":
            var1.translate(var5 * 0.56F, -0.42F, -0.72F);
            var1.mulPose(Axis.XP.rotationDegrees(var7 * -60.0F * var6));
            var1.translate(0.0F, -0.1F, 0.0F);
            break;
         case "Feast":
            var1.translate(var5 * 0.56F, -0.32F, -0.72F);
            var1.mulPose(Axis.YP.rotationDegrees(30 * var5));
            var1.mulPose(Axis.YP.rotationDegrees(var7 * 75.0F * var5 * var6));
            var1.mulPose(Axis.XP.rotationDegrees(var7 * -65.0F * var6));
            var1.mulPose(Axis.YP.rotationDegrees(30 * var5));
            var1.mulPose(Axis.XP.rotationDegrees(-80.0F));
            var1.mulPose(Axis.YP.rotationDegrees(35 * var5));
            break;
         case "Smooth":
            this.applySmoothSwing(var1, var5, var2, var6);
            break;
         case "Block":
            if (var2 > 0.0F) {
               float var17 = Mth.sin(Mth.sqrt(var2) * (float) Math.PI);
               var1.translate(0.56F * var5, var3 * -0.2F - 0.5F, -0.7F);
               var1.mulPose(Axis.YP.rotationDegrees(45 * var5));
               var1.mulPose(Axis.XP.rotationDegrees(var17 * -85.0F * var6));
               var1.translate(-0.1F * var5, 0.28F, 0.2F);
               var1.mulPose(Axis.XP.rotationDegrees(-85.0F));
            } else {
               float var18 = -0.4F * Mth.sin(Mth.sqrt(var2) * (float) Math.PI);
               float var21 = 0.2F * Mth.sin(Mth.sqrt(var2) * (float) (Math.PI * 2));
               float var12 = -0.2F * Mth.sin(var2 * (float) Math.PI);
               var1.translate(var18 * var5 * var6, var21 * var6, var12 * var6);
               this.applyEquipOffset(var1, var5, var3);
               this.applySmoothSwing(var1, var5, var2, var6);
            }
            break;
         case "ToBack":
            float var16 = Mth.sin(Mth.sqrt(var2) * (float) Math.PI);
            var1.translate(0.65F * var5, -0.45F, -0.9F);
            var1.mulPose(Axis.XP.rotationDegrees(50.0F));
            var1.mulPose(Axis.YP.rotationDegrees((-30.0F * (1.0F - var16 * var6) - 30.0F) * var5));
            var1.mulPose(Axis.ZP.rotationDegrees(110.0F * var5));
            break;
         case "DropDown":
            float var15 = (float)Math.sin(var2 * (Math.PI / 2) * 2.0);
            this.applyEquipOffset(var1, var5, 0.0F);
            var1.mulPose(Axis.YP.rotationDegrees(80.0F));
            var1.mulPose(Axis.XP.rotationDegrees(this.dropDownCorner.get().floatValue()));
            var1.mulPose(Axis.XP.rotationDegrees(-this.dropDownSlant.get().floatValue() * var15 * var6));
            break;
         case "Pander":
            float var14 = Mth.sin(var2 * (float) Math.PI);
            float var20 = 1.0F - var3;
            var1.translate(var5 * 0.56F, -0.52F, -0.72F);
            var1.translate((0.3F - var14 * 0.15F) * var5, 0.2F - var20 * 0.12F, -0.15F - var14 * 0.13F);
            var1.mulPose(Axis.YP.rotationDegrees((76.0F - 10.0F * var14) * var5));
            var1.mulPose(Axis.ZP.rotationDegrees((-16.0F - 8.0F * var14) * var5));
            var1.mulPose(Axis.XP.rotationDegrees(-83.0F - 26.0F * var14));
            break;
         case "Slant":
            float var13 = (float)Math.sin(var2 * (Math.PI / 2) * 2.0);
            float var11 = 35.0F * var6;
            var1.translate(var5 * 0.56F, -0.52F, -0.72F);
            var1.translate(0.0F, 0.0F, -0.3F * var13 * var6);
            var1.mulPose(Axis.XP.rotationDegrees(var13 * -var11));
            var1.mulPose(Axis.ZP.rotationDegrees(var13 * var11));
            break;
         case "Mode 2":
            float var10 = Mth.sin(Mth.sqrt(var2) * (float) Math.PI);
            this.applyEquipOffset(var1, var5, 0.0F);
            var1.mulPose(Axis.XP.rotationDegrees(50.0F));
            var1.mulPose(Axis.YP.rotationDegrees(var5 * -60.0F));
            var1.mulPose(Axis.ZP.rotationDegrees(var5 * (110.0F + 20.0F * var6 * var10)));
            break;
         default:
            this.applySmoothSwing(var1, var5, var2, var6);
      }
   }

   private SwingAnimationsModule() {
      super("Swing Animations", "Customizes attack animations", Category.RENDER);
      this.dropDownSlant = this.add(new DoubleSetting("DropDown Slant", 12.0, 1.0, 360.0, 1.0));
      this.swingPower = this.add(new DoubleSetting("Swing Power", 8.0, 1.0, 10.0, 1.0));
      this.transform = this.add(new DoubleSetting("Downward Swing", 0.0, 0.0, 1.0, 0.1));
      this.speed = this.add(new DoubleSetting("Swing Smoothness", 11.0, 1.0, 50.0, 1.0));
      this.onlyWithAura = this.add(new BooleanSetting("Only with AttackAura", false));
      this.onlyDuringHit = this.add(new BooleanSetting("Only During Hit", true));
      this.swapHands = this.add(new BooleanSetting("Swap Hands", false));
      this.eatAnim = this.add(new BooleanSetting("Eating Animation", false));
      this.sourceItemSize = this.add(new DoubleSetting("Mode 18 Item Size", 1.0, 0.5, 1.5, 0.01));
      this.sourceTilt = this.add(new DoubleSetting("Mode 18 Tilt", 6.0, 1.0, 10.0, 1.0));
      this.sourceDuration = this.add(new DoubleSetting("Mode 18 Swing Duration", 12.0, 1.0, 50.0, 1.0));
      this.sourceSmoothing = this.add(new DoubleSetting("Mode 18 Smoothing", 1.0, 0.1, 10.0, 0.1));
      this.hmiSmoothing = this.add(new DoubleSetting("HMI Swing Smoothness", 0.0, 0.0, 1.0, 0.01));
      this.hmiStrength = this.add(new DoubleSetting("HMI Swing Strength", 1.0, 0.1, 2.0, 0.01));
      this.hmiItemSize = this.add(new DoubleSetting("HMI Item Size", 1.0, 0.5, 1.5, 0.01));
      this.hmiChangeSpeed = this.add(new BooleanSetting("HMI Change Swing Speed", false));
      this.hmiDuration = this.add(new DoubleSetting("HMI Swing Duration", 10.0, 1.0, 30.0, 1.0));
      this.show3DOffhand = this.add(new BooleanSetting("Left Hand", false));
      this.swingStrength.visibleWhen(() -> this.isMode(1, 2, 3, 4, 5, 6, 7, 8, 10, 11));
      this.dropDownCorner.visibleWhen(() -> this.animationMode.is("Mode 4"));
      this.dropDownSlant.visibleWhen(() -> this.animationMode.is("Mode 4"));
      this.swingPower.visibleWhen(() -> this.isMode(13, 16, 17));
      this.speed.visibleWhen(this::isLegacyMode);
      this.onlyDuringHit.visibleWhen(this::isLegacyMode);
      this.transform.visibleWhen(() -> this.isMode(12, 13, 14, 15, 16, 17) && !this.onlyDuringHit.get() && !this.swapHands.get());
      this.swapHands.visibleWhen(() -> !this.isHoldMyItemsSelected());
      this.eatAnim.visibleWhen(() -> !this.isHoldMyItemsSelected());
      this.sourceItemSize.visibleWhen(this::isSourceMode);
      this.sourceTilt.visibleWhen(this::isSourceMode);
      this.sourceSmoothing.visibleWhen(this::isSourceMode);
      this.sourceDuration.visibleWhen(this::isSourceMode);
      this.show3DOffhand.visibleWhen(() -> this.animationMode.is("3D"));
      this.hmiSmoothing.visibleWhen(this::isHoldMyItemsSelected);
      this.hmiStrength.visibleWhen(this::isHoldMyItemsSelected);
      this.hmiItemSize.visibleWhen(this::isHoldMyItemsSelected);
      this.hmiChangeSpeed.visibleWhen(this::isHoldMyItemsSelected);
      this.hmiDuration.visibleWhen(() -> this.isHoldMyItemsSelected() && this.hmiChangeSpeed.get());
   }

   public boolean isSelfOffsetMode() {
      if (this.isSourceMode()) {
         return true;
      }

      String var1 = this.resolvedMode();

      for (String var5 : SELF_OFFSET_MODES) {
         if (var5.equalsIgnoreCase(var1)) {
            return true;
         }
      }

      return false;
   }

   public boolean is3DMode() {
      return this.animationMode.is("3D") && this.shouldApplyAnimation();
   }

   public float modifyEquipProgress(HumanoidArm var1, float var2) {
      if (!this.animationMode.is("3D")
         && this.shouldApplyAnimation()
         && !this.shouldUseVanillaMainHand()
         && !this.isSelfOffsetMode()
         && !this.onlyDuringHit.get()) {
         LocalPlayer var3 = Minecraft.getInstance().player;
         return var3 != null && var1 == var3.getMainArm() ? this.transform.get().floatValue() : var2;
      } else {
         return var2;
      }
   }

   public static void captureSwing(float var0, float var1) {
      CAPTURED_SWING.set(var0);
      CAPTURED_EQUIP.set(var1);
   }

   public void applyCustomEatTransform(PoseStack var1, float var2, HumanoidArm var3, ItemStack var4) {
      LocalPlayer var5 = Minecraft.getInstance().player;
      if (var5 != null) {
         float var6 = var5.getUseItemRemainingTicks() - var2 + 1.0F;
         float var7 = var6 / var4.getUseDuration(var5);
         if (var7 < 0.8F) {
            float var8 = Math.abs(Mth.cos(var6 / 4.0F * (float) Math.PI) * 0.005F);
            var1.translate(0.0F, var8, 0.0F);
         }

         float var17 = 1.0F - (float)Math.pow(var7, 27.0);
         int var9 = var3 == HumanoidArm.RIGHT ? 1 : -1;
         float var10 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         ViewModelModule var13 = ViewModelModule.INSTANCE;
         if (var13.shouldApply()) {
            if (var3 == HumanoidArm.RIGHT) {
               var10 = var13.rightX.get().floatValue();
               var11 = var13.rightY.get().floatValue();
               var12 = var13.rightZ.get().floatValue();
            } else {
               var10 = var13.leftX.get().floatValue();
               var11 = var13.leftY.get().floatValue();
               var12 = var13.leftZ.get().floatValue();
            }
         }

         var1.translate(var17 * 0.6F * var9 + var10, var17 * -0.5F + var11, var12);
         var1.mulPose(Axis.YP.rotationDegrees(var9 * var17 * 90.0F));
         var1.mulPose(Axis.XP.rotationDegrees(var17 * 10.0F));
         var1.mulPose(Axis.ZP.rotationDegrees(var9 * var17 * 30.0F));
      }
   }

   private String resolvedMode() {
      String var1 = this.animationMode.get();
      if (var1 != null && !var1.isEmpty()) {
         return switch (var1.toLowerCase(Locale.ROOT)) {
            case "mode 1" -> "Smooth";
            case "mode 2" -> "Static";
            case "mode 3" -> "Down";
            case "mode 4" -> "DropDown";
            case "mode 5" -> "Poke";
            case "mode 6" -> "Feast";
            case "mode 7" -> "ToBack";
            case "mode 8" -> "Block";
            case "mode 9" -> "Pander";
            case "mode 10" -> "Slant";
            case "mode 11" -> "Mode 2";
            case "mode 12" -> "Swipe";
            case "mode 13" -> "Soft";
            case "mode 14" -> "Thrust";
            case "mode 15" -> "Spin";
            case "mode 16" -> "Fade";
            case "mode 17" -> "Mod 11";
            case "selfback", "akrien", "break", "classic", "slash", "punch", "chop" -> "Smooth";
            default -> var1;
         };
      } else {
         return "Smooth";
      }
   }

   public boolean shouldApplyCustomSwing(float var1) {
      return !this.animationMode.is("3D") && this.shouldApplyAnimation() ? this.isSourceMode() || !this.onlyDuringHit.get() || var1 > 0.0F : false;
   }

   public void renderSwordAnimation(PoseStack var1, float var2, float var3, HumanoidArm var4) {
      if (this.isSourceMode()) {
         this.applySourceSwing(var1, var2, var4);
      } else if (this.isSelfOffsetMode()) {
         this.applySelfOffsetSwing(var1, var2, var3, var4);
      } else {
         this.applyOverlaySwing(var1, var2, var4);
      }
   }

   private void applyEquipOffset(PoseStack var1, int var2, float var3) {
      var1.translate(var2 * 0.56F, -0.52F + var3 * -0.6F, -0.72F);
   }

   public float holdMyItemsSwing(float var1) {
      return RecoveredKbClass.smooth(var1, this.hmiSmoothing.get().floatValue());
   }

   public Integer customSwingDuration(InteractionHand var1) {
      if (this.isHoldMyItemsSelected()) {
         return this.shouldApplyAnimation() && this.hmiChangeSpeed.get() ? this.hmiDuration.get().intValue() : null;
      } else if (!this.isSourceMode()) {
         return this.shouldApplyAnimation() && var1 == InteractionHand.MAIN_HAND ? Math.max(1, (int)this.speed.get().floatValue()) : null;
      } else {
         return this.shouldApplyAnimation() && var1 == InteractionHand.MAIN_HAND ? this.sourceDuration.get().intValue() : null;
      }
   }

   private void applySourceSwing(PoseStack var1, float var2, HumanoidArm var3) {
      float var4 = Mth.clamp(2.0F + this.sourceSmoothing.get().floatValue(), 2.1F, 6.0F);
      float var5 = Mth.clamp(var2, 0.0F, 1.0F);
      if (var4 != 3.0F) {
         float var6 = 0.5F - Mth.cos(var5 * (float) Math.PI) * 0.5F;
         var5 = Mth.clamp(Mth.lerp((var4 - 3.0F) / 3.0F, var5, var6), 0.0F, 1.0F);
      }

      float var12 = (float)Math.sin(var5 * Math.PI);
      int var7 = var3 == HumanoidArm.LEFT ? 1 : 0;
      var1.translate(var7 != 0 ? -0.56F : 0.56F, -0.52F, -0.72F);
      if (var7 != 0) {
         var1.scale(-1.0F, 1.0F, 1.0F);
      }

      float var8 = this.sourceItemSize.get().floatValue();
      var1.scale(var8, var8, var8);
      var1.translate(0.0F, 0.2F, 0.0F);
      var1.mulPose(Axis.XP.rotationDegrees(-90.0F));
      var1.mulPose(Axis.ZP.rotationDegrees(85.0F));
      var1.mulPose(Axis.YP.rotationDegrees(-35.0F));
      var1.mulPose(Axis.ZN.rotationDegrees(10.0F - this.sourceTilt.get().floatValue() * 10.0F * var12));
      var1.mulPose(Axis.YP.rotationDegrees(85.0F));
      if (var7 != 0) {
         var1.scale(-1.0F, 1.0F, 1.0F);
      }
   }

   public static float capturedSwing() {
      return CAPTURED_SWING.get();
   }

   public static float capturedEquip() {
      return CAPTURED_EQUIP.get();
   }

   public boolean shouldApplyAnimation() {
      if (!this.isEnabled()) {
         return false;
      } else {
         return !this.onlyWithAura.get()
            ? true
            : SkycoreClient.modules().get(AttackAuraModule.class).map(var0 -> var0.isEnabled() && var0.currentTarget() != null).orElse(false);
      }
   }

   public boolean applyCustomSwing(PoseStack var1, float var2, float var3, HumanoidArm var4) {
      LocalPlayer var5 = Minecraft.getInstance().player;
      if (var5 != null && this.shouldApplyCustomSwing(var2) && (!this.shouldUseVanillaMainHand() || var4 != var5.getMainArm())) {
         HumanoidArm var6 = var5.getMainArm();
         if (this.swapHands.get()) {
            var6 = var6.getOpposite();
         }

         if (var4 != var6) {
            return false;
         }

         this.renderSwordAnimation(var1, var2, var3, var4);
         return true;
      } else {
         return false;
      }
   }

   public boolean shouldUseVanillaMainHand() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      return !this.isHoldMyItemsSelected() && var1 != null && var1.isUsingItem() && var1.getUsedItemHand() == InteractionHand.MAIN_HAND;
   }

   private boolean isLegacyMode() {
      return !this.isSourceMode() && !this.isHoldMyItemsSelected();
   }

   private void applySmoothSwing(PoseStack var1, int var2, float var3, float var4) {
      float var5 = Mth.sin(var3 * var3 * (float) Math.PI);
      var1.translate(0.56F * var2, -0.52F, -0.72F);
      var1.mulPose(Axis.YP.rotationDegrees(var2 * (45.0F + var5 * -20.0F * var4)));
      float var6 = Mth.sin(Mth.sqrt(var3) * (float) Math.PI);
      var1.mulPose(Axis.ZP.rotationDegrees(var2 * var6 * -20.0F * var4));
      var1.mulPose(Axis.XP.rotationDegrees(var6 * -80.0F * var4));
      var1.mulPose(Axis.YP.rotationDegrees(var2 * -45.0F));
   }
}
