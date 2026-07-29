package xy177.fruitsdelightlegacy.compat.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

final class FDCauldronRecipeCategory implements IRecipeCategory<FDCauldronJeiRecipe> {
    private static final ResourceLocation BACKGROUND = new ResourceLocation(FruitsDelightLegacy.MODID,
        "textures/jei/background.png");

    private final String uid;
    private final String titleKey;
    private final IDrawable background;
    private final IDrawable icon;

    FDCauldronRecipeCategory(IGuiHelper helper, String uid, String titleKey) {
        this.uid = uid;
        this.titleKey = titleKey;
        this.background = helper.createDrawable(BACKGROUND, 0, 18, 108, 18);
        this.icon = helper.createDrawableIngredient(new ItemStack(FDItems.DUMMY_CAULDRON));
    }

    @Override
    public String getUid() {
        return uid;
    }

    @Override
    public String getTitle() {
        return I18n.format(titleKey);
    }

    @Override
    public String getModName() {
        return FruitsDelightLegacy.NAME;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayout layout, FDCauldronJeiRecipe recipe, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        stacks.init(0, true, 0, 0);
        stacks.set(0, recipe.getBlockInput());
        stacks.init(1, true, 18, 0);
        stacks.set(1, recipe.getItemInputs());
        stacks.init(2, false, 72, 0);
        stacks.set(2, recipe.getBlockOutput());
        stacks.init(3, false, 90, 0);
        if (!recipe.getItemOutput().isEmpty()) {
            stacks.set(3, recipe.getItemOutput());
        }
    }
}
