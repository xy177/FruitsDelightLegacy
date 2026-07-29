package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xy177.fruitsdelightlegacy.common.effect.FoodStatsOwner;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

@Mixin(FoodStats.class)
public abstract class FoodStatsMixin implements FoodStatsOwner {
    @Shadow
    private int foodLevel;
    @Shadow
    private float foodSaturationLevel;
    @Unique
    private EntityPlayer fruitsDelightLegacy$player;

    @Override
    public void fruitsDelightLegacy$setPlayer(EntityPlayer player) {
        fruitsDelightLegacy$player = player;
    }

    @Inject(method = "addStats(IF)V", at = @At("HEAD"), cancellable = true)
    private void fruitsDelightLegacy$digestOverflow(int food, float saturationModifier, CallbackInfo callback) {
        int overflow = food + foodLevel - 20;
        if (overflow <= 0 || fruitsDelightLegacy$player == null
            || !fruitsDelightLegacy$player.isPotionActive(FDEffects.DIGESTING)) {
            return;
        }
        foodLevel = Math.min(foodLevel + food, 20);
        foodSaturationLevel = Math.min(
            foodSaturationLevel + food * saturationModifier * 2.0F + overflow,
            foodLevel
        );
        callback.cancel();
    }
}
