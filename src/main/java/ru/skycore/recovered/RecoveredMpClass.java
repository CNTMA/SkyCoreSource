package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;

public final class RecoveredMpClass {
   private static TextureTarget frame;
   private static boolean failed;
   private static boolean active;
   private static boolean ready;

   public static void render(RenderTarget var0) {
      if (!active) {
         release();
      } else if (!failed && var0 != null && var0.getColorTexture() != null) {
         try {
            if (!ready) {
               release();
               frame = new TextureTarget("skycore-autobag-frame", var0.width, var0.height, false, var0.getColorTexture().getFormat());
               RenderSystem.getDevice()
                  .createCommandEncoder()
                  .copyTextureToTexture(var0.getColorTexture(), frame.getColorTexture(), 0, 0, 0, 0, 0, var0.width, var0.height);
               ready = true;
            } else if (frame.width == var0.width && frame.height == var0.height) {
               RenderSystem.getDevice()
                  .createCommandEncoder()
                  .copyTextureToTexture(frame.getColorTexture(), var0.getColorTexture(), 0, 0, 0, 0, 0, var0.width, var0.height);
            } else {
               failed = true;
               ready = false;
               release();
            }
         } catch (RuntimeException var5) {
            failed = true;
            ready = false;
            release();
         }
      }
   }

   public static void begin() {
      active = true;
      ready = false;
      failed = false;
   }

   public static boolean ready() {
      return ready;
   }

   private static void release() {
      if (frame != null) {
         frame.destroyBuffers();
         frame = null;
      }
   }

   private RecoveredMpClass() {
   }

   public static void end() {
      active = false;
      ready = false;
      failed = false;
   }

   public static boolean active() {
      return active;
   }

   public static boolean failed() {
      return failed;
   }
}
