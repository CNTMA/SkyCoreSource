package ru.skycore.module.render;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredQnClass;

public final class ItemHLModule extends Module {
   private static final double MAX_DISTANCE_SQR = 4096.0;

   private static void drawItemRing(Minecraft var0, ItemEntity var1, Vec3 var2) {
      int var3 = itemHighlightColor(var1.getItem());
      boolean var4 = isPulsingHighlight(var1.getItem());
      float var5 = var4 ? (float)(0.5 + 0.5 * Math.sin(System.nanoTime() / 2.05E8)) : 0.65F;
      float var6 = var4 ? 0.62F + var5 * 0.38F : 0.85F;
      double var7 = 0.22;
      double var9 = var2.y + 0.012;

      for (int var12 = 0; var12 < 48; var12++) {
         double var13 = var12 * Math.PI * 2.0 / 48.0;
         RecoveredQnClass.ScreenPoint var15 = RecoveredQnClass.projectToScreen(
            var0, new Vec3(var2.x + Math.cos(var13) * var7, var9, var2.z + Math.sin(var13) * var7)
         );
         if (var15 != null) {
            if (var4) {
               int var16 = Math.min(255, Math.round((0.14F + var5 * 0.25F) * 255.0F * 1.5F));
               RecoveredMfClass.rect(var15.x() - 2.8F, var15.y() - 2.8F, 5.6F, 5.6F).color(var16 << 24 | var3 & 16777215).radius(2.8F).draw();
               if (var12 % 4 == 0) {
                  double var17 = System.nanoTime() / 8.5E8 + var12 * 0.83;
                  double var19 = (0.035 + 0.065 * (0.5 + 0.5 * Math.sin(var17))) * 1.5;
                  RecoveredQnClass.ScreenPoint var21 = RecoveredQnClass.projectToScreen(
                     var0, new Vec3(var2.x + Math.cos(var13) * var7, var9 + var19, var2.z + Math.sin(var13) * var7)
                  );
                  if (var21 != null) {
                     int var22 = Math.min(255, Math.round(var16 * (0.65F + 0.35F * var5)));
                     RecoveredMfClass.rect(var21.x() - 1.65F, var21.y() - 1.65F, 3.3F, 3.3F).color(var22 << 24 | var3 & 16777215).radius(1.65F).draw();
                  }
               }
            }

            int var26 = Math.round(var6 * 255.0F);
            RecoveredMfClass.rect(var15.x() - 0.9F, var15.y() - 0.9F, 1.8F, 1.8F).color(var26 << 24 | var3 & 16777215).radius(0.9F).draw();
         }
      }
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      if (this.isEnabled()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null && var3.level != null && var3.getWindow() != null) {
            GuiGraphicsExtractor var4 = new GuiGraphicsExtractor(
               var3,
               var1,
               (int)Math.round(var3.mouseHandler.getScaledXPos(var3.getWindow())),
               (int)Math.round(var3.mouseHandler.getScaledYPos(var3.getWindow()))
            );
            RecoveredMhClass.enter2D(var4, var2);
            RecoveredMfClass.beginFrame();

            try {
               float var5 = var2.getGameTimeDeltaPartialTick(false);

               for (Entity var7 : var3.level.entitiesForRendering()) {
                  if (var7 instanceof ItemEntity var8 && !var8.isRemoved() && !var8.getItem().isEmpty() && !(var3.player.distanceToSqr(var8) > 4096.0)) {
                     drawItemRing(var3, var8, RecoveredQnClass.interpolatedPosition(var8, var5));
                  }
               }

               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         }
      }
   }

