package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class PopParticles
extends Module {
    public static PopParticles INSTANCE;
    public static Setting<Enum<ParticleType>> mode;
    public static Setting<Float> duration;
    public static Setting<Integer> red;
    public static Setting<Integer> green;
    public static Setting<Integer> blue;

    public PopParticles() {
        super("PopParticles", "Modifies the color of pop particles", Module.Category.RENDER, true, false, false);
        this.register(mode);
        this.register(duration);
        this.register(red);
        this.register(green);
        this.register(blue);
        INSTANCE = this;
    }

    static {
        mode = new Setting<ParticleType>("Mode", ParticleType.TRANS);
        duration = new Setting<Float>("Duration", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(2.5f));
        red = new Setting<Integer>("Red", 59, 0, 255);
        green = new Setting<Integer>("Green", 119, 0, 255);
        blue = new Setting<Integer>("Blue", 200, 0, 255);
    }

    public static enum ParticleType {
        TRANS,
        CUSTOM;

    }
}
