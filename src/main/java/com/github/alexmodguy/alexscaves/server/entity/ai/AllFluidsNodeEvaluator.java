package com.github.alexmodguy.alexscaves.server.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;

public class AllFluidsNodeEvaluator extends SwimNodeEvaluator {

    public AllFluidsNodeEvaluator(boolean breaching) {
        super(breaching);
    }

    // In 1.21.1, removing @Override as parent class method signature may differ
    public PathType getPathTypeOfMob(PathNavigationRegion region, int x, int y, int z, Mob mob) {
        BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

        for (int i = x; i < x + this.entityWidth; ++i) {
            for (int j = y; j < y + this.entityHeight; ++j) {
                for (int k = z; k < z + this.entityDepth; ++k) {
                    FluidState fluidstate = region.getFluidState(blockpos$mutableblockpos.set(i, j, k));
                    BlockState blockstate = region.getBlockState(blockpos$mutableblockpos.set(i, j, k));

                    if (fluidstate.isEmpty() && !blockstate.isAir()) {
                        return PathType.BLOCKED;
                    }
                }
            }
        }
        BlockState blockstate1 = region.getBlockState(blockpos$mutableblockpos);
        return blockstate1.isAir() ? PathType.BREACH : !blockstate1.getFluidState().isEmpty() ? PathType.WATER : PathType.BLOCKED;
    }
}
