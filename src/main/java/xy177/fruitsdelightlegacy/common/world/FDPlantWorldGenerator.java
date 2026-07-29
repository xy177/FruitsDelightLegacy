package xy177.fruitsdelightlegacy.common.world;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import xy177.fruitsdelightlegacy.common.registry.FDPlants;

public final class FDPlantWorldGenerator implements IWorldGenerator {
    public enum Plant {
        PEAR,
        HAWBERRY,
        LYCHEE,
        MANGO,
        PERSIMMON,
        PEACH,
        ORANGE,
        APPLE,
        MANGOSTEEN,
        BAYBERRY,
        KIWI,
        FIG,
        DURIAN,
        BLUEBERRY,
        LEMON,
        CRANBERRY,
        HAMIMELON,
        PINEAPPLE
    }

    private static final Map<Plant, List<Predicate<Biome>>> EXTRA_BIOME_MATCHERS = new EnumMap<>(Plant.class);

    public static void registerBiomeMatcher(Plant plant, Predicate<Biome> matcher) {
        EXTRA_BIOME_MATCHERS.computeIfAbsent(plant, key -> new ArrayList<>()).add(matcher);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return;
        }
        int originX = chunkX * 16;
        int originZ = chunkZ * 16;
        for (FDPlants.Tree tree : FDPlants.Tree.values()) {
            Plant plant = Plant.valueOf(tree.name());
            BlockPos sample = surface(world, originX + random.nextInt(16) + 8, originZ + random.nextInt(16) + 8);
            if (matches(plant, world.getBiome(sample)) && random.nextInt(tree.getSpawnRarity()) == 0) {
                new WorldGenFruitTree(tree, true, false).generate(world, random, sample);
            }
        }

        generateBushPatch(world, random, originX, originZ, Plant.BLUEBERRY, FDPlants.BLUEBERRY_BUSH, 32);
        generateBushPatch(world, random, originX, originZ, Plant.LEMON, FDPlants.LEMON_TREE, 32);
        generateBushPatch(world, random, originX, originZ, Plant.CRANBERRY, FDPlants.CRANBERRY_BUSH, 32);
        generateSandPatch(world, random, originX, originZ, Plant.HAMIMELON, FDPlants.HAMIMELON, 64, 24);
        generateSandPatch(world, random, originX, originZ, Plant.PINEAPPLE, FDPlants.WILD_PINEAPPLE, 32, 24);
    }

    private void generateBushPatch(World world, Random random, int originX, int originZ,
                                   Plant plant, Block block, int rarity) {
        BlockPos center = surface(world, originX + random.nextInt(16) + 8, originZ + random.nextInt(16) + 8);
        if (random.nextInt(rarity) != 0 || !matches(plant, world.getBiome(center))) {
            return;
        }
        for (int i = 0; i < 20; i++) {
            BlockPos pos = spread(random, center, 7, 3);
            if (world.getBlockState(pos.down()).getBlock() != Blocks.GRASS || !world.isAirBlock(pos)) {
                continue;
            }
            if (block == FDPlants.BLUEBERRY_BUSH) {
                world.setBlockState(pos, FDPlants.BLUEBERRY_BUSH.getMatureState(), 2);
            } else if (block == FDPlants.CRANBERRY_BUSH) {
                world.setBlockState(pos, FDPlants.CRANBERRY_BUSH.getMatureState(), 2);
            } else {
                FDPlants.LEMON_TREE.placeMature(world, pos, 2);
            }
        }
    }

    private void generateSandPatch(World world, Random random, int originX, int originZ,
                                   Plant plant, Block block, int rarity, int attempts) {
        BlockPos center = surface(world, originX + random.nextInt(16) + 8, originZ + random.nextInt(16) + 8);
        if (random.nextInt(rarity) != 0 || !matches(plant, world.getBiome(center))) {
            return;
        }
        for (int i = 0; i < attempts; i++) {
            BlockPos pos = spread(random, center, 5, 3);
            IBlockState ground = world.getBlockState(pos.down());
            if (ground.getBlock() == Blocks.SAND
                && ground.getValue(BlockSand.VARIANT) == BlockSand.EnumType.SAND
                && world.isAirBlock(pos)) {
                world.setBlockState(pos, block.getDefaultState(), 2);
            }
        }
    }

    private static BlockPos spread(Random random, BlockPos center, int horizontal, int vertical) {
        return center.add(
            random.nextInt(horizontal + 1) - random.nextInt(horizontal + 1),
            random.nextInt(vertical + 1) - random.nextInt(vertical + 1),
            random.nextInt(horizontal + 1) - random.nextInt(horizontal + 1));
    }

    private static BlockPos surface(World world, int x, int z) {
        return world.getHeight(new BlockPos(x, 0, z));
    }

    public static boolean matches(Plant plant, Biome biome) {
        ResourceLocation registryName = biome.getRegistryName();
        String id = registryName == null ? "" : registryName.toString();
        if (matchesVanilla(plant, id)) {
            return true;
        }
        List<Predicate<Biome>> matchers = EXTRA_BIOME_MATCHERS.get(plant);
        if (matchers != null) {
            for (Predicate<Biome> matcher : matchers) {
                if (matcher.test(biome)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesVanilla(Plant plant, String biome) {
        switch (plant) {
            case ORANGE:
            case APPLE:
            case KIWI:
            case FIG:
                return isAny(biome, "minecraft:forest");
            case LYCHEE:
            case MANGO:
                return isAny(biome, "minecraft:jungle");
            case BAYBERRY:
                return isAny(biome, "minecraft:swampland");
            case MANGOSTEEN:
            case DURIAN:
                return isAny(biome, "minecraft:swampland", "minecraft:jungle");
            case HAWBERRY:
                return isAny(biome, "minecraft:taiga");
            case PERSIMMON:
                return isAny(biome, "minecraft:taiga_cold", "minecraft:ice_flats");
            case PEAR:
                return isAny(biome, "minecraft:birch_forest");
            case PEACH:
                return isAny(biome, "minecraft:jungle");
            case LEMON:
                return isAny(biome, "minecraft:plains");
            case CRANBERRY:
                return isAny(biome, "minecraft:swampland", "minecraft:jungle", "minecraft:roofed_forest");
            case BLUEBERRY:
                return isAny(biome, "minecraft:taiga", "minecraft:taiga_cold", "minecraft:ice_flats",
                    "minecraft:swampland", "minecraft:extreme_hills", "minecraft:extreme_hills_with_trees");
            case HAMIMELON:
                return isAny(biome, "minecraft:desert");
            case PINEAPPLE:
                return isAny(biome, "minecraft:beaches");
            default:
                return false;
        }
    }

    private static boolean isAny(String value, String... expected) {
        for (String candidate : expected) {
            if (candidate.equals(value)) {
                return true;
            }
        }
        return false;
    }
}
