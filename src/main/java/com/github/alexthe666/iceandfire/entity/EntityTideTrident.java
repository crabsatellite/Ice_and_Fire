package com.github.alexthe666.iceandfire.entity;

import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityTideTrident extends ThrownTrident {

    private static final int ADDITIONALPIERCING = 2;
    private int entitiesHit = 0;

    // --- Cached enchantment holder (Issue 3: avoid per-hit registry lookups) ---
    private static Holder<Enchantment> cachedChannelingHolder = null;

    public EntityTideTrident(EntityType<? extends ThrownTrident> type, Level worldIn) {
        super(type, worldIn);
        this.setPickupItemStack(new ItemStack(IafItemRegistry.TIDE_TRIDENT.get()));
    }

    public EntityTideTrident(Level worldIn, LivingEntity thrower, ItemStack thrownStackIn) {
        this(IafEntityRegistry.TIDE_TRIDENT.get(), worldIn);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.1F, thrower.getZ());
        this.setOwner(thrower);
        this.setPickupItemStack(thrownStackIn.copy());
        if (worldIn instanceof ServerLevel serverLevel) {
            this.entityData.set(ID_LOYALTY, (byte) Mth.clamp(
                EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, thrownStackIn, this), 0, 127));
        }
        this.entityData.set(ID_FOIL, thrownStackIn.hasFoil());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity entity = result.getEntity();
        float f = 12.0F;
        Entity entity1 = this.getOwner();
        DamageSource damagesource = this.damageSources().trident(this, entity1 == null ? this : entity1);
        if (this.level() instanceof ServerLevel serverLevel) {
            f = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, damagesource, f);
        }

        entitiesHit++;
        if (entitiesHit >= getMaxPiercing())
            this.dealtDamage = true;
        SoundEvent soundevent = SoundEvents.TRIDENT_HIT;
        if (entity.hurt(damagesource, f)) {
            if (entity.getType() == EntityType.ENDERMAN) {
                return;
            }

            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, entity, damagesource, this.getWeaponItem());
            }

            if (entity instanceof LivingEntity livingentity1) {
                this.doKnockback(livingentity1, damagesource);
                this.doPostHurtEffects(livingentity1);
            }
        }

        float f1 = 1.0F;
        if (this.level() instanceof ServerLevel serverLevel && this.level().isThundering()) {
            if (cachedChannelingHolder == null) {
                cachedChannelingHolder = serverLevel.holderOrThrow(Enchantments.CHANNELING);
            }
            if (EnchantmentHelper.getItemEnchantmentLevel(
                    cachedChannelingHolder,
                    this.getPickupItemStackOrigin()) > 0) {
                BlockPos blockpos = entity.blockPosition();
                if (this.level().canSeeSky(blockpos)) {
                    LightningBolt lightningboltentity = EntityType.LIGHTNING_BOLT.create(this.level());
                    lightningboltentity.moveTo(Vec3.atCenterOf(blockpos));
                    lightningboltentity.setCause(entity1 instanceof ServerPlayer ? (ServerPlayer) entity1 : null);
                    this.level().addFreshEntity(lightningboltentity);
                    soundevent = SoundEvents.TRIDENT_THUNDER.value();
                    f1 = 5.0F;
                }
            }
        }

        this.playSound(soundevent, f1, 1.0F);
    }

    private int getMaxPiercing() {
        return ADDITIONALPIERCING + getPierceLevel();
    }

}