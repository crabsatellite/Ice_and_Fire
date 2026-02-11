package com.github.alexthe666.iceandfire.pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.Target;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class NodeProcessorDeathWorm extends NodeEvaluator {

    // Performance: reuse MutableBlockPos instances across method calls instead of allocating per call
    private final BlockPos.MutableBlockPos reusablePos = new BlockPos.MutableBlockPos();
    private final BlockPos.MutableBlockPos reusableBelowPos = new BlockPos.MutableBlockPos();

    @Override
    public @NotNull Node getStart() {
        return this.getNode(Mth.floor(this.mob.getBoundingBox().minX), Mth.floor(this.mob.getBoundingBox().minY + 0.5D), Mth.floor(this.mob.getBoundingBox().minZ));
    }

    @Override
    public @NotNull Target getTarget(double x, double y, double z) {
        return new Target(this.getNode(Mth.floor(x - 0.4), Mth.floor(y + 0.5D), Mth.floor(z - 0.4)));
    }

    @Override
    public @NotNull PathType getPathTypeOfMob(@NotNull PathfindingContext context, int x, int y, int z, @NotNull Mob entitylivingIn) {
        return this.getPathType(context, x, y, z);
    }

    @Override
    public @NotNull PathType getPathType(@NotNull PathfindingContext context, int x, int y, int z) {
        // Performance: use MutableBlockPos to avoid allocating new BlockPos and .below() each call
        BlockPos.MutableBlockPos blockpos = reusablePos.set(x, y, z);
        BlockGetter worldIn = context.level();
        // Performance: read each block state once instead of multiple times via isPassable(BlockGetter, BlockPos)
        BlockState blockstate = worldIn.getBlockState(blockpos);
        BlockState belowState = worldIn.getBlockState(reusableBelowPos.set(x, y - 1, z));
        if (!isPassable(belowState) && (blockstate.isAir() || isPassable(blockstate))) {
            return PathType.BREACH;
        } else {
            return isPassable(blockstate) ? PathType.WATER : PathType.BLOCKED;
        }
    }

    @Override
    public int getNeighbors(Node @NotNull [] p_222859_1_, @NotNull Node p_222859_2_) {
        int i = 0;

        for (Direction direction : Direction.values()) {
            Node pathpoint = this.getSandNode(p_222859_2_.x + direction.getStepX(), p_222859_2_.y + direction.getStepY(), p_222859_2_.z + direction.getStepZ());
            if (pathpoint != null && !pathpoint.closed) {
                p_222859_1_[i++] = pathpoint;
            }
        }

        return i;
    }

    @Nullable
    private Node getSandNode(int p_186328_1_, int p_186328_2_, int p_186328_3_) {
        PathType pathnodetype = this.isFree(p_186328_1_, p_186328_2_, p_186328_3_);
        return pathnodetype != PathType.BREACH && pathnodetype != PathType.WATER ? null : this.getNode(p_186328_1_, p_186328_2_, p_186328_3_);
    }

    private PathType isFree(int p_186327_1_, int p_186327_2_, int p_186327_3_) {
        // Performance: reuse instance-level MutableBlockPos instead of allocating new ones per call
        BlockPos.MutableBlockPos blockpos$mutable = this.reusablePos;
        BlockPos.MutableBlockPos belowPos = this.reusableBelowPos;
        BlockGetter level = this.currentContext.level();
        for (int i = p_186327_1_; i < p_186327_1_ + this.entityWidth; ++i) {
            for (int j = p_186327_2_; j < p_186327_2_ + this.entityHeight; ++j) {
                for (int k = p_186327_3_; k < p_186327_3_ + this.entityDepth; ++k) {
                    blockpos$mutable.set(i, j, k);
                    BlockState blockstate = level.getBlockState(blockpos$mutable);
                    // Performance: read the below-state once using a mutable pos, and use isPassable(BlockState) to avoid double getBlockState calls
                    belowPos.set(i, j - 1, k);
                    BlockState belowState = level.getBlockState(belowPos);
                    if (!isPassable(belowState) && (blockstate.isAir() || isPassable(blockstate))) {
                        return PathType.BREACH;
                    }

                }
            }
        }

        BlockState blockstate1 = level.getBlockState(blockpos$mutable);
        return isPassable(blockstate1) ? PathType.WATER : PathType.BLOCKED;
    }


    // Performance: replaced dual-getBlockState version with single-read delegation
    private boolean isPassable(BlockGetter world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.is(BlockTags.SAND) || state.isAir();
    }

    private boolean isPassable(BlockState state) {
        return state.is(BlockTags.SAND) || state.isAir();
    }
}
