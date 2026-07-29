package xy177.fruitsdelightlegacy.common.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import xy177.fruitsdelightlegacy.common.food.FDFood;

public final class ItemMangosteenCake extends FDFoodItem {
    private final ItemBlock placer;

    public ItemMangosteenCake(Block block) {
        super(FDFood.MANGOSTEEN_CAKE.type, FDFood.MANGOSTEEN_CAKE.fruit,
            FDFood.MANGOSTEEN_CAKE.effects, false);
        placer = new ItemBlock(block);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        return player.isSneaking()
            ? placer.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ)
            : EnumActionResult.PASS;
    }

    @Override
    public String getUnlocalizedName() {
        return placer.getUnlocalizedName();
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return placer.getUnlocalizedName(stack);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip,
                               ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + new TextComponentTranslation(
            "fruits_delight_legacy.tooltip.place").getFormattedText());
        super.addInformation(stack, world, tooltip, flag);
    }
}
