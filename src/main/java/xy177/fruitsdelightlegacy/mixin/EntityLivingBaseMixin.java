package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.fruitsdelightlegacy.common.item.ItemJam;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;
import xy177.fruitsdelightlegacy.common.registry.FDSounds;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {
    @Redirect(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getSlipperiness(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;)F",
            remap = false
        )
    )
    private float fruitsDelightLegacy$astringentFriction(Block block, IBlockState state, IBlockAccess world,
                                                         BlockPos pos, Entity entity) {
        float slipperiness = block.getSlipperiness(state, world, pos, entity);
        return ((EntityLivingBase) (Object) this).isPotionActive(FDEffects.ASTRINGENT)
            ? Math.min(0.6F, slipperiness) : slipperiness;
    }

    @ModifyArg(
        method = "updateItemUse",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;playSound(Lnet/minecraft/util/SoundEvent;FF)V",
            ordinal = 0
        ),
        index = 0
    )
    private SoundEvent fruitsDelightLegacy$useHoneyDrinkSound(SoundEvent original) {
        ItemStack active = ((EntityLivingBase) (Object) this).getActiveItemStack();
        return !active.isEmpty() && active.getItem() instanceof ItemJam ? FDSounds.HONEY_DRINK : original;
    }
}
