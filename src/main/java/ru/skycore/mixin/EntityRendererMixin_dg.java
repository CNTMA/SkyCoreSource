package ru.skycore.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.render.NameTagsModule;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin_dg {
   public EntityRendererMixin_dg() {
   }

   @Inject(method = "finalizeRenderState", at = @At("RETURN"))
   private void skycore$hideVanillaNameTag(Entity var1, EntityRenderState var2, CallbackInfo var3) {
      if (NoWebModule.shouldHideVisualSneak(var1)) {
         var2.boundingBoxHeight = NoWebModule.visualHeight(var1);
         var2.eyeHeight = var1.getEyeHeight(Pose.STANDING);
         var2.nameTagAttachment = var1.getDimensions(Pose.STANDING).attachments().getNullable(EntityAttachment.NAME_TAG, 0, var1.getYRot());
      }

      if (NameTagsModule.shouldHideVanillaTag(var1)) {
         var2.nameTag = null;
         var2.scoreText = null;
      }
   }
}
