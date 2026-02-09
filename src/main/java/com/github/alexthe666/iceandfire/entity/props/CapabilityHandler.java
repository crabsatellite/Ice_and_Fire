package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.tile.*;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Handles entity data attachments and block entity capability registration for Ice and Fire.
 *
 * In NeoForge 1.21.1, the old Capability/LazyOptional/ICapabilitySerializable system is replaced by:
 * - AttachmentType for entity data (replaces AttachCapabilitiesEvent + ICapabilitySerializable)
 * - RegisterCapabilitiesEvent for block entity capabilities (replaces getCapability overrides)
 */
public class CapabilityHandler {

    // --- Data Attachment Registration ---

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, IceAndFire.MODID);

    public static final Supplier<AttachmentType<EntityData>> ENTITY_DATA =
            ATTACHMENT_TYPES.register("entity_data",
                    () -> AttachmentType.serializable(() -> new EntityData()).build());

    // --- Helper Methods for Entity Data Access ---

    /**
     * Gets the EntityData attachment for an entity.
     * In 1.21.1 NeoForge, getData() will create a default EntityData if one doesn't exist yet.
     */
    public static EntityData getEntityData(Entity entity) {
        return entity.getData(ENTITY_DATA);
    }

    /**
     * Checks if the entity has EntityData attached.
     */
    public static boolean hasEntityData(Entity entity) {
        return entity.hasData(ENTITY_DATA);
    }

    // --- Event Handlers (NeoForge EVENT_BUS / game events) ---

    @EventBusSubscriber(modid = IceAndFire.MODID)
    public static class GameEvents {

        @SubscribeEvent
        public static void handleInitialSync(final EntityJoinLevelEvent event) {
            syncEntityData(event.getEntity());
        }

        @SubscribeEvent
        public static void onPlayerStartTracking(final PlayerEvent.StartTracking event) {
            if (event.getTarget() instanceof LivingEntity target && event.getEntity() instanceof ServerPlayer serverPlayer) {
                EntityData data = getEntityData(target);
                // TODO: [Networking Expert] Send SyncEntityData packet to serverPlayer
                // IceAndFire.sendMSGToPlayer(new SyncEntityData(target.getId(), data.serialize()), serverPlayer);
            }
        }

        /* Currently there is no data which would need to be kept after death
        @SubscribeEvent
        public static void handleDeath(final PlayerEvent.Clone event) {
            if (event.isWasDeath()) {
                Player oldPlayer = event.getOriginal();
                Player newPlayer = event.getEntity();

                EntityData oldData = getEntityData(oldPlayer);
                EntityData newData = getEntityData(newPlayer);
                newData.deserialize(oldData.serialize());
                // Sync to client is handled by 'EntityJoinLevelEvent'
            }
        }
        */

        @SubscribeEvent
        public static void tickData(final EntityTickEvent.Post event) {
            if (event.getEntity() instanceof LivingEntity living) {
                getEntityData(living).tick(living);
            }
        }
    }

    // --- Event Handlers (MOD EVENT BUS) ---

    /**
     * Registered on the MOD event bus.
     * RegisterCapabilitiesEvent fires on the mod bus and is used to register
     * block entity capabilities (item handlers, etc.).
     */
    @EventBusSubscriber(modid = IceAndFire.MODID, bus = EventBusSubscriber.Bus.MOD)
    public static class ModEvents {

        @SubscribeEvent
        public static void registerBlockEntityCapabilities(final RegisterCapabilitiesEvent event) {
            // Podium - sided item handler
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    IafTileEntityRegistry.PODIUM.get(),
                    (blockEntity, direction) -> {
                        if (direction == null) return null;
                        return new SidedInvWrapper(blockEntity, direction);
                    }
            );

            // Lectern - sided item handler
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    IafTileEntityRegistry.IAF_LECTERN.get(),
                    (blockEntity, direction) -> {
                        if (direction == null) return null;
                        return new SidedInvWrapper(blockEntity, direction);
                    }
            );

            // Dragonforge Core - sided item handler
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    IafTileEntityRegistry.DRAGONFORGE_CORE.get(),
                    (blockEntity, direction) -> {
                        if (direction == null) return null;
                        return new SidedInvWrapper(blockEntity, direction);
                    }
            );

            // Dragonforge Brick - delegates to connected Dragonforge Core
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    IafTileEntityRegistry.DRAGONFORGE_BRICK.get(),
                    (blockEntity, direction) -> blockEntity.getConnectedItemHandler(direction)
            );

            // Dragonforge Input - delegates to connected Dragonforge Core
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    IafTileEntityRegistry.DRAGONFORGE_INPUT.get(),
                    (blockEntity, direction) -> blockEntity.getConnectedItemHandler(direction)
            );

            // Pixie Jar - item handler on bottom face only
            event.registerBlockEntity(
                    Capabilities.ItemHandler.BLOCK,
                    IafTileEntityRegistry.PIXIE_JAR.get(),
                    (blockEntity, direction) -> {
                        if (direction == Direction.DOWN) {
                            return new PixieJarInvWrapper(blockEntity);
                        }
                        return null;
                    }
            );
        }
    }

    // --- Sync Utility ---

    public static void syncEntityData(final Entity entity) {
        if (entity.level().isClientSide() || !(entity instanceof LivingEntity)) {
            return;
        }

        EntityData data = getEntityData(entity);

        // TODO: [Networking Expert] Replace with proper 1.21.1 NeoForge networking
        // if (entity instanceof ServerPlayer serverPlayer) {
        //     PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new SyncEntityData(entity.getId(), data.serialize()));
        // } else {
        //     PacketDistributor.sendToPlayersTrackingEntity(entity, new SyncEntityData(entity.getId(), data.serialize()));
        // }
    }

    public static @Nullable Player getLocalPlayer() {
        return IceAndFire.PROXY.getClientSidePlayer();
    }
}
