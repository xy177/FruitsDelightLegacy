package xy177.fruitsdelightlegacy.common.food;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;

public final class FDFoodUtil {
    private FDFoodUtil() {
    }

    public static void eat(EntityPlayer player, FDFood food, float portion) {
        FoodType type = food.type;
        player.getFoodStats().addStats(Math.max(1, Math.round(type.food * portion)), type.saturation);
        if (food.fruit != null && type.effectLevel > 0) {
            food.fruit.applyEffects(player, type.effectLevel, portion);
        }
        for (EffectSpec spec : food.effects) {
            if (player.getRNG().nextFloat() > spec.getChance(type.effectLevel)) {
                continue;
            }
            PotionEffect effect = spec.create(type.effectLevel);
            if (effect != null) {
                player.addPotionEffect(scaleDuration(effect, portion));
            }
        }
    }

    private static PotionEffect scaleDuration(PotionEffect effect, float scale) {
        return new PotionEffect(effect.getPotion(), Math.max(1, Math.round(effect.getDuration() * scale)),
            effect.getAmplifier(), effect.getIsAmbient(), effect.doesShowParticles());
    }
}
