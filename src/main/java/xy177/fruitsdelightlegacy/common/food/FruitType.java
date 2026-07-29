package xy177.fruitsdelightlegacy.common.food;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

public enum FruitType {
    APPLE(2, 0xC3833D, Items.APPLE, EffectSpec.scaled(() -> net.minecraft.init.MobEffects.ABSORPTION, 20)),
    BLUEBERRY(4, 0x5A32BF, null,
        EffectSpec.scaled(() -> net.minecraft.init.MobEffects.NIGHT_VISION, 20),
        EffectSpec.scaled(() -> FDEffects.BRIGHTENING, 20)),
    GLOWBERRY(4, 0xFAAB16, null, EffectSpec.scaled(() -> net.minecraft.init.MobEffects.GLOWING, 80)),
    HAMIMELON(4, 0xFFC14E, null, EffectSpec.scaled(() -> net.minecraft.init.MobEffects.HEALTH_BOOST, 20)),
    MELON(4, 0xC83627, Items.MELON, EffectSpec.scaled(() -> net.minecraft.init.MobEffects.REGENERATION, 40)),
    HAWBERRY(4, 0xBF1D1D, null, EffectSpec.scaled(() -> FDEffects.APPETIZING, 20)),
    LYCHEE(4, 0xFFF2FC, null, EffectSpec.scaled(() -> net.minecraft.init.MobEffects.STRENGTH, 10, 2)),
    MANGO(2, 0xFFB229, null,
        EffectSpec.scaled(() -> net.minecraft.init.MobEffects.STRENGTH, 20, 2),
        EffectSpec.scaled(() -> FDEffects.RAGE_AURA, 20)),
    ORANGE(2, 0xF7970F, null,
        EffectSpec.scaled(() -> net.minecraft.init.MobEffects.REGENERATION, 20),
        EffectSpec.scaled(() -> FDEffects.RECOVERING, 20)),
    PEACH(2, 0xE78264, null, EffectSpec.scaled(() -> FDEffects.HEAL_AURA, 10)),
    PEAR(2, 0xBECB32, null, EffectSpec.scaled(() -> FDEffects.LOZENGE, 20)),
    PERSIMMON(2, 0xE15F1E, null, EffectSpec.scaled(() -> FDEffects.ASTRINGENT, 80)),
    PINEAPPLE(4, 0xFDDC28, null,
        EffectSpec.scaled(() -> net.minecraft.init.MobEffects.SPEED, 20),
        EffectSpec.scaled(() -> FDEffects.SWEETENING, 20)),
    LEMON(2, 0xFFE47A, null,
        EffectSpec.scaled(() -> net.minecraft.init.MobEffects.HASTE, 20),
        EffectSpec.scaled(() -> FDEffects.REFRESHING, 20)),
    CRANBERRY(4, 0xCF2626, null, EffectSpec.scaled(() -> FDEffects.SHRINKING, 80)),
    MANGOSTEEN(2, 0xFBECD6, null, EffectSpec.scaled(() -> FDEffects.SLIDING, 80)),
    SWEETBERRY(4, 0xC41A4F, null),
    CHORUS(2, 0xD0A9D7, Items.CHORUS_FRUIT,
        new EffectSpec(() -> FDEffects.CHORUS, level -> 1, level -> 0,
            level -> Math.min(1.0D, level * 0.05D))),
    BAYBERRY(4, 0x541135, null, EffectSpec.scaled(() -> FDEffects.LEAF_PIERCING, 20)),
    KIWI(2, 0x89D90D, null, EffectSpec.scaled(() -> FDEffects.CYCLING, 4)),
    FIG(2, 0xE08517, null, EffectSpec.scaled(() -> FDEffects.DIGESTING, 80)),
    DURIAN(2, 0xEDD955, null,
        EffectSpec.scaled(() -> FDEffects.ALIENATING, 40),
        EffectSpec.scaled(() -> FDEffects.SUSPICIOUS_SMELL, 80));

    public final int jellyCost;
    public final int color;
    private final List<EffectSpec> effects;
    private Item fruit;

    FruitType(int jellyCost, int color, Item fruit, EffectSpec... effects) {
        this.jellyCost = jellyCost;
        this.color = 0xFF000000 | color;
        this.fruit = fruit;
        this.effects = Collections.unmodifiableList(Arrays.asList(effects));
    }

    public String getId() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public Item getFruit() {
        if (fruit == null) {
            throw new IllegalStateException("Fruit item has not been assigned: " + getId());
        }
        return fruit;
    }

    public void setFruit(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("item");
        }
        fruit = item;
    }

    public List<EffectSpec> getEffects() {
        return effects;
    }

    public void applyEffects(net.minecraft.entity.player.EntityPlayer player, int level) {
        applyEffects(player, level, 1.0F);
    }

    public void applyEffects(net.minecraft.entity.player.EntityPlayer player, int level, float durationScale) {
        for (EffectSpec spec : effects) {
            if (player.getRNG().nextFloat() > spec.getChance(level)) {
                continue;
            }
            PotionEffect effect = spec.create(level);
            if (effect != null) {
                player.addPotionEffect(new PotionEffect(effect.getPotion(),
                    Math.max(1, Math.round(effect.getDuration() * durationScale)), effect.getAmplifier(),
                    effect.getIsAmbient(), effect.doesShowParticles()));
            }
        }
    }
}
