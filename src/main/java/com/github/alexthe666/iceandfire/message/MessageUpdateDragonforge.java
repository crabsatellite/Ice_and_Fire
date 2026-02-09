package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageUpdateDragonforge(long blockPos, int cookTime) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageUpdateDragonforge> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "update_dragonforge"));

    public static final StreamCodec<FriendlyByteBuf, MessageUpdateDragonforge> STREAM_CODEC =
        CustomPacketPayload.codec(MessageUpdateDragonforge::write, MessageUpdateDragonforge::new);

    public MessageUpdateDragonforge(FriendlyByteBuf buf) {
        this(buf.readLong(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLong(blockPos);
        buf.writeInt(cookTime);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageUpdateDragonforge message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                BlockPos pos = BlockPos.of(message.blockPos());

                if (player.level().getBlockEntity(pos) instanceof TileEntityDragonforge forge) {
                    forge.cookTime = message.cookTime();

                    if (message.cookTime() > 0) {
                        forge.lastDragonFlameTimer = 40;
                    }
                }
            }
        });
    }
}
