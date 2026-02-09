package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncEntityData(int entityId, CompoundTag tag) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncEntityData> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "sync_entity_data"));

    public static final StreamCodec<FriendlyByteBuf, SyncEntityData> STREAM_CODEC =
        CustomPacketPayload.codec(SyncEntityData::write, SyncEntityData::new);

    public SyncEntityData(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readNbt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeNbt(tag);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final SyncEntityData message, final IPayloadContext context) {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> {
                Player localPlayer = CapabilityHandler.getLocalPlayer();

                if (localPlayer != null) {
                    Entity target = localPlayer.level().getEntity(message.entityId());
                    if (target != null) {
                        EntityData data = EntityDataProvider.getCapability(target);
                        if (data != null) {
                            data.deserialize(message.tag());
                        }
                    }
                }
            });
        }
    }
}
