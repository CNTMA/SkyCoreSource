package ru.skycore.module.render;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AntiBotModule;
import ru.skycore.recovered.RecoveredPaClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class Feature3DBoxModule extends Module {
   private final BooleanSetting fill;
   private final ColorSetting customColor;
   private final NumberSetting outlineAlpha;
   public static final Feature3DBoxModule INSTANCE = new Feature3DBoxModule();
   private final BooleanSetting friendColor;
   private final ModeSetSetting targets = this.add(new ModeSetSetting("Targets", List.of("Self", "Friends", "Players"), Set.of("Players")));
   private final NumberSetting fillAlpha;
   private final ModeSetting colorMode;

   private Feature3DBoxModule() {
      super("3DBox", "3D player boxes with a uniform outline and flush fill", Category.RENDER);
      this.friendColor = this.add(new BooleanSetting("Friend Color", true));
      this.colorMode = this.add(new ModeSetting("Color", "Sync", "Sync", "Custom"));
      this.customColor = this.add(new ColorSetting("Custom Color", -1, false));
      this.outlineAlpha = this.add(new NumberSetting("Outline Alpha", "", 0.95, 0.0, 1.0, 0.05, ""));
      this.fill = this.add(new BooleanSetting("Fill", true));
      this.fillAlpha = this.add(new NumberSetting("Fill Alpha", "", 0.23, 0.0, 1.0, 0.05, ""));
      this.customColor.visibleWhen(() -> this.colorMode.is("Custom"));
      this.friendColor.visibleWhen(() -> this.targets.isSelected("Friends"));
      this.fillAlpha.visibleWhen(this.fill::get);
   }

   private static int withAlpha(int var0, double var1) {
      int var3 = (int)Math.round(Math.max(0.0, Math.min(1.0, var1)) * 255.0);
      return var3 << 24 | var0 & 16777215;
   }

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null && var1.gameRenderer != null) {
            int var2 = this.colorMode.is("Custom") ? this.customColor.get() : SkycoreClient.themes().accent();
            if (!(this.outlineAlpha.get() <= 0.0) || this.fill.get() && !(this.fillAlpha.get() <= 0.0)) {
               float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
               RecoveredQlClass.beginFrame();

               for (Player var5 : var1.level.players()) {
                  int var6 = var5 == var1.player ? 1 : 0;
                  if ((var6 == 0 || !var1.options.getCameraType().isFirstPerson())
                     && var5.isAlive()
                     && !var5.isRemoved()
                     && !var5.isSpectator()
                     && (var6 != 0 || !AntiBotModule.isBot(var5))) {
                     int var7 = var6 == 0 && RecoveredUeClass.INSTANCE.isFriend(var5.getGameProfile().name()) ? 1 : 0;
                     if (var6 != 0 ? this.targets.isSelected("Self") : (var7 != 0 ? this.targets.isSelected("Friends") : this.targets.isSelected("Players"))) {
                        int var8 = var7 != 0 && this.friendColor.get() ? -11141291 : var2;
                        int var9 = withAlpha(var8, this.outlineAlpha.get());
                        int var10 = withAlpha(var8, this.fillAlpha.get());
                        Vec3 var11 = RecoveredPaClass.interpolatedPosition(var5, var3).subtract(var5.position());
                        AABB var12 = var5.getBoundingBox().move(var11).inflate(0.025, 0.025, 0.025);
                        if (this.fill.get() && var10 >>> 24 != 0) {
                           RecoveredQlClass.addFilledBox(var12, var10);
                        }

                        if (var9 >>> 24 != 0) {
                           RecoveredQlClass.addScreenSpaceBoxOutline(var12, var9);
                        }
                     }
                  }
               }

               RecoveredQlClass.endFrame();
            }
         }
      }
   }
}
