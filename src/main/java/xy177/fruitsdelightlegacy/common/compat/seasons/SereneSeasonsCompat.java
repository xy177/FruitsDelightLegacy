package xy177.fruitsdelightlegacy.common.compat.seasons;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

public final class SereneSeasonsCompat {
    private static final String PREFIX = FruitsDelightLegacy.MODID + ":";

    private SereneSeasonsCompat() {
    }

    public static void registerCrops() {
        if (!Loader.isModLoaded("sereneseasons")) {
            return;
        }
        try {
            Class<?> configClass = Class.forName("sereneseasons.config.FertilityConfig");
            Object fertility = configClass.getField("seasonal_fertility").get(null);
            append(fertility, "spring_crops",
                "pear_sapling", "pear_leaves", "peach_sapling", "peach_leaves",
                "blueberry", "blueberry_bush");
            append(fertility, "summer_crops",
                "lychee_sapling", "lychee_leaves", "mango_sapling", "mango_leaves",
                "mangosteen_sapling", "mangosteen_leaves", "bayberry_sapling", "bayberry_leaves",
                "durian_sapling", "durian_leaves", "lemon_seeds", "lemon_tree",
                "hamimelon_seeds", "hamimelon_stem", "pineapple_sapling", "pineapple");
            append(fertility, "autumn_crops",
                "orange_sapling", "orange_leaves", "apple_sapling", "apple_leaves",
                "fig_sapling", "fig_leaves", "cranberry", "cranberry_bush");
            append(fertility, "winter_crops",
                "hawberry_sapling", "hawberry_leaves", "persimmon_sapling", "persimmon_leaves",
                "kiwi_sapling", "kiwi_leaves");
        } catch (ReflectiveOperationException | RuntimeException exception) {
            FruitsDelightLegacy.getLogger().warn("Failed to register Serene Seasons crops.", exception);
        }
    }

    private static void append(Object fertility, String fieldName, String... paths)
        throws ReflectiveOperationException {
        Field field = fertility.getClass().getField(fieldName);
        String[] current = (String[]) field.get(fertility);
        Set<String> entries = new LinkedHashSet<>(Arrays.asList(current));
        for (String path : paths) {
            entries.add(PREFIX + path);
        }
        field.set(fertility, entries.toArray(new String[0]));
    }
}
