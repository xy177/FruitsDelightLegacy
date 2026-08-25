package xy177.fruitsdelightlegacy.common.config;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.config.Configuration;
import xy177.fruitsdelightlegacy.common.registry.FDPlants;

public final class FDLConfig {
    public static double fruitsGrowChance = 0.1D;
    public static double fruitsDropChance = 0.1D;
    public static double flowerDecayChance = 0.1D;
    public static double peachGrowChance = 0.1D;
    public static double peachFruitChance = 0.3D;
    public static double peachDecayChance = 0.1D;
    public static int rageEffectRange = 24;
    public static int healEffectRange = 6;
    public static int alienatingEffectRange = 12;
    public static boolean enableCauldronRecipes = true;
    public static boolean enableThirstCompat = true;
    public static int pearTreeSpawnRarity = 15;
    public static int hawberryTreeSpawnRarity = 20;
    public static int lycheeTreeSpawnRarity = 4;
    public static int mangoTreeSpawnRarity = 4;
    public static int persimmonTreeSpawnRarity = 50;
    public static int peachTreeSpawnRarity = 8;
    public static int orangeTreeSpawnRarity = 20;
    public static int appleTreeSpawnRarity = 20;
    public static int mangosteenTreeSpawnRarity = 40;
    public static int bayberryTreeSpawnRarity = 15;
    public static int kiwiTreeSpawnRarity = 20;
    public static int figTreeSpawnRarity = 20;
    public static int durianTreeSpawnRarity = 200;
    public static int blueberryBushSpawnRarity = 32;
    public static int lemonTreeSpawnRarity = 32;
    public static int cranberryBushSpawnRarity = 32;
    public static int hamimelonSpawnRarity = 64;
    public static int pineappleSpawnRarity = 32;
    private static final Map<String, Set<String>> WORLDGEN_BIOMES = new HashMap<>();

    private FDLConfig() {
    }

