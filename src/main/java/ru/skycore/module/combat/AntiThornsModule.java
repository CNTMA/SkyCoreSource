package ru.skycore.module.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.util.Util;
import net.minecraft.world.damagesource.DamageTypes;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredSzClass;

public final class AntiThornsModule extends Module {
   public static final AntiThornsModule INSTANCE = new AntiThornsModule();
   private final RecoveredSzClass window = new RecoveredSzClass();

   private void onPacket(PacketEventBe var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.player != null && var2.level != null) {
         long var3 = Util.getMillis();
         if (var1.getPacket() instanceof ClientboundDamageEventPacket var5
            && var5.entityId() == var2.player.getId()
            && var5.sourceType().is(DamageTypes.THORNS)) {
            this.window.markDamage(var3);
         } else if (var1.getPacket() instanceof ClientboundSetEntityMotionPacket var10
            && var10.id() == var2.player.getId()
            && this.window.consumeVelocity(var3, var2.player.isFallFlying())) {
            var1.cancel();
         }
      }
   }

   private AntiThornsModule() {
      super("AntiThorns", "Убирает отбрасывание от шипов при полёте на элитрах", Category.COMBAT);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
   }
}
