package ru.skycore.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.Entry;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.OnlineServerEntry;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredReClass;
import ru.skycore.recovered.RecoveredXaClass;
import ru.skycore.ui.recovered.RecoveredWdClass;

@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin_er extends Screen {
   @Shadow
   public ServerSelectionList serverSelectionList;
   @Shadow
   private Button editButton;
   @Shadow
   private Button deleteButton;
   @Shadow
   private ServerList servers;

   public JoinMultiplayerScreenMixin_er() {
      super(Component.literal("Multiplayer"));
   }

   @Inject(method = "init", at = @At("RETURN"))
   private void skycore$ensurePinnedOnInit(CallbackInfo var1) {
      if (this.servers != null) {
         RecoveredReClass.ensurePresent(this.servers);
      }

      RecoveredXaClass.current();
      RecoveredXaClass.Profile var2 = RecoveredXaClass.current();
      String var3 = var2.enabled() ? "Proxy: " + var2.address() : "Proxy: OFF";
      if (var3.length() > 23) {
         var3 = var3.substring(0, 22) + "…";
      }

      this.addRenderableWidget(
         Button.builder(Component.literal(var3), var1x -> this.minecraft.setScreenAndShow(new RecoveredWdClass(this))).bounds(5, 5, 120, 20).build()
      );
   }

   @Inject(method = "onSelectedChange", at = @At("RETURN"))
   private void skycore$disablePinnedActions(CallbackInfo var1) {
      ServerData var2 = this.skycore$selectedServerData();
      if (var2 != null && RecoveredReClass.matches(var2)) {
         this.editButton.active = false;
         this.deleteButton.active = false;
      }
   }

   @Inject(method = "deleteCallback", at = @At("HEAD"), cancellable = true)
   private void skycore$blockPinnedDelete(boolean var1, CallbackInfo var2) {
      if (var1) {
         ServerData var3 = this.skycore$selectedServerData();
         if (var3 != null && RecoveredReClass.matches(var3)) {
            var2.cancel();
         }
      }
   }

   @Inject(method = "editServerCallback", at = @At("HEAD"), cancellable = true)
   private void skycore$blockPinnedEdit(boolean var1, CallbackInfo var2) {
      if (var1) {
         ServerData var3 = this.skycore$selectedServerData();
         if (var3 != null && RecoveredReClass.matches(var3)) {
            var2.cancel();
         }
      }
   }

   private ServerData skycore$selectedServerData() {
      if (this.serverSelectionList == null) {
         return null;
      }

      Entry var1 = (Entry)this.serverSelectionList.getSelected();
      return var1 instanceof OnlineServerEntry var2 ? var2.getServerData() : null;
   }
}