    public static void load(File configDirectory) {
        Configuration config = new Configuration(new File(configDirectory, "fruits_delight_legacy.cfg"));
        String growth = "growth";
        fruitsGrowChance = config.getFloat("fruitsGrowChance", growth, 0.1F, 0.0F, 1.0F,
            "Chance for ordinary fruit to grow per random tick.");
        fruitsDropChance = config.getFloat("fruitsDropChance", growth, 0.1F, 0.0F, 1.0F,
            "Chance for ripe fruit to drop per random tick.");
        flowerDecayChance = config.getFloat("flowerDecayChance", growth, 0.1F, 0.0F, 1.0F,
            "Chance for an ordinary fruiting branch to stop after harvest.");
        peachGrowChance = config.getFloat("peachGrowChance", growth, 0.1F, 0.0F, 1.0F,
            "Chance for a peach tree growth step per random tick.");
        peachFruitChance = config.getFloat("peachFruitChance", growth, 0.3F, 0.0F, 1.0F,
            "Chance for each flowering peach leaf to set fruit.");
        peachDecayChance = config.getFloat("peachDecayChance", growth, 0.1F, 0.0F, 1.0F,
            "Chance for the active peach branch to stop after fruiting.");

        String worldgen = "worldgen";
        pearTreeSpawnRarity = config.getInt("pearTreeSpawnRarity", worldgen, 15, 1, 1000000,
            "One chance in this value for a pear tree to generate in a chunk.");
        hawberryTreeSpawnRarity = config.getInt("hawberryTreeSpawnRarity", worldgen, 20, 1, 1000000,
            "One chance in this value for a hawberry tree to generate in a chunk.");
        lycheeTreeSpawnRarity = config.getInt("lycheeTreeSpawnRarity", worldgen, 4, 1, 1000000,
            "One chance in this value for a lychee tree to generate in a chunk.");
        mangoTreeSpawnRarity = config.getInt("mangoTreeSpawnRarity", worldgen, 4, 1, 1000000,
            "One chance in this value for a mango tree to generate in a chunk.");
        persimmonTreeSpawnRarity = config.getInt("persimmonTreeSpawnRarity", worldgen, 50, 1, 1000000,
            "One chance in this value for a persimmon tree to generate in a chunk.");
        peachTreeSpawnRarity = config.getInt("peachTreeSpawnRarity", worldgen, 8, 1, 1000000,
            "One chance in this value for a peach tree to generate in a chunk.");
        orangeTreeSpawnRarity = config.getInt("orangeTreeSpawnRarity", worldgen, 20, 1, 1000000,
            "One chance in this value for an orange tree to generate in a chunk.");
        appleTreeSpawnRarity = config.getInt("appleTreeSpawnRarity", worldgen, 20, 1, 1000000,
            "One chance in this value for an apple tree to generate in a chunk.");
        mangosteenTreeSpawnRarity = config.getInt("mangosteenTreeSpawnRarity", worldgen, 40, 1, 1000000,
            "One chance in this value for a mangosteen tree to generate in a chunk.");
        bayberryTreeSpawnRarity = config.getInt("bayberryTreeSpawnRarity", worldgen, 15, 1, 1000000,
            "One chance in this value for a bayberry tree to generate in a chunk.");
        kiwiTreeSpawnRarity = config.getInt("kiwiTreeSpawnRarity", worldgen, 20, 1, 1000000,
            "One chance in this value for a kiwi tree to generate in a chunk.");
        figTreeSpawnRarity = config.getInt("figTreeSpawnRarity", worldgen, 20, 1, 1000000,
            "One chance in this value for a fig tree to generate in a chunk.");
        durianTreeSpawnRarity = config.getInt("durianTreeSpawnRarity", worldgen, 200, 1, 1000000,
            "One chance in this value for a durian tree to generate in a chunk.");
        blueberryBushSpawnRarity = config.getInt("blueberryBushSpawnRarity", worldgen, 32, 1, 1000000,
            "One chance in this value for a blueberry bush patch to generate in a chunk.");
        lemonTreeSpawnRarity = config.getInt("lemonTreeSpawnRarity", worldgen, 32, 1, 1000000,
            "One chance in this value for a lemon tree patch to generate in a chunk.");
        cranberryBushSpawnRarity = config.getInt("cranberryBushSpawnRarity", worldgen, 32, 1, 1000000,
            "One chance in this value for a cranberry bush patch to generate in a chunk.");
        hamimelonSpawnRarity = config.getInt("hamimelonSpawnRarity", worldgen, 64, 1, 1000000,
            "One chance in this value for a wild hamimelon patch to generate in a chunk.");
        pineappleSpawnRarity = config.getInt("pineappleSpawnRarity", worldgen, 32, 1, 1000000,
            "One chance in this value for a wild pineapple patch to generate in a chunk.");

        loadBiomeList(config, "pearTreeBiomes", "pear", "minecraft:birch_forest",
            "biomesoplenty:orchard", "biomesoplenty:maple_woods", "biomesoplenty:woodland",
            "biomesoplenty:seasonal_forest");
        loadBiomeList(config, "hawberryTreeBiomes", "hawberry", "minecraft:taiga",
            "biomesoplenty:snowy_coniferous_forest", "biomesoplenty:snowy_forest",
            "biomesoplenty:tundra", "biomesoplenty:coniferous_forest");
        loadBiomeList(config, "lycheeTreeBiomes", "lychee", "minecraft:jungle",
            "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest", "biomesoplenty:wetland",
            "biomesoplenty:redwood_forest");
        loadBiomeList(config, "mangoTreeBiomes", "mango", "minecraft:jungle",
            "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest", "biomesoplenty:wetland",
            "biomesoplenty:redwood_forest");
        loadBiomeList(config, "persimmonTreeBiomes", "persimmon", "minecraft:taiga_cold",
            "minecraft:ice_flats", "biomesoplenty:snowy_coniferous_forest", "biomesoplenty:snowy_forest",
            "biomesoplenty:tundra", "biomesoplenty:coniferous_forest");
        loadBiomeList(config, "peachTreeBiomes", "peach", "minecraft:jungle",
            "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest", "biomesoplenty:wetland",
            "biomesoplenty:redwood_forest");
        loadBiomeList(config, "orangeTreeBiomes", "orange", "minecraft:forest",
            "biomesoplenty:chaparral", "biomesoplenty:meadow", "biomesoplenty:lavender_fields",
            "biomesoplenty:orchard", "biomesoplenty:maple_woods", "biomesoplenty:woodland",
            "biomesoplenty:seasonal_forest");
        loadBiomeList(config, "appleTreeBiomes", "apple", "minecraft:forest",
            "biomesoplenty:chaparral", "biomesoplenty:meadow", "biomesoplenty:lavender_fields",
            "biomesoplenty:orchard", "biomesoplenty:maple_woods", "biomesoplenty:woodland",
            "biomesoplenty:seasonal_forest");
        loadBiomeList(config, "mangosteenTreeBiomes", "mangosteen", "minecraft:swampland", "minecraft:jungle",
            "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest", "biomesoplenty:wetland",
            "biomesoplenty:redwood_forest");
        loadBiomeList(config, "bayberryTreeBiomes", "bayberry", "minecraft:swampland",
            "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest", "biomesoplenty:wetland",
            "biomesoplenty:redwood_forest");
        loadBiomeList(config, "kiwiTreeBiomes", "kiwi", "minecraft:forest",
            "biomesoplenty:chaparral", "biomesoplenty:meadow", "biomesoplenty:lavender_fields",
            "biomesoplenty:orchard", "biomesoplenty:maple_woods", "biomesoplenty:woodland",
            "biomesoplenty:seasonal_forest");
        loadBiomeList(config, "figTreeBiomes", "fig", "minecraft:forest",
            "biomesoplenty:chaparral", "biomesoplenty:meadow", "biomesoplenty:lavender_fields",
            "biomesoplenty:orchard", "biomesoplenty:maple_woods", "biomesoplenty:woodland",
            "biomesoplenty:seasonal_forest");
        loadBiomeList(config, "durianTreeBiomes", "durian", "minecraft:swampland", "minecraft:jungle",
            "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest", "biomesoplenty:wetland",
            "biomesoplenty:redwood_forest");
        loadBiomeList(config, "blueberryBushBiomes", "blueberry", "minecraft:taiga", "minecraft:taiga_cold",
            "minecraft:ice_flats", "minecraft:swampland", "minecraft:extreme_hills",
            "minecraft:extreme_hills_with_trees", "biomesoplenty:snowy_coniferous_forest",
            "biomesoplenty:snowy_forest", "biomesoplenty:tundra", "biomesoplenty:coniferous_forest");
        loadBiomeList(config, "lemonTreeBiomes", "lemon", "minecraft:plains",
            "biomesoplenty:chaparral", "biomesoplenty:meadow", "biomesoplenty:lavender_fields",
            "biomesoplenty:orchard", "biomesoplenty:maple_woods", "biomesoplenty:woodland",
            "biomesoplenty:seasonal_forest");
        loadBiomeList(config, "cranberryBushBiomes", "cranberry", "minecraft:swampland", "minecraft:jungle",
            "minecraft:roofed_forest", "biomesoplenty:rainforest", "biomesoplenty:tropical_rainforest",
            "biomesoplenty:wetland", "biomesoplenty:redwood_forest");
        loadBiomeList(config, "hamimelonBiomes", "hamimelon", "minecraft:desert",
            "biomesoplenty:lush_desert", "biomesoplenty:cold_desert");
        loadBiomeList(config, "pineappleBiomes", "pineapple", "minecraft:beaches", "biomesoplenty:white_beach");

        String effects = "effects";
        rageEffectRange = config.getInt("rageEffectRange", effects, 24, 0, 64,
            "Application range of the Rage Aura effect.");
        healEffectRange = config.getInt("healEffectRange", effects, 6, 0, 64,
            "Application range of the Heal Aura effect.");
        alienatingEffectRange = config.getInt("alienatingEffectRange", effects, 12, 0, 64,
            "Application range of the Alienating effect.");

        enableCauldronRecipes = config.getBoolean("enableCauldronRecipes", "general", true,
            "Enable the cauldron jam and jello production chain.");
        enableThirstCompat = config.getBoolean("enableThirstCompat", "general", true,
            "Enable Tough As Nails thirst compatibility.");
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static int getTreeSpawnRarity(FDPlants.Tree tree) {
        switch (tree) {
            case PEAR:
                return pearTreeSpawnRarity;
            case HAWBERRY:
                return hawberryTreeSpawnRarity;
            case LYCHEE:
                return lycheeTreeSpawnRarity;
            case MANGO:
                return mangoTreeSpawnRarity;
            case PERSIMMON:
                return persimmonTreeSpawnRarity;
            case PEACH:
                return peachTreeSpawnRarity;
            case ORANGE:
                return orangeTreeSpawnRarity;
            case APPLE:
                return appleTreeSpawnRarity;
            case MANGOSTEEN:
                return mangosteenTreeSpawnRarity;
            case BAYBERRY:
                return bayberryTreeSpawnRarity;
            case KIWI:
                return kiwiTreeSpawnRarity;
            case FIG:
                return figTreeSpawnRarity;
            case DURIAN:
                return durianTreeSpawnRarity;
            default:
                throw new IllegalArgumentException("Unknown fruit tree: " + tree);
        }
    }

    public static boolean isBiomeAllowed(String plant, String biome) {
        Set<String> biomes = WORLDGEN_BIOMES.get(plant.toLowerCase(Locale.ROOT));
        return biomes != null && biomes.contains(biome);
    }

    private static void loadBiomeList(Configuration config, String property, String plant, String... defaults) {
        String[] values = config.getStringList(property, "worldgen", defaults,
            "Biome registry names where this plant may generate.");
        Set<String> biomes = new HashSet<>();
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                biomes.add(value.trim());
            }
        }
        WORLDGEN_BIOMES.put(plant, biomes);
    }
}
