package xy177.fruitsdelightlegacy.common.effect;

import java.util.List;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

public final class PotionAura extends FDPotion {
    public enum Type {
        RAGE,
        HEAL,
        ALIENATING
    }

    private final Type type;
    private final int period;

    public PotionAura(String id, boolean bad, int color, Type type, int period) {
        super(id, bad, color);
        this.type = type;
        this.period = period;
    }

    public int getRange() {
        switch (type) {
            case RAGE:
                return FDLConfig.rageEffectRange;
            case HEAL:
                return FDLConfig.healEffectRange;
            case ALIENATING:
                return FDLConfig.alienatingEffectRange;
            default:
                throw new IllegalStateException("Unknown aura type: " + type);
        }
    }

    public EnumParticleTypes getParticle() {
        switch (type) {
            case RAGE:
                return EnumParticleTypes.VILLAGER_ANGRY;
            case HEAL:
                return EnumParticleTypes.HEART;
            case ALIENATING:
                return EnumParticleTypes.EXPLOSION_NORMAL;
            default:
                throw new IllegalStateException("Unknown aura type: " + type);
        }
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return true;
    }

    @Override
    public void performEffect(EntityLivingBase owner, int amplifier) {
        World world = owner.world;
        if (world.isRemote || owner.ticksExisted % period != 0) {
            return;
        }
        AxisAlignedBB area = owner.getEntityBoundingBox().grow(getRange());
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, area);
        if (type == Type.HEAL) {
            for (EntityLivingBase target : targets) {
                MobEffects.INSTANT_HEALTH.performEffect(target, amplifier);
            }
            return;
        }
        for (EntityLivingBase target : targets) {
            if (target == owner) {
                continue;
            }
            if (type == Type.RAGE && target instanceof EntityLiving) {
                EntityLiving mob = (EntityLiving) target;
                if (mob.getAttackTarget() == null && EntityAITarget.isSuitableTarget(mob, owner, false, false)) {
                    mob.setAttackTarget(owner);
                }
            } else if (type == Type.ALIENATING && !target.isPotionActive(FDEffects.ALIENATING)) {
                target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 40, 0, true, true));
                target.addPotionEffect(new PotionEffect(FDEffects.DISGUSTED, 40, 0, true, true));
            }
        }
    }
}
