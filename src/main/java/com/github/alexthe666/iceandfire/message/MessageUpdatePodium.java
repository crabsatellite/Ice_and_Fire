package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityPodium;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageUpdatePodium(long blockPos, ItemStack heldStack) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageUpdatePodium> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "update_podium"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageUpdatePodium> STREAM_CODEC =
        CustomPacketPayload.codec(MessageUpdatePodium::write, MessageUpdatePodium::read);

    public static MessageUpdatePodium read(RegistryFriendlyByteBuf buf) {
        long blockPos = buf.readLong();
        ItemStack stack = ItemStack.STREAM_CODEC.decode(buf);
        return new MessageUpdatePodium(blockPos, stack);
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeLong(blockPos);
        ItemStack.STREAM_CODEC.encode(buf, heldStack);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageUpdatePodium message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                BlockPos pos = BlockPos.of(message.blockPos());

                if (player.level().getBlockEntity(pos) instanceof TileEntityPodium podium) {
                    podium.setItem(0, message.heldStack());
                }
            }
        });
    }
}
