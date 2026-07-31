package xy177.fruitsdelightlegacy.compat.aquaacrobatics;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

public final class AquaAcrobaticsCompat {
    private static final String MODID = "aquaacrobatics";
    private static final String RESIZEABLE = "com.fuzs.aquaacrobatics.entity.player.IPlayerResizeable";
    private static final String POSE = "com.fuzs.aquaacrobatics.entity.Pose";
    private static final String MOVEMENT_CONFIG =
        "com.fuzs.aquaacrobatics.config.ConfigHandler$MovementConfig";

    private static Class<?> resizeableClass;
    private static Method isActuallySneaking;
    private static Method setPose;
    private static Method getSize;
    private static Method recalculateSize;
    private static Object swimmingPose;
    private static Field sizeWidth;
    private static Field sizeHeight;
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

    public static synchronized boolean isActuallySneaking(EntityPlayer player) {
        if (!isLoaded() || failed || !resolve()) {
            return player.isSneaking();
        }
        try {
            return (Boolean) isActuallySneaking.invoke(player);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            fail(exception);
            return player.isSneaking();
        }
    }

    public static synchronized boolean forceCrawlingPose(EntityPlayer player) {
        if (!isLoaded() || failed || !resolve()) {
            return false;
        }
        try {
            setPose.invoke(player, swimmingPose);
            Object targetSize = getSize.invoke(player, swimmingPose);
            float targetWidth = sizeWidth.getFloat(targetSize);
            float targetHeight = sizeHeight.getFloat(targetSize);
            if (!hasSize(player, targetWidth, targetHeight)) {
                recalculateSize.invoke(player);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            fail(exception);
            return false;
        }
    }

    private static boolean resolve() {
        if (resolved) {
            return resizeableClass != null;
        }
        resolved = true;
        try {
            resizeableClass = Class.forName(RESIZEABLE, false, AquaAcrobaticsCompat.class.getClassLoader());
            Class<?> poseClass = Class.forName(POSE, false, AquaAcrobaticsCompat.class.getClassLoader());
            isActuallySneaking = resizeableClass.getMethod("isActuallySneaking");
            setPose = resizeableClass.getMethod("setPose", poseClass);
            getSize = resizeableClass.getMethod("getSize", poseClass);
            recalculateSize = resizeableClass.getMethod("recalculateSize");
            swimmingPose = poseClass.getField("SWIMMING").get(null);
            Class<?> sizeClass = getSize.getReturnType();
            sizeWidth = sizeClass.getField("width");
            sizeHeight = sizeClass.getField("height");
            return true;
        } catch (ReflectiveOperationException | LinkageError exception) {
            fail(exception);
            return false;
        }
    }

    private static void fail(Throwable throwable) {
        failed = true;
        FruitsDelightLegacy.getLogger().warn("Unable to use Aqua Acrobatics crawling API.", throwable);
    }

    private static boolean hasSize(EntityPlayer player, float targetWidth, float targetHeight) {
        AxisAlignedBB box = player.getEntityBoundingBox();
        return close(player.width, targetWidth)
            && close(player.height, targetHeight)
            && close(box.maxX - box.minX, targetWidth)
            && close(box.maxY - box.minY, targetHeight);
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 0.025D;
    }
}
