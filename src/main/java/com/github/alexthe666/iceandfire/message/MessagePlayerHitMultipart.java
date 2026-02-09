package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityHydra;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessagePlayerHitMultipart(int creatureID, int extraData) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessagePlayerHitMultipart> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "player_hit_multipart"));

    public static final StreamCodec<FriendlyByteBuf, MessagePlayerHitMultipart> STREAM_CODEC =
        CustomPacketPayload.codec(MessagePlayerHitMultipart::write, MessagePlayerHitMultipart::new);

    public MessagePlayerHitMultipart(int creatureID) {
        this(creatureID, 0);
    }

    public MessagePlayerHitMultipart(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(creatureID);
        buf.writeInt(extraData);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessagePlayerHitMultipart message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();

            if (player != null) {
                Entity entity = player.level().getEntity(message.creatureID());

                if (entity instanceof LivingEntity livingEntity) {
                    double dist = player.distanceTo(livingEntity);

                    if (dist < 100) {
                        player.attack(livingEntity);

                        if (livingEntity instanceof EntityHydra hydra) {
                            hydra.triggerHeadFlags(message.extraData());
                        }
                    }
                }
            }
        });
    }
}
