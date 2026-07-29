package xy177.fruitsdelightlegacy.common.recipe;

import java.util.ArrayList;
import java.util.List;

import com.wdcftgg.farmersdelightlegacy.api.recipe.CookingPotRecipeApi;
import com.wdcftgg.farmersdelightlegacy.api.recipe.CuttingBoardRecipeApi;
import com.wdcftgg.farmersdelightlegacy.common.recipe.manager.CampfireCookingRecipeManager;

import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreIngredient;
import net.minecraftforge.registries.IForgeRegistry;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FDDrink;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDItems;
import xy177.fruitsdelightlegacy.common.registry.FDOreDictionary;

public final class FDRecipeRegistry {
    private static boolean runtimeRegistered;

    private FDRecipeRegistry() {
    }

    public static void registerCraftingRecipes(IForgeRegistry<IRecipe> registry) {
        FDOreDictionary.register();
        FDItems.bootstrap();

        Ingredient jelly = Ingredient.fromStacks(FDItems.JELLIES.values().stream()
            .map(ItemStack::new).toArray(ItemStack[]::new));
        register(registry, "hawberry_roll", new JellyCraftShapelessRecipe(
            new ItemStack(FDItems.FOODS.get(FDFood.HAWBERRY_ROLL)),
            Ingredient.fromItem(FDItems.FOODS.get(FDFood.HAWBERRY_SHEET)), jelly));
        register(registry, "jelly_bread", new JellyCraftShapelessRecipe(
            new ItemStack(FDItems.FOODS.get(FDFood.JELLY_BREAD)),
            Ingredient.fromItem(Items.BREAD), jelly));
        register(registry, "mango_salad", new JellyCraftShapelessRecipe(
            new ItemStack(FDItems.FOODS.get(FDFood.MANGO_SALAD)),
            Ingredient.fromItem(Items.BOWL), new OreIngredient("cropMango"), jelly));
        registerWaterJuice(registry, FDDrink.LEMON_JUICE, "cropLemon");
        registerWaterJuice(registry, FDDrink.ORANGE_JUICE, "cropOrange");
        registerWaterJuice(registry, FDDrink.PEAR_JUICE, "cropPear");
    }

    public static void registerRuntimeRecipes() {
        if (runtimeRegistered) {
            return;
        }
        runtimeRegistered = true;
        registerSmokingRecipes();
        registerGlowberryFallbackRecipe();
        registerCookingPotRecipes();
        registerCuttingBoardRecipes();
    }

    private static void registerSmokingRecipes() {
        smoking("baked_pear", "ore:cropPear", FDFood.BAKED_PEAR);
        smoking("dried_persimmon", "ore:cropPersimmon", FDFood.DRIED_PERSIMMON);
        smoking("baked_durian", local("durian_flesh"), FDFood.BAKED_DURIAN);
    }

    private static void registerGlowberryFallbackRecipe() {
        if (!FDItems.usesLocalFruit(FruitType.GLOWBERRY)) {
            return;
        }
        CookingPotRecipeApi.registerRecipe(id("glowberry"),
            new String[] {"ore:" + FDOreDictionary.CROP_SWEET_BERRY, "minecraft:glowstone_dust"},
            new ItemStack(FruitType.GLOWBERRY.getFruit()), 200, 1.0F);
    }

