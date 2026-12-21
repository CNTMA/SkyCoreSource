package ru.skycore.recovered;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.CosmeticsModule;

public final class RecoveredMoClass implements SpecialModelRenderer<RecoveredMoClass.Argument> {
   public static final RecoveredMoClass INSTANCE = new RecoveredMoClass();
   private final Minecraft mc = Minecraft.getInstance();
   private final Map<String, RecoveredMoClass.Model> cache = new HashMap<>();
   private static final ThreadLocal<RecoveredUwClass.SwordEntry> CATALOG_PREVIEW = new ThreadLocal<>();
   private static final float PX = 0.0625F;

   public RecoveredMoClass.Argument extractArgument(ItemStack var1) {
      return selected(ItemDisplayContext.GUI);
   }

   private RecoveredMoClass.Model load(String var1) {
      Identifier var2 = Identifier.parse("skycore:item_replacer/sword/models/" + var1 + ".json");

      try {
         Resource var3 = (Resource)this.mc.getResourceManager().getResource(var2).orElseThrow();

         try (InputStreamReader var4 = new InputStreamReader(var3.open(), StandardCharsets.UTF_8)) {
            JsonObject var5 = JsonParser.parseReader(var4).getAsJsonObject();
            String var6 = resolvePrimaryTextureKey(var5);
            Identifier var7 = this.resolveTexture(var5, var6);
            if (var7 == null) {
               return RecoveredMoClass.Model.empty();
            }

            ArrayList var8 = new ArrayList();
            JsonArray var9 = var5.getAsJsonArray("elements");
            if (var9 != null) {
               String var10 = var6 == null ? null : "#" + var6;

               for (JsonElement var12 : var9) {
                  bakeElement(var12.getAsJsonObject(), var8, var10);
               }
            }

            Map<String, RecoveredMoClass.Display> var20 = readDisplays(var5.getAsJsonObject("display"));
            return new RecoveredMoClass.Model(List.copyOf(var8), var7, var20);
         }
      } catch (Throwable var18) {
         return RecoveredMoClass.Model.empty();
      }
   }

   private static Vector3f vec(JsonArray var0, float var1) {
      return var0 == null
         ? new Vector3f(var1, var1, var1)
         : new Vector3f(
            var0.size() > 0 ? var0.get(0).getAsFloat() : var1,
            var0.size() > 1 ? var0.get(1).getAsFloat() : var1,
            var0.size() > 2 ? var0.get(2).getAsFloat() : var1
         );
   }

   private static String resolvePrimaryTextureKey(JsonObject var0) {
      JsonObject var1 = var0.getAsJsonObject("textures");
      if (var1 != null && !var1.entrySet().isEmpty()) {
         if (var1.has("0")) {
            return "0";
         }

         for (Entry var3 : var1.entrySet()) {
            if (!"particle".equals(var3.getKey())) {
               return (String)var3.getKey();
            }
         }

         return (String)((Entry)var1.entrySet().iterator().next()).getKey();
      } else {
         return null;
      }
   }

   public static void beginCatalogPreview(RecoveredUwClass.SwordEntry var0) {
      if (var0 == null) {
         CATALOG_PREVIEW.remove();
      } else {
         CATALOG_PREVIEW.set(var0);
      }
   }

   public void submit(RecoveredMoClass.Argument var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, boolean var6, int var7) {
      if (var1 != null && var1.modelName != null && !var1.modelName.isBlank()) {
         RecoveredMoClass.Model var8 = this.cache.computeIfAbsent(var1.modelName, this::load);
         if (!var8.vertices.isEmpty() && var8.texture != null) {
            var2.pushPose();
            var3.submitCustomGeometry(
               var2,
               RenderTypes.entityCutout(var8.texture),
               (var2x, var3x) -> {
                  for (RecoveredMoClass.Vertex var5x : var8.vertices) {
                     var3x.addVertex(var2x, var5x.x, var5x.y, var5x.z)
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(var5x.u, var5x.v)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(var4)
                        .setNormal(var2x, var5x.nx, var5x.ny, var5x.nz);
                  }
               }
            );
            var2.popPose();
         }
      }
   }

