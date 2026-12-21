package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class RecoveredKoClass {
   public RecoveredKoClass() {
   }

   private static void applyStage9(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var0.main) {
         var1.ъС2.IЗ = var1.ъС2.IЗ * var1.ъС2.Iу;
         var1.ъС2.Iг = var1.ъС2.Iг * var1.ъС2.Iу;
         var1.ъС2.Iщ = var1.ъС2.Iщ * var1.ъС2.Iу;
         var1.ъС2.IЮ = var1.ъС2.IЮ * var1.ъС2.Iу;
         var1.d4 = var1.ъС2.IЗ * var1.ъС2.IЗ;
         if ((var1.string.equals("eat") || var1.string.equals("toot_horn")) && var0.main) {
            RecoveredKvClass.з(var1.poseStack, 0.155 * var1.d4);
            RecoveredKvClass.Ъ(var1.poseStack, 0.135 * var1.d10 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, -0.27 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.ъС2.IВ);
            RecoveredKvClass.rotateX(var1.poseStack, 30.0 * var1.d4);
            RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.ъС2.IВ);
            if (var1.string.equals("eat")) {
               RecoveredKvClass.rotateX(var1.poseStack, 3.0 * RecoveredKpClass.Ц(RecoveredKvClass.тl(RecoveredKvClass.тк(var1.ъС2.IЮ * 3.0))) * var1.d4);
               RecoveredKvClass.И(var1.poseStack, 4.0 * var1.d10 * RecoveredKpClass.Ц(RecoveredKvClass.тl(RecoveredKvClass.тк(var1.ъС2.IЮ * 2.0))) * var1.d4);
               RecoveredKvClass.Э(var1.poseStack, 6.0 * var1.d10 * RecoveredKpClass.Ц(RecoveredKvClass.тl(RecoveredKvClass.тк(var1.ъС2.IЮ * 2.0))) * var1.d4);
            } else {
               RecoveredKvClass.rotateX(var1.poseStack, 2.0 * RecoveredKpClass.П(RecoveredKvClass.тк(var1.ъС2.IЮ * 2.0)) * var1.d4);
               RecoveredKvClass.И(var1.poseStack, 3.0 * var1.d10 * RecoveredKpClass.П(RecoveredKvClass.тк(var1.ъС2.IЮ)) * var1.d4);
               RecoveredKvClass.Э(var1.poseStack, 5.0 * var1.d10 * RecoveredKpClass.П(RecoveredKvClass.тк(var1.ъС2.IЮ)) * var1.d4);
            }

            RecoveredKvClass.л(var1.poseStack, 60.0 * var1.d4 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 25.0 * RecoveredKvClass.тк(var1.d4 * 3.14), 0.3 * var1.d10, -0.4, 0.0);
         }

         if ((var1.string.equals("drink") || RecoveredKtClass.empty(var0.item) || RecoveredKtClass.西(var0.item, Items.GLASS_BOTTLE)) && var0.main) {
            RecoveredKvClass.з(var1.poseStack, 0.1 * var1.d4);
            RecoveredKvClass.Ъ(var1.poseStack, 0.11 * var1.d10 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, -0.5 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.ъС2.IВ);
            RecoveredKvClass.rotateX(var1.poseStack, 50.0 * var1.d4);
            RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.ъС2.IВ);
            RecoveredKvClass.rotateX(var1.poseStack, 2.0 * RecoveredKvClass.тк(var1.ъС2.IЮ * 6.0) * var1.ъС2.IВ);
            RecoveredKvClass.л(var1.poseStack, var1.d10 * 60.0 * var1.d4, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 25.0 * RecoveredKvClass.тк(var1.d4 * 3.14), 0.3 * var1.d10, -0.4, 0.0);
         }
      } else {
         var1.d4 = var1.ъС2.Iг * var1.ъС2.Iг;
         if ((var1.string.equals("eat") || var1.string.equals("toot_horn")) && !var0.main) {
            RecoveredKvClass.з(var1.poseStack, 0.155 * var1.d4);
            RecoveredKvClass.Ъ(var1.poseStack, 0.135 * var1.d10 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, -0.27 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.ъС2.I6);
            RecoveredKvClass.rotateX(var1.poseStack, 30.0 * var1.d4);
            RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.ъС2.I6);
            if (var1.string.equals("eat")) {
               RecoveredKvClass.rotateX(var1.poseStack, 3.0 * RecoveredKpClass.Ц(RecoveredKvClass.тl(RecoveredKvClass.тк(var1.ъС2.Iщ * 3.0))) * var1.d4);
               RecoveredKvClass.И(var1.poseStack, 4.0 * var1.d10 * RecoveredKpClass.Ц(RecoveredKvClass.тl(RecoveredKvClass.тк(var1.ъС2.Iщ * 2.0))) * var1.d4);
               RecoveredKvClass.Э(var1.poseStack, 6.0 * var1.d10 * RecoveredKpClass.Ц(RecoveredKvClass.тl(RecoveredKvClass.тк(var1.ъС2.Iщ * 2.0))) * var1.d4);
            } else {
               RecoveredKvClass.rotateX(var1.poseStack, 2.0 * RecoveredKpClass.П(RecoveredKvClass.тк(var1.ъС2.Iщ * 2.0)) * var1.d4);
               RecoveredKvClass.И(var1.poseStack, 3.0 * var1.d10 * RecoveredKpClass.П(RecoveredKvClass.тк(var1.ъС2.Iщ)) * var1.d4);
               RecoveredKvClass.Э(var1.poseStack, 5.0 * var1.d10 * RecoveredKpClass.П(RecoveredKvClass.тк(var1.ъС2.Iщ)) * var1.d4);
            }

            RecoveredKvClass.л(var1.poseStack, 60.0 * var1.d10 * var1.d4, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 25.0 * RecoveredKvClass.тк(var1.d4 * 3.14), 0.3 * var1.d10, -0.4, 0.0);
         }

         if (var1.string.equals("drink") && !var0.main) {
            RecoveredKvClass.з(var1.poseStack, 0.1 * var1.d4);
            RecoveredKvClass.Ъ(var1.poseStack, 0.11 * var1.d10 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, -0.5 * var1.d4);
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.ъС2.I6);
            RecoveredKvClass.rotateX(var1.poseStack, 50.0 * var1.d4);
            RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.ъС2.I6);
            RecoveredKvClass.rotateX(var1.poseStack, 2.0 * RecoveredKvClass.тк(var1.ъС2.Iщ * 6.0) * var1.ъС2.I6);
            RecoveredKvClass.л(var1.poseStack, 60.0 * var1.d10 * var1.d4, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 25.0 * RecoveredKvClass.тк(var1.d4 * 3.14), 0.3 * var1.d10, -0.4, 0.0);
         }
      }

      var1.d4 = RecoveredKpClass.Ц(var1.ъС2.Р3);
      var1.d36 = RecoveredKpClass.Ц(var1.ъС2.Ря);
      if (var1.string.equals("brush") && var0.main) {
         RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d4);
         RecoveredKvClass.Ъ(var1.poseStack, -0.2 * var1.d10 * var1.d4);
         RecoveredKvClass.л(var1.poseStack, -0.3 * var1.d4);
         RecoveredKvClass.Ъ(var1.poseStack, -0.2 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IЮ * 4.14) * var1.d4);
         RecoveredKvClass.л(var1.poseStack, -0.3 * RecoveredKvClass.тк(var1.ъС2.IЮ * 4.14) * var1.d4);
         RecoveredKvClass.rotateX(var1.poseStack, 10.0 * RecoveredKvClass.тк(var1.d4 * 3.14));
         RecoveredKvClass.И(var1.poseStack, 20.0 * var1.d10 * var1.d4);
         RecoveredKvClass.И(var1.poseStack, 10.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IЮ * 4.14) * var1.d4);
         RecoveredKvClass.Э(var1.poseStack, 30.0 * var1.d10 * var1.d4);
         RecoveredKvClass.Э(var1.poseStack, 30.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IЮ * 4.14) * var1.d4);
      }
   }

   private static void applyStage3(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      var1.ъС2.Iп = RecoveredKvClass.ж(var1.ъС2.Iп, 0.0, 1.0) * RecoveredKvClass.ж(1.0 - RecoveredKvClass.ж(var1.d13 * 8.0, 0.0, 1.0), 0.0, 1.0);
      var1.ъС2.I必 = RecoveredKvClass.ж(var1.ъС2.I必, 0.0, 1.0);
      var1.ъС2.Iы = RecoveredKvClass.ж(var1.ъС2.Iы, 0.0, 1.0);
      if (var1.ъС2.IТ == 0.0) {
         var1.ъС2.IТ = RecoveredKvClass.ъ(0.5 * var0.delta * 30.0, var1.d6, var1.ъС2.IТ);
      }

      if (var1.ъС2.Iо == 0.0) {
         var1.ъС2.Iо = RecoveredKvClass.ъ(0.5 * var0.delta * 30.0, var1.d7, var1.ъС2.Iо);
      }

      if (var1.ъС2.I必 == 0.0) {
         var1.ъС2.I必 = RecoveredKvClass.ъ(0.5 * var0.delta * 30.0, var1.d20, var1.ъС2.I必);
      }

      if (var1.ъС2.Iы == 0.0) {
         var1.ъС2.Iы = RecoveredKvClass.ъ(0.5 * var0.delta * 30.0, var1.d19, var1.ъС2.Iы);
      }

      if (var1.bl
         && (var1.string.equals("eat") || var1.string.equals("drink") || var1.string.equals("toot_horn"))
         && var0.main
         && var1.interactionHand == var0.hand) {
         var1.ъС2.IЗ = var1.ъС2.IЗ + 0.1 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.IЗ = var1.ъС2.IЗ - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.IЗ = RecoveredKvClass.ж(var1.ъС2.IЗ, 0.0, 1.0);
      if (var1.bl
         && (var1.string.equals("eat") || var1.string.equals("drink") || var1.string.equals("toot_horn") || var1.string.equals("brush"))
         && var0.main
         && var1.interactionHand == var0.hand
         && (var1.ъС2.IЗ == 1.0 || var1.ъС2.Р3 > 0.4)) {
         var1.ъС2.IЮ = var1.ъС2.IЮ + 0.1 * var0.delta * 30.0;
      }

      if (var1.bl
         && (var1.string.equals("eat") || var1.string.equals("drink") || var1.string.equals("toot_horn"))
         && !var0.main
         && var1.interactionHand == var0.hand) {
         var1.ъС2.Iг = var1.ъС2.Iг + 0.1 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.Iг = var1.ъС2.Iг - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.Iг = RecoveredKvClass.ж(var1.ъС2.Iг, 0.0, 1.0);
      if (var1.bl
         && (var1.string.equals("eat") || var1.string.equals("drink") || var1.string.equals("toot_horn") || var1.string.equals("brush"))
         && !var0.main
         && var1.interactionHand == var0.hand
         && (var1.ъС2.Iг == 1.0 || var1.ъС2.Ря > 0.4)) {
         var1.ъС2.Iщ = var1.ъС2.Iщ + 0.1 * var0.delta * 30.0;
      }

      if (var1.bl && var1.string.equals("drink") && var0.main && var1.interactionHand == var0.hand && var1.ъС2.IЗ == 1.0) {
         var1.ъС2.IВ = var1.ъС2.IВ + 0.04 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.IВ = var1.ъС2.IВ - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.IВ = RecoveredKvClass.ж(var1.ъС2.IВ, 0.0, 1.0);
      if (var1.bl && var1.string.equals("drink") && !var0.main && var1.interactionHand == var0.hand && var1.ъС2.Iг == 1.0) {
         var1.ъС2.I6 = var1.ъС2.I6 + 0.04 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.I6 = var1.ъС2.I6 - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.I6 = RecoveredKvClass.ж(var1.ъС2.I6, 0.0, 1.0);
      if (var1.bl && var1.string.equals("crossbow") && !var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.IБ = var1.ъС2.IБ + 0.1 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.IБ = var1.ъС2.IБ - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.IБ = RecoveredKvClass.ж(var1.ъС2.IБ, 0.0, 1.0);
      if (var1.bl && var1.string.equals("crossbow") && !var0.main && var1.interactionHand == var0.hand && var1.ъС2.IБ == 1.0) {
         var1.ъС2.IЛ = var1.ъС2.IЛ + 0.02 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.IЛ = var1.ъС2.IЛ - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.IЛ = RecoveredKvClass.ж(var1.ъС2.IЛ, 0.0, 1.0);
      if (var1.bl && var1.string.equals("crossbow") && var0.main && var1.interactionHand == var0.hand && !RecoveredKtClass.charged(var0.item)) {
         var1.ъС2.IЭ = var1.ъС2.IЭ + 0.1 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.IЭ = var1.ъС2.IЭ - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.IЭ = RecoveredKvClass.ж(var1.ъС2.IЭ, 0.0, 1.0);
      if (var1.bl
         && var1.string.equals("crossbow")
         && var0.main
         && var1.interactionHand == var0.hand
         && var1.ъС2.IЭ == 1.0
         && !RecoveredKtClass.charged(var0.item)) {
         var1.ъС2.Iм = var1.ъС2.Iм + 0.02 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.Iм = var1.ъС2.Iм - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.Iм = RecoveredKvClass.ж(var1.ъС2.Iм, 0.0, 1.0);
      if (!var0.main
         && RecoveredKtClass.empty(var0.item)
         && (
            !var1.bl
               || RecoveredKtClass.charged(RecoveredKuClass.mainhand(var1.abstractClientPlayer))
               || RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("block")
               || RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("eat")
               || RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("toot_horn")
               || RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("drink")
               || RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("brush")
               || RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("spear")
         )
         && !RecoveredKuClass.climbing(var1.abstractClientPlayer)
         && !RecoveredKuClass.swimming(var1.abstractClientPlayer)
         && !RecoveredKuClass.crawling(var1.abstractClientPlayer)) {
         var1.ъС2.I1 = var1.ъС2.I1 + 0.08 * var0.delta * 30.0;
      } else if (!var0.main
         || var1.bl
            && !RecoveredKtClass.charged(RecoveredKuClass.mainhand(var1.abstractClientPlayer))
            && !RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("block")
            && !RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("eat")
            && !RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("drink")
            && !RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("toot_horn")
            && !RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("brush")
            && !RecoveredKtClass.kind(RecoveredKuClass.mainhand(var1.abstractClientPlayer)).equals("spear")
         || RecoveredKuClass.climbing(var1.abstractClientPlayer)
         || RecoveredKuClass.crawling(var1.abstractClientPlayer)) {
         var1.ъС2.I1 = var1.ъС2.I1 - 0.08 * var0.delta * 30.0;
      }

      var1.ъС2.I1 = RecoveredKvClass.ж(var1.ъС2.I1, 0.0, 1.0);
   }

   private static void applyStage8(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var1.string.equals("bow") && !var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10);
         RecoveredKvClass.з(var1.poseStack, -0.085);
         RecoveredKvClass.Ъ(var1.poseStack, 0.1 * var1.d10 * var1.d31);
         RecoveredKvClass.з(var1.poseStack, 0.085 * var1.d31);
         RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d31);
         RecoveredKvClass.Ъ(var1.poseStack, -0.2 * var1.d10 * var1.d31);
         RecoveredKvClass.л(var1.poseStack, 0.15 * var1.d31);
         RecoveredKvClass.Ъ(var1.poseStack, 5.0 * RecoveredKvClass.тк(var1.d31 * 3.14), 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d10 * var1.d31, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 0.0015 * RecoveredKvClass.тк(var1.ъС2.РИ * 15.14) * var1.ъС2.РЕ);
      }

      if (!var0.main && var1.bl || !var0.main && RecoveredKtClass.empty(var0.item)) {
         var1.d5 = RecoveredKpClass.m_4(var1.ъС2.Р7) * var1.ъС2.Iй;
         RecoveredKvClass.Ъ(var1.poseStack, (-var1.d18 - var1.d18 / 1.5) * var1.d10 * var1.d30);
         RecoveredKvClass.Ъ(var1.poseStack, 0.27 * var1.d10 * var1.d30);
         if (!RecoveredKtClass.empty(var0.item)) {
            RecoveredKvClass.л(var1.poseStack, RecoveredKvClass.тк(var1.d30 * 1.56 + 3.14));
         }

         RecoveredKvClass.з(var1.poseStack, -0.65 * var1.d30);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * RecoveredKvClass.тк(var1.d30 * 3.14) * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 70.0 * var1.d30 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d5 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.И(var1.poseStack, 0.25 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Ру * 15.14) * var1.d5);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d30 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, -0.5 * RecoveredKvClass.тк(var1.d30 * 3.14));
      }

      if (var0.main && var1.bl || var0.main && RecoveredKtClass.empty(var0.item)) {
         var1.d5 = RecoveredKpClass.m_4(var1.ъС2.РЕ);
         RecoveredKvClass.Ъ(var1.poseStack, (-var1.d18 - var1.d18 / 1.5) * var1.d10 * var1.d31);
         RecoveredKvClass.Ъ(var1.poseStack, 0.27 * var1.d10 * var1.d31);
         if (!RecoveredKtClass.empty(var0.item)) {
            RecoveredKvClass.л(var1.poseStack, RecoveredKvClass.тк(var1.d31 * 1.56 + 3.14));
         }

         RecoveredKvClass.з(var1.poseStack, -0.65 * var1.d31);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * RecoveredKvClass.тк(var1.d31 * 3.14) * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 70.0 * var1.d31 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d5 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.И(var1.poseStack, 0.25 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.РИ * 15.14) * var1.d5);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d31 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, -0.5 * RecoveredKvClass.тк(var1.d31 * 3.14));
      }

      var1.d5 = RecoveredKpClass.m_4(var1.ъС2.IЭ) * var1.ъС2.IК;
      var1.d33 = RecoveredKpClass.m_4(var1.ъС2.Iм) * var1.ъС2.IК;
      var1.d34 = RecoveredKpClass.m_4(var1.ъС2.IБ) * var1.ъС2.IК;
      var1.d35 = RecoveredKpClass.m_4(var1.ъС2.IЛ) * var1.ъС2.IК;
      if (var1.string.equals("crossbow") && var0.main) {
         RecoveredKvClass.л(var1.poseStack, -0.15 * var1.d5);
         RecoveredKvClass.з(var1.poseStack, 0.3 * var1.d5);
         RecoveredKvClass.з(var1.poseStack, 20.0 * var1.d10 * var1.d5, -0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10 * var1.d5, -0.3 * var1.d10, -0.4, 0.0);
      }

      if (!var0.main && var1.bl || !var0.main && RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.Ъ(var1.poseStack, (-var1.d18 - var1.d18 / 1.5) * var1.d10 * var1.d5);
         RecoveredKvClass.Ъ(var1.poseStack, 0.25 * var1.d10 * var1.d5);
         RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d5);
         RecoveredKvClass.л(var1.poseStack, 0.55 * var1.d5);
         if (!RecoveredKtClass.empty(var0.item)) {
            RecoveredKvClass.л(var1.poseStack, RecoveredKvClass.тк(var1.d5 * 1.56 + 3.14));
         }

         RecoveredKvClass.з(var1.poseStack, 15.0 * var1.d10 * var1.d5, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 80.0 * var1.d10 * var1.d5, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10 * var1.d33, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -7.0 * var1.d33, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (var1.string.equals("crossbow") && !var0.main) {
         RecoveredKvClass.л(var1.poseStack, -0.15 * var1.d34);
         RecoveredKvClass.з(var1.poseStack, 0.3 * var1.d34);
         RecoveredKvClass.з(var1.poseStack, 20.0 * var1.d10 * var1.d34, -0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10 * var1.d34, -0.3 * var1.d10, -0.4, 0.0);
      }

      if (var0.main && var1.bl || var0.main && RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.Ъ(var1.poseStack, (-var1.d18 - var1.d18 / 1.5) * var1.d10 * var1.d34);
         RecoveredKvClass.Ъ(var1.poseStack, 0.25 * var1.d10 * var1.d34);
         RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d34);
         RecoveredKvClass.л(var1.poseStack, 0.55 * var1.d34);
         if (!RecoveredKtClass.empty(var0.item)) {
            RecoveredKvClass.л(var1.poseStack, RecoveredKvClass.тк(var1.d34 * 1.56 + 3.14));
         }

         RecoveredKvClass.з(var1.poseStack, 15.0 * var1.d10 * var1.d34, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 80.0 * var1.d10 * var1.d34, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10 * var1.d35, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -7.0 * var1.d34, 0.3 * var1.d10, -0.4, 0.0);
      }
   }

   private static void applyStage1(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      var1.ъС2 = RecoveredKmClass.I;
      var1.abstractClientPlayer = var0.player;
      var1.string = RecoveredKtClass.kind(var0.item);
      var1.bl = RecoveredKuClass.using(var1.abstractClientPlayer);
      var1.interactionHand = RecoveredKuClass.usedHand(var1.abstractClientPlayer);
      var1.poseStack = var0.pose;
      var1.d9 = RecoveredKuClass.speed(var1.abstractClientPlayer);
      if (var1.string.equals("spear")) {
         var0.equip = 0.0F;
      }

      var1.d10 = var0.right ? 1.0 : -1.0;
      var0.swing = RecoveredKtClass.西(var0.item, RecoveredKrClass.I) ? (float)RecoveredKxClass.m_48(var0.swing) : (float)RecoveredKxClass.m_4_(var0.swing);
      RecoveredKvClass.Ъ(var1.poseStack, 0.2 * var1.d10);
      var1.d11 = var0.swing < 0.70016
         ? RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.0, 0.308) * 5.1)
         : RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.70016, 1.0) * 5.1 - 2.0);
      var1.d12 = var0.swing < 0.65245
         ? RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.0, 0.16675) * 3.14 * 3.0)
         : RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.65245, 1.0) * 4.4 - 1.2584);
      var1.d11 = var1.d11 * var1.d11 * var1.d11;
      var1.d13 = RecoveredKvClass.ж(RecoveredKvClass.тк(var0.swing * 4.78), 0.0, 1.0);
      var1.d14 = RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.16561, 0.49422) * 4.78 * 2.0 + 4.7);
      var1.d15 = var0.swing < 0.65594
         ? RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.16561, 0.32991) * 4.78 * 2.0 + 4.7)
         : RecoveredKvClass.тк(RecoveredKvClass.ж(var0.swing, 0.65594, 0.82025) * 4.78 * 2.0 - 4.7);
      if (var1.bl && var1.string.equals("bow") && !var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.РГ = var1.ъС2.РГ + 0.075 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.РГ = var1.ъС2.РГ - 0.07 * var0.delta * 30.0;
      }

      var1.ъС2.РГ = RecoveredKvClass.ж(var1.ъС2.РГ, 0.0, 1.0);
      if (var1.bl && var1.string.equals("bow") && !var0.main && var1.interactionHand == var0.hand && var1.ъС2.РГ == 1.0) {
         var1.ъС2.РЕ = var1.ъС2.РЕ + 0.025 * var0.delta * 30.0;
         var1.ъС2.РИ = var1.ъС2.РИ + 0.07 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.РЕ = var1.ъС2.РЕ - 0.11 * var0.delta * 30.0;
      }

      var1.ъС2.РЕ = RecoveredKvClass.ж(var1.ъС2.РЕ, 0.0, 1.0);
      if (var1.bl && var1.string.equals("bow") && var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.Рз = var1.ъС2.Рз + 0.075 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.Рз = var1.ъС2.Рз - 0.07 * var0.delta * 30.0;
      }

      var1.ъС2.Рз = RecoveredKvClass.ж(var1.ъС2.Рз, 0.0, 1.0);
      if (var1.bl && var1.string.equals("bow") && var0.main && var1.interactionHand == var0.hand && var1.ъС2.Рз == 1.0) {
         var1.ъС2.Р7 = var1.ъС2.Р7 + 0.025 * var0.delta * 30.0;
         var1.ъС2.Ру = var1.ъС2.Ру + 0.07 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.Р7 = 0.0;
      }

      var1.ъС2.Р7 = RecoveredKvClass.ж(var1.ъС2.Р7, 0.0, 1.0);
      var1.d16 = var0.main ? var1.ъС2.РЩ : var1.ъС2.Р衣;
      var1.d17 = var1.d8 = var0.main ? var1.ъС2.Р0 : var1.ъС2.Р2;
      if (var1.d9 > 0.05) {
         var1.ъС2.IЙ = var1.ъС2.IЙ + var1.d9 * 2.0 * var0.delta * 30.0;
      }

      var1.ъС2.РЦ = RecoveredKuClass.water(var1.abstractClientPlayer)
         ? (var1.ъС2.РЦ = var1.ъС2.РЦ + 0.07 * var0.delta * 30.0)
         : (var1.ъС2.РЦ = var1.ъС2.РЦ - 0.07 * var0.delta * 30.0);
      var1.ъС2.РЦ = RecoveredKvClass.ж(var1.ъС2.РЦ, 0.0, 1.0);
      var1.d18 = var1.ъС2.Р弟;
      RecoveredKvClass.Ъ(var1.poseStack, var1.ъС2.Р弟 * var1.d10, var1.ъС2.Рч, var1.ъС2.Ра);
      var1.ъС2.Iш = var1.ъС2.Iш + var0.swing * var0.delta * 3.0F;
      if (!RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.з(var1.poseStack, -0.16);
      } else {
         RecoveredKvClass.з(var1.poseStack, -0.08);
      }

      if (RecoveredKtClass.西(var0.item, Items.FILLED_MAP) && var0.main && RecoveredKtClass.empty(RecoveredKuClass.offhand(var1.abstractClientPlayer))) {
         var1.ъС2.РЫ = var1.ъС2.РЫ + 0.07 * var0.delta * 30.0;
      } else if (RecoveredKtClass.西(var0.item, Items.FILLED_MAP)) {
         var1.ъС2.РЫ = var1.ъС2.РЫ - 0.07 * var0.delta * 30.0;
      }

      var1.ъС2.РЫ = RecoveredKvClass.ж(var1.ъС2.РЫ, 0.0, 1.0);
      if (var0.mainItemChanged && var0.main && var1.ъС2.IВ == 0.0) {
         var1.ъС2.Iь = 0.0;
      }

      var1.ъС2.Iь = var1.ъС2.Iь + 0.015 * var0.delta * 30.0;
      var1.ъС2.Iь = RecoveredKvClass.ж(var1.ъС2.Iь, 0.0, 1.0);
      if (var0.main) {
         var1.d7 = RecoveredKvClass.тк(RecoveredKvClass.ж(var1.ъС2.Iь, 0.0, 0.5) * 3.14) * var1.ъС2.IЩ;
         var1.d6 = RecoveredKvClass.тк(RecoveredKvClass.ж(var1.ъС2.Iь, 0.0, 0.125) * 12.56) * var1.ъС2.IЩ;
         var1.d7 = RecoveredKpClass.Ц(var1.d7);
         if (var1.string.equals("trident") && var1.ъС2.Iт > 0.9) {
            RecoveredKvClass.Ъ(var1.poseStack, 0.0, -0.15 * var1.d6, -0.3 * var1.d6);
            RecoveredKvClass.Ъ(var1.poseStack, 75.0 * var1.d6, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -75.0 * var1.d7, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 0.0, 0.15 * var1.d6, 0.3 * var1.d6);
         } else {
            if (var1.string.equals("crossbow")) {
               RecoveredKvClass.л(var1.poseStack, -0.25 * var1.d6);
            }

            RecoveredKvClass.Ъ(var1.poseStack, 0.0 * var1.d6, 0.0, -0.2 * var1.d6);
            RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d10 * var1.d6, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -55.0 * var1.d6, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.з(var1.poseStack, 40.0 * var1.d10 * var1.d6, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.з(var1.poseStack, -40.0 * var1.d10 * var1.d7, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 55.0 * var1.d7, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.л(var1.poseStack, -25.0 * var1.d10 * var1.d7, 0.3 * var1.d10, -0.4, 0.0);
            if (var1.string.equals("crossbow")) {
               RecoveredKvClass.л(var1.poseStack, 0.25 * var1.d7);
            }

            RecoveredKvClass.Ъ(var1.poseStack, 0.0 * var1.d7, 0.0, 0.2 * var1.d7);
         }
      }
   }

   private static void applyStage11(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (RecoveredKtClass.西(var0.item, Items.MACE) && var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.35 * var1.d10 * RecoveredKpClass.Ц(var1.ъС2.Рн));
         RecoveredKvClass.з(var1.poseStack, -0.15 * RecoveredKpClass.Ц(var1.ъС2.Рн));
         RecoveredKvClass.л(var1.poseStack, 40.0 * RecoveredKpClass.Ц(var1.ъС2.Рн) * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 17.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(var1.ъС2.Рн * 3.14), 0.0, 1.0), 0.3 * var1.d10, -0.4, 0.0);
      }

      if (var0.main) {
         var1.ъС2.тш = RecoveredKtClass.charged(var0.item);
      } else {
         var1.ъС2.тМ = RecoveredKtClass.charged(var0.item);
      }

      if (RecoveredKuClass.spinAttack(var1.abstractClientPlayer) && var1.string.equals("trident") && var1.interactionHand == var0.hand) {
         if (var0.main) {
            var1.ъС2.РЯ = var1.ъС2.РЯ + 0.08 * var0.delta * 30.0;
         } else {
            var1.ъС2.Рс = var1.ъС2.Рс + 0.08 * var0.delta * 30.0;
         }
      } else if (var0.main) {
         var1.ъС2.РЯ = var1.ъС2.РЯ - 0.025 * var0.delta * 30.0;
      } else {
         var1.ъС2.Рс = var1.ъС2.Рс - 0.025 * var0.delta * 30.0;
      }

      var1.ъС2.РЯ = RecoveredKvClass.ж(var1.ъС2.РЯ, 0.0, 1.0);
      var1.ъС2.Рс = RecoveredKvClass.ж(var1.ъС2.Рс, 0.0, 1.0);
      var1.ъС2.РЯ = var1.ъС2.РЯ
         * RecoveredKvClass.ъ(0.95, var0.delta * 30.0F)
         * (1.0 - RecoveredKvClass.ж(var0.swing * 4.0F, 0.0, 1.0))
         * (1.0 - RecoveredKvClass.ж(var1.ъС2.Iт * 6.0, 0.0, 1.0));
      var1.ъС2.Рс = var1.ъС2.Рс
         * RecoveredKvClass.ъ(0.95, var0.delta * 30.0F)
         * (1.0 - RecoveredKvClass.ж(var0.swing * 4.0F, 0.0, 1.0))
         * RecoveredKvClass.ж(1.0 - var1.ъС2.РЪ * 6.0, 0.0, 1.0);
      if (var1.string.equals("trident")) {
         var1.d3 = var0.main ? RecoveredKpClass.m_4(var1.ъС2.РЯ) : RecoveredKpClass.m_4(var1.ъС2.Рс);
         var1.d2 = var0.main ? RecoveredKvClass.ж(var1.ъС2.РЯ * 3.0, 0.0, 1.0) : RecoveredKvClass.ж(var1.ъС2.Рс * 3.0, 0.0, 1.0);
         RecoveredKvClass.з(var1.poseStack, 0.2 * var1.d3 * var1.d2);
         RecoveredKvClass.Ъ(var1.poseStack, -1.25 * var1.d10 * var1.d3 * var1.d2);
         RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d3 * var1.d2);
         RecoveredKvClass.И(var1.poseStack, 5.0 * var1.d10 * var1.d3 * var1.d2);
         RecoveredKvClass.rotateX(var1.poseStack, -30.0 * RecoveredKpClass.m_4(RecoveredKvClass.тк(var0.main ? var1.ъС2.РЯ : var1.ъС2.Рс * 3.14)) * var1.d2);
         RecoveredKvClass.з(
            var1.poseStack,
            70.0 * RecoveredKpClass.m_4(RecoveredKvClass.тк(var0.main ? var1.ъС2.РЯ : var1.ъС2.Рс * 3.14)) * var1.d2 * var1.d10,
            0.7 * var1.d10,
            0.7,
            0.0
         );
      }

      var1.d3 = var0.main ? var1.ъС2.IМ : var1.ъС2.Iп;
      var1.d2 = var0.main ? var1.ъС2.IТ : var1.ъС2.I必;
      var1.d42 = var0.main ? var1.ъС2.Iо : var1.ъС2.Iы;
      var1.d43 = var0.main ? var1.ъС2.Iь : var1.ъС2.Iв;
      var1.d44 = var1.d = var0.main ? RecoveredKpClass.П(var1.ъС2.IЖ) : var1.ъС2.Iк;
      if (var1.string.equals("spear")) {
         RecoveredKvClass.з(var1.poseStack, -0.25);
         RecoveredKvClass.л(var1.poseStack, 0.1);
         RecoveredKvClass.rotateX(var1.poseStack, -20.0);
         RecoveredKvClass.з(var1.poseStack, 0.75 * RecoveredKvClass.тк(RecoveredKpClass.П(var1.d) * 3.14));
         RecoveredKvClass.з(var1.poseStack, -0.25 * RecoveredKpClass.Ц(var1.d3));
         RecoveredKvClass.з(var1.poseStack, 0.25 * RecoveredKpClass.m_4(var1.d42) * var1.d42);
         RecoveredKvClass.И(var1.poseStack, 8.0 * RecoveredKpClass.Ц(var1.d3) * var1.d10);
         RecoveredKvClass.Ъ(var1.poseStack, 40.0 * RecoveredKvClass.тк(var1.d3 * 3.14), 0.0, -0.2, -0.35);
         RecoveredKvClass.Ъ(var1.poseStack, -8.0 * RecoveredKpClass.Ц(var1.d2), 0.5 * var1.d10, -0.5, -0.35);
         RecoveredKvClass.л(var1.poseStack, -1.5 * RecoveredKvClass.тк(var1.ъС2.IО * 1.5) * RecoveredKpClass.Ц(var1.d2) * var1.d10, 0.5 * var1.d10, -0.5, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -1.5 * RecoveredKvClass.тк(var1.ъС2.IО * 3.0) * RecoveredKpClass.Ц(var1.d2), 0.5 * var1.d10, -0.5, 0.0);
         RecoveredKvClass.rotateX(var1.poseStack, 5.0 * RecoveredKvClass.тк(var1.d * 3.14));
         RecoveredKvClass.з(var1.poseStack, -30.0 * RecoveredKpClass.m_4(var1.d42) * var1.d42 * var1.d10, 0.5 * var1.d10, -0.5, -0.35);
         RecoveredKvClass.з(
            var1.poseStack,
            -8.0
               * RecoveredKvClass.тк(RecoveredKvClass.ж(var1.d43 * 2.0, 0.0, 1.0) * 6.28)
               * RecoveredKvClass.тк(RecoveredKvClass.ж(var1.d43 * 2.0, 0.0, 1.0) * 6.28)
               * var1.d10,
            0.5 * var1.d10,
            -0.5,
            0.0
         );
         RecoveredKvClass.Ъ(
            var1.poseStack,
            20.0
               * RecoveredKvClass.тк(RecoveredKvClass.ж(var1.d43 * 2.0, 0.0, 1.0) * 3.14)
               * RecoveredKvClass.тк(RecoveredKvClass.ж(var1.d43 * 2.0, 0.0, 1.0) * 3.14),
            0.5 * var1.d10,
            -0.5,
            0.0
         );
      }
   }

   private static void applyStage2(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var0.offItemChanged) {
         var1.ъС2.Iв = 0.0;
      }

      var1.ъС2.Iв = var1.ъС2.Iв + 0.015 * var0.delta * 30.0;
      var1.ъС2.Iв = RecoveredKvClass.ж(var1.ъС2.Iв, 0.0, 1.0);
      if (!var0.main && var1.ъС2.Iг == 0.0) {
         var1.d7 = RecoveredKvClass.тк(RecoveredKvClass.ж(var1.ъС2.Iв, 0.0, 0.5) * 3.14) * var1.ъС2.I0;
         var1.d6 = RecoveredKvClass.тк(RecoveredKvClass.ж(var1.ъС2.Iв, 0.0, 0.125) * 12.56) * var1.ъС2.I0;
         var1.d7 = RecoveredKpClass.Ц(var1.d7);
         if (var1.string.equals("crossbow")) {
            RecoveredKvClass.л(var1.poseStack, -0.25 * var1.d6);
         }

         RecoveredKvClass.Ъ(var1.poseStack, 0.0 * var1.d6, 0.0, -0.2 * var1.d6);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d6 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -55.0 * var1.d6, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 40.0 * var1.d6 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, -40.0 * var1.d7 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 55.0 * var1.d7, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, -25.0 * var1.d7 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         if (var1.string.equals("crossbow")) {
            RecoveredKvClass.л(var1.poseStack, 0.25 * var1.d6);
         }

         RecoveredKvClass.Ъ(var1.poseStack, 0.0 * var1.d7, 0.0, 0.2 * var1.d7);
      }

      if (!RecoveredKuClass.onGround(var1.abstractClientPlayer) && var0.mainSwing == 0.0F && var0.main) {
         var1.ъС2.тТ = false;
      } else if (var0.main && var0.mainSwing == 0.0F) {
         var1.ъС2.тТ = true;
      }

      if (var1.ъС2.тп != var0.mainSwingStarted && var0.main) {
         var1.bl2 = var1.ъС2.то = !var1.ъС2.то;
      }

      if (RecoveredKuClass.crawling(var1.abstractClientPlayer) && var1.d9 > 0.08) {
         var1.ъС2.IУ = var1.ъС2.IУ + var1.d9 * var0.delta * 30.0;
      }

      var1.ъС2.Р8 = RecoveredKuClass.pitch(var1.abstractClientPlayer) > 40.0
         ? (var1.ъС2.Р8 = var1.ъС2.Р8 + 0.05 * var0.delta * 30.0)
         : (var1.ъС2.Р8 = var1.ъС2.Р8 - 0.095 * var0.delta * 30.0);
      var1.ъС2.Р8 = RecoveredKvClass.ж(var1.ъС2.Р8, 0.0, 1.0);
      var1.d7 = var1.ъС2.Iо;
      var1.d6 = var1.ъС2.IТ;
      var1.d19 = var1.ъС2.Iы;
      var1.d20 = var1.ъС2.I必;
      if (var1.bl && var1.string.equals("spear") && var1.interactionHand == var0.hand && var0.main && RecoveredKtClass.spear(var0.item).тт) {
         var1.ъГ2 = RecoveredKtClass.spear(var0.item);
         var1.ъС2.IМ = var1.ъС2.IМ + 0.08 * var0.delta * 30.0;
         if (!var1.ъГ2.тц) {
            var1.ъС2.IТ = var1.ъС2.IТ + 0.035 * var0.delta * 30.0;
         }

         if (!var1.ъГ2.тЧ) {
            var1.ъС2.Iо = var1.ъС2.Iо + 0.055 * var0.delta * 30.0;
         }

         if (var1.ъГ2.тэ) {
            var1.ъС2.IЖ = var1.ъС2.IЖ + 0.08 * var0.delta * 30.0;
         }

         if (var1.ъС2.IЖ > 0.0) {
            var1.ъС2.IЖ = var1.ъС2.IЖ + 0.08 * var0.delta * 30.0;
         }
      } else if (var0.main) {
         var1.ъС2.IМ = var1.ъС2.IМ - 0.08 * var0.delta * 30.0;
         var1.ъС2.IТ = 0.0;
         var1.ъС2.Iо = 0.0;
         var1.ъС2.Iе = 0.0;
         var1.ъС2.IЖ = 0.0;
      }

      if (var1.ъС2.IЖ >= 1.0) {
         var1.ъС2.IЖ = 0.0;
      }

      var1.ъС2.IМ = RecoveredKvClass.ж(var1.ъС2.IМ, 0.0, 1.0) * RecoveredKvClass.ж(1.0 - RecoveredKvClass.ж(var1.d13 * 8.0, 0.0, 1.0), 0.0, 1.0);
      var1.ъС2.IТ = RecoveredKvClass.ж(var1.ъС2.IТ, 0.0, 1.0);
      var1.ъС2.Iо = RecoveredKvClass.ж(var1.ъС2.Iо, 0.0, 1.0);
      if (var1.bl && var1.string.equals("spear") && var1.interactionHand == var0.hand && !var0.main && RecoveredKtClass.spear(var0.item).тт) {
         var1.ъГ2 = RecoveredKtClass.spear(var0.item);
         var1.ъС2.Iп = var1.ъС2.Iп + 0.08 * var0.delta * 30.0;
         if (!var1.ъГ2.тц) {
            var1.ъС2.I必 = var1.ъС2.I必 + 0.035 * var0.delta * 30.0;
         }

         if (!var1.ъГ2.тЧ) {
            var1.ъС2.Iы = var1.ъС2.Iы + 0.055 * var0.delta * 30.0;
         }
      } else if (!var0.main) {
         var1.ъС2.Iп = var1.ъС2.Iп - 0.08 * var0.delta * 30.0;
         var1.ъС2.I必 = 0.0;
         var1.ъС2.Iы = 0.0;
         var1.ъС2.Iе = 0.0;
      }
   }

   private static void applyStage7(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var1.bl && var1.interactionHand == var0.hand && var1.string.equals("block")) {
         if (var0.main) {
            RecoveredKvClass.Ъ(
               var1.poseStack,
               0.0
                  - 0.25
                     * (RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) + 4.0 * RecoveredKvClass.тк(var1.ъС2.Рй * var1.ъС2.Рй * var1.ъС2.Рй * 3.14))
                     * var1.d10
                     * var1.ъС2.Iц
                     * var1.ъС2.I3
            );
            RecoveredKvClass.з(
               var1.poseStack,
               10.0
                  * var1.d10
                  * (RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) + 4.0 * RecoveredKvClass.тк(var1.ъС2.Рй * var1.ъС2.Рй * var1.ъС2.Рй * 3.14))
                  * var1.ъС2.Iц
                  * var1.ъС2.I3,
               0.3 * var1.d10,
               -0.4,
               0.0
            );
         } else {
            RecoveredKvClass.Ъ(
               var1.poseStack,
               0.0
                  - 0.25
                     * (RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) + 4.0 * RecoveredKvClass.тк(var1.ъС2.Рй * var1.ъС2.Рй * var1.ъС2.Рй * 3.14))
                     * var1.d10
                     * var1.ъС2.Iэ
                     * var1.ъС2.I3
            );
            RecoveredKvClass.з(
               var1.poseStack,
               10.0
                  * var1.d10
                  * (RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) + 4.0 * RecoveredKvClass.тк(var1.ъС2.Рй * var1.ъС2.Рй * var1.ъС2.Рй * 3.14))
                  * var1.ъС2.Iэ
                  * var1.ъС2.I3,
               0.3 * var1.d10,
               -0.4,
               0.0
            );
         }
      }

      if (var1.string.equals("crossbow") && var1.ъС2.IЭ + var1.ъС2.IБ == 0.0) {
         RecoveredKvClass.з(var1.poseStack, 0.0 + 0.25 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) * var1.ъС2.IК);
         RecoveredKvClass.Ъ(var1.poseStack, 20.0 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip) * var1.ъС2.IК, 0.3 * var1.d10, -0.4, 0.0);
      } else if (var1.ъС2.IЗ == 0.0 && !var1.string.equals("bow") && !var1.string.equals("block") && var1.ъС2.Iт == 0.0 && var1.ъС2.РЪ == 0.0) {
         RecoveredKvClass.з(var1.poseStack, 0.0 - 0.25 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip));
         RecoveredKvClass.Ъ(var1.poseStack, -20.0 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip), 0.3 * var1.d10, -0.4, 0.0);
         if (RecoveredKtClass.西(var0.item, Items.MACE)) {
            RecoveredKvClass.з(var1.poseStack, 0.0 - 0.25 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip));
            RecoveredKvClass.Э(var1.poseStack, 6.0 * var1.d10 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip));
            RecoveredKvClass.Ъ(var1.poseStack, -10.0 * RecoveredKvClass.тк(var0.equip * var0.equip * var0.equip), 0.3 * var1.d10, -0.4, 0.0);
         }

         if (!RecoveredKtClass.ь(var0.item)) {
            RecoveredKvClass.rotateX(var1.poseStack, var1.ъС2.РЩ * 0.35 * var1.d13);
         }
      }

      var1.d28 = 0.0;
      var1.d28 = RecoveredKuClass.pitch(var1.abstractClientPlayer) != 0.0 ? 90.0 / RecoveredKuClass.pitch(var1.abstractClientPlayer) / 2.5 : 1.0;
      if (var1.d28 > 1.0) {
         var1.d28 = 1.0;
      }

      if (var1.d28 < 0.0) {
         var1.d28 = 1.0;
      }

      var1.d29 = RecoveredKtClass.И(var0.item) ? 0.2 : 1.0;
      RecoveredKvClass.з(var1.poseStack, 0.2 * var1.ъС2.IП * var1.ъС2.Iж);
      RecoveredKvClass.л(var1.poseStack, -0.2 * RecoveredKvClass.тж(var1.ъС2.IА) * var1.d10 * var1.d28 * var1.ъС2.IП * var1.d29 * var1.ъС2.Iж);
      RecoveredKvClass.rotateX(var1.poseStack, -30.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IА) * var1.d28 * var1.ъС2.IП * var1.d29 * var1.ъС2.Iж);
      RecoveredKvClass.rotateX(var1.poseStack, RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.IП * var1.ъС2.Iж);
      RecoveredKvClass.з(var1.poseStack, 0.01 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.IП * var1.ъС2.Iж);
      RecoveredKvClass.л(var1.poseStack, 0.003 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.IП * var1.ъС2.Iж);
      RecoveredKvClass.Ъ(var1.poseStack, -0.0025 * var1.d10 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.IП * var1.ъС2.Iж);
      if (!RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.Ъ(var1.poseStack, -0.05 * var1.d10 * var1.ъС2.IП * var1.ъС2.Iж);
         RecoveredKvClass.з(var1.poseStack, -0.2 * var1.ъС2.IП * var1.ъС2.Iж);
         RecoveredKvClass.л(var1.poseStack, -0.1 * var1.ъС2.IП * var1.ъС2.Iж);
      }

      RecoveredKvClass.з(var1.poseStack, 0.2 * var1.ъС2.Р9 * var1.ъС2.I西);
      RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IУ) * var1.ъС2.Р9 * var1.d28 * var1.d29 * var1.ъС2.Р西 * var1.ъС2.I西);
      RecoveredKvClass.И(var1.poseStack, 10.0 * RecoveredKvClass.тк(var1.ъС2.IУ) * var1.ъС2.Р9 * var1.d29 * var1.ъС2.Р西 * var1.ъС2.I西);
      RecoveredKvClass.rotateX(
         var1.poseStack, RecoveredKvClass.ж(20.0 * var1.d10 * RecoveredKvClass.тж(var1.ъС2.IУ) * var1.ъС2.Р9 * var1.d29 * var1.ъС2.Р西, 0.0, 20.0) * var1.ъС2.I西
      );
      if (RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.л(var1.poseStack, 0.3 * var1.ъС2.Р9 * var1.ъС2.I西);
         RecoveredKvClass.з(var1.poseStack, -0.55 * var1.ъС2.Р9 * var1.ъС2.I西);
         RecoveredKvClass.rotateX(var1.poseStack, -45.0 * var1.ъС2.Р9 * var1.ъС2.I西);
         RecoveredKvClass.з(
            var1.poseStack,
            RecoveredKvClass.ж(16.0 * RecoveredKvClass.тк(var1.ъС2.IУ) * var1.ъС2.Р9 * var1.d29 * var1.ъС2.Р西, 0.0, 20.0) * var1.ъС2.I西,
            0.3,
            -0.4,
            0.0
         );
      }

      RecoveredKvClass.rotateX(var1.poseStack, RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.Р9 * var1.ъС2.I西);
      RecoveredKvClass.rotateX(var1.poseStack, -7.0 * var1.ъС2.Р9 * var1.ъС2.I西);
      RecoveredKvClass.з(var1.poseStack, 0.01 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.Р9 * var1.ъС2.I西);
      if (RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.з(var1.poseStack, 0.005 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.Р9 * var1.ъС2.I西);
      }

      RecoveredKvClass.л(var1.poseStack, 0.003 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.Р9 * var1.ъС2.I西);
      RecoveredKvClass.Ъ(var1.poseStack, -0.0025 * var1.d10 * RecoveredKuClass.pitch(var1.abstractClientPlayer) * var1.ъС2.Р9 * var1.ъС2.I西);
      if (!RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.Ъ(var1.poseStack, -0.1 * var1.d10 * var1.ъС2.Р9 * var1.ъС2.I西);
         RecoveredKvClass.з(var1.poseStack, -0.2 * var1.ъС2.Р9 * var1.ъС2.I西);
         RecoveredKvClass.л(var1.poseStack, -0.1 * var1.ъС2.Р9 * var1.ъС2.I西);
      }

      var1.d30 = RecoveredKpClass.Ц(var1.ъС2.Рз) * var1.ъС2.Iй;
      var1.d31 = RecoveredKpClass.Ц(var1.ъС2.РГ) * var1.ъС2.Iй;
      if (var1.ъС2.Рз > 0.0) {
         var1.d32 = var1.ъС2.I1 = var1.d30 == 1.0 ? -0.1 : 1.0 - var1.d30;
      }

      if (var1.string.equals("bow") && var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10);
         RecoveredKvClass.з(var1.poseStack, -0.085);
         RecoveredKvClass.Ъ(var1.poseStack, 0.1 * var1.d10 * var1.d30);
         RecoveredKvClass.з(var1.poseStack, 0.085 * var1.d30);
         RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d30);
         RecoveredKvClass.Ъ(var1.poseStack, -0.2 * var1.d10 * var1.d30);
         RecoveredKvClass.л(var1.poseStack, 0.15 * var1.d30);
         RecoveredKvClass.Ъ(var1.poseStack, 5.0 * RecoveredKvClass.тк(var1.d30 * 3.14), 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d10 * var1.d30, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 0.0015 * RecoveredKvClass.тк(var1.ъС2.Ру * 15.14) * var1.ъС2.Р7);
      }
   }

   private static void applyStage4(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var1.bl && var1.string.equals("brush") && var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.Р3 = var1.ъС2.Р3 + 0.1 * var0.delta * 30.0;
      } else if (var0.main) {
         var1.ъС2.Р3 = var1.ъС2.Р3 - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.Р3 = RecoveredKvClass.ж(var1.ъС2.Р3, 0.0, 1.0) * var1.ъС2.Iя;
      if (var1.bl && var1.string.equals("brush") && !var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.Ря = var1.ъС2.Ря + 0.1 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.Ря = var1.ъС2.Ря - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.Ря = RecoveredKvClass.ж(var1.ъС2.Ря, 0.0, 1.0) * var1.ъС2.Iя;
      if (var1.bl && var1.string.equals("trident") && !var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.РЪ = var1.ъС2.РЪ + 0.07 * var0.delta * 30.0;
         var1.ъС2.IР = var1.ъС2.IР + 0.045 * var0.delta * 30.0;
         var1.ъС2.II = var1.ъС2.II + 0.1 * var0.delta * 30.0;
      } else if (!var0.main) {
         if (RecoveredKuClass.spinAttack(var1.abstractClientPlayer)) {
            var1.ъС2.РЪ = var1.ъС2.РЪ - 0.57 * var0.delta * 30.0;
            var1.ъС2.IР = var1.ъС2.IР - 0.53 * var0.delta * 30.0;
         } else {
            var1.ъС2.РЪ = var1.ъС2.РЪ - 0.1 * var0.delta * 30.0;
            var1.ъС2.IР = var1.ъС2.IР - 0.07 * var0.delta * 30.0;
         }

         var1.ъС2.II = var1.ъС2.II - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.РЪ = RecoveredKvClass.ж(var1.ъС2.РЪ, 0.0, 1.0);
      var1.ъС2.IР = RecoveredKvClass.ж(var1.ъС2.IР, 0.0, 1.0);
      if (var1.bl && var1.string.equals("trident") && var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.Iт = var1.ъС2.Iт + 0.07 * var0.delta * 30.0;
         var1.ъС2.РШ = var1.ъС2.РШ + 0.05 * var0.delta * 30.0;
         var1.ъС2.IЧ = var1.ъС2.IЧ + 0.1 * var0.delta * 30.0;
      } else if (var0.main) {
         if (RecoveredKuClass.spinAttack(var1.abstractClientPlayer)) {
            var1.ъС2.Iт = var1.ъС2.Iт - 0.57 * var0.delta * 30.0;
            var1.ъС2.РШ = var1.ъС2.РШ - 0.53 * var0.delta * 30.0;
         } else {
            var1.ъС2.Iт = var1.ъС2.Iт - 0.1 * var0.delta * 30.0;
            var1.ъС2.РШ = var1.ъС2.РШ - 0.07 * var0.delta * 30.0;
         }

         var1.ъС2.IЧ = var1.ъС2.IЧ - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.РШ = var1.ъС2.РШ * RecoveredKvClass.ъ(0.95, var0.delta * 30.0F);
      var1.ъС2.Iт = RecoveredKvClass.ж(var1.ъС2.Iт, 0.0, 1.0);
      var1.ъС2.РШ = RecoveredKvClass.ж(var1.ъС2.РШ, 0.0, 1.0);
      if (var1.bl && var1.string.equals("block") && var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.Iц = RecoveredKtClass.西(var0.item, RecoveredKrClass.т)
            ? (var1.ъС2.Iц = var1.ъС2.Iц + 0.12 * var0.delta * 30.0)
            : (var1.ъС2.Iц = var1.ъС2.Iц + 0.07 * var0.delta * 30.0);
      } else if (var0.main) {
         var1.ъС2.Iц = RecoveredKtClass.西(var0.item, RecoveredKrClass.т)
            ? (var1.ъС2.Iц = var1.ъС2.Iц - 0.12 * var0.delta * 30.0)
            : (var1.ъС2.Iц = var1.ъС2.Iц - 0.07 * var0.delta * 30.0);
      }

      var1.ъС2.Iц = var1.ъС2.Iц - var1.ъС2.Рй * 0.04 * var0.delta * 30.0;
      var1.ъС2.Iц = RecoveredKvClass.ж(var1.ъС2.Iц, 0.0, 1.0);
      if (var1.bl && var1.string.equals("block") && !var0.main && var1.interactionHand == var0.hand) {
         var1.ъС2.Iэ = var1.ъС2.Iэ + 0.07 * var0.delta * 30.0;
      } else if (!var0.main) {
         var1.ъС2.Iэ = var1.ъС2.Iэ - 0.07 * var0.delta * 30.0;
      }

      var1.ъС2.Iэ = var1.ъС2.Iэ - var1.ъС2.Рй * 0.04 * var0.delta * 30.0;
      var1.ъС2.Iэ = RecoveredKvClass.ж(var1.ъС2.Iэ, 0.0, 1.0);
      if (var1.d9 > 0.08
         && RecoveredKvClass.тl(RecoveredKuClass.verticalSpeed(var1.abstractClientPlayer)) < 0.08
         && RecoveredKuClass.onGround(var1.abstractClientPlayer)) {
         var1.ъС2.IФ = var1.ъС2.IФ + var1.d9 * var0.delta * 30.0;
         var1.ъС2.I5 = var1.ъС2.I5 + 0.1 * var0.delta * 30.0;
      } else {
         var1.ъС2.I5 = var1.ъС2.I5 - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.I5 = RecoveredKvClass.ж(var1.ъС2.I5, 0.0, 1.0);
      var1.ъС2.Iл = var1.ъС2.Iл
         + (
               -1.0 * RecoveredKuClass.verticalSpeed(var1.abstractClientPlayer)
                  + RecoveredKvClass.тк(var1.ъС2.IЬ * 3.14) * 0.14
                  + RecoveredKvClass.тк(var1.ъС2.Рз * 3.14) * 0.12
                  + RecoveredKvClass.тк(var1.ъС2.РГ * 3.14) * 0.12
            )
            * 0.27
            * var0.delta
            * 30.0;
      var1.ъС2.Iл = var1.ъС2.Iл - 0.1 * var1.ъС2.Iб * var0.delta * 30.0;
      var1.ъС2.Iл = var1.ъС2.Iл * RecoveredKvClass.ъ(0.82, var0.delta * 30.0F);
      var1.ъС2.Iб = var1.ъС2.Iб + var1.ъС2.Iл * var0.delta * 30.0;
      var1.ъС2.IЬ = RecoveredKuClass.sneaking(var1.abstractClientPlayer)
         ? (var1.ъС2.IЬ = var1.ъС2.IЬ + 0.1 * var0.delta * 30.0)
         : (var1.ъС2.IЬ = var1.ъС2.IЬ - 0.1 * var0.delta * 30.0);
      var1.ъС2.IЬ = RecoveredKvClass.ж(var1.ъС2.IЬ, 0.0, 1.0);
      RecoveredKvClass.л(var1.poseStack, -0.08 * var1.ъС2.IЬ);
      RecoveredKvClass.Ъ(var1.poseStack, 4.0 * RecoveredKvClass.тк(var1.ъС2.IЬ * 3.14), 0.0, -0.4, 0.0);
      var1.ъС2.IО = var1.ъС2.IО + 0.04 * var0.delta * 30.0;
   }

   private static void applyStage5(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      var1.ъС2.IП = RecoveredKuClass.climbing(var1.abstractClientPlayer)
         ? (var1.ъС2.IП = var1.ъС2.IП + 0.1 * var0.delta * 30.0)
         : (var1.ъС2.IП = var1.ъС2.IП - 0.1 * var0.delta * 30.0);
      if (var1.ъС2.IП > 1.0) {
         var1.ъС2.IП = 1.0;
      }

      if (var1.ъС2.IП < 0.0) {
         var1.ъС2.IП = 0.0;
      }

      var1.ъС2.Р9 = RecoveredKuClass.crawling(var1.abstractClientPlayer)
         ? (var1.ъС2.Р9 = var1.ъС2.Р9 + 0.1 * var0.delta * 30.0)
         : (var1.ъС2.Р9 = var1.ъС2.Р9 - 0.1 * var0.delta * 30.0);
      var1.ъС2.Р9 = RecoveredKvClass.ж(var1.ъС2.Р9, 0.0, 1.0);
      var1.ъС2.Р西 = RecoveredKuClass.crawling(var1.abstractClientPlayer) && var1.d9 > 0.08
         ? (var1.ъС2.Р西 = var1.ъС2.Р西 + 0.1 * var0.delta * 30.0)
         : (var1.ъС2.Р西 = var1.ъС2.Р西 - 0.06 * var0.delta * 30.0);
      var1.ъС2.Р西 = RecoveredKvClass.ж(var1.ъС2.Р西, 0.0, 1.0);
      if (RecoveredKuClass.climbing(var1.abstractClientPlayer) && RecoveredKvClass.тl(RecoveredKuClass.verticalSpeed(var1.abstractClientPlayer)) > 0.08) {
         var1.ъС2.IА = RecoveredKuClass.verticalSpeed(var1.abstractClientPlayer) > 0.0
            ? (var1.ъС2.IА = var1.ъС2.IА + RecoveredKuClass.verticalSpeed(var1.abstractClientPlayer) * var0.delta * 30.0)
            : (var1.ъС2.IА = var1.ъС2.IА + RecoveredKuClass.verticalSpeed(var1.abstractClientPlayer) / 2.0 * var0.delta * 30.0);
      }

      if (RecoveredKuClass.swimming(var1.abstractClientPlayer) && !var1.bl) {
         var1.ъС2.Iъ = var1.ъС2.Iъ + var1.d9 * var0.delta * 30.0;
         var1.ъС2.Рж = var1.ъС2.Рж + 0.1 * var0.delta * 30.0;
      } else {
         var1.ъС2.Рж = var1.ъС2.Рж - 0.1 * var0.delta * 30.0;
      }

      var1.ъС2.Рж = RecoveredKvClass.ж(var1.ъС2.Рж, 0.0, 1.0);
      RecoveredKvClass.з(var1.poseStack, 0.3 * RecoveredKvClass.тк(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж * var1.ъС2.I9);
      if (!RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч) && !RecoveredKtClass.西(var0.item, Items.MACE)) {
         RecoveredKvClass.Ъ(var1.poseStack, RecoveredKuClass.pitch(var1.abstractClientPlayer) * -0.03 + var1.d16 * 0.1, 0.0, -0.4, 0.0);
      } else {
         RecoveredKvClass.Ъ(var1.poseStack, RecoveredKuClass.pitch(var1.abstractClientPlayer) * -0.03 + var1.d16 * 0.1, 0.0, -0.4, 0.0);
      }

      if (RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.0, -0.15 * -RecoveredKvClass.тж(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж + 0.25 * var1.ъС2.Рж * var1.ъС2.I9, 0.0);
         RecoveredKvClass.л(var1.poseStack, -15.0 * var1.d10 * RecoveredKvClass.тж(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж * var1.ъС2.I9, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -10.0 * RecoveredKvClass.тж(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж * var1.ъС2.I9, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -30.0 * var1.ъС2.Рж * var1.ъС2.I9, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, -20.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж * var1.ъС2.I9, 0.3 * var1.d10, -0.4, 0.0);
      } else {
         RecoveredKvClass.л(var1.poseStack, -15.0 * var1.d10 * RecoveredKvClass.тж(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж * var1.ъС2.I9, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -10.0 * RecoveredKvClass.тж(var1.ъС2.Iъ * 0.55) * var1.ъС2.Рж * var1.ъС2.I9, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (!RecoveredKtClass.西(var0.item, Items.BELL)
         && !RecoveredKtClass.И(var0.item)
         && !RecoveredKtClass.西(var0.item, RecoveredKrClass.э)
         && !RecoveredKtClass.西(var0.item, Items.PINK_PETALS)
         && !RecoveredKtClass.西(var0.item, Items.LEAF_LITTER)
         && !RecoveredKtClass.西(var0.item, Items.WILDFLOWERS)
         && !RecoveredKtClass.西(var0.item, Items.END_CRYSTAL)
         && !RecoveredKtClass.西(var0.item, Items.PAINTING)
         && !RecoveredKtClass.西(var0.item, Items.ITEM_FRAME)) {
         if (!RecoveredKtClass.empty(var0.item) && !var1.string.equals("crossbow")) {
            RecoveredKvClass.л(var1.poseStack, -0.12);
            RecoveredKvClass.Э(var1.poseStack, -6.0 * var1.d10);
            RecoveredKvClass.rotateX(var1.poseStack, 6.0);
         }
      } else if (RecoveredKtClass.西(var0.item, Items.PINK_PETALS)
         || RecoveredKtClass.西(var0.item, Items.LEAF_LITTER)
         || RecoveredKtClass.西(var0.item, Items.WILDFLOWERS)) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.0, 0.25, -0.05);
      } else if (RecoveredKtClass.西(var0.item, Items.END_CRYSTAL)) {
         RecoveredKvClass.з(var1.poseStack, -0.12);
         RecoveredKvClass.rotateX(var1.poseStack, -10.0);
      } else {
         RecoveredKvClass.Ъ(var1.poseStack, 0.0, -0.1, 0.05);
         RecoveredKvClass.rotateX(var1.poseStack, 25.0);
      }

      RecoveredKvClass.л(var1.poseStack, 0.01 * RecoveredKvClass.тк(var1.ъС2.IО));
      RecoveredKvClass.Ъ(var1.poseStack, 1.1 * var1.d10 * RecoveredKvClass.тж(var1.ъС2.IО), 0.3 * var1.d10, -0.4, 0.0);
      RecoveredKvClass.л(var1.poseStack, 0.5 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IО) * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
      RecoveredKvClass.з(var1.poseStack, 2.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.IО * 0.3) * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
      if (RecoveredKtClass.empty(var0.item) && !var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.0, -1.0 * RecoveredKpClass.Я(var1.ъС2.I1), 0.5 * RecoveredKpClass.Я(var1.ъС2.I1));
      }

      var1.d21 = !RecoveredKtClass.empty(var0.item) && !RecoveredKtClass.ь(var0.item) ? 1.0 : 0.7;
      if (RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.з(var1.poseStack, 0.06 * (var1.ъС2.Iб * var1.d21));
      }

      RecoveredKvClass.Ъ(var1.poseStack, 2.0 * (var1.ъС2.Iб * var1.d21), 0.0, -0.4, 0.0);
      RecoveredKvClass.л(var1.poseStack, 0.06 * var1.ъС2.Iб * var1.d21);
      var1.d22 = var0.right ? var1.ъС2.IФ : var1.ъС2.IФ - 0.75;
      RecoveredKvClass.Ъ(var1.poseStack, 1.5 * RecoveredKvClass.тк(var1.d22) * var1.ъС2.I5, 0.0, -0.4, 0.0);
      RecoveredKvClass.л(var1.poseStack, -0.5 * RecoveredKvClass.тж(var1.ъС2.IФ * 1.5) * var1.ъС2.I5 * var1.d10, 0.0, -0.4, 0.0);
      RecoveredKvClass.з(var1.poseStack, 1.0 * RecoveredKvClass.тж(var1.ъС2.IФ * 1.5) * var1.ъС2.I5 * var1.d10, 0.0, -0.4, 0.0);
      if (var1.string.equals("block") && !RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.2 * var1.d10, 0.0, 0.1);
         RecoveredKvClass.л(var1.poseStack, 20.0 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (var1.string.equals("block") && var0.main) {
         RecoveredKvClass.Ъ(
            var1.poseStack, -var1.d18 * var1.d10 * RecoveredKpClass.Ц(var1.ъС2.Iц) + 0.1 * var1.d10 * RecoveredKpClass.Ц(var1.ъС2.Iц) * var1.ъС2.I3, 0.0, 0.0
         );
         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
            RecoveredKvClass.л(var1.poseStack, 50.0 * RecoveredKpClass.Ц(var1.ъС2.Iц) * var1.d10 * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0);
         } else {
            RecoveredKvClass.л(var1.poseStack, 70.0 * RecoveredKpClass.Ц(var1.ъС2.Iц) * var1.d10 * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0);
         }

         RecoveredKvClass.Ъ(
            var1.poseStack, 13.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(var1.ъС2.Iц * 4.14), 0.0, 1.0) * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0
         );
         RecoveredKvClass.Ъ(var1.poseStack, -15.0 * RecoveredKpClass.Ц(var1.ъС2.Iц) * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0);
      }
   }

   public static void apply(RecoveredKqClass var0) {
      if (var0.player != null) {
         RecoveredKoClass.PoseFrame var1 = new RecoveredKoClass.PoseFrame();
         applyStage1(var0, var1);
         applyStage2(var0, var1);
         applyStage3(var0, var1);
         applyStage4(var0, var1);
         applyStage5(var0, var1);
         applyStage6(var0, var1);
         applyStage7(var0, var1);
         applyStage8(var0, var1);
         applyStage9(var0, var1);
         applyStage10(var0, var1);
         applyStage11(var0, var1);
      }
   }

   private static void applyStage10(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var1.string.equals("brush") && !var0.main) {
         RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d36);
         RecoveredKvClass.Ъ(var1.poseStack, -0.2 * var1.d10 * var1.d36);
         RecoveredKvClass.л(var1.poseStack, -0.3 * var1.d36);
         RecoveredKvClass.Ъ(var1.poseStack, -0.2 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iщ * 4.14) * var1.d36);
         RecoveredKvClass.л(var1.poseStack, -0.3 * RecoveredKvClass.тк(var1.ъС2.Iщ * 4.14) * var1.d36);
         RecoveredKvClass.rotateX(var1.poseStack, 10.0 * RecoveredKvClass.тк(var1.d36 * 3.14));
         RecoveredKvClass.И(var1.poseStack, 20.0 * var1.d10 * var1.d36);
         RecoveredKvClass.И(var1.poseStack, 10.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iщ * 4.14) * var1.d36);
         RecoveredKvClass.Э(var1.poseStack, 30.0 * var1.d10 * var1.d36);
         RecoveredKvClass.Э(var1.poseStack, 30.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iщ * 4.14) * var1.d36);
      }

      if (RecoveredKtClass.西(var0.item, RecoveredKrClass.doors)) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.2 * var1.d10);
         RecoveredKvClass.Ъ(var1.poseStack, 6.0, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 20.0 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (RecoveredKuClass.cooldown(var0.item, var1.abstractClientPlayer) && var1.string.equals("block")) {
         var1.ъС2.Рй = var1.ъС2.Рй + 0.04 * var0.delta * 30.0;
      } else if (var1.string.equals("block")) {
         var1.ъС2.Рй = var1.ъС2.Рй - 0.06 * var0.delta * 30.0;
      }

      var1.ъС2.Рй = RecoveredKvClass.ж(var1.ъС2.Рй, 0.0, 1.0);
      var1.d37 = var1.ъС2.Рй * var1.ъС2.Рй;
      if (var1.string.equals("block")) {
         RecoveredKvClass.з(var1.poseStack, -0.4 * var1.d37);
         RecoveredKvClass.л(var1.poseStack, 0.15 * var1.d37);
         RecoveredKvClass.Ъ(var1.poseStack, -0.1 * var1.d10 * var1.d37);
         RecoveredKvClass.rotateX(var1.poseStack, -30.0 * var1.d37);
         RecoveredKvClass.rotateX(var1.poseStack, -10.0 * RecoveredKvClass.тк(var1.d37 * 3.14));
         RecoveredKvClass.И(var1.poseStack, -20.0 * var1.d10 * var1.d37);
         RecoveredKvClass.Э(var1.poseStack, -6.0 * var1.d10 * var1.d37);
      }

      var1.ъС2.тп = var0.mainSwingStarted;
      var1.d38 = RecoveredKvClass.тк(RecoveredKvClass.ж(var1.ъС2.IЗ, 0.80041, 1.0) * 3.14 * 5.0) * 0.45;
      var1.ъС2.РК = var1.ъС2.РК + var1.d38 * var0.delta * 30.0;
      var1.ъС2.РК = var1.ъС2.РК * RecoveredKvClass.ъ(0.8, var0.delta * 30.0F);
      if (RecoveredKtClass.empty(var0.item) && var1.ъС2.IВ > 0.0) {
         RecoveredKvClass.Э(var1.poseStack, -6.0 * var1.d10);
         RecoveredKvClass.л(var1.poseStack, -0.35);
      }

      var1.d39 = RecoveredKpClass.Ц(var1.ъС2.РЫ);
      var1.d40 = RecoveredKpClass.m_4(var1.ъС2.Р8);
      if (RecoveredKtClass.西(var0.item, Items.FILLED_MAP)) {
         RecoveredKvClass.Ъ(var1.poseStack, (0.3 - 0.1 * var1.d40) * var1.d10 * var1.d39);
         RecoveredKvClass.л(var1.poseStack, 0.18 * var1.d39);
         RecoveredKvClass.з(var1.poseStack, 0.12 * var1.d40 * var1.d39);
         RecoveredKvClass.rotateX(var1.poseStack, RecoveredKvClass.ж(RecoveredKuClass.pitch(var1.abstractClientPlayer), 0.0, 50.0) * var1.d39);
         RecoveredKvClass.rotateX(var1.poseStack, -40.0 * var1.d39);
         RecoveredKvClass.л(var1.poseStack, (40.0 + 30.0 * var1.d40) * var1.d10 * var1.d39, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (RecoveredKtClass.西(var0.item, Items.FILLED_MAP)) {
         var1.d41 = 1.0 - var1.d39;
         RecoveredKvClass.Ъ(var1.poseStack, 0.1 * var1.d10 * var1.d41);
         RecoveredKvClass.л(var1.poseStack, -0.35 * var1.d41);
         RecoveredKvClass.з(var1.poseStack, 0.22 * var1.d41);
         RecoveredKvClass.rotateX(var1.poseStack, 24.0 * var1.d41);
         RecoveredKvClass.И(var1.poseStack, 10.0 * var1.d10 * var1.d41);
      }

      if (var1.string.equals("crossbow")) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.1 * var1.d10);
         RecoveredKvClass.з(var1.poseStack, 0.2);
         RecoveredKvClass.Ъ(var1.poseStack, -5.0, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 20.0 * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
      }

      var1.n2 = var1.n = var1.ъС2.эи != 0 ? var1.ъС2.эи : 67;
      var1.ъС2.Рн = RecoveredKlClass.щ(var1.n)
         ? (var1.ъС2.Рн = var1.ъС2.Рн + 0.04 * var0.delta * 30.0)
         : (var1.ъС2.Рн = var1.ъС2.Рн - 0.04 * var0.delta * 30.0);
      var1.ъС2.Рн = RecoveredKvClass.ж(var1.ъС2.Рн, 0.0, 1.0);
      if ((
            RecoveredKtClass.西(var0.item, RecoveredKrClass.т)
               || RecoveredKtClass.西(var0.item, RecoveredKrClass.I)
               || RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч)
               || var1.string.equals("trident")
         )
         && var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.35 * var1.d10 * RecoveredKpClass.Ц(var1.ъС2.Рн));
         RecoveredKvClass.з(var1.poseStack, -0.15 * RecoveredKpClass.Ц(var1.ъС2.Рн));
         RecoveredKvClass.л(var1.poseStack, 40.0 * RecoveredKpClass.Ц(var1.ъС2.Рн) * var1.d10, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 13.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(var1.ъС2.Рн * 4.14), 0.0, 1.0), 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.rotateX(var1.poseStack, 10.0 * RecoveredKvClass.тк(RecoveredKpClass.Ц(var1.ъС2.Рl) * 6.28));
      }
   }

   private static void applyStage6(RecoveredKqClass var0, RecoveredKoClass.PoseFrame var1) {
      if (var1.string.equals("block") && !var0.main) {
         RecoveredKvClass.Ъ(
            var1.poseStack, -var1.d18 * var1.d10 * RecoveredKpClass.Ц(var1.ъС2.Iэ) + 0.1 * var1.d10 * RecoveredKpClass.Ц(var1.ъС2.Iэ) * var1.ъС2.I3, 0.0, 0.0
         );
         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
            RecoveredKvClass.л(var1.poseStack, 50.0 * RecoveredKpClass.Ц(var1.ъС2.Iэ) * var1.d10 * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0);
         } else {
            RecoveredKvClass.л(var1.poseStack, 70.0 * RecoveredKpClass.Ц(var1.ъС2.Iэ) * var1.d10 * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0);
         }

         RecoveredKvClass.Ъ(
            var1.poseStack, 13.0 * RecoveredKvClass.ж(RecoveredKvClass.тк(var1.ъС2.Iэ * 4.14), 0.0, 1.0) * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0
         );
         RecoveredKvClass.Ъ(var1.poseStack, -15.0 * RecoveredKpClass.Ц(var1.ъС2.Iэ) * var1.ъС2.I3, 0.3 * var1.d10, -0.4, 0.0);
      }

      var1.d23 = RecoveredKpClass.m_4(var1.ъС2.Iт);
      if (var1.string.equals("trident") && var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.0, -0.15 * var1.d23 * var1.ъС2.I衣, -0.3 * var1.d23 * var1.ъС2.I衣);
         RecoveredKvClass.Ъ(var1.poseStack, 65.0 * var1.d23, 0.3 * var1.d10 * var1.ъС2.I衣, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 55.0 * var1.ъС2.РШ * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 10.0 * var1.d10 * var1.d23 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 0.3 * RecoveredKvClass.тк(var1.ъС2.IЧ * var1.d23 * 9.14) * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (!var0.main) {
         if (RecoveredKtClass.empty(var0.item)) {
            RecoveredKvClass.л(var1.poseStack, 0.6 * var1.d23 * var1.ъС2.I衣);
         } else {
            RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d23 * var1.ъС2.I衣);
         }

         RecoveredKvClass.Ъ(var1.poseStack, 0.25 * var1.d10 * var1.d23 * var1.ъС2.I衣, 0.0, -0.15 * var1.d23 * var1.ъС2.I衣);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d10 * var1.d23 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -30.0 * var1.d23 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
      }

      var1.d24 = RecoveredKpClass.m_4(var1.ъС2.РЪ);
      if (var1.string.equals("trident") && !var0.main) {
         RecoveredKvClass.Ъ(var1.poseStack, 0.0, -0.15 * var1.d24 * var1.ъС2.I衣, -0.3 * var1.d24 * var1.ъС2.I衣);
         RecoveredKvClass.Ъ(var1.poseStack, 65.0 * var1.d24 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 10.0 * var1.d10 * var1.d24 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 0.3 * RecoveredKvClass.тк(var1.ъС2.II * var1.d24 * 9.14) * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
      }

      if (var0.main) {
         if (RecoveredKtClass.empty(var0.item)) {
            RecoveredKvClass.л(var1.poseStack, 0.6 * var1.d24 * var1.ъС2.I衣);
         } else {
            RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d24 * var1.ъС2.I衣);
         }

         RecoveredKvClass.Ъ(var1.poseStack, 0.25 * var1.d10 * var1.d24 * var1.ъС2.I衣, 0.0, -0.15 * var1.d24 * var1.ъС2.I衣);
         RecoveredKvClass.л(var1.poseStack, 25.0 * var1.d10 * var1.d24 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -30.0 * var1.d24 * var1.ъС2.I衣, 0.3 * var1.d10, -0.4, 0.0);
      }

      var1.d11 = var1.d11 * var0.attackStrength;
      var1.d12 = var1.d12 * var0.attackStrength;
      var1.d13 = var1.d13 * var0.attackStrength;
      var1.d14 = var1.d14 * var0.attackStrength;
      var1.d15 = var1.d15 * var0.attackStrength;
      var1.d25 = RecoveredKvClass.тк(var0.swing * 3.14) * var0.attackStrength;
      var1.d26 = RecoveredKvClass.ж(RecoveredKvClass.тк(var0.swing * 6.28), 0.0, 1.0) * var0.attackStrength;
      var1.d27 = RecoveredKvClass.тк(var0.swing * 6.28) * var0.attackStrength;
      if (RecoveredKtClass.empty(var0.item)) {
         RecoveredKvClass.Ъ(
            var1.poseStack,
            -0.15 * var1.d10 * var1.d13 * var1.ъС2.Iс,
            0.1 * var1.d27 + 0.33 * var1.d13 + 0.05 * var1.d11 + 0.14 * var1.d26 * var1.ъС2.Iс,
            -0.1 * var1.d27 - 0.4 * var1.d14 - 0.2 * var1.d13 * var1.ъС2.Iс
         );
         RecoveredKvClass.rotateX(var1.poseStack, -10.0 * var1.d26 * var1.ъС2.Iс);
         RecoveredKvClass.з(var1.poseStack, 0.15 * var1.d11 * var1.ъС2.Iс);
         RecoveredKvClass.Ъ(var1.poseStack, -20.0 * var1.d13 * var1.ъС2.Iс, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -7.0 * var1.d14, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d11, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 20.0 * var1.d10 * var1.d13, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 5.0 * var1.d10 * var1.d13, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -5.0 * var1.d27, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 10.0 * var1.d10 * var1.d27, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 5.0 * var1.d10 * var1.d27, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 15.0 * var1.d10 * var1.d14, 0.3 * var1.d10 * var1.ъС2.Iс, -0.4, 0.0);
      } else if (RecoveredKtClass.西(var0.item, RecoveredKrClass.I)) {
         RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d12 * var1.ъС2.Iн);
         RecoveredKvClass.з(var1.poseStack, 0.0 * var1.d14 * var1.ъС2.Iн);
         RecoveredKvClass.з(var1.poseStack, 0.0 * var1.d15 * var1.ъС2.Iн);
         RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d14 * var1.ъС2.Iн);
         RecoveredKvClass.л(var1.poseStack, -0.1 * var1.d27 * var1.ъС2.Iн);
         RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d14 * var1.ъС2.Iн);
         RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10 * var1.d15 * var1.ъС2.Iн);
         RecoveredKvClass.з(var1.poseStack, -0.3 * var1.d25 * var1.ъС2.Iн);
         RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d25 * var1.ъС2.Iн);
         RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d25 * var1.ъС2.Iн);
         RecoveredKvClass.Ъ(var1.poseStack, 20.0 * var1.d12 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 40.0 * var1.d12 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d26 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d11 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -45.0 * var1.d14 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -10.0 * var1.d15 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -95.0 * var1.d25 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.л(var1.poseStack, 20.0 * var1.d25 * var1.d10 * var1.ъС2.Iн, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(
            var1.poseStack,
            RecoveredKvClass.ж(20.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iш) * var1.d13, -60.0, 60.0) * var1.ъС2.Iн,
            0.5 * var1.d10,
            -0.5,
            0.0
         );
      } else if (!RecoveredKtClass.西(var0.item, RecoveredKrClass.т)
         && !RecoveredKtClass.西(var0.item, Items.MACE)
         && !var1.string.equals("trident")
         && !var1.string.equals("spear")
         && !RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч)) {
         if (RecoveredKtClass.西(var0.item, RecoveredKrClass.ц)) {
            RecoveredKvClass.л(var1.poseStack, 0.6 * var1.d12);
            RecoveredKvClass.з(var1.poseStack, -0.5 * var1.d12);
            RecoveredKvClass.з(var1.poseStack, -0.3 * var1.d25);
            RecoveredKvClass.л(var1.poseStack, -0.3 * var1.d25);
            RecoveredKvClass.л(var1.poseStack, -0.4 * var1.d11);
            RecoveredKvClass.з(var1.poseStack, 0.1 * var1.d11);
            RecoveredKvClass.л(var1.poseStack, -0.1 * var1.d15);
            RecoveredKvClass.rotateX(var1.poseStack, -130.0 * var1.d12);
            RecoveredKvClass.rotateX(var1.poseStack, 70.0 * var1.d25);
            RecoveredKvClass.rotateX(var1.poseStack, 40.0 * var1.d11);
            RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.d15);
            RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.d26);
            RecoveredKvClass.rotateX(var1.poseStack, -10.0 * var1.d27);
         } else {
            RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d13);
            RecoveredKvClass.Ъ(var1.poseStack, -0.1 * var1.d10 * var1.d13);
            RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d26);
            RecoveredKvClass.з(var1.poseStack, -0.05 * var1.d14);
            RecoveredKvClass.л(var1.poseStack, 0.25 * var1.d14);
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d13);
            RecoveredKvClass.Ъ(var1.poseStack, 5.0 * var1.d11, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -25.0 * var1.d14, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 5.0 * var1.d26, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Э(var1.poseStack, -5.0 * var1.d10 * var1.d25);
            RecoveredKvClass.И(var1.poseStack, 15.0 * var1.d10 * var1.d25);
            RecoveredKvClass.Ъ(var1.poseStack, -2.0 * var1.d27, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.з(var1.poseStack, 5.0 * var1.d10 * var1.d27, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.л(var1.poseStack, 5.0 * var1.d10 * var1.d27, 0.3 * var1.d10, -0.4, 0.0);
         }
      } else if (var1.ъС2.тТ && var1.ъС2.то && !var0.breakingBlock && RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
         RecoveredKvClass.з(var1.poseStack, 0.2 * var1.d12 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, -0.5 * var1.d10 * var1.d12 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, -0.5 * var1.d12 * var1.ъС2.IЦ);
         RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d14 * var1.ъС2.IЦ);
         RecoveredKvClass.з(var1.poseStack, 0.0 * var1.d15 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d14 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, -0.1 * var1.d27 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d14 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10 * var1.d15 * var1.ъС2.IЦ);
         RecoveredKvClass.з(var1.poseStack, -0.3 * var1.d25 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d25 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10 * var1.d25 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, 20.0 * var1.d12 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, 70.0 * var1.d10 * var1.d12 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 30.0 * var1.d12 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d26 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d11 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -25.0 * var1.d14 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -10.0 * var1.d15 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -75.0 * var1.d25 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
      } else if ((!var1.ъС2.тТ || var0.breakingBlock || !RecoveredKtClass.西(var0.item, RecoveredKrClass.т))
         && !var1.string.equals("trident")
         && !var1.string.equals("spear")) {
         if ((!var1.ъС2.тТ || var0.breakingBlock) && RecoveredKtClass.西(var0.item, RecoveredKrClass.т)
            || RecoveredKtClass.西(var0.item, Items.MACE)
            || RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч)
            || var0.breakingBlock && var1.string.equals("trident")) {
            RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d12);
            RecoveredKvClass.з(var1.poseStack, 0.0 * var1.d14);
            RecoveredKvClass.з(var1.poseStack, 0.0 * var1.d15);
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d14);
            RecoveredKvClass.л(var1.poseStack, -0.1 * var1.d27);
            RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d14);
            RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10 * var1.d15);
            RecoveredKvClass.з(var1.poseStack, -0.3 * var1.d25);
            RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d25);
            RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d25);
            RecoveredKvClass.Ъ(var1.poseStack, 20.0 * var1.d12, 0.3 * var1.d10, -0.4, 0.0);
            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.Ч) && var0.breakingBlock) {
               RecoveredKvClass.з(var1.poseStack, -60.0 * var1.d10 * var1.d12, 0.3 * var1.d10, -0.4, 0.0);
            } else {
               RecoveredKvClass.з(var1.poseStack, -40.0 * var1.d10 * var1.d12, 0.3 * var1.d10, -0.4, 0.0);
            }

            RecoveredKvClass.Ъ(var1.poseStack, 30.0 * var1.d12, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d26, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d11, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -45.0 * var1.d14, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -10.0 * var1.d15, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -95.0 * var1.d25, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Э(var1.poseStack, RecoveredKvClass.ж(30.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iш * 2.0) * var1.d13, 0.0, 30.0));
            RecoveredKvClass.л(var1.poseStack, -0.2 * RecoveredKvClass.тк(var1.ъС2.Iш * 2.0) * var1.d13);
         } else {
            RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d13);
            RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d13);
            RecoveredKvClass.з(var1.poseStack, -0.1 * var1.d26);
            RecoveredKvClass.з(var1.poseStack, -0.15 * var1.d14);
            RecoveredKvClass.л(var1.poseStack, 0.1 * var1.d14);
            RecoveredKvClass.л(var1.poseStack, -0.3 * var1.d13);
            RecoveredKvClass.Ъ(var1.poseStack, 20.0 * var1.d11, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -40.0 * var1.d14, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, -20.0 * var1.d14, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Ъ(var1.poseStack, 5.0 * var1.d26, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Э(var1.poseStack, -5.0 * var1.d10 * var1.d25);
            RecoveredKvClass.И(var1.poseStack, 15.0 * var1.d10 * var1.d25);
            if (RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
               RecoveredKvClass.з(var1.poseStack, -0.15 * var1.d15);
               RecoveredKvClass.з(var1.poseStack, -0.15 * var1.d25);
               RecoveredKvClass.И(var1.poseStack, -10.0 * var1.d10 * var1.d25);
               RecoveredKvClass.rotateX(var1.poseStack, -25.0 * var1.d15);
               RecoveredKvClass.rotateX(var1.poseStack, -20.0 * var1.d25);
               RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.d12);
            }

            if (!RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
               RecoveredKvClass.Ъ(var1.poseStack, -5.0 * var1.d27, 0.3 * var1.d10, -0.4, 0.0);
            }

            RecoveredKvClass.з(var1.poseStack, 10.0 * var1.d10 * var1.d27, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.л(var1.poseStack, 5.0 * var1.d10 * var1.d27, 0.3 * var1.d10, -0.4, 0.0);
            RecoveredKvClass.Э(var1.poseStack, RecoveredKvClass.ж(30.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iш * 2.0) * var1.d13, 0.0, 30.0));
            RecoveredKvClass.л(var1.poseStack, -0.2 * RecoveredKvClass.тк(var1.ъС2.Iш * 2.0) * var1.d13);
         }
      } else if (RecoveredKtClass.西(var0.item, RecoveredKrClass.т)) {
         RecoveredKvClass.з(var1.poseStack, -0.2 * var1.d12 * var1.ъС2.IЦ);
         RecoveredKvClass.з(var1.poseStack, -0.15 * var1.d14 * var1.ъС2.IЦ);
         RecoveredKvClass.з(var1.poseStack, -0.25 * var1.d15 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d14 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, -0.1 * var1.d27 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d14 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, 0.15 * var1.d10 * var1.d15 * var1.ъС2.IЦ);
         RecoveredKvClass.з(var1.poseStack, -0.45 * var1.d25 * var1.ъС2.IЦ);
         RecoveredKvClass.л(var1.poseStack, 0.2 * var1.d25 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d25 * var1.ъС2.IЦ);
         RecoveredKvClass.Ъ(var1.poseStack, 20.0 * var1.d12 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.з(var1.poseStack, -70.0 * var1.d10 * var1.d12 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 30.0 * var1.d12 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d26 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, 10.0 * var1.d11 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -55.0 * var1.d14 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -15.0 * var1.d15 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
         RecoveredKvClass.Ъ(var1.poseStack, -95.0 * var1.d25 * var1.ъС2.IЦ, 0.3 * var1.d10, -0.4, 0.0);
      } else {
         if (var1.string.equals("trident")) {
            RecoveredKvClass.л(var1.poseStack, -0.5 * var1.d12 * var1.ъС2.I8);
            RecoveredKvClass.з(var1.poseStack, 0.1 * var1.d12 * var1.ъС2.I8);
         } else {
            RecoveredKvClass.л(var1.poseStack, 0.0 * var1.d12 * var1.ъС2.I8);
            RecoveredKvClass.з(var1.poseStack, 0.37 * var1.d12 * var1.ъС2.I8);
         }

         RecoveredKvClass.Ъ(var1.poseStack, -0.15 * var1.d10 * var1.d12 * var1.ъС2.I8);
         if (var1.string.equals("trident")) {
            RecoveredKvClass.з(var1.poseStack, -0.25 * var1.d15 * var1.ъС2.I8);
         } else {
            RecoveredKvClass.з(var1.poseStack, -0.35 * var1.d15 * var1.ъС2.I8);
            RecoveredKvClass.з(var1.poseStack, -0.25 * RecoveredKpClass.с(var1.d13) * var1.ъС2.I8);
         }

         RecoveredKvClass.з(var1.poseStack, 0.14 * var1.d25 * var1.ъС2.I8);
         RecoveredKvClass.л(var1.poseStack, -0.2 * var1.d25 * var1.ъС2.I8);
         RecoveredKvClass.Ъ(var1.poseStack, -0.1 * var1.d10 * var1.d14 * var1.ъС2.I8);
         RecoveredKvClass.Ъ(var1.poseStack, -0.1 * var1.d10 * var1.d25 * var1.ъС2.I8);
         RecoveredKvClass.Ъ(var1.poseStack, -0.1 * var1.d10 * var1.d15 * var1.ъС2.I8);
         if (var1.string.equals("trident")) {
            RecoveredKvClass.Э(var1.poseStack, 80.0 * var1.d12 * var1.d10 * var1.ъС2.I8);
         } else {
            RecoveredKvClass.Э(var1.poseStack, 20.0 * var1.d12 * var1.d10 * var1.ъС2.I8);
            RecoveredKvClass.И(var1.poseStack, 6.0 * var1.d12 * var1.d10 * var1.ъС2.I8);
         }

         RecoveredKvClass.Э(var1.poseStack, 5.0 * var1.d25 * var1.d10 * var1.ъС2.I8);
         RecoveredKvClass.rotateX(var1.poseStack, -40.0 * var1.d12 * var1.ъС2.I8);
         RecoveredKvClass.rotateX(var1.poseStack, 15.0 * var1.d15 * var1.ъС2.I8);
         RecoveredKvClass.rotateX(var1.poseStack, 15.0 * var1.d14 * var1.ъС2.I8);
         RecoveredKvClass.rotateX(var1.poseStack, 20.0 * var1.d25 * var1.ъС2.I8);
         RecoveredKvClass.rotateX(var1.poseStack, 10.0 * var1.d25 * var1.ъС2.I8);
         RecoveredKvClass.rotateX(var1.poseStack, -10.0 * var1.d26 * var1.ъС2.I8);
         RecoveredKvClass.Э(var1.poseStack, RecoveredKvClass.ж(10.0 * var1.d10 * RecoveredKvClass.тк(var1.ъС2.Iш * 2.0) * var1.d13, 0.0, 30.0) * var1.ъС2.I8);
         RecoveredKvClass.л(var1.poseStack, -0.1 * RecoveredKvClass.тк(var1.ъС2.Iш * 2.0) * var1.d13 * var1.ъС2.I8);
      }
   }

   public static final class PoseFrame {
      private double d14;
      private double d20;
      private RecoveredKwClass ъГ2;
      private double d26;
      private double d6;
      private AbstractClientPlayer abstractClientPlayer;
      private double d35;
      private double d21;
      private double d2;
      private int n;
      private int n2;
      private double d10;
      private double d32;
      private String string;
      private double d39;
      private double d28;
      private double d31;
      private double d8;
      private double d22;
      private double d13;
      private double d9;
      private double d;
      private double d16;
      private double d18;
      private double d29;
      private boolean bl2;
      private double d11;
      private double d34;
      private double d30;
      private PoseStack poseStack;
      private double d41;
      private double d40;
      private double d17;
      private double d25;
      private double d37;
      private double d3;
      private double d5;
      private double d24;
      private double d19;
      private double d4;
      private double d12;
      private double d38;
      private double d27;
      private double d33;
      private double d7;
      private double d43;
      private double d42;
      private RecoveredKmClass ъС2;
      private double d23;
      private boolean bl;
      private double d44;
      private InteractionHand interactionHand;
      private double d36;
      private double d15;

      private PoseFrame() {
      }
   }
}
