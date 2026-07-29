package xy177.fruitsdelightlegacy.common.event;

import java.util.Map;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.plant.BlockPottedFruitSapling;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDPlants;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID)
public final class FDPlantEvents {
    private FDPlantEvents() {
    }

    @SubscribeEvent
    public static void onFlowerPotInteraction(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        if (world.getBlockState(pos).getBlock() != Blocks.FLOWER_POT) {
            return;
        }
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityFlowerPot)
            || !((TileEntityFlowerPot) tile).getFlowerItemStack().isEmpty()) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (held.isEmpty()) {
            return;
        }
        BlockPottedFruitSapling potted = findPottedBlock(held.getItem());
        if (potted == null) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
        if (!world.isRemote) {
            world.setBlockState(pos, potted.getDefaultState(), 3);
            if (!player.capabilities.isCreativeMode) {
                held.shrink(1);
            }
        }
    }

    private static BlockPottedFruitSapling findPottedBlock(Item held) {
        for (Map.Entry<FruitType, BlockPottedFruitSapling> entry : FDPlants.POTTED_SAPLINGS.entrySet()) {
            if (held == Item.getItemFromBlock(FDPlants.TREE_SAPLINGS.get(entry.getKey()))) {
                return entry.getValue();
            }
        }
        return null;
    }
}
