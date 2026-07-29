package xy177.fruitsdelightlegacy.client.compat.cherry;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

@SideOnly(Side.CLIENT)
public final class CherryOnClientEffects {
    private static final ResourceLocation SUSPICIOUS_SAND =
        new ResourceLocation("suikecherry", "suspicious_sand");
    private static final ResourceLocation SUSPICIOUS_GRAVEL =
        new ResourceLocation("suikecherry", "suspicious_gravel");

    private CherryOnClientEffects() {
    }

    public static void animate(IBlockState state, World world, BlockPos pos, Random random) {
        ResourceLocation blockId = state.getBlock().getRegistryName();
        if (!SUSPICIOUS_SAND.equals(blockId) && !SUSPICIOUS_GRAVEL.equals(blockId)) {
            return;
        }
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player == null || !player.isPotionActive(FDEffects.SUSPICIOUS_SMELL)) {
            return;
        }

        BlockPos currentPos = pos;
        IBlockState currentState = state;
        for (int i = 0; i < 16; i++) {
            if (currentState.getBlock().isAir(currentState, world, currentPos)) {
                spawn(world, currentPos, random, EnumParticleTypes.VILLAGER_HAPPY);
                spawn(world, currentPos, random, EnumParticleTypes.SPELL);
                return;
            }
            currentPos = currentPos.up();
            currentState = world.getBlockState(currentPos);
        }
    }

    private static void spawn(World world, BlockPos pos, Random random, EnumParticleTypes particle) {
        for (int i = 0; i < 2; i++) {
            world.spawnParticle(particle,
                pos.getX() + random.nextDouble(), pos.getY() + 0.2D, pos.getZ() + random.nextDouble(),
                0.0D, 0.0D, 0.0D);
        }
    }
}