   private Identifier resolveTexture(JsonObject var1, String var2) {
      JsonObject var3 = var1.getAsJsonObject("textures");
      if (var3 != null && !var3.entrySet().isEmpty() && var2 != null && var3.has(var2)) {
         String var4 = var3.get(var2).getAsString();
         if (var4.startsWith("skycore:")) {
            var4 = var4.substring("skycore:".length());
         }

         if (var4.startsWith("textures/")) {
            var4 = var4.substring("textures/".length());
         }

         if (var4.startsWith("item_replacer/sword/")) {
            var4 = var4.substring("item_replacer/sword/".length());
         }

         if (var4.startsWith("item/")) {
            var4 = var4.substring("item/".length());
         }

         Identifier var5 = Identifier.parse("skycore:textures/item_replacer/sword/" + var4 + ".png");
         return this.mc.getResourceManager().getResource(var5).isPresent() ? var5 : null;
      } else {
         return null;
      }
   }

   public void getExtents(Consumer<Vector3fc> var1) {
      var1.accept(new Vector3f(-1.5F, -1.5F, -1.5F));
      var1.accept(new Vector3f(1.5F, 1.5F, 1.5F));
   }

   private static void addFace(
      JsonObject var0,
      String var1,
      List<RecoveredMoClass.Vertex> var2,
      RecoveredMoClass.Rotation var3,
      String var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      float var19
   ) {
      if (var0.has(var1)) {
         JsonObject var20 = var0.getAsJsonObject(var1);
         if (var4 == null || !var20.has("texture") || var4.equals(var20.get("texture").getAsString())) {
            JsonArray var21 = var20.getAsJsonArray("uv");
            if (var21 != null && var21.size() >= 4) {
               float var22 = var21.get(0).getAsFloat() * 0.0625F;
               float var23 = var21.get(1).getAsFloat() * 0.0625F;
               float var24 = var21.get(2).getAsFloat() * 0.0625F;
               float var25 = var21.get(3).getAsFloat() * 0.0625F;
               RecoveredMoClass.P var26 = rotate(var5, var6, var7, var17, var18, var19, var3);
               RecoveredMoClass.P var27 = rotate(var8, var9, var10, var17, var18, var19, var3);
               RecoveredMoClass.P var28 = rotate(var11, var12, var13, var17, var18, var19, var3);
               RecoveredMoClass.P var29 = rotate(var14, var15, var16, var17, var18, var19, var3);
               var2.add(new RecoveredMoClass.Vertex(var26.x, var26.y, var26.z, var22, var25, var26.nx, var26.ny, var26.nz));
               var2.add(new RecoveredMoClass.Vertex(var27.x, var27.y, var27.z, var24, var25, var27.nx, var27.ny, var27.nz));
               var2.add(new RecoveredMoClass.Vertex(var28.x, var28.y, var28.z, var24, var23, var28.nx, var28.ny, var28.nz));
               var2.add(new RecoveredMoClass.Vertex(var29.x, var29.y, var29.z, var22, var23, var29.nx, var29.ny, var29.nz));
            }
         }
      }
   }

   private static String displayKey(ItemDisplayContext var0) {
      return switch (var0) {
         case THIRD_PERSON_RIGHT_HAND -> "thirdperson_righthand";
         case THIRD_PERSON_LEFT_HAND -> "thirdperson_lefthand";
         case FIRST_PERSON_RIGHT_HAND -> "firstperson_righthand";
         case FIRST_PERSON_LEFT_HAND -> "firstperson_lefthand";
         case GROUND -> "ground";
         case GUI -> "gui";
         case HEAD -> "head";
         case FIXED, ON_SHELF -> "fixed";
         default -> "";
      };
   }

   public static void endCatalogPreview() {
      CATALOG_PREVIEW.remove();
   }

