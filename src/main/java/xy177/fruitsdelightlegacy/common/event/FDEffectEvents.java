package xy177.fruitsdelightlegacy.common.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;
import xy177.fruitsdelightlegacy.common.effect.LeafPiercingHelper;
import xy177.fruitsdelightlegacy.common.effect.PotionRemoval;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;
import xy177.fruitsdelightlegacy.compat.aquaacrobatics.AquaAcrobaticsCompat;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID)
public final class FDEffectEvents {
    private FDEffectEvents() {
    }

    @SubscribeEvent
    public static void onUseStart(LivingEntityUseItemEvent.Start event) {
        PotionEffect lozenge = event.getEntityLiving().getActivePotionEffect(FDEffects.LOZENGE);
        if (lozenge == null || !isFoodOrDrink(event.getItem())) {
            return;
        }
        event.setDuration(event.getDuration() >> (1 + lozenge.getAmplifier()));
    }

    @SubscribeEvent
    public static void onPotionApplicable(PotionEvent.PotionApplicableEvent event) {
        Potion incoming = event.getPotionEffect().getPotion();
        EntityLivingBase entity = event.getEntityLiving();
        for (PotionEffect active : entity.getActivePotionEffects()) {
            Potion activePotion = active.getPotion();
            if (activePotion instanceof PotionRemoval && ((PotionRemoval) activePotion).removes(incoming)) {
                event.setResult(Event.Result.DENY);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinWorldEvent event) {
        LeafPiercingHelper.markIfApplicable(event.getEntity());
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Entity projectile = event.getEntity();
        if (LeafPiercingHelper.isLeafHit(projectile, event.getRayTraceResult())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        EntityPlayer player = event.player;
        AquaAcrobaticsCompat.updateCrawling(player,
            player.isSneaking() && player.isPotionActive(FDEffects.SHRINKING));
    }

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (event.getParentA().isPotionActive(FDEffects.DISGUSTED)
            || event.getParentB().isPotionActive(FDEffects.DISGUSTED)) {
            event.setCanceled(true);
        }
    }

    private static boolean isFoodOrDrink(ItemStack stack) {
        EnumAction action = stack.getItemUseAction();
        return stack.getItem() instanceof ItemFood || action == EnumAction.EAT || action == EnumAction.DRINK;
    }
}
