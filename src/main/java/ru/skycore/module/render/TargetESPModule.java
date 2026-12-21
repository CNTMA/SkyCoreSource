package ru.skycore.module.render;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.recovered.RecoveredOmClass;
import ru.skycore.recovered.RecoveredOnClass;
import ru.skycore.recovered.RecoveredOoClass;
import ru.skycore.recovered.RecoveredOpClass;
import ru.skycore.recovered.RecoveredOqClass;
import ru.skycore.recovered.RecoveredOsClass;
import ru.skycore.recovered.RecoveredOtClass;
import ru.skycore.recovered.RecoveredOuClass;
import ru.skycore.recovered.RecoveredOvClass;
import ru.skycore.recovered.RecoveredOyClass;
import ru.skycore.recovered.RecoveredOzClass;
import ru.skycore.recovered.RecoveredPbClass;
import ru.skycore.recovered.RecoveredPeClass;
import ru.skycore.recovered.RecoveredPfClass;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.Setting;

public final class TargetESPModule extends Module {
   private final RecoveredOpClass deadheads;
   private final RecoveredOmClass iriba;
   private final RecoveredOoClass cometSwarm;
   private final ColorSetting newGhostsSecondColor;
   private final DoubleSetting followingGhostLifeTime;
   private final DoubleSetting followingGhostSpeedY;
   private final RecoveredPbClass scan;
   private final BooleanSetting hideUpClose;
   private final RecoveredOmClass square;
   private final ColorSetting squareMixedColor;
   private final RecoveredOyClass legacyGhosts;
   private final RecoveredOnClass circle;
   private final RecoveredOuClass ghosts1;
   private final ModeSetting effect;
   private String lastEffect;
   private final ColorSetting squareSecondColor;
   private final RecoveredOqClass emberSigil;
   private final ColorSetting newGhostsFirstColor;
   private final BooleanSetting ghostsThroughWalls;
   private final RecoveredOmClass aimbotSquare;
   private final DoubleSetting followingGhostSpeedXZ;
   private final BooleanSetting ghostsGlow;
   private final ModeSetting squareThemeStyle;
   private final ColorSetting customColor;
   private final RecoveredOzClass newGhosts;
   private final RecoveredOtClass ghosts;
   private final ActionSetting openEditor = this.add(new ActionSetting("Open catalog"));
   private final DoubleSetting followingGhostCount;
   private final RecoveredOsClass followingGhosts;
   private final RecoveredOvClass ghosts2;
   private final ModeSetting palette;

   public List<String> catalogEffects() {
      return this.effect.getModes();
   }

   private static int gradientPartner(int var0) {
      float[] var1 = RecoveredPmClass.hsv(var0);
      int var2 = RecoveredPmClass.fromHsv(
         (var1[0] + 0.14F) % 1.0F, Mth.clamp(var1[1] * 0.72F + 0.08F, 0.2F, 0.9F), Mth.clamp(Math.max(var1[2], 0.45F) * 1.18F, 0.55F, 1.0F), 255
      );
      return RecoveredPmClass.lerp(var2, -1, 0.22F);
   }

   public void setOpenEditorAction(Runnable var1) {
      this.openEditor.action(var1);
   }

