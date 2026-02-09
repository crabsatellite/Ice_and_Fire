package com.github.alexthe666.iceandfire.client.gui;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.inventory.IafContainerRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD, modid = IceAndFire.MODID)
public class IafGuiRegistry {

    public static void register() {
        // Screen registration is now handled via RegisterMenuScreensEvent below
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(IafContainerRegistry.IAF_LECTERN_CONTAINER.get(), GuiLectern::new);
        event.register(IafContainerRegistry.PODIUM_CONTAINER.get(), GuiPodium::new);
        event.register(IafContainerRegistry.DRAGON_CONTAINER.get(), GuiDragon::new);
        event.register(IafContainerRegistry.HIPPOGRYPH_CONTAINER.get(), GuiHippogryph::new);
        event.register(IafContainerRegistry.HIPPOCAMPUS_CONTAINER.get(), GuiHippocampus::new);
        event.register(IafContainerRegistry.DRAGON_FORGE_CONTAINER.get(), GuiDragonForge::new);
    }
}
