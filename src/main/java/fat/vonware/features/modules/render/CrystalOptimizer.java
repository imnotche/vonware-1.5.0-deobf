package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class CrystalOptimizer
extends Module {
    public static CrystalOptimizer INSTANCE;
    private final Setting<Integer> crystalRenderRange = new Setting<Integer>("Range", 20, 0, 100);

    public CrystalOptimizer() {
        super("CrystalOptimizer", "", Module.Category.RENDER, true, false, false);
        INSTANCE = this;
        this.register(this.crystalRenderRange);
    }

    public static int getRange() {
        return CrystalOptimizer.INSTANCE.crystalRenderRange.getValue();
    }
}
