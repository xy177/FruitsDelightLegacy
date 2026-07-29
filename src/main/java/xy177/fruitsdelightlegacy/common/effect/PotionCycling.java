package xy177.fruitsdelightlegacy.common.effect;

import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;

public final class PotionCycling extends FDPotion {
    public PotionCycling(String id, int color) {
        super(id, false, color);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration % (20 << amplifier) == 0;
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (!(entity instanceof EntityPlayer) || entity.world.isRemote) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        if (player.experienceLevel <= 1 || player.xpCooldown > 0) {
            return;
        }
        int experience = Math.round(player.experience * player.xpBarCap());
        player.experienceLevel--;
        experience += player.xpBarCap();
        player.experienceLevel++;
        player.addExperience(-experience);
        player.world.spawnEntity(new EntityXPOrb(player.world, player.posX, player.posY + 0.5D, player.posZ, experience));
    }
}
