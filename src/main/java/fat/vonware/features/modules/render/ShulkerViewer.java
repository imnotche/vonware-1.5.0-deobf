package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.Color;

public class ShulkerViewer
extends Module {
    public static ShulkerViewer INSTANCE;
    public Setting<Integer> red = new Setting<Integer>("Red", 30, 0, 255);
    public Setting<Integer> green = new Setting<Integer>("Green", 167, 0, 255);
    public Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    public Setting<Integer> alpha = new Setting<Integer>("Alpha", 70, 0, 255);

    public ShulkerViewer() {
        super("ShulkerViewer", "skull", Module.Category.RENDER, true, false, false);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        INSTANCE = this;
    }

    public Color getColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue());
    }
}
