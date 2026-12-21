package ru.skycore.module.render;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix3x2fStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.mixin.AbstractArrowMixin_a;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredJrClass;
import ru.skycore.recovered.RecoveredMdClass;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredNeClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredQnClass;
import ru.skycore.setting.ModeSetSetting;

public final class PredictionModule extends Module {
   private static final float TAG_HEIGHT = 25.0F;
   private final Map<Integer, PredictionModule.SmoothLanding> smoothLandings;
   private final ModeSetSetting projectiles = this.add(
      new ModeSetSetting("Снаряды", List.of("Эндер Пёрл", "Стрела", "Трезубец"), Set.of("Эндер Пёрл", "Стрела", "Трезубец"))
   );
   private static final float PADDING_X = 3.9F;
   private final RecoveredMdClass itemCache = new RecoveredMdClass();
   private static final float SCALE = 0.9F;
   public static final PredictionModule INSTANCE = new PredictionModule();
   private static final int MAX_SIM_TICKS = 300;
   private static final String PEARL = "Эндер Пёрл";
   private static final DecimalFormat TIME_FORMAT = new DecimalFormat("0.00", new DecimalFormatSymbols(Locale.US));
   private Object lastRenderedLevel;
   private static final String TRIDENT = "Трезубец";
   private static final float TEXT_SIZE = 9.0F;
   private static final float LETTER_SPACING_EM = 0.01F;
   private static final float ITEM_SIZE = 12.0F;
   private static final int TAG_BACKGROUND = 1342177280;
   private static final String ARROW = "Стрела";
   private static final float GAP = 3.0F;
   private double lastSimulationSeconds;

   private static boolean containsItem(Item var0, Item... var1) {
      for (Item var5 : var1) {
         if (var0 == var5) {
            return true;
         }
      }

      return false;
   }

   private Vec3 simulate(Minecraft var1, Entity var2) {
      Vec3 var3 = var2.position();
      Vec3 var4 = var2.getDeltaMovement();
      double var5 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);

      for (int var7 = 0; var7 < 300; var7++) {
         Vec3 var8 = var3.add(var4);
         BlockHitResult var9 = var1.level.clip(new ClipContext(var3, var8, Block.COLLIDER, Fluid.NONE, var2));
         if (var9.getType() == Type.BLOCK) {
            double var10 = var3.distanceTo(var8);
            double var12 = var10 > 1.0E-6 ? Math.max(0.0, Math.min(1.0, var3.distanceTo(var9.getLocation()) / var10)) : 0.0;
            this.lastSimulationSeconds = Math.max(0.0, (var7 + var12 - var5) / 20.0);
            return var9.getLocation();
         }

         if (var8.y <= var1.level.getMinY() - 2) {
            this.lastSimulationSeconds = Math.max(0.0, (var7 + 1.0 - var5) / 20.0);
            return var8;
         }

         var4 = this.updatePearlMotion(var1, var2, var4, var8);
         var3 = var8;
      }

