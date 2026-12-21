package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import ru.skycore.module.render.SwingAnimationsModule;
import ru.skycore.module.render.ViewModelModule;

public final class RecoveredJuClass {
   private RecoveredJuClass.Arms arms;
   private boolean newSwingInProgress;
   public static final RecoveredJuClass INSTANCE = new RecoveredJuClass();
   private ItemInHandRenderer renderer;
   private boolean newSlashReversed;

   public RecoveredJuClass() {
   }

   private void applySlash(ItemStack var1, PoseStack var2, float var3, boolean var4) {
      if (!var1.isEmpty()) {
         this.updateNewSwingState(var3);
         float var5 = var4 ? -1.0F : 1.0F;
         float var6 = var3 < 0.6F ? Mth.sin(Mth.clamp(var3, 0.0F, 0.12506F) * 12.56F) : Mth.sin(Mth.clamp(var3, 0.62532F, 0.75038F) * 12.56F);
         float var7 = this.easeInOutBack(Mth.sin(var3 * (float) Math.PI));
         boolean var8 = var1.is(ItemTags.SWORDS);
         boolean var9 = var1.is(ItemTags.AXES);
         boolean var10 = var1.is(ItemTags.SHOVELS);
         boolean var11 = isTool(var1);
         int var12 = var1.getUseAnimation() == ItemUseAnimation.SPEAR ? 1 : 0;
         int var13 = var1.getUseAnimation() == ItemUseAnimation.BLOCK ? 1 : 0;
         int var14 = !this.newSlashReversed && !var9 && var12 == 0 && var13 == 0 ? 0 : 1;
         if (var14 != 0 && !var10) {
            if (var8 || var9) {
               var2.translate(0.8F * var5 * var6, 0.3F * var6, -0.5F * var7);
               var2.mulPose(Axis.YP.rotationDegrees(15.0F * var6 * var5));
               var2.mulPose(Axis.XN.rotationDegrees(-20.0F * var6));
               var2.mulPose(Axis.ZP.rotationDegrees(-70.0F * var6 * var5));
               var2.mulPose(Axis.XN.rotationDegrees((var8 ? 40.0F : 30.0F) * var7));
            } else if (var12 != 0) {
               var2.translate(0.0, 0.0, 0.45 * var6);
               var2.translate(-0.25 * var5 * var7, -0.35 * var6, -0.6 * var7);
               var2.translate(0.0, 0.1 * var7, 0.0);
               var2.mulPose(Axis.YP.rotationDegrees(15.0F * var6 * var5));
               var2.mulPose(Axis.ZP.rotationDegrees(30.0F * var6 * var5));
            } else if (var11 && var13 == 0) {
               var2.translate(0.1F * var5 * var6, 0.1F * var6, -0.5F * var7);
               var2.mulPose(Axis.XN.rotationDegrees(-30.0F * var6));
               var2.mulPose(Axis.ZP.rotationDegrees(-20.0F * var6 * var5));
               var2.mulPose(Axis.XN.rotationDegrees(40.0F * var7));
            } else if (var13 == 0) {
               var2.translate(0.1F * var5 * var6, 0.1F * var6, -0.1F * var7);
               var2.mulPose(Axis.XN.rotationDegrees(-30.0F * var6));
               var2.mulPose(Axis.ZP.rotationDegrees(-10.0F * var6 * var5));
               var2.mulPose(Axis.XN.rotationDegrees(40.0F * var7));
               var2.mulPose(Axis.YP.rotationDegrees(10.0F * var7 * var5));
            } else {
               var2.translate(0.1F * var5 * var6, 0.1F * var6, -0.2F * var7);
               var2.mulPose(Axis.XN.rotationDegrees(-10.0F * var6));
               var2.mulPose(Axis.ZP.rotationDegrees(-10.0F * var6 * var5));
               var2.mulPose(Axis.XN.rotationDegrees(20.0F * var7));
            }
         } else if (var10) {
            var2.translate(0.0, 0.15 * var6, -0.25 * var6);
            var2.translate(0.0, 0.0, -0.2 * var7);
            var2.mulPose(Axis.YP.rotationDegrees(15.0F * var6));
            var2.mulPose(Axis.XP.rotationDegrees(-35.0F * var6));
            var2.mulPose(Axis.XP.rotationDegrees(30.0F * var7));
         } else if (var8) {
            var2.translate(-0.55F * var5 * var6, -0.8F * var6, -0.77F * var7);
            var2.mulPose(Axis.YP.rotationDegrees(5.0F * var6 * var5));
            var2.mulPose(Axis.XN.rotationDegrees(-30.0F * var6));
            var2.mulPose(Axis.ZP.rotationDegrees(70.0F * var6 * var5));
            var2.mulPose(Axis.XN.rotationDegrees(50.0F * var7));
         } else if (var11) {
            var2.translate(0.1F * var5 * var6, 0.1F * var6, -0.5F * var7);
            var2.mulPose(Axis.XN.rotationDegrees(-30.0F * var6));
            var2.mulPose(Axis.ZP.rotationDegrees(-20.0F * var6 * var5));
            var2.mulPose(Axis.XN.rotationDegrees(40.0F * var7));
         } else {
            var2.translate(0.1F * var5 * var6, 0.1F * var6, -0.1F * var7);
            var2.mulPose(Axis.XN.rotationDegrees(-30.0F * var6));
            var2.mulPose(Axis.ZP.rotationDegrees(-10.0F * var6 * var5));
            var2.mulPose(Axis.XN.rotationDegrees(40.0F * var7));
            var2.mulPose(Axis.YP.rotationDegrees(10.0F * var7 * var5));
         }
      }
   }

