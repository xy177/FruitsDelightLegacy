package xy177.fruitsdelightlegacy.common.registry;

import net.minecraft.potion.Potion;
import net.minecraft.init.MobEffects;
import net.minecraftforge.registries.IForgeRegistry;
import xy177.fruitsdelightlegacy.common.effect.FDPotion;
import xy177.fruitsdelightlegacy.common.effect.PotionAura;
import xy177.fruitsdelightlegacy.common.effect.PotionChorus;
import xy177.fruitsdelightlegacy.common.effect.PotionCycling;
import xy177.fruitsdelightlegacy.common.effect.PotionRemoval;

public final class FDEffects {
    public static final Potion ASTRINGENT = new FDPotion("astringent", false, 0xE15F1E);
    public static final Potion SLIDING = new FDPotion("sliding", false, 0xFBECD6);
    public static final Potion SHRINKING = new FDPotion("shrinking", false, 0xCF2626);
    public static final Potion LOZENGE = new FDPotion("lozenge", false, 0xBECB32);
    public static final Potion APPETIZING = new FDPotion("appetizing", false, 0xBF1D1D);
    public static final Potion RAGE_AURA = new PotionAura("rage_aura", false, 0xFFB229,
        PotionAura.Type.RAGE, 10);
    public static final Potion HEAL_AURA = new PotionAura("heal_aura", false, 0xE78264,
        PotionAura.Type.HEAL, 60);
    public static final Potion REFRESHING = new PotionRemoval("refreshing", 0xFFE47A,
        MobEffects.MINING_FATIGUE);
    public static final Potion SWEETENING = new PotionRemoval("sweetening", 0xFDDC28,
        MobEffects.SLOWNESS);
    public static final Potion BRIGHTENING = new PotionRemoval("brightening", 0x5A32BF,
        MobEffects.BLINDNESS);
    public static final Potion RECOVERING = new PotionRemoval("recovering", 0xF7970F,
        MobEffects.POISON, MobEffects.WITHER);
    public static final Potion CHORUS = new PotionChorus("chorus", 0xD0A9D7);
    public static final Potion DIGESTING = new FDPotion("digesting", false, 0xE08517);
    public static final Potion LEAF_PIERCING = new FDPotion("leaf_piercing", false, 0x541135);
    public static final Potion CYCLING = new PotionCycling("cycling", 0x89D90D);
    public static final Potion DISGUSTED = new FDPotion("disgusted", true, 0xEDD955);
    public static final Potion ALIENATING = new PotionAura("alienating", false, 0xEDD955,
        PotionAura.Type.ALIENATING, 20);
    public static final Potion SUSPICIOUS_SMELL = new FDPotion("suspicious_smell", false, 0xEDD955);

    private static final Potion[] ALL = {
        ASTRINGENT, SLIDING, SHRINKING, LOZENGE, APPETIZING, RAGE_AURA, HEAL_AURA,
        REFRESHING, SWEETENING, BRIGHTENING, RECOVERING, CHORUS, DIGESTING,
        LEAF_PIERCING, CYCLING, DISGUSTED, ALIENATING, SUSPICIOUS_SMELL
    };

    private FDEffects() {
    }

    public static void register(IForgeRegistry<Potion> registry) {
        registry.registerAll(ALL);
    }
}
