package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.fruitsdelightlegacy.common.effect.LeafPiercingHelper;

@Mixin(EntityFishHook.class)
public abstract class EntityFishHookMixin {
    @Redirect(
        method = "checkCollision",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;rayTraceBlocks(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;ZZZ)Lnet/minecraft/util/math/RayTraceResult;"
        )
    )
    private RayTraceResult fruitsDelightLegacy$ignoreLeaves(World world, Vec3d start, Vec3d end,
                                                             boolean stopOnLiquid, boolean ignoreWithoutBox,
                                                             boolean returnLastMiss) {
        return LeafPiercingHelper.rayTraceBlocks((Entity) (Object) this, world, start, end,
            stopOnLiquid, ignoreWithoutBox, returnLastMiss);
    }
}
