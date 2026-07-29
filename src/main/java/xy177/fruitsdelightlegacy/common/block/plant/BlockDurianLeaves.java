package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;

public final class BlockDurianLeaves extends BlockBaseFruitLeaves {
    public enum Phase implements IStringSerializable {
        LEAVES("leaves", true, false),
        BUDDING("budding", true, false),
        HANGING_FLOWERS("hanging_flowers", false, false),
        HANGING_SMALL("hanging_small", false, false),
        HANGING_FRUITS("hanging_fruits", false, true),
        LEAF_FLOWERS("leaf_flowers", true, false),
        LEAF_SMALL("leaf_small", true, false),
        LEAF_FRUITS("leaf_fruits", true, true);

        private final String name;
        private final boolean leaves;
        private final boolean ripe;

        Phase(String name, boolean leaves, boolean ripe) {
            this.name = name;
            this.leaves = leaves;
            this.ripe = ripe;
        }

        @Override
        public String getName() {
            return name;
        }

        public boolean hasLeaves() {
            return leaves;
        }

        public boolean isRipe() {
            return ripe;
        }

        public static Phase byMetadata(int meta) {
            return meta >= 0 && meta < values().length ? values()[meta] : LEAVES;
        }
    }

    public static final PropertyEnum<Phase> PHASE = PropertyEnum.create("phase", Phase.class);
    public static final PropertyBool DECAYABLE = BlockLeaves.DECAYABLE;
    private static final AxisAlignedBB HANGING_SHAPE = new AxisAlignedBB(3.0D / 16.0D, 3.0D / 16.0D,
        3.0D / 16.0D, 13.0D / 16.0D, 1.0D, 13.0D / 16.0D);

    private final Supplier<BlockDurian> durian;

    public BlockDurianLeaves(BlockPlanks.EnumType woodType, Supplier<BlockDurian> durian) {
        super(woodType);
        this.durian = durian;
        setDefaultState(blockState.getBaseState().withProperty(PHASE, Phase.LEAVES).withProperty(DECAYABLE, false));
    }

    public IBlockState generatedState(boolean flowers) {
        return getDefaultState().withProperty(DECAYABLE, true)
            .withProperty(PHASE, flowers ? Phase.BUDDING : Phase.LEAVES);
    }

    @Override
    protected boolean isDecayable(IBlockState state) {
        return state.getValue(DECAYABLE);
    }

