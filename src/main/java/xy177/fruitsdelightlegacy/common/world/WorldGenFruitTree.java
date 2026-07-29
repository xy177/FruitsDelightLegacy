package xy177.fruitsdelightlegacy.common.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import xy177.fruitsdelightlegacy.common.registry.FDPlants;

public final class WorldGenFruitTree extends WorldGenAbstractTree {
    private final FDPlants.Tree tree;
    private final boolean wild;

    public WorldGenFruitTree(FDPlants.Tree tree, boolean wild, boolean notify) {
        super(notify);
        this.tree = tree;
        this.wild = wild;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos pos) {
        int height = tree.getShape() == FDPlants.TreeShape.FANCY
            ? 6 + random.nextInt(12) + random.nextInt(4)
            : 5 + random.nextInt(3);
        int radius = tree.getShape() == FDPlants.TreeShape.FANCY ? 4 : 3;
        if (pos.getY() < 1 || pos.getY() + height + 2 >= world.getHeight()
            || !hasRoom(world, pos, height, radius)) {
            return false;
        }
        IBlockState soil = world.getBlockState(pos.down());
        if (soil.getBlock() != Blocks.GRASS && soil.getBlock() != Blocks.DIRT
            && soil.getBlock() != Blocks.FARMLAND) {
            return false;
        }
        soil.getBlock().onPlantGrow(soil, world, pos.down(), pos);

        for (int y = 0; y < height; y++) {
            placeLog(world, pos.up(y));
        }
        if (tree.getShape() == FDPlants.TreeShape.FANCY) {
            generateFancyCanopy(world, random, pos, height);
        } else if (tree.getShape() == FDPlants.TreeShape.TALL) {
            generateTallCanopy(world, random, pos, height);
        } else {
            generateNormalCanopy(world, random, pos, height);
        }
        return true;
    }

    private boolean hasRoom(World world, BlockPos pos, int height, int radius) {
        for (int y = 0; y <= height + 1; y++) {
            int layerRadius = y == 0 ? 0 : y >= height - 4 ? radius : 1;
            for (int x = -layerRadius; x <= layerRadius; x++) {
                for (int z = -layerRadius; z <= layerRadius; z++) {
                    BlockPos check = pos.add(x, y, z);
                    if (check.getY() < 0 || check.getY() >= world.getHeight() || !canReplace(world, check)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean canReplace(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        Material material = state.getMaterial();
        return block.isAir(state, world, pos)
            || block.isLeaves(state, world, pos)
            || material == Material.PLANTS
            || material == Material.VINE
            || block.canBeReplacedByLeaves(state, world, pos);
    }

    private void generateNormalCanopy(World world, Random random, BlockPos base, int height) {
        int top = base.getY() + height;
        for (int y = top - 3; y <= top; y++) {
            int offset = y - top;
            int radius = 1 - offset / 2;
            placeLeafLayer(world, random, new BlockPos(base.getX(), y, base.getZ()), radius, offset == 0);
        }
    }

    private void generateTallCanopy(World world, Random random, BlockPos base, int height) {
        int top = base.getY() + height;
        for (int y = top - 4; y <= top; y++) {
            int offset = top - y;
            int radius = offset >= 2 ? 2 : 1;
            placeLeafLayer(world, random, new BlockPos(base.getX(), y, base.getZ()), radius, y == top);
        }
    }

    private void generateFancyCanopy(World world, Random random, BlockPos base, int height) {
        int top = base.getY() + height;
        for (int y = top - 4; y <= top + 1; y++) {
            int offset = Math.abs(top - 1 - y);
            int radius = offset <= 1 ? 3 : offset <= 3 ? 2 : 1;
            placeCircularLeafLayer(world, random, new BlockPos(base.getX(), y, base.getZ()), radius);
        }
        int branches = 2 + random.nextInt(3);
        for (int i = 0; i < branches; i++) {
            EnumFacing facing = EnumFacing.Plane.HORIZONTAL.random(random);
            int branchY = top - 3 - random.nextInt(Math.min(4, height - 3));
            int length = 2 + random.nextInt(2);
            BlockPos branch = new BlockPos(base.getX(), branchY, base.getZ());
            for (int step = 1; step <= length; step++) {
                branch = branch.offset(facing);
                if (step == length && random.nextBoolean()) {
                    branch = branch.up();
                }
                placeLog(world, branch);
            }
            for (int y = -1; y <= 1; y++) {
                placeLeafLayer(world, random, branch.up(y), y == 1 ? 1 : 2, y == 1);
            }
        }
    }

    private void placeCircularLeafLayer(World world, Random random, BlockPos center, int radius) {
        int radiusSquared = radius * radius;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radiusSquared) {
                    continue;
                }
                BlockPos leafPos = center.add(x, 0, z);
                if (canReplace(world, leafPos)) {
                    setBlockAndNotifyAdequately(world, leafPos, tree.getGeneratedLeaves(wild, random));
                }
            }
        }
    }

    private void placeLeafLayer(World world, Random random, BlockPos center, int radius, boolean trimCorners) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (trimCorners && Math.abs(x) == radius && Math.abs(z) == radius && random.nextBoolean()) {
                    continue;
                }
                BlockPos leafPos = center.add(x, 0, z);
                if (canReplace(world, leafPos)) {
                    setBlockAndNotifyAdequately(world, leafPos, tree.getGeneratedLeaves(wild, random));
                }
            }
        }
    }

    private void placeLog(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock().isAir(state, world, pos) || state.getBlock().isLeaves(state, world, pos)
            || state.getMaterial() == Material.PLANTS || state.getMaterial() == Material.VINE) {
            setBlockAndNotifyAdequately(world, pos, tree.getLogState());
        }
    }
}
