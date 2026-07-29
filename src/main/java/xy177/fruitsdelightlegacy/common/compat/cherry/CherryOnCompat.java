package xy177.fruitsdelightlegacy.common.compat.cherry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

public final class CherryOnCompat {
    private static final String MODID = "suikecherry";
    private static final String SNIFFER_CLASS = "suike.suikecherry.entity.sniffer.SnifferEntity";
    private static final ResourceLocation DURIAN_FLESH =
        new ResourceLocation(FruitsDelightLegacy.MODID, "durian_flesh");
    private static final Logger LOGGER = LogManager.getLogger(FruitsDelightLegacy.MODID + ".cherry_on");

    private static boolean initialized;

    private final Class<?> snifferClass;
    private final Object sniffingState;
    private final Method getStateData;
    private final Field coolTime;
    private boolean operational = true;

    private CherryOnCompat() throws ReflectiveOperationException {
        snifferClass = Class.forName(SNIFFER_CLASS);
        Class<?> stateClass = Class.forName(SNIFFER_CLASS + "$State");
        sniffingState = stateClass.getField("SNIFFING").get(null);
        getStateData = snifferClass.getMethod("getStateData", stateClass);
        coolTime = Class.forName(SNIFFER_CLASS + "$StateData").getDeclaredField("coolTime");
        coolTime.setAccessible(true);
    }

    public static void init() {
        if (initialized || !Loader.isModLoaded(MODID)) {
            return;
        }
        initialized = true;
        try {
            MinecraftForge.EVENT_BUS.register(new CherryOnCompat());
        } catch (ReflectiveOperationException ex) {
            LOGGER.warn("Cherry On sniffer compatibility is unavailable for this Cherry On version.", ex);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget();
        EntityPlayer player = event.getEntityPlayer();
        ItemStack held = player.getHeldItem(event.getHand());
        if (!operational || !snifferClass.isInstance(target) || held.isEmpty()
            || !DURIAN_FLESH.equals(held.getItem().getRegistryName())) {
            return;
        }

        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
        if (player.world.isRemote) {
            return;
        }

        try {
            Object stateData = getStateData.invoke(target, sniffingState);
            if (coolTime.getInt(stateData) > 0) {
                coolTime.setInt(stateData, 0);
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            operational = false;
            LOGGER.warn("Failed to reset a Cherry On sniffer's sniffing cooldown.", ex);
        }
    }
}
