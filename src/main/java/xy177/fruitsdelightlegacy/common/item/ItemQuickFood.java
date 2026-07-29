package xy177.fruitsdelightlegacy.common.item;

import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public final class ItemQuickFood extends ItemFood {
    private final boolean fast;

    public ItemQuickFood(int food, float saturation, boolean fast) {
        super(food, saturation, false);
        this.fast = fast;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return fast ? 16 : 32;
    }
}
