package ru.skycore.recovered;

import com.google.gson.Gson;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import net.minecraft.resources.Identifier;

public final class RecoveredNfClass {
   private Identifier dataId;
   private static final Gson GSON = new Gson();
   private boolean expensiveRendering;
   private Identifier atlasId;
   private String name;

   public RecoveredNfClass() {
   }

   public RecoveredNfClass data(String var1) {
      return this.data(Identifier.parse("skycore:fonts/" + Objects.requireNonNull(var1, "name") + ".json"));
   }

   public RecoveredNeClass build() {
      if (this.atlasId != null && this.dataId != null) {
         RecoveredMxClass var1 = readData(this.dataId);
         validate(var1, this.dataId);
         Identifier var2 = this.atlasId;
         RecoveredMwClass var3 = var1.atlas();
         Int2ObjectOpenHashMap var4 = new Int2ObjectOpenHashMap(var1.glyphs().size());

         for (RecoveredNbClass var6 : var1.glyphs()) {
            var4.put(var6.unicode(), new RecoveredNgClass(var6, var3.width(), var3.height()));
         }

         Long2FloatOpenHashMap var12 = new Long2FloatOpenHashMap();
         var12.defaultReturnValue(0.0F);
         List<RecoveredNdClass> var13 = var1.kernings();
         if (var13 != null) {
            for (Object recoveredElement39 : var13) {
               RecoveredNdClass var8 = (RecoveredNdClass)recoveredElement39;
               var12.put(RecoveredNeClass.packKerningKey(var8.unicode1(), var8.unicode2()), var8.advance());
            }
         }

         return new RecoveredNeClass(
            this.name != null ? this.name : this.dataId.toString(),
            var2,
            var3,
            var1.metrics(),
            var4,
            var12,
            this.expensiveRendering ? new RecoveredMvClass(var1) : null
         );
      } else {
         throw new IllegalStateException("MSDF font needs both atlas and data resources");
      }
   }

   public RecoveredNfClass atlas(String var1) {
      return this.atlas(Identifier.parse("skycore:fonts/" + Objects.requireNonNull(var1, "name") + ".png"));
   }

   private static void validate(RecoveredMxClass var0, Identifier var1) {
      RecoveredMwClass var2 = var0.atlas();
      RecoveredMyClass var3 = var0.metrics();
      if (var2 != null && var3 != null && var0.glyphs() != null && !var0.glyphs().isEmpty()) {
         if (!"msdf".equalsIgnoreCase(var2.type()) && !"mtsdf".equalsIgnoreCase(var2.type())
            || var2.distanceRange() <= 0.0F
            || var2.size() <= 0.0F
            || var2.width() <= 0
            || var2.height() <= 0
            || var3.lineHeight() <= 0.0F) {
            throw new IllegalStateException("Unsupported MSDF font metadata: " + var1);
         }
      } else {
         throw new IllegalStateException("Invalid MSDF font metadata: " + var1);
      }
   }

   public RecoveredNfClass data(Identifier var1) {
      this.dataId = Objects.requireNonNull(var1, "id");
      return this;
   }

   public RecoveredNfClass atlas(Identifier var1) {
      this.atlasId = Objects.requireNonNull(var1, "id");
      return this;
   }

   public RecoveredNfClass expensiveRendering() {
      this.expensiveRendering = true;
      return this;
   }

   private static RecoveredMxClass readData(Identifier var0) {
      try (BufferedReader var1 = RecoveredMgClass.mc.getResourceManager().openAsReader(var0)) {
         RecoveredMxClass var2 = (RecoveredMxClass)GSON.fromJson(var1, RecoveredMxClass.class);
         if (var2 == null) {
            throw new IllegalStateException("Empty MSDF font metadata: " + var0);
         } else {
            return var2;
         }
      } catch (IOException var9) {
         throw new IllegalStateException("Failed to read MSDF font metadata: " + var0, var9);
      }
   }

   public RecoveredNfClass name(String var1) {
      this.name = Objects.requireNonNull(var1, "name");
      return this;
   }
}
