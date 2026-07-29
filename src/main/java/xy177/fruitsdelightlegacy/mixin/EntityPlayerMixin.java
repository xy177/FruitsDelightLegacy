package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xy177.fruitsdelightlegacy.common.effect.FoodStatsOwner;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;
import xy177.fruitsdelightlegacy.compat.aquaacrobatics.AquaAcrobaticsCompat;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin extends EntityLivingBase {
    protected EntityPlayerMixin(World worldIn) {
        super(worldIn);
    }

    @ModifyVariable(method = "canEat", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean fruitsDelightLegacy$appetizing(boolean ignoreHunger) {
        return ignoreHunger || isPotionActive(FDEffects.APPETIZING);
    }

    @Inject(method = "getFoodStats", at = @At("RETURN"))
    private void fruitsDelightLegacy$attachFoodStatsOwner(CallbackInfoReturnable<FoodStats> callback) {
        ((FoodStatsOwner) callback.getReturnValue()).fruitsDelightLegacy$setPlayer((EntityPlayer) (Object) this);
    }

    @Inject(method = "updateSize", at = @At("HEAD"), cancellable = true)
    private void fruitsDelightLegacy$updateShrinking(CallbackInfo callback) {
        boolean shouldShrink = !AquaAcrobaticsCompat.isLoaded() && isSneaking()
            && isPotionActive(FDEffects.SHRINKING);
        if (!shouldShrink) {
            return;
        }
        float normalWidth = 0.6F;
        float normalHeight;
        if (isElytraFlying()) {
            normalHeight = 0.6F;
        } else if (isPlayerSleeping()) {
            normalWidth = 0.2F;
            normalHeight = 0.2F;
        } else {
            normalHeight = 1.65F;
        }
        setSize(normalWidth * 0.5F, normalHeight * 0.5F);
        callback.cancel();
    }
}
