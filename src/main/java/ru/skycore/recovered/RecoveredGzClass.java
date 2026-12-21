package ru.skycore.recovered;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PlayerEventBj;

public final class RecoveredGzClass {
   private int corrections;
   private static final double MIN_STEP = 0.5;
   private boolean correctedThisTick;
   private int stableTicks;
   private int ticks;
   private double step = 7.5;
   private static final double MAX_STEP = 7.5;
   private int arrivalTicks;
   private static final double ARRIVAL_EPSILON = 0.08;
   private static final int MAX_TICKS = 1800;
   private UUID targetId;
   public static final RecoveredGzClass INSTANCE = new RecoveredGzClass();
   private String targetName;

   public boolean start(Player var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 == null || var1 == null || var3.connection == null) {
         RecoveredQqClass.displayError("Игрок или соединение недоступны");
         return false;
      }

      if (!var3.getAbilities().mayfly && !var3.isCreative()) {
         RecoveredQqClass.displayError("Для .tp сначала включи серверный /fly");
         return false;
      }

      this.targetId = var1.getUUID();
      this.targetName = var1.getGameProfile().name();
      this.step = 7.5;
      this.ticks = 0;
      this.stableTicks = 0;
      this.arrivalTicks = 0;
      this.corrections = 0;
      this.correctedThisTick = false;
      if (!var3.getAbilities().flying) {
         var3.getAbilities().flying = true;
         var3.onUpdateAbilities();
      }

      var3.setDeltaMovement(Vec3.ZERO);
      RecoveredQqClass.displayInfo("Прямой clip к " + this.targetName + " запущен");
      return true;
   }

   private void onPacketReceive(PacketEventBe var1) {
      if (this.targetId != null && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.corrections++;
         this.correctedThisTick = true;
      }
   }

   private void onPreTick(PlayerEventBj var1) {
      if (this.targetId != null) {
         LocalPlayer var2 = var1.player();
         if (var2 == null || var2.connection == null || var2.level() == null) {
            this.clear();
         } else if (!var2.getAbilities().mayfly && !var2.isCreative()) {
            RecoveredQqClass.displayError("Сервер отключил fly; .tp остановлен");
            this.clear();
         } else {
            Player var3 = var2.level().players().stream().filter(var1x -> var1x.getUUID().equals(this.targetId)).findFirst().orElse(null);
            if (var3 == null) {
               RecoveredQqClass.displayError("Цель вышла из дальности загрузки; .tp остановлен");
               this.clear();
            } else {
               this.ticks++;
               if (this.ticks > 1800) {
                  RecoveredQqClass.displayError(".tp остановлен по лимиту времени");
                  this.clear();
               } else {
                  this.adaptStep();
                  Vec3 var4 = var3.position();
                  Vec3 var5 = var4.subtract(var2.position());
                  double var6 = var5.length();
                  if (var6 <= 0.08) {
                     var2.setDeltaMovement(Vec3.ZERO);
                     var2.setPos(var4.x, var4.y, var4.z);
                     if (++this.arrivalTicks >= 3) {
                        RecoveredQqClass.displayInfo(
                           ".tp к " + this.targetName + " завершён точно" + (this.corrections == 0 ? "" : " (коррекций: " + this.corrections + ")")
                        );
                        this.clear();
                     }
                  } else {
                     this.arrivalTicks = 0;
                     double var8 = Math.min(this.step, var6);
                     Vec3 var10 = var2.position().add(var5.scale(var8 / var6));
                     var2.setDeltaMovement(Vec3.ZERO);
                     var2.setPos(var10.x, var10.y, var10.z);
                  }
               }
            }
         }
      }
   }

   private void clear() {
      this.targetId = null;
      this.targetName = null;
      this.ticks = 0;
      this.stableTicks = 0;
      this.arrivalTicks = 0;
      this.corrections = 0;
      this.correctedThisTick = false;
      this.step = 7.5;
   }

   public boolean isActive() {
      return this.targetId != null;
   }

   private void adaptStep() {
      if (this.correctedThisTick) {
         this.step = Math.max(0.5, this.step * 0.5);
         this.stableTicks = 0;
         this.correctedThisTick = false;
         RecoveredQqClass.displayInfo("Сервер скорректировал clip; шаг снижен до " + String.format(Locale.ROOT, "%.2f", this.step));
      } else if (++this.stableTicks >= 20 && this.step < 7.5) {
         this.step = Math.min(7.5, this.step + 0.25);
         this.stableTicks = 0;
      }
   }

   private RecoveredGzClass() {
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacketReceive);
   }

   public void cancel() {
      this.clear();
   }
}
