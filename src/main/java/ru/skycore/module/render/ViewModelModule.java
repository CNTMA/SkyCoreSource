package ru.skycore.module.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.ui.recovered.RecoveredWfClass;

public final class ViewModelModule extends Module {
   private volatile boolean dragging;
   public final DoubleSetting rightY;
   public final ActionSetting resetRight;
   public final ActionSetting resetLeft;
   private volatile boolean worldEditing;
   public final DoubleSetting leftY;
   public final ActionSetting configureInWorld;
   public final DoubleSetting rightX;
   public final DoubleSetting rightZ;
   public final BooleanSetting onlyWithAura;
   private volatile HumanoidArm hoveredArm;
   private final ViewModelModule.EditorSpring rightEditorSpring;
   public final DoubleSetting leftX = this.add(new DoubleSetting("Left Hand X", 0.0, -2.0, 2.0, 0.01));
   public static final ViewModelModule INSTANCE = new ViewModelModule();
   private final ViewModelModule.EditorSpring leftEditorSpring;
   public final DoubleSetting leftZ;

   public void nudgeZ(HumanoidArm var1, double var2) {
      this.nudge(var1, 0.0, 0.0, var2);
   }

   public HumanoidArm hoveredArm() {
      return this.hoveredArm;
   }

   private void resetLeftHand() {
      this.leftX.reset();
      this.leftY.reset();
      this.leftZ.reset();
   }

   public void setHoveredArm(HumanoidArm var1) {
      this.hoveredArm = var1;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   @Override
   public void onDisable() {
      if (this.worldEditing) {
         this.setWorldEditing(false);
         Minecraft var1 = Minecraft.getInstance();
         if (var1 != null && var1.gui.screen() instanceof RecoveredWfClass) {
            var1.setScreenAndShow(null);
         }
      }

      super.onDisable();
   }

   private ViewModelModule() {
      super("View Model", "Configures first-person hand positions", Category.RENDER);
      this.leftY = this.add(new DoubleSetting("Left Hand Y", 0.0, -2.0, 2.0, 0.01));
      this.leftZ = this.add(new DoubleSetting("Left Hand Z", 0.0, -2.0, 2.0, 0.01));
      this.rightX = this.add(new DoubleSetting("Right Hand X", 0.0, -2.0, 2.0, 0.01));
      this.rightY = this.add(new DoubleSetting("Right Hand Y", 0.0, -2.0, 2.0, 0.01));
      this.rightZ = this.add(new DoubleSetting("Right Hand Z", 0.0, -2.0, 2.0, 0.01));
      this.onlyWithAura = this.add(new BooleanSetting("Only with AttackAura", false));
      this.resetLeft = this.add(new ActionSetting("Reset Left Hand").action(this::resetLeftHand));
      this.resetRight = this.add(new ActionSetting("Reset Right Hand").action(this::resetRightHand));
      this.configureInWorld = this.add(new ActionSetting("Configure in World").action(() -> openWorldEditor(true)));
      this.leftEditorSpring = new ViewModelModule.EditorSpring();
      this.rightEditorSpring = new ViewModelModule.EditorSpring();
   }

   public boolean shouldApply() {
      if (!this.isEnabled()) {
         return false;
      } else if (this.worldEditing) {
         return true;
      } else {
         return !this.onlyWithAura.get()
            ? true
            : SkycoreClient.modules().get(AttackAuraModule.class).map(var0 -> var0.isEnabled() && var0.currentTarget() != null).orElse(false);
      }
   }

   public static void openWorldEditor(boolean var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null) {
         var1.execute(() -> {
            ViewModelModule var2 = INSTANCE;
            if (!var2.isEnabled()) {
               var2.toggle();
            }

            var2.setWorldEditing(true);
            var2.setHoveredArm(null);
            var2.setDragging(false);
            var1.setScreenAndShow(new RecoveredWfClass(var0));
         });
      }
   }

   public void nudge(HumanoidArm var1, double var2, double var4, double var6) {
      if (var1 == HumanoidArm.LEFT) {
         this.leftX.set(this.leftX.get() + var2);
         this.leftY.set(this.leftY.get() + var4);
         this.leftZ.set(this.leftZ.get() + var6);
      } else {
         this.rightX.set(this.rightX.get() + var2);
         this.rightY.set(this.rightY.get() + var4);
         this.rightZ.set(this.rightZ.get() + var6);
      }
   }

