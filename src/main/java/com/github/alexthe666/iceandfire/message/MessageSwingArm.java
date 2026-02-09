package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageSwingArm() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageSwingArm> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "swing_arm"));

    public static final StreamCodec<FriendlyByteBuf, MessageSwingArm> STREAM_CODEC =
        CustomPacketPayload.codec(MessageSwingArm::write, MessageSwingArm::new);

    public MessageSwingArm(FriendlyByteBuf buf) {
        this();
    }

    public void write(FriendlyByteBuf buf) {
        // No data to write
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageSwingArm message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                ServerEvents.onLeftClick(player, player.getItemInHand(InteractionHand.MAIN_HAND));
            }
        });
    }
}
