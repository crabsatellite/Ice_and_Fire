package com.github.alexthe666.iceandfire.client.gui;

import com.github.alexthe666.iceandfire.inventory.IafContainerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

public class IafGuiRegistry {

    public static void register() {
        // TODO: MenuScreens.register is now private - use RegisterMenuScreensEvent
// /* TODO: MenuScreens.register is private in 1.21 - use RegisterMenuScreensEvent */ MenuScreens.register(IafContainerRegistry.IAF_LECTERN_CONTAINER.get(), GuiLectern::new);
        // TODO: MenuScreens.register is now private - use RegisterMenuScreensEvent
// /* TODO: MenuScreens.register is private in 1.21 - use RegisterMenuScreensEvent */ MenuScreens.register(IafContainerRegistry.PODIUM_CONTAINER.get(), GuiPodium::new);
        // TODO: MenuScreens.register is now private - use RegisterMenuScreensEvent
// /* TODO: MenuScreens.register is private in 1.21 - use RegisterMenuScreensEvent */ MenuScreens.register(IafContainerRegistry.DRAGON_CONTAINER.get(), GuiDragon::new);
        // TODO: MenuScreens.register is now private - use RegisterMenuScreensEvent
// /* TODO: MenuScreens.register is private in 1.21 - use RegisterMenuScreensEvent */ MenuScreens.register(IafContainerRegistry.HIPPOGRYPH_CONTAINER.get(), GuiHippogryph::new);
        // TODO: MenuScreens.register is now private - use RegisterMenuScreensEvent
// /* TODO: MenuScreens.register is private in 1.21 - use RegisterMenuScreensEvent */ MenuScreens.register(IafContainerRegistry.HIPPOCAMPUS_CONTAINER.get(), GuiHippocampus::new);
        // TODO: MenuScreens.register is now private - use RegisterMenuScreensEvent
// /* TODO: MenuScreens.register is private in 1.21 - use RegisterMenuScreensEvent */ MenuScreens.register(IafContainerRegistry.DRAGON_FORGE_CONTAINER.get(), GuiDragonForge::new);
    }
}
