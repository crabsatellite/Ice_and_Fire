package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelFireArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelIceArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelLightningArmor;
import static com.github.alexthe666.iceandfire.item.IafItemRegistry.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

public class ItemDragonsteelArmor extends ArmorItem implements IProtectAgainstDragonItem {

    private final Holder<ArmorMaterial> materialHolder;
    private ItemAttributeModifiers cachedAttributeModifiers;

    public ItemDragonsteelArmor(Holder<ArmorMaterial> material, int renderIndex, ArmorItem.Type slot) {
        super(material, slot, new Item.Properties()/*.tab(IceAndFire.TAB_ITEMS)*/);
        this.materialHolder = material;
        this.cachedAttributeModifiers = createAttributeModifiers();
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity LivingEntity, ItemStack itemStack, EquipmentSlot armorSlot, HumanoidModel<?> _default) {
                boolean inner = armorSlot == EquipmentSlot.LEGS || armorSlot == EquipmentSlot.HEAD;
                if (itemStack.getItem() instanceof ItemDragonsteelArmor dragonsteelArmor) {
                    Holder<ArmorMaterial> armorMaterial = dragonsteelArmor.materialHolder;
                    if (armorMaterial == DRAGONSTEEL_FIRE_ARMOR_MATERIAL)
                        return new ModelDragonsteelFireArmor(inner);
                    if (armorMaterial == DRAGONSTEEL_ICE_ARMOR_MATERIAL)
                        return new ModelDragonsteelIceArmor(inner);
                    if (armorMaterial == DRAGONSTEEL_LIGHTNING_ARMOR_MATERIAL)
                        return new ModelDragonsteelLightningArmor(inner);
                }
                return _default;

            }
        });
    }


    //Workaround for armor attributes being registered before the config gets loaded
    private ItemAttributeModifiers createAttributeModifiers() {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation modifierId = ResourceLocation.withDefaultNamespace("armor." + type.getName());
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        builder.add(Attributes.ARMOR, new AttributeModifier(modifierId, (double) materialHolder.value().getDefense(type), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(modifierId, (double) materialHolder.value().toughness(), AttributeModifier.Operation.ADD_VALUE), slotGroup);
        float knockback = materialHolder.value().knockbackResistance();
        if (knockback > 0) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(modifierId, (double) knockback, AttributeModifier.Operation.ADD_VALUE), slotGroup);
        }
        return builder.build();
    }

    private ItemAttributeModifiers getOrUpdateAttributeModifiers() {
        //If the armor values have changed recreate the modifiers
        //There might be a prettier way of accomplishing this but it works
        boolean needsUpdate = false;
        for (ItemAttributeModifiers.Entry entry : this.cachedAttributeModifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ARMOR) && entry.modifier().amount() != getDefense()) {
                needsUpdate = true;
                break;
            }
        }
        if (needsUpdate) {
            this.cachedAttributeModifiers = createAttributeModifiers();
        }
        return cachedAttributeModifiers;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return super.getMaxDamage(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.TooltipContext context, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.dragonscales_armor.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers() {
        return getOrUpdateAttributeModifiers();
    }

    @Override
    public int getDefense() {
        if (this.materialHolder != null)
            return this.materialHolder.value().getDefense(this.getType());
        return super.getDefense();
    }

    public Holder<ArmorMaterial> getMaterialHolder() {
        return materialHolder;
    }

    // TODO: getArmorTexture was removed in 1.21.1 - armor textures are now defined via ArmorMaterial.Layer
    // The texture path is now set in IafArmorMaterial via the Layer ResourceLocation
    public String getArmorTextureLocation(ItemStack stack, Entity entity, EquipmentSlot slot) {
        if (materialHolder == DRAGONSTEEL_FIRE_ARMOR_MATERIAL) {
            return "iceandfire:textures/models/armor/armor_dragonsteel_fire" + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png");
        } else if (materialHolder == IafItemRegistry.DRAGONSTEEL_ICE_ARMOR_MATERIAL) {
            return "iceandfire:textures/models/armor/armor_dragonsteel_ice" + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png");
        } else {
            return "iceandfire:textures/models/armor/armor_dragonsteel_lightning" + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png");
        }
    }
}
