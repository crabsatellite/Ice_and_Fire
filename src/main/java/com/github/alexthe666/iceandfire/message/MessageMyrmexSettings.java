package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.util.MyrmexHive;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageMyrmexSettings(int queenID, boolean reproduces, boolean deleteRoom, long roomToDelete) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageMyrmexSettings> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "myrmex_settings"));

    public static final StreamCodec<FriendlyByteBuf, MessageMyrmexSettings> STREAM_CODEC =
        CustomPacketPayload.codec(MessageMyrmexSettings::write, MessageMyrmexSettings::new);

    public MessageMyrmexSettings(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean(), buf.readBoolean(), buf.readLong());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(queenID);
        buf.writeBoolean(reproduces);
        buf.writeBoolean(deleteRoom);
        buf.writeLong(roomToDelete);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageMyrmexSettings message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                Entity entity = player.level().getEntity(message.queenID());

                if (entity instanceof EntityMyrmexBase myrmex) {
                    MyrmexHive hive = myrmex.getHive();

                    if (hive != null) {
                        hive.reproduces = message.reproduces();

                        if (message.deleteRoom()) {
                            hive.removeRoom(BlockPos.of(message.roomToDelete()));
                        }
                    }
                }
            }
        });
    }
}