   private float getNewModeSwing(float var1) {
      return this.easeInOutBack(Mth.sin(var1 * (float) Math.PI));
   }

   private float easeInOutBack(float var1) {
      float var2 = 1.70158F;
      float var3 = var2 * 1.525F;
      return var1 < 0.5F
         ? (float)(Math.pow(2.0F * var1, 2.0) * ((var3 + 1.0F) * 2.0F * var1 - var3) / 2.0)
         : (float)((Math.pow(2.0F * var1 - 2.0F, 2.0) * ((var3 + 1.0F) * (var1 * 2.0F - 2.0F) + var3) + 2.0) / 2.0);
   }

   private boolean isNewModeThinItem(ItemStack var1) {
      Item var2 = var1.getItem();
      Block var3 = Block.byItem(var2);
      return var2 == Items.STRING
         || var2 == Items.REDSTONE
         || var2 == Items.LEVER
         || var2 == Items.TRIPWIRE_HOOK
         || var3.defaultBlockState().is(BlockTags.RAILS)
         || var3.defaultBlockState().is(BlockTags.CLIMBABLE)
         || var3.defaultBlockState().is(BlockTags.DOORS)
         || var3.defaultBlockState().is(BlockTags.BUTTONS)
         || var3.defaultBlockState().is(BlockTags.PRESSURE_PLATES);
   }

   private boolean isNewModeWeaponLike(ItemStack var1) {
      Item var2 = var1.getItem();
      ItemUseAnimation var3 = var1.getUseAnimation();
      return var1.is(ItemTags.SWORDS)
         || var1.is(ItemTags.AXES)
         || isTool(var1)
         || var1.is(Items.SHIELD)
         || var1.is(Items.TRIDENT)
         || var1.is(Items.FISHING_ROD)
         || var3 == ItemUseAnimation.BOW
         || var3 == ItemUseAnimation.BLOCK
         || var3 == ItemUseAnimation.SPEAR
         || var2 == Items.SHEARS
         || var2 == Items.CARROT_ON_A_STICK
         || var2 == Items.WARPED_FUNGUS_ON_A_STICK;
   }

