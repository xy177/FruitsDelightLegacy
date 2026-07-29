package xy177.fruitsdelightlegacy.common.compat.biomes;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.common.world.FDPlantWorldGenerator;
import xy177.fruitsdelightlegacy.common.world.FDPlantWorldGenerator.Plant;

public final class BOPBiomeCompat {
    private static final String MODID = "biomesoplenty";

    private BOPBiomeCompat() {
    }

    public static void init() {
        if (!Loader.isModLoaded(MODID)) {
            return;
        }
        register(new String[] {"rainforest", "tropical_rainforest", "wetland", "redwood_forest"},
            Plant.LYCHEE, Plant.MANGO, Plant.BAYBERRY, Plant.MANGOSTEEN, Plant.PEACH,
            Plant.DURIAN, Plant.CRANBERRY);
        register(new String[] {"chaparral", "meadow", "lavender_fields", "orchard",
            "maple_woods", "woodland", "seasonal_forest"},
            Plant.ORANGE, Plant.APPLE, Plant.KIWI, Plant.FIG, Plant.PEAR, Plant.LEMON);
        register(new String[] {"snowy_coniferous_forest", "snowy_forest", "tundra",
            "coniferous_forest"},
            Plant.HAWBERRY, Plant.PERSIMMON, Plant.BLUEBERRY);
        register(new String[] {"lush_desert", "cold_desert"}, Plant.HAMIMELON);
        register(new String[] {"white_beach"}, Plant.PINEAPPLE);
    }

    private static void register(String[] paths, Plant... plants) {
        Set<String> ids = new HashSet<>();
        for (String path : paths) {
            ids.add(MODID + ":" + path);
        }
        for (Plant plant : plants) {
            FDPlantWorldGenerator.registerBiomeMatcher(plant, biome -> matches(ids, biome));
        }
    }

    private static boolean matches(Set<String> ids, Biome biome) {
        ResourceLocation name = biome.getRegistryName();
        return name != null && ids.contains(name.toString());
    }
}
