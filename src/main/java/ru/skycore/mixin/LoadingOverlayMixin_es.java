package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredRbClass;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin_es {
   @Shadow
   @Final
   private boolean fadeIn;
   @Shadow
   private long fadeInStart;
   @Shadow
   private long fadeOutStart;
   @Unique
   private static final Identifier skycore$background = Identifier.parse("skycore:textures/gui/main_menu_new.png");
   @Unique
   private static final Identifier skycore$logo = Identifier.parse("skycore:textures/gui/loading_logo.png");
   @Unique
   private static final int skycore$backgroundW = 1672;
   @Unique
   private static final int skycore$backgroundH = 941;
   @Unique
   private static final int skycore$logoTextureSize = 512;
   @Unique
   private static final long skycore$logoAppearDurationMs = 900L;
   @Unique
   private static final double skycore$pulseDurationMs = 3800.0;
   @Unique
   private long skycore$logoStartedAtMs = -1L;

   public LoadingOverlayMixin_es() {
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
   private void skycore$renderCustomLoading(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!this.fadeIn && RecoveredRbClass.showInitialWhiteScreen()) {
         var1.fill(0, 0, var1.guiWidth(), var1.guiHeight(), -1);
         var5.cancel();
      } else {
         var5.cancel();
         Minecraft var6 = Minecraft.getInstance();
         long var7 = Util.getMillis();
         if (this.fadeIn && this.fadeInStart < 0L) {
            this.fadeInStart = var7;
         }

         float var9 = this.fadeOutStart < 0L ? -1.0F : (float)(var7 - this.fadeOutStart) / 1000.0F;
         if (var9 >= 2.0F) {
            var6.gui.setOverlay(null);
         } else {
            int var10 = var1.guiWidth();
            int var11 = var1.guiHeight();
            if (var10 > 0 && var11 > 0) {
               var1.fill(0, 0, var10, var11, -16184817);
               ResourceManager var12 = var6.getResourceManager();
               if (var12.getResource(skycore$background).isPresent()) {
                  float var13 = 1.7768332F;
                  float var14 = (float)var10 / var11;
                  float var15 = 0.0F;
                  float var16 = 0.0F;
                  int var17 = 1672;
                  int var18 = 941;
                  if (var14 > var13) {
                     var18 = Math.max(1, Math.round(1672.0F / var14));
                     var16 = (941 - var18) * 0.5F;
                  } else if (var14 < var13) {
                     var17 = Math.max(1, Math.round(941.0F * var14));
                     var15 = (1672 - var17) * 0.5F;
                  }

                  var1.blit(RenderPipelines.GUI_TEXTURED, skycore$background, 0, 0, var15, var16, var10, var11, var17, var18, 1672, 941, -1);
               }

               var1.nextStratum();
               var1.fill(0, 0, var10, var11, -671088640);
               var1.nextStratum();
               if (!var12.getResource(skycore$logo).isEmpty()) {
                  if (this.skycore$logoStartedAtMs < 0L) {
                     this.skycore$logoStartedAtMs = var7;
                  }

                  float var25 = skycore$smoothstep((float)(var7 - this.skycore$logoStartedAtMs) / 900.0F);
                  double var26 = Math.max(0L, var7 - this.skycore$logoStartedAtMs - 900L);
                  float var27 = 0.5F + 0.5F * (float)Math.cos(var26 * 0.0016534698176788386);
                  var27 = skycore$smoothstep(var27);
                  int var29 = SkycoreClient.themes().accent();
                  int var30 = skycore$lighten(var29, 0.36F + 0.6F * var27);
                  int var19 = skycore$shade(var30, 0.52F + 0.48F * var27);
                  int var20 = Math.round(255.0F * var25);
                  int var21 = var20 << 24 | var19 & 16777215;
                  int var22 = Math.max(64, Math.min(128, Math.round(var11 * 0.2F)));
                  int var23 = (var10 - var22) / 2;
                  int var24 = (var11 - var22) / 2;
                  var1.blit(RenderPipelines.GUI_TEXTURED, skycore$logo, var23, var24, 0.0F, 0.0F, var22, var22, 512, 512, 512, 512, var21);
               }
            }
         }
      }
   }

   @Unique
   private static float skycore$smoothstep(float var0) {
      var0 = Math.max(0.0F, Math.min(1.0F, var0));
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   @Unique
   private static int skycore$shade(int var0, float var1) {
      int var2 = Math.round((var0 >>> 16 & 0xFF) * var1);
      int var3 = Math.round((var0 >>> 8 & 0xFF) * var1);
      int var4 = Math.round((var0 & 0xFF) * var1);
      return 0xFF000000 | var2 << 16 | var3 << 8 | var4;
   }

   @Unique
   private static int skycore$lighten(int var0, float var1) {
      int var2 = var0 >>> 16 & 0xFF;
      int var3 = var0 >>> 8 & 0xFF;
      int var4 = var0 & 0xFF;
      int var5 = Math.min(255, Math.round(var2 + (255 - var2) * var1));
      int var6 = Math.min(255, Math.round(var3 + (255 - var3) * var1));
      int var7 = Math.min(255, Math.round(var4 + (255 - var4) * var1));
      return 0xFF000000 | var5 << 16 | var6 << 8 | var7;
   }
}
