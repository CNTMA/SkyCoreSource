package ru.skycore.recovered;

import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.skycore.mixin.LivingEntityMixin_p;

public class RecoveredEpClass {
   private static final double field92 = -0.1;
   private static final double field152 = 180.0;
   private static final double field121 = 0.2;
   private static final float field110 = (float) (Math.PI / 180.0);
   private static final double field85 = 4.0;
   private static final double field64 = 0.06;
   private static final float field71 = 0.5F;
   private static final double field91 = 0.75;
   private static final double field94 = 3.2;
   private static final float field60 = 0.98F;
   private static final float field72 = 0.54600006F;
   private static final float field68 = 0.9F;
   private final Object2DoubleMap<TagKey<Fluid>> field51;
   public final Player player;
   public int field42;
   public float field38;
   private static final double field95 = 0.1;
   private static final double field65 = 0.1;
   private static final double field132 = 0.5;
   private static final double field102 = 0.05;
   public float field41;
   private static final double field66 = 0.08;
   private final HashSet<TagKey<Fluid>> field52;
   private static final double field137 = 0.5000001;
   public boolean field45;
   private static final double field78 = 0.6;
   private static final double field133 = 0.5;
   private static final double field143 = 0.001;
   private static final double field83 = 0.5;
   private static final float field114 = 0.1F;
   private static final double field125 = -0.15F;
   private static final double field103 = 0.2;
   private static final float field80 = 0.02F;
   private static final double field151 = Math.PI;
   private static final float field73 = 3.0F;
   private static final double field118 = 0.3;
   private static final double field144 = 0.4;
   public Vec3 velocity;
   private static final double field131 = -0.5;
   private static final double field62 = -0.2;
   private static final double field76 = 0.2;
   public Vec3 position;
   private static final double field130 = -0.5;
   private static final double field129 = -0.5;
   public AABB box;
   private static final double field119 = 1.8;
   private static final double field87 = 0.3;
   private static final double field82 = 0.8;
   private static final double field147 = 0.0045;
   private static final double field115 = 1.0E-7;
   private static final double field127 = -0.15F;
   private static final double field120 = 0.3;
   private static final double field77 = 0.8;
   private static final double field136 = 0.04F;
   private static final double field84 = 0.5;
   private static final double field148 = 0.0045;
   public boolean field47;
   private static final float field88 = (float) (Math.PI / 180.0);
   private static final double field146 = 0.003;
   private static final float field70 = 0.02F;
   private static final float field109 = (float) (Math.PI / 180.0);
   public boolean field49;
   private static final double field122 = 0.2;
   private static final double field67 = 0.01;
   private static final double field124 = 0.15F;
   private static final double field57 = 0.003;
   private static final float field101 = 0.91F;
   private static final double field90 = -1.0;
   private static final double field107 = 0.2;
   private static final double field126 = 0.15F;
   public float field39;
   private static final double field59 = 0.003;
   public float field34 = Float.NaN;
   private static final double field89 = 0.4;
   private static final float field112 = 0.02F;
   private static final float field69 = 0.8F;
   public boolean field48;
   private static final double field117 = -0.3;
   public boolean field43;
   private static final double field81 = 0.5;
   public boolean field40;
   private static final double field138 = 0.4;
   private static final double field86 = 0.6;
   private static final double field58 = 0.003;
   public boolean field46;
   private static final double field106 = 0.6;
   private static final float field74 = 3.0F;
   private static final double field63 = 0.085;
   private static final double field79 = 0.3;
   private static final double field142 = 0.11111111F;
   public boolean field50;
   private static final double field97 = 0.99;
   private int field53 = 0;
   public final RecoveredEqClass input;
   private boolean field54 = false;
   private static final float field100 = 0.91F;
   private static final double field139 = 0.4;
   private static final double field140 = 0.014;
   private static final double field145 = 0.003;
   private static final float field111 = 0.21600002F;
   private static final double field108 = 1.0E-7;
   private static final double field123 = -0.15F;
   private static final float field61 = 0.98F;
   private static final double field105 = 0.98F;
   private static final double field56 = -70.0;
   private static final double field150 = 180.0;
   private static final double field98 = 0.98;
   private static final float field141 = 0.8F;
   private static final float field113 = 0.006F;
   private static final double field128 = 0.05;
   private static final double field149 = Math.PI;
   private static final double field99 = 0.99;
   private static final float field134 = 0.42F;
   private static final double field93 = 0.04;
   private static final double field55 = -70.0;
   public boolean field44;
   private static final double field104 = -0.1;
   private static final double field116 = -0.3;
   private static final double field96 = 0.1;
   private static final float field135 = 0.1F;
   private static final float field75 = 0.96F;

