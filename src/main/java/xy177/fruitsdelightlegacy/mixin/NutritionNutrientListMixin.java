package xy177.fruitsdelightlegacy.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import xy177.fruitsdelightlegacy.common.compat.nutrition.NutritionCompat;

@Pseudo
@Mixin(targets = "ca.wescook.nutrition.nutrients.NutrientList", remap = false)
public abstract class NutritionNutrientListMixin {
    @Inject(method = "register(Ljava/util/List;)V", at = @At("RETURN"), remap = false)
    private static void fruitsDelightLegacy$restoreFoods(List<?> nutrients, CallbackInfo callback) {
        NutritionCompat.registerFoods();
    }
}
