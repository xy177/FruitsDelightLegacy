package xy177.fruitsdelightlegacy.common.compat.toughasnails;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;
import xy177.fruitsdelightlegacy.common.food.FDDrink;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

public final class ToughAsNailsCompat {
    private ToughAsNailsCompat() {
    }

    public static void registerDrinks() {
        if (!FDLConfig.enableThirstCompat || !Loader.isModLoaded("toughasnails")) {
            return;
        }
        try {
            Class<?> predicateClass = Class.forName("toughasnails.config.json.ItemPredicate");
            Class<?> drinkClass = Class.forName("toughasnails.config.json.DrinkData");
            Constructor<?> predicateConstructor = predicateClass.getConstructor(Item.class, int.class);
            Constructor<?> drinkConstructor = drinkClass.getConstructor(
                predicateClass, int.class, float.class, float.class);
            Field drinkDataField = Class.forName("toughasnails.init.ModConfig").getField("drinkData");

            @SuppressWarnings("unchecked")
            Map<String, List<Object>> drinkData = (Map<String, List<Object>>) drinkDataField.get(null);
            int added = 0;
            for (FDDrink drink : FDDrink.values()) {
                added += register(drinkData, predicateConstructor, drinkConstructor,
                    FDItems.DRINKS.get(drink), 8, 13);
            }

            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.ORANGE, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.LYCHEE, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.PINEAPPLE, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.KIWI, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.PEACH, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.HAMIMELON, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.MANGO, 4, 6);
            added += registerFruit(drinkData, predicateConstructor, drinkConstructor, FruitType.PEAR, 6, 10);

            added += registerFood(drinkData, predicateConstructor, drinkConstructor, FDFood.BAKED_PEAR, 8, 13);
            added += registerFood(drinkData, predicateConstructor, drinkConstructor,
                FDFood.HAMIMELON_POPSICLE, 8, 13);
            added += registerFood(drinkData, predicateConstructor, drinkConstructor,
                FDFood.KIWI_POPSICLE, 8, 13);
            added += registerFood(drinkData, predicateConstructor, drinkConstructor,
                FDFood.HAMIMELON_SHAVED_ICE, 10, 16);
            added += registerFood(drinkData, predicateConstructor, drinkConstructor,
                FDFood.FIG_CHICKEN_STEW, 10, 16);
            added += registerFood(drinkData, predicateConstructor, drinkConstructor,
                FDFood.PEAR_WITH_ROCK_SUGAR, 14, 20);
            FruitsDelightLegacy.getLogger().info("Registered {} Tough As Nails drink entries.", added);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            FruitsDelightLegacy.getLogger().warn("Failed to register Tough As Nails drink entries.", exception);
        }
    }

    private static int registerFruit(Map<String, List<Object>> drinkData, Constructor<?> predicateConstructor,
                                     Constructor<?> drinkConstructor, FruitType fruit,
                                     int thirst, int quenched) throws ReflectiveOperationException {
        return register(drinkData, predicateConstructor, drinkConstructor,
            FDItems.FRUITS.get(fruit), thirst, quenched);
    }

    private static int registerFood(Map<String, List<Object>> drinkData, Constructor<?> predicateConstructor,
                                    Constructor<?> drinkConstructor, FDFood food,
                                    int thirst, int quenched) throws ReflectiveOperationException {
        return register(drinkData, predicateConstructor, drinkConstructor,
            FDItems.FOODS.get(food), thirst, quenched);
    }

    private static int register(Map<String, List<Object>> drinkData, Constructor<?> predicateConstructor,
                                Constructor<?> drinkConstructor, Item item,
                                int thirst, int quenched) throws ReflectiveOperationException {
        if (item == null || item.getRegistryName() == null) {
            return 0;
        }
        String key = item.getRegistryName().toString();
        if (drinkData.containsKey(key)) {
            return 0;
        }
        Object predicate = predicateConstructor.newInstance(item, 0);
        float hydration = quenched / (2.0F * thirst);
        Object data = drinkConstructor.newInstance(predicate, thirst, hydration, 0.0F);
        drinkData.put(key, Collections.singletonList(data));
        return 1;
    }
}
