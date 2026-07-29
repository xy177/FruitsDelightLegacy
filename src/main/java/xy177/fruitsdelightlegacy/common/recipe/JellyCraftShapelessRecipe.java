package xy177.fruitsdelightlegacy.common.recipe;

import java.util.Map;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.item.FDFoodItem;
import xy177.fruitsdelightlegacy.common.item.ItemJam;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

public final class JellyCraftShapelessRecipe extends ShapelessRecipes {
    public JellyCraftShapelessRecipe(ItemStack result, Ingredient... ingredients) {
        super("", result, ingredientList(ingredients));
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        ItemStack result = super.getCraftingResult(inventory);
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack input = inventory.getStackInSlot(slot);
            if (input.isEmpty()) {
                continue;
            }
            for (Map.Entry<FruitType, ItemJam> entry : FDItems.JELLIES.entrySet()) {
                if (input.getItem() == entry.getValue()) {
                    FDFoodItem.addJelly(result, entry.getKey());
                    break;
                }
            }
        }
        return result;
    }

    private static NonNullList<Ingredient> ingredientList(Ingredient... ingredients) {
        NonNullList<Ingredient> result = NonNullList.create();
        for (Ingredient ingredient : ingredients) {
            result.add(ingredient);
        }
        return result;
    }
}
