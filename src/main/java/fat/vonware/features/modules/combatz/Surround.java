package fat.vonware.features.modules.combatz;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class Surround
extends Module {
    protected final Setting<Mode> type = new Setting<Mode>("Mode", Mode.Instant);
    private final Setting<Boolean> disableOnJump = new Setting<Boolean>("Jump Disable", true);
    private double initialY;

    public Surround() {
        super("Surround", "", Module.Category.COMBATZ, true, false, false);
        this.register(this.type);
        this.register(this.disableOnJump);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (Surround.mc.player != null) {
            this.initialY = Surround.mc.player.posY;
        }
    }

    @Override
    public void onUpdate() {
        if (this.disableOnJump.getValue().booleanValue() && Surround.mc.player != null && Surround.mc.player.posY > this.initialY) {
            this.disable();
        }
    }

    @Override
    public String getDisplayInfo() {
        return this.type.getValue().name();
    }

    public static enum Mode {
        Instant,
        Soft;

    }
}
