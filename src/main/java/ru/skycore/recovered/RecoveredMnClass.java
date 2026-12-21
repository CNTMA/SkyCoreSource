package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.CosmeticsModule;
import ru.skycore.ui.recovered.RecoveredVkClass;

public final class RecoveredMnClass extends RenderLayer<AvatarRenderState, PlayerModel> {
   public void submit(PoseStack var1, SubmitNodeCollector var2, int var3, AvatarRenderState var4, float var5, float var6) {
      CosmeticsModule var7 = SkycoreClient.modules().get(CosmeticsModule.class).orElse(null);
      if (var7 != null) {
         Minecraft var8 = Minecraft.getInstance();
         if (var8.gui.screen() instanceof RecoveredVkClass var9 && var9.catalogCosmetic(var4) instanceof RecoveredUwClass.Entry var10) {
            String var17 = var10.id();
            String var12 = var10.category();
            var7.renderer()
               .submitAttached(
                  var1,
                  var2,
                  (PlayerModel)this.getParentModel(),
                  var3,
                  var12.equals("wings") ? var17 : "",
                  var12.equals("backpacks") ? var17 : "",
                  var12.equals("hats") ? var17 : "",
                  var12.equals("masks") ? var17 : "",
                  var12.equals("pets") ? var17 : "",
                  var12.equals("left_arm") ? var17 : "",
                  var12.equals("right_arm") ? var17 : "",
                  var12.equals("left_leg") ? var17 : "",
                  var12.equals("right_leg") ? var17 : ""
               );
         } else if (var7.isEnabled() && var8.player != null && var4.id == var8.player.getId()) {
            var7.renderer()
               .submitAttached(
                  var1,
                  var2,
                  (PlayerModel)this.getParentModel(),
                  var3,
                  var7.selected("wings"),
                  var7.selected("backpacks"),
                  var7.selected("hats"),
                  var7.selected("masks"),
                  var7.selected("pets"),
                  var7.selected("left_arm"),
                  var7.selected("right_arm"),
                  var7.selected("left_leg"),
                  var7.selected("right_leg")
               );
         }
      }
   }

   public RecoveredMnClass(RenderLayerParent<AvatarRenderState, PlayerModel> var1) {
      super(var1);
   }
}
