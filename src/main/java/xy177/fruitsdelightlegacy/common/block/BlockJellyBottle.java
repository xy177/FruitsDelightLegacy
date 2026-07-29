package xy177.fruitsdelightlegacy.common.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xy177.fruitsdelightlegacy.common.food.FruitType;

public final class BlockJellyBottle extends Block {
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(3.0D / 16.0D, 0.0D, 3.0D / 16.0D,
        13.0D / 16.0D, 15.0D / 16.0D, 13.0D / 16.0D);

    public final FruitType fruit;

    public BlockJellyBottle(FruitType fruit) {
        super(Material.GLASS);
        this.fruit = fruit;
        setHardness(0.3F);
        setSoundType(SoundType.GLASS);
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

    @Override
    public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Item item = Item.REGISTRY.getObject(getRegistryName());
        if (item != null) {
            drops.add(new ItemStack(item));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.CUTOUT;
    }
}
