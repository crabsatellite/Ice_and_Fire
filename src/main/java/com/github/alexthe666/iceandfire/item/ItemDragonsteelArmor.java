package com.github.alexthe666.iceandfire.item;

import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelFireArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelIceArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelLightningArmor;
import static com.github.alexthe666.iceandfire.item.IafItemRegistry.*;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;

public class ItemDragonsteelArmor extends ArmorItem implements IProtectAgainstDragonItem {

    private static final UUID[] ARMOR_MODIFIERS = new UUID[]{UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B"), UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D"), UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E"), UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150")};
    private final Holder<ArmorMaterial> materialHolder;
    private Multimap<Holder<Attribute>, AttributeModifier> attributeModifierMultimap;

    public ItemDragonsteelArmor(Holder<ArmorMaterial> material, int renderIndex, ArmorItem.Type slot) {
        super(material, slot, new Item.Properties()/*.tab(IceAndFire.TAB_ITEMS)*/);
        this.materialHolder = material;
        this.attributeModifierMultimap = createAttributeMap();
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
    private Multimap<Holder<Attribute>, AttributeModifier> createAttributeMap() {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> builder = ImmutableMultimap.builder();
        UUID uuid = ARMOR_MODIFIERS[type.getSlot().getIndex()];
        builder.put(Attributes.ARMOR, new AttributeModifier(uuid, "Armor modifier", materialHolder.value().getDefenseForType(type), AttributeModifier.Operation.ADD_VALUE));
        builder.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(uuid, "Armor toughness", materialHolder.value().toughness(), AttributeModifier.Operation.ADD_VALUE));
        if (this.knockbackResistance > 0) {
            builder.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(uuid, "Armor knockback resistance", this.knockbackResistance, AttributeModifier.Operation.ADD_VALUE));
        }
        return builder.build();
    }

    private Multimap<Holder<Attribute>, AttributeModifier> getOrUpdateAttributeMap() {
        //If the armor values have changed recreate the map
        //There might be a prettier way of accomplishing this but it works
        if (this.attributeModifierMultimap.containsKey(Attributes.ARMOR)
            && !this.attributeModifierMultimap.get(Attributes.ARMOR).isEmpty()
            && this.attributeModifierMultimap.get(Attributes.ARMOR).toArray()[0] instanceof AttributeModifier
            && ((AttributeModifier) this.attributeModifierMultimap.get(Attributes.ARMOR).toArray()[0]).getAmount() != getDefense()
        ) {
            this.attributeModifierMultimap = createAttributeMap();
        }
        return attributeModifierMultimap;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return super.getMaxDamage(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.dragonscales_armor.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @NotNull Multimap<Holder<Attribute>, AttributeModifier> getDefaultAttributeModifiers(@NotNull EquipmentSlot equipmentSlot) {
        return equipmentSlot == this.type.getSlot() ? getOrUpdateAttributeMap() : super.getDefaultAttributeModifiers(equipmentSlot);
    }

    @Override
    public int getDefense() {
        if (this.materialHolder != null)
            return this.materialHolder.value().getDefenseForType(this.getType());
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
