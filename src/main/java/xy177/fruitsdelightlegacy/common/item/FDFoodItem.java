package xy177.fruitsdelightlegacy.common.item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.wdcftgg.farmersdelightlegacy.api.food.AddonFoodItem;
import com.wdcftgg.farmersdelightlegacy.common.Configuration;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.Potion;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import xy177.fruitsdelightlegacy.common.food.EffectSpec;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FoodType;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public class FDFoodItem extends AddonFoodItem {
    public static final String JELLY_EFFECT_ROOT = "JellyEffectRoot";

    private final FoodType type;
    private final FruitType fruit;
    private final List<EffectSpec> effects;
    private final boolean allowJelly;
    private int creativeJellyLayers;

    public FDFoodItem(FoodType type, FruitType fruit, List<EffectSpec> effects, boolean allowJelly) {
        super(type.food, type.saturation, false);
        this.type = type;
        this.fruit = fruit;
        this.effects = effects == null ? java.util.Collections.emptyList() : effects;
        this.allowJelly = allowJelly;
        setMaxStackSize(type.stackSize);
        if (type.alwaysEat) {
            setAlwaysEdible();
        }
    }

    public FDFoodItem(FoodType type, FruitType fruit) {
        this(type, fruit, java.util.Collections.emptyList(), false);
    }

    public FDFoodItem setCreativeJellyLayers(int layers) {
        creativeJellyLayers = Math.max(0, layers);
        return this;
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) {
            return;
        }
        if (creativeJellyLayers == 0) {
            super.getSubItems(tab, items);
            return;
        }
        for (FruitType jelly : FruitType.values()) {
            ItemStack stack = new ItemStack(this);
            for (int layer = 0; layer < creativeJellyLayers; layer++) {
                addJelly(stack, jelly);
            }
            items.add(stack);
        }
    }

    public static int getJellyColor(ItemStack stack, int tintIndex) {
        List<FruitType> fruits = getJellyFruits(stack);
        return tintIndex == 0 || fruits.isEmpty()
            ? 0xFFFFFFFF : fruits.get(tintIndex % fruits.size()).color;
    }

    @Override
    public void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        if (world.isRemote) {
            return;
        }
        for (Map.Entry<FruitType, Integer> entry : getFruitEffectLevels(stack).entrySet()) {
            entry.getKey().applyEffects(player, entry.getValue());
        }
        for (EffectSpec spec : effects) {
            if (player.getRNG().nextFloat() <= spec.getChance(type.effectLevel)) {
                PotionEffect effect = spec.create(type.effectLevel);
                if (effect != null) {
                    player.addPotionEffect(effect);
                }
            }
        }
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return type.action;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return type.fast ? 16 : 32;
    }

    @Override
    public boolean hasContainerItem(ItemStack stack) {
        return type.container != null;
    }

    @Override
    public ItemStack getContainerItem(ItemStack stack) {
        return type.container == null ? ItemStack.EMPTY : new ItemStack(type.container);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase consumer) {
        ItemStack result = super.onItemUseFinish(stack, world, consumer);
        if (type.container == null || consumer instanceof EntityPlayer
            && ((EntityPlayer) consumer).capabilities.isCreativeMode) {
            return result;
        }
        ItemStack container = new ItemStack(type.container);
        if (result.isEmpty()) {
            return container;
        }
        if (consumer instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) consumer;
            if (!player.inventory.addItemStackToInventory(container)) {
                player.dropItem(container, false);
            }
        }
        return result;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        super.addInformation(stack, world, tooltip, flag);
        List<FruitType> jelly = getJellyFruits(stack);
        if (!jelly.isEmpty()) {
            tooltip.add(TextFormatting.GOLD + new TextComponentTranslation(
                "fruits_delight_legacy.tooltip.jelly_content").getFormattedText());
            for (FruitType type : jelly) {
                tooltip.add(TextFormatting.GRAY + new TextComponentTranslation(
                    "tile.fruits_delight_legacy." + type.getId() + "_jelly.name").getFormattedText());
            }
        } else if (allowJelly) {
            tooltip.add(TextFormatting.DARK_PURPLE + new TextComponentTranslation(
                "fruits_delight_legacy.tooltip.allow_jelly").getFormattedText());
        }
        if (type == FoodType.DURIAN_FLESH) {
            tooltip.add(TextFormatting.GRAY + new TextComponentTranslation(
                "fruits_delight_legacy.tooltip.durian_seed").getFormattedText());
        }
        if (Configuration.foodEffectTooltip) {
            addEffectInformation(stack, tooltip);
        }
    }

    private Map<FruitType, Integer> getFruitEffectLevels(ItemStack stack) {
        Map<FruitType, Integer> levels = new LinkedHashMap<>();
        if (fruit != null && type.effectLevel > 0) {
            levels.put(fruit, type.effectLevel);
        }
        for (FruitType jelly : getJellyFruits(stack)) {
            Integer old = levels.get(jelly);
            levels.put(jelly, (old == null ? 0 : old) + FoodType.JELLY.effectLevel);
        }
        return levels;
    }

    private void addEffectInformation(ItemStack stack, List<String> tooltip) {
        for (Map.Entry<FruitType, Integer> entry : getFruitEffectLevels(stack).entrySet()) {
            for (EffectSpec spec : entry.getKey().getEffects()) {
                addEffectInformation(spec, entry.getValue(), tooltip);
            }
        }
        for (EffectSpec spec : effects) {
            addEffectInformation(spec, type.effectLevel, tooltip);
        }
    }

    static void addEffectInformation(FDFood food, List<String> tooltip) {
        if (food.fruit != null && food.type.effectLevel > 0) {
            for (EffectSpec spec : food.fruit.getEffects()) {
                addEffectInformation(spec, food.type.effectLevel, tooltip);
            }
        }
        for (EffectSpec spec : food.effects) {
            addEffectInformation(spec, food.type.effectLevel, tooltip);
        }
    }

    private static void addEffectInformation(EffectSpec spec, int level, List<String> tooltip) {
        PotionEffect effect = spec.create(level);
        if (effect == null) {
            return;
        }
        String name = new TextComponentTranslation(effect.getEffectName()).getFormattedText();
        String duration = Potion.getPotionDurationString(effect, 1.0F);
        TextFormatting color = effect.getPotion().isBadEffect() ? TextFormatting.RED : TextFormatting.BLUE;
        TextComponentTranslation effectLine = new TextComponentTranslation(
            "farmersdelight.tooltip.food.effect", name, duration);
        effectLine.getStyle().setColor(color);
        tooltip.add(effectLine.getFormattedText());
        float chance = spec.getChance(level);
        if (chance < 0.999F) {
            TextComponentTranslation chanceLine = new TextComponentTranslation(
                "farmersdelight.tooltip.food.effect_chance", Math.round(chance * 100.0F));
            chanceLine.getStyle().setColor(color);
            tooltip.add(chanceLine.getFormattedText());
        }
    }

    public static void addJelly(ItemStack stack, FruitType fruit) {
        NBTTagList list = stack.getOrCreateSubCompound(JELLY_EFFECT_ROOT).getTagList("Fruits", 8);
        list.appendTag(new NBTTagString(fruit.name()));
        stack.getSubCompound(JELLY_EFFECT_ROOT).setTag("Fruits", list);
    }

    public static List<FruitType> getJellyFruits(ItemStack stack) {
        List<FruitType> result = new ArrayList<>();
        if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey(JELLY_EFFECT_ROOT, 10)) {
            return result;
        }
        NBTTagList list = stack.getSubCompound(JELLY_EFFECT_ROOT).getTagList("Fruits", 8);
        for (int i = 0; i < list.tagCount(); i++) {
            try {
                result.add(FruitType.valueOf(list.getStringTagAt(i)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return result;
    }
}
