package ru.skycore.recovered;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2FloatMap;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class RecoveredNeClass {
   private final RecoveredNgClass fallbackGlyph;
   private final Map<String, RecoveredNeClass.Paragraph> shapeCache = new RecoveredNeClass.Anonymous1(this, 256, 0.75F, true);
   private static final int SHAPE_CACHE_CAPACITY = 1024;
   private static final ConcurrentMap<Identifier, RecoveredNeClass> CACHE = new ConcurrentHashMap<>();
   private final RecoveredMvClass expensiveGlyphLayout;
   private final String name;
   private final Long2FloatMap kernings;
   private final Int2ObjectMap<RecoveredNgClass> glyphs;
   private final RecoveredMwClass atlas;
   private final RecoveredMyClass metrics;
   private TextureSetup textureSetup;
   private final Identifier textureId;

   public float getHeight(String var1, float var2) {
      if (var1 != null && !var1.isEmpty()) {
         float var3 = this.lineHeight(var2);
         int var4 = 0;

         while (var4 < var1.length()) {
            int var5 = var1.codePointAt(var4);
            RecoveredNgClass var6 = this.glyph(var5);
            if (var6 != null) {
               var3 = Math.max(var3, var6.height() * var2);
            }

            var4 += Character.charCount(var5);
         }

         return var3;
      } else {
         return this.lineHeight(var2);
      }
   }

   public float inkCenteredY(String var1, float var2, float var3) {
      float[] var4 = this.inkBounds(var1, var2);
      return var3 - (var4[1] + var4[3]) * 0.5F;
   }

   public RecoveredNeClass(
      String var1,
      Identifier var2,
      RecoveredMwClass var3,
      RecoveredMyClass var4,
      Int2ObjectMap<RecoveredNgClass> var5,
      Long2FloatMap var6,
      RecoveredMvClass var7
   ) {
      this.expensiveGlyphLayout = var7;
      this.name = Objects.requireNonNull(var1, "name");
      this.textureId = Objects.requireNonNull(var2, "textureId");
      this.atlas = Objects.requireNonNull(var3, "atlas");
      this.metrics = Objects.requireNonNull(var4, "metrics");
      this.glyphs = Objects.requireNonNull(var5, "glyphs");
      this.kernings = Objects.requireNonNull(var6, "kernings");
      this.fallbackGlyph = (RecoveredNgClass)var5.get(63);
   }

   public float getWidth(String var1, float var2) {
      return this.getWidth(var1, var2, 0.0F);
   }

   public float textHeight(float var1) {
      return (this.metrics.ascent() - this.metrics.descent()) * var1;
   }

   private TextureSetup createTextureSetup() {
      DynamicTexture var1 = new DynamicTexture(() -> this.textureId.toString(), readAtlasImage(this.textureId));
      RecoveredMgClass.mc.getTextureManager().register(this.textureId, var1);
      return TextureSetup.singleTexture(var1.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, false));
   }

   public float getHeight(float var1) {
      return this.textHeight(var1);
   }

   private RecoveredNeClass.Line shapeLine(String var1) {
      RecoveredNgClass[] var2 = new RecoveredNgClass[var1.length()];
      float[] var3 = new float[var1.length()];
      int var4 = 0;
      float var5 = 0.0F;
      byte var6 = 0;
      int var7 = -1;
      int var8 = 0;

      while (var8 < var1.length()) {
         int var9 = var1.codePointAt(var8);
         RecoveredNgClass var10 = (RecoveredNgClass)this.glyphs.get(var9);
         if (var10 == null) {
            var6 = 1;
            var10 = this.fallbackGlyph;
         }

         if (var10 != null) {
            if (var7 != -1) {
               var5 += this.kerningAdvance(var7, var9);
            }

            var2[var4] = var10;
            var3[var4] = var5;
            var5 += var10.advance();
            var4++;
            var7 = var9;
         } else {
            var7 = -1;
         }

         var8 += Character.charCount(var9);
      }

      return new RecoveredNeClass.Line(var2, var3, var4, var5, var6 != 0);
   }

   private static NativeImage readAtlasImage(Identifier var0) {
      try (InputStream var1 = RecoveredMgClass.mc.getResourceManager().open(var0)) {
         return NativeImage.read(var1);
      } catch (IOException var9) {
         throw new IllegalStateException("Failed to read MSDF atlas image: " + var0, var9);
      }
   }

   public RecoveredMwClass atlas() {
      return this.atlas;
   }

   public static RecoveredNeClass load(Identifier var0) {
      Objects.requireNonNull(var0, "dataId");
      return CACHE.computeIfAbsent(var0, var0x -> {
         String var1 = var0x.getPath();
         String var2 = var1.endsWith(".json") ? var1.substring(0, var1.length() - 5) + ".png" : var1 + ".png";
         return builder().name(var0x.toString()).data(var0x).atlas(var0x.withPath(var2)).build();
      });
   }

   public String ellipsize(String var1, float var2, float var3) {
      Objects.requireNonNull(var1, "text");
      if (var3 <= 0.0F) {
         return "";
      }

      String var4 = var1.replace('\n', ' ').replace('\r', ' ');
      if (this.getWidth(var4, var2) <= var3) {
         return var4;
      }

      String var5 = this.glyphs.containsKey(8230) ? "…" : "...";
      if (this.getWidth(var5, var2) > var3) {
         return "";
      }

      int var6 = var4.length();

      while (var6 > 0) {
         var6 = var4.offsetByCodePoints(var6, -1);
         String var7 = var4.substring(0, var6).stripTrailing() + var5;
         if (this.getWidth(var7, var2) <= var3) {
            return var7;
         }
      }

      return var5;
   }

   public RecoveredNeClass.Paragraph shape(String var1) {
      Objects.requireNonNull(var1, "text");
      if (var1.contains("${") || var1.indexOf(167) >= 0) {
         var1 = RecoveredNcClass.parse(var1, -1).text();
      }

      RecoveredNeClass.Paragraph var2 = this.shapeCache.get(var1);
      if (var2 != null) {
         return var2;
      }

      ArrayList var3 = new ArrayList(1);
      byte var4 = 0;
      int var5 = 0;

      for (int var6 = 0; var6 <= var1.length(); var6++) {
         if (var6 == var1.length() || var1.charAt(var6) == '\n') {
            RecoveredNeClass.Line var7 = this.shapeLine(var1.substring(var5, var6).replace("\r", ""));
            var4 |= (byte)(var7.missingGlyphs() ? 1 : 0);
            var3.add(var7);
            var5 = var6 + 1;
         }
      }

      RecoveredNeClass.Paragraph var11 = new RecoveredNeClass.Paragraph(List.copyOf(var3), var4 != 0);
      this.shapeCache.put(var1, var11);
      return var11;
   }

   public float localPxPerSdfUnit(float var1) {
      return this.atlas.distanceRange() * var1 / this.atlas.size();
   }

   public float atlasSize() {
      return this.atlas.size();
   }

   public float getWidth(String var1, float var2, float var3) {
      if (var1 != null && !var1.isEmpty()) {
         String var4 = !var1.contains("${") && var1.indexOf(167) < 0 ? var1 : RecoveredNcClass.parse(var1, -1).text();
         return this.shape(var4).maxWidth(var2, var3);
      } else {
         return 0.0F;
      }
   }

   public static long packKerningKey(int var0, int var1) {
      return (long)var0 << 32 | var1 & 4294967295L;
   }

   public float inkRightX(String var1, float var2, float var3) {
      return var3 - this.inkBounds(var1, var2)[2];
   }

   public static RecoveredNfClass builder() {
      return new RecoveredNfClass();
   }

   public String name() {
      return this.name;
   }

   public float inkLeftX(String var1, float var2, float var3) {
      return var3 - this.inkBounds(var1, var2)[0];
   }

   public float lineHeight(float var1) {
      return this.metrics.lineHeight() * var1;
   }

   public float[] inkBounds(String var1, float var2) {
      if (var1 != null && !var1.isEmpty()) {
         RecoveredNeClass.Paragraph var3 = this.shape(var1);
         if (var3.lines().isEmpty()) {
            return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
         }

         RecoveredNeClass.Line var4 = var3.lines().get(0);
         float var5 = this.ascender(var2);
         float var6 = Float.POSITIVE_INFINITY;
         float var7 = Float.POSITIVE_INFINITY;
         float var8 = Float.NEGATIVE_INFINITY;
         float var9 = Float.NEGATIVE_INFINITY;

         for (int var10 = 0; var10 < var4.glyphCount(); var10++) {
            RecoveredNgClass var11 = var4.glyphAt(var10);
            if (var11.hasGeometry()) {
               float var12 = var4.penX(var10, var2, 0.0F);
               var6 = Math.min(var6, var12 + var11.left() * var2);
               var8 = Math.max(var8, var12 + var11.right() * var2);
               var7 = Math.min(var7, var5 - var11.top() * var2);
               var9 = Math.max(var9, var5 - var11.bottom() * var2);
            }
         }

         if (var6 > var8) {
            float var16 = this.getWidth(var1, var2);
            return new float[]{0.0F, 0.0F, var16, this.textHeight(var2)};
         } else {
            return new float[]{var6, var7, var8, var9};
         }
      } else {
         return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
      }
   }

   public RecoveredMyClass metrics() {
      return this.metrics;
   }

   public TextureSetup textureSetup() {
      if (this.textureSetup == null) {
         this.textureSetup = this.createTextureSetup();
      }

      return this.textureSetup;
   }

   public int atlasWidth() {
      return this.atlas.width();
   }

   public RecoveredNgClass glyph(int var1) {
      return (RecoveredNgClass)this.glyphs.get(var1);
   }

   public float kerningAdvance(int var1, int var2) {
      return this.kernings.get(packKerningKey(var1, var2));
   }

   public RecoveredMvClass expensiveGlyphLayout() {
      return this.expensiveGlyphLayout;
   }

   public int atlasHeight() {
      return this.atlas.height();
   }

   public float ascender(float var1) {
      return this.metrics.ascent() * var1;
   }

   public float inkCenteredX(String var1, float var2, float var3) {
      float[] var4 = this.inkBounds(var1, var2);
      return var3 - (var4[0] + var4[2]) * 0.5F;
   }

   public boolean isExpensive() {
      return this.expensiveGlyphLayout != null;
   }

   public boolean canRender(String var1) {
      return !this.shape(var1).missingGlyphs();
   }

   public float distanceRange() {
      return this.atlas.distanceRange();
   }

   public static class Anonymous1 extends LinkedHashMap<String, RecoveredNeClass.Paragraph> {
      private final RecoveredNeClass this$0;

      public Anonymous1(RecoveredNeClass param1, int nullx, float nullxx, boolean nullxxx) {
         Objects.requireNonNull(param1);
         this.this$0 = param1;
         super(nullx, nullxx, nullxxx);
      }

      @Override
      public boolean removeEldestEntry(Entry<String, RecoveredNeClass.Paragraph> var1) {
         return this.size() > 1024;
      }
   }

   public static final class Line {
      private final int glyphCount;
      private final RecoveredNgClass[] glyphs;
      private final boolean missingGlyphs;
      private final float[] penEm;
      private final float widthEm;

      public int glyphCount() {
         return this.glyphCount;
      }

      public RecoveredNgClass glyphAt(int var1) {
         return this.glyphs[var1];
      }

      public float width(float var1, float var2) {
         return this.widthEm * var1 + var2 * Math.max(0, this.glyphCount - 1);
      }

      private Line(RecoveredNgClass[] var1, float[] var2, int var3, float var4, boolean var5) {
         this.glyphs = var1;
         this.penEm = var2;
         this.glyphCount = var3;
         this.widthEm = var4;
         this.missingGlyphs = var5;
      }

      public float penX(int var1, float var2, float var3) {
         return this.penEm[var1] * var2 + var3 * var1;
      }

      public boolean missingGlyphs() {
         return this.missingGlyphs;
      }
   }

   public record Paragraph(List<RecoveredNeClass.Line> lines, boolean missingGlyphs) {
      public Paragraph {
      }

      public float maxWidth(float var1, float var2) {
         float var3 = 0.0F;

         for (RecoveredNeClass.Line var5 : this.lines) {
            var3 = Math.max(var3, var5.width(var1, var2));
         }

         return var3;
      }
   }
}
