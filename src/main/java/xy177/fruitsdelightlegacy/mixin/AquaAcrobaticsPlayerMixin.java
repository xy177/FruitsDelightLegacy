package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;
import xy177.fruitsdelightlegacy.compat.aquaacrobatics.AquaAcrobaticsCompat;

@Mixin(value = EntityPlayer.class, priority = 900)
public abstract class AquaAcrobaticsPlayerMixin {
    @Dynamic("Added to EntityPlayer by Aqua Acrobatics")
    @Inject(method = "updatePose", at = @At("HEAD"), cancellable = true, remap = false)
    private void fruitsDelightLegacy$useShrinkingPose(CallbackInfo callback) {
        if (fruitsDelightLegacy$shouldForceCrawling()
            && AquaAcrobaticsCompat.forceCrawlingPose((EntityPlayer) (Object) this)) {
            callback.cancel();
        }
    }

    @Dynamic("Added to EntityPlayer by Aqua Acrobatics")
    @Inject(method = "isResizingAllowed", at = @At("HEAD"), cancellable = true, remap = false)
    private void fruitsDelightLegacy$allowShrinkingResize(CallbackInfoReturnable<Boolean> callback) {
        if (fruitsDelightLegacy$shouldForceCrawling()) {
            callback.setReturnValue(true);
        }
    }

    private boolean fruitsDelightLegacy$shouldForceCrawling() {
        EntityPlayer player = (EntityPlayer) (Object) this;
        return player.isPotionActive(FDEffects.SHRINKING)
            && AquaAcrobaticsCompat.isActuallySneaking(player);
    }
}
