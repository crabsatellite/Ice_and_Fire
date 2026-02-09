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

public record MessageDaytime(int dragonId, boolean isDay) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageDaytime> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "daytime"));

    public static final StreamCodec<FriendlyByteBuf, MessageDaytime> STREAM_CODEC =
        CustomPacketPayload.codec(MessageDaytime::write, MessageDaytime::new);

    public MessageDaytime(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeBoolean(isDay);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageDaytime message, final IPayloadContext context) {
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
                    dragon.isDaytime = message.isDay();
                }
            }
        });
    }
}
