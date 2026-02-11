package com.github.alexthe666.iceandfire.world.gen;

import com.github.alexthe666.iceandfire.block.BlockGoldPile;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.util.MyrmexHive;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;


public class WorldGenMyrmexDecoration {

    public static final ResourceKey<LootTable> MYRMEX_GOLD_CHEST = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("iceandfire", "chest/myrmex_loot_chest"));
    public static final ResourceKey<LootTable> DESERT_MYRMEX_FOOD_CHEST = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("iceandfire", "chest/myrmex_desert_food_chest"));
    public static final ResourceKey<LootTable> JUNGLE_MYRMEX_FOOD_CHEST = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("iceandfire", "chest/myrmex_jungle_food_chest"));
    public static final ResourceKey<LootTable> MYRMEX_TRASH_CHEST = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("iceandfire", "chest/myrmex_trash_chest"));
    private static final Direction[] HORIZONTALS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public static void generateSkeleton(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand) {
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            Direction direction = Direction.from2DDataValue(rand.nextInt(3));
            Direction.Axis dirAxis = direction.getAxis();
            Direction.Axis oppositeAxis = dirAxis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
            // Cache bone block states to avoid repeated defaultBlockState().setValue() calls
            BlockState spineState = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, dirAxis);
            BlockState ribState = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, oppositeAxis);
            BlockState verticalState = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            int maxRibHeight = rand.nextInt(2);
            double radiusSq = (double) (radius * radius);
            Direction ccw = direction.getCounterClockWise();
            Direction cw = direction.getClockWise();
            for (int spine = 0; spine < 5 + rand.nextInt(2) * 2; spine++) {
                BlockPos segment = blockpos.relative(direction, spine);
                if (origin.distSqr(segment) <= radiusSq) {
                    worldIn.setBlock(segment, spineState, 2);
                }
                if (spine % 2 != 0) {
                    BlockPos rightRib = segment.relative(ccw);
                    BlockPos leftRib = segment.relative(cw);
                    if (origin.distSqr(rightRib) <= radiusSq) {
                        worldIn.setBlock(rightRib, ribState, 2);
                    }
                    if (origin.distSqr(leftRib) <= radiusSq) {
                        worldIn.setBlock(leftRib, ribState, 2);
                    }
                    for (int ribHeight = 1; ribHeight < maxRibHeight + 2; ribHeight++) {
                        BlockPos rightVertical = rightRib.above(ribHeight).relative(ccw);
                        if (origin.distSqr(rightVertical) <= radiusSq) {
                            worldIn.setBlock(rightVertical, verticalState, 2);
                        }
                        BlockPos leftVertical = leftRib.above(ribHeight).relative(cw);
                        if (origin.distSqr(leftVertical) <= radiusSq) {
                            worldIn.setBlock(leftVertical, verticalState, 2);
                        }
                    }
                    BlockPos rightTop = rightRib.above(maxRibHeight + 2);
                    if (origin.distSqr(rightTop) <= radiusSq) {
                        worldIn.setBlock(rightTop, ribState, 2);
                    }
                    BlockPos leftTop = leftRib.above(maxRibHeight + 2);
                    if (origin.distSqr(leftTop) <= radiusSq) {
                        worldIn.setBlock(leftTop, ribState, 2);
                    }
                }
            }
        }
    }

    public static void generateLeaves(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand, boolean jungle) {
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            BlockState leaf = jungle
                ? Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, Boolean.TRUE)
                : Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, Boolean.TRUE);
            int i1 = 0;
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            for (int i = 0; i1 >= 0 && i < 3; ++i) {
                int j = i1 + rand.nextInt(2);
                int k = i1 + rand.nextInt(2);
                int l = i1 + rand.nextInt(2);
                float f = (float) (j + k + l) * 0.333F + 0.5F;
                float fSq = f * f;
                int bx = blockpos.getX(), by = blockpos.getY(), bz = blockpos.getZ();
                for (int dx = -j; dx <= j; dx++) {
                    int dxSq = dx * dx;
                    if (dxSq > fSq) continue;
                    for (int dy = -k; dy <= k; dy++) {
                        int dxdySq = dxSq + dy * dy;
                        if (dxdySq > fSq) continue;
                        for (int dz = -l; dz <= l; dz++) {
                            int distSq = dxdySq + dz * dz;
                            if (distSq > fSq) continue;
                            mutable.set(bx + dx, by + dy, bz + dz);
                            if (worldIn.isEmptyBlock(mutable)) {
                                worldIn.setBlock(mutable, leaf, 4);
                            }
                        }
                    }
                }
                blockpos = blockpos.offset(-(i1 + 1) + rand.nextInt(2 + i1 * 2), -rand.nextInt(2), -(i1 + 1) + rand.nextInt(2 + i1 * 2));
            }
        }
    }

    public static void generatePumpkins(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand, boolean jungle) {
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            worldIn.setBlock(blockpos, jungle ? Blocks.MELON.defaultBlockState() : Blocks.PUMPKIN.defaultBlockState(), 2);
        }
    }

    public static void generateCocoon(LevelAccessor worldIn, BlockPos blockpos, RandomSource rand, boolean jungle, ResourceKey<LootTable> lootTable) {
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            worldIn.setBlock(blockpos, jungle ? IafBlockRegistry.JUNGLE_MYRMEX_COCOON.get().defaultBlockState() : IafBlockRegistry.DESERT_MYRMEX_COCOON.get().defaultBlockState(), 3);

            BlockEntity tileentity1 = worldIn.getBlockEntity(blockpos);
            if (tileentity1 instanceof RandomizableContainerBlockEntity) {
                ((RandomizableContainerBlockEntity) tileentity1).setLootTable(lootTable, rand.nextLong());
            }
        }
    }

    public static void generateMushrooms(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand) {
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            worldIn.setBlock(blockpos, rand.nextBoolean() ? Blocks.BROWN_MUSHROOM.defaultBlockState() : Blocks.RED_MUSHROOM.defaultBlockState(), 2);
        }
    }

    public static void generateGold(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand) {
        BlockState gold = IafBlockRegistry.GOLD_PILE.get().defaultBlockState();
        int choice = rand.nextInt(2);
        if (choice == 1) {
            gold = IafBlockRegistry.SILVER_PILE.get().defaultBlockState();
        } else if (choice == 2) {
            gold = IafBlockRegistry.COPPER_PILE.get().defaultBlockState();
        }
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            worldIn.setBlock(blockpos, gold.setValue(BlockGoldPile.LAYERS, 8), 3);
            worldIn.setBlock(MyrmexHive.getGroundedPos(worldIn, blockpos.north()), gold.setValue(BlockGoldPile.LAYERS, 1 + rand.nextInt(7)), 3);
            worldIn.setBlock(MyrmexHive.getGroundedPos(worldIn, blockpos.south()), gold.setValue(BlockGoldPile.LAYERS, 1 + rand.nextInt(7)), 3);
            worldIn.setBlock(MyrmexHive.getGroundedPos(worldIn, blockpos.west()), gold.setValue(BlockGoldPile.LAYERS, 1 + rand.nextInt(7)), 3);
            worldIn.setBlock(MyrmexHive.getGroundedPos(worldIn, blockpos.east()), gold.setValue(BlockGoldPile.LAYERS, 1 + rand.nextInt(7)), 3);
            if (rand.nextInt(3) == 0) {
                BlockPos abovePos = blockpos.above();
                worldIn.setBlock(abovePos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, HORIZONTALS[rand.nextInt(3)]), 2);
                BlockEntity tileentity1 = worldIn.getBlockEntity(abovePos);
                if (tileentity1 instanceof ChestBlockEntity) {
                    ((ChestBlockEntity) tileentity1).setLootTable(MYRMEX_GOLD_CHEST, rand.nextLong());
                }
            }
        }
    }

    public static void generateTrashHeap(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand) {
        BlockPos belowPos = blockpos.below();
        if (worldIn.getBlockState(belowPos).isFaceSturdy(worldIn, belowPos, Direction.UP)) {
            Block blob = Blocks.DIRT;
            switch (rand.nextInt(3)) {
                case 0:
                    blob = Blocks.DIRT;
                    break;
                case 1:
                    blob = Blocks.SAND;
                    break;
                case 2:
                    blob = Blocks.COBBLESTONE;
                    break;
                case 3:
                    blob = Blocks.GRAVEL;
                    break;
            }
            BlockState blobState = blob.defaultBlockState();
            int i1 = 0;
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            for (int i = 0; i1 >= 0 && i < 3; ++i) {
                int j = i1 + rand.nextInt(2);
                int k = i1 + rand.nextInt(2);
                int l = i1 + rand.nextInt(2);
                float f = (float) (j + k + l) * 0.333F + 0.5F;
                float fSq = f * f;
                int bx = blockpos.getX(), by = blockpos.getY(), bz = blockpos.getZ();
                for (int dx = -j; dx <= j; dx++) {
                    int dxSq = dx * dx;
                    if (dxSq > fSq) continue;
                    for (int dy = -k; dy <= k; dy++) {
                        int dxdySq = dxSq + dy * dy;
                        if (dxdySq > fSq) continue;
                        for (int dz = -l; dz <= l; dz++) {
                            int distSq = dxdySq + dz * dz;
                            if (distSq > fSq) continue;
                            mutable.set(bx + dx, by + dy, bz + dz);
                            worldIn.setBlock(mutable, blobState, 4);
                        }
                    }
                }
                blockpos = blockpos.offset(-(i1 + 1) + rand.nextInt(2 + i1 * 2), -rand.nextInt(2), -(i1 + 1) + rand.nextInt(2 + i1 * 2));
            }

        }
    }

    public static void generateTrashOre(LevelAccessor worldIn, BlockPos blockpos, BlockPos origin, int radius, RandomSource rand) {
        Block current = worldIn.getBlockState(blockpos).getBlock();
        if (origin.distSqr(blockpos) <= (double) (radius * radius)) {
            if (current == Blocks.DIRT || current == Blocks.SAND || current == Blocks.COBBLESTONE || current == Blocks.GRAVEL) {
                Block ore = Blocks.REDSTONE_ORE;
                if (rand.nextInt(3) == 0) {
                    ore = rand.nextBoolean() ? Blocks.GOLD_ORE : IafBlockRegistry.SILVER_ORE.get();
                    if (rand.nextInt(2) == 0) {
                        ore = Blocks.COPPER_ORE;
                    }
                } else if (rand.nextInt(3) == 0) {
                    ore = Blocks.DIAMOND_ORE;
                } else if (rand.nextInt(2) == 0) {
                    ore = rand.nextBoolean() ? Blocks.EMERALD_ORE : IafBlockRegistry.SAPPHIRE_ORE.get();
                    if(rand.nextInt(2) == 0){
                        ore = Blocks.AMETHYST_CLUSTER;
                    }
                }
                worldIn.setBlock(blockpos, ore.defaultBlockState(), 2);
            }
        }
    }
}