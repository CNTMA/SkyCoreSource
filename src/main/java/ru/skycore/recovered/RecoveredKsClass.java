package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.Items;

public final class RecoveredKsClass {
   public RecoveredKsClass() {
   }

   public static void Ф(RecoveredKqClass var0) {
      RecoveredKmClass var8 = RecoveredKmClass.I;
      AbstractClientPlayer var9 = var0.player;
      if (var9 != null) {
         PoseStack var10 = var0.pose;
         String var11 = RecoveredKtClass.kind(var0.item);
         double var12 = var0.right ? 1.0 : -1.0;
         var8.Iа = var8.Iа + RecoveredKvClass.тк(var8.IЮ * 4.14) * var8.Р3 * var0.delta * 30.0;
         var8.Iа = var8.Iа - 0.04 * var8.IД * var0.delta * 30.0;
         var8.Iа = var8.Iа * RecoveredKvClass.ъ(0.85, var0.delta * 30.0F);
         var8.IД = var8.IД + var8.Iа * var0.delta * 30.0;
         var8.IO = var8.IO + RecoveredKvClass.тк(var8.Iщ * 4.14) * var8.Ря * var0.delta * 30.0;
         var8.IO = var8.IO - 0.04 * var8.IЯ * var0.delta * 30.0;
         var8.IO = var8.IO * RecoveredKvClass.ъ(0.85, var0.delta * 30.0F);
         var8.IЯ = var8.IЯ + var8.IO * var0.delta * 30.0;
         double var14 = RecoveredKtClass.kind(RecoveredKuClass.mainhand(var9)).equals("spear") ? 1.0 : 0.0;
         double var16 = RecoveredKtClass.kind(RecoveredKuClass.offhand(var9)).equals("spear") ? 1.0 : 0.0;
         double var18 = var0.main ? var8.IМ : var8.Iп;
         double var20 = var0.main ? var8.IТ : var8.I必;
         double var22 = var0.main ? var8.Iо : var8.Iы;
         double var24 = var0.main ? var8.Iь : var8.Iв;
         double var26 = var0.main ? RecoveredKpClass.П(var8.IЖ) : var8.Iк;
         var8.Iи = var8.Iи
            + (
                  RecoveredKuClass.speed(var9) * 22.0 * var8.I5 * -1.0
                     - RecoveredKvClass.тк(var0.mainSwing * 3.14) * 8.0
                     + var8.Iб * 3.0
                     + RecoveredKvClass.тк(var8.IЬ * 3.14) * 0.3
                     + (RecoveredKuClass.pitch(var9) - var8.I_)
               )
               * 0.15
               * var0.delta
               * 30.0;
         if (var11.equals("block") && var0.main && !RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
            var8.Iи = var8.Iи + 10.0 * RecoveredKvClass.тк(var8.Рй * 3.14) * 0.15 * var0.delta * 30.0;
            var8.Iи = var8.Iи + 12.0 * RecoveredKvClass.тк(var8.Iц * 3.14) * 0.15 * var0.delta * 30.0;
         }

         var8.Iи = var8.Iи
            + (
                  -20.0 * RecoveredKvClass.тк(var8.IТ * 3.14) * var8.IМ
                     + 20.0 * RecoveredKvClass.тк(var8.Iо * 3.14) * var8.IМ
                     + 12.0 * RecoveredKvClass.тк(var8.Рн * 3.14)
                     + 15.0 * RecoveredKvClass.тк(var8.IМ * 3.14)
                     + -10.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(RecoveredKpClass.й(var8.IЖ) * 6.28), 0.0, 1.0)
                     + 40.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(RecoveredKvClass.ж(var8.Iь * 1.5 * var14, 0.0, 1.0) * 6.28), 0.0, 1.0)
               )
               * 0.15
               * var0.delta
               * 30.0;
         var8.Iи = var8.Iи - 0.04 * var8.РЩ * var0.delta * 30.0;
         var8.Iи = var8.Iи * RecoveredKvClass.ъ(0.85, var0.delta * 30.0F);
         var8.РЩ = var8.РЩ + var8.Iи * var0.delta * 30.0;
         var8.I弟 = var8.I弟
            + (
                  RecoveredKvClass.тк(var8.IФ) * 3.0 * var8.I5
                     + RecoveredKvClass.тк(var0.mainSwing * 3.14) * 8.0
                     + RecoveredKvClass.тк(var8.Iъ * var8.Рж) * 3.0
                     + RecoveredKvClass.тк(var8.Iь * 6.28) * 3.0
                     + RecoveredKuClass.yaw(var9)
                     - var8.Iю
               )
               * 0.15
               * var0.delta
               * 30.0;
         var8.I弟 = var8.I弟 - 0.04 * var8.Р0 * var0.delta * 30.0;
         var8.I弟 = var8.I弟 * RecoveredKvClass.ъ(0.85, var0.delta * 30.0F);
         var8.Р0 = var8.Р0 + var8.I弟 * var0.delta * 30.0;
         var8.IХ = var8.IХ
            + (
                  RecoveredKuClass.speed(var9) * 22.0 * var8.I5 * -1.0
                     - RecoveredKvClass.тк(var0.offSwing * 3.14) * 8.0
                     + var8.Iб * 3.0
                     + RecoveredKvClass.тк(var8.IЬ * 3.14) * 0.3
                     + (RecoveredKuClass.pitch(var9) - var8.I_)
               )
               * 0.15
               * var0.delta
               * 30.0;
         if (var11.equals("block") && !var0.main && !RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
            var8.IХ = var8.IХ + 10.0 * RecoveredKvClass.тк(var8.Рй * 3.14) * 0.15 * var0.delta * 30.0;
            var8.IХ = var8.IХ + 12.0 * RecoveredKvClass.тк(var8.Iэ * 3.14) * 0.15 * var0.delta * 30.0;
         }

