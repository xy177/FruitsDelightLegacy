package xy177.fruitsdelightlegacy.common.item;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;

public final class ItemPlantableFood extends ItemFood implements IPlantable {
    private final Block plant;
    private final IBlockState plantedState;
    private final boolean fast;

    public ItemPlantableFood(int food, float saturation, boolean fast, Block plant, IBlockState plantedState) {
        super(food, saturation, false);
        this.fast = fast;
        this.plant = plant;
        this.plantedState = plantedState;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return fast ? 16 : 32;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.getBlockState(pos).getBlock().isReplaceable(world, pos)) {
            pos = pos.offset(facing);
        }
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(pos, facing, stack) || !plant.canPlaceBlockAt(world, pos)) {
            return EnumActionResult.FAIL;
        }
        if (!world.setBlockState(pos, plantedState, 11)) {
            return EnumActionResult.FAIL;
        }
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess world, BlockPos pos) {
        return EnumPlantType.Plains;
    }

    @Override
    public IBlockState getPlant(IBlockAccess world, BlockPos pos) {
        return plantedState;
    }
}
