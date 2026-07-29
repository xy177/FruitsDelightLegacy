package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import xy177.fruitsdelightlegacy.common.effect.LeafPiercingHelper;
import xy177.fruitsdelightlegacy.compat.aquaacrobatics.AquaAcrobaticsCompat;

@Mixin(EntityThrowable.class)
public abstract class EntityThrowableMixin extends Entity {
    protected EntityThrowableMixin(World worldIn) {
        super(worldIn);
    }

    @ModifyVariable(
        method = "onUpdate",
        at = @At(value = "STORE", ordinal = 0),
        ordinal = 0
    )
    private RayTraceResult fruitsDelightLegacy$ignoreLeaves(RayTraceResult hit) {
        if (!LeafPiercingHelper.isLeafHit(this, hit)) {
            return hit;
        }
        Vec3d start = new Vec3d(posX, posY, posZ);
        Vec3d end = start.addVector(motionX, motionY, motionZ);
        return LeafPiercingHelper.rayTraceBlocks(this, world, start, end, false,
            AquaAcrobaticsCompat.usesNewProjectileBehavior(this), false);
    }
}