    private static void registerCookingPotRecipes() {
        for (FruitType fruit : FruitType.values()) {
            List<String> ingredients = new ArrayList<>();
            for (int i = 0; i < fruit.jellyCost; i++) {
                ingredients.add(fruitIngredient(fruit));
            }
            ingredients.add("minecraft:sugar");
            ingredients.add(local("lemon_slice"));
            cooking(fruit.getId() + "_jelly", ingredients, local(fruit.getId() + "_jelly"), 1,
                "minecraft:glass_bottle");
        }

        cooking("bayberry_soup", list(
            "ore:cropBayberry", "ore:cropBayberry", "ore:cropBayberry", "ore:cropBayberry"),
            local("bayberry_soup"), 1, "minecraft:glass_bottle");
        cooking("bellini_cocktail", list(
            "minecraft:sugar", "minecraft:ice", "ore:cropPeach", "ore:cropPeach"),
            local("bellini_cocktail"), 1, "minecraft:glass_bottle");
        cooking("blueberry_custard", list(
            "ore:cropBlueberry", "ore:cropBlueberry", "ore:listAllmilk", "ore:listAllEgg", "minecraft:sugar"),
            local("blueberry_custard"), 1, "minecraft:glass_bottle");
        cooking("blueberry_muffin", list(
            "ore:cropBlueberry", "ore:cropBlueberry", "ore:foodDough", "ore:listAllmilk", "ore:listAllEgg", "minecraft:sugar"),
            local("blueberry_muffin"), 2, null);
        cooking("cranberry_muffin", list(
            "ore:cropCranberry", "ore:cropCranberry", "ore:foodDough", "ore:listAllmilk", "ore:listAllEgg", "minecraft:sugar"),
            local("cranberry_muffin"), 2, null);
        cooking("durian_pie", list(
            local("durian_flesh"), local("durian_flesh"), "farmersdelight:pie_crust", "ore:listAllEgg", "minecraft:sugar"),
            local("durian_pie"), 2, null);
        cooking("fig_chicken_stew", list(
            "ore:listAllchickenraw", "ore:cropFig", "ore:cropFig"),
            local("fig_chicken_stew"), 1, "minecraft:bowl");
        cooking("fig_tart", list(
            "ore:cropFig", "farmersdelight:pie_crust", "ore:listAllEgg", "minecraft:sugar", "ore:listAllmilk"),
            local("fig_tart"), 2, null);
        cooking("hawberry_tea", list(
            "minecraft:sugar", "ore:treeLeaves", "ore:cropHawberry", "ore:cropHawberry", "ore:cropHawberry", "ore:cropHawberry"),
            local("hawberry_tea"), 1, "minecraft:glass_bottle");
        cooking("lemon_tart", list(
            "ore:cropLemon", "farmersdelight:pie_crust", "ore:listAllEgg", "minecraft:sugar", "ore:listAllmilk"),
            local("lemon_tart"), 2, null);
        cooking("lychee_cherry_tea", list(
            "minecraft:sugar", "suikecherry:cherry_leaves", "ore:cropLychee", "ore:cropLychee", "ore:cropLychee", "ore:cropLychee"),
            local("lychee_cherry_tea"), 1, "minecraft:glass_bottle");
        cooking("lychee_chicken", list(
            "ore:listAllchickenraw", "ore:cropLychee", "ore:cropLychee", "ore:cropLychee", "ore:cropLychee", "ore:cropCabbage"),
            local("lychee_chicken"), 1, "minecraft:bowl");
        cooking("mango_milkshake", list(
            "ore:cropMango", "ore:listAllmilk", "minecraft:sugar"),
            local("mango_milkshake"), 1, "minecraft:glass_bottle");
        cooking("mango_tea", list(
            "minecraft:sugar", "ore:treeLeaves", "ore:cropMango", "ore:cropMango"),
            local("mango_tea"), 1, "minecraft:glass_bottle");
        cooking("mangosteen_cake", list(
            "minecraft:wheat", "minecraft:wheat", "minecraft:sugar", "minecraft:sugar", "ore:cropMangosteen", "ore:cropMangosteen"),
            local("mangosteen_cake"), 1, "minecraft:bowl");
        cooking("mangosteen_tea", list(
            "minecraft:sugar", "ore:treeLeaves", "ore:cropMangosteen", "ore:cropMangosteen"),
            local("mangosteen_tea"), 1, "minecraft:glass_bottle");
        cooking("orange_chicken", list(
            "ore:listAllchickenraw", local("orange_slice"), local("orange_slice"), local("orange_slice"), local("orange_slice"), "minecraft:sugar"),
            local("orange_chicken"), 1, "minecraft:bowl");
        cooking("orange_marinated_pork", list(
            "ore:listAllporkraw", local("orange_slice"), local("orange_slice"), local("orange_slice"), local("orange_slice"), "ore:cropCabbage"),
            local("orange_marinated_pork"), 1, "minecraft:bowl");
        cooking("peach_tea", list(
            "minecraft:sugar", "ore:treeLeaves", "ore:cropPeach", "ore:cropPeach"),
            local("peach_tea"), 1, "minecraft:glass_bottle");
        cooking("pear_with_rock_sugar", list(
            "minecraft:sugar", "minecraft:sugar", "minecraft:sugar", "minecraft:sugar", "ore:cropPear", "ore:cropPear"),
            local("pear_with_rock_sugar"), 1, "minecraft:bowl");
        cooking("pineapple_fried_rice", list(
            local("pineapple"), "ore:cropRice", "ore:cropRice", "ore:cropRice", "ore:cropCabbage", "ore:listAllEgg"),
            local("pineapple_fried_rice"), 1, "minecraft:bowl");
        cooking("pineapple_marinated_pork", list(
            "ore:listAllporkraw", local("pineapple_slice"), local("pineapple_slice"), local("pineapple_slice"), local("pineapple_slice"), "minecraft:carrot"),
            local("pineapple_marinated_pork"), 1, "minecraft:bowl");
        cooking("pineapple_pie", list(
            local("pineapple_slice"), local("pineapple_slice"), "farmersdelight:pie_crust", "ore:listAllEgg", "minecraft:sugar"),
            local("pineapple_pie"), 2, null);
    }

