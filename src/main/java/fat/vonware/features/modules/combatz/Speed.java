package fat.vonware.features.modules.combatz;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class Speed
extends Module {
    protected final Setting<Mode> type = new Setting<Mode>("Mode", Mode.Strafe);

    public Speed() {
        super("Speed", "", Module.Category.COMBATZ, true, false, false);
        this.register(this.type);
    }

    @Override
    public String getDisplayInfo() {
        return this.type.getValue().name();
    }

    public static enum Mode {
        Strafe,
        StrictFast;

    }
}
