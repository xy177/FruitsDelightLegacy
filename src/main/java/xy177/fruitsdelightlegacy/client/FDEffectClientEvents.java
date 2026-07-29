package xy177.fruitsdelightlegacy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.effect.PotionAura;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID, value = Side.CLIENT)
public final class FDEffectClientEvents {
    private static final ResourceLocation SUSPICIOUS_STEW = new ResourceLocation("futuremc", "suspicious_stew");

    private FDEffectClientEvents() {
    }

    @SubscribeEvent
    public static void renderEntityAura(RenderLivingEvent.Post<EntityLivingBase> event) {
        EntityLivingBase entity = event.getEntity();
        if (entity != Minecraft.getMinecraft().player) {
            renderAuraParticles(entity);
        }
    }

    @SubscribeEvent
    public static void renderPlayerAura(RenderWorldLastEvent event) {
        renderAuraParticles(Minecraft.getMinecraft().player);
    }

    @SubscribeEvent
    public static void revealSuspiciousStewEffects(ItemTooltipEvent event) {
        if (event.getEntityPlayer() == null
            || !event.getEntityPlayer().isPotionActive(FDEffects.SUSPICIOUS_SMELL)) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!SUSPICIOUS_STEW.equals(stack.getItem().getRegistryName())) {
            return;
        }

        for (PotionEffect effect : PotionUtils.getEffectsFromStack(stack)) {
            String text = I18n.format(effect.getEffectName()).trim();
            if (effect.getAmplifier() > 0) {
                text += " " + I18n.format("potion.potency." + effect.getAmplifier()).trim();
            }
            if (effect.getDuration() > 20) {
                text += " (" + Potion.getPotionDurationString(effect, 1.0F) + ")";
            }
            TextFormatting color = effect.getPotion().isBadEffect() ? TextFormatting.RED : TextFormatting.BLUE;
            event.getToolTip().add(color + text);
        }
    }

    private static void renderAuraParticles(EntityLivingBase entity) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (entity == null || entity.world == null || minecraft.isGamePaused()) {
            return;
        }
        for (PotionEffect effect : entity.getActivePotionEffects()) {
            if (!(effect.getPotion() instanceof PotionAura)) {
                continue;
            }
            PotionAura aura = (PotionAura) effect.getPotion();
            double angle = entity.world.rand.nextDouble() * Math.PI * 2.0D;
            double range = aura.getRange();
            entity.world.spawnParticle(aura.getParticle(), true,
                entity.posX + Math.sin(angle) * range,
                entity.posY + entity.getEyeHeight() * 0.5D,
                entity.posZ + Math.cos(angle) * range,
                0.0D, 0.0D, 0.0D);
        }
    }
}
