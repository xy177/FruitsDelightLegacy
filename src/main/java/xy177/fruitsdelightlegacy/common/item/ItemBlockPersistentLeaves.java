package xy177.fruitsdelightlegacy.common.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

public final class ItemBlockPersistentLeaves extends ItemBlock {
    public ItemBlockPersistentLeaves(Block block) {
        super(block);
    }

    @Override
    public int getMetadata(int damage) {
        return block.getMetaFromState(block.getDefaultState());
    }
}
