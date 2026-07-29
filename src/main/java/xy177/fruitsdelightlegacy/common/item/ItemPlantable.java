package xy177.fruitsdelightlegacy.common.item;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;

public class ItemPlantable extends Item implements IPlantable {
    private final Block plant;
    private final IBlockState plantedState;
    private final boolean requireSpaceAbove;
    private final EnumPlantType plantType;

    public ItemPlantable(Block plant, IBlockState plantedState, boolean requireSpaceAbove) {
        this(plant, plantedState, requireSpaceAbove, EnumPlantType.Plains);
    }

    public ItemPlantable(Block plant, IBlockState plantedState, boolean requireSpaceAbove,
                         EnumPlantType plantType) {
        this.plant = plant;
        this.plantedState = plantedState;
        this.requireSpaceAbove = requireSpaceAbove;
        this.plantType = plantType;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.getBlockState(pos).getBlock().isReplaceable(world, pos)) {
            pos = pos.offset(facing);
        }
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(pos, facing, stack)
            || !plant.canPlaceBlockAt(world, pos)
            || requireSpaceAbove && !world.isAirBlock(pos.up())) {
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
        return plantType;
    }

    @Override
    public IBlockState getPlant(IBlockAccess world, BlockPos pos) {
        return plantedState;
    }
}
