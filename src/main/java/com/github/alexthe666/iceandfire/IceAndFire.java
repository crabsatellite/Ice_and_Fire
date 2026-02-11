package com.github.alexthe666.iceandfire;

import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.client.ClientProxy;
import com.github.alexthe666.iceandfire.config.ConfigHolder;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.IafVillagerRegistry;
import com.github.alexthe666.iceandfire.entity.props.CapabilityHandler;
import com.github.alexthe666.iceandfire.entity.props.SyncEntityData;
import com.github.alexthe666.iceandfire.entity.tile.IafTileEntityRegistry;
import com.github.alexthe666.iceandfire.inventory.IafContainerRegistry;
import com.github.alexthe666.iceandfire.item.IafArmorMaterial;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.github.alexthe666.iceandfire.item.IafTabRegistry;
import com.github.alexthe666.iceandfire.item.ItemSummoningCrystal;
import com.github.alexthe666.iceandfire.loot.IafLootRegistry;
import com.github.alexthe666.iceandfire.message.*;
import com.github.alexthe666.iceandfire.misc.IafSoundRegistry;
import com.github.alexthe666.iceandfire.recipe.IafRecipeRegistry;
import com.github.alexthe666.iceandfire.recipe.IafRecipeSerializers;
import com.github.alexthe666.iceandfire.world.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(IceAndFire.MODID)
public class IceAndFire {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "iceandfire";
    public static boolean DEBUG = true;
    public static String VERSION = "UNKNOWN";
    public static CommonProxy PROXY;

    public IceAndFire(IEventBus modBus, ModContainer modContainer) {
        // Initialize PROXY based on dist
        if (FMLEnvironment.dist.isClient()) {
            PROXY = new ClientProxy();
        } else {
            PROXY = new CommonProxy();
        }

        try {
            ModContainer mod = ModList.get().getModContainerById(IceAndFire.MODID).orElseThrow(NullPointerException::new);
            VERSION = mod.getModInfo().getVersion().toString();
        } catch (Exception ignored) {
        }

        // Register configs using modContainer (1.21.1 NeoForge pattern)
        modContainer.registerConfig(ModConfig.Type.CLIENT, ConfigHolder.CLIENT_SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, ConfigHolder.SERVER_SPEC);
        PROXY.init();

        NeoForge.EVENT_BUS.addListener(IceAndFire::onServerStarted);

        IafMobSpawnBiomeModifier.BIOME_MODIFIER_SERIALIZERS.register(modBus);
        IafFeatureBiomeModifier.BIOME_MODIFIER_SERIALIZERS.register(modBus);

        IafArmorMaterial.ARMOR_MATERIALS.register(modBus);
        IafItemRegistry.ITEMS.register(modBus);
        IafBlockRegistry.BLOCKS.register(modBus);
        IafTabRegistry.TAB_REGISTER.register(modBus);
        IafEntityRegistry.ENTITIES.register(modBus);
        IafTileEntityRegistry.TYPES.register(modBus);
        IafPlacementFilterRegistry.PLACEMENT_MODIFIER_TYPES.register(modBus);
        IafWorldRegistry.FEATURES.register(modBus);
        IafRecipeRegistry.RECIPE_TYPE.register(modBus);
        IafStructureTypes.STRUCTURE_TYPES.register(modBus);
        IafContainerRegistry.CONTAINERS.register(modBus);
        IafRecipeSerializers.SERIALIZERS.register(modBus);
        IafProcessors.PROCESSORS.register(modBus);
        IafLootRegistry.FUNCTIONS.register(modBus);
        IafSoundRegistry.SOUNDS.register(modBus);

        IafVillagerRegistry.POI_TYPES.register(modBus);
        IafVillagerRegistry.PROFESSIONS.register(modBus);

        // Entity data attachments (replaces old Capability system in 1.21.1)
        CapabilityHandler.ATTACHMENT_TYPES.register(modBus);

        // IafBlockRegistry and IafRecipeRegistry use @EventBusSubscriber for MOD bus auto-registration.
        // They have no NeoForge GAME bus @SubscribeEvent methods, so do NOT register them on NeoForge.EVENT_BUS.
        modBus.addListener(IceAndFire::setup);
        modBus.addListener(IceAndFire::setupComplete);
        modBus.addListener(IceAndFire::setupClient);
        modBus.addListener(IceAndFire::onRegisterPayloads);
        modBus.addListener(IceAndFire::onRegisterTicketControllers);
    }

    public static void onServerStarted(ServerStartedEvent event) {
        LOGGER.info(IafWorldRegistry.LOADED_FEATURES);
        LOGGER.info(IafEntityRegistry.LOADED_ENTITIES);
        IafWorldRegistry.LOADED_FEATURES.clear();
    }

    public static void sendMSGToServer(CustomPacketPayload message) {
        PacketDistributor.sendToServer(message);
    }

