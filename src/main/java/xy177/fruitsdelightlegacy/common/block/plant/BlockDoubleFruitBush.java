package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xy177.fruitsdelightlegacy.common.registry.FDSounds;

public final class BlockDoubleFruitBush extends BlockBush implements IGrowable {
    public enum Half implements IStringSerializable {
        LOWER("lower"),
        UPPER("upper");

        private final String name;

        Half(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 4);
    public static final PropertyEnum<Half> HALF = PropertyEnum.create("half", Half.class);
    public static final int MAX_AGE = 4;
    private static final int DOUBLE_START = 2;

    private static final AxisAlignedBB SMALL = new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D,
        14.0D / 16.0D, 15.0D / 16.0D, 14.0D / 16.0D);
    private static final AxisAlignedBB MID = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    private static final AxisAlignedBB LOWER = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    private static final AxisAlignedBB UPPER = FULL_BLOCK_AABB;

    private final Supplier<Item> fruit;

    public BlockDoubleFruitBush(Supplier<Item> fruit) {
        this.fruit = fruit;
        setTickRandomly(true);
        setHardness(0.2F);
        setSoundType(SoundType.PLANT);
        setDefaultState(blockState.getBaseState().withProperty(AGE, 2).withProperty(HALF, Half.LOWER));
    }

    public IBlockState getPlantedState() {
        return getDefaultState().withProperty(AGE, 0).withProperty(HALF, Half.LOWER);
    }

    public boolean placeMature(World world, BlockPos pos, int flags) {
        if (!canPlaceBlockAt(world, pos)) {
            return false;
        }
        IBlockState mature = getDefaultState().withProperty(AGE, MAX_AGE);
        world.setBlockState(pos, mature.withProperty(HALF, Half.LOWER), flags);
        world.setBlockState(pos.up(), mature.withProperty(HALF, Half.UPPER), flags);
        return true;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && world.isAirBlock(pos.up());
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        if (state.getValue(HALF) == Half.LOWER && state.getValue(AGE) >= DOUBLE_START
            && world.isAirBlock(pos.up())) {
            world.setBlockState(pos.up(), state.withProperty(HALF, Half.UPPER), 2);
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || state.getValue(HALF) != Half.LOWER) {
            return;
        }
        int age = state.getValue(AGE);
        if (age < MAX_AGE && world.getLightFromNeighbors(pos.up()) >= 9
            && ForgeHooks.onCropsGrowPre(world, pos, state, random.nextInt(5) == 0)) {
            setGrowth(world, pos, age + 1, 2);
            ForgeHooks.onCropsGrowPost(world, pos, state, world.getBlockState(pos));
        }
    }

    public void setGrowth(World world, BlockPos lowerPos, int requestedAge, int flags) {
        int age = Math.min(MAX_AGE, requestedAge);
        if (age >= DOUBLE_START) {
            IBlockState above = world.getBlockState(lowerPos.up());
            if (above.getBlock() != this && !above.getBlock().isReplaceable(world, lowerPos.up())) {
                age = DOUBLE_START - 1;
            }
        }
        IBlockState lower = getDefaultState().withProperty(AGE, age).withProperty(HALF, Half.LOWER);
        world.setBlockState(lowerPos, lower, flags);
        if (age >= DOUBLE_START) {
            world.setBlockState(lowerPos.up(), lower.withProperty(HALF, Half.UPPER), flags);
        } else if (world.getBlockState(lowerPos.up()).getBlock() == this) {
            world.setBlockToAir(lowerPos.up());
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (state.getValue(AGE) != MAX_AGE) {
            return false;
        }
        BlockPos lowerPos = state.getValue(HALF) == Half.UPPER ? pos.down() : pos;
        IBlockState lower = world.getBlockState(lowerPos);
        if (lower.getBlock() != this || lower.getValue(AGE) != MAX_AGE) {
            return false;
        }
        if (!world.isRemote) {
            spawnAsEntity(world, lowerPos, new ItemStack(fruit.get(), 1 + world.rand.nextInt(2)));
            world.playSound(null, lowerPos, FDSounds.PICK_BERRIES, SoundCategory.BLOCKS,
                1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
            setGrowth(world, lowerPos, DOUBLE_START, 2);
        }
        return true;
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos fromPos) {
        Half half = state.getValue(HALF);
        if (half == Half.UPPER) {
            IBlockState lower = world.getBlockState(pos.down());
            if (lower.getBlock() != this || lower.getValue(HALF) != Half.LOWER) {
                world.setBlockToAir(pos);
            }
        } else if (!canBlockStay(world, pos, state)
            || state.getValue(AGE) >= DOUBLE_START && world.getBlockState(pos.up()).getBlock() != this) {
            world.destroyBlock(pos, true);
        }
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (state.getValue(HALF) == Half.UPPER) {
            BlockPos lowerPos = pos.down();
            if (world.getBlockState(lowerPos).getBlock() == this) {
                if (player.capabilities.isCreativeMode) {
                    world.setBlockToAir(lowerPos);
                } else {
                    world.destroyBlock(lowerPos, true);
                }
            }
        } else if (world.getBlockState(pos.up()).getBlock() == this) {
            world.setBlockToAir(pos.up());
        }
        super.onBlockHarvested(world, pos, state, player);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        if (state.getValue(HALF) != Half.LOWER) {
            return;
        }
        int age = state.getValue(AGE);
        if (age >= DOUBLE_START) {
            drops.add(new ItemStack(this));
        }
        if (age == MAX_AGE) {
            Random random = world instanceof World ? ((World) world).rand : RANDOM;
            drops.add(new ItemStack(fruit.get(), 1 + random.nextInt(Math.max(1, fortune + 1))));
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return state.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos pos, IBlockState state) {
        BlockPos lowerPos = state.getValue(HALF) == Half.UPPER ? pos.down() : pos;
        IBlockState lower = world.getBlockState(lowerPos);
        if (lower.getBlock() == this) {
            setGrowth(world, lowerPos, lower.getValue(AGE) + 1, 2);
        }
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        int age = state.getValue(AGE);
        if (age == 0) {
            return SMALL;
        }
        if (age == 1) {
            return MID;
        }
        return state.getValue(HALF) == Half.LOWER ? LOWER : UPPER;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
            .withProperty(AGE, Math.min(MAX_AGE, meta & 7))
            .withProperty(HALF, (meta & 8) == 0 ? Half.LOWER : Half.UPPER);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(AGE) | (state.getValue(HALF) == Half.UPPER ? 8 : 0);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty<?>[] {AGE, HALF});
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
