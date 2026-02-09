package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.event.ServerEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageDragonControl(int dragonId, byte controlState, double posX, double posY, double posZ) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageDragonControl> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "dragon_control"));

    public static final StreamCodec<FriendlyByteBuf, MessageDragonControl> STREAM_CODEC =
        CustomPacketPayload.codec(MessageDragonControl::write, MessageDragonControl::new);

    public MessageDragonControl(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readByte(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeByte(controlState);
        buf.writeDouble(posX);
        buf.writeDouble(posY);
        buf.writeDouble(posZ);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageDragonControl message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();

            if (player != null) {
                Entity entity = player.level().getEntity(message.dragonId());

                if (ServerEvents.isRidingOrBeingRiddenBy(entity, player)) {
                    /*
                        For some of these entities the `setPos` is handled in `Entity#move`
                        Doing it here would cause server-side movement checks to fail (resulting in "moved wrongly" messages)
                    */
                    if (entity instanceof EntityDragonBase dragon) {
                        if (dragon.isOwnedBy(player)) {
                            dragon.setControlState(message.controlState());
                        }
                    } else if (entity instanceof EntityHippogryph hippogryph) {
                        if (hippogryph.isOwnedBy(player)) {
                            hippogryph.setControlState(message.controlState());
                        }
                    } else if (entity instanceof EntityHippocampus hippo) {
                        if (hippo.isOwnedBy(player)) {
                            hippo.setControlState(message.controlState());
                        }

                        hippo.setPos(message.posX(), message.posY(), message.posZ());
                    } else if (entity instanceof EntityDeathWorm deathWorm) {
                        deathWorm.setControlState(message.controlState());
                        deathWorm.setPos(message.posX(), message.posY(), message.posZ());
                    } else if (entity instanceof EntityAmphithere amphithere) {
                        if (amphithere.isOwnedBy(player)) {
                            amphithere.setControlState(message.controlState());
                        }

                        // TODO :: Is this handled by Entity#move due to recent changes?
                        amphithere.setPos(message.posX(), message.posY(), message.posZ());
                    }
                }
            }
        });
    }
}
