package ru.skycore.module.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredPuClass;
import ru.skycore.recovered.RecoveredQjClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class BlockOverlayModule extends Module {
   private final NumberSetting shaderScale;
   private final ModeSetting mode = this.add(new ModeSetting("Mode", "Default", "Default", "Shader"));
   private final RecoveredPuClass animation;
   private final NumberSetting opacity;
   private RecoveredQjClass renderer;

   public BlockOverlayModule() {
      super("Block Overlay", "Block selection overlay", Category.RENDER);
      this.shaderScale = this.add(new NumberSetting("Shader Scale", "", 1.0, 0.25, 3.0, 0.05, "x"));
      this.opacity = this.add(new NumberSetting("Opacity", "", 100.0, 0.0, 100.0, 1.0, "%"));
      this.animation = new RecoveredPuClass();
      this.shaderScale.visibleWhen(() -> this.mode.is("Shader"));
   }

   private static int withAlpha(int var0, double var1) {
      int var3 = (int)Math.round(Math.max(0.0, Math.min(1.0, var1)) * 255.0);
      return var3 << 24 | var0 & 16777215;
   }

   private void release() {
      this.animation.clear();
      if (this.renderer != null) {
         this.renderer.close();
         this.renderer = null;
      }
   }

   public void render(CameraRenderState var1) {
      if (this.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level != null
            && var2.player != null
            && var2.hitResult instanceof BlockHitResult var3
            && var3.getType() == Type.BLOCK
            && !var2.level.isEmptyBlock(var3.getBlockPos())) {
            BlockPos var14 = var3.getBlockPos();
            if (NoRenderModule_jv.shouldHideGrass(var2.level.getBlockState(var14))) {
               this.animation.clear();
            } else {
               VoxelShape var5 = var2.level.getBlockState(var14).getShape(var2.level, var14);
               AABB var6 = var5.isEmpty() ? new AABB(var14) : var5.bounds().move(var14);
               AABB var7 = this.animation.update(var14, var6, System.currentTimeMillis());
               int var8 = SkycoreClient.themes().accent();
               if (this.mode.is("Shader")) {
                  if (this.renderer == null) {
                     this.renderer = new RecoveredQjClass();
                  }

                  this.renderer.renderBlock(var7, var1, var8, this.shaderScale.get().floatValue(), this.opacity.get().floatValue() / 100.0F);
               } else {
                  int var9 = withAlpha(var8, 0.55 * this.opacity.get() / 100.0);
                  int var10 = withAlpha(var8, 0.1 * this.opacity.get() / 100.0);
                  RecoveredQlClass.beginFrame();
                  RecoveredQlClass.addFilledBox(var7.inflate(0.001), var10);
                  RecoveredQlClass.addScreenSpaceBoxOutline(var7.inflate(0.002), var9);
                  RecoveredQlClass.endFrame();
               }
            }
         } else {
            this.animation.clear();
         }
      }
   }

   @Override
   public void onDisable() {
      this.release();
   }

   @Override
   public void onTick() {
      if (Minecraft.getInstance().level == null) {
         this.release();
      }
   }
}
