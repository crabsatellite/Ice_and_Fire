package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.util.ISyncMount;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageStartRidingMob(int dragonId, boolean ride, boolean baby) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageStartRidingMob> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "start_riding_mob"));

    public static final StreamCodec<FriendlyByteBuf, MessageStartRidingMob> STREAM_CODEC =
        CustomPacketPayload.codec(MessageStartRidingMob::write, MessageStartRidingMob::new);

    public MessageStartRidingMob(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean(), buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeBoolean(ride);
        buf.writeBoolean(baby);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageStartRidingMob message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            if (player != null) {
                Entity entity = player.level().getEntity(message.dragonId());

                if (entity instanceof ISyncMount && entity instanceof TamableAnimal tamable) {
                    if (tamable.isOwnedBy(player) && tamable.distanceTo(player) < 14) {
                        if (message.ride()) {
                            if (message.baby()) {
                                tamable.startRiding(player, true);
                            } else {
                                player.startRiding(tamable, true);
                            }
                        } else {
                            if (message.baby()) {
                                tamable.stopRiding();
                            } else {
                                player.stopRiding();
                            }
                        }
                    }
                }
            }
        });
    }
}
