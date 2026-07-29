package xy177.fruitsdelightlegacy.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlime;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.registry.FDSounds;

public final class BlockJellyFamily extends BlockSlime {
    private static final AxisAlignedBB JELLY_COLLISION = new AxisAlignedBB(
        0.0625D, 0.0D, 0.0625D, 0.9375D, 0.9375D, 0.9375D);

    public enum Kind {
        JELLY,
        JELLO
    }

    public final FruitType fruit;
    public final Kind kind;

    public BlockJellyFamily(FruitType fruit, Kind kind) {
        this.fruit = fruit;
        this.kind = kind;
        setHardness(0.0F);
        setSoundType(kind == Kind.JELLY ? FDSounds.HONEY_BLOCK_SOUND_TYPE : SoundType.SLIME);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return kind == Kind.JELLY ? JELLY_COLLISION : FULL_BLOCK_AABB;
    }

    @Override
    public void onFallenUpon(World world, BlockPos pos, Entity entity, float fallDistance) {
        if (kind == Kind.JELLO) {
            super.onFallenUpon(world, pos, entity, fallDistance);
            return;
        }
        entity.fall(fallDistance, 0.2F);
        if (world.isRemote && fallDistance > 0.5F) {
            spawnParticles(world, entity, 10);
        }
    }

    @Override
    public void onLanded(World world, Entity entity) {
        if (kind == Kind.JELLY) {
            if (entity.motionY < 0.0D) {
                entity.motionY = 0.0D;
            }
            return;
        }
        super.onLanded(world, entity);
    }

    @Override
    public void onEntityWalk(World world, BlockPos pos, Entity entity) {
        if (kind == Kind.JELLY) {
            entity.motionX *= 0.4D;
            entity.motionZ *= 0.4D;
            return;
        }
        // Modern jello keeps slime bounce but intentionally omits slime's walking slowdown.
    }

    @Override
    public void onEntityCollidedWithBlock(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (kind != Kind.JELLY || entity.onGround
            || entity.posY > pos.getY() + 0.9375D - 1.0E-7D
            || entity.motionY >= -0.08D || !isTouchingSide(pos, entity)) {
            return;
        }
        if (entity.motionY < -0.13D) {
            double scale = -0.05D / entity.motionY;
            entity.motionX *= scale;
            entity.motionZ *= scale;
        }
        entity.motionY = -0.05D;
        entity.fallDistance = 0.0F;
        if (world.isRemote && world.rand.nextInt(5) == 0) {
            spawnParticles(world, entity, 5);
        }
    }

    private static boolean isTouchingSide(BlockPos pos, Entity entity) {
        double x = Math.abs(pos.getX() + 0.5D - entity.posX);
        double z = Math.abs(pos.getZ() + 0.5D - entity.posZ);
        double edge = 0.4375D + entity.width / 2.0D;
        return x + 1.0E-7D > edge || z + 1.0E-7D > edge;
    }

    private void spawnParticles(World world, Entity entity, int count) {
        int stateId = Block.getStateId(getDefaultState());
        for (int i = 0; i < count; i++) {
            world.spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                entity.posX, entity.posY, entity.posZ, 0.0D, 0.0D, 0.0D, stateId);
        }
    }

    @Override
    public boolean isStickyBlock(IBlockState state) {
        return true;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return kind == Kind.JELLO;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.TRANSLUCENT;
    }
}
