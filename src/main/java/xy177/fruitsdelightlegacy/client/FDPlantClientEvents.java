package xy177.fruitsdelightlegacy.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.plant.BlockFruitLeaves;
import xy177.fruitsdelightlegacy.common.block.plant.BlockFruitSapling;
import xy177.fruitsdelightlegacy.common.block.plant.BlockHamimelonStem;
import xy177.fruitsdelightlegacy.common.block.plant.BlockPeachLeaves;
import xy177.fruitsdelightlegacy.common.registry.FDPlants;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID, value = Side.CLIENT)
public final class FDPlantClientEvents {
    private FDPlantClientEvents() {
    }

    @SubscribeEvent
    public static void registerStateMappers(ModelRegistryEvent event) {
        for (Block leaves : FDPlants.TREE_LEAVES.values()) {
            StateMap.Builder builder = new StateMap.Builder().ignore(BlockFruitLeaves.DECAYABLE);
            if (leaves instanceof BlockPeachLeaves) {
                builder.ignore(BlockPeachLeaves.FERTILE);
            }
            ModelLoader.setCustomStateMapper(leaves, builder.build());
        }
        for (Block sapling : FDPlants.TREE_SAPLINGS.values()) {
            ModelLoader.setCustomStateMapper(sapling,
                new StateMap.Builder().ignore(BlockFruitSapling.STAGE).build());
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler((state, world, pos, tintIndex) -> {
            int age = state.getValue(BlockHamimelonStem.AGE);
            return age << 21 | (255 - (age << 3)) << 8 | age << 2;
        }, FDPlants.HAMIMELON_STEM);
        event.getBlockColors().registerBlockColorHandler((state, world, pos, tintIndex) -> 14731036,
            FDPlants.ATTACHED_HAMIMELON_STEM);
    }
}
