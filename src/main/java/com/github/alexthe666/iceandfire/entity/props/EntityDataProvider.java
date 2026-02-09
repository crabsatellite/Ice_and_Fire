package com.github.alexthe666.iceandfire.entity.props;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Static utility class for accessing EntityData via NeoForge Data Attachments.
 *
 * In 1.21.1 NeoForge, the old Capability/LazyOptional/ICapabilitySerializable system
 * is replaced by AttachmentType. EntityData is now accessed via entity.getData().
 */
public class EntityDataProvider {

    /**
     * Gets the EntityData for the given entity.
     * Returns the EntityData if the entity is a LivingEntity, or null otherwise.
     *
     * Old pattern: EntityDataProvider.getCapability(entity).ifPresent(data -> ...)
     * New pattern: EntityData data = EntityDataProvider.getCapability(entity); if (data != null) { ... }
     */
    public static EntityData getCapability(final Entity entity) {
        if (entity instanceof LivingEntity) {
            return entity.getData(CapabilityHandler.ENTITY_DATA);
        }
        return null;
    }
}
