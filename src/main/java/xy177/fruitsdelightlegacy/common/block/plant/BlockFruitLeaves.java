package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;

public class BlockFruitLeaves extends BlockBaseFruitLeaves implements IGrowable {
    public enum FruitState implements IStringSerializable {
        LEAVES("leaves"),
        FLOWERS("flowers"),
        FRUITS("fruits");

        private final String name;

        FruitState(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        public static FruitState byMetadata(int meta) {
            return meta >= 0 && meta < values().length ? values()[meta] : LEAVES;
        }
    }

    public static final PropertyEnum<FruitState> TYPE = PropertyEnum.create("type", FruitState.class);
    public static final PropertyBool DECAYABLE = BlockLeaves.DECAYABLE;

    protected final Supplier<Item> sapling;
    protected final Supplier<Item> fruit;

    public BlockFruitLeaves(BlockPlanks.EnumType woodType, Supplier<Item> sapling, Supplier<Item> fruit) {
        super(woodType);
        this.sapling = sapling;
        this.fruit = fruit;
        setDefaultState(blockState.getBaseState()
            .withProperty(TYPE, FruitState.LEAVES)
            .withProperty(DECAYABLE, false));
    }

    public IBlockState generatedState(boolean flowers) {
        return getDefaultState()
            .withProperty(DECAYABLE, true)
            .withProperty(TYPE, flowers ? FruitState.FLOWERS : FruitState.LEAVES);
    }

    @Override
    protected boolean isDecayable(IBlockState state) {
        return state.getValue(DECAYABLE);
    }

    @Override
    protected boolean harvestFruit(World world, BlockPos pos, IBlockState state) {
        if (state.getValue(TYPE) != FruitState.FRUITS) {
            return false;
        }
        if (!world.isRemote) {
            dropFruit(world, pos, state);
        }
        return true;
    }

    protected void dropFruit(World world, BlockPos pos, IBlockState state) {
        spawnAsEntity(world, pos, new ItemStack(fruit.get()));
        world.setBlockState(pos, state.withProperty(TYPE, FruitState.LEAVES), 2);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || decayIfUnsupported(world, pos, state) || !state.getValue(DECAYABLE)) {
            return;
        }
        FruitState type = state.getValue(TYPE);
        if (type == FruitState.FLOWERS) {
            boolean grow = random.nextDouble() < FDLConfig.fruitsGrowChance;
            if (ForgeHooks.onCropsGrowPre(world, pos, state, grow)) {
                IBlockState grown = state.withProperty(TYPE, FruitState.FRUITS);
                world.setBlockState(pos, grown, 2);
                BlockPos next = findNextFlowerTarget(world, pos,
                    candidate -> candidate.getValue(DECAYABLE) && candidate.getValue(TYPE) == FruitState.LEAVES,
                    FDLConfig.flowerDecayChance);
                if (next != null) {
                    IBlockState nextState = world.getBlockState(next);
                    world.setBlockState(next, nextState.withProperty(TYPE, FruitState.FLOWERS), 2);
                }
                ForgeHooks.onCropsGrowPost(world, pos, state, grown);
            }
        } else if (type == FruitState.FRUITS && random.nextDouble() < FDLConfig.fruitsDropChance) {
            dropFruit(world, pos, state);
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return !state.getValue(DECAYABLE) || state.getValue(TYPE) == FruitState.FLOWERS;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos pos, IBlockState state) {
        world.setBlockState(pos, state.cycleProperty(TYPE), 2);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Random random = world instanceof World ? ((World) world).rand : RANDOM;
        if (state.getValue(TYPE) == FruitState.FRUITS) {
            drops.add(new ItemStack(fruit.get(), 1 + random.nextInt(Math.max(1, fortune + 1))));
            return;
        }
        int chance = Math.max(10, 20 - (fortune > 0 ? 2 << fortune : 0));
        if (random.nextInt(chance) == 0) {
            drops.add(new ItemStack(sapling.get()));
        }
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
            .withProperty(TYPE, FruitState.byMetadata(meta & 3))
            .withProperty(DECAYABLE, (meta & 4) == 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(TYPE).ordinal() | (state.getValue(DECAYABLE) ? 0 : 4);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty<?>[] {TYPE, DECAYABLE});
    }
}
