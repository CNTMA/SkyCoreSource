package ru.skycore.module.render;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class ArrowsModule extends Module {
   private final ModeSetSetting targets = this.add(new ModeSetSetting("Targets", List.of("Players", "Friends", "Naked", "Items"), Set.of("Players", "Friends")));
   private final BooleanSetting onlyIfNotVisible;
   private final NumberSetting radius;
   private final Map<Entity, ArrowsModule.ArrowState> arrowStates;
   private static final int FRIEND_COLOR = -11141291;
   public static final ArrowsModule INSTANCE = new ArrowsModule();
   private long lastFrameNanos;
   private final ColorSetting customColor;
   public static final Identifier ARROW_TEXTURE = Identifier.parse("skycore:textures/nametag/arrow.png");
   private static final float ARROW_SIZE = 18.0F;
   private static final float FADE_IN_SPEED = 7.0F;
   private Object lastLevel;
   private static final float FADE_OUT_SPEED = 5.0F;
   private static final float FOLLOW_SPEED = 8.0F;
   private final ModeSetting colorMode = this.add(new ModeSetting("Color", "Sync", "Sync", "Custom"));

   private boolean isValidTarget(Minecraft var1, Entity var2) {
      if (var2 != null && var2 != var1.player && !var2.isRemoved() && var2.isAlive()) {
         boolean var3;
         if (var2 instanceof Player var4) {
            boolean var5 = RecoveredUeClass.INSTANCE.isFriend(var4.getGameProfile().name());
            int var6 = var4.getArmorValue() == 0 ? 1 : 0;
            if (var5) {
               var3 = this.targets.isSelected("Friends");
            } else if (var6 != 0) {
               var3 = this.targets.isSelected("Naked");
            } else {
               var3 = this.targets.isSelected("Players");
            }
         } else {
            if (!(var2 instanceof ItemEntity)) {
               return false;
            }

            var3 = this.targets.isSelected("Items");
         }

         return !var3 ? false : !this.onlyIfNotVisible.get() || !this.isEntityVisible(var1, var2);
      } else {
         return false;
      }
   }

   private boolean isEntityVisible(Minecraft var1, Entity var2) {
      Vec3 var3 = var1.player.getEyePosition();
      Vec3 var4 = var2.position().add(0.0, var2.getBbHeight() * 0.5, 0.0);
      BlockHitResult var5 = var1.level.clip(new ClipContext(var3, var4, Block.COLLIDER, Fluid.NONE, var1.player));
      return var5.getType() == Type.MISS;
   }

   public ArrowsModule() {
      super("Arrows", "Draws directional arrows for selected targets", Category.RENDER);
      this.customColor = this.add(new ColorSetting("Custom Color", -1, false));
      this.onlyIfNotVisible = this.add(new BooleanSetting("Only If Not Visible", false));
      this.radius = this.add(new NumberSetting("Radius", 40.0, 30.0, 80.0, 5.0));
      this.arrowStates = new IdentityHashMap<>();
      this.customColor.visibleWhen(() -> this.colorMode.is("Custom"));
   }

   @Override
   public void onDisable() {
      this.arrowStates.clear();
      this.lastFrameNanos = 0L;
      this.lastLevel = null;
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      if (this.isEnabled()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null && var3.level != null && var3.getWindow() != null && var3.gameRenderer != null) {
            GuiGraphicsExtractor var4 = new GuiGraphicsExtractor(
               var3,
               var1,
               (int)Math.round(var3.mouseHandler.getScaledXPos(var3.getWindow())),
               (int)Math.round(var3.mouseHandler.getScaledYPos(var3.getWindow()))
            );
            long var5 = System.nanoTime();
            float var7 = this.lastFrameNanos == 0L ? 0.016666668F : Math.min(0.1F, (float)(var5 - this.lastFrameNanos) / 1.0E9F);
            this.lastFrameNanos = var5;
            float var8 = 1.0F - (float)Math.exp(-8.0F * var7);
            if (this.lastLevel != var3.level) {
               this.arrowStates.clear();
               this.lastLevel = var3.level;
            }

            RecoveredMhClass.enter2D(var4, var2);
            RecoveredMfClass.beginFrame();

            try {
               Vec3 var9 = var3.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.pos;
               double var10 = Math.toRadians(var3.player.getYRot());
               double var12 = Math.cos(var10);
               double var14 = Math.sin(var10);
               float var16 = var3.getWindow().getGuiScaledWidth() * 0.5F;
               float var17 = var3.getWindow().getGuiScaledHeight() * 0.5F;
               float var18 = this.radius.get().floatValue();
               int var19 = this.colorMode.is("Custom") ? this.customColor.get() : SkycoreClient.themes().accent();
               Set var20 = Collections.newSetFromMap(new IdentityHashMap());

               for (Entity var22 : var3.level.entitiesForRendering()) {
                  boolean var23 = this.isValidTarget(var3, var22);
                  ArrowsModule.ArrowState var24 = this.arrowStates.get(var22);
                  if (var23 || var24 != null) {
                     if (var24 == null) {
                        var24 = new ArrowsModule.ArrowState();
                        this.arrowStates.put(var22, var24);
                     }

                     var24.visible = var23;
                     var20.add(var22);
                  }
               }

               for (Entry var53 : this.arrowStates.entrySet()) {
                  Entity var54 = (Entity)var53.getKey();
                  ArrowsModule.ArrowState var55 = (ArrowsModule.ArrowState)var53.getValue();
                  if (!var20.contains(var54)) {
                     var55.visible = false;
                  }

                  double var25 = var54 instanceof ItemEntity ? Math.max(var18 - 20.0F, 0.0F) : var18;
                  Vec3 var27 = var54.position();
                  double var28 = var27.x - var9.x;
                  double var30 = var27.z - var9.z;
                  double var32 = var28 * 0.01;
                  double var34 = var30 * 0.01;
                  double var36 = -(var34 * var12 - var32 * var14);
                  double var38 = -(var32 * var12 + var34 * var14);
                  if (Math.sqrt(var38 * var38 + var36 * var36) >= var25) {
                     var55.visible = false;
                  }

                  float var40 = var55.visible ? 7.0F : 5.0F;
                  float var41 = 1.0F - (float)Math.exp(-var40 * var7);
                  var55.alpha = var55.alpha + ((var55.visible ? 1.0F : 0.0F) - var55.alpha) * var41;
                  if (var55.visible || !(var55.alpha <= 0.01F)) {
                     float var42 = (float)Math.atan2(var36, var38);
                     float var43 = var55.hasAngle ? var55.angle : var42;
                     float var44 = (float)Math.atan2(Math.sin(var42 - var43), Math.cos(var42 - var43));
                     var43 += var44 * var8;
                     var55.angle = var43;
                     var55.hasAngle = true;
                     float var45 = var16 + (float)(var25 * Math.cos(var43));
                     float var46 = var17 + (float)(var25 * Math.sin(var43));
                     var4.pose().pushMatrix();
                     var4.pose().translate(var45, var46);
                     var4.pose().rotate(var43);
                     int var47 = var54 instanceof Player var48 && RecoveredUeClass.INSTANCE.isFriend(var48.getGameProfile().name()) ? -11141291 : var19;
                     var47 = RecoveredPmClass.multiplyAlpha(var47, var55.alpha);
                     RecoveredMfClass.texture(-9.0F, -9.0F, 18.0F, 18.0F, ARROW_TEXTURE).color(var47).draw();
                     RecoveredMfClass.flush();
                     var4.pose().popMatrix();
                  }
               }

               this.arrowStates.entrySet().removeIf(var0 -> !var0.getValue().visible && var0.getValue().alpha <= 0.01F);
               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         }
      }
   }

   public static final class ArrowState {
      private boolean hasAngle;
      private float angle;
      private boolean visible;
      private float alpha;

      private ArrowState() {
      }
   }
}
