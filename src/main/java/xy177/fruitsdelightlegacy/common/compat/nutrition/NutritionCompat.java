package xy177.fruitsdelightlegacy.common.compat.nutrition;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FoodType;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

public final class NutritionCompat {
    private static final FruitType[] RAW_FRUITS = {
        FruitType.PEAR, FruitType.HAWBERRY, FruitType.LYCHEE, FruitType.MANGO,
        FruitType.PERSIMMON, FruitType.PEACH, FruitType.ORANGE, FruitType.MANGOSTEEN,
        FruitType.BAYBERRY, FruitType.KIWI, FruitType.FIG, FruitType.BLUEBERRY,
        FruitType.LEMON, FruitType.CRANBERRY
    };
    private static boolean servingBridgeFailed;

    private NutritionCompat() {
    }

    public static void registerFoods() {
        if (!Loader.isModLoaded("nutrition") || FDItems.FOODS.isEmpty()) {
            return;
        }
        try {
            Class<?> nutrientClass = Class.forName("ca.wescook.nutrition.nutrients.Nutrient");
            Class<?> nutrientListClass = Class.forName("ca.wescook.nutrition.nutrients.NutrientList");
            Method getByName = nutrientListClass.getMethod("getByName", String.class);
            Field foodItems = nutrientClass.getField("foodItems");

            int added = 0;
            added += addFoods(getByName.invoke(null, "fruit"), foodItems, getFruitFoods());
            added += addFoods(getByName.invoke(null, "grain"), foodItems, getGrainFoods());
            added += addFoods(getByName.invoke(null, "protein"), foodItems, getProteinFoods());
            added += addFoods(getByName.invoke(null, "vegetable"), foodItems, getVegetableFoods());
            FruitsDelightLegacy.getLogger().info("Registered {} Nutrition food-category entries.", added);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            FruitsDelightLegacy.getLogger().warn("Failed to register Nutrition food categories.", exception);
        }
    }

