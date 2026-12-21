package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import ru.skycore.mixin.ModelPartMixin_t;

public final class RecoveredOxClass extends SubmitNodeCollection implements SubmitNodeCollector {
   private final List<RecoveredOxClass.Triangle> faces = new ArrayList<>();
   private double area;

   public RecoveredOxClass() {
   }

   private static Vec3 transform(PoseStack var0, Vector3fc var1) {
      Vector3f var2 = var0.last().pose().transformPosition(var1, new Vector3f());
      return new Vec3(var2.x, var2.y, var2.z);
   }

   public static List<Vec3> sample(EntityRenderState var0, Random var1) {
      Minecraft var2 = Minecraft.getInstance();
      EntityRenderer var3 = var2.getEntityRenderDispatcher().getRenderer(var0);
      CameraRenderState var4 = var2.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
      if (var4 == null) {
         return List.of();
      }

      RecoveredOxClass var5 = new RecoveredOxClass();
      PoseStack var6 = new PoseStack();
      Vec3 var7 = var3.getRenderOffset(var0);
      var6.translate(var7.x, var7.y, var7.z);
      var3.submit(var0, var6, var5, var4);
      int var8 = Math.clamp((int)(var5.area * 155.0), 140, 1700);
      ArrayList var9 = new ArrayList(var8);
      int var10 = 0;

      for (int var11 = 0; var11 < var8 && !var5.faces.isEmpty(); var11++) {
         double var12 = (var11 + var1.nextDouble()) * var5.area / var8;

         while (var10 + 1 < var5.faces.size() && var12 > var5.faces.get(var10).endArea) {
            var10++;
         }

         RecoveredOxClass.Triangle var14 = var5.faces.get(var10);
         double var15 = Math.sqrt(var1.nextDouble());
         double var17 = var1.nextDouble();
         var9.add(var14.a.add(var14.ab.scale(var15 * (1.0 - var17))).add(var14.ac.scale(var15 * var17)));
      }

      return var9;
   }

   public void submitItem(PoseStack var1, ItemDisplayContext var2, int var3, int var4, int var5, int[] var6, List<BakedQuad> var7, FoilType var8) {
      for (BakedQuad var10 : var7) {
         Vec3[] var11 = new Vec3[4];

         for (int var12 = 0; var12 < 4; var12++) {
            var11[var12] = transform(var1, var10.position(var12));
         }

         this.polygon(var11);
      }
   }

   public OrderedSubmitNodeCollector order(int var1) {
      return this;
   }

   public <S> void submitModel(
      Model<? super S> var1, S var2, PoseStack var3, RenderType var4, int var5, int var6, int var7, TextureAtlasSprite var8, int var9, CrumblingOverlay var10
   ) {
      var1.setupAnim(var2);
      this.collect(var1.root(), var3);
   }

   private void polygon(Vec3[] var1) {
      for (int var2 = 1; var2 + 1 < var1.length; var2++) {
         Vec3 var3 = var1[var2].subtract(var1[0]);
         Vec3 var4 = var1[var2 + 1].subtract(var1[0]);
         double var5 = var3.cross(var4).length() * 0.5;
         if (var5 > 1.0E-8) {
            this.area += var5;
            this.faces.add(new RecoveredOxClass.Triangle(var1[0], var3, var4, this.area));
         }
      }
   }

   private void collect(ModelPart var1, PoseStack var2) {
      if (var1.visible) {
         var2.pushPose();
         var1.translateAndRotate(var2);
         ModelPartMixin_t var3 = (ModelPartMixin_t)(Object)var1;
         if (!var1.skipDraw) {
            for (Cube var5 : var3.skycore$getCubes()) {
               for (Polygon var9 : var5.polygons) {
                  Vertex[] var10 = var9.vertices();
                  Vec3[] var11 = new Vec3[var10.length];

                  for (int var12 = 0; var12 < var10.length; var12++) {
                     Vertex var13 = var10[var12];
                     var11[var12] = transform(var2, new Vector3f(var13.worldX(), var13.worldY(), var13.worldZ()));
                  }

                  this.polygon(var11);
               }
            }
         }

         for (ModelPart var18 : var3.skycore$getChildren().values()) {
            this.collect(var18, var2);
         }

         var2.popPose();
      }
   }

   public record Triangle(Vec3 a, Vec3 ab, Vec3 ac, double endArea) {
      public Triangle {
      }
   }
}
