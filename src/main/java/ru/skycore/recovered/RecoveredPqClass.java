package ru.skycore.recovered;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import java.nio.ByteBuffer;

public final class RecoveredPqClass implements AutoCloseable {
   private int capacity;
   private GpuBuffer buffer;
   private final String label;

   public GpuBuffer buffer() {
      return this.buffer;
   }

   public GpuBuffer upload(MeshData var1) {
      ByteBuffer var2 = var1.vertexBuffer();
      int var3 = var2.remaining();
      if (this.buffer == null || this.capacity < var3) {
         if (this.buffer != null) {
            this.buffer.close();
         }

         this.capacity = Math.max(var3, this.capacity == 0 ? var3 : this.capacity * 2);
         this.buffer = RenderSystem.getDevice().createBuffer(() -> this.label, 40, this.capacity);
      }

      RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(0L, var3), var2);
      return this.buffer;
   }

   @Override
   public void close() {
      if (this.buffer != null) {
         this.buffer.close();
         this.buffer = null;
         this.capacity = 0;
      }
   }

   public RecoveredPqClass(String var1) {
      this.label = var1;
   }
}
