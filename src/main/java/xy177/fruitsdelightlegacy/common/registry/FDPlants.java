package xy177.fruitsdelightlegacy.common.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.registries.IForgeRegistry;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.plant.BlockAttachedHamimelonStem;
import xy177.fruitsdelightlegacy.common.block.plant.BlockBaseFruitLeaves;
import xy177.fruitsdelightlegacy.common.block.plant.BlockDoubleFruitBush;
import xy177.fruitsdelightlegacy.common.block.plant.BlockDurian;
import xy177.fruitsdelightlegacy.common.block.plant.BlockDurianLeaves;
import xy177.fruitsdelightlegacy.common.block.plant.BlockFruitBush;
import xy177.fruitsdelightlegacy.common.block.plant.BlockFruitLeaves;
import xy177.fruitsdelightlegacy.common.block.plant.BlockFruitSapling;
import xy177.fruitsdelightlegacy.common.block.plant.BlockHamimelon;
import xy177.fruitsdelightlegacy.common.block.plant.BlockHamimelonStem;
import xy177.fruitsdelightlegacy.common.block.plant.BlockPeachLeaves;
import xy177.fruitsdelightlegacy.common.block.plant.BlockPineapplePlant;
import xy177.fruitsdelightlegacy.common.block.plant.BlockPottedFruitSapling;
import xy177.fruitsdelightlegacy.common.block.plant.BlockWildPineapple;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.item.ItemBlockPersistentLeaves;

public final class FDPlants {
    public enum TreeShape {
        NORMAL,
        TALL,
        FANCY,
        PEACH
    }

    public enum Tree {
        PEAR(FruitType.PEAR, BlockPlanks.EnumType.BIRCH, TreeShape.TALL, 7, 21, 15),
        HAWBERRY(FruitType.HAWBERRY, BlockPlanks.EnumType.SPRUCE, TreeShape.TALL, 7, 21, 20),
        LYCHEE(FruitType.LYCHEE, BlockPlanks.EnumType.JUNGLE, TreeShape.TALL, 7, 21, 4),
        MANGO(FruitType.MANGO, BlockPlanks.EnumType.JUNGLE, TreeShape.NORMAL, 10, 30, 4),
        PERSIMMON(FruitType.PERSIMMON, BlockPlanks.EnumType.SPRUCE, TreeShape.FANCY, 2, 6, 50),
        PEACH(FruitType.PEACH, BlockPlanks.EnumType.JUNGLE, TreeShape.PEACH, 100, 0, 8),
        ORANGE(FruitType.ORANGE, BlockPlanks.EnumType.OAK, TreeShape.NORMAL, 10, 30, 20),
        APPLE(FruitType.APPLE, BlockPlanks.EnumType.OAK, TreeShape.NORMAL, 10, 30, 20),
        MANGOSTEEN(FruitType.MANGOSTEEN, BlockPlanks.EnumType.OAK, TreeShape.FANCY, 2, 6, 40),
        BAYBERRY(FruitType.BAYBERRY, BlockPlanks.EnumType.SPRUCE, TreeShape.TALL, 7, 21, 15),
        KIWI(FruitType.KIWI, BlockPlanks.EnumType.JUNGLE, TreeShape.NORMAL, 10, 30, 20),
        FIG(FruitType.FIG, BlockPlanks.EnumType.OAK, TreeShape.NORMAL, 10, 30, 20),
        DURIAN(FruitType.DURIAN, BlockPlanks.EnumType.JUNGLE, TreeShape.FANCY, 2, 6, 200);

        private final FruitType fruit;
        private final BlockPlanks.EnumType wood;
        private final TreeShape shape;
        private final int wildFlowerPercent;
        private final int saplingFlowerPercent;
        private final int spawnRarity;

        Tree(FruitType fruit, BlockPlanks.EnumType wood, TreeShape shape, int wildFlowerPercent,
             int saplingFlowerPercent, int spawnRarity) {
            this.fruit = fruit;
            this.wood = wood;
            this.shape = shape;
            this.wildFlowerPercent = wildFlowerPercent;
            this.saplingFlowerPercent = saplingFlowerPercent;
            this.spawnRarity = spawnRarity;
        }

        public FruitType getFruitType() {
            return fruit;
        }

        public TreeShape getShape() {
            return shape;
        }

        public int getSpawnRarity() {
            return spawnRarity;
        }

        public IBlockState getLogState() {
            return Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, wood);
        }

        public BlockBaseFruitLeaves getLeaves() {
            return TREE_LEAVES.get(fruit);
        }

        public IBlockState getGeneratedLeaves(boolean wild, Random random) {
            int chance = wild ? wildFlowerPercent : saplingFlowerPercent;
            boolean flowers = chance == 100 || chance > 0 && random.nextInt(100) < chance;
            BlockBaseFruitLeaves leaves = getLeaves();
            if (leaves instanceof BlockDurianLeaves) {
                return ((BlockDurianLeaves) leaves).generatedState(flowers);
            }
            return ((BlockFruitLeaves) leaves).generatedState(flowers);
        }

