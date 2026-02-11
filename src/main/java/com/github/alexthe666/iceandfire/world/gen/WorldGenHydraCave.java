package com.github.alexthe666.iceandfire.world.gen;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityHydra;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.world.IafWorldData;
import com.github.alexthe666.iceandfire.world.IafWorldRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import com.mojang.serialization.Codec;

import java.util.Random;

public class WorldGenHydraCave extends Feature<NoneFeatureConfiguration> implements TypedFeature {

    public static final ResourceKey<LootTable> HYDRA_CHEST = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("iceandfire", "chest/hydra_cave"));
    private static final Direction[] HORIZONTALS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public WorldGenHydraCave(Codec<NoneFeatureConfiguration> configFactoryIn) {
        super(configFactoryIn);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel worldIn = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();
        ChunkGenerator generator = context.chunkGenerator();

        if (rand.nextInt(IafConfig.generateHydraChance) != 0 || !IafWorldRegistry.isFarEnoughFromSpawn(worldIn, position) || !IafWorldRegistry.isFarEnoughFromDangerousGen(worldIn, position, getId())) {
            return false;
        }

        int i1 = 8;
        int i2 = i1 - 2;
        int dist = 6;
        if (worldIn.isEmptyBlock(position.offset(i1 - dist, -3, -i1 + dist)) || worldIn.isEmptyBlock(position.offset(i1 - dist, -3, i1 - dist)) || worldIn.isEmptyBlock(position.offset(-i1 + dist, -3, -i1 + dist)) || worldIn.isEmptyBlock(position.offset(-i1 + dist, -3, i1 - dist))) {
            return false;
        }

        {
            int ySize = rand.nextInt(2);
            int j = i1 + rand.nextInt(2);
            int k = 5 + ySize;
            int l = i1 + rand.nextInt(2);
            float f = (j + k + l) * 0.333F + 0.5F;


            float fSq = f * f;
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            for (int bx = -j; bx <= j; bx++) {
                for (int by = -k; by <= k; by++) {
                    for (int bz = -l; bz <= l; bz++) {
                        mutable.set(position.getX() + bx, position.getY() + by, position.getZ() + bz);
                        boolean doorwayX = mutable.getX() >= position.getX() - 2 + rand.nextInt(2) && mutable.getX() <= position.getX() + 2 + rand.nextInt(2);
                        boolean doorwayZ = mutable.getZ() >= position.getZ() - 2 + rand.nextInt(2) && mutable.getZ() <= position.getZ() + 2 + rand.nextInt(2);
                        boolean isNotInDoorway = !doorwayX && !doorwayZ && mutable.getY() > position.getY() || mutable.getY() > position.getY() + k - (1 + rand.nextInt(2));
                        if (mutable.distSqr(position) <= fSq) {
                            if (!(worldIn.getBlockState(position).getBlock() instanceof ChestBlock) && isNotInDoorway) {
                                worldIn.setBlock(mutable, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                                if (worldIn.getBlockState(position.below()).getBlock() == Blocks.GRASS_BLOCK) {
                                    worldIn.setBlock(mutable.below(), Blocks.DIRT.defaultBlockState(), 3);
                                }
                                if (rand.nextInt(4) == 0) {
                                    worldIn.setBlock(mutable.above(), Blocks.SHORT_GRASS.defaultBlockState(), 2);
                                }
                                if (rand.nextInt(9) == 0) {
                                    context.level().registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(TreeFeatures.SWAMP_OAK).value().place(worldIn, generator, rand, mutable.above());
                                }

                            }
                            if (mutable.getY() == position.getY()) {
                                worldIn.setBlock(mutable, Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                            }
                            if (mutable.getY() <= position.getY() - 1 && !worldIn.getBlockState(mutable).canOcclude()) {
                                worldIn.setBlock(mutable, Blocks.STONE.defaultBlockState(), 3);

                            }
                        }
                    }
                }
            }


        }
        {
            int ySize = rand.nextInt(2);
            int j = i2 + rand.nextInt(2);
            int k = 4 + ySize;
            int l = i2 + rand.nextInt(2);
            float f = (j + k + l) * 0.333F + 0.5F;
            float fSq2 = f * f;
            BlockPos.MutableBlockPos mutable2 = new BlockPos.MutableBlockPos();
            for (int bx = -j; bx <= j; bx++) {
                for (int by = -k; by <= k; by++) {
                    for (int bz = -l; bz <= l; bz++) {
                        mutable2.set(position.getX() + bx, position.getY() + by, position.getZ() + bz);
                        if (mutable2.distSqr(position) <= fSq2 && mutable2.getY() > position.getY()) {
                            if (!(worldIn.getBlockState(position).getBlock() instanceof ChestBlock)) {
                                worldIn.setBlock(mutable2, Blocks.AIR.defaultBlockState(), 3);
                            }
                        }
                    }
                }
            }
            for (int bx = -j; bx <= j; bx++) {
                for (int by = -k; by <= k + 8; by++) {
                    for (int bz = -l; bz <= l; bz++) {
                        mutable2.set(position.getX() + bx, position.getY() + by, position.getZ() + bz);
                        if (mutable2.distSqr(position) <= fSq2 && mutable2.getY() == position.getY()) {
                            BlockPos immutablePos = mutable2.immutable();
                            if (rand.nextInt(30) == 0 && isTouchingAir(worldIn, immutablePos.above())) {
                                worldIn.setBlock(immutablePos.above(1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, HORIZONTALS[new Random().nextInt(3)]), 2);
                                if (worldIn.getBlockState(immutablePos.above(1)).getBlock() instanceof ChestBlock) {
                                    BlockEntity tileentity1 = worldIn.getBlockEntity(immutablePos.above(1));
                                    if (tileentity1 instanceof ChestBlockEntity) {
                                        ((ChestBlockEntity) tileentity1).setLootTable(HYDRA_CHEST, rand.nextLong());
                                    }
                                }
                            } else if (rand.nextInt(45) == 0 && isTouchingAir(worldIn, immutablePos.above())) {
                                worldIn.setBlock(immutablePos.above(), Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, rand.nextInt(15)), 2);
                            } else if (rand.nextInt(35) == 0 && isTouchingAir(worldIn, immutablePos.above())) {
                                worldIn.setBlock(immutablePos.above(), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 2);
                                for (Direction facing : Direction.values()) {
                                    if (rand.nextFloat() < 0.3F && facing != Direction.DOWN) {
                                        worldIn.setBlock(immutablePos.above().relative(facing), Blocks.OAK_LEAVES.defaultBlockState(), 2);
                                    }
                                }
                            } else if (rand.nextInt(15) == 0 && isTouchingAir(worldIn, immutablePos.above())) {
                                worldIn.setBlock(immutablePos.above(), Blocks.TALL_GRASS.defaultBlockState(), 2);
                            } else if (rand.nextInt(15) == 0 && isTouchingAir(worldIn, immutablePos.above())) {
                                worldIn.setBlock(immutablePos.above(), rand.nextBoolean() ? Blocks.BROWN_MUSHROOM.defaultBlockState() : Blocks.RED_MUSHROOM.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }
        EntityHydra hydra = new EntityHydra(IafEntityRegistry.HYDRA.get(), worldIn.getLevel());
        hydra.setVariant(rand.nextInt(3));
        hydra.restrictTo(position, 15);
        hydra.absMoveTo(position.getX() + 0.5, position.getY() + 1.5, position.getZ() + 0.5, rand.nextFloat() * 360, 0);
        worldIn.addFreshEntity(hydra);
        return true;
    }

    private boolean isTouchingAir(LevelAccessor worldIn, BlockPos pos) {
        boolean isTouchingAir = true;
        for (Direction direction : HORIZONTALS) {
            if (!worldIn.isEmptyBlock(pos.relative(direction))) {
                isTouchingAir = false;
            }
        }
        return isTouchingAir;
    }

    @Override
    public IafWorldData.FeatureType getFeatureType() {
        return IafWorldData.FeatureType.SURFACE;
    }

    @Override
    public String getId() {
        return "hydra_cave";
    }
}
