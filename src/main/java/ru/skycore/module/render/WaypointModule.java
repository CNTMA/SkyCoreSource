package ru.skycore.module.render;

import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.config.WaypointManager;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredNeClass;
import ru.skycore.recovered.RecoveredQnClass;
import ru.skycore.recovered.RecoveredWxClass;
import ru.skycore.recovered.RecoveredWyClass;

public final class WaypointModule extends Module {
   private static final Identifier PARTY_WAYPOINT = Identifier.fromNamespaceAndPath("skycore", "textures/hud/party-waypoint.png");

   public WaypointModule() {
      super("Waypoint", "GPS: стрелка направления", Category.RENDER);
      Module.runSilently(() -> this.setEnabled(true));
   }

   private void drawPartyLabel(float var1, float var2, String var3) {
      RecoveredNeClass var4 = RecoveredMzClass.forWeight(500);
      float var5 = var1 - var4.getWidth(var3, 11.0F) * 0.5F;
      RecoveredMfClass.text(var5, var2, 11.0F, var3).font(var4).color(-1).draw();
   }

   public void render(GuiRenderState var1, DeltaTracker var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (this.isEnabled() && var3.player != null && var3.level != null) {
         WaypointManager.Waypoint var4 = SkycoreClient.waypoints().resolveActive();
         List<RecoveredWyClass> var5 = RecoveredWxClass.getMembersForRender();
         if (var4 != null || !var5.isEmpty()) {
            GuiGraphicsExtractor var6 = new GuiGraphicsExtractor(
               var3, var1, (int)var3.mouseHandler.getScaledXPos(var3.getWindow()), (int)var3.mouseHandler.getScaledYPos(var3.getWindow())
            );
            RecoveredMhClass.enter2D(var6, var2);
            RecoveredMfClass.beginFrame();

            try {
               for (Object recoveredElement51 : var5) {
                  RecoveredWyClass var8 = (RecoveredWyClass)recoveredElement51;
                  this.drawPartyTag(var3, var8);
               }

               if (var4 != null) {
                  this.drawArrow(var3, var6, var4);
               }

               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         }
      }
   }

   private void drawPartyTag(Minecraft var1, RecoveredWyClass var2) {
      Player var3 = null;

      for (Player var5 : var1.level.players()) {
         if (var5.getGameProfile().name().equalsIgnoreCase(var2.getUsername())) {
            var3 = var5;
            break;
         }
      }

      double var24 = var3 != null ? var3.getX() : var2.getX();
      double var6 = var3 != null ? var3.getY() + var3.getBbHeight() + 0.35 : var2.getY() + 1.8;
      double var8 = var3 != null ? var3.getZ() : var2.getZ();
      Vec3 var10 = var1.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.pos;
      Vec3 var11 = new Vec3(var24, var6, var8).subtract(var10);
      double var12 = var11.length();
      if (!(var12 < 0.001)) {
         RecoveredQnClass.ScreenPoint var14 = RecoveredQnClass.projectToScreen(var1, var10.add(var11.normalize().scale(Math.min(var12, 64.0))));
         if (var14 != null) {
            RecoveredNeClass var15 = RecoveredMzClass.forWeight(500);
            String var16 = var2.getUsername();
            String var17 = Math.round(Math.hypot(var24 - var1.player.getX(), var8 - var1.player.getZ())) + "m";
            float var18 = 24.0F;
            float var19 = var14.y() - 36.0F;
            RecoveredMfClass.texture(var14.x() - var18 * 0.5F, var19 - var18 * 0.5F, var18, var18, PARTY_WAYPOINT).draw();
            float var20 = var19 + var18 * 0.5F + 3.0F;
            this.drawPartyLabel(var14.x(), var20, var17);
            this.drawPartyLabel(var14.x(), var20 + var15.textHeight(11.0F), var16);
         }
      }
   }

   private void drawArrow(Minecraft var1, GuiGraphicsExtractor var2, WaypointManager.Waypoint var3) {
      Vec3 var4 = var1.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.pos;
      double var5 = var3.x() - var4.x;
      double var7 = var3.z() - var4.z;
      double var9 = Math.toRadians(var1.player.getYRot());
      float var11 = (float)Math.atan2(-(var7 * Math.cos(var9) - var5 * Math.sin(var9)), -(var5 * Math.cos(var9) + var7 * Math.sin(var9)));
      float var12 = var1.getWindow().getGuiScaledWidth() * 0.5F;
      float var13 = var1.getWindow().getGuiScaledHeight() * 0.5F - 75.0F;
      var2.pose().pushMatrix();
      var2.pose().translate(var12, var13);
      var2.pose().rotate(var11);
      RecoveredMfClass.texture(-9.0F, -9.0F, 18.0F, 18.0F, ArrowsModule.ARROW_TEXTURE).draw();
      RecoveredMfClass.flush();
      var2.pose().popMatrix();
      String var14 = Math.round(Math.hypot(var3.x() - var1.player.getX(), var3.z() - var1.player.getZ())) + "m";
      RecoveredNeClass var15 = RecoveredMzClass.expensiveSemibold();
      RecoveredMfClass.text(var12 - var15.getWidth(var14, 7.0F) * 0.5F, var13 - 15.5F, 7.0F, var14).font(var15).color(-1).draw();
   }
}
