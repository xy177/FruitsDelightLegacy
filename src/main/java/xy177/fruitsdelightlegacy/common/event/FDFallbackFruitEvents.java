package xy177.fruitsdelightlegacy.common.event;

import com.wdcftgg.farmersdelightlegacy.common.item.ItemKnife;

import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID)
public final class FDFallbackFruitEvents {
    private FDFallbackFruitEvents() {
    }

    @SubscribeEvent
    public static void addSweetberryDrop(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote || event.getHarvester() == null
            || !FDItems.usesLocalFruit(FruitType.SWEETBERRY)
            || !ItemKnife.isKnife(event.getHarvester().getHeldItemMainhand())
            || !isGrass(event) || event.getWorld().rand.nextFloat() >= 0.3F) {
            return;
        }
        event.getDrops().add(new ItemStack(FruitType.SWEETBERRY.getFruit()));
    }

    private static boolean isGrass(BlockEvent.HarvestDropsEvent event) {
        if (event.getState().getBlock() == Blocks.TALLGRASS) {
            BlockTallGrass.EnumType type = event.getState().getValue(BlockTallGrass.TYPE);
            return type == BlockTallGrass.EnumType.GRASS || type == BlockTallGrass.EnumType.FERN;
        }
        return event.getState().getBlock() == Blocks.DOUBLE_PLANT
            && event.getState().getValue(BlockDoublePlant.VARIANT) == BlockDoublePlant.EnumPlantType.GRASS;
    }
}