   private Vec3 method84(float var1, float var2) {
      float var3 = (float)(var1 * Math.PI / 180.0);
      float var4 = (float)(-var2 * Math.PI / 180.0);
      float var5 = Mth.cos(var4);
      float var6 = Mth.sin(var4);
      float var7 = Mth.cos(var3);
      float var8 = Mth.sin(var3);
      return new Vec3(var6 * var7, -var8, var5 * var7);
   }

   private boolean method43() {
      AABB var1 = this.box.inflate(1.0);
      int var2 = Mth.floor(var1.minX);
      int var3 = Mth.ceil(var1.maxX);
      int var4 = Mth.floor(var1.minZ);
      int var5 = Mth.ceil(var1.maxZ);
      return !this.player.level().hasChunksAt(var2, var4, var3, var5);
   }

   private float method45() {
      return 0.42F * this.method53() + this.method92();
   }

   public boolean method48() {
      return this.field51.getDouble(FluidTags.LAVA) > 0.0;
   }

   public RecoveredEpClass method64() {
      return new RecoveredEpClass(
         this.player,
         this.input,
         this.position,
         this.velocity,
         this.box,
         this.field38,
         this.field39,
         this.field40,
         this.field41,
         this.field42,
         this.field43,
         this.field44,
         this.field45,
         this.field46,
         this.field47,
         this.field48,
         this.field49,
         this.field50,
         new Object2DoubleArrayMap(this.field51),
         new HashSet<>(this.field52)
      );
   }

   public static RecoveredEpClass method89(int var0) {
      RecoveredEpClass var1 = method46(RecoveredEqClass.from(Minecraft.getInstance().player.input.keyPresses));

      for (int var2 = 0; var2 < var0; var2++) {
         var1.tick();
      }

      return var1;
   }

   private static Object2DoubleMap method61(Player var0) {
      Object2DoubleArrayMap var1 = new Object2DoubleArrayMap();
      double var2 = var0.getFluidHeight(FluidTags.WATER);
      if (var2 > 0.0) {
         var1.put(FluidTags.WATER, var2);
      }

      double var4 = var0.getFluidHeight(FluidTags.LAVA);
      if (var4 > 0.0) {
         var1.put(FluidTags.LAVA, var4);
      }

      return var1;
   }

   private float method81() {
      return Float.isNaN(this.field34) ? 0.1F : this.field34;
   }

   private boolean method59(BlockPos var1, BlockState var2) {
      if (!(Boolean)var2.getValue(TrapDoorBlock.OPEN)) {
         return false;
      }

      BlockState var3 = this.player.level().getBlockState(var1.below());
      return var3.is(Blocks.LADDER) && ((Direction)var3.getValue(LadderBlock.FACING)).equals(var2.getValue(TrapDoorBlock.FACING));
   }

   private float method92() {
      if (this.method40(MobEffects.JUMP_BOOST)) {
         MobEffectInstance var1 = this.method57(MobEffects.JUMP_BOOST);
         return 0.1F * (var1.getAmplifier() + 1);
      } else {
         return 0.0F;
      }
   }

   private Vec3 method66(Vec3 var1, float var2) {
      this.method90(this.method94(var2), var1);
      this.velocity = this.method42(this.velocity);
      this.method50(this.velocity);
      Vec3 var3 = this.velocity;
      BlockPos var4 = this.method60(this.position);
      BlockState var5 = this.method70(var4);
      if ((this.field46 || this.field43)
         && (this.method68() || var5 != null && var5.is(Blocks.POWDER_SNOW) && PowderSnowBlock.canEntityWalkOnPowderSnow(this.player))) {
         var3 = new Vec3(var3.x, 0.2, var3.z);
      }

      return var3;
   }

