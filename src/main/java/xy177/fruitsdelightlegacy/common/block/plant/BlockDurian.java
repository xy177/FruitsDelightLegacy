package xy177.fruitsdelightlegacy.common.block.plant;

import net.minecraft.block.BlockFalling;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class BlockDurian extends BlockFalling {
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D,
        13.0D / 16.0D, 1.0D, 13.0D / 16.0D);

    public BlockDurian() {
        super(Material.WOOD);
        setHardness(2.0F);
        setSoundType(SoundType.WOOD);
    }

    @Override
    protected void onStartFalling(EntityFallingBlock fallingEntity) {
        fallingEntity.setHurtEntities(true);
    }

    public void spawnFalling(World world, BlockPos pos) {
        EntityFallingBlock falling = new EntityFallingBlock(world, pos.getX() + 0.5D, pos.getY(),
            pos.getZ() + 0.5D, getDefaultState());
        falling.fallTime = 1;
        falling.setHurtEntities(true);
        world.spawnEntity(falling);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            spawnAsEntity(world, pos, new ItemStack(this));
            world.setBlockToAir(pos);
        }
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPE;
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
