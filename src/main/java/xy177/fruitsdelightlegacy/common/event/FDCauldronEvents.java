package xy177.fruitsdelightlegacy.common.event;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.BlockFDCauldron;
import xy177.fruitsdelightlegacy.common.compat.CauldronDispenseBehavior;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDBlocks;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID)
public final class FDCauldronEvents {
    private FDCauldronEvents() {
    }

    public static void initDispenserBehaviors() {
        CauldronDispenseBehavior behavior = new CauldronDispenseBehavior();
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(
            FDItems.FOODS.get(FDFood.LEMON_SLICE), behavior);
        for (FruitType fruit : FruitType.values()) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(FDItems.JELLIES.get(fruit), behavior);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickCauldron(PlayerInteractEvent.RightClickBlock event) {
        IBlockState state = event.getWorld().getBlockState(event.getPos());
        ItemStack held = event.getItemStack();
        IBlockState next = getWaterCauldronResult(state, held);
        if (next == null) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        if (!event.getWorld().isRemote) {
            event.getWorld().setBlockState(event.getPos(), next, 3);
            ItemStack remainder = held.getItem().hasContainerItem(held)
                ? held.getItem().getContainerItem(held) : ItemStack.EMPTY;
            if (!player.capabilities.isCreativeMode) {
                held.shrink(1);
            }
            if (!remainder.isEmpty() && !player.inventory.addItemStackToInventory(remainder)) {
                player.dropItem(remainder, false);
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }

    public static boolean tryDispenseIntoCauldron(World world, BlockPos pos, ItemStack stack) {
        IBlockState state = world.getBlockState(pos);
        IBlockState next = getWaterCauldronResult(state, stack);
        if (state.getBlock() instanceof BlockFDCauldron) {
            return ((BlockFDCauldron) state.getBlock()).tryDispense(world, pos, state, stack);
        }
        if (next == null) {
            return false;
        }
        world.setBlockState(pos, next, 3);
        ItemStack remainder = container(stack);
        stack.shrink(1);
        Block.spawnAsEntity(world, pos, remainder);
        return true;
    }

    @Nullable
    private static IBlockState getWaterCauldronResult(IBlockState state, ItemStack held) {
        if (!FDLConfig.enableCauldronRecipes || held.isEmpty() || state.getBlock() != Blocks.CAULDRON
            || state.getValue(BlockCauldron.LEVEL) != 3) {
            return null;
        }
        if (held.getItem() == FDItems.FOODS.get(FDFood.LEMON_SLICE)) {
            return FDBlocks.LEMONADE_CAULDRON.getDefaultState();
        }
        for (FruitType fruit : FruitType.values()) {
            if (held.getItem() == FDItems.JELLIES.get(fruit)) {
                return FDBlocks.FRUIT_CAULDRONS.get(fruit).getDefaultState()
                    .withProperty(BlockFDCauldron.LEVEL, 4);
            }
        }
        return null;
    }

    private static ItemStack container(ItemStack stack) {
        return stack.getItem().hasContainerItem(stack)
            ? stack.getItem().getContainerItem(stack) : ItemStack.EMPTY;
    }
}
