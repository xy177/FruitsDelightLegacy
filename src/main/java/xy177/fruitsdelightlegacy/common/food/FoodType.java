package xy177.fruitsdelightlegacy.common.food;

import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;

public enum FoodType {
    JUICE(1, 0.2F, 10, false, true, 16, Items.GLASS_BOTTLE, EnumAction.DRINK),
    COCKTAIL(1, 0.2F, 20, false, true, 16, Items.GLASS_BOTTLE, EnumAction.DRINK),
    JELLY(4, 0.3F, 20, false, false, 16, Items.GLASS_BOTTLE, EnumAction.DRINK),
    JELLO(1, 0.3F, 20, true, true, 16, Items.BOWL, EnumAction.EAT),
    FRUIT(4, 0.3F, 5, false, false, 64, null, EnumAction.EAT),
    SLICE(2, 0.3F, 0, true, false, 64, null, EnumAction.EAT),
    SHEET(3, 0.3F, 10, true, false, 64, null, EnumAction.EAT),
    STICK(4, 0.4F, 10, true, false, 64, Items.STICK, EnumAction.EAT),
    SWEET(8, 0.5F, 20, false, false, 64, null, EnumAction.EAT),
    CREAM(6, 0.5F, 20, false, false, 16, Items.GLASS_BOTTLE, EnumAction.DRINK),
    BOWL(8, 0.6F, 30, false, false, 16, Items.BOWL, EnumAction.EAT),
    MEAL(12, 0.8F, 40, false, false, 16, Items.BOWL, EnumAction.EAT),
    DESSERT(5, 0.4F, 20, false, false, 64, null, EnumAction.EAT),
    STAPLE(14, 0.8F, 40, false, false, 16, Items.BOWL, EnumAction.EAT),
    ROLL(3, 0.4F, 10, true, false, 64, null, EnumAction.EAT),
    COOKIE(1, 0.3F, 5, true, false, 64, null, EnumAction.EAT),
    MANGOSTEEN_CAKE(9, 0.6F, 30, false, false, 16, Items.BOWL, EnumAction.EAT),
    DURIAN_FLESH(4, 0.3F, 0, false, false, 64, null, EnumAction.EAT);

    public final int food;
    public final float saturation;
    public final int effectLevel;
    public final boolean fast;
    public final boolean alwaysEat;
    public final int stackSize;
    public final Item container;
    public final EnumAction action;

    FoodType(int food, float saturation, int effectLevel, boolean fast, boolean alwaysEat,
             int stackSize, Item container, EnumAction action) {
        this.food = food;
        this.saturation = saturation;
        this.effectLevel = effectLevel;
        this.fast = fast;
        this.alwaysEat = alwaysEat;
        this.stackSize = stackSize;
        this.container = container;
        this.action = action;
    }
}
