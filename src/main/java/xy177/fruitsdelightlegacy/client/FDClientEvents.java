package xy177.fruitsdelightlegacy.client;

import java.util.ArrayList;
import java.util.List;

import javax.vecmath.Matrix4f;

import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.color.IBlockColor;
import net.minecraft.client.renderer.color.IItemColor;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.biome.BiomeColorHelper;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.block.BlockJellyBottle;
import xy177.fruitsdelightlegacy.common.block.BlockJellyFamily;
import xy177.fruitsdelightlegacy.common.block.BlockFDCauldron;
import xy177.fruitsdelightlegacy.common.food.FDFood;
import xy177.fruitsdelightlegacy.common.food.FruitType;
import xy177.fruitsdelightlegacy.common.item.FDFoodItem;
import xy177.fruitsdelightlegacy.common.registry.FDBlocks;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID, value = Side.CLIENT)
public final class FDClientEvents {
    private FDClientEvents() {
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Item item : FDItems.getAll()) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    @SubscribeEvent
    public static void wrapCauldronModels(ModelBakeEvent event) {
        for (ModelResourceLocation location : new ArrayList<>(event.getModelRegistry().getKeys())) {
            if (!FruitsDelightLegacy.MODID.equals(location.getResourceDomain())
                || !location.getResourcePath().endsWith("_cauldron")) {
                continue;
            }
            IBakedModel model = event.getModelRegistry().getObject(location);
            if (model != null) {
                event.getModelRegistry().putObject(location, new TintedCauldronModel(model));
            }
        }
    }

    @SubscribeEvent
    public static void registerItemColors(ColorHandlerEvent.Item event) {
        IItemColor familyColor = (stack, tintIndex) -> {
            Item item = stack.getItem();
            for (FruitType fruit : FruitType.values()) {
                if (item == FDItems.JELLIES.get(fruit)) {
                    return tintIndex == 1 ? fruit.color : 0xFFFFFFFF;
                }
                if (item == Item.getItemFromBlock(FDBlocks.JELLY_BLOCKS.get(fruit))
                    || item == Item.getItemFromBlock(FDBlocks.JELLO_BLOCKS.get(fruit))) {
                    return fruit.color;
                }
            }
            return 0xFFFFFFFF;
        };
        event.getItemColors().registerItemColorHandler(familyColor,
            FDItems.JELLIES.values().toArray(new Item[0]));
        event.getItemColors().registerItemColorHandler(familyColor,
            FDBlocks.JELLY_BLOCKS.values().stream().map(Item::getItemFromBlock).toArray(Item[]::new));
        event.getItemColors().registerItemColorHandler(familyColor,
            FDBlocks.JELLO_BLOCKS.values().stream().map(Item::getItemFromBlock).toArray(Item[]::new));

        event.getItemColors().registerItemColorHandler(FDFoodItem::getJellyColor,
            FDItems.FOODS.get(FDFood.JELLY_BREAD));

        IItemColor cauldronColor = (stack, tintIndex) -> {
            Block block = stack.getItem() instanceof ItemBlock
                ? ((ItemBlock) stack.getItem()).getBlock() : null;
            return getCauldronColor(block instanceof BlockFDCauldron
                ? ((BlockFDCauldron) block).getDefaultState() : null, null, null);
        };
        event.getItemColors().registerItemColorHandler(cauldronColor,
            getCauldronItems().toArray(new Item[0]));
    }

    @SubscribeEvent
    public static void registerBlockColors(ColorHandlerEvent.Block event) {
        IBlockColor familyColor = (state, world, pos, tintIndex) -> {
            if (state.getBlock() instanceof BlockJellyBottle) {
                return ((BlockJellyBottle) state.getBlock()).fruit.color;
            }
            if (state.getBlock() instanceof BlockJellyFamily) {
                return ((BlockJellyFamily) state.getBlock()).fruit.color;
            }
            return 0xFFFFFFFF;
        };
        event.getBlockColors().registerBlockColorHandler(familyColor,
            FDBlocks.JELLY_BOTTLES.values().toArray(new net.minecraft.block.Block[0]));
        event.getBlockColors().registerBlockColorHandler(familyColor,
            FDBlocks.JELLY_BLOCKS.values().toArray(new net.minecraft.block.Block[0]));
        event.getBlockColors().registerBlockColorHandler(familyColor,
            FDBlocks.JELLO_BLOCKS.values().toArray(new net.minecraft.block.Block[0]));

        IBlockColor cauldronColor = (state, world, pos, tintIndex) ->
            getCauldronColor(state, world, pos);
        List<Block> cauldrons = new ArrayList<>();
        cauldrons.addAll(FDBlocks.FRUIT_CAULDRONS.values());
        cauldrons.addAll(FDBlocks.JELLY_CAULDRONS.values());
        cauldrons.addAll(FDBlocks.JELLO_CAULDRONS.values());
        cauldrons.add(FDBlocks.LEMONADE_CAULDRON);
        event.getBlockColors().registerBlockColorHandler(cauldronColor,
            cauldrons.toArray(new Block[0]));
    }

