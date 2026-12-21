package ru.skycore.mixin;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.CommandManager;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin_em {
   @Shadow
   @Final
   public EditBox input;
   @Shadow
   private ParseResults<ClientSuggestionProvider> currentParse;
   @Shadow
   private CompletableFuture<Suggestions> pendingSuggestions;
   @Shadow
   private boolean currentParseIsCommand;
   @Shadow
   private boolean keepSuggestions;

   public CommandSuggestionsMixin_em() {
   }

   @Shadow
   public abstract void showSuggestions(boolean var1);

   @Shadow
   public abstract void hide();

   @Inject(method = "updateCommandInfo", at = @At("HEAD"), cancellable = true)
   private void skycore$suggestClientCommands(CallbackInfo var1) {
      CommandManager var2 = SkycoreClient.commands();
      if (var2 != null) {
         String var3 = var2.getPrefix();
         String var4 = this.input.getValue();
         if (var3 != null && !var3.isEmpty() && var4 != null && var4.startsWith(var3)) {
            if (this.keepSuggestions) {
               var1.cancel();
            } else {
               this.input.setSuggestion(null);
               this.hide();
               this.pendingSuggestions = null;
               ClientSuggestionProvider var5 = var2.getSource();
               if (var5 == null) {
                  var1.cancel();
               } else {
                  StringReader var6 = new StringReader(var4);
                  var6.setCursor(var3.length());
                  this.currentParse = var2.getDispatcher().parse(var6, var5);
                  this.currentParseIsCommand = true;
                  int var7 = this.input.getCursorPosition();
                  if (var7 >= var3.length()) {
                     CompletableFuture<Suggestions> var8 = var2.getDispatcher().getCompletionSuggestions(this.currentParse, var7);
                     this.pendingSuggestions = var8;
                     var8.thenAccept(
                        var4xx -> Minecraft.getInstance()
                           .execute(
                              () -> {
                                 if (this.pendingSuggestions == var8
                                    && var4.equals(this.input.getValue())
                                    && var7 == this.input.getCursorPosition()
                                    && !var4xx.isEmpty()) {
                                    this.showSuggestions(false);
                                 }
                              }
                           )
                     );
                  }

                  var1.cancel();
               }
            }
         }
      }
   }
}
