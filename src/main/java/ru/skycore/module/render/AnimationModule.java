package ru.skycore.module.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.Setting;

public final class AnimationModule extends Module {
   private boolean tabVisible;
   private final BooleanSetting tab;
   private long breakingStartNs;
   private float tabFrom;
   private final BooleanSetting teleport = this.add(new BooleanSetting("Телепорт", true));
   private BlockPos breakingPos;
   private MovingBlockRenderState movingModel;
   private ClientLevel tabLevel;
   private long wobbleSampleNs;
   private final BooleanSetting blocks = this.add(new BooleanSetting("Блоки", true));
   private float wobbleSample;
   public static final AnimationModule INSTANCE = new AnimationModule();
   private BlockPos modelPos;
   private BlockPos wobbleFramePos;
   private ClientLevel modelLevel;
   private final BooleanSetting inventory;
   private final BooleanSetting apples = this.add(new BooleanSetting("Яблоки", true));
   private long tabStart;
   private BlockState modelState;
   private final BooleanSetting potions = this.add(new BooleanSetting("Зелья", true));

   public float wobbleDegrees(BlockPos var1, int var2) {
      long var3 = System.nanoTime();
      if (!var1.equals(this.breakingPos)) {
         this.breakingPos = var1.immutable();
         this.breakingStartNs = var3;
         this.wobbleSampleNs = 0L;
      }

      if (this.wobbleSampleNs != 0L && var1.equals(this.wobbleFramePos)) {
         return this.wobbleSample;
      }

      double var5 = Math.max(0.0, (var3 - this.breakingStartNs) / 1.0E9);
      double var7 = Math.min(1.0, var5 / 0.18);
      double var9 = 0.65 + Math.min(9, Math.max(0, var2)) * 0.075;
      this.wobbleSampleNs = var3;
      this.wobbleFramePos = var1.immutable();
      return this.wobbleSample = (float)(Math.sin(var5 * 9.0) * var9 * var7 * 1.3);
   }

   public void beginBlockAnimationFrame() {
      this.wobbleSampleNs = 0L;
      this.wobbleFramePos = null;
   }

   public boolean tabEnabled() {
      return this.isEnabled() && this.tab.get();
   }

   public boolean applesEnabled() {
      return this.isEnabled() && this.apples.get();
   }

   public boolean teleportEnabled() {
      return this.isEnabled() && this.teleport.get();
   }

   private boolean isHeldSolidBlock(Minecraft var1, BlockPos var2) {
      if (var1.player != null
         && !var1.player.isSpectator()
         && var1.level != null
         && var1.mouseHandler.isMouseGrabbed()
         && var2 != null
         && var1.options.keyAttack.isDown()
         && var1.hitResult instanceof BlockHitResult var3
         && var3.getType() == Type.BLOCK
         && var2.equals(var3.getBlockPos())) {
         BlockState var8 = var1.level.getBlockState(var2);
         return !var8.isAir() && var8.getRenderShape() == RenderShape.MODEL && !var8.hasBlockEntity();
      } else {
         return false;
      }
   }

   private void clearBreaking() {
      this.breakingPos = null;
      this.breakingStartNs = 0L;
      this.wobbleSampleNs = 0L;
      this.wobbleFramePos = null;
      this.modelLevel = null;
      this.modelPos = null;
      this.modelState = null;
      this.movingModel = null;
   }

   public void transformCracks(PoseStack var1, float var2) {
      var1.translate(0.5, 0.5, 0.5);
      var1.mulPose(Axis.ZP.rotationDegrees(var2));
      var1.mulPose(Axis.XP.rotationDegrees(var2 * 0.55F));
      var1.scale(1.014F, 1.014F, 1.014F);
      var1.translate(-0.5, -0.5, -0.5);
   }

   public float tabProgress() {
      float var1 = this.tabVisible ? 1.0F : 0.0F;
      return this.tabStart == 0L ? var1 : this.tabFrom + (var1 - this.tabFrom) * cubicOut(this.tabStart);
   }

   @Override
   public void onEnable() {
      this.syncTeleport();
   }

   public boolean inventoryEnabled() {
      return this.isEnabled() && this.inventory.get();
   }

   public void updateTabVisible(boolean var1) {
      ClientLevel var2 = Minecraft.getInstance().level;
      if (var2 != this.tabLevel || !this.tabEnabled()) {
         this.tabLevel = var2;
         this.tabVisible = var1;
         this.tabFrom = var1 ? 1.0F : 0.0F;
         this.tabStart = 0L;
      } else if (this.tabVisible != var1) {
         this.tabFrom = this.tabProgress();
         this.tabVisible = var1;
         this.tabStart = System.nanoTime();
      }
   }

   private void syncTeleport() {
      boolean var1 = this.teleportEnabled();
      if (TeleportAnimationModule.INSTANCE.isEnabled() != var1) {
         Module.runSilently(() -> TeleportAnimationModule.INSTANCE.setEnabled(var1));
      }
   }

