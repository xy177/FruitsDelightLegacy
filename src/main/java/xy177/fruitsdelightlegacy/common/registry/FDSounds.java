package xy177.fruitsdelightlegacy.common.registry;

import net.minecraft.block.SoundType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xy177.fruitsdelightlegacy.FruitsDelightLegacy;

@Mod.EventBusSubscriber(modid = FruitsDelightLegacy.MODID)
public final class FDSounds {
    public static final SoundEvent PICK_BERRIES = sound("block.sweet_berry_bush.pick_berries");
    public static final SoundEvent HONEY_DRINK = sound("item.honey_bottle.drink");
    public static final SoundEvent HONEY_BLOCK_BREAK = sound("block.honey_block.break");
    public static final SoundEvent HONEY_BLOCK_FALL = sound("block.honey_block.fall");
    public static final SoundEvent HONEY_BLOCK_HIT = sound("block.honey_block.hit");
    public static final SoundEvent HONEY_BLOCK_PLACE = sound("block.honey_block.place");
    public static final SoundEvent HONEY_BLOCK_STEP = sound("block.honey_block.step");
    public static final SoundType HONEY_BLOCK_SOUND_TYPE = new SoundType(1.0F, 1.0F,
        HONEY_BLOCK_BREAK, HONEY_BLOCK_STEP, HONEY_BLOCK_PLACE, HONEY_BLOCK_HIT, HONEY_BLOCK_FALL);

    private FDSounds() {
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(PICK_BERRIES, HONEY_DRINK, HONEY_BLOCK_BREAK,
            HONEY_BLOCK_FALL, HONEY_BLOCK_HIT, HONEY_BLOCK_PLACE, HONEY_BLOCK_STEP);
    }

    private static SoundEvent sound(String id) {
        ResourceLocation name = new ResourceLocation(FruitsDelightLegacy.MODID, id);
        return new SoundEvent(name).setRegistryName(name);
    }
}
