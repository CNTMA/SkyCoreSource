package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.model.object.skull.SkullModelBase.State;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;
import ru.skycore.render.PlayerHeadSkinCache;

public final class RecoveredXiClass implements NoDataSpecialModelRenderer {
   private final float animation;
   private final RenderType fallback;
   private final String skinUrl;
   private final SkullModelBase model;

   public void submit(PoseStack var1, SubmitNodeCollector var2, int var3, int var4, boolean var5, int var6) {
      RenderType var7 = this.fallback;
      if (this.skinUrl != null) {
         PlayerHeadSkinCache.request(this.skinUrl);
         Identifier var8 = PlayerHeadSkinCache.getIfReady(this.skinUrl);
         if (var8 != null) {
            var7 = SkullBlockRenderer.getPlayerSkinRenderType(var8);
         }
      }

      SkullBlockRenderer.submitSkull(this.animation, var1, var2, var3, this.model, var7, var6, null);
   }

   public RecoveredXiClass(SkullModelBase var1, float var2, RenderType var3, String var4) {
      this.model = var1;
      this.animation = var2;
      this.fallback = var3;
      this.skinUrl = var4;
   }

   public void getExtents(Consumer<Vector3fc> var1) {
      PoseStack var2 = new PoseStack();
      var2.translate(0.5F, 0.0F, 0.5F);
      var2.scale(-1.0F, -1.0F, 1.0F);
      State var3 = new State();
      var3.animationPos = this.animation;
      var3.yRot = 180.0F;
      this.model.setupAnim(var3);
      this.model.root().getExtentsForGui(var2, var1);
   }
}
