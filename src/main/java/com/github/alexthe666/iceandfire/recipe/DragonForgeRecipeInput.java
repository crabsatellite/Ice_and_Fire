package com.github.alexthe666.iceandfire.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * RecipeInput for the Dragon Forge. Wraps the input item, blood item, and dragon type ID.
 * Used by DragonForgeRecipe for matching.
 */
public record DragonForgeRecipeInput(ItemStack input, ItemStack blood, String typeId) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> this.input;
            case 1 -> this.blood;
            default -> throw new IllegalArgumentException("Dragon Forge recipe does not contain slot " + index);
        };
    }

    @Override
    public int size() {
        return 2;
    }
}