        public Item getFruitItem() {
            return this == DURIAN ? Item.getItemFromBlock(FDPlants.DURIAN) : fruit.getFruit();
        }
    }

    public static final Map<FruitType, BlockBaseFruitLeaves> TREE_LEAVES = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockFruitSapling> TREE_SAPLINGS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, BlockPottedFruitSapling> POTTED_SAPLINGS = new EnumMap<>(FruitType.class);

    public static BlockFruitBush BLUEBERRY_BUSH;
    public static BlockDoubleFruitBush LEMON_TREE;
    public static BlockFruitBush CRANBERRY_BUSH;
    public static BlockHamimelon HAMIMELON;
    public static BlockHamimelonStem HAMIMELON_STEM;
    public static BlockAttachedHamimelonStem ATTACHED_HAMIMELON_STEM;
    public static BlockPineapplePlant PINEAPPLE;
    public static BlockWildPineapple WILD_PINEAPPLE;
    public static BlockDurian DURIAN;

    private static final List<Block> ALL_BLOCKS = new ArrayList<>();
    private static final List<Item> ITEM_BLOCKS = new ArrayList<>();
    private static boolean bootstrapped;
    private static boolean itemBlocksBootstrapped;

    private FDPlants() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;

        DURIAN = add(named(new BlockDurian(), "durian", true));
        for (Tree tree : Tree.values()) {
            FruitType fruit = tree.getFruitType();
            String id = fruit.getId();
            BlockBaseFruitLeaves leaves;
            if (tree == Tree.DURIAN) {
                leaves = new BlockDurianLeaves(BlockPlanks.EnumType.JUNGLE, () -> DURIAN);
            } else if (tree == Tree.PEACH) {
                leaves = new BlockPeachLeaves(BlockPlanks.EnumType.JUNGLE,
                    () -> Item.getItemFromBlock(TREE_SAPLINGS.get(fruit)), tree::getFruitItem);
            } else {
                leaves = new BlockFruitLeaves(tree.wood,
                    () -> Item.getItemFromBlock(TREE_SAPLINGS.get(fruit)), tree::getFruitItem);
            }
            TREE_LEAVES.put(fruit, add(named(leaves, id + "_leaves", true)));
            BlockFruitSapling sapling = add(named(new BlockFruitSapling(tree), id + "_sapling", true));
            TREE_SAPLINGS.put(fruit, sapling);
            BlockPottedFruitSapling potted = add(named(new BlockPottedFruitSapling(
                () -> Item.getItemFromBlock(sapling)), "potted_" + id + "_sapling", false));
            POTTED_SAPLINGS.put(fruit, potted);
        }

        BLUEBERRY_BUSH = add(named(new BlockFruitBush(FruitType.BLUEBERRY::getFruit,
            BlockFruitBush.Shape.BLOCK), "blueberry_bush", true));
        LEMON_TREE = add(named(new BlockDoubleFruitBush(FruitType.LEMON::getFruit), "lemon_tree", true));
        CRANBERRY_BUSH = add(named(new BlockFruitBush(FruitType.CRANBERRY::getFruit,
            BlockFruitBush.Shape.CROSS), "cranberry_bush", false));

        HAMIMELON = add(named(new BlockHamimelon(FruitType.HAMIMELON::getFruit), "hamimelon", true));
        EntityEnderman.setCarriable(HAMIMELON, true);
        HAMIMELON_STEM = add(named(new BlockHamimelonStem(() -> HAMIMELON, () -> ATTACHED_HAMIMELON_STEM,
            () -> FDItems.HAMIMELON_SEEDS), "hamimelon_stem", false));
        ATTACHED_HAMIMELON_STEM = add(named(new BlockAttachedHamimelonStem(() -> HAMIMELON,
            () -> HAMIMELON_STEM, () -> FDItems.HAMIMELON_SEEDS), "attached_hamimelon_stem", false));

        PINEAPPLE = add(named(new BlockPineapplePlant(() -> FDItems.PINEAPPLE,
            () -> FDItems.PINEAPPLE_SAPLING), "pineapple", false));
        WILD_PINEAPPLE = add(named(new BlockWildPineapple(() -> FDItems.PINEAPPLE),
            "wild_pineapple", true));
    }

    public static void registerBlocks(IForgeRegistry<Block> registry) {
        bootstrap();
        registry.registerAll(ALL_BLOCKS.toArray(new Block[0]));
    }

    public static List<Item> getOrCreateItemBlocks() {
        bootstrap();
        if (!itemBlocksBootstrapped) {
            itemBlocksBootstrapped = true;
            for (Tree tree : Tree.values()) {
                addItemBlock(new ItemBlockPersistentLeaves(TREE_LEAVES.get(tree.fruit)));
                addItemBlock(new ItemBlock(TREE_SAPLINGS.get(tree.fruit)));
            }
            addItemBlock(new ItemBlock(BLUEBERRY_BUSH));
            addItemBlock(new ItemBlock(LEMON_TREE));
            addItemBlock(new ItemBlock(HAMIMELON));
            addItemBlock(new ItemBlock(WILD_PINEAPPLE));
            addItemBlock(new ItemBlock(DURIAN));
        }
        return Collections.unmodifiableList(ITEM_BLOCKS);
    }

    private static void addItemBlock(ItemBlock item) {
        Block block = item.getBlock();
        item.setRegistryName(block.getRegistryName());
        item.setUnlocalizedName(block.getUnlocalizedName().substring(5));
        item.setCreativeTab(FruitsDelightLegacy.CREATIVE_TAB);
        ITEM_BLOCKS.add(item);
    }

    private static <T extends Block> T add(T block) {
        ALL_BLOCKS.add(block);
        return block;
    }

    private static <T extends Block> T named(T block, String id, boolean creative) {
        block.setRegistryName(FruitsDelightLegacy.MODID, id);
        block.setUnlocalizedName(FruitsDelightLegacy.MODID + "." + id);
        if (creative) {
            block.setCreativeTab(FruitsDelightLegacy.CREATIVE_TAB);
        }
        return block;
    }
}
