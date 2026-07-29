package xy177.fruitsdelightlegacy.common.compat.bonsai;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.init.Blocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Loader;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.plant.BlockDoubleFruitBush;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDItems;
import xy177.fruitsdelightlegacy.common.registry.FDPlants;

public final class BonsaiTreesCompat {
    private static final String TYPE_PREFIX = FruitsDelightLegacy.MODID + ":";
    private static final Map<String, Object> TREE_TYPES = new LinkedHashMap<>();
    private static Object integration;

    private BonsaiTreesCompat() {
    }

    public static void init() {
        if (!Loader.isModLoaded("bonsaitrees") || integration != null) {
            return;
        }
        try {
            Class<?> integrationClass = Class.forName("org.dave.bonsaitrees.api.IBonsaiIntegration");
            Object proxy = Proxy.newProxyInstance(integrationClass.getClassLoader(),
                new Class<?>[] {integrationClass}, new IntegrationHandler());
            Class<?> registryClass = Class.forName("org.dave.bonsaitrees.integration.IntegrationRegistry");
            @SuppressWarnings("unchecked")
            List<Object> integrations = (List<Object>) registryClass.getMethod("getIntegrations").invoke(null);
            integrations.add(proxy);
            integration = proxy;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            FruitsDelightLegacy.getLogger().warn("Failed to initialize Bonsai Trees integration.", exception);
        }
    }

    public static void registerShapes() {
        if (!Loader.isModLoaded("bonsaitrees") || integration == null) {
            return;
        }
        try {
            Class<?> shapeClass = Class.forName("org.dave.bonsaitrees.trees.TreeShape");
            Class<?> registryClass = Class.forName("org.dave.bonsaitrees.trees.TreeShapeRegistry");
            Constructor<?> shapeConstructor = shapeClass.getConstructor(String.class);
            Method setFileName = shapeClass.getMethod("setFileName", String.class);
            Method setBlocks = shapeClass.getMethod("setBlocks", Map.class);
            Field byFilenameField = registryClass.getDeclaredField("treeShapesByFilename");
            Field byTypeField = registryClass.getDeclaredField("treeShapesByType");
            byFilenameField.setAccessible(true);
            byTypeField.setAccessible(true);

            @SuppressWarnings("unchecked")
            Map<String, Object> byFilename = (Map<String, Object>) byFilenameField.get(null);
            @SuppressWarnings("unchecked")
            Map<Object, List<Object>> byType = (Map<Object, List<Object>>) byTypeField.get(null);

            int added = 0;
            for (FDPlants.Tree tree : FDPlants.Tree.values()) {
                added += addShape(shapeConstructor, setFileName, setBlocks, byFilename, byType,
                    tree.getFruitType().getId(), createTreeShape(tree));
            }
            added += addShape(shapeConstructor, setFileName, setBlocks, byFilename, byType,
                "blueberry", singleBlock(FDPlants.BLUEBERRY_BUSH.getMatureState()));
            added += addShape(shapeConstructor, setFileName, setBlocks, byFilename, byType,
                "lemon", lemonShape());
            added += addShape(shapeConstructor, setFileName, setBlocks, byFilename, byType,
                "cranberry", singleBlock(FDPlants.CRANBERRY_BUSH.getMatureState()));
            added += addShape(shapeConstructor, setFileName, setBlocks, byFilename, byType,
                "hamimelon", singleBlock(FDPlants.HAMIMELON.getDefaultState()));
            added += addShape(shapeConstructor, setFileName, setBlocks, byFilename, byType,
                "pineapple", singleBlock(FDPlants.PINEAPPLE.getMatureState()));
            FruitsDelightLegacy.getLogger().info("Registered {} Bonsai Trees display shapes.", added);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            FruitsDelightLegacy.getLogger().warn("Failed to register Bonsai Trees display shapes.", exception);
        }
    }

