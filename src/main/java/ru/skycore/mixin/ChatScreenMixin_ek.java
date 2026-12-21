package ru.skycore.mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.client.SkycoreClient;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin_ek extends Screen {
   @Shadow
   public EditBox input;
   @Shadow
   private CommandSuggestions commandSuggestions;
   @Unique
   private Button skycore$privacyButton;
   @Unique
   private static boolean skycore$hideInfo;
   @Unique
   private static boolean skycore$privacyLoaded;
   @Unique
   private static final Pattern skycore$AUTH_COMMAND = Pattern.compile("^/(?:[a-z0-9_.-]+:)?(?:login|l|register|reg)(?=\\s|$)", 2);

   public ChatScreenMixin_ek() {
      super(Component.literal("Chat"));
   }

   @Unique
   private static Path skycore$privacyPath() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve("chat_config.txt");
   }

   @Unique
   private static int skycore$passwordStart(String var0) {
      Matcher var1 = skycore$AUTH_COMMAND.matcher(var0);
      if (!var1.find()) {
         return -1;
      }

      int var2 = var1.end();

      while (var2 < var0.length() && Character.isWhitespace(var0.charAt(var2))) {
         var2++;
      }

      return var2;
   }

   @Unique
   private boolean skycore$maskActive() {
      return skycore$hideInfo && this.input != null && skycore$passwordStart(this.input.getValue()) >= 0;
   }

   @Unique
   private static Component skycore$privacyLabel() {
      return Component.literal("Скрыть информацию: " + skycore$hideInfo);
   }

   @Inject(method = "init", at = @At("RETURN"))
   private void skycore$addPrivacyButton(CallbackInfo var1) {
      if (!skycore$privacyLoaded) {
         skycore$privacyLoaded = true;

         try {
            if (Files.isRegularFile(skycore$privacyPath())) {
               skycore$hideInfo = Boolean.parseBoolean(Files.readString(skycore$privacyPath()).trim());
            }
         } catch (IOException var3) {
         }
      }

      int var2 = Math.min(Math.max(1, this.width - 4), Math.max(140, this.font.width("Скрыть информацию: false") + 16));
      this.skycore$privacyButton = (Button)this.addRenderableOnly(Button.builder(skycore$privacyLabel(), var1x -> {
         skycore$hideInfo = !skycore$hideInfo;
         var1x.setMessage(skycore$privacyLabel());

         try {
            Files.writeString(skycore$privacyPath(), Boolean.toString(skycore$hideInfo));
         } catch (IOException var3x) {
         }

         this.input.setSuggestion(null);
         this.commandSuggestions.hide();
         if (!skycore$hideInfo) {
            this.commandSuggestions.updateCommandInfo();
         }
      }).bounds(this.width - var2 - 2, this.height - 36, var2, 20).build());
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
   private void skycore$clickPrivacyButton(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this.skycore$privacyButton != null && this.skycore$privacyButton.mouseClicked(var1, var2)) {
         this.setFocused(this.input);
         var3.setReturnValue(true);
      }
   }

   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void skycore$drawPasswordMask(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.skycore$maskActive()) {
         String var6 = this.input.getValue();
         int var7 = skycore$passwordStart(var6);
         EditBoxMixin_f var8 = (EditBoxMixin_f)this.input;
         Font var9 = var8.skycore$getEditFont();
         int var10 = Math.max(0, Math.min(var6.length(), var8.skycore$getDisplayPos()));
         String var11 = var9.plainSubstrByWidth(var6.substring(var10), this.input.getInnerWidth());
         int var12 = Math.max(0, var7 - var10);
         if (var12 < var11.length()) {
            int var13 = var8.skycore$getTextX() + var9.width(var11.substring(0, var12));
            int var14 = Math.min(this.input.getX() + this.input.getWidth(), var8.skycore$getTextX() + var9.width(var11) + 2);
            if (var14 > var13) {
               int var15 = var8.skycore$getTextY();
               var1.nextStratum();
               var1.fill(var13, var15 - 1, var14, var15 + 10, -16777216);
            }
         }
      }
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void skycore$clearPrivateSuggestions(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.skycore$maskActive()) {
         this.input.setSuggestion(null);
         this.commandSuggestions.hide();
      }
   }

   @Redirect(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/CommandSuggestions;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
      )
   )
   private void skycore$hidePrivateSuggestions(CommandSuggestions var1, GuiGraphicsExtractor var2, int var3, int var4) {
      if (!this.skycore$maskActive()) {
         var1.extractRenderState(var2, var3, var4);
      }
   }

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   private void skycore$closeHudEditorFirst(KeyEvent var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1.key() == 256 && SkycoreClient.interfaceRenderer() != null && SkycoreClient.interfaceRenderer().dismissEditorOnEscape()) {
         var2.setReturnValue(true);
      }
   }

   @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
   private void skycore$handleClientCommand(String var1, boolean var2, CallbackInfo var3) {
      ChatScreen var4 = (ChatScreen)(Object)this;
      String var5 = var4.normalizeChatMessage(var1);
      if (SkycoreClient.commands() != null && SkycoreClient.commands().tryExecute(var5)) {
         if (var2) {
            Minecraft.getInstance().gui.hud.getChat().addRecentChat(var5);
         }

         var3.cancel();
      }
   }
}
