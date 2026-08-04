package xy177.fruitsdelightlegacy.common.registry;

import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockSand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public final class FDOreDictionary {
    public static final String CROP_SWEET_BERRY = "cropSweetBerry";
    public static final String SOIL_PINEAPPLE = "soilPineapple";
    private static boolean registered;

    private FDOreDictionary() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        FDItems.bootstrap();

        registerFruit("cropBayberry", FruitType.BAYBERRY);
        registerFruit("cropBlueberry", FruitType.BLUEBERRY);
        registerFruit("cropCranberry", FruitType.CRANBERRY);
        registerFruit("cropFig", FruitType.FIG);
        registerFruit("cropHawberry", FruitType.HAWBERRY);
        registerFruit("cropKiwi", FruitType.KIWI);
        registerFruit("cropLemon", FruitType.LEMON);
        registerFruit("cropLychee", FruitType.LYCHEE);
        registerFruit("cropMango", FruitType.MANGO);
        registerFruit("cropMangosteen", FruitType.MANGOSTEEN);
        registerFruit("cropOrange", FruitType.ORANGE);
        registerFruit("cropPeach", FruitType.PEACH);
        registerFruit("cropPear", FruitType.PEAR);
        registerFruit("cropPersimmon", FruitType.PERSIMMON);
        registerFruit(CROP_SWEET_BERRY, FruitType.SWEETBERRY);
        OreDictionary.registerOre(SOIL_PINEAPPLE,
            new ItemStack(Blocks.SAND, 1, BlockSand.EnumType.SAND.getMetadata()));
        OreDictionary.registerOre(SOIL_PINEAPPLE,
            new ItemStack(Blocks.SAND, 1, BlockSand.EnumType.RED_SAND.getMetadata()));
        OreDictionary.registerOre(SOIL_PINEAPPLE,
            new ItemStack(Blocks.DIRT, 1, BlockDirt.DirtType.COARSE_DIRT.getMetadata()));
        for (net.minecraft.block.Block leaves : FDPlants.TREE_LEAVES.values()) {
            OreDictionary.registerOre("treeLeaves", new ItemStack(leaves));
        }
    }

    public static boolean isPineappleSoil(IBlockState state) {
        ItemStack soil = new ItemStack(state.getBlock(), 1, state.getBlock().getMetaFromState(state));
        return matchesOre(SOIL_PINEAPPLE, soil) || matchesOre("sand", soil);
    }

    public static boolean isSweetBerry(ItemStack stack) {
        return matchesOre(CROP_SWEET_BERRY, stack);
    }

    private static boolean matchesOre(String oreName, ItemStack stack) {
        for (ItemStack candidate : OreDictionary.getOres(oreName, false)) {
            if (OreDictionary.itemMatches(candidate, stack, false)) {
                return true;
            }
        }
        return false;
    }

    private static void registerFruit(String oreName, FruitType fruit) {
        Item item = fruit.getFruit();
        ItemStack stack = new ItemStack(item);
        if (!matchesOre(oreName, stack)) {
            OreDictionary.registerOre(oreName, stack);
        }
    }
}
