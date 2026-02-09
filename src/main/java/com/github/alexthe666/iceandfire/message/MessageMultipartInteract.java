package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageMultipartInteract(int creatureID, float dmg) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageMultipartInteract> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "multipart_interact"));

    public static final StreamCodec<FriendlyByteBuf, MessageMultipartInteract> STREAM_CODEC =
        CustomPacketPayload.codec(MessageMultipartInteract::write, MessageMultipartInteract::new);

    public MessageMultipartInteract(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readFloat());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(creatureID);
        buf.writeFloat(dmg);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageMultipartInteract message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();

            if (player != null) {
                Entity entity = player.level().getEntity(message.creatureID());

                if (entity instanceof LivingEntity livingEntity) {
                    double dist = player.distanceTo(livingEntity);

                    if (dist < 100) {
                        if (message.dmg() > 0F) {
                            livingEntity.hurt(player.level().damageSources().mobAttack(player), message.dmg());
                        } else {
                            livingEntity.interact(player, InteractionHand.MAIN_HAND);
                        }
                    }
                }
            }
        });
    }
}
