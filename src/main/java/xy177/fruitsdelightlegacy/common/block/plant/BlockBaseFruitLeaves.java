package xy177.fruitsdelightlegacy.common.block.plant;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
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

public abstract class BlockBaseFruitLeaves extends BlockLeaves {
    private final BlockPlanks.EnumType woodType;

    protected BlockBaseFruitLeaves(BlockPlanks.EnumType woodType) {
        this.woodType = woodType;
        setLightOpacity(1);
    }

    protected abstract boolean isDecayable(IBlockState state);

    protected abstract boolean harvestFruit(World world, BlockPos pos, IBlockState state);

    protected final boolean decayIfUnsupported(World world, BlockPos pos, IBlockState state) {
        if (!isDecayable(state) || isConnectedToWood(world, pos, 4)) {
            return false;
        }
        dropBlockAsItem(world, pos, state, 0);
        world.setBlockToAir(pos);
        return true;
    }

    private boolean isConnectedToWood(World world, BlockPos origin, int maxDistance) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Map<BlockPos, Integer> distance = new HashMap<>();
        queue.add(origin);
        distance.put(origin, 0);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            int currentDistance = distance.get(current);
            for (EnumFacing facing : EnumFacing.values()) {
                BlockPos next = current.offset(facing);
                IBlockState nextState = world.getBlockState(next);
                if (nextState.getBlock().isWood(world, next)) {
                    return true;
                }
                if (currentDistance < maxDistance && nextState.getBlock().isLeaves(nextState, world, next)
                    && !distance.containsKey(next)) {
                    distance.put(next, currentDistance + 1);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    protected final int distanceToWood(World world, BlockPos origin, int maxDistance) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Map<BlockPos, Integer> distance = new HashMap<>();
        queue.add(origin);
        distance.put(origin, 0);
        while (!queue.isEmpty()) {
            BlockPos current = queue.remove();
            int currentDistance = distance.get(current);
            for (EnumFacing facing : EnumFacing.values()) {
                BlockPos next = current.offset(facing);
                IBlockState nextState = world.getBlockState(next);
                if (nextState.getBlock().isWood(world, next)) {
                    return currentDistance + 1;
                }
                if (currentDistance < maxDistance && nextState.getBlock() == this && !distance.containsKey(next)) {
                    distance.put(next, currentDistance + 1);
                    queue.add(next);
                }
            }
        }
        return maxDistance + 1;
    }

    @Nullable
    protected final BlockPos findNextFlowerTarget(World world, BlockPos pos, Predicate<IBlockState> predicate,
                                                   double decayChance) {
        if (world.rand.nextDouble() < decayChance) {
            return null;
        }
        List<BlockPos> weighted = new ArrayList<>();
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos candidate = pos.offset(facing);
            IBlockState candidateState = world.getBlockState(candidate);
            if (candidateState.getBlock() != this || !predicate.test(candidateState)) {
                continue;
            }
            int weight = Math.min(9, distanceToWood(world, candidate, 7) + 2);
            for (int i = 0; i < weight; i++) {
                weighted.add(candidate);
            }
        }
        return weighted.isEmpty() ? null : weighted.get(world.rand.nextInt(weighted.size()));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        return isDecayable(state) && harvestFruit(world, pos, state);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (isDecayable(state)) {
            harvestFruit(world, pos, state);
        }
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox,
                                      List<AxisAlignedBB> collidingBoxes, @Nullable Entity entity,
                                      boolean isActualState) {
        if (entity instanceof EntityItem || entity instanceof EntityFallingBlock) {
            return;
        }
        super.addCollisionBoxToList(state, world, pos, entityBox, collidingBoxes, entity, isActualState);
    }

    @Override
    public void beginLeavesDecay(IBlockState state, World world, BlockPos pos) {
        world.scheduleUpdate(pos, this, 1);
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return true;
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this));
        return drops;
    }

    @Override
    public BlockPlanks.EnumType getWoodType(int meta) {
        return woodType;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return true;
    }

    @Override
    public boolean causesSuffocation(IBlockState state) {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.CUTOUT_MIPPED;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos,
                                        EnumFacing side) {
        return world.getBlockState(pos.offset(side)).getBlock() == this
            || super.shouldSideBeRendered(state, world, pos, side);
    }
}
