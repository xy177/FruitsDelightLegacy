package xy177.fruitsdelightlegacy.common.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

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
}