   private void applyNewModeEatDrinkHandPose(PoseStack var1, HumanoidArm var2, float var3) {
      int var4 = var2 == HumanoidArm.RIGHT ? 1 : -1;
      float var5 = Mth.clamp(var3 / 5.0F, 0.0F, 1.0F);
      float var6 = Mth.sin(var3 / 2.0F * (float) Math.PI) / 10.0F;
      var1.translate(var4, 0.1, 0.3);
      var1.translate(0.2 * var4 * var5, -0.7 * var5, -0.2 * var5);
      var1.translate(0.0, -0.2 * var6, -0.2 * var6);
      var1.translate(0.0, 0.1 * this.easeInOutBack(Mth.sin(var5 * (float) Math.PI)), 0.0);
      var1.mulPose(Axis.YP.rotationDegrees(45.0F * var4));
      var1.mulPose(Axis.ZP.rotationDegrees(-40.0F * var4));
      var1.mulPose(Axis.XP.rotationDegrees(30.0F));
      var1.scale(0.9F, 0.9F, 0.9F);
      var1.mulPose(Axis.YP.rotationDegrees(45.0F * var5 * var4));
   }

   private static boolean isTool(ItemStack var0) {
      return var0.is(ItemTags.AXES) || var0.is(ItemTags.SHOVELS) || var0.is(ItemTags.PICKAXES) || var0.is(ItemTags.HOES);
   }

   private boolean shouldRenderNewModeLeftArm(AbstractClientPlayer var1) {
      SwingAnimationsModule var2 = SwingAnimationsModule.INSTANCE;
      return var2.is3DMode() && var2.show3DOffhand.get() && !var1.isInvisible();
   }

   public boolean render(
      ItemInHandRenderer var1,
      RecoveredJuClass.Arms var2,
      AbstractClientPlayer var3,
      float var4,
      InteractionHand var5,
      float var6,
      ItemStack var7,
      float var8,
      PoseStack var9,
      SubmitNodeCollector var10,
      int var11
   ) {
      if (var3.isScoping()) {
         return false;
      }

      this.renderer = var1;
      this.arms = var2;
      var9.pushPose();

      try {
         ViewModelModule.INSTANCE.applyHandPosition(var9, var5 == InteractionHand.MAIN_HAND ? var3.getMainArm() : var3.getMainArm().getOpposite());
         return this.renderSwordAnimationsNew(var3, var4, var5, var6, var7, var8, var9, var10, var11);
      } finally {
         var9.popPose();
         this.renderer = null;
         this.arms = null;
      }
   }

   private void updateNewSwingState(float var1) {
      int var2 = var1 > 0.01F ? 1 : 0;
      if (var2 != 0 && !this.newSwingInProgress) {
         this.newSlashReversed = !this.newSlashReversed;
      }

      this.newSwingInProgress = var2 != 0;
   }

   private void applyNewModeHandBase(PoseStack var1, float var2, HumanoidArm var3) {
      int var4 = var3 == HumanoidArm.RIGHT ? 1 : -1;
      var1.translate(var4, -var2 * 0.3, 0.3);
      var1.mulPose(Axis.YP.rotationDegrees(45.0F * var4));
      var1.mulPose(Axis.ZP.rotationDegrees(-40.0F * var4));
      var1.mulPose(Axis.XP.rotationDegrees(30.0F));
      var1.scale(0.9F, 0.9F, 0.9F);
   }

   private void applyNewModeBlockHandPose(PoseStack var1, HumanoidArm var2, float var3) {
      int var4 = var2 == HumanoidArm.RIGHT ? 1 : -1;
      float var5 = Mth.clamp(var3 / 4.0F, 0.0F, 1.0F);
      float var6 = Mth.clamp(var3 / 6.0F, 0.0F, 1.0F);
      var1.translate(0.0, -0.2, 0.0);
      var1.translate(var4, 0.0, 0.3);
      var1.translate(0.7 * var5 * var4, 0.0, -1.3 * var5);
      var1.translate(-0.2 * var4 * var6, 0.0, 0.0);
      var1.mulPose(Axis.XP.rotationDegrees(10.0F * Mth.sin(var6 * (float) Math.PI)));
      var1.mulPose(Axis.YP.rotationDegrees(70.0F * var5 * var4));
      var1.mulPose(Axis.YP.rotationDegrees(45.0F * var4));
      var1.mulPose(Axis.ZP.rotationDegrees(-40.0F * var4));
      var1.mulPose(Axis.XP.rotationDegrees(30.0F));
      var1.mulPose(Axis.YP.rotationDegrees(5.0F * var4 * var5));
      var1.mulPose(Axis.XP.rotationDegrees(-10.0F * var5));
      var1.translate(0.0, 0.0, -0.2 * var5);
      var1.scale(0.9F, 0.9F, 0.9F);
   }

