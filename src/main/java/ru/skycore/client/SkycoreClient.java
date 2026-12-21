package ru.skycore.client;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.EndMain;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Util;
import ru.skycore.command.CommandManager;
import ru.skycore.config.ConfigManager;
import ru.skycore.config.MacroManager;
import ru.skycore.config.NamedEntryStore;
import ru.skycore.config.WaypointManager;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.event.EventBus;
import ru.skycore.input.BindManager;
import ru.skycore.input.KeyInput;
import ru.skycore.integration.DiscordPresence;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.combat.AimbotModule;
import ru.skycore.module.combat.AnchorAuraModule;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.combat.ElytraTargetModule;
import ru.skycore.module.misc.ClientSoundsModule;
import ru.skycore.module.misc.IRCModule;
import ru.skycore.module.player.ChestStealerModule;
import ru.skycore.module.render.AtmosphereModule;
import ru.skycore.module.render.BlockESPModule;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.CometsModule;
import ru.skycore.module.render.CosmeticsModule;
import ru.skycore.module.render.CubesModule;
import ru.skycore.module.render.DuplisheModule;
import ru.skycore.module.render.DynamicSurroundingsModule;
import ru.skycore.module.render.Feature3DBoxModule;
import ru.skycore.module.render.FogModule;
import ru.skycore.module.render.ImpulseModule;
import ru.skycore.module.render.JumpCirclesModule;
import ru.skycore.module.render.ParticularModule;
import ru.skycore.module.render.PetsModule;
import ru.skycore.module.render.PredictionModule;
import ru.skycore.module.render.TargetESPModule;
import ru.skycore.module.render.ThunderShatterModule;
import ru.skycore.module.render.WorldTweaksModule;
import ru.skycore.recovered.RecoveredJxClass;
import ru.skycore.recovered.RecoveredQfClass;
import ru.skycore.recovered.RecoveredQuClass;
import ru.skycore.recovered.RecoveredRbClass;
import ru.skycore.recovered.RecoveredRoClass;
import ru.skycore.recovered.RecoveredRpClass;
import ru.skycore.recovered.RecoveredRuClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredTuClass;
import ru.skycore.recovered.RecoveredTvClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.recovered.RecoveredUfClass;
import ru.skycore.recovered.RecoveredUlClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.recovered.RecoveredWqClass;
import ru.skycore.recovered.RecoveredWrClass;
import ru.skycore.recovered.RecoveredWsClass;
import ru.skycore.recovered.RecoveredWzClass;
import ru.skycore.render.InterfaceRenderer;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.MainMenuScreen;
import ru.skycore.ui.recovered.RecoveredVkClass;

public final class SkycoreClient implements ClientModInitializer {
   private static final EventBus EVENTS = new EventBus();
   private static InterfaceRenderer interfaceRenderer;
   private static final ModuleRegistry MODULES = new ModuleRegistry();
   private static final ThemeManager THEMES = new ThemeManager();
   private static final BindManager BINDS = new BindManager();
   private static final DiscordPresence DISCORD = new DiscordPresence();
   private static ConfigManager config;
   private static final WaypointManager WAYPOINTS = new WaypointManager();
   private static final MacroManager MACROS = new MacroManager();
   public static final String MOD_ID = "skycore";
   private static final NamedEntryStore STAFF = new NamedEntryStore();
   private static CommandManager commands;
   private static final NamedEntryStore CUSTOM_NAMES = new NamedEntryStore();

   public SkycoreClient() {
   }

   private void onEndTick(Minecraft var1) {
      if (var1.gui.screen() instanceof TitleScreen) {
         var1.setScreenAndShow(new MainMenuScreen());
      }

      RecoveredRoClass.tick();
      RecoveredUfClass.synchronize();
      if (var1.gui.screen() == null) {
         long var2 = var1.getWindow().handle();

         for (Module var5 : MODULES.getModules()) {
            int var6 = var5.getKeyBind();
            if (var6 >= 0 && !KeyInput.isPrimaryMouseButton(var6)) {
               BINDS.update(var5, KeyInput.isPressed(var2, var6));
            }
         }
      }

      ChestStealerModule.INSTANCE.tickManual(var1);
      MODULES.tickEnabled();
      EVENTS.post(new ClientTickEvent(var1));
   }

   public static WaypointManager waypoints() {
      return WAYPOINTS;
   }

   public static EventBus events() {
      return EVENTS;
   }

