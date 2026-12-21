package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.combat.AutoWebTrapModule;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.misc.ElytraHelperModule;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.module.movement.GuiMoveModule;
import ru.skycore.recovered.RecoveredSnClass;
import ru.skycore.recovered.RecoveredUlClass;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin_bk extends ClientInput {
   public KeyboardInputMixin_bk() {
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void skycore$autoTakeoffJumpHead(CallbackInfo var1) {
      if (ElytraHelperModule.INSTANCE.shouldForceAutoTakeoffJump()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.options != null) {
            var2.options.keyJump.setDown(true);
         }
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void skycore$postPlayerInput(CallbackInfo var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (FreeCameraModule.INSTANCE.isActiveFor(var2) && var2.input == this) {
         this.keyPresses = Input.EMPTY;
         this.moveVector = Vec2.ZERO;
      }

      MovementInputEvent var3 = new MovementInputEvent((KeyboardInput)(Object)this, this.keyPresses, this.getMoveVector());
      SkycoreClient.events().post(var3);
      CrystalAuraModule.INSTANCE.applyFinalMovementCorrection(var3);
      AutoWebTrapModule.INSTANCE.applyFinalMovementCorrection(var3);
      RecoveredSnClass.apply(var3);
      Minecraft var4 = Minecraft.getInstance();
      Screen var5 = var4.gui.screen();
      boolean var6 = var2 != null
         && var2.input == this
         && RecoveredUlClass.isClickGui(var5)
         && (!GuiMoveModule.INSTANCE.isEnabled() || !var4.isWindowActive() || RecoveredUlClass.blocksMovementInput(var5));
      this.keyPresses = var6 ? Input.EMPTY : var3.keyPresses();
      this.moveVector = var6 ? Vec2.ZERO : var3.moveVector();
   }
}
