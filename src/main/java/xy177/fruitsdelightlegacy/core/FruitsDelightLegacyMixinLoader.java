package xy177.fruitsdelightlegacy.core;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import zone.rong.mixinbooter.IEarlyMixinLoader;

@IFMLLoadingPlugin.Name("FruitsDelightLegacyMixinLoader")
@IFMLLoadingPlugin.MCVersion("1.12.2")
public final class FruitsDelightLegacyMixinLoader implements IFMLLoadingPlugin, IEarlyMixinLoader {
    private static final String MIXIN_CONFIG = "mixins.fruits_delight_legacy.json";
    private static final String AQUA_ACROBATICS_MIXIN_CONFIG =
        "mixins.fruits_delight_legacy.aquaacrobatics.json";
    private static final String INSPIRATIONS_MIXIN_CONFIG =
        "mixins.fruits_delight_legacy.inspirations.json";

    @Override
    public List<String> getMixinConfigs() {
        return Arrays.asList(MIXIN_CONFIG, AQUA_ACROBATICS_MIXIN_CONFIG,
            INSPIRATIONS_MIXIN_CONFIG);
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
