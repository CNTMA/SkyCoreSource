package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.ui.DraggableElement;

public final class StaffListHud {
   private float visibility;
   private final DraggableElement draggable = new DraggableElement("staff_list", 0.0065F, 0.27F);
   private static final float HEADER = 29.0F;
   private static final float RADIUS = 12.0F;
   private float visualWidth;
   public static final long aab = -8939496660752707575L;
   private long lastFrameAt = System.nanoTime();
   private static final float PAD = 7.0F;
   private float visualHeight;

   public StaffListHud() {
   }

   private static int alpha(int var0, float var1) {
      return var0 & 16777215 | Math.round((var0 >>> 24) * Math.clamp(var1, 0.0F, 1.0F)) << 24;
   }

   public void render(float var1, float var2, boolean var3) {
      long var4 = System.nanoTime();
      float var6 = Math.clamp((float)(var4 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
      this.lastFrameAt = var4;
      Minecraft var7 = Minecraft.getInstance();
      ArrayList var8 = new ArrayList();
      if (var7.getConnection() != null) {
         for (PlayerInfo var10 : var7.getConnection().getOnlinePlayers()) {
            String var11 = var10.getProfile().name();
            if (SkycoreClient.staff().contains(var11)) {
               var8.add(var11);
            }
         }
      }

      var8.sort(Comparator.naturalOrder());
      float var24 = !var3 && var8.isEmpty() ? 0.0F : 1.0F;
      float var25 = 1.0F - (float)Math.exp(-var6 * 14.0F);
      this.visibility = this.visibility + (var24 - this.visibility) * var25;
      if (this.visibility < 0.002F && var24 == 0.0F) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         float var26 = 130.0F * var1;

         for (Object recoveredElement51 : var8) {
            String var13 = (String)recoveredElement51;
            var26 = Math.max(var26, (24.0F + RecoveredMzClass.hudRegular().getWidth(var13, 10.0F * var1) / var1 + 30.0F) * var1);
         }

         float var27 = var8.isEmpty() ? 0.0F : (25.0F + (var8.size() - 1) * 17.0F) * var1;
         this.visualWidth = this.visualWidth <= 0.0F ? var26 : this.visualWidth + (var26 - this.visualWidth) * var25;
         float var28 = 29.0F * var1 + var27;
         this.visualHeight = this.visualHeight <= 0.0F ? var28 : this.visualHeight + (var28 - this.visualHeight) * var25;
         this.draggable.setBounds(this.visualWidth, this.visualHeight);
         float var14 = this.draggable.x();
         float var15 = this.draggable.y();
         int var16 = HudPanelStyle.transparent() ? HudPanelStyle.background(this.visibility) : HudPanelStyle.solidBackground(this.visibility);
         RecoveredMfClass.rect(var14, var15, this.visualWidth, this.visualHeight)
            .color(var16)
            .radius(12.0F * var1)
            .hudGlow(false)
            .blur(HudPanelStyle.transparent() ? HudPanelStyle.blurRadius(var1) : 0.0F, this.visibility)
            .draw();
         HudPanelStyle.drawListContrast(var14, var15, this.visualWidth, 29.0F * var1, this.visualHeight, 12.0F * var1, var1, this.visibility);
         RecoveredMfClass.rect(var14, var15, this.visualWidth, this.visualHeight)
            .color(0)
            .radius(12.0F * var1)
            .border(Math.max(0.5F, 0.6F * var1), alpha(-1, 0.05F * this.visibility))
            .hudGlow(false)
            .draw();
         RecoveredMfClass.text(var14 + 10.0F * var1, var15 + 9.5F * var1, 10.0F * var1, "StaffList")
            .font(RecoveredMzClass.hudRegular())
            .color(alpha(-1, this.visibility))
            .draw();
         RecoveredMfClass.text(var14 + this.visualWidth - 20.0F * var1, var15 + 8.5F * var1, 12.0F * var1, "S")
            .font(RecoveredMzClass.hudRegular())
            .color(alpha(SkycoreClient.themes().accent(), this.visibility))
            .draw();
         RecoveredMfClass.pushScissor(var14, var15 + 29.0F * var1, this.visualWidth, Math.max(0.0F, this.visualHeight - 29.0F * var1));

         try {
            for (int var17 = 0; var17 < var8.size(); var17++) {
               float var18 = var15 + (36.0F + var17 * 17.0F) * var1;
               RecoveredMfClass.text(var14 + 8.0F * var1, var18, 10.0F * var1, (String)var8.get(var17))
                  .font(RecoveredMzClass.hudRegular())
                  .color(alpha(-1, this.visibility))
                  .draw();
               String var19 = "Online";
               float var20 = RecoveredMzClass.hudRegular().getWidth(var19, 10.0F * var1);
               RecoveredMfClass.text(var14 + this.visualWidth - 7.0F * var1 - var20, var18, 10.0F * var1, var19)
                  .font(RecoveredMzClass.hudRegular())
                  .color(alpha(-1, 0.6F * this.visibility))
                  .draw();
            }
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   public DraggableElement draggable() {
      return this.draggable;
   }
}
