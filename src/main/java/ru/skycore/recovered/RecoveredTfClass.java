package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class RecoveredTfClass {
   private RecoveredTfClass() {
   }

   public static RecoveredTdClass calculateAngle(Vec3 var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      return var1 != null && var0 != null ? RecoveredTdClass.lookingAt(var0, var1.getEyePosition()) : RecoveredTdClass.ZERO;
   }
}
