package xy177.fruitsdelightlegacy.common.block;

import com.wdcftgg.farmersdelightlegacy.common.block.BlockFeast;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

public final class BlockPineappleFriedRice extends BlockFeast {
    private static final AxisAlignedBB FULL_SHAPE = new AxisAlignedBB(1.0D / 16.0D, 0.0D, 1.0D / 16.0D,
        15.0D / 16.0D, 8.0D / 16.0D, 15.0D / 16.0D);
    private static final AxisAlignedBB PARTIAL_SHAPE = new AxisAlignedBB(1.0D / 16.0D, 0.0D, 1.0D / 16.0D,
        15.0D / 16.0D, 7.0D / 16.0D, 15.0D / 16.0D);

    public BlockPineappleFriedRice() {
        super(4, "fried_rice", "minecraft:bowl", true);
    }

    @Override
    protected ItemStack getServingStackForServings(int servings) {
        return new ItemStack(FDItems.FOODS.get(FDFood.BOWL_OF_PINEAPPLE_FRIED_RICE));
    }

    @Override
    public ItemStack getCookingPotServingStack() {
        return getServingStackForServings(getMaxServings());
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return state.getValue(getServingsProperty()) == getMaxServings() ? FULL_SHAPE : PARTIAL_SHAPE;
    }
}
