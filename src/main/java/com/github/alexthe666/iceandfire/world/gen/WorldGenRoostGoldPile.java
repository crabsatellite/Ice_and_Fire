package com.github.alexthe666.iceandfire.world.gen;

import com.github.alexthe666.iceandfire.block.BlockGoldPile;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;

public class WorldGenRoostGoldPile {
    private final Block block;

    public WorldGenRoostGoldPile(Block block) {
        this.block = block;
    }

    public boolean generate(LevelAccessor worldIn, RandomSource rand, BlockPos position) {
        int radius = rand.nextInt(3);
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
                        BlockPos heightPos = worldIn.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, mutable);
                        if (block instanceof BlockGoldPile) {
                            if (worldIn.isEmptyBlock(heightPos)) {
                                worldIn.setBlock(heightPos, block.defaultBlockState().setValue(BlockGoldPile.LAYERS, 1 + rand.nextInt(7)), 2);
                                if (worldIn.getBlockState(heightPos.below()).getBlock() instanceof BlockGoldPile) {
                                    worldIn.setBlock(heightPos.below(), block.defaultBlockState().setValue(BlockGoldPile.LAYERS, 8), 2);
                                }
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
}
