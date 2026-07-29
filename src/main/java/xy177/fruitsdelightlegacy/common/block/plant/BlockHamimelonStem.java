package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class BlockHamimelonStem extends BlockBush implements IGrowable {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);
    private static final AxisAlignedBB[] SHAPES = new AxisAlignedBB[] {
        shape(2), shape(4), shape(6), shape(8), shape(10), shape(12), shape(14), shape(16)
    };

    private final Supplier<Block> fruit;
    private final Supplier<BlockAttachedHamimelonStem> attachedStem;
    private final Supplier<Item> seeds;

    public BlockHamimelonStem(Supplier<Block> fruit, Supplier<BlockAttachedHamimelonStem> attachedStem,
                              Supplier<Item> seeds) {
        this.fruit = fruit;
        this.attachedStem = attachedStem;
        this.seeds = seeds;
        setTickRandomly(true);
        setHardness(0.0F);
        setSoundType(SoundType.PLANT);
        setDefaultState(blockState.getBaseState().withProperty(AGE, 0));
    }

    private static AxisAlignedBB shape(int height) {
        return new AxisAlignedBB(6.0D / 16.0D, 0.0D, 6.0D / 16.0D,
            10.0D / 16.0D, height / 16.0D, 10.0D / 16.0D);
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() == Blocks.FARMLAND;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        super.updateTick(world, pos, state, random);
        if (world.isRemote || world.getLightFromNeighbors(pos.up()) < 9) {
            return;
        }
        float chance = getGrowthChance(world, pos);
        if (!ForgeHooks.onCropsGrowPre(world, pos, state, random.nextInt((int) (25.0F / chance) + 1) == 0)) {
            return;
        }
        int age = state.getValue(AGE);
        if (age < 7) {
            world.setBlockState(pos, state.withProperty(AGE, age + 1), 2);
        } else if (!hasAdjacentFruit(world, pos)) {
            EnumFacing facing = EnumFacing.Plane.HORIZONTAL.random(random);
            BlockPos fruitPos = pos.offset(facing);
            IBlockState soil = world.getBlockState(fruitPos.down());
            if (world.isAirBlock(fruitPos)
                && (soil.getBlock() == Blocks.DIRT || soil.getBlock() == Blocks.GRASS
                    || soil.getBlock().canSustainPlant(soil, world, fruitPos.down(), EnumFacing.UP, this))) {
                world.setBlockState(fruitPos, fruit.get().getDefaultState(), 3);
                world.setBlockState(pos, attachedStem.get().getDefaultState().withProperty(
                    BlockAttachedHamimelonStem.FACING, facing), 3);
            }
        }
        ForgeHooks.onCropsGrowPost(world, pos, state, world.getBlockState(pos));
    }

    private boolean hasAdjacentFruit(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL) {
            if (world.getBlockState(pos.offset(facing)).getBlock() == fruit.get()) {
                return true;
            }
        }
        return false;
    }

    private float getGrowthChance(World world, BlockPos pos) {
        float result = 1.0F;
        BlockPos soilPos = pos.down();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos candidate = soilPos.add(x, 0, z);
                IBlockState soil = world.getBlockState(candidate);
                float value = 0.0F;
                if (soil.getBlock().canSustainPlant(soil, world, candidate, EnumFacing.UP, this)) {
                    value = soil.getBlock().isFertile(world, candidate) ? 3.0F : 1.0F;
                }
                if (x != 0 || z != 0) {
                    value /= 4.0F;
                }
                result += value;
            }
        }
        boolean eastWest = world.getBlockState(pos.east()).getBlock() == this
            || world.getBlockState(pos.west()).getBlock() == this;
        boolean northSouth = world.getBlockState(pos.north()).getBlock() == this
            || world.getBlockState(pos.south()).getBlock() == this;
        if (eastWest && northSouth
            || world.getBlockState(pos.north().east()).getBlock() == this
            || world.getBlockState(pos.north().west()).getBlock() == this
            || world.getBlockState(pos.south().east()).getBlock() == this
            || world.getBlockState(pos.south().west()).getBlock() == this) {
            result /= 2.0F;
        }
        return result;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Random random = world instanceof World ? ((World) world).rand : RANDOM;
        int age = state.getValue(AGE);
        for (int i = 0; i < 3; i++) {
            if (random.nextInt(15) <= age) {
                drops.add(new ItemStack(seeds.get()));
            }
        }
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(seeds.get());
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return state.getValue(AGE) < 7;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos pos, IBlockState state) {
        int age = Math.min(7, state.getValue(AGE) + MathHelper.getInt(random, 2, 5));
        world.setBlockState(pos, state.withProperty(AGE, age), 2);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPES[state.getValue(AGE)];
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(AGE, meta & 7);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(AGE);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty<?>[] {AGE});
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.CUTOUT;
    }
}
