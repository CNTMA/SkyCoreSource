package ru.skycore.module.render;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import ru.skycore.input.KeyInput;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.setting.KeybindSetting;

public final class FreeLookModule extends Module {
   public static final FreeLookModule INSTANCE = new FreeLookModule();
   private LocalPlayer owner;
   private float pitch;
   private float yaw;
   private final KeybindSetting holdKey = this.add(new KeybindSetting("Hold Key", 342));
   private CameraType previousCamera;

   public void release(Minecraft var1) {
      CameraType var2 = this.previousCamera;
      this.previousCamera = null;
      this.owner = null;
      if (var2 != null && var1.options != null) {
         setCamera(var1, var2);
      }
   }

   public boolean isLooking() {
      return this.previousCamera != null;
   }

   @Override
   public void onDisable() {
      this.release(Minecraft.getInstance());
   }

   private FreeLookModule() {
      super("FreeLook", "Hold a key to freely look around in third person", Category.RENDER);
   }

   public void update(Minecraft var1) {
      if (this.isEnabled()
         && var1.player != null
         && var1.level != null
         && var1.options != null
         && var1.gui.screen() == null
         && var1.gui.overlay() == null
         && !FreeCameraModule.INSTANCE.isEnabled()
         && var1.getCameraEntity() == var1.player
         && var1.player.isAlive()
         && !var1.player.isSpectator()) {
         long var2 = var1.getWindow().handle();
         if (GLFW.glfwGetWindowAttrib(var2, 131073) == 1 && KeyInput.isPressed(var2, this.holdKey.get())) {
            if (this.owner != var1.player && this.isLooking()) {
               this.release(var1);
            }

            if (!this.isLooking()) {
               this.owner = var1.player;
               this.previousCamera = var1.options.getCameraType();
               this.yaw = RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? RecoveredSsClass.getFreeYaw() : this.owner.getYRot();
               this.pitch = RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? RecoveredSsClass.getFreePitch() : this.owner.getXRot();
               if (this.previousCamera.isMirrored()) {
                  this.yaw += 180.0F;
                  this.pitch = -this.pitch;
               }
            }

            setCamera(var1, CameraType.THIRD_PERSON_BACK);
         } else {
            this.release(var1);
         }
      } else {
         this.release(var1);
      }
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public boolean onMouseTurn(Minecraft var1, LocalPlayer var2, double var3, double var5) {
      this.update(var1);
      if (this.isLooking() && this.owner == var2) {
         this.yaw = Mth.wrapDegrees(this.yaw + (float)var3 * 0.15F);
         this.pitch = Mth.clamp(this.pitch + (float)var5 * 0.15F, -90.0F, 90.0F);
         return true;
      } else {
         return false;
      }
   }

   private static void setCamera(Minecraft var0, CameraType var1) {
      CameraType var2 = var0.options.getCameraType();
      if (var2 != var1) {
         var0.options.setCameraType(var1);
         if (var2.isFirstPerson() != var1.isFirstPerson() && var0.gameRenderer != null) {
            var0.gameRenderer.checkEntityPostEffect(var1.isFirstPerson() ? var0.getCameraEntity() : null);
         }
      }
   }
}
