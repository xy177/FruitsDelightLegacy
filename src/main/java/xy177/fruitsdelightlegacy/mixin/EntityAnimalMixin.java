package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

@Mixin(EntityAnimal.class)
public abstract class EntityAnimalMixin {
    @Inject(method = "processInteract", at = @At("HEAD"), cancellable = true)
    private void fruitsDelightLegacy$preventLove(EntityPlayer player, EnumHand hand,
                                                  CallbackInfoReturnable<Boolean> callback) {
        EntityAnimal self = (EntityAnimal) (Object) this;
        ItemStack held = player.getHeldItem(hand);
        if (self.isPotionActive(FDEffects.DISGUSTED) && self.getGrowingAge() == 0 && !self.isInLove()
            && self.isBreedingItem(held)) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "canMateWith", at = @At("HEAD"), cancellable = true)
    private void fruitsDelightLegacy$preventMating(EntityAnimal other,
                                                    CallbackInfoReturnable<Boolean> callback) {
        EntityAnimal self = (EntityAnimal) (Object) this;
        if (self.isPotionActive(FDEffects.DISGUSTED) || other.isPotionActive(FDEffects.DISGUSTED)) {
            callback.setReturnValue(false);
        }
    }
}
