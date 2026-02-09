package com.github.alexthe666.iceandfire.message;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.util.MyrmexHive;
import com.github.alexthe666.iceandfire.world.MyrmexWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MessageGetMyrmexHive(CompoundTag hive) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageGetMyrmexHive> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "get_myrmex_hive"));

    public static final StreamCodec<FriendlyByteBuf, MessageGetMyrmexHive> STREAM_CODEC =
        CustomPacketPayload.codec(MessageGetMyrmexHive::write, MessageGetMyrmexHive::new);

    public MessageGetMyrmexHive(FriendlyByteBuf buf) {
        this(buf.readNbt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeNbt(hive);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final MessageGetMyrmexHive message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player;
            if (context.flow().isClientbound()) {
                player = IceAndFire.PROXY.getClientSidePlayer();
            } else {
                player = context.player();
            }

            MyrmexHive serverHive = MyrmexHive.fromNBT(message.hive());
            CompoundTag tag = new CompoundTag();
            serverHive.writeVillageDataToNBT(tag);
            serverHive.readVillageDataFromNBT(tag);
            IceAndFire.PROXY.setReferencedHive(serverHive);

            if (player != null) {
                MyrmexHive realHive = MyrmexWorldData.get(player.level()).getHiveFromUUID(serverHive.hiveUUID);
                realHive.readVillageDataFromNBT(serverHive.toNBT());
            }
        });
    }
}
