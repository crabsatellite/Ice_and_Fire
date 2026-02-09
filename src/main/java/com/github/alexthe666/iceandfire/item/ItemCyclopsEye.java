package com.github.alexthe666.iceandfire.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import javax.annotation.Nullable;

public class ItemCyclopsEye extends Item {

    public ItemCyclopsEye() {
        super(new Item.Properties()/*.tab(IceAndFire.TAB_ITEMS)*/.durability(500));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void inventoryTick(ItemStack stack, @NotNull Level world, @NotNull Entity entity, int itemSlot, boolean isSelected) {
        if (!stack.has(DataComponents.CUSTOM_DATA)) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag()));
        } else {
            if (entity instanceof LivingEntity living) {
                if (living.getMainHandItem() == stack || living.getOffhandItem() == stack) {
                    double range = 15;
                    boolean inflictedDamage = false;
                    for (Mob mobEntity : world.getEntitiesOfClass(Mob.class, new AABB(living.getX() - range, living.getY() - range, living.getZ() - range, living.getX() + range, living.getY() + range, living.getZ() + range))) {
                        if (!mobEntity.is(living) && !mobEntity.isAlliedTo(living) && (mobEntity.getTarget() == living || mobEntity.getLastHurtByMob() == living || mobEntity instanceof Enemy)) {
                            mobEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, 1));
                            inflictedDamage = true;
                        }
                    }
                    if (inflictedDamage) {
                        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                            tag.putInt("HurtingTicks", tag.getInt("HurtingTicks") + 1);
                        });
                    }
                }
                CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
                if (customData != null && customData.copyTag().getInt("HurtingTicks") > 120) {
                    stack.hurtAndBreak(1, living, EquipmentSlot.MAINHAND);
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                        tag.putInt("HurtingTicks", 0);
                    });
                }
            }

        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.iceandfire.cyclops_eye.desc_0").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.iceandfire.cyclops_eye.desc_1").withStyle(ChatFormatting.GRAY));
    }
}