   public void renderAimbotTarget(LivingEntity var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.level != null && var2.gameRenderer != null) {
         int var3 = SkycoreClient.themes().accent();
         float var4 = var2.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         this.aimbotSquare.render(var1, var4, var3, gradientPartner(var3));
      } else {
         this.aimbotSquare.reset();
      }
   }

   public String selectedEffect() {
      return this.effect.get();
   }

   public void onAttack() {
      if (this.isEnabled() && this.effect.is("Deadheads")) {
         RecoveredOpClass.triggerBite();
      }
   }

   public TargetESPModule() {
      super("Target ESP", "Highlights the current AttackAura target", Category.RENDER);
      this.effect = this.add(
         new ModeSetting(
            "Effect",
            "Квадрат",
            "Квадрат",
            "Iriba",
            "Ghosts",
            "Призраки 2",
            "Ghosts 1",
            "New Ghosts",
            "Преследующие призраки",
            "Circle",
            "Scan",
            "Deadheads",
            "Космос",
            "Аура"
         )
      );
      this.palette = this.add(new ModeSetting("Palette", "Theme", "Theme", "Custom"));
      this.squareThemeStyle = this.add(new ModeSetting("Square Theme Style", "Classic", "Single", "Mixed", "Classic"));
      this.customColor = this.add(new ColorSetting("Custom Color", -16711800, false));
      this.squareSecondColor = this.add(new ColorSetting("Square Color 2", -3908353, false));
      this.squareMixedColor = this.add(new ColorSetting("Mix Color", -1, false));
      this.newGhostsFirstColor = this.add(new ColorSetting("New Ghosts Color 1", -10773761, false));
      this.newGhostsSecondColor = this.add(new ColorSetting("New Ghosts Color 2", -3908353, false));
      this.hideUpClose = this.add(new BooleanSetting("Hide Up Close", true));
      this.ghostsGlow = this.add(new BooleanSetting("Ghosts Glow", false));
      this.ghostsThroughWalls = this.add(new BooleanSetting("Ghosts Through Walls", true));
      this.followingGhostCount = this.add(new DoubleSetting("Количество", 3.0, 2.0, 5.0, 1.0));
      this.followingGhostLifeTime = this.add(new DoubleSetting("Время жизни", 350.0, 150.0, 500.0, 25.0));
      this.followingGhostSpeedXZ = this.add(new DoubleSetting("Скорость XZ", 2000.0, 1000.0, 5000.0, 100.0));
      this.followingGhostSpeedY = this.add(new DoubleSetting("Скорость Y", 1700.0, 1000.0, 5000.0, 100.0));
      this.square = new RecoveredOmClass();
      this.aimbotSquare = new RecoveredOmClass();
      this.iriba = new RecoveredOmClass(RecoveredPfClass.IRIBA);
      this.ghosts = new RecoveredOtClass();
      this.legacyGhosts = new RecoveredOyClass();
      this.ghosts1 = new RecoveredOuClass();
      this.ghosts2 = new RecoveredOvClass();
      this.newGhosts = new RecoveredOzClass();
      this.followingGhosts = new RecoveredOsClass();
      this.circle = new RecoveredOnClass();
      this.deadheads = new RecoveredOpClass();
      this.scan = new RecoveredPbClass();
      this.cometSwarm = new RecoveredOoClass();
      this.emberSigil = new RecoveredOqClass();
      this.lastEffect = "";
      this.effect.visibleWhen(() -> false);
      this.squareThemeStyle.visibleWhen(() -> this.effect.is("Квадрат") && this.palette.is("Theme"));
      this.customColor.visibleWhen(() -> this.palette.is("Custom") && !this.effect.is("New Ghosts"));
      this.squareSecondColor.visibleWhen(() -> this.effect.is("Квадрат") && this.palette.is("Custom"));
      this.squareMixedColor.visibleWhen(() -> this.effect.is("Квадрат") && this.palette.is("Theme") && this.squareThemeStyle.is("Mixed"));
      this.newGhostsFirstColor.visibleWhen(() -> this.effect.is("New Ghosts") && this.palette.is("Custom"));
      this.newGhostsSecondColor.visibleWhen(() -> this.effect.is("New Ghosts") && this.palette.is("Custom"));
      this.ghostsGlow.visibleWhen(() -> this.effect.is("Ghosts 1") || this.effect.is("Ghosts 2"));
      this.ghostsThroughWalls.visibleWhen(() -> this.effect.is("Ghosts 1") || this.effect.is("Ghosts 2"));
      this.followingGhostCount.visibleWhen(() -> this.effect.is("Преследующие призраки"));
      this.followingGhostLifeTime.visibleWhen(() -> this.effect.is("Преследующие призраки"));
      this.followingGhostSpeedXZ.visibleWhen(() -> this.effect.is("Преследующие призраки"));
      this.followingGhostSpeedY.visibleWhen(() -> this.effect.is("Преследующие призраки"));
   }

   public void releasePreview() {
      this.onDisable();
   }

   public void resetPreview() {
      this.resetRenderers();
      this.lastEffect = "";
   }

   public void selectCatalogEffect(String var1) {
      this.effect.set(var1);
   }

   public void renderPreview(TargetESPModule var1, LivingEntity var2, String var3) {
      for (int var4 = 0; var4 < this.getSettings().size(); var4++) {
         Setting var5 = this.getSettings().get(var4);
         if (!(var5 instanceof ActionSetting)) {
            var5.set(var1.getSettings().get(var4).get());
         }
      }

      if (var3 != null) {
         this.effect.set(var3);
      }

      this.renderTarget(var2);
   }

   private void resetRenderers() {
      this.cometSwarm.reset();
      this.emberSigil.reset();
      this.square.reset();
      this.aimbotSquare.reset();
      this.iriba.reset();
      this.ghosts.reset();
      this.legacyGhosts.reset();
      this.ghosts1.reset();
      this.ghosts2.reset();
      this.newGhosts.reset();
      this.followingGhosts.reset();
      this.circle.reset();
      this.deadheads.reset();
      this.scan.reset();
   }

   @Override
   public void onDisable() {
      this.resetRenderers();
      this.square.release();
      this.aimbotSquare.release();
      this.iriba.release();
      this.scan.release();
      this.deadheads.release();
      this.lastEffect = "";
   }

   @Override
   public void onEnable() {
      this.lastEffect = "";
   }

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.level != null && var1.gameRenderer != null) {
            AttackAuraModule var2 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
            LivingEntity var3 = var2 != null && var2.isEnabled() ? var2.currentTarget() : null;
            if (!this.hideUpClose.get()
               || var3 == null
               || var1.gameRenderer.mainCamera() == null
               || !var1.gameRenderer.mainCamera().isInitialized()
               || !var3.getBoundingBox().inflate(0.65).contains(var1.gameRenderer.mainCamera().position())) {
               this.renderTarget(var3);
            }
         } else {
            this.resetRenderers();
         }
      }
   }

   private void renderTarget(LivingEntity var1) {
      Minecraft var2 = Minecraft.getInstance();
      String var3 = this.effect.get();
      if (!var3.equals(this.lastEffect)) {
         this.resetRenderers();
         this.lastEffect = var3;
      }

      float var4 = RecoveredPeClass.tickDelta(var2.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      int var5 = this.palette.is("Custom") ? this.customColor.get() : SkycoreClient.themes().accent();
      if (this.effect.is("Космос")) {
         this.cometSwarm.render(var1, var4, var5, gradientPartner(var5));
      } else if (this.effect.is("Аура")) {
         this.emberSigil.render(var1, var4, var5);
      } else if (this.effect.is("Призраки 2")) {
         this.legacyGhosts.render(var1, var4, SkycoreClient.themes().accent());
      } else if (this.effect.is("Ghosts")) {
         this.ghosts.render(var1, var4, var5);
      } else if (this.effect.is("Квадрат")) {
         int var10000;
         if (this.palette.is("Custom")) {
            var10000 = this.squareSecondColor.get();
         } else {
            switch ((String)this.squareThemeStyle.get()) {
               case "Single":
                  var10000 = var5;
                  break;
               case "Mixed":
                  var10000 = this.squareMixedColor.get();
                  break;
               default:
                  var10000 = gradientPartner(var5);
            }
         }

         int var9 = var10000;
         this.square.render(var1, var4, var5, var9);
      } else if (this.effect.is("Iriba")) {
         this.iriba.render(var1, var4, -1, -1);
      } else if (this.effect.is("New Ghosts")) {
         int var6 = this.palette.is("Custom") ? this.newGhostsFirstColor.get() : var5;
         int var7 = this.palette.is("Custom") ? this.newGhostsSecondColor.get() : gradientPartner(var5);
         this.newGhosts.render(var1, var4, var6, var7);
      } else if (this.effect.is("Преследующие призраки")) {
         this.followingGhosts
            .render(
               var1,
               var4,
               var5,
               this.followingGhostCount.get().intValue(),
               this.followingGhostLifeTime.get().intValue(),
               this.followingGhostSpeedXZ.get().intValue(),
               this.followingGhostSpeedY.get().intValue()
            );
      } else if (this.effect.is("Ghosts 1")) {
         this.ghosts1.render(var1, var4, var5, this.ghostsGlow.get(), this.ghostsThroughWalls.get());
      } else if (this.effect.is("Ghosts 2")) {
         this.ghosts2.render(var1, var4, var5, this.ghostsGlow.get(), this.ghostsThroughWalls.get());
      } else if (this.effect.is("Circle")) {
         this.circle.render(var1, var4, var5);
      } else if (this.effect.is("Scan")) {
         this.scan.render(var1, var4, var5);
      } else if (this.effect.is("Deadheads")) {
         this.deadheads.render(var1, var4, var5);
      } else {
         this.square.render(var1, var4, var5, gradientPartner(var5));
      }
   }
}
