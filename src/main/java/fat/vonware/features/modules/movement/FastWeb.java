package fat.vonware.features.modules.movement;

import fat.vonware.Vonware;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class FastWeb
extends Module {
    private final Setting<Mode> mode = this.register(new Setting<Mode>("Mode", Mode.FAST));
    private final Setting<Float> fastSpeed = this.register(new Setting<Float>("FastSpeed", Float.valueOf(3.0f), Float.valueOf(0.0f), Float.valueOf(5.0f), v -> this.mode.getValue() == Mode.FAST));

    public FastWeb() {
        super("FastWeb", "So you don't need to keep timer on keybind", Module.Category.MOVEMENT, true, false, false);
    }

    @Override
    public void onDisable() {
        Vonware.timerManager.reset();
    }

    @Override
    public void onUpdate() {
        if (FastWeb.fullNullCheck()) {
            return;
        }
        if (FastWeb.mc.player.isInWeb) {
            if (this.mode.getValue() == Mode.FAST && FastWeb.mc.gameSettings.keyBindSneak.isKeyDown()) {
                Vonware.timerManager.reset();
                FastWeb.mc.player.motionY -= (double)this.fastSpeed.getValue().floatValue();
            } else if (this.mode.getValue() == Mode.STRICT && !FastWeb.mc.player.onGround && FastWeb.mc.gameSettings.keyBindSneak.isKeyDown()) {
                Vonware.timerManager.set(8.0f);
            } else {
                Vonware.timerManager.reset();
            }
        } else {
            Vonware.timerManager.reset();
        }
    }

    private static enum Mode {
        FAST,
        STRICT;

    }
}