    private static void addBlockItems(List<Item> items, Iterable<? extends Block> blocks) {
        for (Block block : blocks) {
            items.add(Item.getItemFromBlock(block));
        }
    }

    private static List<Item> getCauldronItems() {
        List<Item> items = new ArrayList<>();
        items.add(FDItems.DUMMY_CAULDRON);
        addBlockItems(items, FDBlocks.FRUIT_CAULDRONS.values());
        addBlockItems(items, FDBlocks.JELLY_CAULDRONS.values());
        addBlockItems(items, FDBlocks.JELLO_CAULDRONS.values());
        items.add(Item.getItemFromBlock(FDBlocks.LEMONADE_CAULDRON));
        return items;
    }

    private static int getCauldronColor(net.minecraft.block.state.IBlockState state,
                                        net.minecraft.world.IBlockAccess world,
                                        net.minecraft.util.math.BlockPos pos) {
        if (state == null || !(state.getBlock() instanceof BlockFDCauldron)) {
            return world != null && pos != null
                ? BiomeColorHelper.getWaterColorAtPos(world, pos) : 0xFF3F76E4;
        }
        BlockFDCauldron cauldron = (BlockFDCauldron) state.getBlock();
        if (cauldron.mode == BlockFDCauldron.Mode.JELLY
            || cauldron.mode == BlockFDCauldron.Mode.JELLO) {
            return cauldron.fruit == null ? 0xFFFFFFFF : cauldron.fruit.color;
        }
        int lemonade = mergeColor(0xFFFFFFFF, FruitType.LEMON.color, 0.3F);
        if (cauldron.mode == BlockFDCauldron.Mode.LEMONADE) {
            return lemonade;
        }
        return cauldron.fruit == null ? lemonade
            : mergeColor(lemonade, cauldron.fruit.color,
                state.getValue(BlockFDCauldron.LEVEL) / 12.0F);
    }

    private static int mergeColor(int first, int second, float amount) {
        int red = Math.round(((first >> 16) & 0xFF) * (1.0F - amount)
            + ((second >> 16) & 0xFF) * amount);
        int green = Math.round(((first >> 8) & 0xFF) * (1.0F - amount)
            + ((second >> 8) & 0xFF) * amount);
        int blue = Math.round((first & 0xFF) * (1.0F - amount)
            + (second & 0xFF) * amount);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static final class TintedCauldronModel implements IBakedModel {
        private final IBakedModel delegate;

        private TintedCauldronModel(IBakedModel delegate) {
            this.delegate = delegate;
        }

        @Override
        public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
            List<BakedQuad> quads = delegate.getQuads(state, side, rand);
            List<BakedQuad> tinted = null;
            for (int i = 0; i < quads.size(); i++) {
                BakedQuad quad = quads.get(i);
                if (!quad.hasTintIndex() && isCauldronContent(quad.getSprite())) {
                    if (tinted == null) {
                        tinted = new ArrayList<>(quads);
                    }
                    tinted.set(i, new BakedQuad(quad.getVertexData(), 0, quad.getFace(), quad.getSprite(),
                        quad.shouldApplyDiffuseLighting(), quad.getFormat()));
                }
            }
            return tinted == null ? quads : tinted;
        }

        private static boolean isCauldronContent(TextureAtlasSprite sprite) {
            String name = sprite.getIconName();
            return "minecraft:blocks/water_still".equals(name)
                || (name.startsWith(FruitsDelightLegacy.MODID + ":")
                    && (name.endsWith("/jelly") || name.endsWith("/jello")));
        }

        @Override
        public boolean isAmbientOcclusion() {
            return delegate.isAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return delegate.isGui3d();
        }

        @Override
        public boolean isBuiltInRenderer() {
            return delegate.isBuiltInRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleTexture() {
            return delegate.getParticleTexture();
        }

        @Override
        public ItemOverrideList getOverrides() {
            return delegate.getOverrides();
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(
            ItemCameraTransforms.TransformType cameraTransformType) {
            Pair<? extends IBakedModel, Matrix4f> perspective = delegate.handlePerspective(cameraTransformType);
            return Pair.of(this, perspective.getRight());
        }
    }
}
