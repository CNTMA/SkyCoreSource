package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class RecoveredKvClass {
   private static float у7 = (float) (Math.PI / 180.0);
   private static float уЪ = (float) (Math.PI / 180.0);
   private static float бД;
   public static double ЧН;
   private static float уШ = (float) (Math.PI / 180.0);
   private static float ИР = (float) (Math.PI / 180.0);
   private static float ИI = (float) (Math.PI / 180.0);
   private static float Ит = (float) (Math.PI / 180.0);
   private static Quaternionf б;

   public static double тЖ(double var0) {
      return Math.ceil(var0);
   }

   public static void з(PoseStack var0, double var1) {
      var0.translate(0.0, 0.0, var1);
   }

   public static double ъ(double var0, double var2) {
      return Math.pow(var0, var2);
   }

   public static void Ъ(PoseStack var0, double var1, double var3, double var5) {
      var0.translate(var1, var3, var5);
   }

   public static void з(PoseStack var0, double var1, double var3, double var5) {
      Matrix4f var7 = new Matrix4f(
         1.0F, (float)var1, (float)var1, 0.0F, (float)var3, 1.0F, (float)var3, 0.0F, (float)var5, (float)var5, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F
      );
      var0.last().pose().mul(var7);
   }

   public static double тж(double var0) {
      return Math.cos(var0);
   }

   public static void к(PoseStack var0) {
      var0.popPose();
   }

   public static double ж(double var0, double var2, double var4) {
      return Math.clamp(var0, var2, var4);
   }

   public static void з(PoseStack var0, double var1, double var3, double var5, double var7) {
      var0.rotateAround(б.rotationZ((float)var1 * (float) (Math.PI / 180.0)), (float)var3, (float)var5, (float)var7);
   }

   public static void Ъ(PoseStack var0, double var1) {
      var0.translate(var1, 0.0, 0.0);
   }

   public static void л(PoseStack var0, double var1) {
      var0.translate(0.0, var1, 0.0);
   }

   public static void Э(PoseStack var0) {
      var0.pushPose();
   }

   public static double тъ(double var0) {
      return Math.floor(var0);
   }

   public static void л(PoseStack var0, double var1, double var3, double var5, double var7) {
      var0.rotateAround(б.rotationY((float)var1 * (float) (Math.PI / 180.0)), (float)var3, (float)var5, (float)var7);
   }

   public static double тН(double var0) {
      return Math.round(var0);
   }

   public static void л4() {
      б = new Quaternionf();
   }

   public static void rotateX(PoseStack var0, double var1) {
      var0.mulPose(б.rotationX((float)var1 * (float) (Math.PI / 180.0)));
   }

   public static void л(PoseStack var0, double var1, double var3, double var5) {
      var0.scale((float)var1, (float)var3, (float)var5);
   }

   public static double ъ(double var0, double var2, double var4) {
      return Mth.lerp(var0, var2, var4);
   }

   public static void Э(PoseStack var0, double var1) {
      var0.mulPose(б.rotationZ((float)var1 * (float) (Math.PI / 180.0)));
   }

   public static double тl(double var0) {
      return Math.abs(var0);
   }

   public static void И(PoseStack var0, double var1) {
      var0.mulPose(б.rotationY((float)var1 * (float) (Math.PI / 180.0)));
   }

   public static void Ъ(PoseStack var0, double var1, double var3, double var5, double var7) {
      var0.rotateAround(б.rotationX((float)var1 * (float) (Math.PI / 180.0)), (float)var3, (float)var5, (float)var7);
   }

   public static double тк(double var0) {
      return Math.sin(var0);
   }

   private RecoveredKvClass() {
   }

   static {
      л4();
   }
}
