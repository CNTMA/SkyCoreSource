package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;

public final class RecoveredPlClass implements AutoCloseable {
   private final MeshData mesh;
   private final ByteBufferBuilder allocator;

   public MeshData mesh() {
      return this.mesh;
   }

   @Override
   public void close() {
      try {
         this.mesh.close();
      } finally {
         this.allocator.close();
      }
   }

   private RecoveredPlClass(ByteBufferBuilder var1, MeshData var2) {
      this.allocator = var1;
      this.mesh = var2;
   }

   public static RecoveredPlClass build(int var0, PrimitiveTopology var1, VertexFormat var2, RecoveredPlClass.Writer var3) {
      ByteBufferBuilder var4 = ByteBufferBuilder.exactlySized(Math.max(1, var0));

      try {
         BufferBuilder var5 = new BufferBuilder(var4, var1, var2);
         var3.write(var5);
         MeshData var6 = var5.build();
         if (var6 == null) {
            var4.close();
            return null;
         } else {
            return new RecoveredPlClass(var4, var6);
         }
      } catch (Throwable var10) {
         var4.close();
         throw var10;
      }
   }

   @FunctionalInterface
   public interface Writer {
      void write(BufferBuilder var1);
   }
}
