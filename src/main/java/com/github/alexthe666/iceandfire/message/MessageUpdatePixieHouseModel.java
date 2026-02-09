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

public record MessageUpdatePixieHouseModel(long blockPos, int houseType) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageUpdatePixieHouseModel> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "update_pixie_house_model"));

    public static final StreamCodec<FriendlyByteBuf, MessageUpdatePixieHouseModel> STREAM_CODEC =
        CustomPacketPayload.codec(MessageUpdatePixieHouseModel::write, MessageUpdatePixieHouseModel::new);

    public MessageUpdatePixieHouseModel(FriendlyByteBuf buf) {
        this(buf.readLong(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLong(blockPos);
        buf.writeInt(houseType);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageUpdatePixieHouseModel message, final IPayloadContext context) {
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
                    house.houseType = message.houseType();
                } else if (blockEntity instanceof TileEntityJar jar) {
                    jar.pixieType = message.houseType();
                }
            }
        });
    }
}