    private static void registerTrees(Object registry, Object proxy) throws ReflectiveOperationException {
        Class<?> integrationClass = Class.forName("org.dave.bonsaitrees.api.IBonsaiIntegration");
        Class<?> treeTypeInterface = Class.forName("org.dave.bonsaitrees.api.IBonsaiTreeType");
        Class<?> treeTypeClass = Class.forName("org.dave.bonsaitrees.api.TreeTypeSimple");
        Constructor<?> treeTypeConstructor = treeTypeClass.getConstructor(String.class, ItemStack.class);
        Method addDrop = treeTypeClass.getMethod("addDrop", ItemStack.class, float.class);
        Method addCompatibleSoilTag = treeTypeClass.getMethod("addCompatibleSoilTag", String.class);
        Method registerTreeType = registry.getClass().getMethod(
            "registerTreeType", integrationClass, treeTypeInterface);
        Method setMultiplier = Class.forName(
            "org.dave.bonsaitrees.compat.CraftTweaker2.registries.TreeGrowthModificationsRegistry")
            .getMethod("setMultiplier", String.class, float.class);

        TREE_TYPES.clear();
        for (FDPlants.Tree tree : FDPlants.Tree.values()) {
            String id = tree.getFruitType().getId();
            Object type = createType(treeTypeConstructor, id,
                new ItemStack(FDPlants.TREE_SAPLINGS.get(tree.getFruitType())));
            IBlockState log = tree.getLogState();
            addDrop.invoke(type, new ItemStack(log.getBlock(), 1, log.getBlock().getMetaFromState(log)), 1.0F);
            addDrop.invoke(type, new ItemStack(log.getBlock(), 1, log.getBlock().getMetaFromState(log)), 0.5F);
            addDrop.invoke(type, new ItemStack(tree.getFruitItem(), 2), 1.0F);
            addDrop.invoke(type, new ItemStack(tree.getFruitItem()), 0.5F);
            addDrop.invoke(type, new ItemStack(tree.getFruitItem()), 0.5F);
            addDrop.invoke(type, new ItemStack(FDPlants.TREE_SAPLINGS.get(tree.getFruitType())), 0.15F);
            finishType(registry, proxy, registerTreeType, setMultiplier, id, type, 4.0F);
        }

        Object blueberry = createType(treeTypeConstructor, "blueberry",
            new ItemStack(FDItems.FRUITS.get(FruitType.BLUEBERRY)));
        addDrop.invoke(blueberry, new ItemStack(FDItems.FRUITS.get(FruitType.BLUEBERRY)), 1.0F);
        addDrop.invoke(blueberry, new ItemStack(FDItems.FRUITS.get(FruitType.BLUEBERRY)), 0.05F);
        finishType(registry, proxy, registerTreeType, setMultiplier, "blueberry", blueberry, 2.0F);

        Object lemon = createType(treeTypeConstructor, "lemon", new ItemStack(FDItems.LEMON_SEEDS));
        addDrop.invoke(lemon, new ItemStack(FDItems.FRUITS.get(FruitType.LEMON)), 1.0F);
        addDrop.invoke(lemon, new ItemStack(FDItems.FRUITS.get(FruitType.LEMON)), 0.05F);
        finishType(registry, proxy, registerTreeType, setMultiplier, "lemon", lemon, 2.0F);

        Object cranberry = createType(treeTypeConstructor, "cranberry",
            new ItemStack(FDItems.FRUITS.get(FruitType.CRANBERRY)));
        addDrop.invoke(cranberry, new ItemStack(FDItems.FRUITS.get(FruitType.CRANBERRY)), 1.0F);
        addDrop.invoke(cranberry, new ItemStack(FDItems.FRUITS.get(FruitType.CRANBERRY)), 0.05F);
        finishType(registry, proxy, registerTreeType, setMultiplier, "cranberry", cranberry, 2.0F);

        Object hamimelon = createType(treeTypeConstructor, "hamimelon", new ItemStack(FDItems.HAMIMELON_SEEDS));
        addDrop.invoke(hamimelon, new ItemStack(FDItems.FRUITS.get(FruitType.HAMIMELON), 3), 1.0F);
        addDrop.invoke(hamimelon, new ItemStack(FDItems.FRUITS.get(FruitType.HAMIMELON)), 0.5F);
        addDrop.invoke(hamimelon, new ItemStack(FDItems.FRUITS.get(FruitType.HAMIMELON)), 0.5F);
        addDrop.invoke(hamimelon, new ItemStack(FDItems.FRUITS.get(FruitType.HAMIMELON)), 0.5F);
        addCompatibleSoilTag.invoke(hamimelon, "dirt");
        addCompatibleSoilTag.invoke(hamimelon, "grass");
        addCompatibleSoilTag.invoke(hamimelon, "farmland");
        finishType(registry, proxy, registerTreeType, setMultiplier, "hamimelon", hamimelon, 2.0F);

        Object pineapple = createType(treeTypeConstructor, "pineapple", new ItemStack(FDItems.PINEAPPLE_SAPLING));
        addDrop.invoke(pineapple, new ItemStack(FDItems.FRUITS.get(FruitType.PINEAPPLE), 2), 1.0F);
        addDrop.invoke(pineapple, new ItemStack(FDItems.FRUITS.get(FruitType.PINEAPPLE)), 0.5F);
        addDrop.invoke(pineapple, new ItemStack(FDItems.FRUITS.get(FruitType.PINEAPPLE)), 0.5F);
        addDrop.invoke(pineapple, new ItemStack(FDItems.PINEAPPLE), 0.1F);
        finishType(registry, proxy, registerTreeType, setMultiplier, "pineapple", pineapple, 2.0F);
    }

