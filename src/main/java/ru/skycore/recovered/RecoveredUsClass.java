package ru.skycore.recovered;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RecoveredUsClass {
   private float grabOffset;
   private float scale;
   private boolean dragging;
   private float iconHover;
   private float thumbHeight;
   private float height;
   private float layoutSize;
   private float x;
   private float scrollTime;
   private float scrollFrom;
   private float icon;
   private boolean open;
   private float contentHeight;
   private float trackTop;
   private float progress;
   private float targetScroll;
   private float layoutWidth;
   private float scroll;
   private float width;
   private List<String> entries;
   private float maxScroll;
   private float trackHeight;
   private final List<RecoveredUsClass.Run> runs = new ArrayList<>();
   private float y;
   private float size;
   private final List<RecoveredUsClass.Dot> dots = new ArrayList<>();

   public void close() {
      this.open = false;
      this.dragging = false;
      this.scrollFrom = this.targetScroll = this.scroll;
      this.scrollTime = 1.0F;
   }

   public boolean scroll(double var1, double var3, double var5) {
      if (!this.open) {
         return false;
      }

      if (!this.dragging && inside(var1, var3, this.x, this.y, this.width, this.height)) {
         float var7 = Math.clamp(this.targetScroll - (float)var5 * 29.0F * this.scale, 0.0F, this.maxScroll);
         if (var7 != this.targetScroll) {
            this.scrollFrom = this.scroll;
            this.targetScroll = var7;
            this.scrollTime = 0.0F;
         }
      }

      return true;
   }

   public RecoveredUsClass() {
      this.layoutWidth = -1.0F;
      this.scrollTime = 1.0F;
   }

   public void draw(int var1, int var2, int var3, int var4, float var5, float var6) {
      this.scale = Math.clamp(var5 * 1.8F, 0.76F, 1.25F) * 0.85F;
      this.x = 10.0F * this.scale;
      this.icon = 23.0F * this.scale;
      this.y = this.x + this.icon + 5.0F * this.scale;
      int var7 = !this.open && !inside(var3, var4, this.x, this.x, this.icon, this.icon) ? 0 : 1;
      float var8 = 14.0F * this.scale;
      float var9 = (this.icon - var8) / 2.0F;
      this.iconHover = this.iconHover + ((var7 != 0 ? 1.0F : 0.0F) - this.iconHover) * (float)(-Math.expm1(-8.0F * var6));
      int var10 = Math.round(179.0F + 76.0F * this.iconHover) << 24 | 16777215;
      int var11 = Math.round(10.0F + 16.0F * this.iconHover) << 24 | 16777215;
      RecoveredMfClass.rect(this.x + var9, this.x + var9, var8, var8)
         .radius(var8 / 2.0F)
         .blur(12.0F * this.scale, 1.0F)
         .color(var11)
         .border(Math.max(0.5F, 0.6F * this.scale), 872415231)
         .hudGlow(false)
         .draw();
      float var12 = this.x + this.icon / 2.0F;
      RecoveredMfClass.rect(var12 - 0.9F * this.scale, this.x + 7.8F * this.scale, 1.8F * this.scale, 1.8F * this.scale).radius(this.scale).color(var10).draw();
      RecoveredMfClass.rect(var12 - 0.9F * this.scale, this.x + 10.8F * this.scale, 1.8F * this.scale, 4.8F * this.scale)
         .radius(this.scale)
         .color(var10)
         .draw();
      this.progress = Math.clamp(this.progress + (this.open ? var6 : -var6) / 0.24F, 0.0F, 1.0F);
      if (this.progress == 0.0F) {
         this.scroll = this.scrollFrom = this.targetScroll = 0.0F;
         this.scrollTime = 1.0F;
      } else {
         float var13 = this.progress * this.progress * (3.0F - 2.0F * this.progress);
         this.y = this.y - (1.0F - var13) * 8.0F * this.scale;
         this.width = Math.min(370.0F * this.scale, var1 - 2.0F * this.x);
         this.size = 9.5F * this.scale;
         float var14 = this.x + 18.0F * this.scale;
         float var15 = Math.max(1.0F, this.width - 32.0F * this.scale);
         if (var15 != this.layoutWidth || this.size != this.layoutSize) {
            this.layout(var15);
         }

         float var16 = 31.0F * this.scale;
         float var17 = 8.0F * this.scale;
         this.height = Math.min(var2 * 0.238F, var16 + this.contentHeight + var17);
         float var18 = Math.max(0.0F, this.height - var16 - var17);
         this.maxScroll = Math.max(0.0F, this.contentHeight - var18);
         this.trackTop = this.y + var16;
         this.trackHeight = var18;
         this.thumbHeight = this.maxScroll > 0.0F ? Math.min(var18, Math.max(9.0F * this.scale, var18 * var18 / this.contentHeight)) : var18;
         if (this.dragging) {
            this.drag(var4);
         }

         this.targetScroll = Math.clamp(this.targetScroll, 0.0F, this.maxScroll);
         this.scrollFrom = Math.clamp(this.scrollFrom, 0.0F, this.maxScroll);
         this.scrollTime = Math.min(1.0F, this.scrollTime + var6 / 0.26F);
         float var19 = 1.0F - this.scrollTime;
         this.scroll = Math.clamp(this.scrollFrom + (this.targetScroll - this.scrollFrom) * (1.0F - var19 * var19 * var19), 0.0F, this.maxScroll);
         float var20 = 8.0F * this.scale + 1.0F;
         float var21 = Math.max(0.5F, 0.6F * this.scale);
         float var22 = Math.min(this.height, 23.0F * this.scale);
         RecoveredMfClass.rect(this.x, this.y, this.width, this.height)
            .radius(var20)
            .blur(12.0F * this.scale, var13)
            .color(fade(419430399, var13))
            .border(var21, fade(234881023, var13))
            .hudGlow(false)
            .draw();
         RecoveredNeClass var23 = RecoveredMzClass.hudSemibold();
         float var24 = 12.0F * this.scale;
         RecoveredMfClass.text(
               var23.inkLeftX("Change Log", var24, this.x + 10.0F * this.scale),
               var23.inkCenteredY("Change Log", var24, this.y + var22 / 2.0F) + 2.0F * this.scale,
               var24,
               "Change Log"
            )
            .font(var23)
            .color(fade(-1, var13))
            .draw();
         float var25 = this.y + var16;
         if (!(var18 <= 0.0F) && !(this.width <= 19.0F * this.scale)) {
            RecoveredMfClass.pushScissor(this.x + 6.0F * this.scale, var25 - 1.0F * this.scale, this.width - 18.0F * this.scale, var18 + 2.0F * this.scale);

            try {
               for (RecoveredUsClass.Dot var27 : this.dots) {
                  float var28 = var27.y - this.scroll;
                  if (!(var28 < -this.size) && !(var28 > var18)) {
                     float var29 = var25 + var28 + RecoveredMzClass.hudRegular().ascender(this.size) - this.size * 0.36F - 2.0F * this.scale;
                     RecoveredMfClass.rect(this.x + 9.0F * this.scale, var29, 4.0F * this.scale, 4.0F * this.scale)
                        .radius(2.0F * this.scale)
                        .color(fade(var27.added ? -9184363 : -4990977, var13))
                        .draw();
                  }
               }

               for (RecoveredUsClass.Run var34 : this.runs) {
                  float var35 = var34.y - this.scroll;
                  if (!(var35 < -this.size * 1.5F) && !(var35 > var18)) {
                     RecoveredMfClass.text(var14 + var34.x, var25 + var35, this.size, var34.text)
                        .font(var34.bold ? RecoveredMzClass.hudSemibold() : RecoveredMzClass.hudRegular())
                        .color(fade(var34.bold ? -1 : -536870913, var13))
                        .draw();
                  }
               }
            } finally {
               RecoveredMfClass.popScissor();
            }

            if (this.maxScroll > 0.0F && var18 > 0.0F) {
               RecoveredMfClass.rect(this.x + this.width - 5.0F * this.scale, this.trackTop, 2.0F * this.scale, this.trackHeight)
                  .radius(this.scale)
                  .color(fade(419430399, var13))
                  .hudGlow(false)
                  .draw();
               RecoveredMfClass.rect(this.x + this.width - 5.0F * this.scale, this.thumbTop(), 2.0F * this.scale, this.thumbHeight)
                  .radius(this.scale)
                  .color(fade(-1711276033, var13))
                  .draw();
            }
         }
      }
   }

   private static boolean inside(double var0, double var2, float var4, float var5, float var6, float var7) {
      return var0 >= var4 && var2 >= var5 && var0 < var4 + var6 && var2 < var5 + var7;
   }

   private static int fade(int var0, float var1) {
      return var0 & 16777215 | Math.round((var0 >>> 24) * var1) << 24;
   }

   private float thumbTop() {
      return this.trackTop + (this.trackHeight - this.thumbHeight) * this.scroll / Math.max(1.0F, this.maxScroll);
   }

   public boolean isOpen() {
      return this.open;
   }

   public boolean click(double var1, double var3, int var5) {
      if (var5 == 0 && inside(var1, var3, this.x, this.x, this.icon, this.icon)) {
         if (this.open) {
            this.close();
         } else {
            this.open = true;
         }

         return true;
      } else {
         if (!this.open) {
            return false;
         }

         if (var5 == 0
            && this.maxScroll > 0.0F
            && this.trackHeight > this.thumbHeight
            && inside(var1, var3, this.x + this.width - 10.0F * this.scale, this.trackTop, 10.0F * this.scale, this.trackHeight)) {
            float var6 = (float)var3 - this.thumbTop();
            this.grabOffset = var6 >= 0.0F && var6 <= this.thumbHeight ? var6 : this.thumbHeight / 2.0F;
            this.dragging = true;
            this.drag(var3);
            return true;
         }

         if (var5 == 0 && !inside(var1, var3, this.x, this.y, this.width, this.height)) {
            this.close();
         }

         return true;
      }
   }

   private void layout(float var1) {
      if (this.entries == null) {
         try (InputStream var2 = RecoveredUsClass.class.getResourceAsStream("/assets/skycore/changelog.txt")) {
            if (var2 == null) {
               this.entries = List.of("[/] SkyCore - Changelog unavailable");
            } else {
               this.entries = new BufferedReader(new InputStreamReader(var2, StandardCharsets.UTF_8)).lines().toList();
            }
         } catch (IOException var26) {
            this.entries = List.of("[/] SkyCore - Changelog unavailable");
         }
      }

      this.runs.clear();
      this.dots.clear();
      float var27 = 0.0F;
      float var3 = Math.max(this.size * 1.4F, RecoveredMzClass.hudRegular().lineHeight(this.size) + 1.5F * this.scale);

      for (String var5 : this.entries) {
         int var6 = var5.indexOf(" - ");
         if (var6 >= 4) {
            this.dots.add(new RecoveredUsClass.Dot(var27, var5.startsWith("[+]")));
            String var7 = "**" + var5.substring(4, var6) + "** — " + var5.substring(var6 + 3);
            var7 = var7.replace(' ', ' ');
            byte var8 = 0;
            byte var9 = 0;
            float var10 = 0.0F;

            for (String var14 : var7.split("\\*\\*", -1)) {
               RecoveredNeClass var15 = var8 != 0 ? RecoveredMzClass.hudSemibold() : RecoveredMzClass.hudRegular();
               Matcher var16 = Pattern.compile("\\s+|\\S+").matcher(var14);

               while (var16.find()) {
                  String var17 = var16.group();
                  if (Character.isWhitespace(var17.charAt(0))) {
                     var9 = 1;
                  } else {
                     float var18 = var9 != 0 && var10 > 0.0F ? var15.getWidth(" ", this.size) : 0.0F;
                     float var19 = var15.getWidth(var17, this.size);
                     if (var10 > 0.0F && var10 + var18 + var19 > var1) {
                        var27 += var3;
                        var18 = 0.0F;
                        var10 = 0.0F;
                     }

                     if (var19 > var1) {
                        int var20 = 0;

                        while (var20 < var17.length()) {
                           int var21 = var20 + Character.charCount(var17.codePointAt(var20));

                           while (var21 < var17.length()) {
                              int var22 = var21 + Character.charCount(var17.codePointAt(var21));
                              if (var15.getWidth(var17.substring(var20, var22), this.size) > var1) {
                                 break;
                              }

                              var21 = var22;
                           }

                           String var31 = var17.substring(var20, var21);
                           this.runs.add(new RecoveredUsClass.Run(var31, 0.0F, var27, var8 != 0));
                           var10 = var15.getWidth(var31, this.size);
                           var20 = var21;
                           if (var20 < var17.length()) {
                              var27 += var3;
                              var10 = 0.0F;
                           }
                        }
                     } else {
                        float var29 = var10 + var18;
                        if (!this.runs.isEmpty() && var9 != 0 && var10 > 0.0F) {
                           RecoveredUsClass.Run var30 = this.runs.getLast();
                           if (var30.bold == (var8 != 0) && var30.y == var27) {
                              String var32 = var30.text + " " + var17;
                              float var23 = var30.x + var15.getWidth(var32, this.size);
                              if (var23 <= var1) {
                                 this.runs.set(this.runs.size() - 1, new RecoveredUsClass.Run(var32, var30.x, var27, var8 != 0));
                                 var10 = var23;
                                 var9 = 0;
                                 continue;
                              }
                           }
                        }

                        this.runs.add(new RecoveredUsClass.Run(var17, var29, var27, var8 != 0));
                        var10 = var29 + var19;
                     }

                     var9 = 0;
                  }
               }

               var8 = (byte)(var8 == 0 ? 1 : 0);
            }

            var27 += var3 + 3.0F * this.scale;
         }
      }

      this.contentHeight = Math.max(0.0F, var27 - 3.0F * this.scale);
      this.layoutWidth = var1;
      this.layoutSize = this.size;
   }

   public boolean drag(double var1) {
      if (!this.dragging) {
         return false;
      }

      float var3 = this.trackHeight - this.thumbHeight;
      if (var3 > 0.0F) {
         this.scroll = Math.clamp(((float)var1 - this.trackTop - this.grabOffset) / var3, 0.0F, 1.0F) * this.maxScroll;
         this.scrollFrom = this.targetScroll = this.scroll;
         this.scrollTime = 1.0F;
      }

      return true;
   }

   public boolean release() {
      boolean var1 = this.dragging;
      this.dragging = false;
      return var1;
   }

   public record Dot(float y, boolean added) {
      public Dot {
      }
   }

   public record Run(String text, float x, float y, boolean bold) {
      public Run {
      }
   }
}