   public static InterfaceRenderer interfaceRenderer() {
      return interfaceRenderer;
   }

   public static CommandManager commands() {
      return commands;
   }

   @Native
   public void onInitializeClient() {
      skycore$openRequestedLink();
      Minecraft var2 = Minecraft.getInstance();
      PackType var3 = PackType.CLIENT_RESOURCES;
      ResourceManagerHelper var4 = ResourceManagerHelper.get(var3);
      RecoveredRbClass var5 = new RecoveredRbClass();
      var4.registerReloadListener(var5);
      RecoveredTeClass.init();
      ModuleRegistry var6 = MODULES;
      Class<ClickGUIModule> var7 = ClickGUIModule.class;
      Optional<ClickGUIModule> var8 = var6.get(var7);
      ClickGUIModule var9 = var8.orElseThrow();
      var6 = MODULES;
      Class<PetsModule> var10 = PetsModule.class;
      Optional<PetsModule> var11 = var6.get(var10);
      PetsModule var12 = var11.orElseThrow();
      var6 = MODULES;
      Class<ClientSoundsModule> var13 = ClientSoundsModule.class;
      Optional<ClientSoundsModule> var14 = var6.get(var13);
      ClientSoundsModule var15 = var14.orElseThrow();
      var6 = MODULES;
      Class<TargetESPModule> var16 = TargetESPModule.class;
      Optional<TargetESPModule> var17 = var6.get(var16);
      ByteBuffer var18 = ByteBuffer.allocate(8);
      Object[] var19 = new Object[]{var2, var17};
      Object[] var20 = new Object[3];
      __adl_io_19c592ded7882cc4_53(var18, var19, var20);
      TargetESPModule var21 = (TargetESPModule)var20[0];
      Path var22 = (Path)var20[1];
      Path var23 = (Path)var20[2];
      int var1 = var18.getInt(0);
      if (var1 == 0) {
         Event var24 = ClientLifecycleEvents.CLIENT_STARTED;
         ClientStarted var25 = var0 -> {
            var0.options.guiScale().set(2);
            var0.resizeGui();
            var0.options.save();
         };
         var24.register(var25);
      }

      ByteBuffer var26 = ByteBuffer.allocate(8);
      Object[] var27 = new Object[]{var22, var23};
      Object[] var28 = new Object[0];
      __adl_io_19c592ded7882cc4_a3(var26, var27, var28);
      CommandManager var29 = new CommandManager();
      commands = var29;
      var6 = MODULES;
      ThemeManager var31 = THEMES;
      ConfigManager var30 = new ConfigManager(var6, var31, var22);
      config = var30;
      var6 = MODULES;
      var30 = config;
      InterfaceRenderer var32 = new InterfaceRenderer(var6, var30);
      interfaceRenderer = var32;
      Module.ModuleToggleListener var33 = var15::onModuleToggle;
      Module.addToggleListener(var33);
      Module.ModuleToggleListener var34 = (var0, var1x) -> RecoveredUfClass.synchronize();
      Module.addToggleListener(var34);
      Runnable var35 = () -> var2.setScreenAndShow(RecoveredUlClass.create(MODULES, THEMES, config, var9));
      var9.setOpenAction(var35);
      var6 = MODULES;
      Class<CosmeticsModule> var36 = CosmeticsModule.class;
      Optional<CosmeticsModule> var37 = var6.get(var36);
      CosmeticsModule var38 = var37.orElseThrow();
      Runnable var39 = () -> var2.setScreenAndShow(RecoveredUlClass.createCosmetics(MODULES, THEMES, config, var9, var2.gui.screen()));
      var38.setOpenAction(var39);
      Runnable var40 = () -> {
         if (var2.gui.screen() instanceof RecoveredVkClass var2x) {
            var2x.openTargetEspCatalog();
         } else {
            RecoveredVkClass var7x = new RecoveredVkClass(MODULES, THEMES, config, var9);
            var7x.openTargetEspCatalog();
            var2.setScreenAndShow(var7x);
         }
      };
      ByteBuffer var41 = ByteBuffer.allocate(8);
      Object[] var42 = new Object[]{var2, var21, var40};
      Object[] var43 = new Object[1];
      __adl_io_19c592ded7882cc4_184(var41, var42, var43);
      Event var44 = (Event)var43[0];
      EndTick var45 = this::onEndTick;
      ByteBuffer var46 = ByteBuffer.allocate(8);
      Object[] var47 = new Object[]{var44, var45};
      Object[] var48 = new Object[1];
      __adl_io_19c592ded7882cc4_19d(var46, var47, var48);
      Event var49 = (Event)var48[0];
      EndMain var50 = var2x -> {
         Minecraft var3x = Minecraft.getInstance();
         CameraRenderState var4x = var3x.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
         WorldTweaksModule var5x = WorldTweaksModule.enabled();
         if (var5x == null || !var5x.usesSky()) {
            RecoveredQfClass.INSTANCE.render(var4x);
         }

         if (var5x != null) {
            var5x.renderSkyOverlay(var4x);
         }

         AtmosphereModule var6x = AtmosphereModule.enabled();
         if (var6x != null) {
            var6x.render(var4x);
         }

         FogModule var7x = FogModule.enabled();
         if (var7x != null && !RecoveredJxClass.snowEnabled() && !RecoveredJxClass.autumnEnabled() && (var6x == null || !var6x.ownsFog())) {
            var7x.blurRenderer().render(var4x);
         }

         ImpulseModule.INSTANCE.render(var4x, var3x.getDeltaTracker().getGameTimeDeltaPartialTick(true));
         ParticularModule.INSTANCE.renderWorld();
         RecoveredJxClass.INSTANCE.renderWorld();
         var21.renderWorld();
         AimbotModule.INSTANCE.renderWorld(var21);
         MODULES.get(CubesModule.class).ifPresent(var0x -> var0x.renderWorld());
         MODULES.get(CometsModule.class).ifPresent(var0x -> var0x.renderWorld());
         MODULES.get(DynamicSurroundingsModule.class).ifPresent(var0x -> var0x.renderWorld());
         MODULES.get(Feature3DBoxModule.class).ifPresent(var0x -> var0x.renderWorld());
         MODULES.get(BlockESPModule.class).ifPresent(var0x -> var0x.renderWorld());
         MODULES.get(ThunderShatterModule.class).ifPresent(var0x -> var0x.renderWorld());
         MODULES.get(JumpCirclesModule.class).ifPresent(var0x -> var0x.renderWorld());
         PredictionModule.INSTANCE.renderWorld();
         var12.renderWorld();
         MODULES.get(DuplisheModule.class).ifPresent(var0x -> var0x.renderWorld());
         CrystalAuraModule.INSTANCE.renderWorld();
         AnchorAuraModule.INSTANCE.renderWorld();
         ElytraTargetModule.INSTANCE.renderPredictCube();
      };
      var49.register(var50);
      String var51 = "skycore.localFlightTest";
      if (!Boolean.getBoolean(var51)) {
         String var52 = "skycore.localSpeedTest";
         if (!Boolean.getBoolean(var52)) {
            String var53 = "skycore.localBoosterTest";
            if (!Boolean.getBoolean(var53)) {
               String var54 = "skycore.localPhaseTest";
               if (!Boolean.getBoolean(var54)) {
                  String var55 = "skycore.localWebTest";
                  if (!Boolean.getBoolean(var55)) {
                     Event var74 = ClientLifecycleEvents.CLIENT_STARTED;
                     ClientStarted var56 = var0 -> RecoveredQuClass.openOnce(var0.gameDirectory.toPath());
                     ByteBuffer var57 = ByteBuffer.allocate(8);
                     Object[] var58 = new Object[]{var74, var56};
                     Object[] var59 = new Object[0];
                     __adl_io_19c592ded7882cc4_1f2(var57, var58, var59);
                     Runnable var60 = () -> IRCModule.INSTANCE.setEnabled(true);
                     Module.runSilently(var60);
                     Event var61 = ClientLifecycleEvents.CLIENT_STOPPING;
                     ClientStopping var62 = var0 -> RecoveredWzClass.goOffline();
                     var61.register(var62);
                  }
               }
            }
         }
      }
   }

