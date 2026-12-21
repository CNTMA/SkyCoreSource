package ru.skycore.module.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.TeleportExploitModule;
import ru.skycore.recovered.RecoveredQqClass;

public final class AutoGatherModule extends Module {
   private AutoGatherModule.Stage stage = AutoGatherModule.Stage.IDLE;
   private int pointIndex;
   public static final AutoGatherModule INSTANCE = new AutoGatherModule();
   private static final int LOAD_WAIT_TICKS = 40;
   private static final double BREAK_REACH = 3.0;
   private static final int BREAK_WAIT_TICKS = 100;
   private static final int SEARCH_RADIUS = 5;
   private static final List<BlockPos> POINTS = List.of(
      new BlockPos(5, 69, 0),
      new BlockPos(20, 86, 18),
      new BlockPos(68, 64, 0),
      new BlockPos(63, 89, -45),
      new BlockPos(45, 90, -52),
      new BlockPos(9, 68, -74),
      new BlockPos(-19, 72, -68),
      new BlockPos(-90, 87, 1),
      new BlockPos(-37, 69, 36),
      new BlockPos(-25, 72, 48),
      new BlockPos(-4, 69, 63),
      new BlockPos(19, 69, 143),
      new BlockPos(31, 65, 6),
      new BlockPos(62, 69, -9),
      new BlockPos(72, 80, 0),
      new BlockPos(67, 101, 6),
      new BlockPos(89, 128, -59),
      new BlockPos(79, 142, -16),
      new BlockPos(77, 163, 38),
      new BlockPos(142, 228, -107),
      new BlockPos(170, 178, -9),
      new BlockPos(73, 126, 98),
      new BlockPos(24, 115, 39),
      new BlockPos(-5, 97, 0),
      new BlockPos(-20, 113, -38),
      new BlockPos(-22, 152, 0),
      new BlockPos(-22, 168, 0),
      new BlockPos(76, 71, 46),
      new BlockPos(92, 67, 33),
      new BlockPos(112, 68, 23),
      new BlockPos(117, 64, 11),
      new BlockPos(45, 86, -75),
      new BlockPos(219, 78, -44),
      new BlockPos(123, 79, -57)
   );
   private Object world;
   private final Set<BlockPos> ignoredHeads = new HashSet<>();
   private final Set<BlockPos> brokenHeads = new HashSet<>();
   private BlockPos head;
   private int mineTicks;
   private int skipped;
   private int collected;
   private int scanTicks;

