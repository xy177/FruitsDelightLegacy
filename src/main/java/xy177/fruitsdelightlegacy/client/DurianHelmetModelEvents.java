package xy177.fruitsdelightlegacy.client;

import java.util.List;

import javax.vecmath.Matrix4f;

import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID, value = Side.CLIENT)
public final class DurianHelmetModelEvents {
    private static final ModelResourceLocation INVENTORY = new ModelResourceLocation(
        FruitsDelightLegacy.MODID + ":durian_helmet", "inventory");
    private static final ResourceLocation HEAD = new ResourceLocation(
        FruitsDelightLegacy.MODID, "durian_helmet_head");
    private static final ModelResourceLocation HEAD_INVENTORY = new ModelResourceLocation(HEAD, "inventory");

    private DurianHelmetModelEvents() {
    }

    @SubscribeEvent
    public static void registerModelVariants(ModelRegistryEvent event) {
        ModelBakery.registerItemVariants(FDItems.DURIAN_HELMET, HEAD);
    }

    @SubscribeEvent
    public static void wrapHelmetModel(ModelBakeEvent event) {
        IBakedModel inventory = event.getModelRegistry().getObject(INVENTORY);
        IBakedModel head = event.getModelRegistry().getObject(HEAD_INVENTORY);
        if (inventory != null && head != null) {
            event.getModelRegistry().putObject(INVENTORY, new PerspectiveModel(inventory, head));
        }
    }

    private static final class PerspectiveModel implements IBakedModel {
        private final IBakedModel inventory;
        private final IBakedModel head;

        private PerspectiveModel(IBakedModel inventory, IBakedModel head) {
            this.inventory = inventory;
            this.head = head;
        }

        @Override
        public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
            return inventory.getQuads(state, side, rand);
        }

        @Override
        public boolean isAmbientOcclusion() {
            return inventory.isAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return inventory.isGui3d();
        }

        @Override
        public boolean isBuiltInRenderer() {
            return inventory.isBuiltInRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleTexture() {
            return inventory.getParticleTexture();
        }

        @Override
        public ItemOverrideList getOverrides() {
            return inventory.getOverrides();
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(
            ItemCameraTransforms.TransformType cameraTransformType) {
            return cameraTransformType == ItemCameraTransforms.TransformType.HEAD
                ? head.handlePerspective(cameraTransformType)
                : inventory.handlePerspective(cameraTransformType);
        }
    }
}