      this.lastSimulationSeconds = Double.NaN;
      return var3;
   }

   private void drawItem(GuiGraphicsExtractor var1, ItemStack var2, float var3, float var4, float var5) {
      Minecraft var6 = Minecraft.getInstance();
      RecoveredMfClass.flush();
      Matrix3x2fStack var7 = var1.pose();
      float var8 = var6.getWindow().getGuiScale();
      float var9 = var5 / 16.0F;
      float var10 = Math.round(var3 * var8) / var8;
      float var11 = Math.round(var4 * var8) / var8;
      var7.pushMatrix();
      var7.translate(var10, var11);
      var7.scale(var9);
      this.itemCache.draw(var1, var2, true);
      var7.popMatrix();
   }

   private void renderLine(Minecraft var1, Entity var2, int var3) {
      float var4 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
      Vec3 var5 = RecoveredQnClass.interpolatedPosition(var2, var4);
      Vec3 var6 = var2.getDeltaMovement();

      for (int var7 = 0; var7 < 300; var7++) {
         Vec3 var8 = var5;
         Vec3 var9 = var5.add(var6);
         var6 = this.updatePearlMotion(var1, var2, var6, var8);
         if (this.shouldEntityHit(var1, var2, var9, var8) || var9.y <= var1.level.getMinY() - 2) {
            break;
         }

         RecoveredQlClass.addPredictionLine(var8, var9, var3);
         var5 = var9;
      }
   }

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null && var1.gameRenderer != null) {
            RecoveredJrClass.INSTANCE.update(var1);
            int var2 = SkycoreClient.themes().accent();
            RecoveredQlClass.beginFrame();
            if (this.projectiles.isSelected("Эндер Пёрл")) {
               for (RecoveredJrClass.Forecast var4 : RecoveredJrClass.INSTANCE.forecasts()) {
                  int var5 = 0;

                  for (RecoveredJrClass.Segment var7 : var4.segments()) {
                     if (!var7.uncertain() || (var5++ & 1) == 0) {
                        RecoveredQlClass.addPredictionLine(var7.from(), var7.to(), var2);
                     }
                  }
               }
            }

            for (Entity var12 : var1.level.entitiesForRendering()) {
               if (!(var12 instanceof ThrownEnderpearl)
                  && this.validEntity(var12)
                  && !(var12 instanceof AbstractArrow var13 && ((AbstractArrowMixin_a)var13).skycore$isInGround())) {
                  this.renderLine(var1, var12, var2);
               }
            }

            RecoveredQlClass.endFrame();
         }
      }
   }

   private static Item itemOf(Entity var0) {
      if (var0 instanceof ThrownEnderpearl) {
         return Items.ENDER_PEARL;
      } else {
         return var0 instanceof Arrow ? Items.ARROW : Items.TRIDENT;
      }
   }

   private ItemStack heldItem(Minecraft var1, Item... var2) {
      ItemStack var3 = var1.player.getMainHandItem();
      if (!var3.isEmpty() && containsItem(var3.getItem(), var2)) {
         return var3;
      }

      ItemStack var4 = var1.player.getOffhandItem();
      return !var4.isEmpty() && containsItem(var4.getItem(), var2) ? var4 : ItemStack.EMPTY;
   }

   private Vec3 simulateHeldProjectile(Minecraft var1, double var2, double var4, double var6) {
      Vec3 var8 = var1.player.getEyePosition().add(0.0, -0.1, 0.0);
      Vec3 var9 = var1.player.getKnownMovement();
      Vec3 var10 = var1.player.getLookAngle().normalize().scale(var2).add(var9.x, var1.player.onGround() ? 0.0 : var9.y, var9.z);
      Vec3 var11 = var8;
      int var12 = 0;

      for (int var13 = 0; var13 <= 300; var13++) {
         var12++;
         Vec3 var14 = var8;
         Vec3 var15 = var8.add(var10);
         BlockHitResult var16 = var1.level.clip(new ClipContext(var14, var15, Block.COLLIDER, Fluid.NONE, var1.player));
         if (var16.getType() == Type.BLOCK) {
            this.lastSimulationSeconds = var12 / 20.0;
            return var16.getLocation();
         }

         var8 = var15;
         var11 = var8;
         boolean var17 = var1.level.getBlockState(BlockPos.containing(var8)).is(Blocks.WATER);
         var10 = var10.scale(var17 ? var6 : 0.99).add(0.0, -var4, 0.0);
         if (var8.y <= 0.0) {
            break;
         }
      }

      this.lastSimulationSeconds = var12 / 20.0;
      return var11;
   }

   private Vec3 updatePearlMotion(Minecraft var1, Entity var2, Vec3 var3, Vec3 var4) {
      int var6 = !var2.isInWater() && !var1.level.getBlockState(BlockPos.containing(var4)).is(Blocks.WATER) ? 0 : 1;
      Vec3 var5;
      if (var6 != 0 && !(var2 instanceof ThrownTrident)) {
         float var7 = var2 instanceof ThrownEnderpearl ? 0.8F : 0.6F;
         var5 = var3.scale(var7);
      } else {
         var5 = var3.scale(0.99);
      }

      if (!var2.isNoGravity()) {
         var5 = var5.add(0.0, var2 instanceof ThrownEnderpearl ? -0.03 : -0.05, 0.0);
      }

      return var5;
   }

   private boolean shouldEntityHit(Minecraft var1, Entity var2, Vec3 var3, Vec3 var4) {
      BlockHitResult var5 = var1.level.clip(new ClipContext(var4, var3, Block.COLLIDER, Fluid.NONE, var2));
      return var5.getType() == Type.BLOCK;
   }

   private void drawTrackedPearlTag(
      GuiGraphicsExtractor var1,
      Minecraft var2,
      ItemStack var3,
      RecoveredJrClass.Forecast var4,
      RecoveredNeClass var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12
   ) {
      RecoveredQnClass.ScreenPoint var13 = RecoveredQnClass.projectToScreen(var2, var4.landing());
      if (var13 != null) {
         String var14 = var3.getHoverName().getString();
         String var15 = var4.uncertain() ? "" : TIME_FORMAT.format(var4.remainingTicks() * 0.05F) + " сек.";
         float var16 = var5.shape(var14).maxWidth(var6, var7);
         int var17 = !var15.isEmpty() ? 1 : 0;
         float var18 = var17 != 0 ? var5.shape(var15).maxWidth(var6, var7) : 0.0F;
         float var19 = var11 + var9 + var10 + var16 + (var17 != 0 ? var10 + var18 : 0.0F) + var11;
         float var20 = var13.x() - var19 * 0.5F;
         float var21 = var13.y() - var12;
         float var22 = var21 + var12 * 0.5F;
         float var23 = var22 - var8 * 0.5F;
         RecoveredMfClass.rect(var20, var21, var19, var12).color(1342177280).draw();
         float var24 = var20 + var11;
         this.drawItem(var1, var3, var24, var22 - var9 * 0.5F, var9);
         var24 += var9 + var10;
         RecoveredMfClass.text(var24, var23, var6, var14).font(var5).weight(500).letterSpacing(var7).color(SkycoreClient.themes().textPrimary()).draw();
         if (var17 != 0) {
            var24 += var16 + var10;
            RecoveredMfClass.text(var24, var23, var6, var15).font(var5).weight(500).letterSpacing(var7).color(SkycoreClient.themes().textSecondary()).draw();
         }
      }
   }

   private PredictionModule() {
      super("Prediction", "Предугадывает куда и за сколько времени упадёт предмет", Category.RENDER);
      this.smoothLandings = new HashMap<>();
   }

   private boolean validEntity(Entity var1) {
      if (var1 instanceof ThrownEnderpearl) {
         return this.projectiles.isSelected("Эндер Пёрл");
      } else if (var1 instanceof Arrow) {
         return this.projectiles.isSelected("Стрела");
      } else {
         return var1 instanceof ThrownTrident ? this.projectiles.isSelected("Трезубец") : false;
      }
   }

   @Override
   public void onDisable() {
      this.itemCache.clear();
      RecoveredJrClass.INSTANCE.clear();
      this.smoothLandings.clear();
      this.lastRenderedLevel = null;
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      if (this.isEnabled()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null && var3.player != null && var3.getWindow() != null) {
            GuiGraphicsExtractor var4 = new GuiGraphicsExtractor(
               var3,
               var1,
               (int)Math.round(var3.mouseHandler.getScaledXPos(var3.getWindow())),
               (int)Math.round(var3.mouseHandler.getScaledYPos(var3.getWindow()))
            );
            if (this.lastRenderedLevel != var3.level) {
               this.smoothLandings.clear();
               this.lastRenderedLevel = var3.level;
            }

            this.smoothLandings.entrySet().removeIf(var0 -> System.nanoTime() - var0.getValue().updated > 2000000000L);
            RecoveredMhClass.enter2D(var4, var2);
            RecoveredMfClass.beginFrame();

            try {
               RecoveredNeClass var5 = RecoveredMzClass.expensiveMedium();
               float var6 = 0.9F / var3.getWindow().getGuiScale();
               float var7 = 9.0F * var6 + 2.0F;
               float var8 = var7 * 0.01F;
               float var9 = var5.textHeight(var7);
               float var10 = 12.0F * var6;
               float var11 = 3.0F * var6;
               float var12 = 3.9F * var6;
               float var13 = 25.0F * var6;
               RecoveredJrClass.INSTANCE.update(var3);
               if (this.projectiles.isSelected("Эндер Пёрл")) {
                  ItemStack var14 = new ItemStack(Items.ENDER_PEARL);

                  for (RecoveredJrClass.Forecast var16 : RecoveredJrClass.INSTANCE.forecasts()) {
                     this.drawTrackedPearlTag(var4, var3, var14, var16, var5, var7, var8, var9, var10, var11, var12, var13);
                  }
               }

               for (Entity var38 : var3.level.entitiesForRendering()) {
                  if (!(var38 instanceof ThrownEnderpearl)
                     && this.validEntity(var38)
                     && !(var38 instanceof AbstractArrow var42 && ((AbstractArrowMixin_a)var42).skycore$isInGround())) {
                     Vec3 var43 = this.simulate(var3, var38);
                     double var17 = this.lastSimulationSeconds;
                     RecoveredQnClass.ScreenPoint var19 = RecoveredQnClass.projectToScreen(var3, this.smoothLanding(var38.getId(), var43));
                     if (var19 != null) {
                        ItemStack var20 = new ItemStack(itemOf(var38));
                        String var21 = var20.getHoverName().getString();
                        String var22 = formatFlightTime(var17) + " сек.";
                        float var23 = var5.shape(var21).maxWidth(var7, var8);
                        float var24 = var5.shape(var22).maxWidth(var7, var8);
                        float var25 = var12 + var10 + var11 + var23 + var11 + var24 + var12;
                        float var26 = var19.x() - var25 * 0.5F;
                        float var27 = var19.y() - var13;
                        float var28 = var27 + var13 * 0.5F;
                        float var29 = var28 - var9 * 0.5F;
                        RecoveredMfClass.rect(var26, var27, var25, var13).color(1342177280).draw();
                        float var30 = var26 + var12;
                        this.drawItem(var4, var20, var30, var28 - var10 * 0.5F, var10);
                        var30 += var10 + var11;
                        RecoveredMfClass.text(var30, var29, var7, var21)
                           .font(var5)
                           .weight(500)
                           .letterSpacing(var8)
                           .color(SkycoreClient.themes().textPrimary())
                           .draw();
                        var30 += var23 + var11;
                        RecoveredMfClass.text(var30, var29, var7, var22)
                           .font(var5)
                           .weight(500)
                           .letterSpacing(var8)
                           .color(SkycoreClient.themes().textSecondary())
                           .draw();
                     }
                  }
               }

               if (this.projectiles.isSelected("Эндер Пёрл")) {
                  ItemStack var35 = this.heldItem(var3, Items.ENDER_PEARL);
                  if (!var35.isEmpty()) {
                     Vec3 var39 = this.simulateHeldProjectile(var3, 1.5, 0.03, 0.8);
                     this.drawPreviewTag(var4, var3, var35, var39, this.lastSimulationSeconds, var5, var7, var8, var9, var10, var11, var12, var13);
                  }
               }

               if (this.projectiles.isSelected("Трезубец")) {
                  ItemStack var36 = this.heldItem(var3, Items.TRIDENT);
                  if (!var36.isEmpty()) {
                     Vec3 var40 = this.simulateHeldProjectile(var3, 2.5, 0.05, 0.99);
                     this.drawPreviewTag(var4, var3, var36, var40, this.lastSimulationSeconds, var5, var7, var8, var9, var10, var11, var12, var13);
                  }
               }

               if (this.projectiles.isSelected("Стрела")) {
                  ItemStack var37 = this.heldItem(var3, Items.BOW, Items.CROSSBOW);
                  if (!var37.isEmpty()) {
                     double var41 = var37.getItem() == Items.CROSSBOW ? 3.15 : 3.0;
                     Vec3 var44 = this.simulateHeldProjectile(var3, var41, 0.05, 0.6);
                     this.drawPreviewTag(
                        var4, var3, new ItemStack(Items.ARROW), var44, this.lastSimulationSeconds, var5, var7, var8, var9, var10, var11, var12, var13
                     );
                  }
               }

               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         }
      }
   }

   private void drawPreviewTag(
      GuiGraphicsExtractor var1,
      Minecraft var2,
      ItemStack var3,
      Vec3 var4,
      double var5,
      RecoveredNeClass var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14
   ) {
      RecoveredQnClass.ScreenPoint var15 = RecoveredQnClass.projectToScreen(var2, this.smoothLanding(-var3.getItem().hashCode() - 1, var4));
      if (var15 != null) {
         String var16 = var3.getHoverName().getString();
         String var17 = formatFlightTime(var5) + " сек.";
         float var18 = var7.shape(var16).maxWidth(var8, var9);
         float var19 = var7.shape(var17).maxWidth(var8, var9);
         float var20 = var13 + var11 + var12 + var18 + var12 + var19 + var13;
         float var21 = var15.x() - var20 * 0.5F;
         float var22 = var15.y() - var14;
         float var23 = var22 + var14 * 0.5F;
         float var24 = var23 - var10 * 0.5F;
         RecoveredMfClass.rect(var21, var22, var20, var14).color(1342177280).draw();
         float var25 = var21 + var13;
         this.drawItem(var1, var3, var25, var23 - var11 * 0.5F, var11);
         var25 += var11 + var12;
         RecoveredMfClass.text(var25, var24, var8, var16).font(var7).weight(500).letterSpacing(var9).color(SkycoreClient.themes().textPrimary()).draw();
         var25 += var18 + var12;
         RecoveredMfClass.text(var25, var24, var8, var17).font(var7).weight(500).letterSpacing(var9).color(SkycoreClient.themes().textSecondary()).draw();
      }
   }

   private static String formatFlightTime(double var0) {
      return Double.isFinite(var0) ? TIME_FORMAT.format(Math.max(0.0, var0)) : ">15";
   }

   private boolean noMove(Entity var1) {
      return var1.yo != var1.getY() || var1.xo != var1.getX() || var1.zo != var1.getZ();
   }

   private Vec3 smoothLanding(int var1, Vec3 var2) {
      long var3 = System.nanoTime();
      PredictionModule.SmoothLanding var5 = this.smoothLandings.get(var1);
      if (var5 != null && var3 - var5.updated <= 1000000000L && !(var5.position.distanceToSqr(var2) > 144.0)) {
         double var6 = Math.max(0.0, Math.min(0.1, (var3 - var5.updated) / 1.0E9));
         double var8 = 1.0 - Math.exp(-var6 * 18.0);
         var5.position = var5.position.lerp(var2, var8);
         var5.updated = var3;
         return var5.position;
      } else {
         this.smoothLandings.put(var1, new PredictionModule.SmoothLanding(var2, var3));
         return var2;
      }
   }

   public static final class SmoothLanding {
      private long updated;
      private Vec3 position;

      private SmoothLanding(Vec3 var1, long var2) {
         this.position = var1;
         this.updated = var2;
      }
   }
}
