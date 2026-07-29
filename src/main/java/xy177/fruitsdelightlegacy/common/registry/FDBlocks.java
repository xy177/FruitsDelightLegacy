package xy177.fruitsdelightlegacy.common.registry;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraftforge.registries.IForgeRegistry;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.BlockPineappleFriedRice;
import xy177.fruitsdelightlegacy.common.block.BlockServingCake;
import xy177.fruitsdelightlegacy.common.block.BlockFruitCrate;
import xy177.fruitsdelightlegacy.common.block.BlockJellyBottle;
import xy177.fruitsdelightlegacy.common.block.BlockJellyFamily;
import xy177.fruitsdelightlegacy.common.block.BlockFDCauldron;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public final class FDBlocks {
    public static final Map<FruitType, BlockJellyBottle> JELLY_BOTTLES = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockJellyFamily> JELLY_BLOCKS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockJellyFamily> JELLO_BLOCKS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, Block> CRATES = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockFDCauldron> FRUIT_CAULDRONS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockFDCauldron> JELLY_CAULDRONS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockFDCauldron> JELLO_CAULDRONS = new EnumMap<>(FruitType.class);
    public static BlockFDCauldron LEMONADE_CAULDRON;
    public static BlockPineappleFriedRice PINEAPPLE_FRIED_RICE;
    public static BlockServingCake MANGOSTEEN_CAKE;
    public static BlockServingCake FIG_PUDDING;

    private static final List<FruitType> CRATE_FRUITS = Collections.unmodifiableList(Arrays.asList(
        FruitType.HAWBERRY, FruitType.LYCHEE, FruitType.MANGO, FruitType.PEAR,
        FruitType.PERSIMMON, FruitType.PEACH, FruitType.ORANGE, FruitType.BLUEBERRY,
        FruitType.PINEAPPLE, FruitType.LEMON, FruitType.MANGOSTEEN, FruitType.CRANBERRY,
        FruitType.APPLE, FruitType.FIG, FruitType.KIWI, FruitType.BAYBERRY));

    private static boolean bootstrapped;

    private FDBlocks() {
    }

    public static void register(IForgeRegistry<Block> registry) {
        bootstrap();
        FDPlants.registerBlocks(registry);
        registry.registerAll(JELLY_BOTTLES.values().toArray(new Block[0]));
        registry.registerAll(JELLY_BLOCKS.values().toArray(new Block[0]));
        registry.registerAll(JELLO_BLOCKS.values().toArray(new Block[0]));
        registry.registerAll(CRATES.values().toArray(new Block[0]));
        registry.registerAll(FRUIT_CAULDRONS.values().toArray(new Block[0]));
        registry.registerAll(JELLY_CAULDRONS.values().toArray(new Block[0]));
        registry.registerAll(JELLO_CAULDRONS.values().toArray(new Block[0]));
        registry.register(LEMONADE_CAULDRON);
        registry.registerAll(PINEAPPLE_FRIED_RICE, MANGOSTEEN_CAKE, FIG_PUDDING);
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        FDPlants.bootstrap();
        PINEAPPLE_FRIED_RICE = named(new BlockPineappleFriedRice(), "pineapple_fried_rice");
        MANGOSTEEN_CAKE = named(new BlockServingCake(BlockServingCake.Kind.MANGOSTEEN),
            "mangosteen_cake");
        FIG_PUDDING = named(new BlockServingCake(BlockServingCake.Kind.FIG), "fig_pudding");
        for (FruitType fruit : FruitType.values()) {
            String id = fruit.getId();
            JELLY_BOTTLES.put(fruit, named(new BlockJellyBottle(fruit), id + "_jelly"));
            JELLY_BLOCKS.put(fruit, named(new BlockJellyFamily(fruit, BlockJellyFamily.Kind.JELLY),
                id + "_jelly_block"));
            JELLO_BLOCKS.put(fruit, named(new BlockJellyFamily(fruit, BlockJellyFamily.Kind.JELLO),
                id + "_jello_block"));
            FRUIT_CAULDRONS.put(fruit, namedHidden(new BlockFDCauldron(BlockFDCauldron.Mode.FRUIT, fruit),
                id + "_cauldron"));
            JELLY_CAULDRONS.put(fruit, namedHidden(new BlockFDCauldron(BlockFDCauldron.Mode.JELLY, fruit),
                id + "_jelly_cauldron"));
            JELLO_CAULDRONS.put(fruit, namedHidden(new BlockFDCauldron(BlockFDCauldron.Mode.JELLO, fruit),
                id + "_jello_cauldron"));
        }
        for (FruitType fruit : CRATE_FRUITS) {
            Block crate = new BlockFruitCrate();
            CRATES.put(fruit, named(crate, fruit.getId() + "_crate"));
        }
        LEMONADE_CAULDRON = namedHidden(new BlockFDCauldron(BlockFDCauldron.Mode.LEMONADE, null),
            "lemonade_cauldron");
    }

    private static <T extends Block> T named(T block, String id) {
        block.setRegistryName(FruitsDelightLegacy.MODID, id);
        block.setUnlocalizedName(FruitsDelightLegacy.MODID + "." + id);
        block.setCreativeTab(FruitsDelightLegacy.CREATIVE_TAB);
        return block;
    }

    private static <T extends Block> T namedHidden(T block, String id) {
        block.setRegistryName(FruitsDelightLegacy.MODID, id);
        block.setUnlocalizedName(FruitsDelightLegacy.MODID + "." + id);
        return block;
    }
}