   public void setWorldEditing(boolean var1) {
      this.worldEditing = var1;
      if (var1) {
         this.leftEditorSpring.reset(this.leftX.get().floatValue(), this.leftY.get().floatValue(), this.leftZ.get().floatValue());
         this.rightEditorSpring.reset(this.rightX.get().floatValue(), this.rightY.get().floatValue(), this.rightZ.get().floatValue());
      } else {
         this.hoveredArm = null;
         this.dragging = false;
      }
   }

   public boolean isWorldEditing() {
      return this.worldEditing;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public void setDragging(boolean var1) {
      this.dragging = var1;
   }

   private void resetRightHand() {
      this.rightX.reset();
      this.rightY.reset();
      this.rightZ.reset();
   }

   public void applyHandPosition(PoseStack var1, HumanoidArm var2) {
      if (this.shouldApply() && (!SwingAnimationsModule.INSTANCE.shouldUseVanillaMainHand() || Minecraft.getInstance().player.getMainArm() != var2)) {
         float var3;
         float var4;
         float var5;
         if (var2 == HumanoidArm.RIGHT) {
            var3 = this.rightX.get().floatValue();
            var4 = this.rightY.get().floatValue();
            var5 = this.rightZ.get().floatValue();
            if (this.worldEditing) {
               this.rightEditorSpring.update(var3, var4, var5, this.dragging && this.hoveredArm == var2);
               var3 = this.rightEditorSpring.x;
               var4 = this.rightEditorSpring.y;
               var5 = this.rightEditorSpring.z;
            }
         } else {
            var3 = this.leftX.get().floatValue();
            var4 = this.leftY.get().floatValue();
            var5 = this.leftZ.get().floatValue();
            if (this.worldEditing) {
               this.leftEditorSpring.update(var3, var4, var5, this.dragging && this.hoveredArm == var2);
               var3 = this.leftEditorSpring.x;
               var4 = this.leftEditorSpring.y;
               var5 = this.leftEditorSpring.z;
            }
         }

         var1.translate(var3, var4, var5);
      }
   }

   public static final class EditorSpring {
      private float z;
      private float velocityZ;
      private static final float FIXED_STEP = 0.008333334F;
      private float velocityY;
      private float velocityX;
      private float accumulator;
      private long lastAt = System.nanoTime();
      private float y;
      private float x;

      private void update(float var1, float var2, float var3, boolean var4) {
         long var5 = System.nanoTime();
         float var7 = ViewModelModule.clamp((float)(var5 - this.lastAt) / 1.0E9F, 0.0F, 0.05F);
         this.lastAt = var5;

         for (this.accumulator += var7; this.accumulator >= 0.008333334F; this.accumulator -= 0.008333334F) {
            this.step(var1, var2, var3, var4, 0.008333334F);
         }
      }

      private EditorSpring() {
      }

      private void step(float var1, float var2, float var3, boolean var4, float var5) {
         float var6 = var4 ? 108.0F : 105.0F;
         float var7 = var4 ? 11.5F : 13.0F;
         float var8 = (var1 - this.x) * var6 - this.velocityX * var7;
         float var9 = (var2 - this.y) * var6 - this.velocityY * var7;
         float var10 = (var3 - this.z) * var6 - this.velocityZ * var7;
         this.velocityX += var8 * var5;
         this.velocityY += var9 * var5;
         this.velocityZ += var10 * var5;
         this.x = this.x + this.velocityX * var5;
         this.y = this.y + this.velocityY * var5;
         this.z = this.z + this.velocityZ * var5;
         if (Math.abs(var1 - this.x) < 1.0E-4F && Math.abs(this.velocityX) < 2.0E-4F) {
            this.x = var1;
            this.velocityX = 0.0F;
         }

         if (Math.abs(var2 - this.y) < 1.0E-4F && Math.abs(this.velocityY) < 2.0E-4F) {
            this.y = var2;
            this.velocityY = 0.0F;
         }

         if (Math.abs(var3 - this.z) < 1.0E-4F && Math.abs(this.velocityZ) < 2.0E-4F) {
            this.z = var3;
            this.velocityZ = 0.0F;
         }
      }

      private void reset(float var1, float var2, float var3) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.velocityX = 0.0F;
         this.velocityY = 0.0F;
         this.velocityZ = 0.0F;
         this.accumulator = 0.0F;
         this.lastAt = System.nanoTime();
      }
   }
}