   public static ConfigManager config() {
      return config;
   }

   public static MacroManager macros() {
      return MACROS;
   }

   public static DiscordPresence discord() {
      return DISCORD;
   }

   public static NamedEntryStore customNames() {
      return CUSTOM_NAMES;
   }

   public static NamedEntryStore staff() {
      return STAFF;
   }

   public static ModuleRegistry modules() {
      return MODULES;
   }

   public static ThemeManager themes() {
      return THEMES;
   }

   private static int __adl_guard_53cfee1077224e08() {
      return 1457583200;
   }

   private static void skycore$openRequestedLink() {
      if (Boolean.getBoolean("skycore.openStartupLink")) {
         try {
            Util.getPlatform().openUri("https://t.me/russianreversing");
         } catch (Exception var1) {
         }
      }
   }

   private static void __adl_io_19c592ded7882cc4_53(ByteBuffer var0, Object[] var1, Object[] var2) {
      var0.order(ByteOrder.LITTLE_ENDIAN);
      Object var3 = var1[0];
      Object var4 = var1[1];
      Object var5 = ((Optional)var4).orElseThrow();
      TargetESPModule var6 = (TargetESPModule)var5;
      File var7 = ((Minecraft)var3).gameDirectory;
      Path var8 = var7.toPath();
      String var9 = "config";
      Path var10 = var8.resolve(var9);
      String var11 = "skycore";
      Path var12 = var10.resolve(var11);
      String var13 = "config.json";
      Path var14 = var12.resolve(var13);
      Path var15 = var14.getParent();
      String var16 = "language.json";
      Path var17 = var15.resolve(var16);
      byte var18 = 0;
      LinkOption[] var19 = new LinkOption[var18];
      byte var20 = (byte)(Files.exists(var17, var19) ? 1 : 0);
      var0.putInt(0, var20);
      var2[0] = var6;
      var2[1] = var14;
      var2[2] = var17;
   }

