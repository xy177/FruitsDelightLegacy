package xy177.fruitsdelightlegacy.common.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.food.FDDrink;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FoodType;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.item.FDFoodItem;
import xy177.fruitsdelightlegacy.common.item.ItemDurianHelmet;
import xy177.fruitsdelightlegacy.common.item.ItemJam;
import xy177.fruitsdelightlegacy.common.item.ItemMangosteenCake;
import xy177.fruitsdelightlegacy.common.item.ItemPlantable;
import xy177.fruitsdelightlegacy.common.item.ItemPlantableFood;
import xy177.fruitsdelightlegacy.common.item.ItemQuickFood;

public final class FDItems {
    public static final Map<FruitType, Item> FRUITS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, ItemJam> JELLIES = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, FDFoodItem> JELLOS = new EnumMap<>(FruitType.class);
    public static final Map<FDFood, Item> FOODS = new EnumMap<>(FDFood.class);
    public static final Map<FDDrink, FDFoodItem> DRINKS = new EnumMap<>(FDDrink.class);

    private static final List<Item> ALL = new ArrayList<>();
    private static boolean bootstrapped;

    public static Item PINEAPPLE;
    public static Item PINEAPPLE_SAPLING;
    public static Item HAMIMELON_SEEDS;
    public static Item LEMON_SEEDS;
    public static Item DURIAN_SHELL;
    public static Item DURIAN_HELMET;
    public static Item DUMMY_CAULDRON;
    public static Item PINEAPPLE_FRIED_RICE;
    public static Item FIG_PUDDING;

    private FDItems() {
    }

    public static void register(IForgeRegistry<Item> registry) {
        bootstrap();
        registry.registerAll(ALL.toArray(new Item[0]));
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        FDBlocks.bootstrap();

        fruitPlantable(FruitType.BLUEBERRY, "blueberry", 2, 0.3F, true, FDPlants.BLUEBERRY_BUSH,
            FDPlants.BLUEBERRY_BUSH.getPlantedState());
        providerFruit(FruitType.GLOWBERRY, "glowberry", 2, 0.1F, false,
            "farmers_future_delight:glow_berries", "da:glow_berry", "depthsupdate:glow_berries");
        fruit(FruitType.HAMIMELON, "hamimelon_slice", 2, 0.3F, true);
        fruit(FruitType.HAWBERRY, "hawberry", 2, 0.3F, true);
        fruit(FruitType.LYCHEE, "lychee", 2, 0.3F, true);
        fruit(FruitType.MANGO, "mango", 3, 0.3F, false);
        fruit(FruitType.ORANGE, "orange", 3, 0.3F, false);
        fruit(FruitType.PEACH, "peach", 3, 0.3F, false);
        fruit(FruitType.PEAR, "pear", 3, 0.3F, false);
        fruit(FruitType.PERSIMMON, "persimmon", 3, 0.3F, false);
        fruit(FruitType.PINEAPPLE, "pineapple_slice", 2, 0.3F, true);
        fruit(FruitType.LEMON, "lemon", 4, 0.3F, false);
        fruitPlantable(FruitType.CRANBERRY, "cranberry", 2, 0.3F, true, FDPlants.CRANBERRY_BUSH,
            FDPlants.CRANBERRY_BUSH.getPlantedState());
        fruit(FruitType.MANGOSTEEN, "mangosteen", 3, 0.3F, false);
        providerFruit(FruitType.SWEETBERRY, "sweetberry", 2, 0.1F, false,
            "farmers_future_delight:sweet_berries", "futuremc:sweet_berries");
        fruit(FruitType.BAYBERRY, "bayberry", 2, 0.3F, true);
        fruit(FruitType.KIWI, "kiwi", 3, 0.3F, true);
        fruit(FruitType.FIG, "fig", 3, 0.3F, false);

        PINEAPPLE = add(named(new Item(), "pineapple"));
        PINEAPPLE_SAPLING = add(named(new ItemPlantable(FDPlants.PINEAPPLE,
            FDPlants.PINEAPPLE.getDefaultState(), false, EnumPlantType.Desert), "pineapple_sapling"));
        HAMIMELON_SEEDS = add(named(new ItemSeeds(FDPlants.HAMIMELON_STEM, Blocks.FARMLAND),
            "hamimelon_seeds"));
        LEMON_SEEDS = add(named(new ItemPlantable(FDPlants.LEMON_TREE,
            FDPlants.LEMON_TREE.getPlantedState(), true), "lemon_seeds"));
        DURIAN_SHELL = add(named(new Item(), "durian_shell"));
        DURIAN_HELMET = add(named(new ItemDurianHelmet(), "durian_helmet"));
        DUMMY_CAULDRON = add(namedHidden(new Item(), "dummy_cauldron"));

        for (FDFood food : FDFood.values()) {
            if (food == FDFood.MANGOSTEEN_CAKE) {
                FOODS.put(food, add(named(new ItemMangosteenCake(FDBlocks.MANGOSTEEN_CAKE),
                    food.getId())));
                continue;
            }
            FDFoodItem item = new FDFoodItem(food.type, food.fruit, food.effects, food.allowJelly);
            item.setCreativeJellyLayers(food.overlayLayers);
            FOODS.put(food, add(named(item, food.getId())));
        }
        FruitType.DURIAN.setFruit(FOODS.get(FDFood.DURIAN_FLESH));

        PINEAPPLE_FRIED_RICE = add(itemBlock(FDBlocks.PINEAPPLE_FRIED_RICE));
        FIG_PUDDING = add(itemBlock(FDBlocks.FIG_PUDDING));

        for (FDDrink drink : FDDrink.values()) {
            FDFoodItem item = new FDFoodItem(drink.type, drink.fruit, drink.effects, false);
            DRINKS.put(drink, add(named(item, drink.getId())));
        }

        for (FruitType fruit : FruitType.values()) {
            String id = fruit.getId();
            ItemJam jelly = new ItemJam(FDBlocks.JELLY_BOTTLES.get(fruit), fruit);
            JELLIES.put(fruit, add(named(jelly, id + "_jelly")));
            FDFoodItem jello = new FDFoodItem(FoodType.JELLO, fruit);
            JELLOS.put(fruit, add(named(jello, id + "_jello")));

            add(itemBlock(FDBlocks.JELLY_BLOCKS.get(fruit)));
            add(itemBlock(FDBlocks.JELLO_BLOCKS.get(fruit)));
        }
        for (net.minecraft.block.Block crate : FDBlocks.CRATES.values()) {
            add(itemBlock(crate));
        }
        for (Item item : FDPlants.getOrCreateItemBlocks()) {
            add(item);
        }
        for (FruitType fruit : FruitType.values()) {
            add(itemBlockHidden(FDBlocks.FRUIT_CAULDRONS.get(fruit)));
            add(itemBlockHidden(FDBlocks.JELLY_CAULDRONS.get(fruit)));
            add(itemBlockHidden(FDBlocks.JELLO_CAULDRONS.get(fruit)));
        }
        add(itemBlockHidden(FDBlocks.LEMONADE_CAULDRON));
    }

