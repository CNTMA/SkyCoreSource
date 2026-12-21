package ru.skycore.recovered;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.skycore.module.movement.FreeCameraModule;

public final class RecoveredIoClass {
   private static LocalPlayer owner;
   private static float yaw;
   private static long lastActive;
   private static float pitch;
   private static final long GRACE_NS = 750000000L;
   private static Object level;

   public static boolean turn(Minecraft var0, LocalPlayer var1, double var2, double var4) {
      if (var0.gui.screen() == null && update(var0) && owner == var1) {
         yaw = Mth.wrapDegrees(yaw + (float)var2 * 0.15F);
         pitch = Mth.clamp(pitch + (float)var4 * 0.15F, -90.0F, 90.0F);
         return true;
      } else {
         return false;
      }
   }

   public static float pitch() {
      return pitch;
   }

   public static boolean update(Minecraft var0) {
      LocalPlayer var1 = var0.player;
      if (var1 != null
         && var0.level != null
         && var1.isAlive()
         && !var1.isSpectator()
         && var0.getCameraEntity() == var1
         && !FreeCameraModule.INSTANCE.isEnabled()) {
         IBaritone var2;
         try {
            var2 = BaritoneAPI.getProvider().getBaritoneForPlayer(var1);
         } catch (LinkageError var9) {
            owner = null;
            level = null;
            lastActive = 0L;
            return false;
         }

         if (owner != var1 || level != var0.level) {
            owner = null;
            level = null;
            lastActive = 0L;
         }

         long var3 = System.nanoTime();
         int var5 = var2 != null
               && (
                  var2.getPathingBehavior().isPathing()
                     || var2.getPathingBehavior().getInProgress().isPresent()
                     || var2.getPathingControlManager().mostRecentInControl().filter(var0x -> var0x.isActive()).isPresent()
                     || var2.getCustomGoalProcess().isActive()
                     || var2.getMineProcess().isActive()
                     || var2.getFarmProcess().isActive()
                     || var2.getFollowProcess().isActive()
                     || var2.getBuilderProcess().isActive()
                     || var2.getExploreProcess().isActive()
                     || var2.getGetToBlockProcess().isActive()
                     || var2.getElytraProcess().isActive()
               )
            ? 1
            : 0;
         if (var5 != 0) {
            lastActive = var3;
         }

         if (var5 != 0 || owner != null && lastActive != 0L && var3 - lastActive <= 750000000L) {
            if (owner != var1 || level != var0.level) {
               owner = var1;
               level = var0.level;
               yaw = var1.getYRot();
               pitch = var1.getXRot();
            }

            return true;
         } else {
            owner = null;
            level = null;
            lastActive = 0L;
            return false;
         }
      } else {
         owner = null;
         level = null;
         return false;
      }
   }

   public static float yaw() {
      return yaw;
   }

   private RecoveredIoClass() {
   }
}
