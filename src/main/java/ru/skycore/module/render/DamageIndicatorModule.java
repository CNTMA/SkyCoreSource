package ru.skycore.module.render;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.setting.NumberSetting;

public final class DamageIndicatorModule extends Module {
   private boolean visible;
   private final NumberSetting radius = this.add(new NumberSetting("Radius", 38.0, 22.0, 90.0, 1.0));
   private Object previousLevel;
   private final NumberSetting duration;
   public static final DamageIndicatorModule INSTANCE = new DamageIndicatorModule();
   private long hitAt;
   private int previousHurtTime;
   private final NumberSetting thickness = this.add(new NumberSetting("Thickness", 2.5, 1.0, 6.0, 0.5));
   private double hitAngle;

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         if (this.previousLevel != var1.level) {
            this.reset();
            this.previousLevel = var1.level;
         }

         int var2 = var1.player.hurtTime;
         if (var2 > this.previousHurtTime && var2 > 0) {
            DamageSource var3 = var1.player.getLastDamageSource();
            Entity var4 = var3 == null ? null : var3.getDirectEntity();
            if (var4 == null && var3 != null) {
               var4 = var3.getEntity();
            }

            Vec3 var5 = var4 != null ? var4.position() : (var3 != null ? var3.getSourcePosition() : null);
            if (var5 != null) {
               Vec3 var6 = var5.subtract(var1.player.position());
               if (var6.horizontalDistanceSqr() > 1.0E-4) {
                  double var7 = Math.toRadians(var1.player.getYRot());
                  double var9 = -(var6.x * Math.cos(var7) + var6.z * Math.sin(var7));
                  double var11 = var6.z * Math.cos(var7) - var6.x * Math.sin(var7);
                  this.hitAngle = Math.atan2(-var11, var9);
                  this.hitAt = System.nanoTime();
                  this.visible = true;
               }
            }
         }

         this.previousHurtTime = var2;
      } else {
         this.reset();
      }
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      if (this.isEnabled() && this.visible) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null && var3.level != null && var3.gui.screen() == null) {
            float var4 = (float)(System.nanoTime() - this.hitAt) / 1.0E9F;
            float var5 = Math.clamp(1.0F - var4 / this.duration.get().floatValue(), 0.0F, 1.0F);
            if (var5 <= 0.0F) {
               this.visible = false;
            } else {
               GuiGraphicsExtractor var6 = new GuiGraphicsExtractor(
                  var3,
                  var1,
                  (int)Math.round(var3.mouseHandler.getScaledXPos(var3.getWindow())),
                  (int)Math.round(var3.mouseHandler.getScaledYPos(var3.getWindow()))
               );
               float var7 = var3.getWindow().getGuiScaledWidth() * 0.5F;
               float var8 = var3.getWindow().getGuiScaledHeight() * 0.5F;
               float var9 = this.radius.get().floatValue();
               float var10 = this.thickness.get().floatValue();
               int var11 = RecoveredPmClass.multiplyAlpha(SkycoreClient.themes().accent(), var5);
               RecoveredMhClass.enter2D(var6, var2);
               RecoveredMfClass.beginFrame();

               try {
                  for (int var12 = -11; var12 <= 11; var12++) {
                     double var13 = this.hitAngle + var12 * Math.toRadians(3.0);
                     float var15 = var7 + (float)Math.cos(var13) * var9;
                     float var16 = var8 + (float)Math.sin(var13) * var9;
                     float var17 = 1.0F - 0.65F * Math.abs(var12) / 12.0F;
                     var6.pose().pushMatrix();
                     var6.pose().translate(var15, var16);
                     var6.pose().rotate((float)(var13 + (Math.PI / 2)));
                     RecoveredMfClass.rect(-2.0F, -var10 * 0.5F, 4.2F, var10).radius(var10 * 0.5F).color(RecoveredPmClass.multiplyAlpha(var11, var17)).draw();
                     RecoveredMfClass.flush();
                     var6.pose().popMatrix();
                  }
               } finally {
                  RecoveredMhClass.exit2D();
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private void reset() {
      this.visible = false;
      this.previousHurtTime = 0;
      this.previousLevel = null;
   }

   private DamageIndicatorModule() {
      super("Damage Indicator", "A thin incoming-damage direction arc around the crosshair", Category.RENDER);
      this.duration = this.add(new NumberSetting("Fade Time", 0.8, 0.25, 2.5, 0.05));
   }
}
