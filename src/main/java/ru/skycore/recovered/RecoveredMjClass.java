package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import ru.skycore.module.render.SantaHatModule;

public final class RecoveredMjClass extends RenderLayer<AvatarRenderState, PlayerModel> {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("skycore", "textures/cosmetics/hats/santa_hat.png");
   private final Map<Player, RecoveredMlClass> motion;
   private final ModelPart hat = RecoveredMkClass.bake();

   public RecoveredMjClass(RenderLayerParent<AvatarRenderState, PlayerModel> var1) {
      super(var1);
      this.motion = new WeakHashMap<>();
   }

   private void submitPart(String var1, PoseStack var2, SubmitNodeCollector var3, RenderType var4, int var5) {
      var3.submitModelPart(this.hat.getChild(var1), var2, var4, var5, OverlayTexture.NO_OVERLAY, null);
   }

   private static void bend(PoseStack var0, float var1, float var2, float var3, float var4) {
      var0.translate(var1 / 16.0F, var2 / 16.0F, 0.0F);
      var0.mulPose(Axis.XP.rotationDegrees(var3));
      var0.mulPose(Axis.ZP.rotationDegrees(var4));
      var0.translate(-var1 / 16.0F, -var2 / 16.0F, 0.0F);
   }

   public void submit(PoseStack var1, SubmitNodeCollector var2, int var3, AvatarRenderState var4, float var5, float var6) {
      Minecraft var7 = Minecraft.getInstance();
      if (!SantaHatModule.INSTANCE.isEnabled()) {
         this.motion.clear();
      } else if (var7.player != null && var7.level != null && !var4.isInvisible && !var4.isSpectator) {
         Player var8;
         if (var4.id == var7.player.getId()) {
            var8 = var7.player;
         } else {
            if (!(var7.level.getEntity(var4.id) instanceof Player var9) || !RecoveredUeClass.INSTANCE.isFriend(var9.getGameProfile().name())) {
               return;
            }

            var8 = var9;
         }

         RecoveredMlClass var18 = this.motion.computeIfAbsent(var8, var0 -> new RecoveredMlClass());
         var18.update(
            var8.getX() - var8.xo, var8.getY() - var8.yo, var8.getZ() - var8.zo, var4.bodyRot + var4.yRot, var8.onGround(), var7.isPaused(), System.nanoTime()
         );
         var1.pushPose();

         try {
            ((PlayerModel)this.getParentModel()).head.translateAndRotate(var1);
            var1.translate(0.0F, -Mth.clamp(var18.lift.value, 0.0F, 1.0F) / 16.0F, 0.0F);
            this.hat.translateAndRotate(var1);
            RenderType var11 = RenderTypes.entityCutout(TEXTURE);
            this.submitPart("brim", var1, var2, var11, var3);
            this.submitPart("lower", var1, var2, var11, var3);
            bend(var1, -0.2892F, -8.72718F, var18.pitch.value, var18.roll.value);
            this.submitPart("upper", var1, var2, var11, var3);
            bend(var1, -1.03024F, -9.75039F, var18.pitch.value * 0.65F, var18.roll.value * 0.5F);
            this.submitPart("tip", var1, var2, var11, var3);
            this.submitPart("pom", var1, var2, var11, var3);
         } finally {
            var1.popPose();
         }
      }
   }
}
