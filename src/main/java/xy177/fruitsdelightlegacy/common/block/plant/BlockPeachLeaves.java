package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.block.BlockPlanks;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;

public final class BlockPeachLeaves extends BlockFruitLeaves {
    public static final PropertyBool FERTILE = PropertyBool.create("fertile");

    public BlockPeachLeaves(BlockPlanks.EnumType woodType, Supplier<Item> sapling, Supplier<Item> fruit) {
        super(woodType, sapling, fruit);
        setDefaultState(getDefaultState().withProperty(FERTILE, true));
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || decayIfUnsupported(world, pos, state) || !state.getValue(DECAYABLE)) {
            return;
        }
        FruitState type = state.getValue(TYPE);
        if (type == FruitState.LEAVES && state.getValue(FERTILE) && isDirectlySupported(world, pos)) {
            boolean grow = random.nextDouble() < FDLConfig.peachGrowChance;
            if (ForgeHooks.onCropsGrowPre(world, pos, state, grow)) {
                for (BlockPos leafPos : scanTreeLeaves(world, pos)) {
                    IBlockState leaf = world.getBlockState(leafPos);
                    world.setBlockState(leafPos, leaf.withProperty(TYPE, FruitState.FLOWERS), 2);
                }
                ForgeHooks.onCropsGrowPost(world, pos, state, world.getBlockState(pos));
            }
            return;
        }
        if (type == FruitState.FLOWERS) {
            boolean grow = random.nextDouble() < FDLConfig.peachGrowChance;
            if (ForgeHooks.onCropsGrowPre(world, pos, state, grow)) {
                for (BlockPos leafPos : scanTreeLeaves(world, pos)) {
                    IBlockState leaf = world.getBlockState(leafPos);
                    if (leaf.getValue(TYPE) == FruitState.FRUITS) {
                        spawnAsEntity(world, leafPos, new net.minecraft.item.ItemStack(fruit.get()));
                    }
                    leaf = leaf.withProperty(TYPE,
                        random.nextDouble() < FDLConfig.peachFruitChance ? FruitState.FRUITS : FruitState.LEAVES);
                    if (distanceToWood(world, leafPos, 7) > 1
                        || leafPos.equals(pos) && random.nextDouble() < FDLConfig.flowerDecayChance) {
                        leaf = leaf.withProperty(FERTILE, false);
                    }
                    world.setBlockState(leafPos, leaf, 2);
                }
                ForgeHooks.onCropsGrowPost(world, pos, state, world.getBlockState(pos));
            }
            return;
        }
        if (type == FruitState.FRUITS && random.nextDouble() < FDLConfig.fruitsDropChance) {
            dropFruit(world, pos, state);
        }
    }

    private boolean isDirectlySupported(World world, BlockPos pos) {
        IBlockState below = world.getBlockState(pos.down());
        return below.getBlock().isWood(world, pos.down());
    }

    private List<BlockPos> scanTreeLeaves(World world, BlockPos pos) {
        List<BlockPos> leaves = new ArrayList<>();
        IBlockState origin = world.getBlockState(pos);
        BlockPos logPos = pos.down();
        if (origin.getBlock() != this || !origin.getValue(DECAYABLE)
            || !world.getBlockState(logPos).getBlock().isWood(world, logPos)) {
            return leaves;
        }

        Queue<BlockPos> queue = new ArrayDeque<>();
        Map<BlockPos, Integer> distances = new HashMap<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(logPos);
        distances.put(logPos, -1);
        visited.add(logPos);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            int currentDistance = distances.get(current);
            for (EnumFacing facing : EnumFacing.values()) {
                BlockPos next = current.offset(facing);
                if (!visited.add(next)) {
                    continue;
                }
                IBlockState nextState = world.getBlockState(next);
                if (nextState.getBlock() != this || !nextState.getValue(DECAYABLE)) {
                    continue;
                }
                int nextDistance = distanceToWood(world, next, 7);
                if (nextDistance < currentDistance) {
                    continue;
                }
                distances.put(next, nextDistance);
                queue.add(next);
                leaves.add(next);
            }
        }
        return leaves;
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return !state.getValue(DECAYABLE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
            .withProperty(TYPE, FruitState.byMetadata(meta & 3))
            .withProperty(DECAYABLE, (meta & 4) == 0)
            .withProperty(FERTILE, (meta & 8) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE).ordinal()
            | (state.getValue(DECAYABLE) ? 0 : 4)
            | (state.getValue(FERTILE) ? 8 : 0);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty<?>[] {TYPE, DECAYABLE, FERTILE});
    }
}
