package xy177.fruitsdelightlegacy.compat.inspirations;

import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

/** Optional reflection-only bridge for Inspirations' enhanced water cauldrons. */
public final class InspirationsCompat {
    private static final Logger LOGGER = LogManager.getLogger(
        FruitsDelightLegacy.MODID + ".inspirations");
    private static final String ENHANCED_CAULDRON =
        "knightminer.inspirations.recipes.block.BlockEnhancedCauldron";
    private static final String CAULDRON_TILE =
        "knightminer.inspirations.recipes.tileentity.TileCauldron";
    private static final String REGISTRY =
        "knightminer.inspirations.library.InspirationsRegistry";

    private static boolean unavailableLogged;

    private InspirationsCompat() {
    }

    public static boolean isFullPlainWaterCauldron(World world, BlockPos pos, IBlockState state) {
        if (world == null || !Loader.isModLoaded("inspirations")) {
            return false;
        }
        try {
            Class<?> blockClass = Class.forName(ENHANCED_CAULDRON, false,
                InspirationsCompat.class.getClassLoader());
            if (!blockClass.isInstance(state.getBlock())) {
                return false;
            }
            TileEntity tile = world.getTileEntity(pos);
            Class<?> tileClass = Class.forName(CAULDRON_TILE, false,
                InspirationsCompat.class.getClassLoader());
            if (!tileClass.isInstance(tile)) {
                return false;
            }
            Method isWater = tileClass.getMethod("isWater");
            if (!Boolean.TRUE.equals(isWater.invoke(tile))) {
                return false;
            }
            Method getLevel = blockClass.getMethod("getCauldronLevel", IBlockState.class);
            Method getMax = Class.forName(REGISTRY, false,
                InspirationsCompat.class.getClassLoader()).getMethod("getCauldronMax");
            return ((Number) getLevel.invoke(null, state)).intValue()
                == ((Number) getMax.invoke(null)).intValue();
        } catch (Throwable throwable) {
            logUnavailable(throwable);
            return false;
        }
    }

    private static void logUnavailable(Throwable throwable) {
        if (!unavailableLogged) {
            unavailableLogged = true;
            LOGGER.warn("Inspirations cauldron compatibility is unavailable for this version.",
                throwable);
        }
    }
}
