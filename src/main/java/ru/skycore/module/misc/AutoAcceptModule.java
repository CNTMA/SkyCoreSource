package ru.skycore.module.misc;

import java.util.Locale;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.BossHealthOverlayMixin_b;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.setting.BooleanSetting;

public final class AutoAcceptModule extends Module implements RecoveredRaClass {
   private Object lastLevel;
   private long lastPvp;
   public static final AutoAcceptModule INSTANCE = new AutoAcceptModule();
   private Runnable pendingAccept;
   private static final String[] TELEPORT_REQUESTS = new String[]{
      "телепортироваться",
      "просит к вам телепортироваться",
      "запрашивает телепорт к вам",
      "хочет к вам телепортироваться",
      "приглашает вас к себе",
      "has requested teleport",
      "has requested to teleport to you"
   };
   private final BooleanSetting acceptAll;
   private final BooleanSetting onlyFriends = this.add(new BooleanSetting("Только от друзей", true));

   public static boolean isTeleportRequest(String var0) {
      for (String var4 : TELEPORT_REQUESTS) {
         if (var0.contains(var4)) {
            return true;
         }
      }

      return false;
   }

   private void onPacket(PacketEventBe var1) {
      if (this.isEnabled()
         && mc.player != null
         && mc.level != null
         && mc.getConnection() != null
         && var1.getPacket() instanceof ClientboundSystemChatPacket var2
         && !this.updatePvp()) {
         String var7 = var2.content().getString().toLowerCase(Locale.ROOT);
         if (isTeleportRequest(var7) && (this.acceptAll.get() || !this.onlyFriends.get() || isFriendRequest(var7))) {
            this.scheduleAccept();
         }
      }
   }

   private void scheduleAccept() {
      if (this.pendingAccept == null) {
         boolean var1 = this.acceptAll.get();
         ClientPacketListener var2 = mc.getConnection();
         ClientLevel var3 = mc.level;
         this.pendingAccept = () -> {
            this.pendingAccept = null;
            if (this.isEnabled()
               && mc.player != null
               && mc.level == var3
               && var2 != null
               && mc.getConnection() == var2
               && !this.updatePvp()
               && this.acceptAll.get() == var1) {
               var2.sendCommand(var1 ? "tpaccept all" : "tpaccept");
            }
         };
         RecoveredWoClass.schedule(this.pendingAccept);
      }
   }

   private static boolean isFriendRequest(String var0) {
      for (String var2 : RecoveredUeClass.INSTANCE.getFriends()) {
         if (var2 != null && !var2.isEmpty() && var0.contains(var2.toLowerCase(Locale.ROOT))) {
            return true;
         }
      }

      return false;
   }

   public void cancelPendingAction() {
      RecoveredWoClass.releaseScheduled(this.pendingAccept);
      this.pendingAccept = null;
   }

   private void onTick(PlayerEventBj var1) {
      if (this.isEnabled()) {
         this.updatePvp();
      }
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   private boolean updatePvp() {
      if (this.lastLevel != mc.level) {
         this.lastLevel = mc.level;
         this.lastPvp = 0L;
      }

      if (mc.level != null && mc.player != null) {
         long var1 = System.nanoTime();
         BossHealthOverlayMixin_b var3 = (BossHealthOverlayMixin_b)mc.gui.hud.getBossOverlay();
         boolean var4 = var3.skycore$getEvents()
            .values()
            .stream()
            .map(var0 -> var0.getName().getString().toLowerCase(Locale.ROOT))
            .anyMatch(var0 -> var0.contains("pvp") || var0.contains("пвп"));
         if (var4) {
            this.lastPvp = var1;
         }

         return var4 || this.lastPvp != 0L && var1 - this.lastPvp < 250000000L;
      } else {
         return false;
      }
   }

   private AutoAcceptModule() {
      super("AutoAccept", "Принимает запросы на телепортацию", Category.MISC);
      this.acceptAll = this.add(new BooleanSetting("Принимать всех", false));
      this.onlyFriends.visibleWhen(() -> !this.acceptAll.get());
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onTick);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.cancelPendingAction());
   }

   @Override
   public void onDisable() {
      this.cancelPendingAction();
      super.onDisable();
   }
}
