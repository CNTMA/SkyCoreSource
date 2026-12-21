package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class RecoveredXgClass implements SpecialModelRenderer<RenderInfo> {
   private static final float GUI_LIFT = -0.0374F;
   private final SpecialModelRenderer<RenderInfo> delegate;

   public void getExtents(Consumer<Vector3fc> var1) {
      this.delegate.getExtents(var1xx -> var1.accept(new Vector3f(var1xx).add(0.0F, -0.0374F, 0.0F)));
   }

   public void submit(RenderInfo var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, boolean var6, int var7) {
      var2.pushPose();
      var2.translate(0.0F, -0.0374F, 0.0F);
      this.delegate.submit(var1, var2, var3, var4, var5, var6, var7);
      var2.popPose();
   }

   public RecoveredXgClass(SpecialModelRenderer<RenderInfo> var1) {
      this.delegate = var1;
   }

   public RenderInfo extractArgument(ItemStack var1) {
      return (RenderInfo)this.delegate.extractArgument(var1);
   }
}