    private static void registerSoils(Object registry, Object proxy) throws ReflectiveOperationException {
        Class<?> integrationClass = Class.forName("org.dave.bonsaitrees.api.IBonsaiIntegration");
        Class<?> soilInterface = Class.forName("org.dave.bonsaitrees.api.IBonsaiSoil");
        ItemStack stack = new ItemStack(Blocks.FARMLAND);
        Object soil = registry.getClass().getMethod("getTypeByStack", ItemStack.class).invoke(registry, stack);
        if (soil == null) {
            Class<?> soilClass = Class.forName("org.dave.bonsaitrees.soils.BonsaiSoil");
            soil = soilClass.getConstructor(String.class, ItemStack.class)
                .newInstance(TYPE_PREFIX + "farmland", stack);
            registry.getClass().getMethod("registerBonsaiSoilIntegration", integrationClass, soilInterface)
                .invoke(registry, proxy, soil);
        }
        @SuppressWarnings("unchecked")
        Set<String> tags = (Set<String>) soilInterface.getMethod("getProvidedTags").invoke(soil);
        tags.add("farmland");
    }

    private static Object createType(Constructor<?> constructor, String id, ItemStack seed)
        throws ReflectiveOperationException {
        return constructor.newInstance(TYPE_PREFIX + id, seed);
    }

    private static void finishType(Object registry, Object proxy, Method registerTreeType, Method setMultiplier,
                                   String id, Object type, float multiplier) throws ReflectiveOperationException {
        String name = TYPE_PREFIX + id;
        registerTreeType.invoke(registry, proxy, type);
        setMultiplier.invoke(null, name, multiplier);
        TREE_TYPES.put(name, type);
    }

    private static int addShape(Constructor<?> constructor, Method setFileName, Method setBlocks,
                                Map<String, Object> byFilename, Map<Object, List<Object>> byType,
                                String id, Map<BlockPos, IBlockState> blocks) throws ReflectiveOperationException {
        String typeName = TYPE_PREFIX + id;
        Object type = TREE_TYPES.get(typeName);
        if (type == null) {
            return 0;
        }
        String filename = FruitsDelightLegacy.MODID + "_" + id + "001";
        Object shape = constructor.newInstance(typeName);
        setFileName.invoke(shape, filename);
        setBlocks.invoke(shape, blocks);

        Object previous = byFilename.put(filename, shape);
        List<Object> shapes = byType.get(type);
        if (shapes == null) {
            shapes = new ArrayList<>();
            byType.put(type, shapes);
        }
        if (previous != null) {
            shapes.remove(previous);
        }
        shapes.add(shape);
        return 1;
    }