   private void method80() {
      this.field50 = this.field52.contains(FluidTags.WATER);
      this.field52.clear();
      double var1 = this.method54() - 0.11111111F;
      if (!(this.player.getVehicle() instanceof Boat var4 && !var4.isUnderWater() && var4.getBoundingBox().maxY >= var1 && var4.getBoundingBox().minY <= var1)) {
         BlockPos var11 = BlockPos.containing(this.position.x, var1, this.position.z);
         FluidState var5 = this.player.level().getFluidState(var11);
         double var6 = var11.getY() + var5.getHeight(this.player.level(), var11);
         if (var6 > var1) {
            this.field52.addAll(var5.typeHolder().tags().toList());
         }
      }
   }

   public double method47(Holder var1) {
      return this.player.getAttributes().getValue(var1);
   }

   private static HashSet method87(Player var0) {
      HashSet var1 = new HashSet();
      if (var0.isEyeInFluid(FluidTags.WATER)) {
         var1.add(FluidTags.WATER);
      }

      if (var0.isEyeInFluid(FluidTags.LAVA)) {
         var1.add(FluidTags.LAVA);
      }

      return var1;
   }

   public static RecoveredEpClass predict(Player var0, int var1) {
      RecoveredEpClass var2 = method56(var0, RecoveredEqClass.infer(var0));

      for (int var3 = 0; var3 < var1; var3++) {
         var2.tick();
      }

      return var2;
   }

   private Vec3 method74(Vec3 var1, float var2, float var3) {
      double var4 = var1.lengthSqr();
      if (var4 < 1.0E-7) {
         return Vec3.ZERO;
      }

      Vec3 var6 = (var4 > 1.0 ? var1.normalize() : var1).scale(var2);
      float var7 = Mth.sin(var3 * (float) (Math.PI / 180.0));
      float var8 = Mth.cos(var3 * (float) (Math.PI / 180.0));
      return new Vec3(var6.x * var8 - var6.z * var7, var6.y, var6.z * var8 + var6.x * var7);
   }

   private double method65() {
      return this.player.getEyeHeight() < 0.4 ? 0.0 : 0.4;
   }

   public boolean method51() {
      return this.input.buttons.shift() || this.input.field20;
   }

   private BlockPos method73() {
      return BlockPos.containing(this.position.x, this.box.minY - 0.5000001, this.position.z);
   }

   private boolean method52() {
      return this.input.forward <= 0.0F || this.input.buttons.shift() || this.field46 || this.method55() && !this.method96();
   }

   public RecoveredEpClass(
      Player var1,
      RecoveredEqClass var2,
      Vec3 var3,
      Vec3 var4,
      AABB var5,
      float var6,
      float var7,
      boolean var8,
      float var9,
      int var10,
      boolean var11,
      boolean var12,
      boolean var13,
      boolean var14,
      boolean var15,
      boolean var16,
      boolean var17,
      boolean var18,
      Object2DoubleMap var19,
      HashSet var20
   ) {
      this.player = var1;
      this.input = var2;
      this.position = var3;
      this.velocity = var4;
      this.box = var5;
      this.field38 = var6;
      this.field39 = var7;
      this.field40 = var8;
      this.field41 = var9;
      this.field42 = var10;
      this.field43 = var11;
      this.field44 = var12;
      this.field45 = var13;
      this.field46 = var14;
      this.field47 = var15;
      this.field48 = var16;
      this.field49 = var17;
      this.field50 = var18;
      this.field51 = var19;
      this.field52 = var20;
   }

