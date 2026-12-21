package ru.skycore.recovered;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import ru.skycore.module.render.CS2KnifesModule;

public final class RecoveredMiClass implements SpecialModelRenderer<RecoveredMiClass.Argument> {
   private final Map<String, RecoveredMiClass.Mesh> meshes = new HashMap<>();
   public static final RecoveredMiClass INSTANCE = new RecoveredMiClass();
   private ResourceManager manager;
   private final Set<Identifier> textures = new HashSet<>();

   public RecoveredMiClass.Argument extractArgument(ItemStack var1) {
      return this.prepare(var1, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
   }

   public void submit(RecoveredMiClass.Argument var1, PoseStack var2, SubmitNodeCollector var3, int var4, int var5, boolean var6, int var7) {
      if (var1 != null) {
         float[] var8 = var1.mesh().vertices();
         int[] var9 = var1.mesh().triangles();
         var3.submitCustomGeometry(
            var2,
            RenderTypes.entityCutout(var1.texture()),
            (var4xx, var5xx) -> {
               for (byte var6x = 0; var6x < var9.length; var6x = (byte)(var6x + 3)) {
                  for (int var7x = 0; var7x < 4; var7x++) {
                     int var8x = var9[var6x + Math.min(var7x, 2)] * 8;
                     var5xx.addVertex(var4xx, var8[var8x], var8[var8x + 1], var8[var8x + 2])
                        .setColor(1.0F, 1.0F, 1.0F, 1.0F)
                        .setUv(var8[var8x + 3], var8[var8x + 4])
                        .setOverlay(var5)
                        .setLight(var4)
                        .setNormal(var4xx, var8[var8x + 5], var8[var8x + 6], var8[var8x + 7]);
                  }
               }
            }
         );
      }
   }

   public RecoveredMiClass.Argument prepare(ItemStack var1, ItemDisplayContext var2) {
      CS2KnifesModule var3 = CS2KnifesModule.INSTANCE;
      if (var3.isEnabled()
         && var1 != null
         && !var1.isEmpty()
         && var1.is(ItemTags.SWORDS)
         && (var2 == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || var2 == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)) {
         ResourceManager var4 = Minecraft.getInstance().getResourceManager();
         if (var4 != this.manager) {
            this.manager = var4;
            this.meshes.clear();
            this.textures.clear();
         }

         CS2KnifesModule.Knife var5 = var3.selected();
         String var6 = var5.model();
         if (var6.equals("push") && var2 == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            var6 = "push_left";
         }

         RecoveredMiClass.Mesh var7 = this.meshes.get(var6);
         if (var7 == null) {
            var7 = this.load(var6);
            if (var7 == null) {
               return null;
            }

            this.meshes.put(var6, var7);
         }

         Identifier var8 = Identifier.parse("skycore:textures/cs2knives/" + var5.texture() + ".png");
         if (!this.textures.contains(var8)) {
            if (this.manager.getResource(var8).isEmpty()) {
               return null;
            }

            this.textures.add(var8);
         }

         return new RecoveredMiClass.Argument(var7, var8, var2);
      } else {
         return null;
      }
   }

   public void getExtents(Consumer<Vector3fc> var1) {
      var1.accept(new Vector3f(-1.5F));
      var1.accept(new Vector3f(1.5F));
   }

   public void setupLayer(LayerRenderState var1, RecoveredMiClass.Argument var2) {
      var1.setItemTransform(new ItemTransform(new Vector3f(0.0F, -90.0F, 25.0F), new Vector3f(0.070625F, 0.2F, 0.070625F), new Vector3f(0.85F)));
      var1.setupSpecialModel(this, var2);
   }

   private RecoveredMiClass.Mesh load(String var1) {
      Identifier var2 = Identifier.parse("skycore:cs2knives/meshes/" + var1 + ".bin");
      Optional<Resource> var3 = this.manager.getResource(var2);
      if (var3.isEmpty()) {
         return null;
      }

      try (DataInputStream var4 = new DataInputStream(new BufferedInputStream(var3.get().open()))) {
         if (var4.readInt() != 1129525835) {
            return null;
         }

         int var5 = var4.readInt();
         int var6 = var4.readInt();
         if (var5 > 0 && var5 <= 100000 && var6 > 0 && var6 <= 300000 && var6 % 3 == 0) {
            float[] var19 = new float[var5 * 8];
            int[] var8 = new int[var6];

            for (int var9 = 0; var9 < var19.length; var9++) {
               var19[var9] = var4.readFloat();
               if (!Float.isFinite(var19[var9])) {
                  return null;
               }
            }

            for (int var20 = 0; var20 < var6; var20++) {
               int var22 = var4.readInt();
               if (var22 < 0 || var22 >= var5) {
                  return null;
               }

               var8[var20] = var22;
            }

            return new RecoveredMiClass.Mesh(var19, var8);
         } else {
            return null;
         }
      } catch (IOException | RuntimeException var17) {
         return null;
      }
   }

   private RecoveredMiClass() {
   }

   public record Argument(RecoveredMiClass.Mesh mesh, Identifier texture, ItemDisplayContext context) {
      public Argument {
      }
   }

   public record Mesh(float[] vertices, int[] triangles) {
      public Mesh {
      }
   }
}
