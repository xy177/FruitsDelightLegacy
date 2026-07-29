package xy177.fruitsdelightlegacy.common.food;

import java.util.Collections;
import java.util.List;

import net.minecraft.util.ResourceLocation;

public enum FDFood {
    BLUEBERRY_CUSTARD(FruitType.BLUEBERRY, FoodType.CREAM),
    BLUEBERRY_MUFFIN(FruitType.BLUEBERRY, FoodType.DESSERT),
    CRANBERRY_MUFFIN(FruitType.CRANBERRY, FoodType.DESSERT),
    FIG_PUDDING_SLICE(FruitType.FIG, FoodType.ROLL),
    HAMIMELON_POPSICLE(FruitType.HAMIMELON, FoodType.STICK),
    KIWI_POPSICLE(FruitType.KIWI, FoodType.STICK),
    HAMIMELON_SHAVED_ICE(FruitType.HAMIMELON, FoodType.JUICE),
    HAWBERRY_ROLL(FruitType.HAWBERRY, FoodType.ROLL, true, 0),
    HAWBERRY_SHEET(FruitType.HAWBERRY, FoodType.SHEET),
    HAWBERRY_STICK(FruitType.HAWBERRY, FoodType.STICK),
    ORANGE_SLICE(FruitType.ORANGE, FoodType.SLICE),
    LEMON_SLICE(FruitType.LEMON, FoodType.SLICE),
    DURIAN_FLESH(FruitType.DURIAN, FoodType.DURIAN_FLESH),
    BAKED_PEAR(FruitType.PEAR, FoodType.FRUIT),
    BAKED_DURIAN(FruitType.DURIAN, FoodType.FRUIT),
    PINEAPPLE_PIE(FruitType.PINEAPPLE, FoodType.DESSERT),
    DURIAN_PIE(FruitType.DURIAN, FoodType.DESSERT),
    LEMON_TART(FruitType.LEMON, FoodType.DESSERT),
    FIG_TART(FruitType.FIG, FoodType.DESSERT),
    MANGO_MILKSHAKE(FruitType.MANGO, FoodType.JUICE),
    MANGO_SALAD(FruitType.MANGO, FoodType.BOWL, true, 0),
    DRIED_PERSIMMON(FruitType.PERSIMMON, FoodType.FRUIT),
    PERSIMMON_COOKIE(FruitType.PERSIMMON, FoodType.COOKIE),
    LEMON_COOKIE(FruitType.LEMON, FoodType.COOKIE),
    CRANBERRY_COOKIE(FruitType.CRANBERRY, FoodType.COOKIE),
    BAYBERRY_COOKIE(FruitType.BAYBERRY, FoodType.COOKIE),
    MANGOSTEEN_CAKE(FruitType.MANGOSTEEN, FoodType.MANGOSTEEN_CAKE, nourishment(1200)),
    PEAR_WITH_ROCK_SUGAR(FruitType.PEAR, FoodType.BOWL, nourishment(1200)),
    ORANGE_CHICKEN(FruitType.ORANGE, FoodType.MEAL, nourishment(3600)),
    FIG_CHICKEN_STEW(FruitType.FIG, FoodType.MEAL, nourishment(3600)),
    ORANGE_MARINATED_PORK(FruitType.ORANGE, FoodType.MEAL, nourishment(3600)),
    BOWL_OF_PINEAPPLE_FRIED_RICE(FruitType.PINEAPPLE, FoodType.STAPLE, nourishment(6000)),
    PINEAPPLE_MARINATED_PORK(FruitType.PINEAPPLE, FoodType.MEAL, nourishment(3600)),
    LYCHEE_CHICKEN(FruitType.LYCHEE, FoodType.MEAL, nourishment(3600)),
    JELLY_BREAD(FruitType.SWEETBERRY, FoodType.SWEET, true, 1);

    public final FruitType fruit;
    public final FoodType type;
    public final boolean allowJelly;
    public final int overlayLayers;
    public final List<EffectSpec> effects;

    FDFood(FruitType fruit, FoodType type, EffectSpec... effects) {
        this(fruit, type, false, 0, effects);
    }

    FDFood(FruitType fruit, FoodType type, boolean allowJelly, int overlayLayers, EffectSpec... effects) {
        this.fruit = fruit;
        this.type = type;
        this.allowJelly = allowJelly;
        this.overlayLayers = overlayLayers;
        this.effects = Collections.unmodifiableList(java.util.Arrays.asList(effects));
    }

    public String getId() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    private static EffectSpec nourishment(int duration) {
        return EffectSpec.fixed(new ResourceLocation("farmersdelight", "nourishment"), duration, 0);
    }
}