   public static boolean method97(int var0) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.input != null && var0 > 0) {
         RecoveredEpClass var1 = method46(RecoveredEqClass.from(Minecraft.getInstance().player.input.keyPresses));
         if (!var1.field40) {
            return true;
         }

         for (int var2 = 0; var2 < var0; var2++) {
            var1.tick();
            if (!var1.field40) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public Vec3 method79() {
      return this.player.position();
   }

   private boolean method41() {
      return this.input.buttons.sprint()
         && this.input.forward > 0.8F
         && !this.input.buttons.shift()
         && !this.field46
         && !this.player.isUsingItem()
         && !this.player.isPassenger()
         && (!this.method55() || this.method96());
   }

   private void method76(TagKey var1) {
      this.velocity = this.velocity.add(0.0, 0.04F, 0.0);
   }

   private float method94(float var1) {
      return this.field45 ? this.method81() * (0.21600002F / (var1 * var1 * var1)) : this.method77();
   }

   public void method85() {
      this.velocity = this.velocity.add(0.0, this.method45() - this.velocity.y, 0.0);
      if (this.method44()) {
         float var1 = (float)Math.toRadians(this.field38);
         this.velocity = this.velocity.add(-Mth.sin(var1) * 0.2, 0.0, Mth.cos(var1) * 0.2);
      }
   }

   private void method86() {
      this.field41 = 0.0F;
   }

   private boolean method88(TagKey var1, double var2) {
      if (this.method43()) {
         return false;
      }

      AABB var4 = this.box.deflate(0.001);
      int var5 = Mth.floor(var4.minX);
      int var6 = Mth.ceil(var4.maxX);
      int var7 = Mth.floor(var4.minY);
      int var8 = Mth.ceil(var4.maxY);
      int var9 = Mth.floor(var4.minZ);
      int var10 = Mth.ceil(var4.maxZ);
      double var11 = 0.0;
      byte var14 = 0;
      Vec3 var15 = Vec3.ZERO;
      int var16 = 0;
      MutableBlockPos var17 = new MutableBlockPos();

      for (int var18 = var5; var18 < var6; var18++) {
         for (int var19 = var7; var19 < var8; var19++) {
            for (int var20 = var9; var20 < var10; var20++) {
               var17.set(var18, var19, var20);
               FluidState var21 = this.player.level().getFluidState(var17);
               if (var21.is(var1)) {
                  double var22 = var19 + var21.getHeight(this.player.level(), var17);
                  if (var22 >= var4.minY) {
                     var14 = 1;
                     var11 = Math.max(var22 - var4.minY, var11);
                     Vec3 var24 = var21.getFlow(this.player.level(), var17);
                     if (var11 < 0.4) {
                        var24 = var24.scale(var11);
                     }

                     var15 = var15.add(var24);
                     var16++;
                  }
               }
            }
         }
      }

      if (var15.length() > 0.0) {
         if (var16 > 0) {
            var15 = var15.scale(1.0 / var16);
         }

         var15 = var15.scale(var2);
         if (Math.abs(this.velocity.x) < 0.003 && Math.abs(this.velocity.z) < 0.003 && var15.length() < 0.0045) {
            var15 = var15.normalize().scale(0.0045);
         }

         this.velocity = this.velocity.add(var15);
      }

      this.field51.put(var1, var11);
      return var14 != 0;
   }

   private Vec3 method75(Vec3 var1) {
      AABB var2 = new AABB(-0.3, 0.0, -0.3, 0.3, 1.8, 0.3).move(this.position);
      List<VoxelShape> var3 = Collections.emptyList();
      Vec3 var4;
      if (var1.lengthSqr() == 0.0) {
         var4 = var1;
      } else {
         var4 = Entity.collideBoundingBox(this.player, var1, var2, this.player.level(), var3);
      }

      int var5 = var1.x != var4.x ? 1 : 0;
      int var6 = var1.y != var4.y ? 1 : 0;
      int var7 = var1.z != var4.z ? 1 : 0;
      int var8 = this.field45 || var6 != 0 && var1.y < 0.0 ? 1 : 0;
      if (this.player.maxUpStep() > 0.0F && var8 != 0 && (var5 != 0 || var7 != 0)) {
         Vec3 var9 = Entity.collideBoundingBox(this.player, new Vec3(var1.x, this.player.maxUpStep(), var1.z), var2, this.player.level(), var3);
         Vec3 var10 = Entity.collideBoundingBox(
            this.player, new Vec3(0.0, this.player.maxUpStep(), 0.0), var2.expandTowards(var1.x, 0.0, var1.z), this.player.level(), var3
         );
         Vec3 var11 = Entity.collideBoundingBox(this.player, new Vec3(var1.x, 0.0, var1.z), var2.move(var10), this.player.level(), var3).add(var10);
         if (var10.y < this.player.maxUpStep() && var11.horizontalDistanceSqr() > var9.horizontalDistanceSqr()) {
            var9 = var11;
         }

         if (var9.horizontalDistanceSqr() > var4.horizontalDistanceSqr()) {
            return var9.add(Entity.collideBoundingBox(this.player, new Vec3(0.0, -var9.y + var1.y, 0.0), var2.move(var9), this.player.level(), var3));
         }
      }

      return var4;
   }

   private Vec3 method71(Vec3 var1) {
      if (var1.y <= 0.0 && this.method82()) {
         double var2 = var1.x;
         double var4 = var1.z;

         double var6;
         for (var6 = 0.05; var2 != 0.0 && this.player.level().noCollision(this.player, this.box.move(var2, -0.5, 0.0)); var2 += var2 > 0.0 ? -var6 : var6) {
            if (var2 < var6 && var2 >= -var6) {
               var2 = 0.0;
               break;
            }
         }

         while (var4 != 0.0 && this.player.level().noCollision(this.player, this.box.move(0.0, -0.5, var4))) {
            if (var4 < var6 && var4 >= -var6) {
               var4 = 0.0;
               break;
            }

            var4 += var4 > 0.0 ? -var6 : var6;
         }

         while (var2 != 0.0 && var4 != 0.0 && this.player.level().noCollision(this.player, this.box.move(var2, -0.5, var4))) {
            var2 = var2 < var6 && var2 >= -var6 ? 0.0 : (var2 > 0.0 ? var2 - var6 : var2 + var6);
            if (var4 < var6 && var4 >= -var6) {
               var4 = 0.0;
               break;
            }

            var4 += var4 > 0.0 ? -var6 : var6;
         }

         if (var1.x != var2 || var1.z != var4) {
            this.field54 = true;
         }

         if (this.method51()) {
            var1 = new Vec3(var2, var1.y, var4);
         }
      }

      return var1;
   }

   private boolean method67(double var1, double var3, double var5) {
      return this.method63(this.box.move(var1, var3, var5));
   }

   private Vec3 method42(Vec3 var1) {
      if (!this.method68()) {
         return var1;
      }

      this.method86();
      double var2 = Mth.clamp(var1.x, -0.15F, 0.15F);
      double var4 = Mth.clamp(var1.z, -0.15F, 0.15F);
      double var6 = Math.max(var1.y, -0.15F);
      if (var6 < 0.0 && !this.method70(this.method60(this.position)).is(Blocks.SCAFFOLDING) && this.player.isSuppressingSlidingDownLadder()) {
         var6 = 0.0;
      }

      return new Vec3(var2, var6, var4);
   }

   private double method54() {
      return this.position.y + this.player.getEyeHeight();
   }

   private boolean method44() {
      return this.field40;
   }

   private void method69(Vec3 var1) {
      if (this.field49 && !this.player.isPassenger()) {
         double var2 = this.method83().y;
         double var4 = var2 < -0.2 ? 0.085 : 0.06;
         BlockPos var6 = new BlockPos(Mth.floor(this.position.x), Mth.floor(this.position.y + 1.0 - 0.1), Mth.floor(this.position.z));
         if (var2 <= 0.0 || this.input.buttons.jump() || !this.player.level().getBlockState(var6).getFluidState().isEmpty()) {
            this.velocity = this.velocity.add(0.0, (var2 - this.velocity.y) * var4, 0.0);
         }
      }

      double var19 = this.velocity.y;
      double var20 = 0.08;
      int var21 = this.velocity.y <= 0.0 ? 1 : 0;
      if (this.velocity.y <= 0.0 && this.method40(MobEffects.SLOW_FALLING)) {
         var20 = 0.01;
         this.method86();
      }

      if (this.method55() && this.player.isAffectedByFluids()) {
         double var25 = this.position.y;
         float var28 = this.method44() ? 0.9F : 0.8F;
         float var30 = 0.02F;
         float var31 = (float)this.method47(Attributes.WATER_MOVEMENT_EFFICIENCY);
         if (!this.field45) {
            var31 *= 0.5F;
         }

         if (var31 > 0.0F) {
            var28 += (0.54600006F - var28) * var31 / 3.0F;
            var30 += (this.method81() - var30) * var31 / 3.0F;
         }

         if (this.method40(MobEffects.DOLPHINS_GRACE)) {
            var28 = 0.96F;
         }

         this.method90(var30, var1);
         this.method50(this.velocity);
         Vec3 var32 = this.velocity;
         if (this.field46 && this.method68()) {
            var32 = new Vec3(var32.x, 0.2, var32.z);
         }

         this.velocity = var32.multiply(var28, 0.8, var28);
         Vec3 var33 = this.player.getFluidFallingAdjustedMovement(var20, var21 != 0, this.velocity);
         this.velocity = var33;
         if (this.field46 && this.method67(var33.x, var33.y + 0.6 - this.position.y + var25, var33.z)) {
            this.velocity = new Vec3(var33.x, 0.3, var33.z);
         }
      } else if (this.method48() && this.player.isAffectedByFluids()) {
         double var24 = this.position.y;
         this.method90(0.02F, var1);
         this.method50(this.velocity);
         if (this.method95(FluidTags.LAVA) <= this.method65()) {
            this.velocity = this.velocity.multiply(0.5, 0.8, 0.5);
            this.velocity = this.player.getFluidFallingAdjustedMovement(var20, var21 != 0, this.velocity);
         } else {
            this.velocity = this.velocity.scale(0.5);
         }

         if (!this.player.isNoGravity()) {
            this.velocity = this.velocity.add(0.0, -var20 / 4.0, 0.0);
         }

         if (this.field46 && this.method67(this.velocity.x, this.velocity.y + 0.6 - this.position.y + var24, this.velocity.z)) {
            this.velocity = new Vec3(this.velocity.x, 0.3, this.velocity.z);
         }
      } else if (this.field44) {
         Vec3 var7 = this.velocity;
         Vec3 var8 = this.method83();
         float var9 = this.field39 * (float) (Math.PI / 180.0);
         double var10 = Math.sqrt(var8.x * var8.x + var8.z * var8.z);
         double var12 = this.velocity.horizontalDistance();
         double var14 = var8.length();
         float var16 = Mth.cos(var9);
         var16 = (float)((double)var16 * var16 * Math.min(1.0, var14 / 0.4));
         var7 = this.velocity.add(0.0, var20 * (-1.0 + var16 * 0.75), 0.0);
         if (var7.y < 0.0 && var10 > 0.0) {
            double var17 = var7.y * -0.1 * var16;
            var7 = var7.add(var8.x * var17 / var10, var17, var8.z * var17 / var10);
         }

         if (var9 < 0.0F && var10 > 0.0) {
            double var35 = var12 * -Mth.sin(var9) * 0.04;
            var7 = var7.add(-var8.x * var35 / var10, var35 * 3.2, -var8.z * var35 / var10);
         }

         if (var10 > 0.0) {
            var7 = var7.add((var8.x / var10 * var12 - var7.x) * 0.1, 0.0, (var8.z / var10 * var12 - var7.z) * 0.1);
         }

         this.velocity = var7.multiply(0.99, 0.98, 0.99);
         this.method50(this.velocity);
      } else {
         BlockPos var23 = this.method73();
         float var26 = this.player.level().getBlockState(var23).getBlock().getFriction();
         float var27 = this.field45 ? var26 * 0.91F : 0.91F;
         Vec3 var29 = this.method66(var1, var26);
         double var11 = var29.y;
         if (this.method40(MobEffects.LEVITATION)) {
            MobEffectInstance var13 = this.method57(MobEffects.LEVITATION);
            if (var13 != null) {
               var11 += (0.05 * (var13.getAmplifier() + 1) - var29.y) * 0.2;
            }
         } else if (this.player.level().isClientSide() && !this.player.level().isLoaded(var23)) {
            var11 = this.position.y > this.player.level().getMaxY() ? -0.1 : 0.0;
         } else if (!this.player.isNoGravity()) {
            var11 -= var20;
         }

         if (this.player.shouldDiscardFriction()) {
            this.velocity = new Vec3(var29.x, var11, var29.z);
         } else {
            this.velocity = new Vec3(var29.x * var27, var11 * 0.98F, var29.z * var27);
         }
      }

      if (this.player.getAbilities().flying && !this.player.isPassenger()) {
         this.velocity = new Vec3(this.velocity.x, var19 * 0.6, this.velocity.z);
         this.method86();
      }
   }

   private void method50(Vec3 var1) {
      Vec3 var2 = this.method71(var1);
      Vec3 var3 = this.method75(var2);
      if (var3.lengthSqr() > 1.0E-7) {
         this.position = this.position.add(var3);
         this.box = this.player.getDimensions(this.player.getPose()).makeBoundingBox(this.position);
      }

      int var4 = !Mth.equal(var1.x, var3.x) ? 1 : 0;
      int var5 = !Mth.equal(var1.z, var3.z) ? 1 : 0;
      this.field46 = var4 != 0 || var5 != 0;
      this.field47 = var1.y != var3.y;
      this.field45 = this.field47 && var1.y < 0.0;
      if (!this.method55()) {
         this.method72();
      }

      if (this.field45) {
         this.method86();
      } else if (var1.y < 0.0) {
         this.field41 = this.field41 - (float)var1.y;
      }

      Vec3 var6 = this.velocity;
      if (this.field46 || this.field47) {
         this.velocity = new Vec3(var4 != 0 ? 0.0 : var6.x, this.field45 ? 0.0 : var6.y, var5 != 0 ? 0.0 : var6.z);
      }
   }

   public boolean method68() {
      BlockPos var1 = this.method60(this.position);
      BlockState var2 = this.method70(var1);
      return var2.is(BlockTags.CLIMBABLE) ? true : var2.getBlock() instanceof TrapDoorBlock && this.method59(var1, var2);
   }

   public static RecoveredEpClass method56(Player var0, RecoveredEqClass var1) {
      return new RecoveredEpClass(
         var0,
         var1,
         var0.position(),
         var0.position().subtract(new Vec3(var0.xo, var0.yo, var0.zo)),
         var0.getBoundingBox(),
         var0.getYRot(),
         var0.getXRot(),
         var0.isSprinting(),
         (float)var0.fallDistance,
         ((LivingEntityMixin_p)var0).skycore$getNoJumpDelay(),
         ((LivingEntityMixin_p)var0).skycore$isJumping(),
         var0.isFallFlying(),
         var0.onGround(),
         var0.horizontalCollision,
         var0.verticalCollision,
         var0.isInWater(),
         var0.isSwimming(),
         var0.isUnderWater(),
         method61(var0),
         method87(var0)
      );
   }

   private float method53() {
      float var1 = 0.0F;
      Block var2 = this.method70(this.method60(this.position)).getBlock();
      if (var2 != null) {
         var1 = var2.getJumpFactor();
      }

      float var3 = 0.0F;
      Block var4 = this.method70(this.method73()).getBlock();
      if (var4 != null) {
         var3 = var4.getJumpFactor();
      }

      return var1 == 1.0F ? var3 : var1;
   }

   private double method95(TagKey var1) {
      return this.field51.getDouble(var1);
   }

   public static boolean method49(int var0) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.input != null) {
         RecoveredEpClass var1 = method46(RecoveredEqClass.from(Minecraft.getInstance().player.input.keyPresses));
         Input var2 = var1.input.buttons;
         var1.input.buttons = new Input(false, false, false, false, var2.jump(), var2.shift(), false);

         for (int var3 = 0; var3 < var0; var3++) {
            var1.tick();
         }

         return var1.field40;
      } else {
         return false;
      }
   }

   public static RecoveredEpClass method46(RecoveredEqClass var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      return new RecoveredEpClass(
         var1,
         var0,
         var1.position(),
         var1.getDeltaMovement(),
         var1.getBoundingBox(),
         var1.getYRot(),
         var1.getXRot(),
         var1.isSprinting(),
         (float)var1.fallDistance,
         ((LivingEntityMixin_p)var1).skycore$getNoJumpDelay(),
         ((LivingEntityMixin_p)var1).skycore$isJumping(),
         var1.isFallFlying(),
         var1.onGround(),
         var1.horizontalCollision,
         var1.verticalCollision,
         var1.isInWater(),
         var1.isSwimming(),
         var1.isUnderWater(),
         method61(var1),
         method87(var1)
      );
   }

   public BlockState method70(BlockPos var1) {
      return this.player.level().getBlockState(var1);
   }

   public boolean method96() {
      return this.field50 && this.method55();
   }

   private void method72() {
      if (this.player.getVehicle() instanceof Boat) {
         Boat var1 = (Boat)this.player.getVehicle();
         if (!var1.isUnderWater()) {
            this.field48 = false;
            return;
         }
      }

      if (this.method88(FluidTags.WATER, 0.014)) {
         this.method86();
         this.field48 = true;
      } else {
         this.field48 = false;
      }
   }

   public void tick() {
      this.field53++;
      this.field54 = false;
      if (!(this.position.y <= -70.0)) {
         this.input.tick();
         this.method72();
         this.method80();
         this.method91();
         this.method93();
         if (this.field42 > 0) {
            this.field42--;
         }

         this.field43 = this.input.buttons.jump();
         double var1 = this.velocity.x;
         double var3 = this.velocity.y;
         double var5 = this.velocity.z;
         if (Math.abs(this.velocity.x) < 0.003) {
            var1 = 0.0;
         }

         if (Math.abs(this.velocity.y) < 0.003) {
            var3 = 0.0;
         }

         if (Math.abs(this.velocity.z) < 0.003) {
            var5 = 0.0;
         }

         if (this.field45) {
            this.field44 = false;
         }

         this.velocity = new Vec3(var1, var3, var5);
         if (this.field43) {
            double var7 = this.method48() ? this.method95(FluidTags.LAVA) : this.method95(FluidTags.WATER);
            int var9 = this.method55() && var7 > 0.0 ? 1 : 0;
            double var10 = this.method65();
            if (var9 == 0 || this.field45 && !(var7 > var10)) {
               if (!this.method48() || this.field45 && !(var7 > var10)) {
                  if ((this.field45 || var9 != 0 && var7 <= var10) && this.field42 == 0) {
                     this.method85();
                     this.field42 = 10;
                  }
               } else {
                  this.method76(FluidTags.LAVA);
               }
            } else {
               this.method76(FluidTags.WATER);
            }
         }

         float var15 = this.input.sideways * 0.98F;
         float var8 = this.input.forward * 0.98F;
         float var16 = 0.0F;
         if (this.method40(MobEffects.SLOW_FALLING) || this.method40(MobEffects.LEVITATION)) {
            this.method86();
         }

         this.method69(new Vec3(var15, var16, var8));
      }
   }

   private Vec3 method83() {
      return this.method84(this.field39, this.field38);
   }

   private boolean method55() {
      return this.field48;
   }

   private MobEffectInstance method57(Holder var1) {
      MobEffectInstance var2 = this.player.getEffect(var1);
      return var2 != null && var2.getDuration() >= this.field53 ? var2 : null;
   }

   private void method91() {
      if (this.field40 && this.method52()) {
         this.field40 = false;
      }

      if (!this.field40 && this.method41()) {
         this.field40 = true;
      }
   }

   public BlockPos method60(Vec3 var1) {
      return new BlockPos(Mth.floor(var1.x), Mth.floor(var1.y), Mth.floor(var1.z));
   }

   private void method90(float var1, Vec3 var2) {
      Vec3 var3 = this.method74(var2, var1, this.field38);
      this.velocity = this.velocity.add(var3);
   }

   private void method93() {
      if (this.field49) {
         this.field49 = this.method44() && this.method55() && !this.player.isPassenger();
      } else {
         this.field49 = this.method44()
            && this.method96()
            && !this.player.isPassenger()
            && this.player.level().getFluidState(this.method60(this.position)).is(FluidTags.WATER);
      }
   }

   private boolean method63(AABB var1) {
      return this.player.level().noCollision(this.player, var1) && !this.player.level().containsAnyLiquid(var1);
   }

   public boolean method40(Holder var1) {
      MobEffectInstance var2 = this.player.getEffect(var1);
      return var2 != null && var2.getDuration() >= this.field53;
   }

   private boolean method82() {
      return this.field45 || this.field41 < 0.5 && !this.player.level().noCollision(this.player, this.box.move(0.0, this.field41 - 0.5, 0.0));
   }

   private float method77() {
      float var1 = 0.02F;
      return this.input.buttons.sprint() ? var1 + 0.006F : var1;
   }
}
