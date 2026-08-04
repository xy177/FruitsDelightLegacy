package xy177.fruitsdelightlegacy.core;

import java.util.Collections;
import java.util.List;

import zone.rong.mixinbooter.Context;
import zone.rong.mixinbooter.ILateMixinLoader;
import zone.rong.mixinbooter.MixinLoader;

@MixinLoader
public final class FruitsDelightLegacyBonsaiMixinLoader implements ILateMixinLoader {
    private static final String MIXIN_CONFIG = "mixins.fruits_delight_legacy.bonsaitrees.json";

    @Override
    public List<String> getMixinConfigs() {
        return Collections.singletonList(MIXIN_CONFIG);
    }

    @Override
    public boolean shouldMixinConfigQueue(Context context) {
        return context.isModPresent("bonsaitrees");
    }
}
