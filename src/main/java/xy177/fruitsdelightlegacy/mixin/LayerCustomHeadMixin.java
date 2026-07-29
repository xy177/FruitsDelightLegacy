package xy177.fruitsdelightlegacy.mixin;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.fruitsdelightlegacy.common.registry.FDItems;

@Mixin(LayerCustomHead.class)
public abstract class LayerCustomHeadMixin {
    @Redirect(
        method = "doRenderLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)V"
        )
    )
    private void fruitsDelightLegacy$useFrontLighting(ItemRenderer renderer, EntityLivingBase entity,
                                                       ItemStack stack,
                                                       ItemCameraTransforms.TransformType transformType) {
        if (stack.getItem() != FDItems.DURIAN_HELMET) {
            renderer.renderItem(entity, stack, transformType);
            return;
        }

        GlStateManager.pushAttrib();
        try {
            RenderHelper.enableGUIStandardItemLighting();
            renderer.renderItem(entity, stack, transformType);
        } finally {
            GlStateManager.popAttrib();
        }
    }
}
