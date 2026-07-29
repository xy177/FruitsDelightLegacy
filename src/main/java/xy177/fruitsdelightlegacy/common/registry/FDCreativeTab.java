package xy177.fruitsdelightlegacy.common.registry;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import xy177.fruitsdelightlegacy.common.food.FDDrink;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public final class FDCreativeTab extends CreativeTabs {
    public static final FDCreativeTab INSTANCE = new FDCreativeTab();

    private static final FruitType[] CRATE_ORDER = {
        FruitType.PEAR,
        FruitType.HAWBERRY,
        FruitType.LYCHEE,
        FruitType.MANGO,
        FruitType.PERSIMMON,
        FruitType.PEACH,
        FruitType.ORANGE,
        FruitType.MANGOSTEEN,
        FruitType.BAYBERRY,
        FruitType.KIWI,
        FruitType.FIG,
        FruitType.BLUEBERRY,
        FruitType.LEMON,
        FruitType.CRANBERRY,
        FruitType.PINEAPPLE,
        FruitType.APPLE
    };

    private FDCreativeTab() {
        super("fruits_delight_legacy");
    }

    @Override
    public ItemStack getTabIconItem() {
        return FDItems.getTabIcon();
    }

    @Override
    public void displayAllRelevantItems(NonNullList<ItemStack> items) {
        for (FDPlants.Tree tree : FDPlants.Tree.values()) {
            FruitType fruit = tree.getFruitType();
            add(items, FDPlants.TREE_LEAVES.get(fruit));
            add(items, FDPlants.TREE_SAPLINGS.get(fruit));
            if (tree == FDPlants.Tree.DURIAN) {
                add(items, FDPlants.DURIAN);
                add(items, FDItems.DURIAN_HELMET);
                add(items, FDItems.DURIAN_SHELL);
            } else if (tree != FDPlants.Tree.APPLE) {
                add(items, fruit.getFruit());
            }
        }

        add(items, FDPlants.BLUEBERRY_BUSH);
        add(items, FruitType.BLUEBERRY.getFruit());
        add(items, FDPlants.LEMON_TREE);
        add(items, FruitType.LEMON.getFruit());
        add(items, FDItems.LEMON_SEEDS);
        add(items, FruitType.CRANBERRY.getFruit());

        add(items, FDPlants.HAMIMELON);
        add(items, FruitType.HAMIMELON.getFruit());
        add(items, FDItems.HAMIMELON_SEEDS);

        add(items, FDPlants.WILD_PINEAPPLE);
        add(items, FDItems.PINEAPPLE);
        add(items, FruitType.PINEAPPLE.getFruit());
        add(items, FDItems.PINEAPPLE_SAPLING);

        for (FruitType fruit : FruitType.values()) {
            add(items, FDItems.JELLIES.get(fruit));
        }
        for (FruitType fruit : FruitType.values()) {
            add(items, FDItems.JELLOS.get(fruit));
        }
        for (FDDrink drink : FDDrink.values()) {
            add(items, FDItems.DRINKS.get(drink));
        }
        for (FDFood food : FDFood.values()) {
            add(items, FDItems.FOODS.get(food));
        }

        add(items, FDItems.PINEAPPLE_FRIED_RICE);
        add(items, FDItems.FIG_PUDDING);
        for (FruitType fruit : CRATE_ORDER) {
            add(items, FDBlocks.CRATES.get(fruit));
        }
        for (FruitType fruit : FruitType.values()) {
            add(items, FDBlocks.JELLY_BLOCKS.get(fruit));
        }
        for (FruitType fruit : FruitType.values()) {
            add(items, FDBlocks.JELLO_BLOCKS.get(fruit));
        }

        // These local items replace modern vanilla fruits, which are not entries in the source mod's tab.
        addLocalFallback(items, FruitType.GLOWBERRY);
        addLocalFallback(items, FruitType.SWEETBERRY);
    }

    private static void addLocalFallback(NonNullList<ItemStack> items, FruitType fruit) {
        if (FDItems.usesLocalFruit(fruit)) {
            add(items, fruit.getFruit());
        }
    }

    private static void add(NonNullList<ItemStack> items, Block block) {
        add(items, block == null ? null : Item.getItemFromBlock(block));
    }

    private static void add(NonNullList<ItemStack> items, Item item) {
        if (item != null && item != Items.AIR) {
            item.getSubItems(INSTANCE, items);
        }
    }
}
