package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageDragonSyncFire(int dragonId, double posX, double posY, double posZ, int syncType) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageDragonSyncFire> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "dragon_sync_fire"));

    public static final StreamCodec<FriendlyByteBuf, MessageDragonSyncFire> STREAM_CODEC =
        CustomPacketPayload.codec(MessageDragonSyncFire::write, MessageDragonSyncFire::new);

    public MessageDragonSyncFire(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeDouble(posX);
        buf.writeDouble(posY);
        buf.writeDouble(posZ);
        buf.writeInt(syncType);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageDragonSyncFire message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                Entity entity = player.level().getEntity(message.dragonId());

                if (entity instanceof EntityDragonBase dragon) {
                    dragon.stimulateFire(message.posX(), message.posY(), message.posZ(), message.syncType());
                }
            }
        });
    }
}
