package ru.skycore.module.misc;

import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.network.chat.Component;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;

public final class OptimizationModule extends Module {
   private final OptimizationModule.ClientAccess client;
   private static final SystemToastId TOAST = new SystemToastId(10000L);
   private boolean confirmed;
   public static final String RESTART_WARNING = "Надо перезапустить Майнкрафт, чтобы включить Optimization. Включите модуль ещё раз: будет выбран Prefer Vulkan и игра закроется.";

   @Override
   public void onEnable() {
      if (silent()) {
         this.confirmed = false;
         if (!this.client.applied()) {
            this.disableSilently();
         }
      } else if (!this.client.applied()) {
         if (!this.confirmed) {
            this.confirmed = true;
            this.disableSilently();
            this.client
               .message(
                  "Надо перезапустить Майнкрафт, чтобы включить Optimization. Включите модуль ещё раз: будет выбран Prefer Vulkan и игра закроется.", false
               );
         } else {
            this.confirmed = false;

            try {
               this.client.applyAndClose();
            } catch (IOException | RuntimeException var5) {
               this.disableSilently();
               this.client.message("Не удалось сохранить Prefer Vulkan. Попробуйте включить Optimization ещё раз.", true);
            }
         }
      }
   }

   public OptimizationModule(OptimizationModule.ClientAccess var1) {
      super("Optimization", "Включает Prefer Vulkan и закрывает Майнкрафт после подтверждения", Category.MISC);
      this.client = var1;
   }

   @Override
   public boolean supportsHoldBind() {
      return false;
   }

   public OptimizationModule() {
      this(new OptimizationModule.MinecraftAccess());
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> this.synchronizePreference());
   }

   public void synchronizePreference() {
      boolean var1 = this.client.applied();
      if (this.isEnabled() != var1) {
         this.confirmed = false;
         runSilently(() -> this.setEnabled(var1));
      }
   }

   @Override
   public boolean canDisable() {
      return !this.client.applied();
   }

   private void disableSilently() {
      runSilently(() -> this.setEnabled(false));
   }

   public interface ClientAccess {
      void applyAndClose() throws IOException;

      void message(String var1, boolean var2);

      boolean applied();
   }

   public static final class MinecraftAccess implements OptimizationModule.ClientAccess {
      @Override
      public void applyAndClose() throws IOException {
         Minecraft var1 = Minecraft.getInstance();
         PreferredGraphicsApi var2 = (PreferredGraphicsApi)var1.options.preferredGraphicsBackend().get();

         try {
            var1.options.preferredGraphicsBackend().set(PreferredGraphicsApi.VULKAN);
            var1.options.save();
            boolean var3 = Files.readAllLines(var1.gameDirectory.toPath().resolve("options.txt"))
               .stream()
               .anyMatch("preferredGraphicsBackend:\"vulkan\""::equals);
            if (!var3) {
               throw new IOException("Graphics preference was not saved");
            }

            if (SkycoreClient.config() != null) {
               SkycoreClient.config().save();
            }
         } catch (IOException | RuntimeException var7) {
            var1.options.preferredGraphicsBackend().set(var2);
            var1.options.save();
            throw var7;
         }

         var1.stop();
      }

      @Override
      public void message(String var1, boolean var2) {
         Minecraft var3 = Minecraft.getInstance();
         if (var2) {
            RecoveredQqClass.displayError(var1);
         } else {
            RecoveredQqClass.displayWarning(var1);
         }

         SystemToast.addOrUpdate(var3.gui.toastManager(), OptimizationModule.TOAST, Component.literal("SkyCore Client"), Component.literal(var1));
      }

      private MinecraftAccess() {
      }

      @Override
      public boolean applied() {
         Minecraft var1 = Minecraft.getInstance();
         return var1 != null && var1.options != null && var1.options.preferredGraphicsBackend().get() == PreferredGraphicsApi.VULKAN;
      }
   }
}
