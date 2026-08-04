
package xy177.fruitsdelightlegacy;

import org.apache.logging.log4j.Logger;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import xy177.fruitsdelightlegacy.common.compat.biomes.BOPBiomeCompat;
import xy177.fruitsdelightlegacy.common.compat.bonsai.BonsaiTreesCompat;
import xy177.fruitsdelightlegacy.common.compat.cherry.CherryOnCompat;
import xy177.fruitsdelightlegacy.common.compat.nutrition.NutritionCompat;
import xy177.fruitsdelightlegacy.common.compat.seasons.SereneSeasonsCompat;
import xy177.fruitsdelightlegacy.common.compat.toughasnails.ToughAsNailsCompat;
import xy177.fruitsdelightlegacy.common.config.FDLConfig;
import xy177.fruitsdelightlegacy.common.event.FDCauldronEvents;
import xy177.fruitsdelightlegacy.common.recipe.FDRecipeRegistry;
import xy177.fruitsdelightlegacy.common.registry.FDEffects;
import xy177.fruitsdelightlegacy.common.registry.FDBlocks;
import xy177.fruitsdelightlegacy.common.registry.FDCreativeTab;
import xy177.fruitsdelightlegacy.common.registry.FDFluids;
import xy177.fruitsdelightlegacy.common.registry.FDItems;
import xy177.fruitsdelightlegacy.common.world.FDPlantWorldGenerator;

@Mod(
    modid = FruitsDelightLegacy.MODID,
    name = FruitsDelightLegacy.NAME,
    version = FruitsDelightLegacy.VERSION,
    dependencies = "required-after:farmersdelight;required-after:mixinbooter@[10.7,);"
        + "after:farmers_future_delight;after:futuremc;after:da;after:depthsupdate;after:suikecherry;after:biomesoplenty;"
        + "after:bonsaitrees;after:nutrition;after:toughasnails;before:sereneseasons",
    acceptedMinecraftVersions = "[1.12.2]"
)
@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID)
public final class FruitsDelightLegacy {
    public static final String MODID = "fruits_delight_legacy";
    public static final String NAME = "Fruits Delight Legacy";
    public static final String VERSION = "1.0.2";
    public static final CreativeTabs CREATIVE_TAB = FDCreativeTab.INSTANCE;

    private static Logger logger;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        FDLConfig.load(event.getModConfigurationDirectory());
        FDFluids.register();
        GameRegistry.registerWorldGenerator(new FDPlantWorldGenerator(), 0);
        logger.info("Initializing {}.", NAME);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        FDCauldronEvents.initDispenserBehaviors();
        BonsaiTreesCompat.init();
        ToughAsNailsCompat.registerDrinks();
        CherryOnCompat.init();
        BOPBiomeCompat.init();
        FDRecipeRegistry.registerRuntimeRecipes();
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        BonsaiTreesCompat.registerShapes();
        NutritionCompat.registerFoods();
        SereneSeasonsCompat.registerCrops();
    }

    public static Logger getLogger() {
        return logger;
    }

    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<Potion> event) {
        FDEffects.register(event.getRegistry());
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        FDBlocks.register(event.getRegistry());
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        FDItems.register(event.getRegistry());
    }

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        FDRecipeRegistry.registerCraftingRecipes(event.getRegistry());
    }
}
