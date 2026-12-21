package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public record RecoveredEnClass(BlockPos block, Direction face, Vec3 aim) {
   public RecoveredEnClass {
   }
}
