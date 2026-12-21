package ru.skycore.module.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredMrClass;
import ru.skycore.recovered.RecoveredPsClass;
import ru.skycore.recovered.RecoveredQnClass;
import ru.skycore.setting.BooleanSetting;

public final class ImpulseModule extends Module {
   private long tick;
   private final BooleanSetting kill;
   private final WeakHashMap<LivingEntity, Integer> hits;
   private static final int MAX_WAVES = 8;
   public static final ImpulseModule INSTANCE = new ImpulseModule();
   private final Matrix4f inverse;
   private final BooleanSetting totem = this.add(new BooleanSetting("После тотема", true));
   private final ArrayList<ImpulseModule.Wave> waves;
   private static final int DURATION = 60;
   private static final int BUFFER_BYTES = 208;
   private GpuBuffer uniforms;

   public void lightItem(ItemEntityRenderState var1, float var2) {
      if (this.isEnabled() && !this.waves.isEmpty()) {
         double var3 = var1.y + var1.boundingBoxHeight * 0.5;
         if (!ItemPhysicsModule.INSTANCE.isEnabled()) {
            var3 += 0.1 + 0.1 * Math.sin(var1.ageInTicks / 10.0 + var1.bobOffset);
         }

         double var5 = 0.0;

         for (ImpulseModule.Wave var8 : this.waves) {
            double var9 = var8.center.distanceToSqr(var1.x, var3, var1.z);
            if (!(var9 > 4096.0)) {
               double var11 = Math.sqrt(var9);
               double var13 = ((float)(this.tick - var8.start) + var2) / 60.0F;
               double var15 = itemCrest(var11, var13);
               if (var8.totemPulse && var13 >= 0.16666666666666666) {
                  var15 = Math.max(var15, 0.8 * itemCrest(var11, var13 - 0.16666666666666666));
               }

               var5 = Math.max(var5, var15 * Math.clamp((1.0 - var13) * 10.0, 0.0, 1.0));
            }
         }

         if (var5 > 0.0) {
            var1.lightCoords = LightCoordsUtil.lightCoordsWithEmission(var1.lightCoords, (int)Math.round(15.0 * var5));
         }
      }
   }

   public void render(CameraRenderState var1, float var2) {
      if (this.isEnabled() && !this.waves.isEmpty()) {
         RenderTarget var3 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
         if (var3.getDepthTextureView() != null) {
            GpuDevice var4 = RenderSystem.getDevice();
            if (this.uniforms == null) {
               this.uniforms = var4.createBuffer(() -> "Impulse uniforms", 136, 208L);
            }

            Matrix4f var5 = RecoveredQnClass.levelProjectionCopy();
            if (var5 != null) {
               this.inverse.set(var5).mul(var1.viewRotationMatrix).invert();
               int var6 = SkycoreClient.themes().accent();
               MemoryStack var7 = MemoryStack.stackPush();

               try {
                  Std140Builder var8 = Std140Builder.onStack(var7, 208)
                     .putMat4f(this.inverse)
                     .putVec4(
                        (var6 >> 16 & 0xFF) / 255.0F, (var6 >> 8 & 0xFF) / 255.0F, (var6 & 0xFF) / 255.0F, var4.getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F
                     );

                  for (int var9 = 0; var9 < 8; var9++) {
                     if (var9 >= this.waves.size()) {
                        var8.putVec4(0.0F, 0.0F, 0.0F, -1.0F);
                     } else {
                        ImpulseModule.Wave var10 = this.waves.get(var9);
                        var8.putVec4(
                           (float)(var10.center.x - var1.pos.x),
                           (float)(var10.center.y - var1.pos.y),
                           (float)(var10.center.z - var1.pos.z),
                           (var10.totemPulse ? 2.0F : 0.0F) + ((float)(this.tick - var10.start) + var2) / 60.0F
                        );
                     }
                  }

                  var4.createCommandEncoder().writeToBuffer(this.uniforms.slice(), var8.get());
               } catch (Throwable var17) {
                  if (var7 != null) {
                     try {
                        var7.close();
                     } catch (Throwable var15) {
                        var17.addSuppressed(var15);
                     }
                  }

                  throw var17;
               }

               if (var7 != null) {
                  var7.close();
               }

               RenderPass var18 = var4.createCommandEncoder().createRenderPass(() -> "Impulse", var3.getColorTextureView(), Optional.empty());

               try {
                  var18.setPipeline(RecoveredPsClass.IMPULSE);
                  var18.setUniform("ImpulseUniforms", this.uniforms);
                  var18.bindTexture("DepthSampler", var3.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
                  var18.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
                  var18.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
               } catch (Throwable var13) {
                  if (var18 != null) {
                     try {
                        var18.close();
                     } catch (Throwable var11) {
                        var13.addSuppressed(var11);
                     }
                  }

                  throw var13;
               }

               if (var18 != null) {
                  var18.close();
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   public void entityEvent(ClientboundEntityEventPacket var1) {
      ClientLevel var2 = Minecraft.getInstance().level;
      if (this.isEnabled() && var2 != null && (var1.getEventId() == 35 || var1.getEventId() == 3) && var1.getEntity(var2) instanceof LivingEntity var3) {
         if (var1.getEventId() == 35 && var3 instanceof Player && this.totem.get()) {
            this.start(var3, true);
         }

         if (var1.getEventId() == 3 && this.hits.remove(var3) != null && this.kill.get()) {
            this.start(var3, false);
         }
      }
   }

   public void damage(ClientboundDamageEventPacket var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && this.kill.get()
         && var2.level != null
         && var2.player != null
         && var2.level.getEntity(var1.entityId()) instanceof LivingEntity var3
         && var3 != var2.player) {
         if (var1.getSource(var2.level).getEntity() == var2.player) {
            this.hits.put(var3, var3.tickCount);
         } else {
            this.hits.remove(var3);
         }
      }
   }

   private void start(LivingEntity var1, boolean var2) {
      if (this.waves.size() == 8) {
         this.waves.removeFirst();
      }

      this.waves.add(new ImpulseModule.Wave(var1.getBoundingBox().getCenter(), this.tick, var2));
   }

   private void clear() {
      this.hits.clear();
      this.waves.clear();
      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   private ImpulseModule() {
      super("Impulse", "Волна цвета темы после тотема или убийства", Category.RENDER);
      this.kill = this.add(new BooleanSetting("После убийства", true));
      this.hits = new WeakHashMap<>();
      this.waves = new ArrayList<>();
      this.inverse = new Matrix4f();
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.clear());
   }

   @Override
   public void onTick() {
      this.tick++;
      this.waves.removeIf(var1x -> this.tick - var1x.start >= 60L);
      if (!this.kill.get()) {
         this.hits.clear();
      }

      Iterator<Entry<LivingEntity, Integer>> var1 = this.hits.entrySet().iterator();

      while (var1.hasNext()) {
         Entry var2 = var1.next();
         LivingEntity var3 = (LivingEntity)var2.getKey();
         if (var3.isDeadOrDying()) {
            this.start(var3, false);
            var1.remove();
         } else if (var3.isRemoved() || var3.tickCount - (Integer)var2.getValue() > 100) {
            var1.remove();
         }
      }
   }

   private static double itemCrest(double var0, double var2) {
      double var4 = 64.0 * var2 * (0.6 + 0.4 * var2);
      double var6 = Math.clamp(1.0 - Math.abs(var0 - var4) / 3.0, 0.0, 1.0);
      return var6 * var6 * (3.0 - 2.0 * var6);
   }

   public record Wave(Vec3 center, long start, boolean totemPulse) {
      public Wave {
      }
   }
}
