package xy177.fruitsdelightlegacy.compat.jei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDBlocks;
import xy177.fruitsdelightlegacy.common.registry.FDItems;
import xy177.fruitsdelightlegacy.common.registry.FDOreDictionary;

final class FDCauldronJeiRecipe implements IRecipeWrapper {
    private final ItemStack blockInput;
    private final List<ItemStack> itemInputs;
    private final ItemStack blockOutput;
    private final ItemStack itemOutput;
    private final boolean heated;

    private FDCauldronJeiRecipe(ItemStack blockInput, List<ItemStack> itemInputs, ItemStack blockOutput,
                               ItemStack itemOutput, boolean heated) {
        this.blockInput = blockInput;
        this.itemInputs = copyStacks(itemInputs);
        this.blockOutput = blockOutput;
        this.itemOutput = itemOutput;
        this.heated = heated;
    }

    static List<FDCauldronJeiRecipe> createRecipes() {
        FDItems.bootstrap();
        List<FDCauldronJeiRecipe> recipes = new ArrayList<>();
        ItemStack waterCauldron = new ItemStack(FDItems.DUMMY_CAULDRON);

        recipes.add(recipe(waterCauldron, new ItemStack(FDItems.FOODS.get(FDFood.LEMON_SLICE)),
            new ItemStack(FDBlocks.LEMONADE_CAULDRON), ItemStack.EMPTY, false));

        for (FruitType fruit : FruitType.values()) {
            ItemStack fruitCauldron = new ItemStack(FDBlocks.FRUIT_CAULDRONS.get(fruit));
            ItemStack jellyCauldron = new ItemStack(FDBlocks.JELLY_CAULDRONS.get(fruit));
            ItemStack jelloCauldron = new ItemStack(FDBlocks.JELLO_CAULDRONS.get(fruit));

            recipes.add(recipe(waterCauldron, new ItemStack(FDItems.JELLIES.get(fruit), 3),
                fruitCauldron, ItemStack.EMPTY, false));

            int fruitCount = 12 / (4 / fruit.jellyCost);
            List<ItemStack> fruitInputs = fruit == FruitType.SWEETBERRY
                ? sweetBerryInputs(fruitCount)
                : Collections.singletonList(new ItemStack(fruit.getFruit(), fruitCount));
            recipes.add(recipe(new ItemStack(FDBlocks.LEMONADE_CAULDRON), fruitInputs,
                fruitCauldron, ItemStack.EMPTY, true));
            recipes.add(recipe(fruitCauldron, new ItemStack(Items.SUGAR),
                jellyCauldron, ItemStack.EMPTY, true));
            recipes.add(recipe(jellyCauldron, new ItemStack(Items.SLIME_BALL),
                jelloCauldron, ItemStack.EMPTY, true));

            recipes.add(recipe(jellyCauldron, new ItemStack(Items.GLASS_BOTTLE, 3),
                new ItemStack(Items.CAULDRON), new ItemStack(FDItems.JELLIES.get(fruit), 3), false));
            recipes.add(recipe(jelloCauldron, new ItemStack(Items.BOWL, 3),
                new ItemStack(Items.CAULDRON), new ItemStack(FDItems.JELLOS.get(fruit), 3), false));
        }
        return recipes;
    }

    private static FDCauldronJeiRecipe recipe(ItemStack blockInput, ItemStack itemInput,
                                              ItemStack blockOutput, ItemStack itemOutput,
                                              boolean heated) {
        return recipe(blockInput, Collections.singletonList(itemInput), blockOutput, itemOutput, heated);
    }

    private static FDCauldronJeiRecipe recipe(ItemStack blockInput, List<ItemStack> itemInputs,
                                              ItemStack blockOutput, ItemStack itemOutput,
                                              boolean heated) {
        return new FDCauldronJeiRecipe(blockInput.copy(), itemInputs, blockOutput.copy(),
            itemOutput.copy(), heated);
    }

    private static List<ItemStack> sweetBerryInputs(int count) {
        List<ItemStack> inputs = new ArrayList<>();
        for (ItemStack ore : OreDictionary.getOres(FDOreDictionary.CROP_SWEET_BERRY, false)) {
            ItemStack input = ore.copy();
            input.setCount(count);
            if (!contains(inputs, input)) {
                inputs.add(input);
            }
        }
        if (inputs.isEmpty()) {
            inputs.add(new ItemStack(FruitType.SWEETBERRY.getFruit(), count));
        }
        return inputs;
    }

    private static boolean contains(List<ItemStack> stacks, ItemStack candidate) {
        for (ItemStack stack : stacks) {
            if (ItemStack.areItemStacksEqual(stack, candidate)) {
                return true;
            }
        }
        return false;
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) {
            copies.add(stack.copy());
        }
        return copies;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        List<List<ItemStack>> inputs = new ArrayList<>(2);
        inputs.add(Collections.singletonList(blockInput.copy()));
        inputs.add(copyStacks(itemInputs));
        ingredients.setInputLists(ItemStack.class, inputs);

        List<ItemStack> outputs = new ArrayList<>(2);
        outputs.add(blockOutput.copy());
        if (!itemOutput.isEmpty()) {
            outputs.add(itemOutput.copy());
        }
        ingredients.setOutputs(ItemStack.class, outputs);
    }

    ItemStack getBlockInput() {
        return blockInput;
    }

    List<ItemStack> getItemInputs() {
        return itemInputs;
    }

    ItemStack getBlockOutput() {
        return blockOutput;
    }

    ItemStack getItemOutput() {
        return itemOutput;
    }

    boolean isHeated() {
        return heated;
    }
}