    public static void sendMSGToAll(CustomPacketPayload message) {
        PacketDistributor.sendToAllPlayers(message);
    }

    public static void sendMSGToPlayer(CustomPacketPayload message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }

    private static void onRegisterPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MODID).versioned("1.0");

        // Bidirectional packets (sent both client->server and server->client)
        registrar.playBidirectional(MessageDaytime.TYPE, MessageDaytime.STREAM_CODEC, MessageDaytime::handle);
        registrar.playBidirectional(MessageDeathWormHitbox.TYPE, MessageDeathWormHitbox.STREAM_CODEC, MessageDeathWormHitbox::handle);
        registrar.playBidirectional(MessageDragonSetBurnBlock.TYPE, MessageDragonSetBurnBlock.STREAM_CODEC, MessageDragonSetBurnBlock::handle);
        registrar.playBidirectional(MessageDragonSyncFire.TYPE, MessageDragonSyncFire.STREAM_CODEC, MessageDragonSyncFire::handle);
        registrar.playBidirectional(MessageGetMyrmexHive.TYPE, MessageGetMyrmexHive.STREAM_CODEC, MessageGetMyrmexHive::handle);
        registrar.playBidirectional(MessageMyrmexSettings.TYPE, MessageMyrmexSettings.STREAM_CODEC, MessageMyrmexSettings::handle);
        registrar.playBidirectional(MessageSetMyrmexHiveNull.TYPE, MessageSetMyrmexHiveNull.STREAM_CODEC, MessageSetMyrmexHiveNull::handle);
        registrar.playBidirectional(MessageSirenSong.TYPE, MessageSirenSong.STREAM_CODEC, MessageSirenSong::handle);
        registrar.playBidirectional(MessageSpawnParticleAt.TYPE, MessageSpawnParticleAt.STREAM_CODEC, MessageSpawnParticleAt::handle);
        registrar.playBidirectional(MessageStartRidingMob.TYPE, MessageStartRidingMob.STREAM_CODEC, MessageStartRidingMob::handle);
        registrar.playBidirectional(MessageUpdateDragonforge.TYPE, MessageUpdateDragonforge.STREAM_CODEC, MessageUpdateDragonforge::handle);
        registrar.playBidirectional(MessageUpdateLectern.TYPE, MessageUpdateLectern.STREAM_CODEC, MessageUpdateLectern::handle);
        registrar.playBidirectional(MessageUpdatePixieHouse.TYPE, MessageUpdatePixieHouse.STREAM_CODEC, MessageUpdatePixieHouse::handle);
        registrar.playBidirectional(MessageUpdatePixieHouseModel.TYPE, MessageUpdatePixieHouseModel.STREAM_CODEC, MessageUpdatePixieHouseModel::handle);
        registrar.playBidirectional(MessageUpdatePixieJar.TYPE, MessageUpdatePixieJar.STREAM_CODEC, MessageUpdatePixieJar::handle);
        registrar.playBidirectional(MessageUpdatePodium.TYPE, MessageUpdatePodium.STREAM_CODEC, MessageUpdatePodium::handle);

        // Server-bound packets (client -> server only)
        registrar.playToServer(MessageDragonControl.TYPE, MessageDragonControl.STREAM_CODEC, MessageDragonControl::handle);
        registrar.playToServer(MessageHippogryphArmor.TYPE, MessageHippogryphArmor.STREAM_CODEC, MessageHippogryphArmor::handle);
        registrar.playToServer(MessageMultipartInteract.TYPE, MessageMultipartInteract.STREAM_CODEC, MessageMultipartInteract::handle);
        registrar.playToServer(MessagePlayerHitMultipart.TYPE, MessagePlayerHitMultipart.STREAM_CODEC, MessagePlayerHitMultipart::handle);
        registrar.playToServer(MessageSwingArm.TYPE, MessageSwingArm.STREAM_CODEC, MessageSwingArm::handle);

        // Client-bound packets (server -> client only)
        registrar.playToClient(MessageSyncPath.TYPE, MessageSyncPath.STREAM_CODEC, MessageSyncPath::handle);
        registrar.playToClient(MessageSyncPathReached.TYPE, MessageSyncPathReached.STREAM_CODEC, MessageSyncPathReached::handle);
        registrar.playToClient(SyncEntityData.TYPE, SyncEntityData.STREAM_CODEC, SyncEntityData::handle);
    }

    private static void onRegisterTicketControllers(final RegisterTicketControllersEvent event) {
        event.register(ItemSummoningCrystal.TICKET_CONTROLLER);
    }

    private static void setup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            PROXY.setup();
        });
    }

    private static void setupClient(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> PROXY.clientInit());
    }

    private static void setupComplete(final FMLLoadCompleteEvent event) {
        PROXY.postInit();
    }

}
