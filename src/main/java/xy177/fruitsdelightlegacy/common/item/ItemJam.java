package xy177.fruitsdelightlegacy.common.item;

import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import xy177.fruitsdelightlegacy.common.food.FoodType;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public final class ItemJam extends FDFoodItem {
    private final Block block;

    public ItemJam(Block block, FruitType fruit) {
        super(FoodType.JELLY, fruit, Collections.emptyList(), false);
        this.block = block;
    }

    @Override
    public String getUnlocalizedName() {
        return block.getUnlocalizedName();
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return block.getUnlocalizedName();
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!player.isSneaking()) {
            return EnumActionResult.PASS;
        }
        ItemStack stack = player.getHeldItem(hand);
        IBlockState clicked = world.getBlockState(pos);
        if (!clicked.getBlock().isReplaceable(world, pos)) {
            pos = pos.offset(facing);
        }
        if (!player.canPlayerEdit(pos, facing, stack) || !world.mayPlace(block, pos, false, facing, player)) {
            return EnumActionResult.FAIL;
        }
        IBlockState placed = block.getDefaultState();
        if (!world.setBlockState(pos, placed, 11)) {
            return EnumActionResult.FAIL;
        }
        SoundType sound = block.getSoundType(placed, world, pos, player);
        world.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS,
            (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip,
                               ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + new TextComponentTranslation(
            "fruits_delight_legacy.tooltip.place").getFormattedText());
        super.addInformation(stack, world, tooltip, flag);
    }
}