   private void startPoint() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.pointIndex >= POINTS.size()) {
         RecoveredQqClass.displayInfo("Auto Gather: завершено. Собрано: " + this.collected + ", пропущено точек: " + this.skipped);
         this.setEnabled(false);
      } else {
         BlockPos var2 = POINTS.get(this.pointIndex);
         this.ignoredHeads.clear();
         this.scanTicks = 0;
         this.head = null;
         double var3 = var1.level.getMaxY() - 18.0;
         Vec3 var5 = new Vec3(var2.getX() + 0.5, var3, var2.getZ() + 0.5);
         if (!TeleportExploitModule.INSTANCE.startFly(var5)) {
            this.stop("Auto Gather: не удалось начать перелёт к точке " + (this.pointIndex + 1));
         } else {
            this.stage = AutoGatherModule.Stage.FLY_POINT;
            RecoveredQqClass.displayInfo("Auto Gather: точка " + (this.pointIndex + 1) + "/" + POINTS.size());
         }
      }
   }

   private static boolean isHead(BlockState var0) {
      return var0.is(Blocks.PLAYER_HEAD) || var0.is(Blocks.PLAYER_WALL_HEAD);
   }

   @Override
   public void onDisable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.gameMode != null && this.stage == AutoGatherModule.Stage.MINE) {
         var1.gameMode.stopDestroyBlock();
      }

      if (TeleportExploitModule.INSTANCE.isAutoGatherFlight()) {
         TeleportExploitModule.INSTANCE.setEnabled(false);
      }

      this.world = null;
      this.stage = AutoGatherModule.Stage.IDLE;
      this.head = null;
      this.ignoredHeads.clear();
   }

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && (var1.player.getAbilities().mayfly || var1.player.isCreative())) {
         if (TeleportExploitModule.INSTANCE.isEnabled()) {
            this.stop("Auto Gather: TeleportExploit уже выполняет другой маршрут");
         } else {
            this.world = var1.level;
            this.pointIndex = 0;
            this.collected = 0;
            this.skipped = 0;
            this.brokenHeads.clear();
            this.ignoredHeads.clear();
            this.stage = AutoGatherModule.Stage.IDLE;
            this.startPoint();
         }
      } else {
         this.stop("Auto Gather: нужен разрешённый сервером /fly");
      }
   }

   private boolean flightFailed() {
      return !TeleportExploitModule.INSTANCE.isEnabled() && TeleportExploitModule.INSTANCE.flyResult() != TeleportExploitModule.FlyResult.ARRIVED;
   }

   private Vec3 findApproach(LocalPlayer var1, BlockPos var2) {
      Vec3 var3 = null;
      double var4 = Double.POSITIVE_INFINITY;
      double var6 = var1.getEyePosition().y - var1.getY();

      for (int var8 = -2; var8 <= 3; var8++) {
         for (int var9 = -3; var9 <= 3; var9++) {
            for (int var10 = -3; var10 <= 3; var10++) {
               BlockPos var11 = var2.offset(var9, var8, var10);
               if (var1.level().getBlockState(var11).isAir() && var1.level().getBlockState(var11.above()).isAir()) {
                  Vec3 var12 = new Vec3(var11.getX() + 0.5, var11.getY(), var11.getZ() + 0.5);
                  double var13 = distanceToHead(var12.add(0.0, var6, 0.0), var2);
                  if (!(var13 > 2.95)
                     && var1.level().noCollision(var1, var1.getDimensions(Pose.STANDING).makeBoundingBox(var12))
                     && this.verticalApproachClear(var1, var12)) {
                     double var15 = Math.abs(var13 - 2.0) + Math.abs(var8) * 0.05 + Math.hypot(var9, var10) * 0.02;
                     if (var15 < var4) {
                        var3 = var12;
                        var4 = var15;
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static double distanceToHead(Vec3 var0, BlockPos var1) {
      return var0.distanceTo(Vec3.atCenterOf(var1));
   }

   private void stop(String var1) {
      RecoveredQqClass.displayError(var1);
      this.setEnabled(false);
   }

   private boolean verticalApproachClear(LocalPlayer var1, Vec3 var2) {
      int var3 = var1.level().getMaxY() - 16;

      for (int var4 = (int)Math.floor(var2.y); var4 < var3; var4++) {
         BlockPos var5 = BlockPos.containing(var2.x, var4, var2.z);
         if (!var1.level().getBlockState(var5).isAir() || !var1.level().getBlockState(var5.above()).isAir()) {
            return false;
         }
      }

      return true;
   }

   private void scanPoint(LocalPlayer var1) {
      Level var2 = var1.level();
      BlockPos var3 = POINTS.get(this.pointIndex);
      if (!var2.hasChunkAt(var3)) {
         if (++this.scanTicks > 120) {
            this.skipPoint("чанк не загрузился");
         }
      } else {
         ArrayList<BlockPos> var4 = new ArrayList<>();

         for (BlockPos var6 : BlockPos.betweenClosed(var3.offset(-5, -6, -5), var3.offset(5, 6, 5))) {
            if (isHead(var2.getBlockState(var6))) {
               var4.add(var6.immutable());
            }
         }

         var4.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var3)));

         for (Object recoveredElement212 : var4) {
            BlockPos var12 = (BlockPos)recoveredElement212;
            if (!this.ignoredHeads.contains(var12) && !this.brokenHeads.contains(var12)) {
               Vec3 var7 = this.findApproach(var1, var12);
               if (var7 != null) {
                  this.head = var12;
                  if (TeleportExploitModule.INSTANCE.startFly(var7)) {
                     this.stage = AutoGatherModule.Stage.FLY_HEAD;
                     return;
                  }

                  this.stop("Auto Gather: TeleportExploit не запустил подход к голове");
                  return;
               }

               this.ignoredHeads.add(var12);
            }
         }

         if (!var4.isEmpty() || ++this.scanTicks >= 40) {
            if (var4.isEmpty()) {
               this.skipPoint("player_head не найдена рядом");
            } else {
               this.pointIndex++;
               this.startPoint();
            }
         }
      }
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null && var1.level == this.world && (var2.getAbilities().mayfly || var2.isCreative())) {
         switch (this.stage) {
            case SCAN:
               if (this.flightArrived()) {
                  this.stage = AutoGatherModule.Stage.SCAN;
                  this.scanTicks = 0;
               } else if (this.flightFailed()) {
                  this.stop("Auto Gather: перелёт отклонён или путь закрыт; сбор остановлен");
               }
               break;
            case IDLE:
               this.scanPoint(var2);
               break;
            case MINE:
               if (this.flightFailed()) {
                  this.stop("Auto Gather: подход к голове заблокирован или отклонён сервером");
               } else if (this.flightArrived()) {
                  if (this.head != null && isHead(var1.level.getBlockState(this.head))) {
                     this.stage = AutoGatherModule.Stage.MINE;
                     this.mineTicks = 0;
                  } else {
                     if (this.head != null) {
                        this.ignoredHeads.add(this.head);
                     }

                     this.scanTicks = 40;
                     this.stage = AutoGatherModule.Stage.SCAN;
                  }
               }
               break;
            case FLY_HEAD:
               this.mineHead(var2);
         }
      } else {
         this.stop("Auto Gather: мир сменился или /fly недоступен");
      }
   }

   private AutoGatherModule() {
      super("Auto Gather", "Облетает 34 точки и собирает головы игроков в радиусе трёх блоков", Category.PLAYER);
   }

   private boolean flightArrived() {
      return !TeleportExploitModule.INSTANCE.isEnabled() && TeleportExploitModule.INSTANCE.flyResult() == TeleportExploitModule.FlyResult.ARRIVED;
   }

   private void mineHead(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.head != null && var2.gameMode != null) {
         if (!isHead(var1.level().getBlockState(this.head))) {
            var2.gameMode.stopDestroyBlock();
            this.brokenHeads.add(this.head);
            this.collected++;
            RecoveredQqClass.displayInfo("Auto Gather: сломана голова на " + this.head.toShortString() + " (всего " + this.collected + ")");
            this.head = null;
            this.scanTicks = 40;
            this.stage = AutoGatherModule.Stage.SCAN;
         } else {
            double var3 = distanceToHead(var1.getEyePosition(), this.head);
            if (var3 > 3.0) {
               var2.gameMode.stopDestroyBlock();
               this.ignoredHeads.add(this.head);
               this.head = null;
               this.stage = AutoGatherModule.Stage.SCAN;
               this.scanTicks = 40;
            } else {
               if (this.mineTicks == 0) {
                  var2.gameMode.startDestroyBlock(this.head, Direction.UP);
               } else {
                  var2.gameMode.continueDestroyBlock(this.head, Direction.UP);
               }

               var1.swing(InteractionHand.MAIN_HAND);
               if (++this.mineTicks > 100) {
                  var2.gameMode.stopDestroyBlock();
                  this.ignoredHeads.add(this.head);
                  this.head = null;
                  this.scanTicks = 40;
                  this.stage = AutoGatherModule.Stage.SCAN;
               }
            }
         }
      } else {
         this.stage = AutoGatherModule.Stage.SCAN;
      }
   }

   private void skipPoint(String var1) {
      this.skipped++;
      RecoveredQqClass.displayError("Auto Gather: точка " + (this.pointIndex + 1) + " пропущена: " + var1);
      this.pointIndex++;
      this.startPoint();
   }

   public enum Stage {
      FLY_POINT,
      SCAN,
      IDLE,
      MINE,
      FLY_HEAD;

      Stage() {
      }
   }
}
