package ru.skycore.mixin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin_fm {
   @Unique
   private final Map<FormattedText, FormattedCharSequence> skycore$visualOrderCache = new LinkedHashMap<FormattedText, FormattedCharSequence>(128, 0.75F, true) {
      @Override
      public boolean removeEldestEntry(Entry<FormattedText, FormattedCharSequence> var1) {
         return this.size() > 512;
      }
   };

   public ClientLanguageMixin_fm() {
   }

   @Inject(method = "getVisualOrder", at = @At("HEAD"), cancellable = true)
   private void skycore$findVisualOrder(FormattedText var1, CallbackInfoReturnable<FormattedCharSequence> var2) {
      if (var1 != null && !(var1 instanceof MutableComponent)) {
         synchronized (this.skycore$visualOrderCache) {
            FormattedCharSequence var4 = this.skycore$visualOrderCache.get(var1);
            if (var4 != null) {
               var2.setReturnValue(var4);
            }
         }
      }
   }

   @Inject(method = "getVisualOrder", at = @At("RETURN"))
   private void skycore$rememberVisualOrder(FormattedText var1, CallbackInfoReturnable<FormattedCharSequence> var2) {
      if (var1 != null && !(var1 instanceof MutableComponent) && var2.getReturnValue() != null) {
         synchronized (this.skycore$visualOrderCache) {
            this.skycore$visualOrderCache.put(var1, (FormattedCharSequence)var2.getReturnValue());
         }
      }
   }
}