         var8.IХ = var8.IХ
            + (
                  -20.0 * RecoveredKvClass.тк(var8.I必 * 3.14) * var8.Iп
                     + 20.0 * RecoveredKvClass.тк(var8.Iы * 3.14) * var8.Iп
                     + 15.0 * RecoveredKvClass.тк(var8.Iп * 3.14)
                     + 40.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(RecoveredKvClass.ж(var8.Iв * 1.5 * var16, 0.0, 1.0) * 6.28), 0.0, 1.0)
               )
               * 0.15
               * var0.delta
               * 30.0;
         var8.IХ = var8.IХ - 0.04 * var8.Р衣 * var0.delta * 30.0;
         var8.IХ = var8.IХ * RecoveredKvClass.ъ(0.85, var0.delta * 30.0F);
         var8.Р衣 = var8.Р衣 + var8.IХ * var0.delta * 30.0;
         var8.Iф = var8.Iф
            + (
                  RecoveredKvClass.тк(var8.IФ) * 3.0 * var8.I5
                     + RecoveredKvClass.тк(var0.offSwing * 3.14) * 8.0
                     + RecoveredKvClass.тк(var8.Iъ * var8.Рж) * 3.0
                     + RecoveredKvClass.тк(var8.Iв * 6.28) * 3.0
                     + RecoveredKuClass.yaw(var9)
                     - var8.Iю
               )
               * 0.15
               * var0.delta
               * 30.0;
         var8.Iф = var8.Iф - 0.04 * var8.Р2 * var0.delta * 30.0;
         var8.Iф = var8.Iф * RecoveredKvClass.ъ(0.85, var0.delta * 30.0F);
         var8.Р2 = var8.Р2 + var8.Iф * var0.delta * 30.0;
         double var28 = var0.main ? var8.Р0 : var8.Р2;
         double var30 = var0.main ? var8.РЩ : var8.Р衣;
         var0.swing = RecoveredKtClass.西(var0.item, RecoveredKrClass.I) ? (float)RecoveredKxClass.m_48(var0.swing) : (float)RecoveredKxClass.m_4_(var0.swing);
         double var32 = var0.swing < 0.70016
            ? RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.0, 0.308) * 5.1)
            : RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.70016, 1.0) * 5.1 - 2.0);
         double var34 = var0.swing < 0.65245
            ? RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.0, 0.16675) * 3.14 * 3.0)
            : RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.65245, 1.0) * 4.4 - 1.3);
         var32 = var32 * var32 * var32;
         double var36 = RecoveredKvClass.ж(RecoveredKvClass.тк(var0.swing * 4.78), 0.0, 1.0);
         double var38 = RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.16561, 0.49422) * 4.78 * 2.0 + 4.7);
         double var40 = RecoveredKvClass.тк(var0.swing * 3.14);
         double var42 = RecoveredKvClass.ж(RecoveredKvClass.тк(var0.swing * 6.28), 0.0, 1.0);
         double var44 = RecoveredKvClass.тк(var0.swing * 6.28);
         double var46 = var0.swing < 0.65594
            ? RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.16561, 0.32991) * 4.78 * 2.0 + 4.7)
            : RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.65594, 0.82025) * 4.78 * 2.0 - 4.7);
         var32 *= var0.attackStrength;
         var34 *= var0.attackStrength;
         var36 *= var0.attackStrength;
         var38 *= var0.attackStrength;
         var40 *= var0.attackStrength;
         var42 *= var0.attackStrength;
         var44 *= var0.attackStrength;
         var46 *= var0.attackStrength;
         if (var11.equals("spear")) {
            RecoveredKvClass.Э(var10, 180.0 * var12);
            RecoveredKvClass.Э(var10, -180.0 * RecoveredKpClass.Ц(RecoveredKvClass.ж(var24 * 2.0, 0.0, 1.0)) * var12);
            RecoveredKvClass.з(var10, -0.2 * RecoveredKpClass.П(RecoveredKpClass.Ц(var18 * 0.8)));
            RecoveredKvClass.л(var10, -0.05 * RecoveredKpClass.Ц(var20));
            RecoveredKvClass.rotateX(var10, -70.0 * RecoveredKpClass.Ц(var18 * 0.8));
            RecoveredKvClass.rotateX(var10, -8.0 * RecoveredKpClass.Ц(var20));
            RecoveredKvClass.И(var10, 60.0 * RecoveredKpClass.Ц(var18 * 0.8) * var12);
            RecoveredKvClass.И(var10, -30.0 * RecoveredKpClass.Ц(var20) * var12);
            RecoveredKvClass.И(var10, -60.0 * RecoveredKpClass.m_4(var22) * var22 * var12);
            RecoveredKvClass.л(var10, -0.25 * RecoveredKvClass.ж(RecoveredKvClass.тк(RecoveredKpClass.П(var26) * 6.28), 0.0, 1.0));
         }

         if (!var11.equals("block") && !var11.equals("crossbow") || RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
            RecoveredKvClass.з(var10, -0.05 * var32);
            RecoveredKvClass.л(var10, -0.05 * var32);
            RecoveredKvClass.rotateX(var10, 10.0 * var32);
            RecoveredKvClass.rotateX(var10, -30.0 * var32);
            RecoveredKvClass.rotateX(var10, -10.0 * var38);
            if (!RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
               if (!var11.equals("trident") && !var11.equals("spear")) {
                  RecoveredKvClass.з(var10, -0.05 * var32);
                  RecoveredKvClass.л(var10, -0.05 * var32);
                  RecoveredKvClass.rotateX(var10, -10.0 * var32);
                  RecoveredKvClass.rotateX(var10, -25.0 * var38);
               } else {
                  RecoveredKvClass.з(var10, -0.1 * var32);
                  RecoveredKvClass.л(var10, -0.05 * var32);
                  if (var11.equals("spear")) {
                     RecoveredKvClass.л(var10, -0.15 * var38);
                     RecoveredKvClass.rotateX(var10, -5.0 * var38);
                  }

                  RecoveredKvClass.rotateX(var10, -10.0 * var32);
                  RecoveredKvClass.rotateX(var10, -15.0 * var38);
                  if (var11.equals("trident")) {
                     RecoveredKvClass.rotateX(var10, -45.0 * var40);
                  } else {
                     RecoveredKvClass.rotateX(var10, -45.0 * var34);
                  }

                  RecoveredKvClass.л(var10, 0.05 * var38);
                  RecoveredKvClass.л(var10, 0.3 * var40);
               }
            }

            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.ц)) {
               RecoveredKvClass.л(var10, 0.12 * var34);
               RecoveredKvClass.з(var10, 0.05 * var34);
               RecoveredKvClass.rotateX(var10, 10.0 * var34);
               RecoveredKvClass.rotateX(var10, -30.0 * var40);
               RecoveredKvClass.rotateX(var10, 20.0 * var32);
               RecoveredKvClass.rotateX(var10, 10.0 * var46);
            }

            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
               var36 = RecoveredKvClass.тк(var0.swing * 3.14) * var0.attackStrength;
               RecoveredKvClass.л(var10, -0.1 * RecoveredKpClass.Ц(var36));
               if (RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
                  RecoveredKvClass.rotateX(var10, -60.0 * RecoveredKpClass.Ц(var36));
               } else {
                  RecoveredKvClass.rotateX(var10, -30.0 * RecoveredKpClass.Ц(var36));
               }
            }

            if (var11.equals("bow")) {
               RecoveredKvClass.Ъ(var10, -0.065 * var12);
            }
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.Ь)) {
            RecoveredKvClass.з(var10, 0.2);
            RecoveredKvClass.л(var10, 180.0 * var12, -0.15 * var12, -0.4, 0.0);
         }

         if (!RecoveredKtClass.西(var0.item, Items.BELL)
            && !RecoveredKtClass.И(var0.item)
            && !RecoveredKtClass.西(var0.item, Items.END_CRYSTAL)
            && !RecoveredKtClass.西(var0.item, RecoveredKrClass.э)
            && !RecoveredKtClass.西(var0.item, Items.PINK_PETALS)
            && !RecoveredKtClass.西(var0.item, Items.LEAF_LITTER)
            && !RecoveredKtClass.西(var0.item, Items.WILDFLOWERS)) {
            if (RecoveredKtClass.西(var0.item, Items.PAINTING) || RecoveredKtClass.西(var0.item, Items.ITEM_FRAME)) {
               var0.swing = 0.0F;
               RecoveredKvClass.rotateX(var10, -25.0);
               RecoveredKvClass.л(var10, -0.65);
               RecoveredKvClass.Ъ(var10, RecoveredKvClass.ж(RecoveredKuClass.pitch(var9) / 2.5, -25.0, 90.0) + var30, 0.0, 0.45, 0.0);
               RecoveredKvClass.з(var10, var28 * -1.0, 0.0, 0.55, 0.0);
            } else if (RecoveredKtClass.ь(var0.item)) {
               RecoveredKvClass.л(var10, -0.025);
               RecoveredKvClass.з(var10, -0.025);
               RecoveredKvClass.rotateX(var10, -5.0);
            } else {
               if (!RecoveredKtClass.ь(var0.item) && !RecoveredKtClass.empty(var0.item) && var11.equals("none") && !var11.equals("crossbow")) {
                  if (!RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч) && !RecoveredKtClass.西(var0.item, Items.MACE)) {
                     RecoveredKvClass.Ъ(var10, -20.0 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) + var30 * 0.05, 0.3 * var12, -0.4, 0.0);
                  } else {
                     double var6 = RecoveredKtClass.西(var0.item, Items.MACE) ? 0.2 : 0.15;
                     RecoveredKvClass.Ъ(var10, -20.0 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) + var30 * var6, 0.3 * var12, -0.3, 0.0);
                  }
               }

               if ((RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч) || RecoveredKtClass.西(var0.item, Items.MACE)) && !var11.equals("crossbow")) {
                  RecoveredKvClass.Ъ(var10, RecoveredKuClass.pitch(var9) * -0.05 + var30 * 0.2, 0.0, -0.2, 0.0);
               } else if (!var11.equals("crossbow")) {
                  RecoveredKvClass.Ъ(var10, RecoveredKuClass.pitch(var9) * -0.025 + var30 * 0.1, 0.0, -0.2, 0.0);
               }
            }
         } else {
            if (!RecoveredKtClass.西(var0.item, Items.END_CRYSTAL)) {
               RecoveredKvClass.л(var10, -0.62);
            }

            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.э)) {
               RecoveredKvClass.л(var10, -0.07);
            }

            if (!RecoveredKtClass.西(var0.item, Items.PINK_PETALS)
               && !RecoveredKtClass.西(var0.item, Items.LEAF_LITTER)
               && !RecoveredKtClass.西(var0.item, Items.WILDFLOWERS)) {
               RecoveredKvClass.з(var10, 0.2);
               RecoveredKvClass.rotateX(var10, -25.0);
            } else {
               RecoveredKvClass.л(var10, 0.4);
               RecoveredKvClass.rotateX(var10, -70.0);
            }

            if (RecoveredKtClass.西(var0.item, Items.PINK_PETALS)
               || RecoveredKtClass.西(var0.item, Items.WILDFLOWERS)
               || RecoveredKtClass.西(var0.item, Items.LEAF_LITTER)) {
               RecoveredKvClass.Ъ(var10, RecoveredKvClass.ж(RecoveredKuClass.pitch(var9) / 2.5, -20.0, 90.0) + var30 + var28 * 0.5, 0.0, -0.13, 0.0);
            }

            if (RecoveredKtClass.西(var0.item, Items.BELL) || RecoveredKtClass.И(var0.item) || RecoveredKtClass.西(var0.item, Items.END_CRYSTAL)) {
               if (RecoveredKtClass.西(var0.item, Items.END_CRYSTAL)) {
                  RecoveredKvClass.л(
                     var10,
                     1.0 + 0.01 * RecoveredKvClass.тк(var8.IО * 15.0),
                     1.0 + 0.01 * RecoveredKvClass.тк(var8.IО * 15.0),
                     1.0 + 0.01 * RecoveredKvClass.тк(var8.IО * 8.0)
                  );
                  RecoveredKvClass.л(var10, 0.03 * RecoveredKvClass.тк(var8.IО * 2.0));
                  RecoveredKvClass.л(var10, 0.25);
                  RecoveredKvClass.л(var10, var30 / 150.0);
                  RecoveredKvClass.Ъ(var10, var28 / 150.0 * var12 * -1.0);
                  RecoveredKvClass.Э(var10, 5.0 * RecoveredKvClass.тк(var8.IО));
                  RecoveredKvClass.л(var10, 0.7, 0.7, 0.7);
               } else if (RecoveredKtClass.西(var0.item, Items.BELL)) {
                  RecoveredKvClass.Ъ(var10, 0.15 * var12);
                  RecoveredKvClass.л(var10, -0.05);
                  RecoveredKvClass.з(var10, -0.1);
                  RecoveredKvClass.л(var10, 1.2, 1.2, 1.2);
                  RecoveredKvClass.Ъ(var10, RecoveredKvClass.ж(RecoveredKuClass.pitch(var9) / 2.5, -20.0, 90.0) + var30, -0.1 * var12, 0.4, 0.1);
                  RecoveredKvClass.з(var10, var28 * -1.0, -0.1 * var12, 0.4, 0.1);
               } else {
                  RecoveredKvClass.Ъ(var10, RecoveredKvClass.ж(RecoveredKuClass.pitch(var9) / 2.5, -20.0, 90.0) + var30, 0.0, 0.4, 0.0);
                  RecoveredKvClass.з(var10, var28 * -1.0, 0.0, 0.4, 0.0);
               }
            }

            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.э)) {
               RecoveredKvClass.Ъ(var10, RecoveredKvClass.ж(RecoveredKuClass.pitch(var9) / 2.5, -35.0, 90.0) + var30, 0.0, 0.55, 0.0);
               RecoveredKvClass.з(var10, var28 * -1.0, 0.0, 0.55, 0.0);
            }
         }

         if ((var11.equals("drink") || var11.equals("eat") || var11.equals("toot_horn")) && var0.main) {
            RecoveredKvClass.Ъ(var10, 0.02 * var12 * var8.IЗ);
            RecoveredKvClass.з(var10, -0.05 * var8.IЗ);
            if (var11.equals("eat") || var11.equals("toot_horn")) {
               RecoveredKvClass.rotateX(var10, -23.0 * var8.IЗ * var8.IЗ);
               RecoveredKvClass.Э(var10, -12.0 * var12 * var8.IЗ * var8.IЗ);
            }

            RecoveredKvClass.И(var10, -50.0 * var12 * var8.IЗ * var8.IЗ);
            if (var11.equals("drink")) {
               RecoveredKvClass.rotateX(var10, 15.0 * var8.IЗ * var8.IЗ);
            }
         }

         if ((var11.equals("drink") || var11.equals("eat") || var11.equals("toot_horn")) && !var0.main) {
            RecoveredKvClass.Ъ(var10, 0.02 * var12 * var8.Iг);
            RecoveredKvClass.з(var10, -0.05 * var8.Iг);
            if (var11.equals("eat") || var11.equals("toot_horn")) {
               RecoveredKvClass.rotateX(var10, -23.0 * var8.Iг * var8.Iг);
               RecoveredKvClass.Э(var10, -12.0 * var12 * var8.Iг * var8.Iг);
            }

            RecoveredKvClass.И(var10, -50.0 * var12 * var8.Iг * var8.Iг);
            if (var11.equals("drink")) {
               RecoveredKvClass.rotateX(var10, 15.0 * var8.Iг * var8.Iг);
            }
         }

         if (var11.equals("brush") && var0.main) {
            RecoveredKvClass.з(var10, -0.03 * RecoveredKpClass.Ц(var8.Р3));
            RecoveredKvClass.rotateX(var10, -30.0 * RecoveredKpClass.Ц(var8.Р3));
            RecoveredKvClass.Э(var10, 15.0 * var12 * RecoveredKvClass.тк((var8.IЮ - 0.5) * 4.14) * RecoveredKpClass.Ц(var8.Р3));
            RecoveredKvClass.Э(var10, var12 * var8.IД);
         }

         if (var11.equals("brush") && !var0.main) {
            RecoveredKvClass.з(var10, -0.03 * RecoveredKpClass.Ц(var8.Ря));
            RecoveredKvClass.rotateX(var10, -30.0 * RecoveredKpClass.Ц(var8.Ря));
            RecoveredKvClass.Э(var10, 15.0 * var12 * RecoveredKvClass.тк((var8.Iщ - 0.5) * 4.14) * RecoveredKpClass.Ц(var8.Ря));
            RecoveredKvClass.Э(var10, var12 * var8.IЯ);
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.doors)) {
            RecoveredKvClass.Ъ(var10, 0.1 * var12);
            RecoveredKvClass.з(var10, 0.25);
            RecoveredKvClass.л(var10, -0.35);
            RecoveredKvClass.Э(var10, -10.0 * var12);
            RecoveredKvClass.И(var10, -90.0 * var12);
         } else if (RecoveredKtClass.西(var0.item, RecoveredKrClass.Ь)) {
            RecoveredKvClass.з(var10, 0.17);
            RecoveredKvClass.л(var10, -35.0 * var12, 0.3 * var12, -0.4, 0.0);
            RecoveredKvClass.л(var10, 0.9, 0.9, 0.9);
         }

         if (RecoveredKtClass.西(var0.item, Items.SLIME_BALL)
            || RecoveredKtClass.西(var0.item, Items.SLIME_BLOCK)
            || RecoveredKtClass.西(var0.item, Items.HONEY_BLOCK)) {
            if (RecoveredKtClass.西(var0.item, Items.SLIME_BALL)) {
               RecoveredKvClass.л(var10, -0.1);
               double var60 = var8.Iб < 0.0 ? var8.Iб * 0.06 : var8.Iб * 0.12;
               RecoveredKvClass.л(var10, 1.0, 1.0 + var60, 1.0);
               RecoveredKvClass.л(var10, 0.1);
            } else {
               double var61 = var8.Iб < 0.0 ? var8.Iб * 0.05 : var8.Iб * 0.1;
               double var4 = var8.Iб < 0.0 ? var8.Iб * 0.1 : var8.Iб * 0.3;
               RecoveredKvClass.л(var10, 0.0);
               RecoveredKvClass.л(var10, 1.0 - var61, 1.0 + var4, 1.0 - var61);
               RecoveredKvClass.л(var10, 0.0);
               if (var0.right) {
                  RecoveredKvClass.з(var10, 0.0, 0.0 - var28 * 0.006, 0.0);
               } else {
                  RecoveredKvClass.з(var10, 0.0, 0.0 + var28 * 0.006, 0.0);
               }
            }
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.ц)) {
            RecoveredKvClass.Ъ(var10, -0.09 * var12);
            RecoveredKvClass.И(var10, 80.0 * var12);
         }

         var8.I_ = RecoveredKuClass.pitch(var9);
         var8.Iю = RecoveredKuClass.yaw(var9);
         if (RecoveredKtClass.西(var0.item, Items.MAGMA_CREAM)) {
            RecoveredKvClass.л(var10, 1.0 - var8.Iб / 5.0, 1.0 + var8.Iб / 5.0, 1.0);
         }

         double var62 = RecoveredKpClass.й(RecoveredKvClass.тк(RecoveredKvClass.ж(var0.main ? var8.Iь : var8.Iв, 0.09723, 0.60632) * 3.24 * 1.65 - 0.1));
         if ((
               RecoveredKtClass.西(var0.item, RecoveredKrClass.л)
                  || RecoveredKtClass.西(var0.item, Items.ENDER_PEARL)
                  || RecoveredKtClass.西(var0.item, Items.ENDER_EYE)
                  || RecoveredKtClass.projectile(var0.item)
                  || RecoveredKtClass.西(var0.item, RecoveredKrClass.П)
                  || RecoveredKtClass.西(var0.item, RecoveredKrClass.А)
                  || RecoveredKtClass.西(var0.item, RecoveredKrClass.б)
            )
            && !var11.equals("trident")) {
            RecoveredKvClass.rotateX(var10, -10.0 * var62);
            RecoveredKvClass.л(var10, 0.62 * var62);
            RecoveredKvClass.л(var10, RecoveredKvClass.ж(0.1 * var8.Iб, 0.0, 255.0));
            int var48 = (!var0.main || !var0.mainItemChanged) && !var0.offItemChanged ? 0 : 1;
            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.А)) {
               if (var48 != 0) {
               }

               RecoveredKvClass.л(var10, -0.07);
               RecoveredKvClass.Ъ(
                  var10,
                  360.0 * RecoveredKpClass.Ц(var0.main ? RecoveredKvClass.ж(var8.Iь * 1.65, 0.0, 1.0) : RecoveredKvClass.ж(var8.Iв * 1.65, 0.0, 1.0)),
                  0.0,
                  0.1,
                  0.0
               );
            } else if (RecoveredKtClass.西(var0.item, RecoveredKrClass.П)) {
               if (var48 != 0) {
               }

               RecoveredKvClass.з(
                  var10,
                  360.0 * RecoveredKpClass.Ц(var0.main ? RecoveredKvClass.ж(var8.Iь * 1.65, 0.0, 1.0) : RecoveredKvClass.ж(var8.Iв * 1.65, 0.0, 1.0)),
                  -0.1 * var12,
                  0.25,
                  0.0
               );
            } else {
               if (var48 != 0) {
               }

               double var50 = var0.main ? RecoveredKvClass.ж(var8.Iь * 1.2, 0.0, 1.0) : RecoveredKvClass.ж(var8.Iв * 1.2, 0.0, 1.0);
               RecoveredKvClass.Э(var10, -7.0 * var12 * RecoveredKvClass.тк(RecoveredKvClass.ж(var50, 0.0943, 0.66791) * 7.07 * 1.5 - 0.8));
            }
         }

         double var59 = RecoveredKpClass.Ц(var8.РЫ);
         double var73 = RecoveredKpClass.Ц(var8.Р8);
         if (RecoveredKtClass.西(var0.item, Items.FILLED_MAP)) {
            RecoveredKvClass.Э(var10, 5.0 * var12 * var59);
            RecoveredKvClass.И(var10, (-40.0 - 20.0 * var73) * var12 * var59);
            RecoveredKvClass.Э(var10, 15.0 * var12 * var59);
            RecoveredKvClass.rotateX(var10, -10.0 * var73 * var59);
         }

         if (RecoveredKtClass.西(var0.item, Items.FILLED_MAP)) {
            double var74 = 1.0 - var59;
            RecoveredKvClass.з(var10, -0.05 * var74);
            RecoveredKvClass.л(var10, -0.05 * var74);
            RecoveredKvClass.rotateX(var10, -40.0 * var74);
            RecoveredKvClass.И(var10, -10.0 * var12 * var74);
            RecoveredKvClass.Э(var10, 5.0 * var12 * var74);
         } else if (RecoveredKtClass.л(var0.item)
            && !RecoveredKtClass.ь(var0.item)
            && !RecoveredKtClass.西(var0.item, Items.BONE)
            && !var11.equals("bow")
            && !var11.equals("spear")) {
            RecoveredKvClass.Ъ(var10, -0.05 * var12);
            RecoveredKvClass.rotateX(var10, -8.0);
            RecoveredKvClass.И(var10, -10.0 * var12);
            RecoveredKvClass.Э(var10, 6.0 * var12);
         }

         if (RecoveredKtClass.й(var0.item)) {
            RecoveredKvClass.Ъ(var10, -0.05 * var12);
            RecoveredKvClass.rotateX(var10, -8.0);
            RecoveredKvClass.И(var10, -10.0 * var12);
            RecoveredKvClass.Э(var10, 6.0 * var12);
         }

         if (RecoveredKtClass.西(var0.item, Items.SHEARS)) {
            if (!var0.right) {
               RecoveredKvClass.з(var10, 0.1);
               RecoveredKvClass.И(var10, 180.0);
            }

            RecoveredKvClass.Э(var10, 45.0);
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.б) && !RecoveredKtClass.西(var0.item, Items.DRAGON_HEAD)) {
            RecoveredKvClass.Ъ(var10, -0.1 * var12);
            RecoveredKvClass.л(var10, 0.11);
            RecoveredKvClass.Э(var10, 15.0 * var12);
            RecoveredKvClass.И(var10, -85.0 * var12);
            RecoveredKvClass.rotateX(var10, -55.0);
         } else if (RecoveredKtClass.西(var0.item, Items.DRAGON_HEAD)) {
            RecoveredKvClass.л(var10, 0.25);
            RecoveredKvClass.Э(var10, 6.0 * var12);
            RecoveredKvClass.И(var10, 160.0 * var12);
         }

         if ((!var0.main || !var0.mainItemChanged) && var0.offItemChanged) {
         }

         if ((
               RecoveredKtClass.西(var0.item, Items.BREWING_STAND)
                  || RecoveredKtClass.西(var0.item, Items.REDSTONE_TORCH)
                  || RecoveredKtClass.西(var0.item, Items.TORCH)
                  || RecoveredKtClass.西(var0.item, Items.LANTERN)
                  || RecoveredKtClass.西(var0.item, Items.SOUL_TORCH)
                  || RecoveredKtClass.西(var0.item, Items.SOUL_LANTERN)
            )
            && !RecoveredKtClass.西(var0.item, Items.BREWING_STAND)
            && !RecoveredKtClass.西(var0.item, Items.TORCH)
            && !RecoveredKtClass.西(var0.item, Items.LANTERN)
            && (!RecoveredKtClass.И(var0.item) || !RecoveredKtClass.id(var0.item).contains("copper"))
            && !RecoveredKtClass.西(var0.item, Items.SOUL_TORCH)
            && !RecoveredKtClass.西(var0.item, Items.SOUL_LANTERN)
            && RecoveredKtClass.西(var0.item, Items.REDSTONE_TORCH)) {
         }

         int var3 = var8.эи != 0 ? var8.эи : 67;
         var8.Рl = RecoveredKlClass.щ(var3) ? (var8.Рl = var8.Рl + 0.025 * var0.delta * 30.0) : 0.0;
         var8.Рl = RecoveredKvClass.ж(var8.Рl, 0.0, 1.0);
         if ((
               RecoveredKtClass.西(var0.item, RecoveredKrClass.т)
                  || RecoveredKtClass.西(var0.item, RecoveredKrClass.I)
                  || RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч)
                  || var11.equals("trident")
            )
            && var0.main) {
            RecoveredKvClass.Ъ(var10, -0.2 * var12 * var8.Рн);
            RecoveredKvClass.Ъ(var10, -360.0 * RecoveredKpClass.Ц(var8.Рl), 0.0, 0.0, 0.15);
         }

         var8.Iр = RecoveredKuClass.health(var9);
         if (var8.IС != RecoveredKuClass.swingCount(var9) && var0.main && RecoveredKtClass.西(var0.item, Items.BELL)) {
         }

         var8.IС = RecoveredKuClass.swingCount(var9);
         if (var0.main) {
            var8.тк = var0.mainSwingStarted;
         } else {
            var8.тЖ = var0.offSwingStarted;
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.О)) {
            var8.э.put(RecoveredKtClass.id(var0.item), false);
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.ц)) {
            var8.л.put(RecoveredKtClass.id(var0.item), 14);
         }

         double var51 = RecoveredKpClass.У(var0.main ? var8.IЗ : var8.Iг);
         if (RecoveredKtClass.西(var0.item, Items.BUCKET)
            || RecoveredKtClass.西(var0.item, Items.AXOLOTL_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.POWDER_SNOW_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.PUFFERFISH_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.TADPOLE_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.SALMON_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.COD_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.TROPICAL_FISH_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.WATER_BUCKET)
            || RecoveredKtClass.西(var0.item, Items.LAVA_BUCKET)) {
            RecoveredKvClass.л(var10, 0.025);
            RecoveredKvClass.Ъ(var10, 0.0 * var12);
            RecoveredKvClass.з(var10, -0.1);
            RecoveredKvClass.И(var10, 180.0);
            RecoveredKvClass.rotateX(var10, -82.5);
            RecoveredKvClass.Э(var10, -20.0 * var12);
         }

         if (RecoveredKtClass.西(var0.item, Items.MILK_BUCKET)) {
            RecoveredKvClass.л(var10, 0.025);
            RecoveredKvClass.Ъ(var10, 0.0 * var12);
            RecoveredKvClass.з(var10, -0.1);
            RecoveredKvClass.И(var10, 180.0);
            RecoveredKvClass.rotateX(var10, -82.5);
            RecoveredKvClass.Э(var10, -20.0 * var12);
            RecoveredKvClass.rotateX(var10, 0.0 * var51);
            RecoveredKvClass.Э(var10, 30.0 * var12 * var51);
            RecoveredKvClass.И(var10, 0.0 * var12 * var51);
            RecoveredKvClass.Ъ(var10, 0.0 * var12 * var51);
            RecoveredKvClass.л(var10, 0.1 * var51);
            RecoveredKvClass.з(var10, 0.02 * var51);
         }

         if (RecoveredKtClass.西(var0.item, Items.LAVA_BUCKET)) {
         }

         if (RecoveredKtClass.id(var0.item).equals("bucket_of_frog:frog_bucket_cold")
            || RecoveredKtClass.id(var0.item).equals("bucket_of_frog:frog_bucket_warm")
            || RecoveredKtClass.id(var0.item).equals("bucket_of_frog:frog_bucket_temperate")) {
            RecoveredKvClass.л(var10, 0.025);
            RecoveredKvClass.Ъ(var10, 0.0 * var12);
            RecoveredKvClass.з(var10, -0.1);
            RecoveredKvClass.И(var10, 180.0);
            RecoveredKvClass.rotateX(var10, -82.5);
            RecoveredKvClass.Э(var10, -20.0 * var12);
         }

         if (var11.equals("trident")) {
            double var53 = RecoveredKpClass.m_4(RecoveredKvClass.ж(var0.main ? var8.Iт : var8.РЪ * 1.5, 0.0, 1.0));
            RecoveredKvClass.rotateX(var10, 180.0 * var53);
            RecoveredKvClass.Э(var10, 170.0 * var12 * var53);
            RecoveredKvClass.з(var10, -0.1);
            RecoveredKvClass.И(var10, 40.0 * var12);
         }

         if (var11.equals("spear")) {
            RecoveredKvClass.з(var10, -0.1);
            RecoveredKvClass.И(var10, 10.0 * var12);
         }

         if (var11.equals("trident")) {
            RecoveredKvClass.rotateX(var10, -90.0 * RecoveredKpClass.m_4(RecoveredKvClass.тк(var0.main ? var8.РЯ : var8.Рс * 3.14)));
            RecoveredKvClass.Э(var10, -45.0 * var12 * RecoveredKpClass.m_4(RecoveredKvClass.тк(var0.main ? var8.РЯ : var8.Рс * 3.14)));
         }

         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.э)
            || RecoveredKtClass.西(var0.item, RecoveredKrClass.doors)
            || RecoveredKtClass.西(var0.item, RecoveredKrClass.б)
            || RecoveredKtClass.西(var0.item, RecoveredKrClass.Ф)) {
            var8.blockTransforms.put(RecoveredKtClass.id(var0.item), false);
         }

         if (RecoveredKtClass.ь(var0.item)
            && var8.blockTransforms.getOrDefault(RecoveredKtClass.id(var0.item), true)
            && var8.э.getOrDefault(RecoveredKtClass.id(var0.item), true)
            && !RecoveredKtClass.西(var0.item, Items.PINK_PETALS)
            && !RecoveredKtClass.西(var0.item, Items.LEAF_LITTER)
            && !RecoveredKtClass.西(var0.item, Items.WILDFLOWERS)
            && !RecoveredKtClass.西(var0.item, Items.REDSTONE)
            && !RecoveredKtClass.西(var0.item, Items.BELL)) {
            RecoveredKvClass.з(var10, -0.05);
            if (!RecoveredKtClass.И(var0.item)) {
               RecoveredKvClass.л(var10, -0.15);
               RecoveredKvClass.Э(var10, 6.0 * var12);
               RecoveredKvClass.rotateX(var10, -8.0);
            }

            RecoveredKvClass.И(var10, 25.0 * var12);
            RecoveredKvClass.л(var10, 1.1, 1.1, 1.1);
         }

         double var75 = RecoveredKpClass.m_4(var8.Р7);
         double var55 = RecoveredKpClass.m_4(var8.РЕ);
         double var1 = var0.main ? var75 : var55;
         if (var1 < 0.1) {
            var8.б.put("minecraft:bow", false);
         } else {
            var8.б.put("minecraft:bow", true);
         }

         var8.Ь.put("minecraft:bow", RecoveredKpClass.Й(var1) * 20.0);
      }
   }
}
