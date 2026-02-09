package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.render.pathfinding.PathfindingDebugRenderer;
import com.github.alexthe666.iceandfire.pathfinding.raycoms.MNode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashSet;
import java.util.Set;

/**
 * Message to sync the reached positions over to the client for rendering.
 */
public record MessageSyncPathReached(Set<BlockPos> reached) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageSyncPathReached> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "sync_path_reached"));

    public static final StreamCodec<FriendlyByteBuf, MessageSyncPathReached> STREAM_CODEC =
        CustomPacketPayload.codec(MessageSyncPathReached::write, MessageSyncPathReached::read);

    public static MessageSyncPathReached read(FriendlyByteBuf buf) {
        int size = buf.readInt();
        Set<BlockPos> reached = new HashSet<>();
        for (int i = 0; i < size; i++) {
            reached.add(buf.readBlockPos());
        }
        return new MessageSyncPathReached(reached);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(reached.size());
        for (final BlockPos node : reached) {
            buf.writeBlockPos(node);
        }
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageSyncPathReached message, final IPayloadContext context) {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> {
                for (final MNode node : PathfindingDebugRenderer.lastDebugNodesPath) {
                    if (message.reached().contains(node.pos)) {
                        node.setReachedByWorker(true);
                    }
                }
            });
        }
    }
}
