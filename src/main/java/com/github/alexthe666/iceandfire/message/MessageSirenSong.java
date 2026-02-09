package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntitySiren;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageSirenSong(int sirenId, boolean isSinging) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageSirenSong> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "siren_song"));

    public static final StreamCodec<FriendlyByteBuf, MessageSirenSong> STREAM_CODEC =
        CustomPacketPayload.codec(MessageSirenSong::write, MessageSirenSong::new);

    public MessageSirenSong(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(sirenId);
        buf.writeBoolean(isSinging);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageSirenSong message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                Entity entity = player.level().getEntity(message.sirenId());

                if (entity instanceof EntitySiren siren) {
                    siren.setSinging(message.isSinging());
                }
            }
        });
    }
}
