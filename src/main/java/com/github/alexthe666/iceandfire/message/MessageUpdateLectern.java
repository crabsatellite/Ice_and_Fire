package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityLectern;
import com.github.alexthe666.iceandfire.enums.EnumBestiaryPages;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageUpdateLectern(long blockPos, int selectedPages1, int selectedPages2, int selectedPages3, boolean updateStack, int pageOrdinal) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageUpdateLectern> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "update_lectern"));

    public static final StreamCodec<FriendlyByteBuf, MessageUpdateLectern> STREAM_CODEC =
        CustomPacketPayload.codec(MessageUpdateLectern::write, MessageUpdateLectern::new);

    public MessageUpdateLectern(FriendlyByteBuf buf) {
        this(buf.readLong(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLong(blockPos);
        buf.writeInt(selectedPages1);
        buf.writeInt(selectedPages2);
        buf.writeInt(selectedPages3);
        buf.writeBoolean(updateStack);
        buf.writeInt(pageOrdinal);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageUpdateLectern message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                BlockPos pos = BlockPos.of(message.blockPos());
                if (player.level().hasChunkAt(pos) && player.level().getBlockEntity(pos) instanceof TileEntityLectern lectern) {
                    if (message.updateStack()) {
                        ItemStack bookStack = lectern.getItem(0);
                        if (bookStack.getItem() == IafItemRegistry.BESTIARY.get()) {
                            EnumBestiaryPages.addPage(EnumBestiaryPages.fromInt(message.pageOrdinal()), bookStack);
                        }
                        lectern.randomizePages(bookStack, lectern.getItem(1));
                    } else {
                        lectern.selectedPages[0] = EnumBestiaryPages.fromInt(message.selectedPages1());
                        lectern.selectedPages[1] = EnumBestiaryPages.fromInt(message.selectedPages2());
                        lectern.selectedPages[2] = EnumBestiaryPages.fromInt(message.selectedPages3());
                    }
                }
            }
        });
    }
}
