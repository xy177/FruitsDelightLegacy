package xy177.fruitsdelightlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import xy177.fruitsdelightlegacy.common.compat.bonsai.BonsaiTreesCompat;

@Pseudo
@Mixin(targets = "org.dave.bonsaitrees.trees.TreeShapeRegistry", remap = false)
public abstract class BonsaiTreeShapeRegistryMixin {
    @Inject(method = "reload", at = @At("RETURN"), remap = false)
    private static void fruitsDelightLegacy$restoreShapes(CallbackInfo callback) {
        BonsaiTreesCompat.registerShapes();
    }
}
