package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.entity.EntityDeathWorm;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class DeathWormAIFindSandTarget extends Goal {
    private final EntityDeathWorm mob;
    private int range;

    // Performance: tick-based cooldown to avoid running the expensive block search every tick
    private int searchCooldown = 0;
    private static final int SEARCH_COOLDOWN_TICKS = 30;

    // Performance: cache the last found target to reuse if still valid
    private BlockPos cachedTarget = null;

    // Performance: cap the number of candidates collected to avoid scanning the entire volume
    private static final int MAX_CANDIDATES = 64;

    public DeathWormAIFindSandTarget(EntityDeathWorm mob, int range) {
        this.mob = mob;
        this.range = range;
    }

    @Override
    public boolean canUse() {
        if (this.mob.getTarget() != null) {
            return false;
        }

        if (!this.mob.isInSand() || this.mob.isPassenger() || this.mob.isVehicle()) {
            return false;
        }
        if (this.mob.getRandom().nextFloat() < 0.5F) {
            final Path path = this.mob.getNavigation().getPath();
            if (path != null /*
             * || !this.mob.getNavigator().noPath() && !isDirectPathBetweenPoints(this.mob,
             * this.mob.getPositionVec(), new Vector3d(path.getFinalPathPoint().x,
             * path.getFinalPathPoint().y, path.getFinalPathPoint().z))
             */) {
                this.mob.getNavigation().stop();
            }
            if (this.mob.getNavigation().isDone() /* && !this.mob.getMoveControl().hasWanted()*/) {
                BlockPos vec3 = this.findSandTarget();
                if (vec3 != null) {
                    this.mob.getMoveControl().setWantedPosition(vec3.getX(), vec3.getY(), vec3.getZ(), 1.0);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    public BlockPos findSandTarget() {
        if (this.mob.getTarget() == null || !this.mob.getTarget().isAlive()) {
            // Performance: use tick-based cooldown to avoid scanning every tick
            if (searchCooldown > 0) {
                searchCooldown--;
                // Return cached target if it's still valid (block is still sand)
                if (cachedTarget != null && this.mob.level().getBlockState(cachedTarget).is(BlockTags.SAND)) {
                    return cachedTarget;
                }
                return null;
            }
            searchCooldown = SEARCH_COOLDOWN_TICKS;

            List<BlockPos> sand = new ArrayList<>();
            // Performance: reuse a MutableBlockPos instead of allocating a new BlockPos per iteration
            BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
            // Performance: cache the level reference outside the loop to avoid repeated method calls
            Level level = this.mob.level();
            if (this.mob.isTame() && this.mob.getWormHome() != null) {
                range = 25;
                int homeX = this.mob.getWormHome().getX();
                int homeY = this.mob.getWormHome().getY();
                int homeZ = this.mob.getWormHome().getZ();
                Vec3 mobPos = this.mob.position();
                for (int x = homeX - range; x < homeX + range; x++) {
                    for (int y = homeY - range; y < homeY + range; y++) {
                        for (int z = homeZ - range; z < homeZ + range; z++) {
                            mutablePos.set(x, y, z);
                            if (level.getBlockState(mutablePos).is(BlockTags.SAND) && isDirectPathBetweenPoints(this.mob, mobPos, new Vec3(x, y, z))) {
                                sand.add(mutablePos.immutable());
                                // Performance: early exit once we have enough candidates
                                if (sand.size() >= MAX_CANDIDATES) {
                                    break;
                                }
                            }
                        }
                        if (sand.size() >= MAX_CANDIDATES) break;
                    }
                    if (sand.size() >= MAX_CANDIDATES) break;
                }
            } else {
                int mobX = (int) this.mob.getX();
                int mobY = (int) this.mob.getY();
                int mobZ = (int) this.mob.getZ();
                Vec3 mobPos = this.mob.position();
                for (int x = mobX - range; x < mobX + range; x++) {
                    for (int y = mobY - range; y < mobY + range; y++) {
                        for (int z = mobZ - range; z < mobZ + range; z++) {
                            mutablePos.set(x, y, z);
                            if (level.getBlockState(mutablePos).is(BlockTags.SAND) && isDirectPathBetweenPoints(this.mob, mobPos, new Vec3(x, y, z))) {
                                sand.add(mutablePos.immutable());
                                // Performance: early exit once we have enough candidates
                                if (sand.size() >= MAX_CANDIDATES) {
                                    break;
                                }
                            }

                        }
                        if (sand.size() >= MAX_CANDIDATES) break;
                    }
                    if (sand.size() >= MAX_CANDIDATES) break;
                }
            }

            if (!sand.isEmpty()) {
                BlockPos result = sand.get(this.mob.getRandom().nextInt(sand.size()));
                cachedTarget = result;
                return result;
            }
        } else {
            BlockPos blockpos1 = this.mob.getTarget().blockPosition();
            return new BlockPos(blockpos1.getX(), blockpos1.getY() - 1, blockpos1.getZ());
        }
        return null;
    }

    public boolean isDirectPathBetweenPoints(Entity entity, Vec3 vec1, Vec3 vec2) {
        return true;
    }
}