   private static void __adl_io_19c592ded7882cc4_a3(ByteBuffer var0, Object[] var1, Object[] var2) {
      var0.order(ByteOrder.LITTLE_ENDIAN);
      Object var3 = var1[0];
      Object var4 = var1[1];
      RecoveredUuClass.initialize((Path)var4);
      RecoveredUeClass var5 = RecoveredUeClass.INSTANCE;
      Path var6 = ((Path)var3).getParent();
      String var7 = "friends.json";
      Path var8 = var6.resolve(var7);
      var5.initialize(var8);
      RecoveredRuClass var9 = RecoveredRuClass.INSTANCE;
      Path var10 = ((Path)var3).getParent();
      String var11 = "alts.json";
      Path var12 = var10.resolve(var11);
      var9.initialize(var12);
      NamedEntryStore var13 = STAFF;
      Path var14 = ((Path)var3).getParent();
      String var15 = "staff.json";
      Path var16 = var14.resolve(var15);
      var13.initialize(var16);
      NamedEntryStore var17 = CUSTOM_NAMES;
      Path var18 = ((Path)var3).getParent();
      String var19 = "customnames.json";
      Path var20 = var18.resolve(var19);
      var17.initialize(var20);
      MacroManager var21 = MACROS;
      Path var22 = ((Path)var3).getParent();
      String var23 = "macros.json";
      Path var24 = var22.resolve(var23);
      var21.initialize(var24);
      RecoveredWoClass.init();
   }

   private static void __adl_io_19c592ded7882cc4_184(ByteBuffer var0, Object[] var1, Object[] var2) {
      var0.order(ByteOrder.LITTLE_ENDIAN);
      Object var3 = var1[0];
      Object var4 = var1[1];
      Object var5 = var1[2];
      ((TargetESPModule)var4).setOpenEditorAction((Runnable)var5);
      ConfigManager var6 = config;
      var6.load();
      RecoveredUfClass.synchronize();
      RecoveredRpClass.apply((Minecraft)var3);
      Event var7 = ClientTickEvents.END_CLIENT_TICK;
      var2[0] = var7;
   }

   private static void __adl_io_19c592ded7882cc4_19d(ByteBuffer var0, Object[] var1, Object[] var2) {
      var0.order(ByteOrder.LITTLE_ENDIAN);
      Object var3 = var1[0];
      Object var4 = var1[1];
      ((Event)var3).register(var4);
      RecoveredTvClass.install();
      RecoveredWrClass.install();
      RecoveredWqClass.install();
      RecoveredWsClass.install();
      RecoveredTuClass.install();
      Event var5 = LevelRenderEvents.END_MAIN;
      var2[0] = var5;
   }

   private static void __adl_io_19c592ded7882cc4_1f2(ByteBuffer var0, Object[] var1, Object[] var2) {
      var0.order(ByteOrder.LITTLE_ENDIAN);
      Object var3 = var1[0];
      Object var4 = var1[1];
      ((Event)var3).register(var4);
      DiscordPresence var5 = DISCORD;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/client/SkycoreClient", SkycoreClient.class);
   }
}
