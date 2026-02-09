package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.IceAndFire;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public class IafArmorMaterial {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, IceAndFire.MODID);

    // Helper to create armor materials with the old-style parameters
    // Old parameters: name, durability(maxDamageFactor), int[]{boots, leggings, chestplate, helmet}, enchantability, sound, toughness
    // The old MAX_DAMAGE_ARRAY was {13, 15, 16, 11} for boots, leggings, chestplate, helmet
    // In 1.21.1 ArmorMaterial record, defense values are per-slot, not multiplied by durability factor

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SILVER = registerMaterial(
        "silver", 15, new int[]{2, 5, 6, 2}, 20, SoundEvents.ARMOR_EQUIP_CHAIN, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COPPER = registerMaterial(
        "copper", 10, new int[]{2, 4, 5, 2}, 15, SoundEvents.ARMOR_EQUIP_GOLD, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLINDFOLD = registerMaterial(
        "blindfold", 5, new int[]{1, 1, 1, 1}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SHEEP = registerMaterial(
        "sheep", 5, new int[]{1, 2, 3, 1}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MYRMEX_DESERT = registerMaterial(
        "myrmexdesert", 20, new int[]{4, 8, 5, 3}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MYRMEX_JUNGLE = registerMaterial(
        "myrmexjungle", 20, new int[]{4, 8, 5, 3}, 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EARPLUGS = registerMaterial(
        "earplugs", 5, new int[]{1, 1, 1, 1}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DEATHWORM_YELLOW = registerMaterial(
        "yellow_deathworm", 15, new int[]{3, 7, 5, 2}, 5, SoundEvents.ARMOR_EQUIP_LEATHER, 1.5F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DEATHWORM_WHITE = registerMaterial(
        "white_deathworm", 15, new int[]{3, 7, 5, 2}, 5, SoundEvents.ARMOR_EQUIP_LEATHER, 1.5F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DEATHWORM_RED = registerMaterial(
        "red_deathworm", 15, new int[]{3, 7, 5, 2}, 5, SoundEvents.ARMOR_EQUIP_LEATHER, 1.5F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TROLL_MOUNTAIN = registerMaterial(
        "mountain_troll", 20, new int[]{3, 7, 5, 2}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TROLL_FOREST = registerMaterial(
        "forest_troll", 20, new int[]{3, 7, 5, 2}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TROLL_FROST = registerMaterial(
        "frost_troll", 20, new int[]{3, 7, 5, 2}, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 1.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DRAGONSTEEL_FIRE = registerMaterial(
        "dragonsteel_fire", 50, new int[]{4, 9, 7, 4}, 30, SoundEvents.ARMOR_EQUIP_DIAMOND, 4.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DRAGONSTEEL_ICE = registerMaterial(
        "dragonsteel_ice", 50, new int[]{4, 9, 7, 4}, 30, SoundEvents.ARMOR_EQUIP_DIAMOND, 4.0F, 0.0F);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DRAGONSTEEL_LIGHTNING = registerMaterial(
        "dragonsteel_lightning", 50, new int[]{4, 9, 7, 4}, 30, SoundEvents.ARMOR_EQUIP_DIAMOND, 4.0F, 0.0F);

    /**
     * Registers a dynamic armor material for dragon scale armors (created at runtime in EnumDragonArmor).
     * The name should be unique per dragon color.
     */
    public static DeferredHolder<ArmorMaterial, ArmorMaterial> registerDragonScaleMaterial(String name) {
        return registerMaterial(name, 36, new int[]{5, 9, 7, 5}, 15, SoundEvents.ARMOR_EQUIP_CHAIN, 2.0F, 0.0F);
    }

    /**
     * Registers a dynamic armor material for sea serpent armors (created at runtime in EnumSeaSerpent).
     */
    public static DeferredHolder<ArmorMaterial, ArmorMaterial> registerSeaSerpentMaterial(String name) {
        return registerMaterial(name, 30, new int[]{4, 7, 8, 4}, 25, SoundEvents.ARMOR_EQUIP_GOLD, 2.5F, 0.0F);
    }

    /**
     * Helper to register an ArmorMaterial using the Aether/NeoForge 1.21.1 pattern.
     *
     * @param name           Registry name for the material
     * @param durability     Not used directly in ArmorMaterial record (durability is set on ArmorItem via Properties)
     * @param defense        Array of [boots, leggings, chestplate, helmet] defense values
     * @param enchantability Enchantability value
     * @param equipSound     Sound played on equip
     * @param toughness      Armor toughness
     * @param knockbackRes   Knockback resistance
     */
    private static DeferredHolder<ArmorMaterial, ArmorMaterial> registerMaterial(
        String name, int durability, int[] defense, int enchantability,
        Holder<SoundEvent> equipSound, float toughness, float knockbackRes) {

        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, defense[0]);
                map.put(ArmorItem.Type.LEGGINGS, defense[1]);
                map.put(ArmorItem.Type.CHESTPLATE, defense[2]);
                map.put(ArmorItem.Type.HELMET, defense[3]);
                map.put(ArmorItem.Type.BODY, defense[2]);
            }),
            enchantability,
            equipSound,
            () -> Ingredient.EMPTY, // Repair materials set via tags or handled separately
            List.of(new ArmorMaterial.Layer(
                ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, name)
            )),
            toughness,
            knockbackRes
        ));
    }
}
