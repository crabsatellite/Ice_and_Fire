package com.github.alexthe666.iceandfire.recipe;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class IafRecipeRegistry {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPE = DeferredRegister.create(Registries.RECIPE_TYPE, IceAndFire.MODID);
    public static final DeferredHolder<RecipeType<?>, RecipeType<DragonForgeRecipe>> DRAGON_FORGE_TYPE = RECIPE_TYPE.register("dragonforge", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, "dragonforge")));

    @SubscribeEvent
    public static void preInit(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(IafItemRegistry.STYMPHALIAN_ARROW.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityStymphalianArrow entityarrow = new EntityStymphalianArrow(
                        IafEntityRegistry.STYMPHALIAN_ARROW.get(), level, position.x(), position.y(),
                        position.z());
                    entityarrow.pickup = AbstractArrow.Pickup.ALLOWED;
                    entityarrow.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(entityarrow);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.AMPHITHERE_ARROW.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityAmphithereArrow entityarrow = new EntityAmphithereArrow(IafEntityRegistry.AMPHITHERE_ARROW.get(),
                        level, position.x(), position.y(), position.z());
                    entityarrow.pickup = AbstractArrow.Pickup.ALLOWED;
                    entityarrow.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(entityarrow);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.SEA_SERPENT_ARROW.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntitySeaSerpentArrow entityarrow = new EntitySeaSerpentArrow(IafEntityRegistry.SEA_SERPENT_ARROW.get(),
                        level, position.x(), position.y(), position.z());
                    entityarrow.pickup = AbstractArrow.Pickup.ALLOWED;
                    entityarrow.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(entityarrow);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.DRAGONBONE_ARROW.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityDragonArrow entityarrow = new EntityDragonArrow(IafEntityRegistry.DRAGON_ARROW.get(),
                        position.x(), position.y(), position.z(), level);
                    entityarrow.pickup = AbstractArrow.Pickup.ALLOWED;
                    entityarrow.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(entityarrow);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.HYDRA_ARROW.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityHydraArrow entityarrow = new EntityHydraArrow(IafEntityRegistry.HYDRA_ARROW.get(), level,
                        position.x(), position.y(), position.z());
                    entityarrow.pickup = AbstractArrow.Pickup.ALLOWED;
                    entityarrow.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(entityarrow);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.HIPPOGRYPH_EGG.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityHippogryphEgg egg = new EntityHippogryphEgg(IafEntityRegistry.HIPPOGRYPH_EGG.get(), level, position.x(),
                        position.y(), position.z(), stack);
                    egg.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(egg);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.ROTTEN_EGG.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityCockatriceEgg egg = new EntityCockatriceEgg(IafEntityRegistry.COCKATRICE_EGG.get(), position.x(), position.y(),
                        position.z(), level);
                    egg.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(egg);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.DEATHWORM_EGG.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityDeathWormEgg egg = new EntityDeathWormEgg(IafEntityRegistry.DEATH_WORM_EGG.get(), position.x(), position.y(),
                        position.z(), level, false);
                    egg.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(egg);
                    stack.shrink(1);
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(IafItemRegistry.DEATHWORM_EGG_GIGANTIC.get(), new DefaultDispenseItemBehavior() {
                @Override
                protected @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
                    Level level = source.level();
                    Direction direction = source.state().getValue(DispenserBlock.FACING);
                    Position position = DispenserBlock.getDispensePosition(source);
                    EntityDeathWormEgg egg = new EntityDeathWormEgg(IafEntityRegistry.DEATH_WORM_EGG.get(), position.x(), position.y(),
                        position.z(), level, true);
                    egg.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                    level.addFreshEntity(egg);
                    stack.shrink(1);
                    return stack;
                }
            });

            // TODO: Brewing recipes should now be registered via RegisterBrewingRecipesEvent on the MOD bus
            // RegisterBrewingRecipesEvent handler should call:
            //   event.getBuilder().addRecipe(Ingredient.of(createPotion(Potions.WATER)), Ingredient.of(IafItemRegistry.SHINY_SCALES.get()), createPotion(Potions.WATER_BREATHING));
        });
    }

    public static ItemStack createPotion(Holder<Potion> potion) {
        ItemStack stack = new ItemStack(Items.POTION);
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
        return stack;
    }
}
