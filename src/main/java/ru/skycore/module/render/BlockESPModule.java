package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.AABB;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.NumberSetting;

public final class BlockESPModule extends Module {
   private final ModeSetSetting targets = this.add(
      new ModeSetSetting(
         "Targets", List.of("Player Heads", "Chests", "Minecarts", "Ender Chests"), Set.of("Player Heads", "Chests", "Minecarts", "Ender Chests")
      )
   );
   private final List<BlockPos> highlighted;
   private final NumberSetting range = this.add(new NumberSetting("Range", "", 24.0, 8.0, 100.0, 1.0, " blocks"));
   private int refreshTicks;

   public BlockESPModule() {
      super("BlockESP", "Highlights heads, chests and minecarts", Category.RENDER);
      this.highlighted = new ArrayList<>();
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null) {
         if (++this.refreshTicks >= 10) {
            this.refreshTicks = 0;
            this.highlighted.clear();
            double var2 = this.range.get() * this.range.get();
            BlockPos var4 = var1.player.blockPosition();
            int var5 = (int)Math.ceil(this.range.get() / 16.0) + 1;

            for (int var6 = (var4.getX() >> 4) - var5; var6 <= (var4.getX() >> 4) + var5; var6++) {
               for (int var7 = (var4.getZ() >> 4) - var5; var7 <= (var4.getZ() >> 4) + var5; var7++) {
                  if (var1.level.hasChunk(var6, var7)) {
                     for (BlockEntity var9 : var1.level.getChunk(var6, var7).getBlockEntities().values()) {
                        BlockPos var10 = var9.getBlockPos();
                        if (!(var1.player.distanceToSqr(var10.getX() + 0.5, var10.getY() + 0.5, var10.getZ() + 0.5) > var2)) {
                           Block var11 = var1.level.getBlockState(var10).getBlock();
                           if (this.targets.isSelected("Player Heads")
                                 && var9 instanceof SkullBlockEntity
                                 && (var11 == Blocks.PLAYER_HEAD || var11 == Blocks.PLAYER_WALL_HEAD)
                              || this.targets.isSelected("Chests") && var11 instanceof ChestBlock
                              || this.targets.isSelected("Ender Chests") && var11 == Blocks.ENDER_CHEST) {
                              this.highlighted.add(var10.immutable());
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.highlighted.clear();
         this.refreshTicks = 0;
      }
   }

   @Override
   public void onDisable() {
      this.highlighted.clear();
      this.refreshTicks = 0;
   }

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null) {
            int var2 = SkycoreClient.themes().accent() & 16777215;
            int var3 = 268435456 | var2;
            int var4 = 1879048192 | var2;
            RecoveredQlClass.beginFrame();

            for (BlockPos var6 : this.highlighted) {
               AABB var7 = new AABB(var6).inflate(0.002);
               RecoveredQlClass.addFilledBox(var7, var3);
               RecoveredQlClass.addScreenSpaceBoxOutline(var7, var4);
            }

            if (this.targets.isSelected("Minecarts")) {
               double var13 = this.range.get() * this.range.get();

               for (Entity var8 : var1.level.entitiesForRendering()) {
                  if (BuiltInRegistries.ENTITY_TYPE.getKey(var8.getType()).getPath().contains("minecart") && !(var8.distanceToSqr(var1.player) > var13)) {
                     AABB var9 = var8.getBoundingBox().inflate(0.02);
                     RecoveredQlClass.addFilledBox(var9, var3);
                     RecoveredQlClass.addScreenSpaceBoxOutline(var9, var4);
                  }
               }
            }

            RecoveredQlClass.endFrame();
         }
      }
   }
}