   public boolean setupLayer(LayerRenderState var1, RecoveredMoClass.Argument var2) {
      if (var1 != null && var2 != null && var2.modelName != null && !var2.modelName.isBlank()) {
         RecoveredMoClass.Model var3 = this.cache.computeIfAbsent(var2.modelName, this::load);
         if (!var3.vertices.isEmpty() && var3.texture != null) {
            RecoveredMoClass.Display var4 = var3.displays.get(displayKey(var2.context));
            if (var4 != null) {
               var1.setItemTransform(new ItemTransform(new Vector3f(var4.rotation), new Vector3f(var4.translation).mul(0.0625F), new Vector3f(var4.scale)));
            } else {
               var1.setItemTransform(ItemTransform.NO_TRANSFORM);
            }

            var1.setupSpecialModel(this, var2);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void clear() {
      this.cache.clear();
   }

   private static RecoveredMoClass.Rotation readRotation(JsonObject var0) {
      if (var0 != null && var0.has("origin") && var0.has("axis") && var0.has("angle")) {
         JsonArray var1 = var0.getAsJsonArray("origin");
         return new RecoveredMoClass.Rotation(
            var1.get(0).getAsFloat() * 0.0625F,
            var1.get(1).getAsFloat() * 0.0625F,
            var1.get(2).getAsFloat() * 0.0625F,
            var0.get("axis").getAsString(),
            (float)Math.toRadians(var0.get("angle").getAsFloat())
         );
      } else {
         return RecoveredMoClass.Rotation.NONE;
      }
   }

   public static boolean shouldReplace(ItemStack var0) {
      if (var0 == null || var0.isEmpty() || !var0.is(ItemTags.SWORDS)) {
         return false;
      }

      if (CATALOG_PREVIEW.get() != null) {
         return true;
      }

      CosmeticsModule var1 = SkycoreClient.modules().get(CosmeticsModule.class).orElse(null);
      return var1 != null && var1.isEnabled() && !var1.selectedSwordModel().isBlank();
   }

   private static RecoveredMoClass.P rotate(float var0, float var1, float var2, float var3, float var4, float var5, RecoveredMoClass.Rotation var6) {
      if (var6 == RecoveredMoClass.Rotation.NONE) {
         return new RecoveredMoClass.P(var0, var1, var2, var3, var4, var5);
      }

      float var7 = var0 - var6.ox;
      float var8 = var1 - var6.oy;
      float var9 = var2 - var6.oz;
      float var10 = (float)Math.sin(var6.angle);
      float var11 = (float)Math.cos(var6.angle);
      float var12 = var0;
      float var13 = var1;
      float var14 = var2;
      float var15 = var3;
      float var16 = var4;
      float var17 = var5;
      switch (var6.axis) {
         case "x":
            var13 = var6.oy + var8 * var11 - var9 * var10;
            var14 = var6.oz + var8 * var10 + var9 * var11;
            var16 = var4 * var11 - var5 * var10;
            var17 = var4 * var10 + var5 * var11;
            break;
         case "y":
            var12 = var6.ox + var7 * var11 + var9 * var10;
            var14 = var6.oz - var7 * var10 + var9 * var11;
            var15 = var3 * var11 + var5 * var10;
            var17 = -var3 * var10 + var5 * var11;
            break;
         case "z":
            var12 = var6.ox + var7 * var11 - var8 * var10;
            var13 = var6.oy + var7 * var10 + var8 * var11;
            var15 = var3 * var11 - var4 * var10;
            var16 = var3 * var10 + var4 * var11;
      }

      return new RecoveredMoClass.P(var12, var13, var14, var15, var16, var17);
   }

   private static void bakeElement(JsonObject var0, List<RecoveredMoClass.Vertex> var1, String var2) {
      JsonArray var3 = var0.getAsJsonArray("from");
      JsonArray var4 = var0.getAsJsonArray("to");
      JsonObject var5 = var0.getAsJsonObject("faces");
      if (var3 != null && var4 != null && var5 != null) {
         float var6 = var3.get(0).getAsFloat() * 0.0625F;
         float var7 = var3.get(1).getAsFloat() * 0.0625F;
         float var8 = var3.get(2).getAsFloat() * 0.0625F;
         float var9 = var4.get(0).getAsFloat() * 0.0625F;
         float var10 = var4.get(1).getAsFloat() * 0.0625F;
         float var11 = var4.get(2).getAsFloat() * 0.0625F;
         RecoveredMoClass.Rotation var12 = readRotation(var0.getAsJsonObject("rotation"));
         addFace(var5, "north", var1, var12, var2, var9, var7, var8, var6, var7, var8, var6, var10, var8, var9, var10, var8, 0.0F, 0.0F, -1.0F);
         addFace(var5, "south", var1, var12, var2, var6, var7, var11, var9, var7, var11, var9, var10, var11, var6, var10, var11, 0.0F, 0.0F, 1.0F);
         addFace(var5, "west", var1, var12, var2, var6, var7, var8, var6, var7, var11, var6, var10, var11, var6, var10, var8, -1.0F, 0.0F, 0.0F);
         addFace(var5, "east", var1, var12, var2, var9, var7, var11, var9, var7, var8, var9, var10, var8, var9, var10, var11, 1.0F, 0.0F, 0.0F);
         addFace(var5, "up", var1, var12, var2, var6, var10, var11, var9, var10, var11, var9, var10, var8, var6, var10, var8, 0.0F, 1.0F, 0.0F);
         addFace(var5, "down", var1, var12, var2, var6, var7, var8, var9, var7, var8, var9, var7, var11, var6, var7, var11, 0.0F, -1.0F, 0.0F);
      }
   }

   private RecoveredMoClass() {
   }

   public static RecoveredMoClass.Argument selected(ItemDisplayContext var0) {
      RecoveredUwClass.SwordEntry var1 = CATALOG_PREVIEW.get();
      if (var1 != null) {
         return new RecoveredMoClass.Argument(var1.name(), var1.model(), var0);
      }

      CosmeticsModule var2 = SkycoreClient.modules().get(CosmeticsModule.class).orElse(null);
      return var2 != null && !var2.selectedSwordModel().isBlank() ? new RecoveredMoClass.Argument(var2.selectedSword(), var2.selectedSwordModel(), var0) : null;
   }

   private static Map<String, RecoveredMoClass.Display> readDisplays(JsonObject var0) {
      if (var0 == null) {
         return Map.of();
      }

      HashMap var1 = new HashMap();

      for (Entry var3 : var0.entrySet()) {
         if (((JsonElement)var3.getValue()).isJsonObject()) {
            JsonObject var4 = ((JsonElement)var3.getValue()).getAsJsonObject();
            var1.put(
               (String)var3.getKey(),
               new RecoveredMoClass.Display(
                  vec(var4.getAsJsonArray("rotation"), 0.0F), vec(var4.getAsJsonArray("translation"), 0.0F), vec(var4.getAsJsonArray("scale"), 1.0F)
               )
            );
         }
      }

      return Map.copyOf(var1);
   }

   public record Argument(String label, String modelName, ItemDisplayContext context) {
      public Argument {
      }
   }

   public record Display(Vector3f rotation, Vector3f translation, Vector3f scale) {
      public Display {
      }
   }

   public record Model(List<RecoveredMoClass.Vertex> vertices, Identifier texture, Map<String, RecoveredMoClass.Display> displays) {
      public Model {
      }

      public static RecoveredMoClass.Model empty() {
         return new RecoveredMoClass.Model(List.of(), null, Map.of());
      }
   }

   public record P(float x, float y, float z, float nx, float ny, float nz) {
      public P {
      }
   }

   public record Rotation(float ox, float oy, float oz, String axis, float angle) {
      public static final RecoveredMoClass.Rotation NONE = new RecoveredMoClass.Rotation(0.0F, 0.0F, 0.0F, "", 0.0F);

      public Rotation {
      }
   }

   public record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
      public Vertex {
      }
   }
}
