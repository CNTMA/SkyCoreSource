package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;

public final class RecoveredMrClass {
   private static GpuBuffer buffer;
   private static int vertexCount;

   private static void ensure() {
      if (buffer == null) {
         ByteBufferBuilder var0 = ByteBufferBuilder.exactlySized(6 * DefaultVertexFormat.POSITION_TEX.getVertexSize());

         try {
            BufferBuilder var1 = new BufferBuilder(var0, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX);
            var1.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
            var1.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F);
            var1.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
            var1.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
            var1.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F);
            var1.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
            MeshData var2 = var1.buildOrThrow();

            try {
               vertexCount = var2.drawState().vertexCount();
               buffer = RenderSystem.getDevice().createBuffer(() -> "Skycore fullscreen quad", 32, var2.vertexBuffer());
            } catch (Throwable var7) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (var2 != null) {
               var2.close();
            }
         } catch (Throwable var8) {
            if (var0 != null) {
               try {
                  var0.close();
               } catch (Throwable var5) {
                  var8.addSuppressed(var5);
               }
            }

            throw var8;
         }

         if (var0 != null) {
            var0.close();
         }
      }
   }

   public static int vertexCount() {
      ensure();
      return vertexCount;
   }

   public static GpuBuffer buffer() {
      ensure();
      return buffer;
   }

   private RecoveredMrClass() {
   }
}