   private boolean isNewModeTorch(ItemStack var1) {
      Item var2 = var1.getItem();
      return var2 == Items.TORCH || var2 == Items.SOUL_TORCH || var2 == Items.REDSTONE_TORCH;
   }

   private boolean renderSwordAnimationsNew(
      AbstractClientPlayer var1, float var2, InteractionHand var3, float var4, ItemStack var5, float var6, PoseStack var7, SubmitNodeCollector var8, int var9
   ) {
      SwingAnimationsModule var10 = SwingAnimationsModule.INSTANCE;
      if (!var10.is3DMode() || var1.isAutoSpinAttack()) {
         return false;
      }

      if (var3 == InteractionHand.OFF_HAND) {
         return this.renderNewModeOffhand(var1, var2, var4, var5, var6, var7, var8, var9);
      }

      if (var5.isEmpty()) {
         return this.renderNewModeEmptyHand(var1, var1.getMainArm(), var4, var6, var7, var8, var9);
      }

      if (!var5.has(DataComponents.MAP_ID) && !var5.is(Items.CROSSBOW)) {
         HumanoidArm var11 = var1.getMainArm();
         if (var11 == HumanoidArm.RIGHT) {
            boolean var13 = true;
         } else {
            boolean var141 = false;
         }

         int var13 = var1.isUsingItem() && var1.getUseItemRemainingTicks() > 0 && var1.getUsedItemHand() == var3 ? 1 : 0;
         if (var13 != 0) {
            float var14 = var5.getUseDuration(var1) - (var1.getUseItemRemainingTicks() - var2 + 1.0F);
            switch (var5.getUseAnimation()) {
               case EAT:
               case DRINK:
                  this.applyNewModeEatDrinkHandPose(var7, var11, var14);
                  this.renderNewModeArm(var7, var8, var9, var11, 0.0F, var4);
                  break;
               case BLOCK:
                  this.applyNewModeBlockHandPose(var7, var11, var14);
                  this.renderNewModeArm(var7, var8, var9, var11, 0.0F, var4);
                  break;
               default:
                  return false;
            }
         } else {
            this.applySlash(var5, var7, var4, var11 == HumanoidArm.LEFT);
            this.applyNewModeHandBase(var7, var6, var11);
            this.renderNewModeArm(var7, var8, var9, var11, 0.0F, 0.0F);
         }

         this.applyNewModeCommonItemAnchor(var7, var11);
         this.applyNewModeItemPose(var7, var11, var5);
         this.renderer
            .renderItem(
               var1,
               var5,
               var11 == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
               var7,
               var8,
               var9
            );
         return true;
      } else {
         return false;
      }
   }

