package fat.vonware.features.modules.misc;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class NameHider
extends Module {
    public static NameHider INSTANCE;
    public final Setting<String> newName = new Setting<String>("[REDACTED]", "[REDACTED]");

    public NameHider() {
        super("NameHider", "hider but name", Module.Category.MISC, true, false, false);
        this.register(this.newName);
        INSTANCE = this;
    }
}
