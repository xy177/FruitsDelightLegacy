package xy177.fruitsdelightlegacy.common.food;

import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class EffectSpec {
    private final Supplier<Potion> potion;
    private final IntUnaryOperator duration;
    private final IntUnaryOperator amplifier;
    private final IntToDoubleFunction chance;

    public EffectSpec(Supplier<Potion> potion, IntUnaryOperator duration, IntUnaryOperator amplifier,
                      IntToDoubleFunction chance) {
        this.potion = potion;
        this.duration = duration;
        this.amplifier = amplifier;
        this.chance = chance;
    }

    public static EffectSpec scaled(Supplier<Potion> potion, int durationFactor) {
        return scaled(potion, durationFactor, 0);
    }

    public static EffectSpec scaled(Supplier<Potion> potion, int durationFactor, int amplifier) {
        return new EffectSpec(potion, level -> level * durationFactor, level -> amplifier, level -> 1.0D);
    }

    public static EffectSpec fixed(ResourceLocation potion, int duration, int amplifier) {
        return new EffectSpec(() -> ForgeRegistries.POTIONS.getValue(potion), level -> duration,
            level -> amplifier, level -> 1.0D);
    }

    public PotionEffect create(int level) {
        Potion value = potion.get();
        if (value == null) {
            return null;
        }
        return new PotionEffect(value, Math.max(1, duration.applyAsInt(level)),
            Math.max(0, amplifier.applyAsInt(level)));
    }

    public float getChance(int level) {
        return (float) Math.max(0.0D, Math.min(1.0D, chance.applyAsDouble(level)));
    }
}
