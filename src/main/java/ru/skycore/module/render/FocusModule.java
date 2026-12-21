package ru.skycore.module.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredPxClass;

public final class FocusModule extends Module {
   private static final long FOCUS_DELAY_NS = 1100000000L;
   private float focusRadius;
   private final RecoveredPxClass renderer = new RecoveredPxClass(this);
   private boolean focusReady;
   private float focusDistance;
   private int targetKind;
   private long targetSince;
   private long targetKey = Long.MIN_VALUE;

   public boolean focusReady() {
      return this.focusReady;
   }

   public float focusRadius() {
      return this.focusRadius;
   }

   public RecoveredPxClass renderer() {
      return this.renderer;
   }

   private void clearTarget() {
      this.targetKind = 0;
      this.targetKey = Long.MIN_VALUE;
      this.targetSince = 0L;
      this.focusReady = false;
   }

   public float focusDistance() {
      return this.focusDistance;
   }

   @Override
   public void onEnable() {
      this.clearTarget();
      this.renderer.reset();
   }

   public static FocusModule enabled() {
      return SkycoreClient.modules().get(FocusModule.class).filter(Module::isEnabled).orElse(null);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.gui.screen() == null) {
         HitResult var2 = var1.hitResult;
         if (var2 != null && var2.getType() != Type.MISS) {
            byte var3;
            long var4;
            float var6;
            if (var2 instanceof EntityHitResult var8) {
               Entity var9 = var8.getEntity();
               var3 = 2;
               var4 = var9.getId();
               var6 = this.entityRadius(var9, var2.getLocation());
            } else {
               if (!(var2 instanceof BlockHitResult var7)) {
                  this.clearTarget();
                  return;
               }

               var3 = 1;
               var4 = var7.getBlockPos().asLong();
               var6 = 0.19F;
            }

            long var15 = System.nanoTime();
            if (var3 != this.targetKind || var4 != this.targetKey) {
               this.targetKind = var3;
               this.targetKey = var4;
               this.targetSince = var15;
               this.focusReady = false;
            }

            Camera var10 = var1.gameRenderer.mainCamera();
            Vec3 var11 = var10 != null && var10.isInitialized() ? var10.position() : var1.player.getEyePosition();
            this.focusDistance = Math.max(0.1F, (float)var11.distanceTo(var2.getLocation()));
            this.focusRadius = var6;
            this.focusReady = var15 - this.targetSince >= 1100000000L;
         } else {
            this.clearTarget();
         }
      } else {
         this.clearTarget();
      }
   }

   public FocusModule() {
      super("Focus", "Depth-of-field autofocus for the object under the crosshair", Category.RENDER);
      this.focusRadius = 0.18F;
   }

   private float entityRadius(Entity var1, Vec3 var2) {
      if (var1 instanceof ItemEntity) {
         return 0.085F;
      }

      Minecraft var3 = Minecraft.getInstance();
      Vec3 var4 = var3.gameRenderer.mainCamera() != null && var3.gameRenderer.mainCamera().isInitialized()
         ? var3.gameRenderer.mainCamera().position()
         : (var3.player != null ? var3.player.getEyePosition() : var2);
      float var5 = Math.max(1.0F, (float)var4.distanceTo(var2));
      float var6 = Math.max(var1.getBbWidth(), var1.getBbHeight());
      return clamp(0.075F + var6 / var5 * 0.32F, 0.1F, 0.24F);
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   @Override
   public void onDisable() {
      this.clearTarget();
      this.renderer.release();
   }
}
