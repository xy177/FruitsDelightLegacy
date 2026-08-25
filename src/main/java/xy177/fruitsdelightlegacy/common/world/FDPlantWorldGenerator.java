package xy177.fruitsdelightlegacy.common.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;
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
            if (matches(plant, world.getBiome(sample))
                && random.nextInt(FDLConfig.getTreeSpawnRarity(tree)) == 0) {
                new WorldGenFruitTree(tree, true, false).generate(world, random, sample);
            }
        }

        generateBushPatch(world, random, originX, originZ, Plant.BLUEBERRY, FDPlants.BLUEBERRY_BUSH,
            FDLConfig.blueberryBushSpawnRarity);
        generateBushPatch(world, random, originX, originZ, Plant.LEMON, FDPlants.LEMON_TREE,
            FDLConfig.lemonTreeSpawnRarity);
        generateBushPatch(world, random, originX, originZ, Plant.CRANBERRY, FDPlants.CRANBERRY_BUSH,
            FDLConfig.cranberryBushSpawnRarity);
        generateSandPatch(world, random, originX, originZ, Plant.HAMIMELON, FDPlants.HAMIMELON,
            FDLConfig.hamimelonSpawnRarity, 24);
        generateSandPatch(world, random, originX, originZ, Plant.PINEAPPLE, FDPlants.WILD_PINEAPPLE,
            FDLConfig.pineappleSpawnRarity, 24);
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
        if (biome.getRegistryName() == null) {
            return false;
        }
        return FDLConfig.isBiomeAllowed(plant.name(), biome.getRegistryName().toString());
    }
}
