package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.util.math.RayTraceResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xy177.fruitsdelightlegacy.common.effect.LeafPiercingHelper;

@Mixin(ProjectileHelper.class)
public abstract class ProjectileHelperMixin {
    @Inject(method = "forwardsRaycast", at = @At("HEAD"), cancellable = true)
    private static void fruitsDelightLegacy$ignoreLeaves(Entity projectile, boolean includeEntities,
                                                          boolean ignoreExcludedEntity, Entity excludedEntity,
                                                          CallbackInfoReturnable<RayTraceResult> callback) {
        if (LeafPiercingHelper.isPiercing(projectile)) {
            callback.setReturnValue(LeafPiercingHelper.forwardsRaycast(projectile, includeEntities,
                ignoreExcludedEntity, excludedEntity));
        }
    }
}
