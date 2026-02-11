package com.github.alexthe666.iceandfire.world.gen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;

public class WorldGenRoostPile {
    private final Block block;

    public WorldGenRoostPile(Block block) {
        this.block = block;
    }

    public boolean generate(LevelAccessor worldIn, RandomSource rand, BlockPos position) {
        int radius = rand.nextInt(4);
        int layers = radius;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int i = 0; i < layers; i++) {
            int j = radius - i;
            int l = radius - i;
            float f = (float) (j + l) * 0.333F + 0.5F;
            float fSq = f * f;
            BlockPos up = position.above(i);
            for (int dx = -j; dx <= j; dx++) {
                for (int dz = -l; dz <= l; dz++) {
                    mutable.set(up.getX() + dx, up.getY(), up.getZ() + dz);
                    if (mutable.distSqr(position) <= (double) fSq) {
                        worldIn.setBlock(mutable, block.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }
}
