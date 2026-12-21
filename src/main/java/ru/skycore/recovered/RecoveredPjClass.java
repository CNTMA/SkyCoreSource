package ru.skycore.recovered;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.FloatSize;
import com.github.weisj.jsvg.view.ViewBox;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class RecoveredPjClass {
   private volatile SVGDocument document;
   private final boolean svg;
   private BufferedImage rasterImage;
   private final Path sourceFile;
   private final LinkedHashMap<Long, TextureSetup> svgVariants;
   private final LinkedHashMap<Long, TextureSetup> pngVariants = new RecoveredPjClass.Anonymous1(this, 8, 0.75F, true);
   private final Identifier textureId;
   private static final int SUPERSAMPLE = 2;
   private static final int MAX_TEXTURE_SIZE = 2048;
   private static final Map<Identifier, RecoveredPjClass> CACHE = new ConcurrentHashMap<>();
   private TextureSetup staticSetup;
   private static final int MAX_VARIANTS = 8;

   private TextureSetup staticSetup() {
      if (this.staticSetup == null) {
         DynamicTexture var1 = new DynamicTexture(() -> this.textureId.toString(), this.readPng(this.textureId));
         var1.upload();
         RecoveredMgClass.mc.getTextureManager().register(this.textureId, var1);
         this.staticSetup = TextureSetup.singleTexture(var1.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, false));
      }

      return this.staticSetup;
   }

   private TextureSetup createPngSetup(BufferedImage var1, long var2) {
      int var4 = unpackWidth(var2);
      int var5 = unpackHeight(var2);
      BufferedImage var6 = downscalePng(var1, var4, var5);
      Identifier var7 = variantId(this.textureId, var2);
      DynamicTexture var8 = new DynamicTexture(var7::toString, toNativeImage(var6));
      var8.upload();
      RecoveredMgClass.mc.getTextureManager().register(var7, var8);
      return TextureSetup.singleTexture(var8.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, false));
   }

   private TextureSetup pngSetup(float var1, float var2) {
      int var3 = quantize(var1);
      int var4 = quantize(var2);
      BufferedImage var5 = this.rasterImage();
      if (var3 < var5.getWidth() && var4 < var5.getHeight()) {
         int var6 = Math.min(var5.getWidth(), Math.min(2048, var3));
         int var7 = Math.min(var5.getHeight(), Math.min(2048, var4));
         long var8 = packSize(var6, var7);
         TextureSetup var10 = this.pngVariants.get(var8);
         if (var10 != null) {
            return var10;
         }

         TextureSetup var11 = this.createPngSetup(var5, var8);
         this.pngVariants.put(var8, var11);
         return var11;
      } else {
         return this.staticSetup();
      }
   }

   private static long packSize(int var0, int var1) {
      return (long)var0 << 32 | var1 & 4294967295L;
   }

   private static int unpackWidth(long var0) {
      return (int)(var0 >>> 32);
   }

   public TextureSetup textureSetup(float var1, float var2) {
      if (!this.svg) {
         return this.pngSetup(var1, var2);
      }

      long var3 = packSize(quantize(var1), quantize(var2));
      TextureSetup var5 = this.svgVariants.get(var3);
      if (var5 != null) {
         return var5;
      }

      TextureSetup var6 = this.createSvgSetup(var3);
      this.svgVariants.put(var3, var6);
      return var6;
   }

   private RecoveredPjClass(Identifier var1, Path var2) {
      this.svgVariants = new RecoveredPjClass.Anonymous2(this, 8, 0.75F, true);
      this.textureId = var1;
      this.svg = var2 == null && var1.getPath().endsWith(".svg");
      this.sourceFile = var2;
   }

   private BufferedImage rasterImage() {
      if (this.rasterImage == null) {
         this.rasterImage = this.readBufferedPng(this.textureId);
      }

      return this.rasterImage;
   }

   private FloatSize documentSize() {
      return this.document().size();
   }

   private static BufferedImage downscalePng(BufferedImage var0, int var1, int var2) {
      BufferedImage var3 = var0;

      while (var3.getWidth() / 2 >= var1 && var3.getHeight() / 2 >= var2) {
         int var4 = Math.max(var1, var3.getWidth() / 2);
         int var5 = Math.max(var2, var3.getHeight() / 2);
         BufferedImage var6 = new BufferedImage(var4, var5, 3);
         Graphics2D var7 = var6.createGraphics();

         try {
            var7.setComposite(AlphaComposite.Src);
            var7.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var7.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            var7.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
            var7.drawImage(var3, 0, 0, var4, var5, null);
         } finally {
            var7.dispose();
         }

         var3 = var6;
      }

      if (var3.getWidth() == var1 && var3.getHeight() == var2) {
         return var3;
      }

      BufferedImage var19 = new BufferedImage(var1, var2, 3);
      Graphics2D var20 = var19.createGraphics();

      try {
         var20.setComposite(AlphaComposite.Src);
         var20.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
         var20.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
         var20.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
         var20.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         var20.drawImage(var3, 0, 0, var1, var2, null);
      } finally {
         var20.dispose();
      }

      return var19;
   }

   private static Identifier variantId(Identifier var0, long var1) {
      return var0.withPath(var2 -> var2 + "/" + unpackWidth(var1) + "x" + unpackHeight(var1));
   }

   private BufferedImage readBufferedPng(Identifier var1) {
      if (this.sourceFile != null) {
         try (InputStream var14 = Files.newInputStream(this.sourceFile)) {
            BufferedImage var15 = ImageIO.read(var14);
            if (var15 == null) {
               throw new IOException("Unsupported image: " + this.sourceFile);
            }

            return var15;
         } catch (IOException var13) {
            Object var10000 = null;
            String var10001 = "Failed to read local GUI texture {}; using {}";
            Object[] var10000x = new Object[]{this.sourceFile, var1, var13};
         }
      }

      try (InputStream var2 = RecoveredMgClass.mc.getResourceManager().open(var1)) {
         BufferedImage var3 = ImageIO.read(var2);
         if (var3 == null) {
            throw new IOException("Unsupported PNG: " + var1);
         } else {
            return var3;
         }
      } catch (IOException var11) {
         return new BufferedImage(1, 1, 2);
      }
   }

   public static void prewarm(Collection<Identifier> var0) {
      Thread var1 = new Thread(() -> {
         for (Identifier var2 : var0) {
            try {
               RecoveredPjClass var3 = load(var2);
               if (var3.svg) {
                  var3.document();
               }
            } catch (Throwable var4) {
            }
         }
      }, "Blade SVG Prewarm");
      var1.setDaemon(true);
      var1.start();
   }

   public static RecoveredPjClass load(Identifier var0) {
      return CACHE.computeIfAbsent(var0, RecoveredPjClass::new);
   }

   public static Identifier registerFile(Identifier var0, Path var1) {
      CACHE.computeIfAbsent(var0, var1xx -> new RecoveredPjClass(var1xx, var1));
      return var0;
   }

   private TextureSetup createSvgSetup(long var1) {
      int var3 = Math.min(2048, unpackWidth(var1) * 2);
      int var4 = Math.min(2048, unpackHeight(var1) * 2);
      Identifier var5 = variantId(this.textureId, var1);
      DynamicTexture var6 = new DynamicTexture(var5::toString, rasterizeSvg(this.textureId, this.document(), var3, var4));
      var6.upload();
      RecoveredMgClass.mc.getTextureManager().register(var5, var6);
      return TextureSetup.singleTexture(var6.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, false));
   }

   private static NativeImage rasterizeSvg(Identifier var0, SVGDocument var1, int var2, int var3) {
      BufferedImage var4 = new BufferedImage(var2, var3, 3);
      Graphics2D var5 = var4.createGraphics();

      try {
         var5.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         var5.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
         var5.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
         var5.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
         var1.render(null, var5, new ViewBox(0.0F, 0.0F, var2, var3));
      } finally {
         var5.dispose();
      }

      if (var0.getPath().contains("logo_boot")) {
         int var6 = Math.max(1, Math.round(4.0F * var2 / 512.0F));
         Graphics2D var7 = var4.createGraphics();

         try {
            var7.setComposite(AlphaComposite.Clear);
            var7.fillRect(0, 0, var2, var6);
            var7.fillRect(0, var3 - var6, var2, var6);
            var7.fillRect(0, 0, var6, var3);
            var7.fillRect(var2 - var6, 0, var6, var3);
         } finally {
            var7.dispose();
         }
      }

      return toNativeImage(var4);
   }

   private NativeImage readPng(Identifier var1) {
      if (this.sourceFile != null) {
         return toNativeImage(this.rasterImage());
      }

      try (InputStream var2 = RecoveredMgClass.mc.getResourceManager().open(var1)) {
         return NativeImage.read(var2);
      } catch (IOException var10) {
         throw new IllegalStateException("Failed to read GUI texture: " + var1, var10);
      }
   }

   private SVGDocument document() {
      SVGDocument var1 = this.document;
      if (var1 == null) {
         var1 = loadDocument(this.textureId);
         this.document = var1;
      }

      return var1;
   }

   private static int quantize(float var0) {
      int var1 = Math.max(1, Math.min(2048, (int)Math.ceil(var0)));
      return (var1 + 7) / 8 * 8;
   }

   public TextureSetup textureSetup() {
      if (!this.svg) {
         return this.staticSetup();
      }

      FloatSize var1 = this.documentSize();
      return this.textureSetup((float)var1.getWidth(), (float)var1.getHeight());
   }

   private static int unpackHeight(long var0) {
      return (int)var0;
   }

   private RecoveredPjClass(Identifier var1) {
      this(var1, null);
   }

   private static NativeImage toNativeImage(BufferedImage var0) {
      int var1 = var0.getWidth();
      int var2 = var0.getHeight();
      int[] var3 = var0.getRGB(0, 0, var1, var2, null, 0, var1);

      for (int var4 = 0; var4 < var3.length; var4++) {
         int var5 = var3[var4];
         var3[var4] = var5 >>> 24 == 0 ? 0 : var5 & -16711936 | var5 >>> 16 & 0xFF | (var5 & 0xFF) << 16;
      }

      NativeImage var9 = new NativeImage(Format.RGBA, var1, var2, false);
      var9.getPixelBytes().order(ByteOrder.nativeOrder()).asIntBuffer().put(var3);
      return var9;
   }

   private static SVGDocument loadDocument(Identifier var0) {
      try (InputStream var1 = RecoveredMgClass.mc.getResourceManager().open(var0)) {
         URI var2 = URI.create("resource://" + var0.getNamespace() + "/" + var0.getPath());
         SVGDocument var3 = new SVGLoader().load(var1, var2, LoaderContext.createDefault());
         if (var3 == null) {
            throw new IOException("Failed to parse SVG document: " + var0);
         } else {
            return var3;
         }
      } catch (IOException var10) {
         throw new IllegalStateException("Failed to read GUI texture: " + var0, var10);
      }
   }

   static {
      Class<RecoveredPjClass> var0 = RecoveredPjClass.class;
   }

   public static class Anonymous1 extends LinkedHashMap<Long, TextureSetup> {
      private final RecoveredPjClass this$0;

      public Anonymous1(RecoveredPjClass param1, int nullx, float nullxx, boolean nullxxx) {
         Objects.requireNonNull(param1);
         this.this$0 = param1;
         super(nullx, nullxx, nullxxx);
      }

      @Override
      public boolean removeEldestEntry(Entry<Long, TextureSetup> var1) {
         if (this.size() <= 8) {
            return false;
         }

         RecoveredMgClass.mc.getTextureManager().release(RecoveredPjClass.variantId(this.this$0.textureId, var1.getKey()));
         return true;
      }
   }

   public static class Anonymous2 extends LinkedHashMap<Long, TextureSetup> {
      private final RecoveredPjClass this$0;

      public Anonymous2(RecoveredPjClass param1, int nullx, float nullxx, boolean nullxxx) {
         Objects.requireNonNull(param1);
         this.this$0 = param1;
         super(nullx, nullxx, nullxxx);
      }

      @Override
      public boolean removeEldestEntry(Entry<Long, TextureSetup> var1) {
         if (this.size() <= 8) {
            return false;
         }

         RecoveredMgClass.mc.getTextureManager().release(RecoveredPjClass.variantId(this.this$0.textureId, var1.getKey()));
         return true;
      }
   }
}
