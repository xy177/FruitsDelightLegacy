package xy177.fruitsdelightlegacy.common.block;

import java.util.Random;

import com.wdcftgg.farmersdelightlegacy.common.item.ItemKnife;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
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
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FDFoodUtil;
import xy177.fruitsdelightlegacy.common.compat.nutrition.NutritionCompat;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

public final class BlockServingCake extends Block {
    public enum Kind {
        MANGOSTEEN,
        FIG
    }

    public static final PropertyInteger BITES = PropertyInteger.create("bites", 0, 3);
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    private static final AxisAlignedBB MANGOSTEEN_EMPTY = new AxisAlignedBB(1.0D / 16.0D, 0.0D,
        1.0D / 16.0D, 15.0D / 16.0D, 2.0D / 16.0D, 15.0D / 16.0D);
    private static final AxisAlignedBB MANGOSTEEN_CAKE = new AxisAlignedBB(1.0D / 16.0D, 0.0D,
        1.0D / 16.0D, 15.0D / 16.0D, 5.0D / 16.0D, 15.0D / 16.0D);
    private static final AxisAlignedBB FIG_PUDDING = new AxisAlignedBB(3.0D / 16.0D, 0.0D,
        3.0D / 16.0D, 13.0D / 16.0D, 6.0D / 16.0D, 13.0D / 16.0D);

    private final Kind kind;

    public BlockServingCake(Kind kind) {
        super(kind == Kind.MANGOSTEEN ? Material.CLOTH : Material.CAKE);
        this.kind = kind;
        setHardness(0.5F);
        setSoundType(SoundType.CLOTH);
        setDefaultState(blockState.getBaseState().withProperty(BITES, 3).withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (kind == Kind.FIG && ItemKnife.isKnife(held)) {
            cutSlice(world, pos, state);
            return true;
        }
        return eat(world, pos, state, player);
    }

    private void cutSlice(World world, BlockPos pos, IBlockState state) {
        if (world.isRemote) {
            return;
        }
        int bites = state.getValue(BITES);
        if (bites > 0) {
            world.setBlockState(pos, state.withProperty(BITES, bites - 1), 3);
        } else {
            world.playSound(null, pos, net.minecraft.init.SoundEvents.BLOCK_WOOD_BREAK,
                SoundCategory.PLAYERS, 0.8F, 0.8F);
            world.setBlockToAir(pos);
        }
        spawnAsEntity(world, pos, new ItemStack(FDItems.FOODS.get(FDFood.FIG_PUDDING_SLICE)));
    }

    private boolean eat(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (!player.canEat(false)) {
            return false;
        }
        int bites = state.getValue(BITES);
        if (bites > 0 || kind == Kind.FIG) {
            Item nutritionItem = FDItems.FOODS.get(kind == Kind.FIG
                ? FDFood.FIG_PUDDING_SLICE : FDFood.MANGOSTEEN_CAKE);
            NutritionCompat.addServingNutrition(player, new ItemStack(nutritionItem),
                kind == Kind.FIG ? 1.0F : 1.0F / 3.0F);
        }
        if (!world.isRemote) {
            if (bites > 0) {
                eatServing(player);
                world.setBlockState(pos, state.withProperty(BITES, bites - 1), 3);
            } else {
                if (kind == Kind.FIG) {
                    eatServing(player);
                }
                world.playSound(null, pos, net.minecraft.init.SoundEvents.BLOCK_WOOD_BREAK,
                    SoundCategory.PLAYERS, 0.8F, 0.8F);
                world.setBlockToAir(pos);
                if (kind == Kind.MANGOSTEEN) {
                    spawnAsEntity(world, pos, new ItemStack(Items.BOWL));
                }
            }
        }
        return true;
    }

    private void eatServing(EntityPlayer player) {
        if (kind == Kind.FIG) {
            FDFoodUtil.eat(player, FDFood.FIG_PUDDING_SLICE, 1.0F);
        } else {
            FDFoodUtil.eat(player, FDFood.MANGOSTEEN_CAKE, 1.0F / 3.0F);
        }
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX,
                                             float hitY, float hitZ, int meta,
                                             net.minecraft.entity.EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BITES, FACING);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BITES) | state.getValue(FACING).getHorizontalIndex() << 2;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(BITES, meta & 3)
            .withProperty(FACING, EnumFacing.getHorizontal(meta >> 2 & 3));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        if (kind == Kind.FIG) {
            return FIG_PUDDING;
        }
        return state.getValue(BITES) == 0 ? MANGOSTEEN_EMPTY : MANGOSTEEN_CAKE;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        return state.getValue(BITES) * 2;
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block,
                                BlockPos fromPos) {
        if (!world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) {
            world.destroyBlock(pos, true);
        }
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        if (state.getValue(BITES) == 3) {
            Item item = Item.getItemFromBlock(this);
            if (item != Items.AIR) {
                drops.add(new ItemStack(item));
            }
        } else if (kind == Kind.MANGOSTEEN) {
            drops.add(new ItemStack(Items.BOWL));
        }
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return state.getValue(BITES) == 3 ? Item.getItemFromBlock(this) : Items.AIR;
    }
}
