package ru.skycore.module.movement;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class NoFallModule extends Module {
   public static final NoFallModule INSTANCE = new NoFallModule();

   private NoFallModule() {
      super("No Fall", "Prevents fall damage", Category.MOVEMENT);
   }

   @Native
   public void newTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && !var1.player.onGround() && var1.player.fallDistance > 1.0) {
         var1.player
            .connection
            .send(
               new PosRot(
                  var1.player.getX(),
                  var1.player.getY() + 1.0E-9,
                  var1.player.getZ(),
                  var1.player.getYRot(),
                  var1.player.getXRot(),
                  true,
                  var1.player.horizontalCollision
               )
            );
         var1.player.resetFallDistance();
      }
   }

   @Override
   public void onTick() {
      this.newTick();
   }

   private static int __adl_guard_4d45076adeece5f9() {
      return 2032438859;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/movement/NoFallModule", NoFallModule.class);
   }
}
