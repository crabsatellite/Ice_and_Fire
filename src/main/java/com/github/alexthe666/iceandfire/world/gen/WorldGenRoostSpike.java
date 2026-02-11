package com.github.alexthe666.iceandfire.world.gen;

import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;

public class WorldGenRoostSpike {

    private final Direction direction;

    public WorldGenRoostSpike(Direction direction) {
        this.direction = direction;
    }

    public boolean generate(LevelAccessor worldIn, RandomSource rand, BlockPos position) {
        int radius = 5;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 5; i++) {
            int j = Math.max(0, radius - (int) (i * 1.75F));
            int l = radius - i;
            int k = Math.max(0, radius - (int) (i * 1.5F));
            float f = (float) (j + l) * 0.333F + 0.5F;
            float fSq = f * f;
            BlockPos up = position.above().relative(direction, i);
            int xOrZero = direction.getAxis() == Direction.Axis.Z ? j : 0;
            int zOrZero = direction.getAxis() == Direction.Axis.Z ? 0 : k;
            BlockPos min = up.offset(-xOrZero, -l, -zOrZero);
            BlockPos max = up.offset(xOrZero, l, zOrZero);
            for (int bx = min.getX(); bx <= max.getX(); bx++) {
                for (int by = min.getY(); by <= max.getY(); by++) {
                    for (int bz = min.getZ(); bz <= max.getZ(); bz++) {
                        mutable.set(bx, by, bz);
                        if (mutable.distSqr(position) <= (double) fSq) {
                            int height = Math.max(mutable.getY() - up.getY(), 0);
                            if (i <= 0) {
                                if (rand.nextFloat() < height * 0.3F) {
                                    worldIn.setBlock(mutable, IafBlockRegistry.CRACKLED_STONE.get().defaultBlockState(), 2);
                                }
                            } else {
                                worldIn.setBlock(mutable, IafBlockRegistry.CRACKLED_STONE.get().defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
}