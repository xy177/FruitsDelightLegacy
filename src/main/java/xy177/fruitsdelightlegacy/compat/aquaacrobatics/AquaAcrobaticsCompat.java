package xy177.fruitsdelightlegacy.compat.aquaacrobatics;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

public final class AquaAcrobaticsCompat {
    private static final String MODID = "aquaacrobatics";
    private static final String RESIZEABLE = "com.fuzs.aquaacrobatics.entity.player.IPlayerResizeable";
    private static final String MOVEMENT_CONFIG =
        "com.fuzs.aquaacrobatics.config.ConfigHandler$MovementConfig";
    private static final Map<EntityPlayer, Boolean> FORCED_BY_EFFECT = new WeakHashMap<>();

    private static Class<?> resizeableClass;
    private static Method canForceCrawling;
    private static Method isForcingCrawling;
    private static Method setForcingCrawling;
    private static boolean resolved;
    private static boolean failed;
    private static Field newProjectileBehavior;
    private static boolean projectileConfigFailed;

    private AquaAcrobaticsCompat() {
    }

    public static boolean isLoaded() {
        return Loader.isModLoaded(MODID);
    }

    public static boolean usesNewProjectileBehavior(Entity projectile) {
        if (!isLoaded() || projectileConfigFailed
            || !projectile.getClass().getName().startsWith("net.minecraft.")) {
            return false;
        }
        try {
            if (newProjectileBehavior == null) {
                newProjectileBehavior = Class.forName(MOVEMENT_CONFIG).getField("newProjectileBehavior");
            }
            return newProjectileBehavior.getBoolean(null);
        } catch (ReflectiveOperationException | LinkageError exception) {
            projectileConfigFailed = true;
            FruitsDelightLegacy.getLogger().warn(
                "Unable to read Aqua Acrobatics projectile behavior configuration.", exception);
            return false;
        }
    }

    public static synchronized void updateCrawling(EntityPlayer player, boolean shouldForce) {
        if (!isLoaded() || failed || !resolve()) {
            return;
        }
        try {
            boolean owned = FORCED_BY_EFFECT.containsKey(player);
            boolean canForce = (Boolean) canForceCrawling.invoke(player);
            if (shouldForce) {
                if (!canForce) {
                    return;
                }
                if (!owned && (Boolean) isForcingCrawling.invoke(player)) {
                    return;
                }
                FORCED_BY_EFFECT.put(player, Boolean.TRUE);
                setForcingCrawling.invoke(player, true);
            } else if (owned && canForce) {
                setForcingCrawling.invoke(player, false);
                FORCED_BY_EFFECT.remove(player);
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            fail(exception);
        }
    }

    private static boolean resolve() {
        if (resolved) {
            return resizeableClass != null;
        }
        resolved = true;
        try {
            resizeableClass = Class.forName(RESIZEABLE, false, AquaAcrobaticsCompat.class.getClassLoader());
            canForceCrawling = resizeableClass.getMethod("canForceCrawling");
            isForcingCrawling = resizeableClass.getMethod("isForcingCrawling");
            setForcingCrawling = resizeableClass.getMethod("setForcingCrawling", boolean.class);
            return true;
        } catch (ReflectiveOperationException | LinkageError exception) {
            fail(exception);
            return false;
        }
    }

    private static void fail(Throwable throwable) {
        failed = true;
        FORCED_BY_EFFECT.clear();
        FruitsDelightLegacy.getLogger().warn("Unable to use Aqua Acrobatics forced crawling API.", throwable);
    }
}
