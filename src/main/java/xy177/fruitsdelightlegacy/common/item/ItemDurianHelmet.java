package xy177.fruitsdelightlegacy.common.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

public final class ItemDurianHelmet extends Item {
    @Override
    public EntityEquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EntityEquipmentSlot.HEAD;
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (!world.isRemote) {
            player.addPotionEffect(new PotionEffect(FDEffects.ALIENATING, 40, 0, true, true));
        }
    }
}
