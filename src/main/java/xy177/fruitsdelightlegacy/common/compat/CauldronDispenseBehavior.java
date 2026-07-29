package xy177.fruitsdelightlegacy.common.compat;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import xy177.fruitsdelightlegacy.common.event.FDCauldronEvents;

public final class CauldronDispenseBehavior extends BehaviorDefaultDispenseItem {
    @Override
    protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
        EnumFacing facing = source.getBlockState().getValue(BlockDispenser.FACING);
        BlockPos target = source.getBlockPos().offset(facing);
        return FDCauldronEvents.tryDispenseIntoCauldron(source.getWorld(), target, stack)
            ? stack : super.dispenseStack(source, stack);
    }
}
