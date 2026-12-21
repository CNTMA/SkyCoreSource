package ru.skycore.module;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import ru.skycore.module.combat.AimbotModule;
import ru.skycore.module.combat.AnchorAuraModule;
import ru.skycore.module.combat.AntiBotModule;
import ru.skycore.module.combat.AntiThornsModule;
import ru.skycore.module.combat.AntiTotemModule;
import ru.skycore.module.combat.ArrowSwapModule;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.AutoExplosionModule;
import ru.skycore.module.combat.AutoPotionModule;
import ru.skycore.module.combat.AutoSpearModule;
import ru.skycore.module.combat.AutoSwapModule;
import ru.skycore.module.combat.AutoTotemModule;
import ru.skycore.module.combat.AutoWebTrapModule;
import ru.skycore.module.combat.BlockerModule;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.combat.CrystalOptimizerModule;
import ru.skycore.module.combat.ElytraTargetModule;
import ru.skycore.module.combat.NoFriendDamageModule;
import ru.skycore.module.combat.TargetPearlModule;
import ru.skycore.module.combat.TriggerBotModule;
import ru.skycore.module.misc.AutoAcceptModule;
import ru.skycore.module.misc.AutoDuelModule;
import ru.skycore.module.misc.AutoJoinerModule;
import ru.skycore.module.misc.AutoMessageModule;
import ru.skycore.module.misc.AutoRespawnModule;
import ru.skycore.module.misc.AutoSettingsModule;
import ru.skycore.module.misc.ClickFriendModule;
import ru.skycore.module.misc.ClientSoundsModule;
import ru.skycore.module.misc.DeathCoordsModule;
import ru.skycore.module.misc.ElytraHelperModule;
import ru.skycore.module.misc.FTHelperModule;
import ru.skycore.module.misc.IRCModule;
import ru.skycore.module.misc.OptimizationModule;
import ru.skycore.module.misc.PvPFounderModule;
import ru.skycore.module.misc.ReallyWorldHelperModule;
import ru.skycore.module.misc.ScoreboardHPModule;
import ru.skycore.module.misc.ServerRPSpoofModule;
import ru.skycore.module.misc.StaffListModule;
import ru.skycore.module.misc.StreamerModeModule;
import ru.skycore.module.movement.AirStuckModule;
import ru.skycore.module.movement.BaggerModule;
import ru.skycore.module.movement.ElytraFlyModule;
import ru.skycore.module.movement.ElytraMotionModule;
import ru.skycore.module.movement.FlightModule;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.module.movement.GrimGlideModule;
import ru.skycore.module.movement.GuiMoveModule;
import ru.skycore.module.movement.ItemParserModule;
import ru.skycore.module.movement.JesusModule;
import ru.skycore.module.movement.NoFallModule;
import ru.skycore.module.movement.NoPushModule;
import ru.skycore.module.movement.NoSlowModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.movement.SpearSpeedModule;
import ru.skycore.module.movement.SpeedHVHModule;
import ru.skycore.module.movement.SprintModule;
import ru.skycore.module.movement.SuperFireworkModule;
import ru.skycore.module.movement.TeleportExploitModule;
import ru.skycore.module.movement.TimerModule;
import ru.skycore.module.movement.VelocityModule;
import ru.skycore.module.movement.WebIgnoreModule;
import ru.skycore.module.player.AimingItemsModule;
import ru.skycore.module.player.AntiAFKModule;
import ru.skycore.module.player.AutoArmorModule;
import ru.skycore.module.player.AutoFarmerModule;
import ru.skycore.module.player.AutoFishModule;
import ru.skycore.module.player.AutoKeyfinderModule;
import ru.skycore.module.player.AutoLeaveModule;
import ru.skycore.module.player.AutoPenisBuilderModule;
import ru.skycore.module.player.AutoTPKeyFinderModule;
import ru.skycore.module.player.AutoToolModule;
import ru.skycore.module.player.ChestStealerModule;
import ru.skycore.module.player.ClickPearlModule;
import ru.skycore.module.player.FastBreakModule;
import ru.skycore.module.player.FastEXPModule;
import ru.skycore.module.player.ItemScrollerModule;
import ru.skycore.module.player.LockSlotModule;
import ru.skycore.module.player.NoDelayModule;
import ru.skycore.module.player.NoInteractModule;
import ru.skycore.module.render.AnimationModule;
import ru.skycore.module.render.ArrowsModule;
import ru.skycore.module.render.AspectRatioModule;
import ru.skycore.module.render.AtmosphereModule;
import ru.skycore.module.render.BlockESPModule;
import ru.skycore.module.render.BlockOverlayModule;
import ru.skycore.module.render.CapeModule;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.CometsModule;
import ru.skycore.module.render.CosmeticsModule;
import ru.skycore.module.render.CubesModule;
import ru.skycore.module.render.DamageIndicatorModule;
import ru.skycore.module.render.DuplisheModule;
import ru.skycore.module.render.DynamicSurroundingsModule;
import ru.skycore.module.render.EntityESPModule;
import ru.skycore.module.render.Feature3DBoxModule;
import ru.skycore.module.render.FocusModule;
import ru.skycore.module.render.FogModule;
import ru.skycore.module.render.FreeLookModule;
import ru.skycore.module.render.FullBrightModule;
import ru.skycore.module.render.HandsModule;
import ru.skycore.module.render.ImpulseModule;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.module.render.InterpolateF5Module;
import ru.skycore.module.render.ItemPhysicsModule;
import ru.skycore.module.render.JumpCirclesModule;
import ru.skycore.module.render.KillEffectModule;
import ru.skycore.module.render.MotionBlurModule;
import ru.skycore.module.render.NameTagsModule;
import ru.skycore.module.render.NoRenderModule_jv;
import ru.skycore.module.render.ParticlesModule;
import ru.skycore.module.render.ParticularModule;
import ru.skycore.module.render.PetsModule;
import ru.skycore.module.render.PredictionModule;
import ru.skycore.module.render.SantaHatModule;
import ru.skycore.module.render.SwingAnimationsModule;
import ru.skycore.module.render.TargetESPModule;
import ru.skycore.module.render.TeleportAnimationModule;
import ru.skycore.module.render.ThunderShatterModule;
import ru.skycore.module.render.ViewModelModule;
import ru.skycore.module.render.WaypointModule;
import ru.skycore.module.render.WorldTweaksModule;

