package com.github.alexthe666.iceandfire.entity.props;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.NotNull;

/**
 * Entity data attachment for Ice and Fire.
 * Implements INBTSerializable so it can be used with AttachmentType.serializable().
 */
public class EntityData implements INBTSerializable<CompoundTag> {
    public FrozenData frozenData = new FrozenData();
    public ChainData chainData = new ChainData();
    public SirenData sirenData = new SirenData();
    public ChickenData chickenData = new ChickenData();
    public MiscData miscData = new MiscData();

    public void tick(final LivingEntity entity) {
        frozenData.tickFrozen(entity);
        chainData.tickChain(entity);
        sirenData.tickCharmed(entity);
        chickenData.tickChicken(entity);
        miscData.tickMisc(entity);

        boolean triggerClientUpdate = frozenData.doesClientNeedUpdate();
        triggerClientUpdate = chainData.doesClientNeedUpdate() || triggerClientUpdate;
        triggerClientUpdate = sirenData.doesClientNeedUpdate() || triggerClientUpdate;
        triggerClientUpdate = miscData.doesClientNeedUpdate() || triggerClientUpdate;

        if (triggerClientUpdate && !entity.level().isClientSide()) {
            // TODO: [Networking Expert] Replace with proper 1.21.1 NeoForge networking
            // if (entity instanceof ServerPlayer serverPlayer) {
            //     PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new SyncEntityData(entity.getId(), serialize()));
            // } else {
            //     PacketDistributor.sendToPlayersTrackingEntity(entity, new SyncEntityData(entity.getId(), serialize()));
            // }
        }
    }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        frozenData.serialize(tag);
        chainData.serialize(tag);
        sirenData.serialize(tag);
        chickenData.serialize(tag);
        miscData.serialize(tag);
        return tag;
    }

    public void deserialize(final CompoundTag tag) {
        frozenData.deserialize(tag);
        chainData.deserialize(tag);
        sirenData.deserialize(tag);
        chickenData.deserialize(tag);
        miscData.deserialize(tag);
    }

    // --- INBTSerializable implementation for NeoForge Data Attachments ---

    @Override
    public CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        return serialize();
    }

    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, @NotNull CompoundTag nbt) {
        deserialize(nbt);
    }
}
