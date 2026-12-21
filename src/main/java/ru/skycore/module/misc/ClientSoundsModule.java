package ru.skycore.module.misc;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.recovered.RecoveredXkClass;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class ClientSoundsModule extends Module {
   private static final String[] SOUND_MODES = new String[]{"Mode 1", "Mode 2", "Mode 3", "Mode 4", "Mode 5", "Mode 6"};
   private final ModeSetting disableEffect;
   private long lastSoundAt;
   private final ModeSetting sound = this.add(new ModeSetting("Sound", SOUND_MODES[0], SOUND_MODES));
   private static final long SOUND_BATCH_NS = 90000000L;
   private final NumberSetting volume = this.add(new NumberSetting("Volume", "", 70.0, 0.0, 100.0, 1.0, "%"));

   @Native
   public void onModuleToggle(Module var1, boolean var2) {
      if (!(var1 instanceof ClickGUIModule) && (var1 == this || this.isEnabled())) {
         long var3 = System.nanoTime();
         if (var3 - this.lastSoundAt >= 90000000L) {
            this.lastSoundAt = var3;
            float var5 = this.volume.get().floatValue() / 100.0F;
            int var6 = this.soundModeIndex();
            if (var2) {
               RecoveredXkClass.playEnable(var5, var6);
            } else {
               float var7 = this.disablePitch();
               if (this.disableEffect.is("Soft Fade")) {
                  var5 *= 0.72F;
               }

               RecoveredXkClass.playDisable(var5, var7, var6);
            }
         }
      }
   }

   public ClientSoundsModule() {
      super("Client Sounds", "Plays sounds when modules are toggled", Category.MISC);
      this.disableEffect = this.add(new ModeSetting("Disable Effect", "Pitch Down", "Pitch Down", "Deeper", "Soft Fade"));
      this.setEnabled(true);
   }

   private int soundModeIndex() {
      String var1 = this.sound.get();

      for (int var2 = 0; var2 < SOUND_MODES.length; var2++) {
         if (SOUND_MODES[var2].equals(var1)) {
            return var2;
         }
      }

      return 0;
   }

   private float disablePitch() {
      return switch ((String)this.disableEffect.get()) {
         case "Deeper" -> 0.5F;
         case "Soft Fade" -> 0.68F;
         default -> 0.58F;
      };
   }

   private static int __adl_guard_6285076aff219df9() {
      return 421802315;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/misc/ClientSoundsModule", ClientSoundsModule.class);
   }
}