   private boolean renderNewModeEmptyHand(
      AbstractClientPlayer var1, HumanoidArm var2, float var3, float var4, PoseStack var5, SubmitNodeCollector var6, int var7
   ) {
      if (var1.isInvisible()) {
         return false;
      }

      int var8 = var2 == HumanoidArm.RIGHT ? 1 : -1;
      int var9 = var1.isSwimming() || var1.isVisuallySwimming() || !var1.onGround() && var1.onClimbable() ? 1 : 0;
      if (var2 == HumanoidArm.LEFT) {
         float var15 = this.getNewModeSwingRot(var3);
         float var16 = this.getNewModeSwing(var3);
         if (var9 != 0) {
            this.applyNewModeHandBase(var5, var4, var2);
            var5.translate(0.05, -0.08, -0.1);
            var5.mulPose(Axis.YP.rotationDegrees(12.0F));
         } else {
            var5.translate(-0.1, -0.08 - var4 * 0.05, -0.12);
            var5.translate(-0.03 * var16, 0.04 * var15, -0.05 * var16);
            var5.mulPose(Axis.YP.rotationDegrees(18.0F));
            var5.mulPose(Axis.ZP.rotationDegrees(-10.0F));
            var5.mulPose(Axis.XP.rotationDegrees(-12.0F));
            var5.mulPose(Axis.YP.rotationDegrees(8.0F * var16));
            var5.mulPose(Axis.XP.rotationDegrees(-6.0F * var15));
         }

         this.renderNewModeArm(var5, var6, var7, var2, var4 * 0.35F, 0.0F);
         return true;
      } else {
         if (var9 != 0) {
            this.applyNewModeHandBase(var5, var4, var2);
         } else {
            float var10 = this.getNewModeSwingRot(var3);
            float var11 = this.getNewModeSwing(var3);
            var5.translate(0.0, 0.2 * var10, 0.15 * var10);
            var5.translate(0.1 * var8 * var11, 0.15 * var11, -0.45 * var11);
            var5.mulPose(Axis.YP.rotationDegrees(35.0F * var11 * var8));
            var5.mulPose(Axis.XP.rotationDegrees(-30.0F * var11));
            var5.mulPose(Axis.YP.rotationDegrees(-10.0F * var10 * var8));
            var5.mulPose(Axis.XP.rotationDegrees(10.0F * var10));
         }

         this.renderNewModeArm(var5, var6, var7, var2, 0.0F, 0.0F);
         return true;
      }
   }

   private void applyNewModeCommonItemAnchor(PoseStack var1, HumanoidArm var2) {
      int var3 = var2 == HumanoidArm.RIGHT ? 1 : -1;
      var1.translate(-0.3 * var3, 0.65, -0.1);
      var1.mulPose(Axis.YP.rotationDegrees(-65.0F * var3));
      var1.mulPose(Axis.XP.rotationDegrees(10.0F));
   }

   private float getNewModeSwingRot(float var1) {
      return var1 < 0.6F ? Mth.sin(Mth.clamp(var1, 0.0F, 0.12506F) * 12.56F) : Mth.sin(Mth.clamp(var1, 0.62532F, 0.75038F) * 12.56F);
   }

   private boolean isNewModeSmallItem(ItemStack var1) {
      Item var2 = var1.getItem();
      return var1.has(DataComponents.FOOD) || var2 instanceof BucketItem || !this.isNewModeWeaponLike(var1) && !(var2 instanceof BlockItem);
   }

   private void renderNewModeArm(PoseStack var1, SubmitNodeCollector var2, int var3, HumanoidArm var4, float var5, float var6) {
      this.arms.render(var1, var2, var3, var5, var6, var4);
   }

   private boolean renderNewModeOffhand(
      AbstractClientPlayer var1, float var2, float var3, ItemStack var4, float var5, PoseStack var6, SubmitNodeCollector var7, int var8
   ) {
      if (!this.shouldRenderNewModeLeftArm(var1)) {
         return false;
      }

      HumanoidArm var9 = var1.getMainArm().getOpposite();
      int var10 = var1.isUsingItem() && var1.getUseItemRemainingTicks() > 0 && var1.getUsedItemHand() == InteractionHand.OFF_HAND ? 1 : 0;
      if (var4.isEmpty()) {
         return this.renderNewModeEmptyHand(var1, var9, var3, var5, var6, var7, var8);
      }

      if (!var4.has(DataComponents.MAP_ID) && !var4.is(Items.CROSSBOW)) {
         if (var10 != 0) {
            float var11 = var4.getUseDuration(var1) - (var1.getUseItemRemainingTicks() - var2 + 1.0F);
            switch (var4.getUseAnimation()) {
               case EAT:
               case DRINK:
                  this.applyNewModeEatDrinkHandPose(var6, var9, var11);
                  this.renderNewModeArm(var6, var7, var8, var9, 0.0F, var3);
                  break;
               case BLOCK:
                  this.applyNewModeBlockHandPose(var6, var9, var11);
                  this.renderNewModeArm(var6, var7, var8, var9, 0.0F, var3);
                  break;
               default:
                  this.applyNewModeHandBase(var6, var5, var9);
                  this.renderNewModeArm(var6, var7, var8, var9, 0.0F, 0.0F);
            }
         } else {
            this.applyNewModeHandBase(var6, var5, var9);
            this.renderNewModeArm(var6, var7, var8, var9, 0.0F, 0.0F);
         }

         this.applyNewModeCommonItemAnchor(var6, var9);
         this.applyNewModeItemPose(var6, var9, var4);
         this.renderer
            .renderItem(
               var1, var4, var9 == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, var6, var7, var8
            );
         return true;
      } else {
         return false;
      }
   }

