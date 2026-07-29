package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.BlockMelon;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;

public final class BlockHamimelon extends BlockMelon {
    private final Supplier<Item> slice;

    public BlockHamimelon(Supplier<Item> slice) {
        this.slice = slice;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return slice.get();
    }
}
