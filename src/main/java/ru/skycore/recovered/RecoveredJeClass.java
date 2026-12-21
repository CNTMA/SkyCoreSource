package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.skycore.module.render.SwingAnimationsModule;
import ru.skycore.module.render.ViewModelModule;

public final class RecoveredJeClass {
   private static boolean wasMainSwinging;
   private static boolean wasOffSwinging;
   private static int swingCount;
   private static final RecoveredKqClass MAIN = new RecoveredKqClass();
   private static final RecoveredKqClass OFF = new RecoveredKqClass();
   private static float mainSwing;
   private static float delta;
   private static boolean mainStarted;
   private static Item previousMain = Items.AIR;
   private static float offSwing;
   private static Item previousOff = Items.AIR;
   private static long previousFrame;
   private static boolean offStarted;

   public static void beginFrame() {
      long var0 = System.nanoTime();
      delta = previousFrame == 0L ? 0.0F : Math.min(0.05F, (float)(var0 - previousFrame) / 1.0E9F);
      previousFrame = var0;
      Minecraft var2 = Minecraft.getInstance();
      if (var2.isPaused()) {
         delta = 0.0F;
      }

      int var3 = var2.player != null && var2.player.swinging ? 1 : 0;
      int var4 = var3 != 0 && var2.player.swingingArm == InteractionHand.MAIN_HAND ? 1 : 0;
      int var5 = var3 != 0 && var2.player.swingingArm == InteractionHand.OFF_HAND ? 1 : 0;
      mainStarted = var4 != 0 && !wasMainSwinging;
      offStarted = var5 != 0 && !wasOffSwinging;
      if (mainStarted || offStarted) {
         swingCount++;
      }

      wasMainSwinging = var4 != 0;
      wasOffSwinging = var5 != 0;
   }

   public static void render(
      ItemInHandRenderer var0,
      RecoveredJeClass.ArmRenderer var1,
      RecoveredJeClass.MapRenderer var2,
      AbstractClientPlayer var3,
      float var4,
      float var5,
      InteractionHand var6,
      float var7,
      ItemStack var8,
      float var9,
      PoseStack var10,
      SubmitNodeCollector var11,
      int var12
   ) {
      if (!var3.isScoping()) {
         int var13 = var6 == InteractionHand.MAIN_HAND ? 1 : 0;
         HumanoidArm var14 = var13 != 0 ? var3.getMainArm() : var3.getMainArm().getOpposite();
         int var15 = var14 == HumanoidArm.RIGHT ? 1 : 0;
         int var16 = var15 != 0 ? 1 : -1;
         SwingAnimationsModule var17 = SwingAnimationsModule.INSTANCE;
         var7 = var17.holdMyItemsSwing(var7);
         RecoveredKqClass var18 = var13 != 0 ? MAIN : OFF;
         var18.player = var3;
         var18.item = var8;
         var18.pose = var10;
         var18.collector = var11;
         var18.hand = var6;
         var18.main = var13 != 0;
         var18.right = var15 != 0;
         var18.side = var16;
         var18.light = var12;
         var18.swing = var7;
         var18.equip = var9;
         var18.delta = delta;
         var18.partialTick = var4;
         var18.pitch = var5;
         var18.attackStrength = var17.hmiStrength.get().floatValue();
         if (var13 != 0) {
            mainSwing = var7;
         } else {
            offSwing = var7;
         }

         var18.mainSwing = mainSwing;
         var18.offSwing = offSwing;
         var18.mainSwingStarted = var18.mainEvent = mainStarted;
         var18.offSwingStarted = var18.offEvent = offStarted;
         var18.mainItemChanged = var3.getMainHandItem().getItem() != previousMain;
         var18.offItemChanged = var3.getOffhandItem().getItem() != previousOff;
         var18.usingItem = var3.isUsingItem() && var3.getUsedItemHand() == var6;
         var18.breakingBlock = Minecraft.getInstance().gameMode != null && Minecraft.getInstance().gameMode.isDestroying();
         var10.pushPose();

         try {
            ViewModelModule.INSTANCE.applyHandPosition(var10, var14);
            RecoveredKoClass.apply(var18);
            if (!var8.isEmpty()) {
               var10.translate(0.0, -0.35, 0.2);
            }

            var10.pushPose();

            try {
               RecoveredKnClass.apply(var18);
               if (!var8.isEmpty()) {
                  var10.translate(1.5 * var16, -0.3, -0.6);
                  var10.rotateAround(Axis.XP.rotationDegrees(15.0F), 0.5F * var16, 0.5F, 0.5F);
                  var10.rotateAround(Axis.YP.rotationDegrees(35 * var16), 0.5F * var16, 0.5F, 0.5F);
                  var10.rotateAround(Axis.ZP.rotationDegrees(-65 * var16), 0.5F * var16, 0.5F, 0.5F);
                  var10.scale(0.9F, 0.9F, 0.9F);
               }

               if (!var3.isInvisible()) {
                  var1.render(var10, var11, var12, var14);
               }
            } finally {
               var10.popPose();
            }

            if (!var8.isEmpty()) {
               var10.pushPose();

               try {
                  var18.swing = var7;
                  var10.translate(0.5 * var16, -0.15, -0.85);
                  var10.rotateAround(Axis.XP.rotationDegrees(15.0F), 0.5F, 0.5F, 0.5F);
                  var10.scale(0.9F, 0.9F, 0.9F);
                  RecoveredKsClass.Ф(var18);
                  float var19 = var17.hmiItemSize.get().floatValue();
                  var10.scale(var19, var19, var19);
                  if (var8.has(DataComponents.MAP_ID)) {
                     var10.translate(-0.05F * var16, 0.2F, 0.1F);
                     var10.mulPose(Axis.YP.rotationDegrees(-12 * var16));
                     var2.render(var10, var11, var12, var8);
                  } else {
                     var0.renderItem(
                        var3, var8, var15 != 0 ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, var10, var11, var12
                     );
                  }
               } finally {
                  var10.popPose();
               }
            }

            if (var13 != 0) {
               previousMain = var8.getItem();
            } else {
               previousOff = var8.getItem();
            }
         } finally {
            var10.popPose();
         }
      }
   }

   public static int swingCount() {
      return swingCount;
   }

   private RecoveredJeClass() {
   }

   public interface ArmRenderer {
      void render(PoseStack var1, SubmitNodeCollector var2, int var3, HumanoidArm var4);
   }

   public interface MapRenderer {
      void render(PoseStack var1, SubmitNodeCollector var2, int var3, ItemStack var4);
   }
}
