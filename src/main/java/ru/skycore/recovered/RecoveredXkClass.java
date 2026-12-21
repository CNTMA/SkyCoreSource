package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

public final class RecoveredXkClass {
   private static void playMode(float var0, float var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && !(var0 <= 0.0F)) {
         Identifier var4 = Identifier.parse("skycore:client.enable" + (Math.floorMod(var2, 6) + 1));
         SimpleSoundInstance var5 = new SimpleSoundInstance(
            var4,
            SoundSource.MASTER,
            Math.max(0.0F, Math.min(var0, 1.0F)),
            Math.max(0.5F, Math.min(var1, 2.0F)),
            SoundInstance.createUnseededRandom(),
            false,
            0,
            Attenuation.NONE,
            0.0,
            0.0,
            0.0,
            true
         );
         var3.getSoundManager().play(var5);
      }
   }

   private RecoveredXkClass() {
   }

   public static void playDisable(float var0, float var1, int var2) {
      playMode(var0, var1, var2);
   }

   public static void playEnable(float var0, int var1) {
      playMode(var0, 1.0F, var1);
   }
}
