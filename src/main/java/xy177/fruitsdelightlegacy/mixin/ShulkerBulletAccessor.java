package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityShulkerBullet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityShulkerBullet.class)
public interface ShulkerBulletAccessor {
    @Accessor("owner")
    EntityLivingBase fruitsDelightLegacy$getOwner();
}