   private static Integer serverItemNameColor(ItemStack var0) {
      Component var1 = (Component)var0.get(DataComponents.CUSTOM_NAME);
      if (var1 == null) {
         return null;
      }

      int[] var2 = new int[]{-1};
      var1.getVisualOrderText().accept((var1x, var2xx, var3x) -> {
         TextColor var4x = var2xx.getColor();
         if (var2[0] == -1 && var4x != null && !Character.isWhitespace(var3x)) {
            var2[0] = var4x.getValue();
         }

         return var2[0] == -1;
      });
      if (var2[0] >= 0) {
         return 0xFF000000 | var2[0];
      }

      String var3 = var1.getString();

      for (int var4 = 0; var4 + 1 < var3.length(); var4++) {
         char var5 = var3.charAt(var4);
         if (var5 == '&' || var5 == 167) {
            char var6 = Character.toLowerCase(var3.charAt(var4 + 1));
            if (var6 == '#' && var4 + 8 <= var3.length()) {
               try {
                  return 0xFF000000 | Integer.parseInt(var3.substring(var4 + 2, var4 + 8), 16);
               } catch (NumberFormatException var10) {
               }
            }

            if (var6 == 'x' && var4 + 13 < var3.length()) {
               StringBuilder var7 = new StringBuilder(6);

               for (int var8 = var4 + 2; var8 + 1 < var3.length() && var7.length() < 6 && var3.charAt(var8) == var5; var8 += 2) {
                  char var9 = var3.charAt(var8 + 1);
                  if (Character.digit(var9, 16) < 0) {
                     break;
                  }

                  var7.append(var9);
               }

               if (var7.length() == 6) {
                  return 0xFF000000 | Integer.parseInt(var7.toString(), 16);
               }
            }

            int var14 = "0123456789abcdef".indexOf(var6);
            if (var14 >= 0) {
               int[] var15 = new int[]{
                  0, 170, 43520, 43690, 11141120, 11141290, 16755200, 11184810, 5592405, 5592575, 5635925, 5636095, 16733525, 16733695, 16777045, 16777215
               };
               return 0xFF000000 | var15[var14];
            }
         }
      }

      return null;
   }

   private static int itemHighlightColor(ItemStack var0) {
      if (var0.is(Items.GHAST_TEAR) || var0.is(Items.PLAYER_HEAD)) {
         Integer var1 = serverItemNameColor(var0);
         if (var1 != null) {
            return var1;
         }
      }

      if (var0.is(Items.ELYTRA)) {
         return -48054;
      } else if (customOrShard(var0)) {
         Integer var6 = serverItemNameColor(var0);
         return var6 != null ? var6 : -48054;
      } else if (valuableItem(var0)) {
         return -11173;
      } else {
         String var5 = BuiltInRegistries.ITEM.getKey(var0.getItem()).getPath();
         if (var5.startsWith("netherite_")) {
            return -4427521;
         } else {
            return var5.startsWith("diamond_") ? -9443329 : SkycoreClient.themes().accent() | 0xFF000000;
         }
      }
   }

   private static boolean isPulsingHighlight(ItemStack var0) {
      return valuableItem(var0) || var0.is(Items.ELYTRA) || customOrShard(var0);
   }

   private static boolean customOrShard(ItemStack var0) {
      if (!var0.is(Items.PLAYER_HEAD)
         && !var0.is(Items.ZOMBIE_HEAD)
         && !var0.is(Items.SKELETON_SKULL)
         && !var0.is(Items.WITHER_SKELETON_SKULL)
         && !var0.is(Items.CREEPER_HEAD)
         && !var0.is(Items.DRAGON_HEAD)
         && !var0.is(Items.PIGLIN_HEAD)
         && !var0.is(Items.GHAST_TEAR)
         && !var0.is(Items.ECHO_SHARD)
         && !var0.is(Items.AMETHYST_SHARD)
         && !var0.is(Items.PRISMARINE_SHARD)) {
         Component var1 = (Component)var0.get(DataComponents.CUSTOM_NAME);
         return var1 != null && var1.getStyle().getColor() != null;
      } else {
         return true;
      }
   }

   public ItemHLModule() {
      super("ItemHL", "Colored ground rings for dropped items", Category.RENDER);
   }

   private static boolean valuableItem(ItemStack var0) {
      return var0.is(Items.TOTEM_OF_UNDYING) || var0.is(Items.ENCHANTED_GOLDEN_APPLE) || var0.is(Items.GOLDEN_APPLE);
   }
}
