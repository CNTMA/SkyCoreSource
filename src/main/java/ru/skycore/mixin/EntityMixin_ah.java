package ru.skycore.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.command.impl.FakeplayerCommand;

@Mixin(Entity.class)
public abstract class EntityMixin_ah {
   public EntityMixin_ah() {
   }

   @Inject(method = "remove", at = @At("HEAD"))
   private void skycore$crystalDamageFakePlayers(RemovalReason var1, CallbackInfo var2) {
      Entity var3 = (Entity)(Object)this;
      if (var3 instanceof EndCrystal
         && (var1 == RemovalReason.KILLED || var1 == RemovalReason.DISCARDED)
         && !FakeplayerCommand.INSTANCE.getFakePlayers().isEmpty()) {
         FakeplayerCommand.INSTANCE.onCrystalExploded(var3.position());
      }
   }
}
