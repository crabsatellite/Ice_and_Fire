package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityJar;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityPixieHouse;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageUpdatePixieHouse(long blockPos, boolean hasPixie, int pixieType) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageUpdatePixieHouse> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "update_pixie_house"));

    public static final StreamCodec<FriendlyByteBuf, MessageUpdatePixieHouse> STREAM_CODEC =
        CustomPacketPayload.codec(MessageUpdatePixieHouse::write, MessageUpdatePixieHouse::new);

    public MessageUpdatePixieHouse(FriendlyByteBuf buf) {
        this(buf.readLong(), buf.readBoolean(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLong(blockPos);
        buf.writeBoolean(hasPixie);
        buf.writeInt(pixieType);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageUpdatePixieHouse message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                BlockPos pos = BlockPos.of(message.blockPos());
                BlockEntity blockEntity = player.level().getBlockEntity(pos);

                if (blockEntity instanceof TileEntityPixieHouse house) {
                    house.hasPixie = message.hasPixie();
                    house.pixieType = message.pixieType();
                } else if (blockEntity instanceof TileEntityJar jar) {
                    jar.hasPixie = message.hasPixie();
                    jar.pixieType = message.pixieType();
                }
            }
        });
    }
}
