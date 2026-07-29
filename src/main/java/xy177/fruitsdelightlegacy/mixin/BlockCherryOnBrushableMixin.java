package xy177.fruitsdelightlegacy.mixin;

import java.util.Random;

import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xy177.fruitsdelightlegacy.client.compat.cherry.CherryOnClientEffects;

@Mixin(BlockFalling.class)
public abstract class BlockCherryOnBrushableMixin {
    @Inject(method = "randomDisplayTick", at = @At("HEAD"))
    private void fruitsDelightLegacy$showSuspiciousBlock(
        IBlockState state, World world, BlockPos pos, Random random, CallbackInfo ci
    ) {
        CherryOnClientEffects.animate(state, world, pos, random);
    }
}
