package xy177.fruitsdelightlegacy.common.registry;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.food.FDDrink;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public final class FDFluids {
    public static final Map<FruitType, Fluid> JAMS = new EnumMap<>(FruitType.class);
    public static final Map<FruitType, Fluid> JELLOS = new EnumMap<>(FruitType.class);
    public static final Map<FDDrink, Fluid> JUICES = new EnumMap<>(FDDrink.class);

    private static boolean registered;

    private FDFluids() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ResourceLocation jelly = local("block/jelly");
        ResourceLocation jello = local("block/jello");
        for (FruitType fruit : FruitType.values()) {
            JAMS.put(fruit, register(fruit.getId() + "_jam", jelly, jelly, fruit.color));
            JELLOS.put(fruit, register(fruit.getId() + "_jello", jello, jello, fruit.color));
        }
        ResourceLocation still = new ResourceLocation("minecraft", "blocks/water_still");
        ResourceLocation flow = new ResourceLocation("minecraft", "blocks/water_flow");
        for (FDDrink drink : FDDrink.values()) {
            JUICES.put(drink, register(drink.getId(), still, flow, drink.fruit.color));
        }
    }

    public static Map<FruitType, Fluid> jams() {
        return Collections.unmodifiableMap(JAMS);
    }

    private static Fluid register(String id, ResourceLocation still, ResourceLocation flowing, int color) {
        String globalName = FruitsDelightLegacy.MODID + "_" + id;
        Fluid existing = FluidRegistry.getFluid(globalName);
        if (existing != null) {
            return existing;
        }
        Fluid fluid = new ColoredFluid(globalName, still, flowing, color)
            .setUnlocalizedName(FruitsDelightLegacy.MODID + "." + id);
        FluidRegistry.registerFluid(fluid);
        return fluid;
    }

    private static ResourceLocation local(String path) {
        return new ResourceLocation(FruitsDelightLegacy.MODID, path);
    }

    private static final class ColoredFluid extends Fluid {
        private final int color;

        private ColoredFluid(String name, ResourceLocation still, ResourceLocation flowing, int color) {
            super(name, still, flowing);
            this.color = color;
        }

        @Override
        public int getColor() {
            return color;
        }
    }
}
