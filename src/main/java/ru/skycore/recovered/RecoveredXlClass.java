package ru.skycore.recovered;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

public final class RecoveredXlClass {
   private static RecoveredXlClass.ReverbValues appliedReverb;
   private static long context;
   private static final Map<Integer, Integer> LOWPASS = new HashMap<>();
   private static int effect;
   private static int slot;
   private static boolean failureReported;
   private static boolean unsupported;
   private static final Set<Integer> ATTACHED = new HashSet<>();

   public static void prune(Set<Integer> var0) {
      if (ready()) {
         ATTACHED.retainAll(var0);

         for (int var2 : new HashSet<>(LOWPASS.keySet())) {
            if (!var0.contains(var2)) {
               ATTACHED.remove(var2);
               Integer var3 = LOWPASS.remove(var2);
               if (var3 != null && var3 > 0) {
                  EXTEfx.alDeleteFilters(var3);
               }
            }
         }
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static boolean ready() {
      long var0 = ALC10.alcGetCurrentContext();
      if (var0 == 0L) {
         return false;
      }

      if (var0 != context) {
         LOWPASS.clear();
         ATTACHED.clear();
         slot = 0;
         effect = 0;
         appliedReverb = null;
         context = var0;
         unsupported = false;
         failureReported = false;
         long var2 = ALC10.alcGetContextsDevice(var0);
         if (var2 == 0L || !ALC10.alcIsExtensionPresent(var2, "ALC_EXT_EFX")) {
            unsupported = true;
         }
      }

      return !unsupported;
   }

   public static void detach(int var0) {
      if (var0 > 0 && ready()) {
         AL10.alSourcei(var0, 131077, 0);
         AL11.alSource3i(var0, 131078, 0, 0, 0);
         AL10.alGetError();
         ATTACHED.remove(var0);
      }
   }

   private RecoveredXlClass() {
   }

   private static boolean configureReverb(RecoveredXlClass.ReverbValues var0) {
      if (!var0.enabled()) {
         return false;
      }

      if (effect == 0 || slot == 0) {
         effect = EXTEfx.alGenEffects();
         slot = EXTEfx.alGenAuxiliaryEffectSlots();
         if (effect <= 0 || slot <= 0) {
            return false;
         }

         appliedReverb = null;
      }

      if (var0.equals(appliedReverb)) {
         return true;
      }

      EXTEfx.alAuxiliaryEffectSlotf(slot, 2, 0.0F);
      EXTEfx.alEffecti(effect, 32769, 1);
      EXTEfx.alEffectf(effect, 1, clamp(var0.density(), 0.0F, 1.0F));
      EXTEfx.alEffectf(effect, 2, clamp(var0.diffusion(), 0.0F, 1.0F));
      EXTEfx.alEffectf(effect, 3, clamp(var0.gain(), 0.0F, 1.0F));
      EXTEfx.alEffectf(effect, 4, clamp(var0.gainHF(), 0.0F, 1.0F));
      EXTEfx.alEffectf(effect, 5, clamp(var0.decayTime(), 0.1F, 20.0F));
      EXTEfx.alEffectf(effect, 6, clamp(var0.decayHFRatio(), 0.1F, 2.0F));
      EXTEfx.alEffectf(effect, 7, clamp(var0.reflectionsGain(), 0.0F, 3.16F));
      EXTEfx.alEffectf(effect, 8, clamp(var0.reflectionsDelay(), 0.0F, 0.3F));
      EXTEfx.alEffectf(effect, 9, clamp(var0.lateGain(), 0.0F, 10.0F));
      EXTEfx.alEffectf(effect, 10, clamp(var0.lateDelay(), 0.0F, 0.1F));
      EXTEfx.alEffectf(effect, 11, clamp(var0.airAbsorptionHF(), 0.892F, 1.0F));
      EXTEfx.alEffectf(effect, 12, 0.0F);
      EXTEfx.alEffecti(effect, 13, 1);
      EXTEfx.alAuxiliaryEffectSloti(slot, 1, effect);
      EXTEfx.alAuxiliaryEffectSlotf(slot, 2, 1.0F);
      if (AL10.alGetError() != 0) {
         return false;
      }

      appliedReverb = var0;
      return true;
   }

   private static boolean applyOnce(int var0, RecoveredXlClass.SourceValues var1, RecoveredXlClass.ReverbValues var2) {
      int var3 = 0;
      int var4 = !(var1.gain() < 0.9999F) && !(var1.gainHF() < 0.9999F) ? 0 : 1;
      if (var4 != 0) {
         var3 = LOWPASS.computeIfAbsent(var0, var0x -> {
            int var1x = EXTEfx.alGenFilters();
            if (var1x > 0) {
               EXTEfx.alFilteri(var1x, 32769, 1);
            }

            return var1x;
         });
         if (var3 <= 0) {
            return false;
         }

         EXTEfx.alFilterf(var3, 1, clamp(var1.gain(), 0.0F, 1.0F));
         EXTEfx.alFilterf(var3, 2, clamp(var1.gainHF(), 0.0F, 1.0F));
      }

      if (var1.reverb() && !configureReverb(var2)) {
         return false;
      }

      AL10.alSourcei(var0, 131077, var3);
      AL11.alSource3i(var0, 131078, var1.reverb() ? slot : 0, 0, var3);
      int var5 = AL10.alGetError() == 0 ? 1 : 0;
      if (var5 != 0) {
         ATTACHED.add(var0);
      }

      return var5 != 0;
   }

   public static void release() {
      if (ALC10.alcGetCurrentContext() == context && context != 0L) {
         for (int var1 : ATTACHED) {
            AL10.alSourcei(var1, 131077, 0);
            AL11.alSource3i(var1, 131078, 0, 0, 0);
         }

         ATTACHED.clear();
         AL10.alGetError();

         for (int var6 : LOWPASS.values()) {
            if (var6 > 0) {
               EXTEfx.alDeleteFilters(var6);
            }
         }

         LOWPASS.clear();
         if (slot > 0) {
            EXTEfx.alAuxiliaryEffectSloti(slot, 1, 0);
            EXTEfx.alDeleteAuxiliaryEffectSlots(slot);
         }

         if (effect > 0) {
            EXTEfx.alDeleteEffects(effect);
         }

         slot = 0;
         effect = 0;
         appliedReverb = null;
         AL10.alGetError();
      } else {
         LOWPASS.clear();
         ATTACHED.clear();
         slot = 0;
         effect = 0;
         appliedReverb = null;
      }
   }

   public static void apply(int var0, RecoveredXlClass.SourceValues var1, RecoveredXlClass.ReverbValues var2) {
      if (var0 > 0 && ready()) {
         if (!var1.bypass() && (!(var1.gain() >= 0.9999F) || !(var1.gainHF() >= 0.9999F) || var1.reverb())) {
            if (!applyOnce(var0, var1, var2)) {
               release();
               if (!applyOnce(var0, var1, var2)) {
                  if (!failureReported) {
                     failureReported = true;
                  }

                  unsupported = true;
               }
            }
         } else {
            detach(var0);
         }
      }
   }

   public record ReverbValues(
      boolean enabled,
      float density,
      float diffusion,
      float gain,
      float gainHF,
      float decayTime,
      float decayHFRatio,
      float reflectionsGain,
      float reflectionsDelay,
      float lateGain,
      float lateDelay,
      float airAbsorptionHF
   ) {
      public ReverbValues {
      }

      public static RecoveredXlClass.ReverbValues off() {
         return new RecoveredXlClass.ReverbValues(false, 0.2F, 0.6F, 0.15F, 0.8F, 0.1F, 0.7F, 0.0F, 0.0F, 0.0F, 0.0F, 0.99F);
      }
   }

   public record SourceValues(float gain, float gainHF, boolean reverb, boolean bypass) {
      public SourceValues {
      }
   }
}
