package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.List;

public class DragonAIMate extends Goal {
    private static final BlockState NEST = IafBlockRegistry.NEST.get().defaultBlockState();
    private static final int SEARCH_COOLDOWN_TICKS = 40;
    private static final double NEAR_SEARCH_RADIUS = 60.0D;
    private static final double FULL_SEARCH_RADIUS = 180.0D;
    // Only do the expensive full-radius search every 3rd search cycle
    private static final int FULL_SEARCH_CYCLE = 3;

    private final EntityDragonBase dragon;
    Level theWorld;
    int spawnBabyDelay;
    double moveSpeed;
    private EntityDragonBase targetMate;

    // Cached mate search state
    private EntityDragonBase cachedMate;
    private int searchCooldown = 0;
    private int searchCycleCount = 0;

    public DragonAIMate(EntityDragonBase dragon, double speedIn) {
        this.dragon = dragon;
        this.theWorld = dragon.level();
        this.moveSpeed = speedIn;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.dragon.isInLove() || !this.dragon.canMove()) {
            return false;
        } else {
            this.targetMate = this.findOrReuseMate();
            return this.targetMate != null;
        }
    }

    /**
     * Returns whether an in-progress Goal should continue executing
     */
    @Override
    public boolean canContinueToUse() {
        return this.targetMate != null && this.targetMate.isAlive() && this.targetMate.isInLove() && this.spawnBabyDelay < 60;
    }

    /**
     * Resets the task
     */
    @Override
    public void stop() {
        this.targetMate = null;
        this.cachedMate = null;
        this.spawnBabyDelay = 0;
    }

    /**
     * Updates the task
     */
    @Override
    public void tick() {
        this.dragon.getLookControl().setLookAt(this.targetMate, 10.0F, this.dragon.getMaxHeadXRot());
        this.dragon.getNavigation().moveTo(targetMate.getX(), targetMate.getY(), targetMate.getZ(), this.moveSpeed);
        this.dragon.setFlying(false);
        this.dragon.setHovering(false);
        ++this.spawnBabyDelay;
        if (this.spawnBabyDelay >= 60 && this.dragon.distanceTo(this.targetMate) < 35) {
            this.spawnBaby();
        }
    }

    /**
     * Returns a cached mate if still valid, otherwise performs a new search
     * with a tiered radius approach to reduce expensive large-radius scans.
     */
    private EntityDragonBase findOrReuseMate() {
        // If we have a cached mate, validate it before reuse
        if (cachedMate != null) {
            if (cachedMate.isAlive() && !cachedMate.isRemoved()
                    && cachedMate.isInLove() && this.dragon.canMate(cachedMate)
                    && this.dragon.distanceToSqr(cachedMate) < FULL_SEARCH_RADIUS * FULL_SEARCH_RADIUS) {
                return cachedMate;
            }
            // Cached mate is no longer valid
            cachedMate = null;
        }

        // Throttle entity searches
        if (searchCooldown > 0) {
            searchCooldown--;
            return null;
        }
        searchCooldown = SEARCH_COOLDOWN_TICKS;

        // Tiered search: try nearby first, only expand to full radius periodically
        searchCycleCount++;
        double radius;
        if (searchCycleCount % FULL_SEARCH_CYCLE == 0) {
            radius = FULL_SEARCH_RADIUS;
        } else {
            radius = NEAR_SEARCH_RADIUS;
        }

        cachedMate = getNearbyMate(radius);
        return cachedMate;
    }

    /**
     * Loops through nearby animals and finds another animal of the same type that can be mated with. Returns the first
     * valid mate found.
     */
    private EntityDragonBase getNearbyMate(double searchRadius) {
        List<? extends EntityDragonBase> list = this.theWorld.getEntitiesOfClass(this.dragon.getClass(), this.dragon.getBoundingBox().inflate(searchRadius, searchRadius, searchRadius));
        double d0 = Double.MAX_VALUE;
        EntityDragonBase mate = null;
        for (EntityDragonBase partner : list) {
            if (this.dragon.canMate(partner)) {
                double d1 = this.dragon.distanceToSqr(partner);
                if (d1 < d0) { // find min distance
                    mate = partner;
                    d0 = d1;
                }
            }
        }
        return mate;
    }

    /**
     * Spawns a baby animal of the same type.
     */
    private void spawnBaby() {

        EntityDragonEgg egg = this.dragon.createEgg(this.targetMate);

        if (egg != null) {
//            PlayerEntity PlayerEntity = this.dragon.getLoveCause();
//
//            if (PlayerEntity == null && this.targetMate.getLoveCause() != null) {
//                PlayerEntity = this.targetMate.getLoveCause();
//            }

            this.dragon.setAge(6000);
            this.targetMate.setAge(6000);
            this.dragon.resetLove();
            this.targetMate.resetLove();
            int nestX = (int) (this.dragon.isMale() ? this.targetMate.getX() : this.dragon.getX());
            int nestY = (int) (this.dragon.isMale() ? this.targetMate.getY() : this.dragon.getY()) - 1;
            int nestZ = (int) (this.dragon.isMale() ? this.targetMate.getZ() : this.dragon.getZ());

            egg.moveTo(nestX - 0.5F, nestY + 1F, nestZ - 0.5F, 0.0F, 0.0F);
            this.theWorld.addFreshEntity(egg);
            RandomSource random = this.dragon.getRandom();

            for (int i = 0; i < 17; ++i) {
                final double d0 = random.nextGaussian() * 0.02D;
                final double d1 = random.nextGaussian() * 0.02D;
                final double d2 = random.nextGaussian() * 0.02D;
                final double d3 = random.nextDouble() * this.dragon.getBbWidth() * 2.0D - this.dragon.getBbWidth();
                final double d4 = 0.5D + random.nextDouble() * this.dragon.getBbHeight();
                final double d5 = random.nextDouble() * this.dragon.getBbWidth() * 2.0D - this.dragon.getBbWidth();
                this.theWorld.addParticle(ParticleTypes.HEART, this.dragon.getX() + d3, this.dragon.getY() + d4, this.dragon.getZ() + d5, d0, d1, d2);
            }
            BlockPos eggPos = new BlockPos(nestX - 2, nestY, nestZ - 2);
            BlockPos dirtPos = eggPos.offset(1, 0, 1);

            for (int x = 0; x < 3; x++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos add = eggPos.offset(x, 0, z);
                    BlockState prevState = theWorld.getBlockState(add);
                    if (prevState.canBeReplaced() || theWorld.getBlockState(add).is(BlockTags.DIRT) || theWorld.getBlockState(add).getDestroySpeed(theWorld, add) < 5F || theWorld.getBlockState(add).getDestroySpeed(theWorld, add) >= 0F) {
                        theWorld.setBlockAndUpdate(add, NEST);
                    }
                }
            }
            if (theWorld.getBlockState(dirtPos).canBeReplaced() || theWorld.getBlockState(dirtPos) == NEST) {
                theWorld.setBlockAndUpdate(dirtPos, Blocks.DIRT_PATH.defaultBlockState());
            }
            if (this.theWorld.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                this.theWorld.addFreshEntity(new ExperienceOrb(this.theWorld, this.dragon.getX(), this.dragon.getY(), this.dragon.getZ(), random.nextInt(15) + 10));
            }
        }
    }
}