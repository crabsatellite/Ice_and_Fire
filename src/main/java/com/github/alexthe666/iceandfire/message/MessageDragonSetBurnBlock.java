package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageDragonSetBurnBlock(int dragonId, boolean breathingFire, int posX, int posY, int posZ) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageDragonSetBurnBlock> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "dragon_set_burn_block"));

    public static final StreamCodec<FriendlyByteBuf, MessageDragonSetBurnBlock> STREAM_CODEC =
        CustomPacketPayload.codec(MessageDragonSetBurnBlock::write, MessageDragonSetBurnBlock::new);

    public MessageDragonSetBurnBlock(int dragonId, boolean breathingFire, BlockPos pos) {
        this(dragonId, breathingFire, pos.getX(), pos.getY(), pos.getZ());
    }

    public MessageDragonSetBurnBlock(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(dragonId);
        buf.writeBoolean(breathingFire);
        buf.writeInt(posX);
        buf.writeInt(posY);
        buf.writeInt(posZ);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageDragonSetBurnBlock message, final IPayloadContext context) {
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
                    dragon.setBreathingFire(message.breathingFire());
                    dragon.burningTarget = new BlockPos(message.posX(), message.posY(), message.posZ());
                }
            }
        });
    }
}
