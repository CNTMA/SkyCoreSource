package ru.skycore.module.misc;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.network.chat.Component;
import ru.skycore.client.SkycoreClient;
import ru.skycore.mixin.OptionsMixin_v;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredXdClass;

public final class AutoSettingsModule extends Module {
   public static final String WARNING = "Будут применены настройки Minecraft из профиля Skycore, после чего игра закроется. Ресурспаки не меняются. Включите AutoSettings ещё раз для подтверждения.";
   private final AutoSettingsModule.ClientAccess client;
   private boolean confirmed;

   public AutoSettingsModule(AutoSettingsModule.ClientAccess var1) {
      super("AutoSettings", "Применяет профиль настроек Minecraft и закрывает игру после подтверждения", Category.MISC);
      this.client = var1;
   }

   @Override
   public boolean supportsHoldBind() {
      return false;
   }

   private void disableSilently() {
      runSilently(() -> this.setEnabled(false));
   }

   @Override
   public void onEnable() {
      if (silent()) {
         this.confirmed = false;
         this.disableSilently();
      } else if (!this.confirmed) {
         this.confirmed = true;
         this.disableSilently();
         this.client
            .message(
               "Будут применены настройки Minecraft из профиля Skycore, после чего игра закроется. Ресурспаки не меняются. Включите AutoSettings ещё раз для подтверждения.",
               false
            );
      } else {
         this.confirmed = false;
         this.disableSilently();

         try {
            this.client.applyAndClose();
         } catch (IOException | RuntimeException var5) {
            AutoSettingsModule.class.getName();
            Object var10000 = null;
            this.client.message("Не удалось применить настройки Minecraft. Игра не будет закрыта.", true);
         }
      }
   }

   public AutoSettingsModule() {
      this(new AutoSettingsModule.MinecraftAccess());
   }

   public interface ClientAccess {
      void applyAndClose() throws IOException;

      void message(String var1, boolean var2);
   }

   public static final class MinecraftAccess implements AutoSettingsModule.ClientAccess {
      private static final SystemToastId TOAST = new SystemToastId(14000L);

      @Override
      public void applyAndClose() throws IOException {
         Minecraft var1 = Minecraft.getInstance();
         if (var1 != null && var1.options != null) {
            Options var2 = var1.options;
            OptionsMixin_v var3 = (OptionsMixin_v)var2;
            PreferredGraphicsApi var4 = var3.skycore$getStartupGraphicsBackend();
            boolean var5 = var3.skycore$getStartupExclusiveFullscreen();
            var2.save();
            Path var6 = var2.getFile().toPath();
            byte[] var7 = Files.readAllBytes(var6);
            String var8 = RecoveredXdClass.resource("minecraft-options.txt");
            String var9 = RecoveredXdClass.merge(new String(var7, StandardCharsets.UTF_8), var8);
            ArrayList var10 = new ArrayList();

            try {
               RecoveredXdClass.backupOnce(var6);
               var10.add(new AutoSettingsModule.PreviousFile(var6, var7));
               RecoveredXdClass.writeAtomic(var6, var9.getBytes(StandardCharsets.UTF_8));
               Path var24 = var1.gameDirectory.toPath().resolve("config");

               for (String var27 : List.of("sodium", "iris")) {
                  if (FabricLoader.getInstance().isModLoaded(var27)) {
                     String var14 = var27.equals("sodium") ? "sodium-options.json" : "iris.properties";
                     Path var15 = var24.resolve(var14);
                     byte[] var16 = Files.exists(var15) ? Files.readAllBytes(var15) : null;
                     String var17 = var16 == null ? "" : new String(var16, StandardCharsets.UTF_8);
                     byte[] var18 = mergeConfig(var14, var17, RecoveredXdClass.resource(var14));
                     RecoveredXdClass.backupOnce(var15);
                     var10.add(new AutoSettingsModule.PreviousFile(var15, var16));
                     RecoveredXdClass.writeAtomic(var15, var18);
                  }
               }

               loadPreservingStartup(var2, var3, var4, var5);
               var2.save();
               Map<String, String> var26 = RecoveredXdClass.parse(var8);
               Map<String, String> var28 = RecoveredXdClass.parse(Files.readString(var6));

               for (String var30 : List.of("fov", "renderDistance", "simulationDistance", "maxFps", "preferredGraphicsBackend")) {
                  if (!var26.get(var30).equals(var28.get(var30))) {
                     throw new IOException("Setting was not persisted: " + var30);
                  }
               }

               if (SkycoreClient.config() != null) {
                  SkycoreClient.config().save();
               }
            } catch (IOException | RuntimeException var23) {
               Exception var11 = var23;

               for (int var12 = var10.size() - 1; var12 >= 0; var12--) {
                  AutoSettingsModule.PreviousFile var13 = (AutoSettingsModule.PreviousFile)var10.get(var12);

                  try {
                     if (var13.bytes() == null) {
                        Files.deleteIfExists(var13.path());
                     } else {
                        RecoveredXdClass.writeAtomic(var13.path(), var13.bytes());
                     }
                  } catch (IOException var22) {
                     var11.addSuppressed(var22);
                  }
               }

               try {
                  loadPreservingStartup(var2, var3, var4, var5);
                  var1.resizeGui();
               } catch (RuntimeException var21) {
                  var11.addSuppressed(var21);
               }

               throw var23;
            }

            var1.stop();
         } else {
            throw new IOException("Client options are not ready");
         }
      }

      private static void loadPreservingStartup(Options var0, OptionsMixin_v var1, PreferredGraphicsApi var2, boolean var3) {
         try {
            var0.load();
         } finally {
            var1.skycore$setStartupGraphicsBackend(var2);
            var1.skycore$setStartupExclusiveFullscreen(var3);
         }
      }

      @Override
      public void message(String var1, boolean var2) {
         Minecraft var3 = Minecraft.getInstance();
         if (var2) {
            RecoveredQqClass.displayError(var1);
         } else {
            RecoveredQqClass.displayWarning(var1);
         }

         SystemToast.addOrUpdate(var3.gui.toastManager(), TOAST, Component.literal("AutoSettings"), Component.literal(var1));
      }

      private static byte[] mergeConfig(String var0, String var1, String var2) throws IOException {
         if (var0.endsWith(".json")) {
            JsonObject var9 = var1.isBlank() ? new JsonObject() : JsonParser.parseString(var1).getAsJsonObject();
            mergeJson(var9, JsonParser.parseString(var2).getAsJsonObject());
            return var9.toString().getBytes(StandardCharsets.UTF_8);
         } else {
            Properties var3 = new Properties();
            Properties var4 = new Properties();
            var3.load(new StringReader(var1));
            var4.load(new StringReader(var2));
            var4.remove("shaderPack");
            var3.putAll(var4);
            ByteArrayOutputStream var5 = new ByteArrayOutputStream();
            var3.store(var5, null);
            return var5.toByteArray();
         }
      }

      private MinecraftAccess() {
      }

      private static void mergeJson(JsonObject var0, JsonObject var1) {
         var1.entrySet().forEach(var1x -> {
            if (((JsonElement)var1x.getValue()).isJsonObject() && var0.has((String)var1x.getKey()) && var0.get((String)var1x.getKey()).isJsonObject()) {
               mergeJson(var0.getAsJsonObject((String)var1x.getKey()), ((JsonElement)var1x.getValue()).getAsJsonObject());
            } else {
               var0.add((String)var1x.getKey(), ((JsonElement)var1x.getValue()).deepCopy());
            }
         });
      }
   }

   public record PreviousFile(Path path, byte[] bytes) {
      public PreviousFile {
      }
   }
}
