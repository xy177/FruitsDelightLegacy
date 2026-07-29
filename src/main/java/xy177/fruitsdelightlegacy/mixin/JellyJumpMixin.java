package xy177.fruitsdelightlegacy.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import xy177.fruitsdelightlegacy.common.block.BlockJellyFamily;

@Mixin(EntityLivingBase.class)
public abstract class JellyJumpMixin {
    @Inject(method = "jump", at = @At("RETURN"))
    private void fruitsDelightLegacy$applyJellyJumpFactor(CallbackInfo ci) {
        EntityLivingBase entity = (EntityLivingBase) (Object) this;
        BlockPos below = new BlockPos(entity.posX,
            entity.getEntityBoundingBox().minY - 0.2D, entity.posZ);
        if (entity.world.getBlockState(below).getBlock() instanceof BlockJellyFamily) {
            BlockJellyFamily block = (BlockJellyFamily) entity.world.getBlockState(below).getBlock();
            if (block.kind == BlockJellyFamily.Kind.JELLY) {
                entity.motionY *= 0.5D;
            }
        }
    }
}
