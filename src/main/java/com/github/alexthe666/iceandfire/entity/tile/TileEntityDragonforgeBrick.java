package com.github.alexthe666.iceandfire.entity.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

public class TileEntityDragonforgeBrick extends BlockEntity {

    public TileEntityDragonforgeBrick(BlockPos pos, BlockState state) {
        super(IafTileEntityRegistry.DRAGONFORGE_BRICK.get(), pos, state);
    }

    /**
     * Delegates item handler capability to the connected Dragonforge core.
     * Called by RegisterCapabilitiesEvent in CapabilityHandler.
     */
    public @Nullable IItemHandler getConnectedItemHandler(@Nullable Direction direction) {
        TileEntityDragonforge core = getConnectedTileEntity();
        if (core != null && level != null) {
            return level.getCapability(Capabilities.ItemHandler.BLOCK, core.getBlockPos(), direction);
        }
        return null;
    }

    private @Nullable TileEntityDragonforge getConnectedTileEntity() {
        for (Direction facing : Direction.values()) {
            if (level != null && level.getBlockEntity(worldPosition.relative(facing)) instanceof TileEntityDragonforge forge) {
                return forge;
            }
        }
        return null;
    }

}
