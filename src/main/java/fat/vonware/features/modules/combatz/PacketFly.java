package fat.vonware.features.modules.combatz;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class PacketFly
extends Module {
    protected final Setting<Mode> type = new Setting<Mode>("Mode", Mode.Strict);

    public PacketFly() {
        super("PacketFly", "", Module.Category.COMBATZ, true, false, false);
        this.register(this.type);
    }

    @Override
    public String getDisplayInfo() {
        return this.type.getValue().name();
    }

    public static enum Mode {
        Strict,
        NCP;

    }
}
