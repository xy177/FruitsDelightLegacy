package xy177.fruitsdelightlegacy.common.effect;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.potion.Potion;

public final class PotionRemoval extends FDPotion {
    private final Set<Potion> removedPotions;

    public PotionRemoval(String id, int color, Potion... removedPotions) {
        super(id, false, color);
        this.removedPotions = new HashSet<>(Arrays.asList(removedPotions));
    }

    public boolean removes(Potion potion) {
        return removedPotions.contains(potion);
    }

    @Override
    public void applyAttributesModifiersToEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap,
                                                  int amplifier) {
        for (Potion potion : removedPotions) {
            if (entity.isPotionActive(potion)) {
                entity.removePotionEffect(potion);
            }
        }
    }
}