    private static void registerCuttingBoardRecipes() {
        cutting("durian", tokens(local("durian")), tokens("ore:toolAxe"),
            tokens(local("durian_flesh"), local("durian_helmet"), local("durian_shell"), local("durian_sapling")),
            new int[] {6, 1, 1, 1}, new float[] {1.0F, 1.0F, 1.0F, 1.0F});
        cutting("fig_pudding", tokens(local("fig_pudding")), tokens("ore:toolKnife"),
            tokens(local("fig_pudding_slice")), new int[] {4}, new float[] {1.0F});
        cutting("hamimelon", tokens(local("hamimelon")), tokens("ore:toolKnife"),
            tokens(local("hamimelon_slice")), new int[] {9}, new float[] {1.0F});
        cutting("lemon", tokens("ore:cropLemon"), tokens("ore:toolKnife"),
            tokens(local("lemon_slice"), local("lemon_seeds")),
            new int[] {4, 1}, new float[] {1.0F, 1.0F});
        cutting("orange", tokens("ore:cropOrange"), tokens("ore:toolKnife"),
            tokens(local("orange_slice")), new int[] {4}, new float[] {1.0F});
        cutting("pineapple", tokens(local("pineapple")), tokens("ore:toolKnife"),
            tokens(local("pineapple_slice"), local("pineapple_sapling"), local("pineapple_sapling")),
            new int[] {6, 1, 1}, new float[] {1.0F, 1.0F, 0.5F});
    }

    private static void register(IForgeRegistry<IRecipe> registry, String name, IRecipe recipe) {
        recipe.setRegistryName(new ResourceLocation(FruitsDelightLegacy.MODID, name));
        registry.register(recipe);
    }

    private static void registerWaterJuice(IForgeRegistry<IRecipe> registry, FDDrink drink, String fruitOre) {
        register(registry, drink.getId(), new WaterPotionShapelessRecipe(
            new ItemStack(FDItems.DRINKS.get(drink)), Ingredient.fromItem(Items.SUGAR),
            new OreIngredient(fruitOre), new OreIngredient(fruitOre)));
    }

    private static void cooking(String name, List<String> ingredients, String resultId, int count,
                                String containerId) {
        String[] input = ingredients.toArray(new String[0]);
        if (!tokensAvailable(input)) {
            return;
        }
        ItemStack result = stack(resultId, count);
        if (result.isEmpty()) {
            return;
        }
        if (containerId == null) {
            CookingPotRecipeApi.registerRecipe(id(name), input, result, 200, 0.1F);
            return;
        }
        ItemStack container = stack(containerId, 1);
        if (!container.isEmpty()) {
            CookingPotRecipeApi.registerRecipe(id(name), input, result, container, 200, 0.1F);
        }
    }

    private static void cutting(String name, String[] input, String[] tool, String[] result,
                                int[] counts, float[] chances) {
        if (tokensAvailable(input) && tokensAvailable(tool) && tokensAvailable(result)) {
            CuttingBoardRecipeApi.registerRecipe(id(name), input, tool, result, counts, chances);
        }
    }

    private static void smoking(String name, String input, FDFood outputFood) {
        ItemStack output = new ItemStack(FDItems.FOODS.get(outputFood));
        if (!tokensAvailable(new String[] {input})) {
            return;
        }
        CampfireCookingRecipeManager.registerScriptRecipe(
            id(name + "_campfire"), new String[] {input}, output.copy(), 600);
        for (ItemStack stack : inputStacks(input)) {
            ItemStack furnaceInput = stack.copy();
            furnaceInput.setCount(1);
            FurnaceRecipes.instance().addSmeltingRecipe(furnaceInput, output.copy(), 0.1F);
        }
    }

    private static List<ItemStack> inputStacks(String token) {
        if (token.startsWith("ore:")) {
            return OreDictionary.getOres(token.substring(4), false);
        }
        ItemStack stack = stack(token, 1);
        return stack.isEmpty() ? java.util.Collections.emptyList()
            : java.util.Collections.singletonList(stack);
    }

    private static boolean tokensAvailable(String[] tokens) {
        for (String token : tokens) {
            if (token.startsWith("ore:")) {
                String ore = token.substring(4);
                if (!OreDictionary.doesOreNameExist(ore) || OreDictionary.getOres(ore).isEmpty()) {
                    return false;
                }
            } else if (!ForgeRegistries.ITEMS.containsKey(new ResourceLocation(token))) {
                return false;
            }
        }
        return true;
    }

    private static String fruitIngredient(FruitType fruit) {
        switch (fruit) {
            case APPLE:
                return "minecraft:apple";
            case GLOWBERRY:
                return fruit.getFruit().getRegistryName().toString();
            case HAMIMELON:
                return local("hamimelon_slice");
            case MELON:
                return "minecraft:melon";
            case PINEAPPLE:
                return local("pineapple_slice");
            case SWEETBERRY:
                return "ore:" + FDOreDictionary.CROP_SWEET_BERRY;
            case CHORUS:
                return "minecraft:chorus_fruit";
            case DURIAN:
                return local("durian_flesh");
            default:
                return "ore:crop" + titleCase(fruit.getId());
        }
    }

    private static String titleCase(String value) {
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static ItemStack stack(String id, int count) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count);
    }

    private static List<String> list(String... values) {
        List<String> result = new ArrayList<>();
        java.util.Collections.addAll(result, values);
        return result;
    }

    private static String[] tokens(String... values) {
        return values;
    }

    private static String local(String path) {
        return FruitsDelightLegacy.MODID + ":" + path;
    }

    private static String id(String path) {
        return local(path);
    }
}
