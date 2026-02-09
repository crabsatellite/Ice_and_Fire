package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageDeathWormHitbox(int deathWormId, float scale) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageDeathWormHitbox> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "death_worm_hitbox"));

    public static final StreamCodec<FriendlyByteBuf, MessageDeathWormHitbox> STREAM_CODEC =
        CustomPacketPayload.codec(MessageDeathWormHitbox::write, MessageDeathWormHitbox::new);

    public MessageDeathWormHitbox(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readFloat());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(deathWormId);
        buf.writeFloat(scale);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageDeathWormHitbox message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                Entity entity = player.level().getEntity(message.deathWormId());

                if (entity instanceof EntityDeathWorm deathWorm) {
                    deathWorm.initSegments(message.scale());
                }
            }
        });
    }
}
