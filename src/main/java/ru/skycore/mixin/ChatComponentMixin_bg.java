package ru.skycore.mixin;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.misc.MediaHiderModule;
import ru.skycore.module.misc.StreamerModeModule;
import ru.skycore.recovered.RecoveredUeClass;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin_bg {
   @Shadow
   private int chatScrollbarPos;
   @Shadow
   private boolean newMessageSinceScroll;
   @Unique
   private boolean skycore$streamerEnabled;
   @Unique
   private long skycore$friendRevision = -1L;
   @Unique
   private long skycore$aliasRevision = -1L;
   @Unique
   private long skycore$mediaRevision = -1L;

   public ChatComponentMixin_bg() {
   }

   @Shadow
   private void refreshTrimmedMessages() {
      throw new AssertionError();
   }

   @Shadow
   public abstract void scrollChat(int var1);

   @Redirect(
      method = "addMessageToDisplayQueue",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/chat/GuiMessage;splitLines(Lnet/minecraft/client/gui/Font;I)Ljava/util/List;")
   )
   private List<FormattedCharSequence> skycore$maskMessage(GuiMessage var1, Font var2, int var3) {
      Component var4 = MediaHiderModule.INSTANCE.isEnabled() ? MediaHiderModule.chat(var1.content()) : StreamerModeModule.protectDisplayNames(var1.content());
      return var4 == var1.content()
         ? var1.splitLines(var2, var3)
         : new GuiMessage(var1.addedTime(), var4, var1.signature(), var1.source(), var1.tag()).splitLines(var2, var3);
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V",
      at = @At("HEAD")
   )
   private void skycore$refreshPrivacy(GuiGraphicsExtractor var1, Font var2, int var3, int var4, int var5, DisplayMode var6, boolean var7, CallbackInfo var8) {
      boolean var9 = StreamerModeModule.INSTANCE.isEnabled();
      long var10 = RecoveredUeClass.INSTANCE.revision();
      long var12 = SkycoreClient.customNames().revision();
      long var14 = MediaHiderModule.revision();
      if (var14 != this.skycore$mediaRevision
         || var9 != this.skycore$streamerEnabled
         || var9 && (var10 != this.skycore$friendRevision || var12 != this.skycore$aliasRevision)) {
         this.skycore$mediaRevision = var14;
         this.skycore$streamerEnabled = var9;
         this.skycore$friendRevision = var10;
         this.skycore$aliasRevision = var12;
         int var16 = this.chatScrollbarPos;
         boolean var17 = this.newMessageSinceScroll;
         this.chatScrollbarPos = 0;
         this.refreshTrimmedMessages();
         this.scrollChat(var16);
         if (this.chatScrollbarPos > 0) {
            this.newMessageSinceScroll = var17;
         }
      }
   }
}
