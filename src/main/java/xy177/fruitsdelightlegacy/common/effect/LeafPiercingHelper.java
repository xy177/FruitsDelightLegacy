package xy177.fruitsdelightlegacy.common.effect;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityLlamaSpit;
import net.minecraft.entity.projectile.EntityShulkerBullet;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IThrowableEntity;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;
import xy177.fruitsdelightlegacy.mixin.ShulkerBulletAccessor;

public final class LeafPiercingHelper {
    public static final String TAG = FruitsDelightLegacy.MODID + ":leaf_piercing";

    private LeafPiercingHelper() {
    }

    public static void markIfApplicable(Entity projectile) {
        EntityLivingBase owner = getOwner(projectile);
        if (owner != null && owner.isPotionActive(FDEffects.LEAF_PIERCING)) {
            projectile.addTag(TAG);
        }
    }

    public static boolean isPiercing(Entity projectile) {
        return projectile.getTags().contains(TAG);
    }

    public static boolean isLeafHit(Entity projectile, RayTraceResult hit) {
        if (!isPiercing(projectile) || hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        return projectile.world.getBlockState(pos).getBlock()
            .isLeaves(projectile.world.getBlockState(pos), projectile.world, pos);
    }

    public static RayTraceResult rayTraceBlocks(Entity projectile, World world, Vec3d start, Vec3d end,
                                                 boolean stopOnLiquid, boolean ignoreWithoutBox,
                                                 boolean returnLastMiss) {
        if (!isPiercing(projectile)) {
            return world.rayTraceBlocks(start, end, stopOnLiquid, ignoreWithoutBox, returnLastMiss);
        }

        Vec3d direction = end.subtract(start);
        double length = direction.lengthVector();
        if (length < 1.0E-7D) {
            return null;
        }
        Vec3d unit = direction.scale(1.0D / length);
        Vec3d cursor = start;

        for (int i = 0; i < 200; i++) {
            RayTraceResult hit = world.rayTraceBlocks(cursor, end, stopOnLiquid, ignoreWithoutBox, returnLastMiss);
            if (hit == null || !isLeafBlock(world, hit)) {
                return hit;
            }
            cursor = advancePastBlock(hit.hitVec, hit.getBlockPos(), unit);
            if (start.squareDistanceTo(cursor) >= start.squareDistanceTo(end)) {
                return null;
            }
        }
        return null;
    }

    public static RayTraceResult rayTraceBlocks(Entity projectile, World world, Vec3d start, Vec3d end) {
        return rayTraceBlocks(projectile, world, start, end, false, false, false);
    }

    public static RayTraceResult forwardsRaycast(Entity projectile, boolean includeEntities,
                                                  boolean ignoreExcludedEntity, Entity excludedEntity) {
        Vec3d start = projectile.getPositionVector();
        Vec3d end = start.addVector(projectile.motionX, projectile.motionY, projectile.motionZ);
        RayTraceResult hit = rayTraceBlocks(projectile, projectile.world, start, end, false, true, false);

        if (!includeEntities) {
            return hit;
        }
        Vec3d entityEnd = hit == null ? end : hit.hitVec;
        Entity closest = null;
        double closestDistance = 0.0D;
        AxisAlignedBB search = projectile.getEntityBoundingBox()
            .expand(projectile.motionX, projectile.motionY, projectile.motionZ).grow(1.0D);
        List<Entity> candidates = projectile.world.getEntitiesWithinAABBExcludingEntity(projectile, search);

        for (Entity candidate : candidates) {
            if (!candidate.canBeCollidedWith()
                || (!ignoreExcludedEntity && candidate.isEntityEqual(excludedEntity)) || candidate.noClip) {
                continue;
            }
            RayTraceResult entityHit = candidate.getEntityBoundingBox().grow(0.30000001192092896D)
                .calculateIntercept(start, entityEnd);
            if (entityHit == null) {
                continue;
            }
            double distance = start.squareDistanceTo(entityHit.hitVec);
            if (distance < closestDistance || closestDistance == 0.0D) {
                closest = candidate;
                closestDistance = distance;
            }
        }
        return closest == null ? hit : new RayTraceResult(closest);
    }

    private static EntityLivingBase getOwner(Entity projectile) {
        Entity owner = null;
        if (projectile instanceof EntityArrow) {
            owner = ((EntityArrow) projectile).shootingEntity;
        } else if (projectile instanceof EntityThrowable) {
            owner = ((EntityThrowable) projectile).getThrower();
        } else if (projectile instanceof EntityFireball) {
            owner = ((EntityFireball) projectile).shootingEntity;
        } else if (projectile instanceof EntityFishHook) {
            owner = ((EntityFishHook) projectile).getAngler();
        } else if (projectile instanceof EntityLlamaSpit) {
            owner = ((EntityLlamaSpit) projectile).owner;
        } else if (projectile instanceof EntityShulkerBullet) {
            owner = ((ShulkerBulletAccessor) projectile).fruitsDelightLegacy$getOwner();
        } else if (projectile instanceof IThrowableEntity) {
            owner = ((IThrowableEntity) projectile).getThrower();
        }
        return owner instanceof EntityLivingBase ? (EntityLivingBase) owner : null;
    }

    private static boolean isLeafBlock(World world, RayTraceResult hit) {
        if (hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        return world.getBlockState(pos).getBlock().isLeaves(world.getBlockState(pos), world, pos);
    }

    private static Vec3d advancePastBlock(Vec3d hit, BlockPos pos, Vec3d unit) {
        double distance = Double.POSITIVE_INFINITY;
        distance = Math.min(distance, distanceToBoundary(hit.x, pos.getX(), unit.x));
        distance = Math.min(distance, distanceToBoundary(hit.y, pos.getY(), unit.y));
        distance = Math.min(distance, distanceToBoundary(hit.z, pos.getZ(), unit.z));
        if (!Double.isFinite(distance)) {
            return hit;
        }
        return hit.add(unit.scale(Math.max(0.0D, distance) + 1.0E-4D));
    }

    private static double distanceToBoundary(double coordinate, int blockCoordinate, double direction) {
        if (direction > 1.0E-7D) {
            return Math.max(0.0D, (blockCoordinate + 1.0D - coordinate) / direction);
        }
        if (direction < -1.0E-7D) {
            return Math.max(0.0D, (blockCoordinate - coordinate) / direction);
        }
        return Double.POSITIVE_INFINITY;
    }
}
