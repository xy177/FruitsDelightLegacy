package xy177.fruitsdelightlegacy.mixin;

import java.util.Random;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

@Pseudo
@Mixin(targets = "suike.suikecherry.entity.sniffer.SnifferEntity", remap = false)
public abstract class CherryOnSnifferMixin {
    private static final ResourceLocation DURIAN_SAPLING =
        new ResourceLocation(FruitsDelightLegacy.MODID, "durian_sapling");

    @Shadow(remap = false)
    public abstract Random getRandom();

    @ModifyArg(
        method = "digSuccess",
        at = @At(
            value = "INVOKE",
            target = "Lsuike/suikecherry/entity/sniffer/SnifferEntity;spawnAsEntity(Lnet/minecraft/item/ItemStack;Lsuike/suikecherry/data/AxisPosition;)V",
            remap = false
        ),
        index = 0,
        remap = false
    )
    private ItemStack fruitsDelightLegacy$replaceDiggingDrop(ItemStack original) {
        Item sapling = ForgeRegistries.ITEMS.getValue(DURIAN_SAPLING);
        return sapling != null && getRandom().nextFloat() < 0.05F ? new ItemStack(sapling) : original;
    }
}
