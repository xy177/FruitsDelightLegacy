package xy177.fruitsdelightlegacy.common.recipe;

import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;

public final class WaterPotionShapelessRecipe extends ShapelessRecipes {
    public WaterPotionShapelessRecipe(ItemStack result, Ingredient... otherIngredients) {
        super("", result, ingredients(otherIngredients));
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        if (!super.matches(inventory, world)) {
            return false;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.getItem() == Items.POTIONITEM
                && PotionUtils.getPotionFromItem(stack) != PotionTypes.WATER) {
                return false;
            }
        }
        return true;
    }

    private static NonNullList<Ingredient> ingredients(Ingredient... otherIngredients) {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(Ingredient.fromItem(Items.POTIONITEM));
        for (Ingredient ingredient : otherIngredients) {
            ingredients.add(ingredient);
        }
        return ingredients;
    }
}
