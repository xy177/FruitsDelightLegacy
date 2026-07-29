package xy177.fruitsdelightlegacy.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.wdcftgg.farmersdelightlegacy.common.registry.ModBlocks;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;

@JEIPlugin
public final class FruitsDelightLegacyJeiPlugin implements IModPlugin {
    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        registry.addRecipeCategories(
            new FDCauldronRecipeCategory(registry.getJeiHelpers().getGuiHelper(),
                FDJeiRecipeTypes.CAULDRON, "fruits_delight_legacy.jei.cauldron"),
            new FDCauldronRecipeCategory(registry.getJeiHelpers().getGuiHelper(),
                FDJeiRecipeTypes.HEATED_CAULDRON, "fruits_delight_legacy.jei.cauldron_heat")
        );
    }

    @Override
    public void register(IModRegistry registry) {
        if (!FDLConfig.enableCauldronRecipes) {
            return;
        }
        List<FDCauldronJeiRecipe> normal = new ArrayList<>();
        List<FDCauldronJeiRecipe> heated = new ArrayList<>();
        for (FDCauldronJeiRecipe recipe : FDCauldronJeiRecipe.createRecipes()) {
            (recipe.isHeated() ? heated : normal).add(recipe);
        }
        registry.addRecipes(normal, FDJeiRecipeTypes.CAULDRON);
        registry.addRecipes(heated, FDJeiRecipeTypes.HEATED_CAULDRON);

        ItemStack cauldron = new ItemStack(Items.CAULDRON);
        registry.addRecipeCatalyst(cauldron, FDJeiRecipeTypes.CAULDRON, FDJeiRecipeTypes.HEATED_CAULDRON);
        registry.addRecipeCatalyst(new ItemStack(Items.LAVA_BUCKET), FDJeiRecipeTypes.HEATED_CAULDRON);
        registry.addRecipeCatalyst(new ItemStack(Items.FLINT_AND_STEEL), FDJeiRecipeTypes.HEATED_CAULDRON);

        Item stove = Item.getItemFromBlock(ModBlocks.STOVE);
        if (stove != Items.AIR) {
            registry.addRecipeCatalyst(new ItemStack(stove), FDJeiRecipeTypes.HEATED_CAULDRON);
        }
    }
}
