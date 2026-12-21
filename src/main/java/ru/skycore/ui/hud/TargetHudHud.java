package ru.skycore.ui.hud;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.mixin.ModelPartMixin_t;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.misc.MediaHiderModule;
import ru.skycore.module.misc.StreamerModeModule;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredLmClass;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredNeClass;
import ru.skycore.recovered.RecoveredPhClass;
import ru.skycore.recovered.RecoveredQsClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class TargetHudHud {
   private final DraggableElement draggable = new DraggableElement("target_hud", 0.43F, 0.62F);
   private float hitFlash;
   private float ghostHealth;
   private int healthValue;
   private static final long HP_VALUE_TRANSITION_MS = 220L;
   private float headDamageProgress;
   private long healthTransitionAt;
   private static final float HEALTH_RESPONSE_PER_HP = 2.35F;
   private static final int ABSORPTION_GOLD = -14521;
   private float displayedHealth;
   private int previousHealthValue;
   private long lastFrameAt;
   private LivingEntity visibleTarget;
   private float displayedAbsorption;
   private static final float HEALTH_RESPONSE_MAX = 30.0F;
   private static final float ALPHA_SPEED = 5.5F;
   private LivingEntity animatedTarget;
   private int lastHeadHurtTime;
   private float alpha;
   private long lastHeadDamageAt;
   private static final float HEALTH_RESPONSE_MIN = 4.0F;

   public TargetHudHud() {
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * Math.min(var2, 1.0F);
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static void drawFadingName(float var0, float var1, float var2, String var3, float var4, float var5, int var6) {
      RecoveredNeClass var7 = RecoveredMzClass.sfRoundedMedium();
      if (var7.getWidth(var3, var2) <= var4) {
         RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.sfRoundedMedium()).color(var6).draw();
      } else {
         float var8 = var0 + var4;
         float var9 = Math.max(var0, var8 - var5);
         float var10 = var1 - var2 * 0.35F;
         float var11 = var2 * 1.8F;
         float var12 = Math.max(0.0F, var9 - var0);
         if (var12 > 0.0F) {
            RecoveredMfClass.pushScissor(var0, var10, var12, var11);

            try {
               RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.sfRoundedMedium()).color(var6).draw();
            } finally {
               RecoveredMfClass.popScissor();
            }
         }

         float var13 = 1.0F;

         for (float var14 = var9; var14 < var8; var14 += var13) {
            float var15 = Math.min(var13, var8 - var14);
            float var16 = clamp((var14 + var15 * 0.5F - var9) / Math.max(1.0F, var8 - var9), 0.0F, 1.0F);
            float var17 = var16 * var16 * (3.0F - 2.0F * var16);
            float var18 = 1.0F - var17;
            if (var18 > 0.001F) {
               RecoveredMfClass.pushScissor(var14, var10, var15, var11);

               try {
                  RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.sfRoundedMedium()).color(withAlpha(var6, var18)).draw();
               } finally {
                  RecoveredMfClass.popScissor();
               }
            }
         }
      }
   }

   private void renderBarStyle(LivingEntity var1, float var2) {
      var2 *= 1.344F;
      ThemeManager var3 = SkycoreClient.themes();
      float var4 = 100.0F * var2;
      float var5 = 38.0F * var2;
      this.draggable.setBounds(var4, var5);
      float var6 = this.draggable.x();
      float var7 = this.draggable.y();
      int var8 = withAlpha(var3.accent(), this.alpha);
      drawBlock(var6, var7, var4, var5, 7.0F * var2, var2, this.alpha);
      this.drawHead(var1, var6 + 4.0F * var2, var7 + 4.0F * var2, 30.0F * var2, this.alpha, 0.125F);
      float var9 = var6 + 37.0F * var2;
      float var10 = Math.max(0.0F, var6 + var4 - 5.0F * var2 - var9);
      RecoveredMfClass.pushScissor(var9, var7 + 3.0F * var2, var10, 13.0F * var2);

      try {
         drawFadingName(var9, var7 + 6.0F * var2, 8.34F * var2, displayName(var1), var10, 7.0F * var2, withAlpha(-1, 0.95F * this.alpha));
      } finally {
         RecoveredMfClass.popScissor();
      }

      float var11 = var7 + 27.0F * var2;
      float var12 = Math.max(1.0F, var4 - 42.0F * var2);
      float var13 = 5.5F * var2;
      float var14 = Math.max(1.0F, var1.getMaxHealth());
      float var15 = clamp(this.displayedHealth / var14, 0.0F, 1.0F);
      float var16 = clamp(this.ghostHealth / var14, 0.0F, 1.0F);
      int var17 = var3.accent();
      int var18 = mixColor(var17, -16777216, 0.7F);
      drawHealthGradient(var9, var11, var12, var13, withAlpha(var18, 0.25F * this.alpha), withAlpha(var17, 0.25F * this.alpha));
      if (var16 > var15 + 0.001F) {
         drawHealthGradient(var9, var11, var12 * var16, var13, withAlpha(var18, 0.78F * this.alpha), withAlpha(var17, 0.78F * this.alpha));
      }

      if (var15 > 0.001F) {
         drawHealthGradient(var9, var11, var12 * var15, var13, withAlpha(var18, this.alpha), var8);
      }

      float var19 = clamp(this.displayedAbsorption / var14, 0.0F, 1.0F);
      if (this.displayedAbsorption > 0.01F && var19 > 0.001F) {
         drawHealthGradient(var9, var11, var12 * var19, var13, withAlpha(-4620013, this.alpha), withAlpha(-14521, this.alpha));
      }

      String var20 = Integer.toString(this.healthValue);
      float var21 = 7.34F * var2;
      float var22 = RecoveredMzClass.sfRoundedSemibold().getWidth(var20, var21);
      float var23 = clamp(var9 + var12 * var15, var9 + 3.0F * var2, var9 + var12 - 3.0F * var2);
      float var24 = Math.max(var9, var23 - var22 * 0.5F);
      float var25 = Math.min(var24, var9 + var12 - var22);
      int var26 = mixColor(withAlpha(-1, this.alpha), var8, 0.32F * this.hitFlash);
      RecoveredMfClass.text(var25, var7 + 14.6F * var2, var21, var20).font(RecoveredMzClass.sfRoundedSemibold()).color(var26).draw();
      drawDownCaret(var23, var7 + 23.9F * var2, 5.0F * var2, var26);
      this.drawItemRow(var1, var6, var7 - 11.0F * var2, 10.0F * var2, 10.0F * var2);
   }

   public void render(float var1, boolean var2) {
      Minecraft var3 = Minecraft.getInstance();
      LivingEntity var4 = this.resolveTarget(var3, var2);
      long var5 = System.nanoTime();
      float var7 = this.lastFrameAt == 0L ? 0.016F : Math.min(0.05F, (float)(var5 - this.lastFrameAt) / 1.0E9F);
      this.lastFrameAt = var5;
      if (var4 != null) {
         this.visibleTarget = var4;
         if (this.animatedTarget != var4) {
            this.animatedTarget = var4;
            this.displayedHealth = Math.max(0.0F, RecoveredQsClass.getDisplayHealth(var4));
            this.displayedAbsorption = 0.0F;
            this.healthValue = (int)Math.ceil(var4.getHealth() + var4.getAbsorptionAmount());
            this.previousHealthValue = this.healthValue;
            this.healthTransitionAt = var5;
            this.headDamageProgress = 0.0F;
            this.lastHeadHurtTime = 0;
            this.lastHeadDamageAt = 0L;
         }
      }

      this.alpha = moveTowards(this.alpha, var4 == null ? 0.0F : 1.0F, 5.5F * var7);
      if (this.visibleTarget != null && this.alpha > 0.001F) {
         LivingEntity var8 = var4 != null ? var4 : this.visibleTarget;
         float var9 = Math.max(0.0F, RecoveredQsClass.getDisplayHealth(var8));
         this.displayedHealth = smoothHealth(this.displayedHealth, var9, var7);
         this.displayedAbsorption = smoothHealth(this.displayedAbsorption, Math.max(0.0F, var8.getAbsorptionAmount()), var7);
         int var10 = (int)Math.ceil(var8.getHealth() + var8.getAbsorptionAmount());
         if (var10 != this.healthValue) {
            this.previousHealthValue = this.healthValue;
            this.healthValue = var10;
            this.healthTransitionAt = var5;
         }

         this.updateDamageFeedback(var8, var5, var7);
         if ("Bar".equals(selectedStyle())) {
            this.renderBarStyle(var8, var1);
         } else {
            this.renderRingStyle(var8, var1, var5);
         }
      } else if (var4 == null) {
         this.visibleTarget = null;
         this.animatedTarget = null;
      }
   }

   private static int withAlpha(int var0, float var1) {
      float var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private static void drawBlock(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      HotkeysHud.drawPanel(var0, var1, var2, var3, var3, var4, var5, 1.0F, var6);
   }

   private LivingEntity resolveTarget(Minecraft var1, boolean var2) {
      if (var2) {
         return var1.player;
      }

      AttackAuraModule var3 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
      LivingEntity var4 = var3 == null ? null : var3.currentTarget();
      return var4 != null && var4.isAlive() ? var4 : null;
   }

   private static TargetHudHud.FaceIcon resolveFaceIcon(LivingEntity var0) {
      EntityRenderer var1 = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(var0);
      EntityRenderState var2 = var1.createRenderState(var0, 1.0F);
      if (var1 instanceof LivingEntityRenderer var3 && var2 instanceof LivingEntityRenderState var4) {
         Identifier var5 = var3.getTextureLocation(var4);
         EntityModel var6 = var3.getModel();
         ModelPart var7 = var6.root();
         Function var8 = var7.createPartLookup();
         ModelPart var9 = (ModelPart)var8.apply("head");
         if (var9 == null) {
            var9 = (ModelPart)var8.apply("body");
         }

         if (var9 == null) {
            var9 = var7;
         }

         TargetHudHud.FaceIcon var10 = findLargestFrontFace(var5, var9);
         return var10 == null && var9 != var7 ? findLargestFrontFace(var5, var7) : var10;
      } else {
         return null;
      }
   }

   private static void drawDownCaret(float var0, float var1, float var2, int var3) {
      GuiGraphicsExtractor var4 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var4 != null) {
         float var5 = var2 * 0.5F;
         float var6 = var5 * 1.4142135F;
         RecoveredMfClass.pushScissor(var0 - var5 - 1.0F, var1, var5 * 2.0F + 2.0F, var5 + 1.0F);
         Matrix3x2fStack var7 = var4.pose();
         var7.pushMatrix();

         try {
            var7.translate(var0, var1);
            var7.rotate((float) (Math.PI / 4));
            RecoveredMfClass.rect(-var6 * 0.5F, -var6 * 0.5F, var6, var6).color(var3).radius(var6 * 0.16F).hudGlow(false).draw();
         } finally {
            var7.popMatrix();
            RecoveredMfClass.popScissor();
         }
      }
   }

   private static String selectedStyle() {
      InterfaceModule var0 = interfaceModule();
      return var0 == null ? "Classic" : var0.targetStyleSetting().get();
   }

   private static TargetHudHud.FaceIcon findLargestFrontFace(Identifier var0, ModelPart var1) {
      TargetHudHud.FaceIcon var2 = null;
      float var3 = 0.0F;

      for (ModelPart var5 : var1.getAllParts()) {
         for (Cube var7 : ((ModelPartMixin_t)(Object)var5).skycore$getCubes()) {
            for (Polygon var11 : var7.polygons) {
               if (var11.normal().z() <= -0.9F) {
                  float var12 = Float.POSITIVE_INFINITY;
                  float var13 = Float.POSITIVE_INFINITY;
                  float var14 = Float.NEGATIVE_INFINITY;
                  float var15 = Float.NEGATIVE_INFINITY;

                  for (Vertex var19 : var11.vertices()) {
                     var12 = Math.min(var12, var19.u());
                     var13 = Math.min(var13, var19.v());
                     var14 = Math.max(var14, var19.u());
                     var15 = Math.max(var15, var19.v());
                  }

                  float var23 = (var14 - var12) * (var15 - var13);
                  if (var23 > var3) {
                     var3 = var23;
                     var2 = new TargetHudHud.FaceIcon(var0, var12, var13, var14, var15);
                  }
               }
            }
         }
      }

      return var2;
   }

   private static void drawEquipmentItem(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4, float var5) {
      if (var5 >= 0.999F) {
         drawEquipmentItem(var0, var1, var2, var3, var4);
      } else if (var5 > 0.004F) {
         RecoveredPhClass.withAlpha(var5, () -> drawEquipmentItem(var0, var1, var2, var3, var4));
      }
   }

   private static String displayName(LivingEntity var0) {
      if (MediaHiderModule.INSTANCE.isEnabled() && var0 instanceof Player var1) {
         return MediaHiderModule.alias(var1.getGameProfile().name());
      } else {
         return StreamerModeModule.INSTANCE.isEnabled() && var0 == Minecraft.getInstance().player
            ? StreamerModeModule.getCustomName()
            : StreamerModeModule.getCustomName(var0.getName().getString());
      }
   }

   private static void drawHealthGradient(float var0, float var1, float var2, float var3, int var4, int var5) {
      float var6 = Math.max(0.0F, Math.min(var2, var3) * 0.4F - 1.0F);
      RecoveredMfClass.skycoreTagGradient(var0, var1, var2, var3, var6, var4, var5);
   }

   private void renderRingStyle(LivingEntity var1, float var2, long var3) {
      var2 *= 1.344F;
      ThemeManager var5 = SkycoreClient.themes();
      float var6 = 110.0F * var2;
      float var7 = 31.5F * var2;
      this.draggable.setBounds(var6, var7);
      float var8 = this.draggable.x();
      float var9 = this.draggable.y();
      int var10 = withAlpha(var5.accent(), this.alpha);
      drawBlock(var8, var9, var6, var7, 7.0F * var2, var2, this.alpha);
      this.drawHead(var1, var8 + 5.0F * var2, var9 + 5.0F * var2, 21.5F * var2, this.alpha, 0.255F);
      float var11 = var8 + 30.0F * var2;
      float var12 = Math.max(0.0F, var8 + 81.0F * var2 - var11);
      RecoveredMfClass.pushScissor(var11, var9 + 3.0F * var2, var12, 13.0F * var2);

      try {
         drawFadingName(var11, var9 + 6.5F * var2, 8.01F * var2, displayName(var1), var12, 7.0F * var2, withAlpha(-1, 0.95F * this.alpha));
      } finally {
         RecoveredMfClass.popScissor();
      }

      this.drawItemRow(var1, var11, var9 + 16.5F * var2, 9.0F * var2, 9.0F * var2);
      float var13 = 21.0F * var2;
      float var14 = var8 + 84.5F * var2;
      float var15 = var9 + 5.25F * var2;
      float var16 = Math.max(1.0F, (0.95F + 0.18F * this.hitFlash) * var2);
      float var17 = Math.max(1.0F, var1.getMaxHealth());
      float var18 = clamp(this.displayedHealth / var17, 0.0F, 1.0F);
      float var19 = clamp(this.ghostHealth / var17, 0.0F, 1.0F);
      RecoveredMfClass.ring(var14, var15, var13).thickness(var16).color(withAlpha(var5.accent(), 0.25F * this.alpha)).progress(1.0F).draw();
      if (this.hitFlash > 0.01F) {
         RecoveredMfClass.ring(var14 - 0.75F * var2, var15 - 0.75F * var2, var13 + 1.5F * var2)
            .thickness(Math.max(1.0F, 0.9F * var2))
            .color(withAlpha(var5.accent(), 0.22F * this.hitFlash * this.alpha))
            .progress(var18)
            .draw();
      }

      if (var19 > var18 + 0.001F) {
         RecoveredMfClass.ring(var14, var15, var13).thickness(var16).color(withAlpha(var5.accent(), 0.38F * this.alpha)).progress(var19).draw();
      }

      if (var18 > 0.001F) {
         RecoveredMfClass.ring(var14, var15, var13).thickness(var16).color(var10).progress(var18).draw();
      }

      float var20 = clamp(this.displayedAbsorption / var17, 0.0F, 1.0F);
      if (this.displayedAbsorption > 0.01F && var20 > 0.001F) {
         RecoveredMfClass.ring(var14, var15, var13).thickness(var16).color(withAlpha(-14521, this.alpha)).progress(var20).draw();
      }

      String var21 = Integer.toString(this.healthValue);
      String var22 = Integer.toString(this.previousHealthValue);
      float var23 = 7.0F * var2;
      float var24 = RecoveredLmClass.slotWidth(var22, var21, var23, RecoveredMzClass.sfRoundedSemibold(), this.healthTransitionAt, var3, 220L, false);
      float var25 = var14 + var13 * 0.5F - var24 * 0.5F;
      float var26 = var15 + (var13 - RecoveredMzClass.sfRoundedSemibold().textHeight(var23)) * 0.5F;
      int var27 = mixColor(withAlpha(-1, this.alpha), var10, 0.32F * this.hitFlash);
      RecoveredLmClass.renderLeft(
         var25, var26, var23, var22, var21, this.healthTransitionAt, var3, 220L, var27, 1.0F, RecoveredMzClass.sfRoundedSemibold(), var23 * 0.85F, false
      );
   }

   private static void drawEquipmentItem(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4) {
      Minecraft var5 = Minecraft.getInstance();
      Matrix3x2fStack var6 = var0.pose();
      float var7 = var5.getWindow().getGuiScale();
      float var8 = var4 / 16.0F;
      float var9 = Math.round(var2 * var7) / var7;
      float var10 = var3 * var7;
      float var11 = Math.round(var10) / var7;
      var6.pushMatrix();

      try {
         var6.translate(var9, var11);
         var6.scale(var8);
         var0.item(var1, 0, 0);
      } finally {
         var6.popMatrix();
      }
   }

   private static int mixColor(int var0, int var1, float var2) {
      var2 = clamp(var2, 0.0F, 1.0F);
      int var3 = var0 >>> 24 & 0xFF;
      int var4 = Math.round((var0 >>> 16 & 0xFF) + ((var1 >>> 16 & 0xFF) - (var0 >>> 16 & 0xFF)) * var2);
      int var5 = Math.round((var0 >>> 8 & 0xFF) + ((var1 >>> 8 & 0xFF) - (var0 >>> 8 & 0xFF)) * var2);
      int var6 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   private static float moveTowards(float var0, float var1, float var2) {
      return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
   }

   private void drawItemRow(LivingEntity var1, float var2, float var3, float var4, float var5) {
      GuiGraphicsExtractor var6 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var6 != null) {
         ItemStack[] var7 = new ItemStack[]{
            var1.getMainHandItem(),
            var1.getOffhandItem(),
            var1.getItemBySlot(EquipmentSlot.FEET),
            var1.getItemBySlot(EquipmentSlot.LEGS),
            var1.getItemBySlot(EquipmentSlot.CHEST),
            var1.getItemBySlot(EquipmentSlot.HEAD)
         };
         RecoveredMfClass.flush();
         float var8 = var2;

         for (ItemStack var12 : var7) {
            if (!var12.isEmpty()) {
               drawEquipmentItem(var6, var12, var8, var3, var4, this.alpha);
               var8 += var5;
            }
         }
      }
   }

   private void drawHead(LivingEntity var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = var4 * var6;
      int var8 = mixColor(-1, -51401, this.headDamageProgress * 0.6F);
      if (var1 instanceof AbstractClientPlayer var9) {
         Identifier var10 = var9.getSkin().body().texturePath();
         int var11 = withAlpha(var8, var5);
         RecoveredMfClass.texture(var2, var3, var4, var4, var10).managed().uv(0.125F, 0.125F, 0.25F, 0.25F).radius(var7).color(var11).draw();
         RecoveredMfClass.texture(var2, var3, var4, var4, var10).managed().uv(0.625F, 0.125F, 0.75F, 0.25F).radius(var7).color(var11).draw();
      } else {
         TargetHudHud.FaceIcon var15 = resolveFaceIcon(var1);
         if (var15 != null) {
            RecoveredMfClass.texture(var2, var3, var4, var4, var15.texture())
               .managed()
               .uv(var15.u0(), var15.v0(), var15.u1(), var15.v1())
               .radius(var7)
               .color(withAlpha(var8, var5))
               .draw();
         } else {
            RecoveredMfClass.rect(var2, var3, var4, var4).color(withAlpha(SkycoreClient.themes().accent(), var5)).radius(var7).hudGlow(false).draw();
         }
      }
   }

   public static float smoothHealth(float var0, float var1, float var2) {
      float var3 = var1 - var0;
      float var4 = clamp(4.0F + Math.abs(var3) * 2.35F, 4.0F, 30.0F);
      float var5 = var0 + var3 * (1.0F - (float)Math.exp(-var4 * var2));
      return Math.abs(var1 - var5) < 0.01F ? var1 : var5;
   }

   private void updateDamageFeedback(LivingEntity var1, long var2, float var4) {
      if (this.displayedHealth >= this.ghostHealth) {
         this.ghostHealth = this.displayedHealth;
      } else {
         this.ghostHealth = this.ghostHealth + (this.displayedHealth - this.ghostHealth) * (1.0F - (float)Math.exp(-2.2F * var4));
      }

      float var5 = var1.hurtTime > 0 ? Math.min(0.5F, (float)var1.hurtTime / Math.max(1, var1.hurtDuration)) : 0.0F;
      this.hitFlash = Math.max(var5 * 2.0F, this.hitFlash - var4 * 3.0F);
      int var6 = var1.hurtTime;
      int var7 = var6 > this.lastHeadHurtTime ? 1 : 0;
      this.lastHeadHurtTime = var6;
      float var8 = (float)(var2 - this.lastHeadDamageAt) / 1.0E9F;
      if (var7 != 0 || var6 >= 8) {
         this.lastHeadDamageAt = var2;
         this.headDamageProgress = lerp(this.headDamageProgress, 1.0F, var4 / 0.06F);
      } else if (var8 < 0.22F) {
         this.headDamageProgress = Math.max(this.headDamageProgress, 1.0F - var8 / 0.22F);
      } else {
         this.headDamageProgress = lerp(this.headDamageProgress, 0.0F, var4 / 0.14F);
      }
   }

   private static InterfaceModule interfaceModule() {
      return SkycoreClient.modules() == null ? null : SkycoreClient.modules().get(InterfaceModule.class).orElse(null);
   }

   public record FaceIcon(Identifier texture, float u0, float v0, float u1, float v1) {
      public FaceIcon {
      }
   }
}
