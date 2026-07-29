package xy177.fruitsdelightlegacy.common.food;

import java.util.Collections;
import java.util.List;

import net.minecraft.init.MobEffects;

public enum FDDrink {
    HAMIMELON_JUICE(FruitType.HAMIMELON),
    HAWBERRY_TEA(FruitType.HAWBERRY),
    ORANGE_JUICE(FruitType.ORANGE),
    LEMON_JUICE(FruitType.LEMON),
    PEAR_JUICE(FruitType.PEAR),
    MANGO_TEA(FruitType.MANGO),
    PEACH_TEA(FruitType.PEACH),
    LYCHEE_CHERRY_TEA(FruitType.LYCHEE),
    MANGOSTEEN_TEA(FruitType.MANGOSTEEN),
    BAYBERRY_SOUP(FruitType.BAYBERRY),
    KIWI_JUICE(FruitType.KIWI),
    BELLINI_COCKTAIL(FruitType.PEACH, FoodType.COCKTAIL,
        new EffectSpec(() -> MobEffects.NAUSEA, level -> 100, level -> 0, level -> 1.0D));

    public final FruitType fruit;
    public final FoodType type;
    public final List<EffectSpec> effects;

    FDDrink(FruitType fruit, EffectSpec... effects) {
        this(fruit, FoodType.JUICE, effects);
    }

    FDDrink(FruitType fruit, FoodType type, EffectSpec... effects) {
        this.fruit = fruit;
        this.type = type;
        this.effects = Collections.unmodifiableList(java.util.Arrays.asList(effects));
    }

    public String getId() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