    private static void fruit(FruitType fruit, String id, int food, float saturation, boolean fast) {
        Item item = add(named(new ItemQuickFood(food, saturation, fast), id));
        FRUITS.put(fruit, item);
        fruit.setFruit(item);
    }

    private static void providerFruit(FruitType fruit, String fallbackId, int food, float saturation,
                                      boolean fast, String... providerIds) {
        Item provider = findFirstItem(providerIds);
        if (provider == null) {
            fruit(fruit, fallbackId, food, saturation, fast);
            return;
        }
        FRUITS.put(fruit, provider);
        fruit.setFruit(provider);
    }

    private static Item findFirstItem(String... ids) {
        for (String id : ids) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
            if (item != null) {
                return item;
            }
        }
        return null;
    }

    public static boolean usesLocalFruit(FruitType fruit) {
        bootstrap();
        Item item = FRUITS.get(fruit);
        ResourceLocation id = item == null ? null : item.getRegistryName();
        return id != null && FruitsDelightLegacy.MODID.equals(id.getResourceDomain());
    }

    private static void fruitPlantable(FruitType fruit, String id, int food, float saturation, boolean fast,
                                       net.minecraft.block.Block plant, net.minecraft.block.state.IBlockState state) {
        Item item = add(named(new ItemPlantableFood(food, saturation, fast, plant, state), id));
        FRUITS.put(fruit, item);
        fruit.setFruit(item);
    }

    private static ItemBlock itemBlock(net.minecraft.block.Block block) {
        ItemBlock item = new ItemBlock(block);
        item.setRegistryName(block.getRegistryName());
        item.setUnlocalizedName(block.getUnlocalizedName().substring(5));
        item.setCreativeTab(FruitsDelightLegacy.CREATIVE_TAB);
        return item;
    }

    private static ItemBlock itemBlockHidden(net.minecraft.block.Block block) {
        ItemBlock item = new ItemBlock(block);
        item.setRegistryName(block.getRegistryName());
        item.setUnlocalizedName(block.getUnlocalizedName().substring(5));
        return item;
    }

    private static <T extends Item> T named(T item, String id) {
        item.setRegistryName(FruitsDelightLegacy.MODID, id);
        item.setUnlocalizedName(FruitsDelightLegacy.MODID + "." + id);
        item.setCreativeTab(FruitsDelightLegacy.CREATIVE_TAB);
        return item;
    }

    private static <T extends Item> T namedHidden(T item, String id) {
        item.setRegistryName(FruitsDelightLegacy.MODID, id);
        item.setUnlocalizedName(FruitsDelightLegacy.MODID + "." + id);
        return item;
    }

    private static <T extends Item> T add(T item) {
        ALL.add(item);
        return item;
    }

    public static List<Item> getAll() {
        bootstrap();
        return Collections.unmodifiableList(ALL);
    }

    public static ItemStack getTabIcon() {
        bootstrap();
        return new ItemStack(FRUITS.get(FruitType.LYCHEE));
    }
}