    public static void addServingNutrition(EntityPlayer player, ItemStack food, float portion) {
        if (!Loader.isModLoaded("nutrition") || servingBridgeFailed || food.isEmpty()
            || portion <= 0.0F) {
            return;
        }
        try {
            Class<?> utilsClass = Class.forName("ca.wescook.nutrition.nutrients.NutrientUtils");
            @SuppressWarnings("unchecked")
            List<Object> nutrients = (List<Object>) utilsClass
                .getMethod("getFoodNutrients", ItemStack.class).invoke(null, food);
            if (nutrients.isEmpty()) {
                return;
            }
            float amount = ((Number) utilsClass
                .getMethod("calculateNutrition", ItemStack.class, List.class)
                .invoke(null, food, nutrients)).floatValue() * portion;
            Object manager = player.world.isRemote ? getClientManager() : getServerManager(player);
            if (manager != null && amount > 0.0F) {
                Class.forName("ca.wescook.nutrition.capabilities.INutrientManager")
                    .getMethod("add", List.class, float.class).invoke(manager, nutrients, amount);
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            servingBridgeFailed = true;
            FruitsDelightLegacy.getLogger().warn(
                "Failed to apply Nutrition data for a placed food serving.", exception);
        }
    }

    private static Object getClientManager() throws ReflectiveOperationException {
        return Class.forName("ca.wescook.nutrition.proxy.ClientProxy")
            .getField("localNutrition").get(null);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object getServerManager(EntityPlayer player) throws ReflectiveOperationException {
        Field field = Class.forName("ca.wescook.nutrition.events.EventEatFood")
            .getDeclaredField("NUTRITION_CAPABILITY");
        field.setAccessible(true);
        Capability capability = (Capability) field.get(null);
        return capability == null ? null : player.getCapability(capability, null);
    }

    private static Set<Item> getFruitFoods() {
        Set<Item> foods = new LinkedHashSet<>();
        for (FruitType fruit : RAW_FRUITS) {
            foods.add(FDItems.FRUITS.get(fruit));
        }
        foods.add(FDItems.PINEAPPLE);
        foods.addAll(FDItems.JELLIES.values());
        foods.addAll(FDItems.DRINKS.values());
        for (FDFood food : FDFood.values()) {
            if (hasFruitCategory(food.type)) {
                foods.add(FDItems.FOODS.get(food));
            }
        }
        foods.remove(null);
        return foods;
    }

    private static Set<Item> getGrainFoods() {
        Set<Item> foods = new LinkedHashSet<>();
        for (FDFood food : FDFood.values()) {
            if (food.type == FoodType.DESSERT || food.type == FoodType.SWEET
                || food.type == FoodType.STAPLE || food == FDFood.MANGOSTEEN_CAKE) {
                foods.add(FDItems.FOODS.get(food));
            }
        }
        foods.remove(null);
        return foods;
    }

    private static Set<Item> getProteinFoods() {
        Set<Item> foods = new LinkedHashSet<>();
        for (FDFood food : FDFood.values()) {
            if (food.type == FoodType.MEAL) {
                foods.add(FDItems.FOODS.get(food));
            }
        }
        foods.remove(null);
        return foods;
    }

    private static Set<Item> getVegetableFoods() {
        Set<Item> foods = new LinkedHashSet<>();
        for (FDFood food : FDFood.values()) {
            if (food.type == FoodType.STAPLE) {
                foods.add(FDItems.FOODS.get(food));
            }
        }
        foods.remove(null);
        return foods;
    }

    private static boolean hasFruitCategory(FoodType type) {
        return type != FoodType.JELLO && type != FoodType.COOKIE;
    }

    private static int addFoods(Object nutrient, Field foodItemsField, Set<Item> foods)
        throws ReflectiveOperationException {
        if (nutrient == null) {
            return 0;
        }
        try {
            return addScaledFoods(nutrient, foods);
        } catch (ClassNotFoundException | NoSuchMethodException exception) {
            return addItemStackFoods(nutrient, foodItemsField, foods);
        }
    }

    private static int addScaledFoods(Object nutrient, Set<Item> foods)
        throws ReflectiveOperationException {
        Class<?> scaledItemStackClass = Class.forName(
            "ca.wescook.nutrition.nutrients.Nutrient$ScaledItemStack");
        Method getScaledItemStack = nutrient.getClass()
            .getMethod("getScaledItemStack", ItemStack.class);
        Method addScaledItemStack = nutrient.getClass()
            .getMethod("addScaledItemStack", scaledItemStackClass);
        int added = 0;
        for (Item item : foods) {
            ItemStack candidate = new ItemStack(item);
            if (getScaledItemStack.invoke(nutrient, candidate) == null) {
                Object scaledItemStack = scaledItemStackClass
                    .getConstructor(ItemStack.class, float.class)
                    .newInstance(candidate, 1.0F);
                addScaledItemStack.invoke(nutrient, scaledItemStack);
                added++;
            }
        }
        return added;
    }

    @SuppressWarnings("unchecked")
    private static int addItemStackFoods(Object nutrient, Field foodItemsField, Set<Item> foods)
        throws IllegalAccessException {
        List<ItemStack> entries = (List<ItemStack>) foodItemsField.get(nutrient);
        if (entries == null) {
            entries = new ArrayList<>();
            foodItemsField.set(nutrient, entries);
        }
        int added = 0;
        for (Item item : foods) {
            ItemStack candidate = new ItemStack(item);
            if (!contains(entries, candidate)) {
                entries.add(candidate);
                added++;
            }
        }
        return added;
    }

    private static boolean contains(List<ItemStack> entries, ItemStack candidate) {
        for (ItemStack entry : entries) {
            if (entry.isItemEqual(candidate)) {
                return true;
            }
        }
        return false;
    }
}