    private static Map<BlockPos, IBlockState> createTreeShape(FDPlants.Tree tree) {
        Map<BlockPos, IBlockState> blocks = new LinkedHashMap<>();
        IBlockState leaves = tree.getLeaves().getDefaultState();
        IBlockState log = tree.getLogState();
        switch (tree.getShape()) {
            case TALL:
                addLeafLayer(blocks, leaves, 2, 3, 2, true);
                addLeafLayer(blocks, leaves, 2, 4, 2, true);
                addLeafLayer(blocks, leaves, 2, 5, 1, false);
                addTrunk(blocks, log, 2, 4);
                break;
            case FANCY:
                addLeafLayer(blocks, leaves, 2, 3, 2, true);
                addLeafLayer(blocks, leaves, 2, 4, 2, false);
                addLeafLayer(blocks, leaves, 2, 5, 2, true);
                addLeafLayer(blocks, leaves, 2, 6, 1, false);
                addTrunk(blocks, log, 2, 5);
                break;
            case PEACH:
                addLeafLayer(blocks, leaves, 2, 2, 2, true);
                addLeafLayer(blocks, leaves, 2, 3, 2, true);
                addLeafLayer(blocks, leaves, 2, 4, 1, false);
                addTrunk(blocks, log, 2, 3);
                break;
            case NORMAL:
            default:
                addLeafLayer(blocks, leaves, 1, 2, 1, false);
                addLeafLayer(blocks, leaves, 1, 3, 1, true);
                addLeafLayer(blocks, leaves, 1, 4, 0, false);
                addTrunk(blocks, log, 1, 3);
                break;
        }
        return blocks;
    }

    private static void addLeafLayer(Map<BlockPos, IBlockState> blocks, IBlockState leaves,
                                     int center, int y, int radius, boolean trimCorners) {
        for (int x = center - radius; x <= center + radius; x++) {
            for (int z = center - radius; z <= center + radius; z++) {
                if (trimCorners && radius > 0
                    && Math.abs(x - center) == radius && Math.abs(z - center) == radius) {
                    continue;
                }
                blocks.put(new BlockPos(x, y, z), leaves);
            }
        }
    }

    private static void addTrunk(Map<BlockPos, IBlockState> blocks, IBlockState log,
                                 int center, int top) {
        for (int y = 0; y <= top; y++) {
            blocks.put(new BlockPos(center, y, center), log);
        }
    }

    private static Map<BlockPos, IBlockState> singleBlock(IBlockState state) {
        Map<BlockPos, IBlockState> blocks = new LinkedHashMap<>();
        blocks.put(BlockPos.ORIGIN, state);
        return blocks;
    }

    private static Map<BlockPos, IBlockState> lemonShape() {
        Map<BlockPos, IBlockState> blocks = new LinkedHashMap<>();
        IBlockState lower = FDPlants.LEMON_TREE.getDefaultState()
            .withProperty(BlockDoubleFruitBush.AGE, BlockDoubleFruitBush.MAX_AGE)
            .withProperty(BlockDoubleFruitBush.HALF, BlockDoubleFruitBush.Half.LOWER);
        blocks.put(BlockPos.ORIGIN, lower);
        blocks.put(BlockPos.ORIGIN.up(), lower.withProperty(
            BlockDoubleFruitBush.HALF, BlockDoubleFruitBush.Half.UPPER));
        return blocks;
    }

    private static final class IntegrationHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                if ("toString".equals(name)) {
                    return "Fruits Delight Legacy Bonsai Trees integration";
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                if ("equals".equals(name)) {
                    return proxy == args[0];
                }
            }
            if ("registerTrees".equals(name) && args != null && args.length == 1) {
                try {
                    registerTrees(args[0], proxy);
                } catch (ReflectiveOperationException | RuntimeException exception) {
                    FruitsDelightLegacy.getLogger().warn("Failed to register Bonsai Trees crops.", exception);
                }
            } else if ("registerSoils".equals(name) && args != null && args.length == 1) {
                try {
                    registerSoils(args[0], proxy);
                } catch (ReflectiveOperationException | RuntimeException exception) {
                    FruitsDelightLegacy.getLogger().warn("Failed to register Bonsai Trees soils.", exception);
                }
            }
            return null;
        }
    }
}