   public boolean isLocalBreaking(BlockPos var1) {
      if (this.blocksEnabled() && var1 != null) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level != null && var2.gameMode != null && var2.player != null) {
            MultiPlayerGameModeMixin_u var3 = (MultiPlayerGameModeMixin_u)var2.gameMode;
            return var3.skycore$isDestroying() && var1.equals(var3.skycore$getDestroyBlockPos()) || this.isHeldSolidBlock(var2, var1);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean blocksEnabled() {
      return this.isEnabled() && this.blocks.get();
   }

   public boolean tabClosing() {
      return this.tabEnabled() && this.tabLevel == Minecraft.getInstance().level && !this.tabVisible && this.tabProgress() > 0.0F;
   }

   @Override
   public void onTick() {
      this.syncTeleport();
      Minecraft var1 = Minecraft.getInstance();
      if (this.blocksEnabled() && var1.level != null && var1.gameMode != null && (this.modelLevel == null || this.modelLevel == var1.level)) {
         MultiPlayerGameModeMixin_u var2 = (MultiPlayerGameModeMixin_u)var1.gameMode;
         int var3 = var1.hitResult instanceof BlockHitResult var4 && this.isHeldSolidBlock(var1, var4.getBlockPos()) ? 1 : 0;
         if (!var2.skycore$isDestroying() && var3 == 0) {
            this.clearBreaking();
         }
      } else {
         this.clearBreaking();
      }
   }

   public static float cubicOut(long var0) {
      double var2 = Math.clamp((System.nanoTime() - var0) / 1.6666666666666666E8, 0.0, 1.0);
      return (float)(1.0 - Math.pow(1.0 - var2, 3.0));
   }

   public boolean potionsEnabled() {
      return this.isEnabled() && this.potions.get();
   }

   @Override
   public void onDisable() {
      this.syncTeleport();
      this.clearBreaking();
   }

   public void renderHeldBlockWhenCracksMissing(PoseStack var1, SubmitNodeCollector var2, LevelRenderState var3) {
      if (this.blocksEnabled() && var3 != null && var3.cameraRenderState != null && var3.cameraRenderState.pos != null) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4.gameMode != null && var4.hitResult instanceof BlockHitResult var5) {
            BlockPos var17 = var5.getBlockPos();
            if (this.isHeldSolidBlock(var4, var17)) {
               MultiPlayerGameModeMixin_u var7 = (MultiPlayerGameModeMixin_u)var4.gameMode;
               if (!var7.skycore$isDestroying() || var17.equals(var7.skycore$getDestroyBlockPos())) {
                  for (BlockBreakingRenderState var9 : var3.blockBreakingRenderStates) {
                     if (var17.equals(var9.blockPos())) {
                        return;
                     }
                  }

                  BlockState var18 = var4.level.getBlockState(var17);
                  Vec3 var19 = var3.cameraRenderState.pos;
                  var1.pushPose();

                  try {
                     var1.translate(var17.getX() - var19.x, var17.getY() - var19.y, var17.getZ() - var19.z);
                     var1.translate(var18.getOffset(var17));
                     int var10 = var7.skycore$isDestroying() ? Math.max(0, var4.gameMode.getDestroyStage()) : 0;
                     this.renderWobblingBlock(var1, var2, var17, var18, var10);
                  } finally {
                     var1.popPose();
                  }
               }
            }
         }
      }
   }

   public void renderWobblingBlock(PoseStack var1, SubmitNodeCollector var2, BlockPos var3, BlockState var4, int var5) {
      if (var4 != null && !var4.isAir() && var4.getRenderShape() == RenderShape.MODEL && !var4.hasBlockEntity()) {
         Minecraft var6 = Minecraft.getInstance();
         if (var6.level != null) {
            if (this.movingModel == null || this.modelLevel != var6.level || !var3.equals(this.modelPos) || var4 != this.modelState) {
               MovingBlockRenderState var7 = new MovingBlockRenderState();
               var7.randomSeedPos = var3.immutable();
               var7.blockPos = var7.randomSeedPos;
               var7.blockState = var4;
               var7.biome = var6.level.getBiome(var3);
               var7.cardinalLighting = var6.level.cardinalLighting();
               var7.lightEngine = var6.level.getLightEngine();
               this.movingModel = var7;
               this.modelLevel = var6.level;
               this.modelPos = var7.blockPos;
               this.modelState = var4;
            }

            float var11 = this.wobbleDegrees(var3, var5);
            var1.pushPose();
            var1.translate(0.5, 0.5, 0.5);
            var1.mulPose(Axis.ZP.rotationDegrees(var11));
            var1.mulPose(Axis.XP.rotationDegrees(var11 * 0.55F));
            var1.scale(1.014F, 1.014F, 1.014F);
            var1.translate(-0.5, -0.5, -0.5);
            var2.submitMovingBlock(var1, this.movingModel, 0);
            var1.popPose();
         }
      }
   }

   private AnimationModule() {
      super("Animation", "Визуальные анимации телепортации и добычи блоков", Category.RENDER);
      this.inventory = this.add(new BooleanSetting("Инвентарь", false));
      this.tab = this.add(new BooleanSetting("Список игроков", false));

      for (Setting var2 : TeleportAnimationModule.INSTANCE.getSettings()) {
         var2.visibleWhen(() -> this.teleport.get());
         this.add(var2);
      }
   }
}
