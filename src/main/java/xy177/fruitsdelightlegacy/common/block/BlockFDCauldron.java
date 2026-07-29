package xy177.fruitsdelightlegacy.common.block;

import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import com.wdcftgg.farmersdelightlegacy.common.util.HeatSourceHelper;
import com.wdcftgg.farmersdelightlegacy.common.registry.ModSounds;
import com.wdcftgg.farmersdelightlegacy.common.util.CookingPotParticleDispatcher;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;
import xy177.fruitsdelightlegacy.common.registry.FDBlocks;
import xy177.fruitsdelightlegacy.common.registry.FDItems;
import xy177.fruitsdelightlegacy.common.registry.FDOreDictionary;

public final class BlockFDCauldron extends Block {
    public enum Mode {
        LEMONADE,
        FRUIT,
        JELLY,
        JELLO
    }

    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 1, 12);
    private static final AxisAlignedBB BOTTOM = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.3125D, 1.0D);
    private static final AxisAlignedBB WEST = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.125D, 1.0D, 1.0D);
    private static final AxisAlignedBB EAST = new AxisAlignedBB(0.875D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    private static final AxisAlignedBB NORTH = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 0.125D);
    private static final AxisAlignedBB SOUTH = new AxisAlignedBB(0.0D, 0.0D, 0.875D, 1.0D, 1.0D, 1.0D);

    public final Mode mode;
    @Nullable
    public final FruitType fruit;

    public BlockFDCauldron(Mode mode, @Nullable FruitType fruit) {
        super(Material.IRON);
        this.mode = mode;
        this.fruit = fruit;
        setHardness(2.0F);
        setResistance(2.0F);
        setSoundType(SoundType.METAL);
        setDefaultState(blockState.getBaseState().withProperty(LEVEL,
            mode == Mode.FRUIT ? 12 : mode == Mode.LEMONADE ? 12 : 3));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LEVEL);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(LEVEL, Math.max(1, Math.min(12, meta + 1)));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LEVEL) - 1;
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox,
                                      List<AxisAlignedBB> boxes, @Nullable Entity entity, boolean actualState) {
        addCollisionBoxToList(pos, entityBox, boxes, BOTTOM);
        addCollisionBoxToList(pos, entityBox, boxes, WEST);
        addCollisionBoxToList(pos, entityBox, boxes, EAST);
        addCollisionBoxToList(pos, entityBox, boxes, NORTH);
        addCollisionBoxToList(pos, entityBox, boxes, SOUTH);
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
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Items.CAULDRON;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        drops.add(new ItemStack(Items.CAULDRON));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        CauldronAction action = findAction(world, pos, state, held);
        if (action == null) {
            return false;
        }
        if (!world.isRemote) {
            applyAction(world, pos, action);
            ItemStack remainder = held.getItem().hasContainerItem(held)
                ? held.getItem().getContainerItem(held) : ItemStack.EMPTY;
            if (!player.capabilities.isCreativeMode) {
                held.shrink(1);
            }
            give(player, action.output);
            give(player, remainder);
        }
        return true;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityItem)
            || entity.getEntityBoundingBox().minY > pos.getY() + 0.9375D
            || entity.getEntityBoundingBox().maxY < pos.getY() + 0.25D) {
            return;
        }
        EntityItem itemEntity = (EntityItem) entity;
        ItemStack stack = itemEntity.getItem();
        CauldronAction action = findAction(world, pos, state, stack);
        if (action == null) {
            return;
        }
        applyAction(world, pos, action);
        ItemStack remainder = stack.getItem().hasContainerItem(stack)
            ? stack.getItem().getContainerItem(stack) : ItemStack.EMPTY;
        stack.shrink(1);
        if (stack.isEmpty()) {
            itemEntity.setDead();
        } else {
            itemEntity.setItem(stack);
        }
        spawnAsEntity(world, pos, action.output.copy());
        spawnAsEntity(world, pos, remainder);
    }

    public boolean tryDispense(World world, BlockPos pos, IBlockState state, ItemStack stack) {
        CauldronAction action = findAction(world, pos, state, stack);
        if (action == null) {
            return false;
        }
        applyAction(world, pos, action);
        ItemStack remainder = stack.getItem().hasContainerItem(stack)
            ? stack.getItem().getContainerItem(stack) : ItemStack.EMPTY;
        stack.shrink(1);
        spawnAsEntity(world, pos, action.output.copy());
        spawnAsEntity(world, pos, remainder);
        return true;
    }

    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        if (!isHeated(world, pos)) {
            return;
        }
        if (random.nextFloat() < 0.5F) {
            CookingPotParticleDispatcher.spawnCookingPotBubble(world,
                pos.getX() + 0.2D + random.nextDouble() * 0.6D, pos.getY() + 0.95D,
                pos.getZ() + 0.2D + random.nextDouble() * 0.6D, 0.0D, 0.0D, 0.0D);
        }
        if (random.nextFloat() < 0.05F) {
            CookingPotParticleDispatcher.spawnSteam(world,
                pos.getX() + 0.3D + random.nextDouble() * 0.4D, pos.getY() + 0.5D,
                pos.getZ() + 0.3D + random.nextDouble() * 0.4D,
                0.0D, random.nextBoolean() ? 0.015D : 0.005D, 0.0D);
        }
        if (random.nextInt(10) == 0) {
            SoundEvent sound = mode == Mode.JELLY || mode == Mode.JELLO
                ? ModSounds.COOKING_POT_BOIL_SOUP : ModSounds.COOKING_POT_BOIL;
            world.playSound(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                sound, SoundCategory.BLOCKS, 0.5F, random.nextFloat() * 0.2F + 0.9F, false);
        }
    }

    @Nullable
    private CauldronAction findAction(World world, BlockPos pos, IBlockState state, ItemStack held) {
        if (!FDLConfig.enableCauldronRecipes || held.isEmpty()) {
            return null;
        }
        if (mode == Mode.LEMONADE) {
            FruitType input = findFruit(held);
            if (input == null || !isHeated(world, pos)) {
                return null;
            }
            int amount = 4 / input.jellyCost;
            return new CauldronAction(FDBlocks.FRUIT_CAULDRONS.get(input).getDefaultState()
                .withProperty(LEVEL, amount), ItemStack.EMPTY, null);
        }
        if (fruit == null) {
            return null;
        }
        int level = state.getValue(LEVEL);
        if (mode == Mode.FRUIT) {
            if (matchesFruit(fruit, held) && level < 12 && isHeated(world, pos)) {
                int amount = 4 / fruit.jellyCost;
                return new CauldronAction(state.withProperty(LEVEL, Math.min(12, level + amount)),
                    ItemStack.EMPTY, null);
            }
            if (held.getItem() == FDItems.JELLIES.get(fruit) && level < 12) {
                return new CauldronAction(state.withProperty(LEVEL, Math.min(12, level + 4)),
                    ItemStack.EMPTY, null);
            }
            if (held.getItem() == Items.SUGAR && level == 12 && isHeated(world, pos)) {
                return new CauldronAction(FDBlocks.JELLY_CAULDRONS.get(fruit).getDefaultState()
                    .withProperty(LEVEL, 3), ItemStack.EMPTY, null);
            }
            return null;
        }
        if (mode == Mode.JELLY && held.getItem() == Items.SLIME_BALL && isHeated(world, pos)) {
            return new CauldronAction(FDBlocks.JELLO_CAULDRONS.get(fruit).getDefaultState()
                .withProperty(LEVEL, Math.min(3, level)), ItemStack.EMPTY, null);
        }
        IBlockState drained = level <= 1 ? Blocks.CAULDRON.getDefaultState()
            : state.withProperty(LEVEL, Math.min(3, level) - 1);
        if (mode == Mode.JELLY && held.getItem() == Items.GLASS_BOTTLE) {
            return new CauldronAction(drained, new ItemStack(FDItems.JELLIES.get(fruit)),
                net.minecraft.init.SoundEvents.ITEM_BOTTLE_FILL);
        }
        if (mode == Mode.JELLO && held.getItem() == Items.BOWL) {
            return new CauldronAction(drained, new ItemStack(FDItems.JELLOS.get(fruit)),
                net.minecraft.init.SoundEvents.ITEM_BOTTLE_FILL);
        }
        return null;
    }

    private static void applyAction(World world, BlockPos pos, CauldronAction action) {
        world.setBlockState(pos, action.next, 3);
        if (action.sound != null) {
            world.playSound(null, pos, action.sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    private static void give(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.inventory.addItemStackToInventory(stack.copy())) {
            player.dropItem(stack.copy(), false);
        }
    }

    @Nullable
    private static FruitType findFruit(ItemStack stack) {
        for (FruitType type : FruitType.values()) {
            if (stack.getItem() == type.getFruit()) {
                return type;
            }
        }
        return FDOreDictionary.isSweetBerry(stack) ? FruitType.SWEETBERRY : null;
    }

    private static boolean matchesFruit(FruitType type, ItemStack stack) {
        return stack.getItem() == type.getFruit()
            || (type == FruitType.SWEETBERRY && FDOreDictionary.isSweetBerry(stack));
    }

    public static boolean isHeated(World world, BlockPos cauldronPos) {
        return HeatSourceHelper.isCookwareHeated(world, cauldronPos);
    }

    private static final class CauldronAction {
        private final IBlockState next;
        private final ItemStack output;
        @Nullable
        private final SoundEvent sound;

        private CauldronAction(IBlockState next, ItemStack output, @Nullable SoundEvent sound) {
            this.next = next;
            this.output = output;
            this.sound = sound;
        }
    }
}
