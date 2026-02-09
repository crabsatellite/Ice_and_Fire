package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityHippocampus;
import com.github.alexthe666.iceandfire.entity.EntityHippogryph;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageHippogryphArmor(int dragonId, int slotIndex, int armorType) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageHippogryphArmor> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "hippogryph_armor"));

    public static final StreamCodec<FriendlyByteBuf, MessageHippogryphArmor> STREAM_CODEC =
        CustomPacketPayload.codec(MessageHippogryphArmor::write, MessageHippogryphArmor::new);

    public MessageHippogryphArmor(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeInt(slotIndex);
        buf.writeInt(armorType);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageHippogryphArmor message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();

            if (player != null) {
                Entity entity = player.level().getEntity(message.dragonId());

                if (entity instanceof EntityHippogryph hippogryph) {
                    if (message.slotIndex() == 0) {
                        hippogryph.setSaddled(message.armorType() == 1);
                    } else if (message.slotIndex() == 1) {
                        hippogryph.setChested(message.armorType() == 1);
                    } else if (message.slotIndex() == 2) {
                        hippogryph.setArmor(message.armorType());
                    }
                } else if (entity instanceof EntityHippocampus hippo) {
                    if (message.slotIndex() == 0) {
                        hippo.setSaddled(message.armorType() == 1);
                    } else if (message.slotIndex() == 1) {
                        hippo.setChested(message.armorType() == 1);
                    } else if (message.slotIndex() == 2) {
                        hippo.setArmor(message.armorType());
                    }
                }
            }
        });
    }
}
