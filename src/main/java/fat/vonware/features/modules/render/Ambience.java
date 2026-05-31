package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class Ambience
extends Module {
    public static Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    public static Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    public static Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    public static Setting<Integer> alpha = new Setting<Integer>("Alpha", 255, 250, 255);

    public Ambience() {
        super("Ambience", "yeah", Module.Category.RENDER, true, false, false);
        this.register(red);
        this.register(green);
        this.register(blue);
        this.register(alpha);
    }
}
