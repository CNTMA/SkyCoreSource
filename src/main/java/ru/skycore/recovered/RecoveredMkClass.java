package ru.skycore.recovered;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class RecoveredMkClass {
   private RecoveredMkClass() {
   }

   private static float radians(float var0) {
      return (float)Math.toRadians(var0);
   }

   public static ModelPart bake() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot()
         .addOrReplaceChild("santa_hat", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, radians(90.0F), 0.0F));
      var1.addOrReplaceChild(
         "tip",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -1.5F, 3.0F, 3.0F, 3.0F),
         PartPose.offsetAndRotation(-0.53024F, -10.61642F, 0.0F, 0.0F, 0.0F, radians(-60.0F))
      );
      var1.addOrReplaceChild(
         "upper",
         CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 4.0F, 6.0F),
         PartPose.offsetAndRotation(-1.03024F, -9.75039F, 0.0F, 0.0F, 0.0F, radians(-50.0F))
      );
      var1.addOrReplaceChild(
         "lower",
         CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -2.0F, -4.0F, 9.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(-0.2892F, -8.72718F, 0.0F, 0.0F, 0.0F, radians(-20.0F))
      );
      var1.addOrReplaceChild(
         "pom",
         CubeListBuilder.create().texOffs(0, 16).addBox(-3.09808F, -2.16987F, -2.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(-5.78024F, -12.11642F, 0.0F, 0.0F, 0.0F, radians(15.0F))
      );
      var1.addOrReplaceChild(
         "brim",
         CubeListBuilder.create().texOffs(0, 16).addBox(-5.5F, -1.0F, -4.5F, 10.0F, 4.0F, 9.0F, new CubeDeformation(0.1F)),
         PartPose.offsetAndRotation(-0.2892F, -8.72718F, 0.0F, 0.0F, 0.0F, radians(-15.0F))
      );
      return LayerDefinition.create(var0, 64, 32).bakeRoot().getChild("santa_hat");
   }
}
