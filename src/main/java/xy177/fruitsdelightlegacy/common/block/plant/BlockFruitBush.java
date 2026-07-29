package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xy177.fruitsdelightlegacy.common.registry.FDSounds;

public final class BlockFruitBush extends BlockAgeFourPlant {
    public enum Shape {
        BLOCK,
        CROSS
    }

    private static final AxisAlignedBB BLOCK_SMALL = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D,
        12.0D / 16.0D, 10.0D / 16.0D, 12.0D / 16.0D);
    private static final AxisAlignedBB BLOCK_GROWN = new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D,
        14.0D / 16.0D, 14.0D / 16.0D, 14.0D / 16.0D);
    private static final AxisAlignedBB CROSS_SMALL = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D,
        13.0D / 16.0D, 8.0D / 16.0D, 13.0D / 16.0D);
    private static final AxisAlignedBB CROSS_GROWN = new AxisAlignedBB(1.0D / 16.0D, 0.0D, 1.0D / 16.0D,
        15.0D / 16.0D, 1.0D, 15.0D / 16.0D);

    private final Supplier<Item> fruit;
    private final Shape shape;

    public BlockFruitBush(Supplier<Item> fruit, Shape shape) {
        this.fruit = fruit;
        this.shape = shape;
        setHardness(0.2F);
        setSoundType(SoundType.PLANT);
        setDefaultState(getDefaultState().withProperty(AGE, 2));
    }

    public IBlockState getPlantedState() {
        return getDefaultState().withProperty(AGE, 0);
    }

    public IBlockState getMatureState() {
        return getDefaultState().withProperty(AGE, MAX_AGE);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (state.getValue(AGE) < MAX_AGE) {
            return false;
        }
        if (!world.isRemote) {
            spawnAsEntity(world, pos, new ItemStack(fruit.get(), 1 + world.rand.nextInt(2)));
            world.playSound(null, pos, FDSounds.PICK_BERRIES, SoundCategory.BLOCKS,
                1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
            world.setBlockState(pos, state.withProperty(AGE, 2), 2);
        }
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        int age = state.getValue(AGE);
        if (shape == Shape.CROSS) {
            return age <= 1 ? CROSS_SMALL : CROSS_GROWN;
        }
        return age <= 1 ? BLOCK_SMALL : BLOCK_GROWN;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        int age = state.getValue(AGE);
        if (shape == Shape.BLOCK && age >= 2) {
            drops.add(new ItemStack(this));
        }
        if (age == MAX_AGE) {
            Random random = world instanceof World ? ((World) world).rand : RANDOM;
            drops.add(new ItemStack(fruit.get(), 1 + random.nextInt(Math.max(1, fortune + 1))));
        }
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
