package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageSetMyrmexHiveNull() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageSetMyrmexHiveNull> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "set_myrmex_hive_null"));

    public static final StreamCodec<FriendlyByteBuf, MessageSetMyrmexHiveNull> STREAM_CODEC =
        CustomPacketPayload.codec(MessageSetMyrmexHiveNull::write, MessageSetMyrmexHiveNull::new);

    public MessageSetMyrmexHiveNull(FriendlyByteBuf buf) {
        this();
    }

    public void write(FriendlyByteBuf buf) {
        // No data to write
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageSetMyrmexHiveNull message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            IceAndFire.PROXY.setReferencedHive(null);
        });
    }
}
