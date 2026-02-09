package com.github.alexthe666.iceandfire.message;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.NetworkEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.lwjgl.system.windows.MSG;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class MessageHandler {

    public MessageHandler() {
    }

    public static <MSG> BiConsumer<MSG , IPayloadContext> handle(BiConsumer<MSG, IPayloadContext> messageConsumer) {
        return (msg, ctx) -> {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.DEDICATED_SERVER, () -> () -> messageConsumer.accept(msg, ctx))
            );
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> messageConsumer.accept(msg, ctx))
            );
            ctx.get();
        };
    }


    public static BiConsumer<MSG, IPayloadContext> handleServer(BiConsumer<MSG, IPayloadContext> messageConsumer) {
        return (msg, ctx) -> {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.DEDICATED_SERVER, () -> () -> messageConsumer.accept(msg, ctx))
            );
            ctx.get();
        };
    }

    public static BiConsumer<MSG, IPayloadContext> handleClient(BiConsumer<MSG, IPayloadContext> messageConsumer) {
        return (msg, ctx) -> {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> messageConsumer.accept(msg, ctx))
            );
            ctx.get();
        };
    }
}
