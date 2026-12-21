package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

public record RecoveredMtClass(RecoveredNeClass font, float size, List<RecoveredMtClass.Glyph> glyphs, float width, boolean needsFallback) {
   public RecoveredMtClass {
      glyphs = List.copyOf(glyphs);
   }

   public static final class Builder {
      private final List<RecoveredMtClass.Glyph> glyphs = new ArrayList<>();
      private float width;
      private boolean needsFallback;
      private final RecoveredNeClass font;
      private final float size;

      public RecoveredMtClass build() {
         return new RecoveredMtClass(this.font, this.size, this.glyphs, this.width, this.needsFallback);
      }

      public void append(int var1, int var2) {
         String var3 = new String(Character.toChars(var1));
         RecoveredNeClass.Paragraph var4 = this.font.shape(var3);
         RecoveredNgClass var5 = this.font.glyph(var1);
         this.needsFallback = this.needsFallback | var4.missingGlyphs();
         this.glyphs.add(new RecoveredMtClass.Glyph(var5, var3, this.width, var2));
         this.width = this.width + var4.maxWidth(this.size, 0.0F);
      }

      private void appendSegment(String var1, int[] var2, int var3, float var4) {
         if (!var1.isEmpty()) {
            RecoveredNeClass.Paragraph var5 = this.font.shape(var1);
            if (var5.lines().size() != 1) {
               throw new IllegalArgumentException("Expected single-line segment");
            }

            if (var5.missingGlyphs()) {
               this.needsFallback = true;
               this.glyphs.add(new RecoveredMtClass.Glyph(null, var1, this.width, var3));
            } else {
               RecoveredNeClass.Line var6 = var5.lines().getFirst();

               for (int var7 = 0; var7 < var6.glyphCount(); var7++) {
                  RecoveredNgClass var8 = var6.glyphAt(var7);
                  this.glyphs
                     .add(
                        new RecoveredMtClass.Glyph(
                           var8,
                           new String(Character.toChars(var8.code())),
                           this.width + var6.penX(var7, this.size, var4),
                           var2 == null ? var3 : var2[Math.min(var7, var2.length - 1)]
                        )
                     );
               }
            }

            this.width = this.width + var5.maxWidth(this.size, var4);
         }
      }

      public void appendColoredSegment(String var1, int[] var2, float var3) {
         if (var2.length == 0) {
            throw new IllegalArgumentException("Colored segment needs at least one color");
         }

         this.appendSegment(var1, var2, var2[0], var3);
      }

      public void appendSegment(String var1, int var2, float var3) {
         this.appendSegment(var1, null, var2, var3);
      }

      public Builder(RecoveredNeClass var1, float var2) {
         this.font = var1;
         this.size = var2;
      }

      public void appendVanilla(Component var1, float var2, int var3) {
         this.needsFallback = true;
         this.glyphs.add(new RecoveredMtClass.Glyph(null, var1.getString(), this.width, var3, var1.copy()));
         this.width += var2;
      }
   }

   public record Glyph(RecoveredNgClass rendered, String text, float x, int color, Component vanillaText) {
      public Glyph(RecoveredNgClass var1, String var2, float var3, int var4) {
         this(var1, var2, var3, var4, null);
      }

      public Glyph {
      }
   }
}
