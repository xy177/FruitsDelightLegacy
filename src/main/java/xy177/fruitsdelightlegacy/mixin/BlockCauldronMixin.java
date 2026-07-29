package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.block.BlockCauldron;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xy177.fruitsdelightlegacy.common.event.FDCauldronEvents;

@Mixin(BlockCauldron.class)
public abstract class BlockCauldronMixin {
    @Inject(method = "onEntityCollidedWithBlock", at = @At("TAIL"))
    private void fruitsDelightLegacy$handleDroppedIngredient(World world, BlockPos pos,
                                                              IBlockState state, Entity entity,
                                                              CallbackInfo callback) {
        if (world.isRemote || !(entity instanceof EntityItem)
            || entity.getEntityBoundingBox().minY > pos.getY() + 0.9375D
            || entity.getEntityBoundingBox().maxY < pos.getY() + 0.25D) {
            return;
        }
        EntityItem itemEntity = (EntityItem) entity;
        ItemStack stack = itemEntity.getItem();
        if (!FDCauldronEvents.tryDispenseIntoCauldron(world, pos, stack)) {
            return;
        }
        if (stack.isEmpty()) {
            itemEntity.setDead();
        } else {
            itemEntity.setItem(stack);
        }
    }
}
