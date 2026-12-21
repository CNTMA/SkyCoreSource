package ru.skycore.recovered;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredXtClass {
   private final LinkedHashMap<Integer, Integer> pingSequences;
   private int lastFinishTick;
   private int synchronizedSequence;
   private final Set<BlockPos> restored;
   private int lastTouchTick;
   private BlockPos aborted;
   private static final double EPS = 1.0E-5F;
   private ServerboundPlayerActionPacket pendingFinish;
   private int sentSequence;
   private int acknowledged;
   private final Map<BlockPos, RecoveredXtClass.Contact> contacts = new HashMap<>();
   private LocalPlayer owner;
   private ClientLevel level;

   public synchronized void clear() {
      this.owner = null;
      this.level = null;
      this.contacts.clear();
      this.restored.clear();
      this.pingSequences.clear();
      this.acknowledged = this.synchronizedSequence = -1;
      this.lastFinishTick = this.lastTouchTick = Integer.MIN_VALUE;
      this.aborted = null;
      this.pendingFinish = null;
      this.sentSequence = -1;
   }

   public RecoveredXtClass() {
      this.restored = new HashSet<>();
      this.pingSequences = new LinkedHashMap<>();
      this.acknowledged = -1;
      this.synchronizedSequence = -1;
      this.lastFinishTick = Integer.MIN_VALUE;
      this.lastTouchTick = Integer.MIN_VALUE;
      this.sentSequence = -1;
   }

   public synchronized void tick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player == null || var1.level == null) {
         this.clear();
      } else if (this.valid() && var1.gameMode != null && this.owner.connection != null) {
         int var2 = this.owner.tickCount;
         int var3 = this.synchronize(var2);

         for (Entry var5 : this.contacts.entrySet()) {
            RecoveredXtClass.Contact var6 = (RecoveredXtClass.Contact)var5.getValue();
            if (var6.lastTouch == var2 - 1
               && var6.sequence <= var3
               && this.level.getBlockState((BlockPos)var5.getKey()).is(Blocks.COBWEB)
               && this.finish((BlockPos)var5.getKey(), var6, var2)) {
               return;
            }
         }
      }
   }

   private boolean valid() {
      Minecraft var1 = Minecraft.getInstance();
      return this.owner != null && this.owner == var1.player && this.level == var1.level;
   }

   private int synchronize(int var1) {
      for (BlockPos var3 : this.restored) {
         RecoveredXtClass.Contact var4 = this.contacts.remove(var3);
         if (var4 != null && var4.sequence > this.synchronizedSequence) {
            this.lastFinishTick = var1;
         }
      }

      this.restored.clear();
      return this.synchronizedSequence;
   }

   public synchronized boolean shouldSneak() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null) {
         double var3 = var2.getDeltaMovement().y;
         if (var3 > 0.0 && this.valid() && this.lastTouchTick == var2.tickCount - 1) {
            return true;
         }

         AABB var5 = var2.getBoundingBox().deflate(1.0E-5F).expandTowards(0.0, Math.min(0.0, var3), 0.0);

         for (BlockPos var7 : BlockPos.betweenClosed(var5)) {
            if (var5.intersects(new AABB(var7)) && var1.level.getBlockState(var7).is(Blocks.COBWEB)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public synchronized boolean clearSlowdown() {
      if (!this.valid()) {
         return false;
      }

      int var1 = this.synchronize(this.owner.tickCount);
      AABB var2 = this.owner.getBoundingBox().deflate(1.0E-5F);
      byte var3 = 0;

      for (BlockPos var5 : BlockPos.betweenClosed(var2)) {
         if (var2.intersects(new AABB(var5)) && this.level.getBlockState(var5).is(Blocks.COBWEB)) {
            RecoveredXtClass.Contact var6 = this.contacts.get(var5);
            if (var6 == null || var6.sequence <= var1) {
               return false;
            }

            var3 = 1;
         }
      }

      return var3 != 0;
   }

   public synchronized void sent(Packet<?> var1) {
      if (this.valid()) {
         if (var1 instanceof ServerboundPongPacket var2) {
            Integer var4 = this.pingSequences.remove(var2.getId());
            if (var4 != null) {
               this.synchronizedSequence = Math.max(this.synchronizedSequence, var4);
               this.pingSequences.values().removeIf(var1x -> var1x <= this.synchronizedSequence);
            }
         } else if (var1 instanceof ServerboundAcceptTeleportationPacket) {
            this.contacts.clear();
            this.lastFinishTick = this.owner.tickCount;
         } else if (var1 instanceof ServerboundPlayerActionPacket var3) {
            if (var3.getAction() == Action.START_DESTROY_BLOCK) {
               this.aborted = null;
            } else if (var3.getAction() == Action.ABORT_DESTROY_BLOCK) {
               this.aborted = var3.getPos().immutable();
            } else if (var3 == this.pendingFinish) {
               this.sentSequence = var3.getSequence();
            }
         }
      }
   }

   private boolean finish(BlockPos var1, RecoveredXtClass.Contact var2, int var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (!var4.gameMode.isDestroying() && this.lastFinishTick != var3) {
         Direction var5 = this.face(var1);
         if (var5 == null) {
            return false;
         }

         this.lastFinishTick = var3;
         if (!var1.equals(this.aborted)) {
            this.owner.connection.send(new ServerboundPlayerActionPacket(Action.ABORT_DESTROY_BLOCK, var1, Direction.DOWN, 0));
            if (!var1.equals(this.aborted)) {
               return false;
            }
         }

         this.sentSequence = -1;

         try {
            ((MultiPlayerGameModeMixin_u)var4.gameMode).skycore$startPrediction(this.level, var3x -> {
               this.pendingFinish = new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, var1, var5, var3x);
               return this.pendingFinish;
            });
         } finally {
            this.pendingFinish = null;
         }

         if (this.sentSequence < 0) {
            return false;
         }

         var2.sequence = this.sentSequence;
         return true;
      } else {
         return false;
      }
   }

   private Direction face(BlockPos var1) {
      RecoveredRiClass.Snapshot var2 = RecoveredRiClass.snapshot(this.owner);
      double var3 = this.owner.getDimensions(Pose.STANDING).eyeHeight();
      double var5 = this.owner.getDimensions(Pose.CROUCHING).eyeHeight();
      double var7 = this.owner.getDimensions(Pose.SWIMMING).eyeHeight();
      Vec3 var9 = var2.position();
      Vec3 var10 = Vec3.directionFromRotation(var2.pitch(), var2.yaw());
      AABB var11 = new AABB(var1);
      if (var9.x > var11.minX && var9.x < var11.maxX && var9.z > var11.minZ && var9.z < var11.maxZ && var9.y + var7 < var11.maxY && var9.y + var3 > var11.minY) {
         return Direction.getApproximateNearest(var10).getOpposite();
      }

      Vec3 var12 = var10.scale(this.owner.blockInteractionRange());

      for (double var16 : new double[]{var3, var5, var7}) {
         Vec3 var18 = var9.add(0.0, var16, 0.0);
         BlockHitResult var19 = Shapes.block().clip(var18, var18.add(var12), var1);
         if (var19 != null) {
            return var19.getDirection();
         }
      }

      return null;
   }

   public synchronized boolean touch(BlockPos var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.level != null && var2.gameMode != null && var2.player.connection != null) {
         this.bind();
         int var3 = this.owner.tickCount;
         int var4 = this.synchronize(var3);
         if (this.lastTouchTick != var3) {
            this.contacts.values().removeIf(var2x -> var2x.lastTouch < var3 - 1 && (var2x.sequence <= var4 || var2x.lastTouch < var3 - 200));
            this.lastTouchTick = var3;
         }

         BlockPos var5 = var1.immutable();
         RecoveredXtClass.Contact var6 = this.contacts.computeIfAbsent(var5, var0 -> new RecoveredXtClass.Contact());
         var6.lastTouch = var3;
         return var6.sequence > var4 || this.finish(var5, var6, var3);
      } else {
         return false;
      }
   }

   private void bind() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.owner != var1.player || this.level != var1.level) {
         this.clear();
         this.owner = var1.player;
         this.level = var1.level;
      }
   }

   public synchronized void incoming(Packet<?> var1) {
      if (this.valid()) {
         if (var1 instanceof ClientboundBlockChangedAckPacket var2) {
            this.acknowledged = Math.max(this.acknowledged, var2.sequence());
         } else if (var1 instanceof ClientboundBlockUpdatePacket var3 && var3.getBlockState().is(Blocks.COBWEB)) {
            this.restored.add(var3.getPos().immutable());
         } else if (var1 instanceof ClientboundPingPacket var4 && var4.getId() <= 0 && var4.getId() >= -32767 && this.acknowledged > this.synchronizedSequence) {
            this.pingSequences.put(var4.getId(), this.acknowledged);
            if (this.pingSequences.size() > 8) {
               this.pingSequences.pollFirstEntry();
            }
         }
      }
   }

   public static final class Contact {
      public int sequence = -1;
      public int lastTouch;

      private Contact() {
      }
   }
}
