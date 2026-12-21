package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class RecoveredKiClass {
   private static final Identifier GARLAND = Identifier.parse("skycore:block/winter_garland");
   private static TextureAtlasSprite cachedSprite;
   private static final Map<TextureAtlasSprite, Map<BlockStateModel, BlockStateModel>> CACHE = new IdentityHashMap<>();

   public RecoveredKiClass() {
   }

   private static List<BakedQuad> remap(List<BakedQuad> var0, TextureAtlasSprite var1, TextureAtlasSprite var2) {
      ArrayList var3 = new ArrayList(var0.size() * 2);

      for (BakedQuad var5 : var0) {
         MaterialInfo var6 = var5.materialInfo();
         TextureAtlasSprite var7 = var6.sprite();
         MaterialInfo var8 = new MaterialInfo(var1, var6.layer(), var6.itemRenderType(), var6.tintIndex(), var6.shade(), var6.lightEmission());
         var3.add(
            new BakedQuad(
               new Vector3f(var5.position0()),
               new Vector3f(var5.position1()),
               new Vector3f(var5.position2()),
               new Vector3f(var5.position3()),
               uv(var5.packedUV0(), var7, var1),
               uv(var5.packedUV1(), var7, var1),
               uv(var5.packedUV2(), var7, var1),
               uv(var5.packedUV3(), var7, var1),
               var5.direction(),
               var8
            )
         );
         MaterialInfo var9 = new MaterialInfo(var2, ChunkSectionLayer.CUTOUT, var6.itemRenderType(), -1, var6.shade(), var6.lightEmission());
         Vector3fc var10 = var5.direction().getUnitVec3f();
         var3.add(
            new BakedQuad(
               new Vector3f(var5.position0()).fma(0.001F, var10),
               new Vector3f(var5.position1()).fma(0.001F, var10),
               new Vector3f(var5.position2()).fma(0.001F, var10),
               new Vector3f(var5.position3()).fma(0.001F, var10),
               uv(var5.packedUV0(), var7, var2),
               uv(var5.packedUV1(), var7, var2),
               uv(var5.packedUV2(), var7, var2),
               uv(var5.packedUV3(), var7, var2),
               var5.direction(),
               var9
            )
         );
      }

      return List.copyOf(var3);
   }

   public static BlockStateModel resolve(BlockState var0, BlockStateModel var1) {
      if (RecoveredJxClass.snowEnabled() && var0.getBlock() instanceof LeavesBlock) {
         TextureAtlas var2 = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
         TextureAtlasSprite var3 = var2.getSprite(GARLAND);
         String var4 = BuiltInRegistries.BLOCK.getKey(var0.getBlock()).getPath();
         TextureAtlasSprite var5 = var2.getSprite(Identifier.parse("skycore:block/vanilla_winter/" + var4));
         if (var5 == var2.missingSprite()) {
            var5 = var2.getSprite(Identifier.parse("skycore:block/vanilla_winter/oak_leaves"));
         }

         return var3 != var2.missingSprite() && var5 != var2.missingSprite() ? winterModel(var1, var5, var3) : var1;
      } else {
         return var1;
      }
   }

   private static long uv(long var0, TextureAtlasSprite var2, TextureAtlasSprite var3) {
      float var4 = (UVPair.unpackU(var0) - var2.getU0()) / (var2.getU1() - var2.getU0());
      float var5 = (UVPair.unpackV(var0) - var2.getV0()) / (var2.getV1() - var2.getV0());
      return UVPair.pack(var3.getU(var4), var3.getV(var5));
   }

   private static synchronized BlockStateModel winterModel(final BlockStateModel var0, final TextureAtlasSprite var1, final TextureAtlasSprite var2) {
      if (cachedSprite != var2) {
         CACHE.clear();
         cachedSprite = var2;
      }

      class Anonymous1 implements BlockStateModel {
         private final Map<BlockStateModelPart, BlockStateModelPart> parts = new IdentityHashMap<>();

         public Baked particleMaterial() {
            return new Baked(var2, false);
         }

         public synchronized void collectParts(RandomSource var1x, List<BlockStateModelPart> var2x) {
            int var3 = var2x.size();
            var0.collectParts(var1x, var2x);

            for (int var4 = var3; var4 < var2x.size(); var4++) {
               var2x.set(var4, this.parts.computeIfAbsent(var2x.get(var4), var2xxxx -> RecoveredKiClass.wrapPart(var2xxxx, var1, var2)));
            }
         }

         public int materialFlags() {
            return var0.materialFlags();
         }

         public Anonymous1() {
         }
      }

      return CACHE.computeIfAbsent(var1, var0x -> new IdentityHashMap<>()).computeIfAbsent(var0, var2xx -> new Anonymous1());
   }

   private static BlockStateModelPart wrapPart(final BlockStateModelPart var0, final TextureAtlasSprite var1, TextureAtlasSprite var2) {
      final HashMap var3 = new HashMap();

      for (Direction var7 : Direction.values()) {
         var3.put(var7, remap(var0.getQuads(var7), var1, var2));
      }

      var3.put(null, remap(var0.getQuads(null), var1, var2));

      class Anonymous2 implements BlockStateModelPart {
         public int materialFlags() {
            return var0.materialFlags();
         }

         public Anonymous2() {
         }

         public boolean useAmbientOcclusion() {
            return var0.useAmbientOcclusion();
         }

         public Baked particleMaterial() {
            return new Baked(var1, false);
         }

         public List<BakedQuad> getQuads(Direction var1x) {
            return (List<BakedQuad>)var3.get(var1x);
         }
      }

      return new Anonymous2();
   }
}
