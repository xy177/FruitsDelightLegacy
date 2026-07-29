package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.function.Supplier;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xy177.fruitsdelightlegacy.common.registry.FDOreDictionary;

public final class BlockPineapplePlant extends BlockAgeFourPlant {
    private final Supplier<Item> wholeFruit;
    private final Supplier<Item> sapling;

    public BlockPineapplePlant(Supplier<Item> wholeFruit, Supplier<Item> sapling) {
        this.wholeFruit = wholeFruit;
        this.sapling = sapling;
        setHardness(0.0F);
        setSoundType(net.minecraft.block.SoundType.PLANT);
    }

    public IBlockState getMatureState() {
        return getDefaultState().withProperty(AGE, MAX_AGE);
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return FDOreDictionary.isPineappleSoil(state);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (state.getValue(AGE) < MAX_AGE) {
            return false;
        }
        if (!world.isRemote) {
            spawnAsEntity(world, pos, new ItemStack(wholeFruit.get()));
            world.setBlockToAir(pos);
        }
        return true;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        drops.add(new ItemStack(state.getValue(AGE) == MAX_AGE ? wholeFruit.get() : sapling.get()));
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
