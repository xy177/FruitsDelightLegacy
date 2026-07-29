package xy177.fruitsdelightlegacy.common.effect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public final class PotionChorus extends FDPotion {
    public PotionChorus(String id, int color) {
        super(id, false, color);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration == 1;
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (entity.world.isRemote) {
            return;
        }
        double oldX = entity.posX;
        double oldY = entity.posY;
        double oldZ = entity.posZ;
        for (int i = 0; i < 16; i++) {
            double x = entity.posX + (entity.getRNG().nextDouble() - 0.5D) * 16.0D;
            double y = MathHelper.clamp(entity.posY + entity.getRNG().nextInt(16) - 8, 0.0D,
                entity.world.getActualHeight() - 1.0D);
            double z = entity.posZ + (entity.getRNG().nextDouble() - 0.5D) * 16.0D;
            if (entity.isRiding()) {
                entity.dismountRidingEntity();
            }
            EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y, z, 0.0F);
            if (MinecraftForge.EVENT_BUS.post(event)) {
                return;
            }
            if (entity.attemptTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ())) {
                entity.world.playSound(null, oldX, oldY, oldZ, SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT,
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
                entity.playSound(SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, 1.0F, 1.0F);
                return;
            }
        }
    }
}