   private void applyNewModeItemPose(PoseStack var1, HumanoidArm var2, ItemStack var3) {
      int var4 = var2 == HumanoidArm.RIGHT ? 1 : -1;
      if (this.isNewModeTorch(var3)) {
         var1.scale(1.5F, 1.5F, 1.5F);
         var1.mulPose(Axis.YN.rotationDegrees(25.0F * var4));
         var1.mulPose(Axis.XP.rotationDegrees(5.0F));
         var1.mulPose(Axis.ZP.rotationDegrees(75.0F * var4));
         var1.translate(0.2 * var4, 0.2, 0.05);
      } else if (this.isNewModeSmallItem(var3)) {
         var1.mulPose(Axis.YN.rotationDegrees(5.0F * var4));
         var1.mulPose(Axis.XP.rotationDegrees(15.0F));
         var1.mulPose(Axis.ZP.rotationDegrees(75.0F * var4));
         var1.translate(0.0, -0.05, -0.1);
         var1.scale(0.7F, 0.7F, 0.7F);
      } else if (this.isNewModeThinItem(var3)) {
         var1.translate(0.0, 0.0, -0.1);
         var1.mulPose(Axis.YN.rotationDegrees(5.0F * var4));
         var1.mulPose(Axis.XP.rotationDegrees(15.0F));
         var1.mulPose(Axis.ZP.rotationDegrees(75.0F * var4));
      } else if (var3.getItem() instanceof BlockItem) {
         var1.mulPose(Axis.YN.rotationDegrees(25.0F * var4));
         var1.mulPose(Axis.XP.rotationDegrees(5.0F));
         var1.mulPose(Axis.ZP.rotationDegrees(75.0F * var4));
         var1.translate(0.2 * var4, 0.2, 0.05);
      } else if (var3.getUseAnimation() == ItemUseAnimation.BLOCK) {
         var1.mulPose(Axis.ZP.rotationDegrees(160.0F * var4));
         var1.mulPose(Axis.YP.rotationDegrees(-60.0F * var4));
         var1.mulPose(Axis.XP.rotationDegrees(-70.0F));
         var1.scale(0.75F, 0.75F, 0.75F);
         var1.translate(0.15 * var4, var2 == HumanoidArm.RIGHT ? 0.35 : 0.45, var2 == HumanoidArm.RIGHT ? -0.15 : -0.1);
         var1.translate(0.17 * var4, 0.0, 0.3);
         var1.mulPose(Axis.YP.rotationDegrees(-90.0F * var4));
      } else {
         if (var3.getUseAnimation() == ItemUseAnimation.SPEAR) {
            var1.mulPose(Axis.YN.rotationDegrees(75.0F * var4));
            var1.mulPose(Axis.XP.rotationDegrees(90.0F));
            var1.mulPose(Axis.ZP.rotationDegrees(45.0F * var4));
            var1.translate(-0.3 * var4, 0.0, 0.0);
         } else {
            var1.mulPose(Axis.YN.rotationDegrees(75.0F * var4));
            var1.mulPose(Axis.XP.rotationDegrees(70.0F));
            var1.mulPose(Axis.ZP.rotationDegrees(45.0F * var4));
         }

         var1.scale(1.2F, 1.2F, 1.2F);
         if (var3.getUseAnimation() == ItemUseAnimation.BOW) {
            var1.translate(-0.1 * var4, -0.2, 0.0);
         }
      }
   }

   @FunctionalInterface
   public interface Arms {
      void render(PoseStack var1, SubmitNodeCollector var2, int var3, float var4, float var5, HumanoidArm var6);
   }
}
