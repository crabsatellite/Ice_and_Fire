package com.github.alexthe666.iceandfire.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class DragonSteelTier {

    public static final TagKey<Block> DRAGONSTEEL_TIER_TAG = BlockTags.create(ResourceLocation.fromNamespaceAndPath("iceandfire", "needs_dragonsteel"));

    public static final Tier DRAGONSTEEL_TIER_FIRE = createTier(() -> Ingredient.of(IafItemRegistry.DRAGONSTEEL_FIRE_INGOT.get()));
    public static final Tier DRAGONSTEEL_TIER_ICE = createTier(() -> Ingredient.of(IafItemRegistry.DRAGONSTEEL_ICE_INGOT.get()));
    public static final Tier DRAGONSTEEL_TIER_LIGHTNING = createTier(() -> Ingredient.of(IafItemRegistry.DRAGONSTEEL_LIGHTNING_INGOT.get()));
    //FIXME: Probably shouldn't be called dragonsteel
    public static final Tier DRAGONSTEEL_TIER_DREAD_QUEEN = createTier(Ingredient::of);

    private static Tier createTier(Supplier<Ingredient> repairIngredient) {
        return new Tier() {
            @Override
            public int getUses() {
                return 8000;
            }

            @Override
            public float getSpeed() {
                return 10.0F;
            }

            @Override
            public float getAttackDamageBonus() {
                return 21.0F;
            }

            @Override
            public @NotNull TagKey<Block> getIncorrectBlocksForDrops() {
                return DRAGONSTEEL_TIER_TAG;
            }

            @Override
            public int getEnchantmentValue() {
                return 10;
            }

            @Override
            public @NotNull Ingredient getRepairIngredient() {
                return repairIngredient.get();
            }
        };
    }

}