public final class ModuleRegistry {
   private final Map<Class<?>, Module> byClass;
   private final Map<String, Module> byName = new LinkedHashMap<>();

   public synchronized <T extends Module> Optional<T> get(Class<T> var1) {
      Module var2 = this.byClass.get(var1);
      if (var2 != null) {
         return Optional.of((T)var2);
      }

      for (Module var4 : this.byName.values()) {
         if (var1.isInstance(var4)) {
            return Optional.of((T)var4);
         }
      }

      return Optional.empty();
   }

   public synchronized <T extends Module> T register(T var1) {
      Objects.requireNonNull(var1);
      String var2 = normalize(var1.getName());
      if (this.byName.containsKey(var2)) {
         throw new IllegalArgumentException("Duplicate module name: " + var1.getName());
      }

      if (this.byClass.containsKey(var1.getClass())) {
         throw new IllegalArgumentException("Duplicate module class: " + var1.getClass().getName());
      }

      this.byName.put(var2, var1);
      this.byClass.put(var1.getClass(), var1);
      return var1;
   }

   public synchronized List<Module> getByCategory(Category var1) {
      ArrayList var2 = new ArrayList();

      for (Module var4 : this.byName.values()) {
         if (var4.getCategory() == var1 && !(var4 instanceof ClickGUIModule)) {
            var2.add(var4);
         }
      }

      var2.sort(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER));
      return List.copyOf(var2);
   }

   public synchronized Optional<Module> get(String var1) {
      return Optional.ofNullable(this.byName.get(normalize(var1)));
   }

   public synchronized List<Module> getModules() {
      return List.copyOf(this.byName.values());
   }

   public synchronized Collection<Module> enabled() {
      return this.byName.values().stream().filter(Module::isEnabled).toList();
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);
   }

   public synchronized boolean hasEnabledGameplayModules() {
      return this.byName.values().stream().anyMatch(var0 -> var0.isEnabled() && var0.affectsGameplay());
   }

   public ModuleRegistry() {
      this.byClass = new LinkedHashMap<>();
      this.registerDefaults();
   }

   public void tickEnabled() {
      for (Module var2 : this.getModules()) {
         var2.tick();
      }
   }

   private static int __adl_guard_9dfd076a9a19c5f8() {
      return 2032389291;
   }

   @Native
   private void registerDefaults() {
      this.register(new ClickGUIModule());
      this.register(new InterfaceModule());
      this.register(StaffListModule.INSTANCE);
      this.register(HandsModule.INSTANCE);
      this.register(new AttackAuraModule());
      this.register(new TriggerBotModule());
      this.register(AutoSpearModule.INSTANCE);
      this.register(AimbotModule.INSTANCE);
      this.register(CriticalsModule.INSTANCE);
      this.register(NoFriendDamageModule.INSTANCE);
      this.register(new WaypointModule());
      this.register(AntiBotModule.INSTANCE);
      this.register(AntiThornsModule.INSTANCE);
      this.register(ElytraTargetModule.INSTANCE);
      this.register(AutoExplosionModule.INSTANCE);
      this.register(CrystalAuraModule.INSTANCE);
      this.register(AnchorAuraModule.INSTANCE);
      this.register(CrystalOptimizerModule.INSTANCE);
      this.register(AutoWebTrapModule.INSTANCE);
      this.register(BlockerModule.INSTANCE);
      this.register(ParticlesModule.INSTANCE);
      this.register(ParticularModule.INSTANCE);
      this.register(KillEffectModule.INSTANCE);
      this.register(ImpulseModule.INSTANCE);
      this.register(new AutoTotemModule());
      this.register(new AntiTotemModule());
      this.register(AutoPotionModule.INSTANCE);
      this.register(AutoSwapModule.INSTANCE);
      this.register(SprintModule.INSTANCE);
      this.register(SpeedHVHModule.INSTANCE);
      this.register(SpearSpeedModule.INSTANCE);
      this.register(GuiMoveModule.INSTANCE);
      this.register(ItemParserModule.INSTANCE);
      this.register(AirStuckModule.INSTANCE);
      this.register(ElytraMotionModule.INSTANCE);
      this.register(TimerModule.INSTANCE);
      this.register(GrimGlideModule.INSTANCE);
      this.register(ElytraFlyModule.INSTANCE);
      this.register(NoWebModule.INSTANCE);
      this.register(WebIgnoreModule.INSTANCE);
      this.register(NoPushModule.INSTANCE);
      this.register(VelocityModule.INSTANCE);
      this.register(NoSlowModule.INSTANCE);
      this.register(SuperFireworkModule.INSTANCE);
      this.register(TeleportExploitModule.INSTANCE);
      this.register(NoDelayModule.INSTANCE);
      this.register(BaggerModule.INSTANCE);
      this.register(FastEXPModule.INSTANCE);
      this.register(AutoToolModule.INSTANCE);
      this.register(AutoTPKeyFinderModule.INSTANCE);
      this.register(AutoKeyfinderModule.INSTANCE);
      this.register(ClickPearlModule.INSTANCE);
      this.register(ArrowSwapModule.INSTANCE);
      this.register(AimingItemsModule.INSTANCE);
      this.register(AntiAFKModule.INSTANCE);
      this.register(AutoJoinerModule.INSTANCE);
      this.register(AutoLeaveModule.INSTANCE);
      this.register(AutoFishModule.INSTANCE);
      this.register(AutoFarmerModule.INSTANCE);
      this.register(AutoArmorModule.INSTANCE);
      this.register(AutoPenisBuilderModule.INSTANCE);
      this.register(ChestStealerModule.INSTANCE);
      this.register(FastBreakModule.INSTANCE);
      this.register(ItemScrollerModule.INSTANCE);
      this.register(LockSlotModule.INSTANCE);
      this.register(NoInteractModule.INSTANCE);
      this.register(FlightModule.INSTANCE);
      this.register(FreeCameraModule.INSTANCE);
      this.register(JesusModule.INSTANCE);
      this.register(NoFallModule.INSTANCE);
      this.register(AutoRespawnModule.INSTANCE);
      this.register(ClickFriendModule.INSTANCE);
      this.register(DeathCoordsModule.INSTANCE);
      this.register(ElytraHelperModule.INSTANCE);
      this.register(ReallyWorldHelperModule.INSTANCE);
      this.register(FTHelperModule.INSTANCE);
      this.register(AutoMessageModule.INSTANCE);
      this.register(AutoDuelModule.INSTANCE);
      this.register(PvPFounderModule.INSTANCE);
      this.register(AutoAcceptModule.INSTANCE);
      this.register(ArrowsModule.INSTANCE);
      this.register(TargetPearlModule.INSTANCE);
      this.register(new NoRenderModule_jv());
      this.register(new NameTagsModule());
      this.register(PredictionModule.INSTANCE);
      this.register(CapeModule.INSTANCE);
      this.register(SantaHatModule.INSTANCE);
      this.register(SwingAnimationsModule.INSTANCE);
      this.register(ViewModelModule.INSTANCE);
      this.register(new WorldTweaksModule());
      this.register(new CosmeticsModule());
      this.register(AtmosphereModule.INSTANCE);
      this.register(ItemPhysicsModule.INSTANCE);
      this.register(new FocusModule());
      this.register(new PetsModule());
      this.register(new DuplisheModule());
      this.register(new BlockOverlayModule());
      this.register(new BlockESPModule());
      this.register(new InterpolateF5Module());
      this.register(FreeLookModule.INSTANCE);
      this.register(AspectRatioModule.INSTANCE);
      this.register(AnimationModule.INSTANCE);
      this.register(TeleportAnimationModule.INSTANCE);
      this.register(new FogModule());
      this.register(new MotionBlurModule());
      this.register(new FullBrightModule());
      this.register(new ClientSoundsModule());
      this.register(new OptimizationModule());
      this.register(new AutoSettingsModule());
      this.register(new ScoreboardHPModule());
      this.register(StreamerModeModule.INSTANCE);
      this.register(ServerRPSpoofModule.INSTANCE);
      this.register(IRCModule.INSTANCE);
      this.register(new TargetESPModule());
      this.register(EntityESPModule.INSTANCE);
      this.register(Feature3DBoxModule.INSTANCE);
      this.register(CubesModule.INSTANCE);
      this.register(new CometsModule());
      this.register(ThunderShatterModule.INSTANCE);
      this.register(JumpCirclesModule.INSTANCE);
      this.register(DynamicSurroundingsModule.INSTANCE);
      this.register(DamageIndicatorModule.INSTANCE);
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/ModuleRegistry", ModuleRegistry.class);
   }
}
