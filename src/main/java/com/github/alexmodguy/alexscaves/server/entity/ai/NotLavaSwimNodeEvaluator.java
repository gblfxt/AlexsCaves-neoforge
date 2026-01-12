package com.github.alexmodguy.alexscaves.server.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;

public class NotLavaSwimNodeEvaluator extends SwimNodeEvaluator {

    public NotLavaSwimNodeEvaluator(boolean breach) {
        super(breach);
    }

    // In 1.21.1, getPathTypeOfMob is defined differently - let's use the base method
    // Removing @Override as this method may not match parent signature exactly
    public PathType getPathTypeOfMob(PathNavigationRegion region, int x, int y, int z, Mob mob) {
        BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

        for (int i = x; i < x + this.entityWidth; ++i) {
            for (int j = y; j < y + this.entityHeight; ++j) {
                for (int k = z; k < z + this.entityDepth; ++k) {
                    FluidState fluidstate = region.getFluidState(blockpos$mutableblockpos.set(i, j, k));
                    BlockState blockstate = region.getBlockState(blockpos$mutableblockpos.set(i, j, k));
                    // In 1.21, isPathfindable takes PathComputationType
                    if (fluidstate.isEmpty() && blockstate.isPathfindable(PathComputationType.WATER) && blockstate.isAir()) {
                        return PathType.BREACH;
                    }

                    //works in water, soda and acid, not lava
                    if (fluidstate.is(FluidTags.LAVA)) {
                        return PathType.BLOCKED;
                    }
                }
            }
        }

        BlockState blockstate1 = region.getBlockState(blockpos$mutableblockpos);
        return blockstate1.isPathfindable(PathComputationType.WATER) ? PathType.WATER : PathType.BLOCKED;
    }
}