    @Override
    protected boolean harvestFruit(World world, BlockPos pos, IBlockState state) {
        if (!state.getValue(PHASE).isRipe()) {
            return false;
        }
        if (!world.isRemote) {
            dropFruit(world, pos, state);
        }
        return true;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || decayIfUnsupported(world, pos, state) || !state.getValue(DECAYABLE)) {
            return;
        }
        Phase phase = state.getValue(PHASE);
        if (phase == Phase.HANGING_FLOWERS || phase == Phase.LEAF_FLOWERS) {
            growFruitStage(world, pos, state, random,
                phase == Phase.HANGING_FLOWERS ? Phase.HANGING_SMALL : Phase.LEAF_SMALL);
            return;
        }
        if (phase == Phase.HANGING_SMALL || phase == Phase.LEAF_SMALL) {
            boolean grow = random.nextDouble() < FDLConfig.fruitsGrowChance;
            if (ForgeHooks.onCropsGrowPre(world, pos, state, grow)) {
                if (FDLConfig.fruitsDropChance < FDLConfig.fruitsGrowChance) {
                    IBlockState grown = state.withProperty(PHASE,
                        phase == Phase.HANGING_SMALL ? Phase.HANGING_FRUITS : Phase.LEAF_FRUITS);
                    world.setBlockState(pos, grown, 2);
                    ForgeHooks.onCropsGrowPost(world, pos, state, grown);
                } else {
                    dropFruit(world, pos, state);
                    ForgeHooks.onCropsGrowPost(world, pos, state, world.getBlockState(pos));
                }
            }
            return;
        }
        if (phase.isRipe()) {
            if (random.nextDouble() < FDLConfig.fruitsDropChance) {
                dropFruit(world, pos, state);
            }
            return;
        }
        if (phase == Phase.BUDDING) {
            boolean grow = random.nextDouble() < FDLConfig.fruitsGrowChance;
            if (ForgeHooks.onCropsGrowPre(world, pos, state, grow) && createFlower(world, pos)) {
                IBlockState leaves = state.withProperty(PHASE, Phase.LEAVES);
                world.setBlockState(pos, leaves, 2);
                BlockPos next = findNextFlowerTarget(world, pos,
                    candidate -> candidate.getValue(DECAYABLE) && candidate.getValue(PHASE) == Phase.LEAVES,
                    FDLConfig.flowerDecayChance);
                if (next != null) {
                    IBlockState nextState = world.getBlockState(next);
                    world.setBlockState(next, nextState.withProperty(PHASE, Phase.BUDDING), 2);
                }
                ForgeHooks.onCropsGrowPost(world, pos, state, leaves);
            }
        }
    }

    private void growFruitStage(World world, BlockPos pos, IBlockState state, Random random, Phase next) {
        boolean grow = random.nextDouble() < FDLConfig.fruitsGrowChance;
        if (ForgeHooks.onCropsGrowPre(world, pos, state, grow)) {
            IBlockState grown = state.withProperty(PHASE, next);
            world.setBlockState(pos, grown, 2);
            ForgeHooks.onCropsGrowPost(world, pos, state, grown);
        }
    }

    private boolean createFlower(World world, BlockPos pos) {
        BlockPos belowPos = pos.down();
        IBlockState below = world.getBlockState(belowPos);
        if (world.isAirBlock(belowPos)) {
            world.setBlockState(belowPos, getDefaultState()
                .withProperty(DECAYABLE, true)
                .withProperty(PHASE, Phase.HANGING_FLOWERS), 2);
            return true;
        }
        if (below.getBlock() == this) {
            Phase phase = below.getValue(PHASE);
            if (phase == Phase.LEAVES || phase == Phase.BUDDING) {
                world.setBlockState(belowPos, below.withProperty(PHASE, Phase.LEAF_FLOWERS), 2);
                return true;
            }
        }
        return false;
    }

    private void dropFruit(World world, BlockPos pos, IBlockState state) {
        BlockPos cursor = pos;
        IBlockState cursorState = state;
        while (!cursorState.getBlock().isReplaceable(world, cursor)) {
            if (!(cursorState.getBlock() instanceof BlockBaseFruitLeaves)) {
                return;
            }
            cursor = cursor.down();
            cursorState = world.getBlockState(cursor);
        }
        durian.get().spawnFalling(world, pos);
        if (state.getValue(PHASE) == Phase.HANGING_FRUITS) {
            world.setBlockToAir(pos);
        } else {
            world.setBlockState(pos, state.withProperty(PHASE, Phase.LEAVES), 2);
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos fromPos) {
        if (!state.getValue(PHASE).hasLeaves() && world.getBlockState(pos.up()).getBlock() != this) {
            world.setBlockToAir(pos);
            return;
        }
        super.neighborChanged(state, world, pos, block, fromPos);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        if (state.getValue(PHASE).isRipe()) {
            drops.add(new ItemStack(durian.get()));
        }
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) {
        return world.getBlockState(pos).getValue(PHASE).hasLeaves();
    }

    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        List<ItemStack> drops = new ArrayList<>();
        if (world.getBlockState(pos).getValue(PHASE).hasLeaves()) {
            drops.add(new ItemStack(this));
        }
        return drops;
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return state.getValue(PHASE).hasLeaves();
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return state.getValue(PHASE).hasLeaves() ? FULL_BLOCK_AABB : HANGING_SHAPE;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
            .withProperty(PHASE, Phase.byMetadata(meta & 7))
            .withProperty(DECAYABLE, (meta & 8) == 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(PHASE).ordinal() | (state.getValue(DECAYABLE) ? 0 : 8);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty<?>[] {PHASE, DECAYABLE});
    }
}
