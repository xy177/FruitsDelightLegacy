package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

@Mixin(EntityBoat.class)
public abstract class EntityBoatMixin {
    @Redirect(
        method = "getBoatGlide",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getSlipperiness(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/Entity;)F",
            remap = false
        )
    )
    private float fruitsDelightLegacy$slidingFriction(Block block, IBlockState state, IBlockAccess world,
                                                       BlockPos pos, Entity entity) {
        float slipperiness = block.getSlipperiness(state, world, pos, entity);
        for (Entity passenger : ((EntityBoat) (Object) this).getPassengers()) {
            if (passenger instanceof EntityLivingBase
                && ((EntityLivingBase) passenger).isPotionActive(FDEffects.SLIDING)) {
                return Math.max(0.98F, slipperiness);
            }
        }
        return slipperiness;
    }
}
