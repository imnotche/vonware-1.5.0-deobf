package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.Color;

public class GlintModify
extends Module {
    public Setting<Boolean> armor = new Setting<Boolean>("Armor", true);
    public final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    public final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    public final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    public final Setting<Boolean> rainbow = new Setting<Boolean>("Rainbow", false);
    public Setting<Float> rainbowSaturation = new Setting<Float>("Saturation", Float.valueOf(0.8f), Float.valueOf(0.0f), Float.valueOf(1.0f), v -> this.rainbow.getValue());
    public Setting<Float> rainbowBrightness = new Setting<Float>("Brightness", Float.valueOf(0.8f), Float.valueOf(0.0f), Float.valueOf(1.0f), v -> this.rainbow.getValue());
    public Setting<Float> glintScale = new Setting<Float>("GlintScale", Float.valueOf(8.0f), Float.valueOf(0.0f), Float.valueOf(20.0f));
    public Setting<Float> glintMult = new Setting<Float>("GlintMultiplier", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(10.0f));
    public Setting<Float> glintRotate = new Setting<Float>("GlintRotate", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(10.0f));

    public GlintModify() {
        super("GlintModify", "Modifies minecraft's enchanting glint", Module.Category.RENDER, true, false, false);
        this.register(this.armor);
        this.register(this.glintScale);
        this.register(this.glintMult);
        this.register(this.glintRotate);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.rainbow);
        this.register(this.rainbowSaturation);
        this.register(this.rainbowBrightness);
    }

    @Override
    public void onUpdate() {
        if (this.rainbow.getValue().booleanValue()) {
            this.cycleRainbow();
        }
    }

    public void cycleRainbow() {
        float[] fArray = new float[]{(float)(System.currentTimeMillis() % 11520L) / 11520.0f};
        float saturation = this.rainbowSaturation.getValue().floatValue();
        float brightness = this.rainbowBrightness.getValue().floatValue();
        int n = Color.HSBtoRGB(fArray[0], saturation, brightness);
        this.red.setValue(n >> 16 & 0xFF);
        this.green.setValue(n >> 8 & 0xFF);
        this.blue.setValue(n & 0xFF);
    }

    public Color getEnchantColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    public boolean isArmorGlint() {
        return this.isEnabled() && this.armor.getValue() != false;
    }

    public float getGlintScale() {
        return this.glintScale.getValue().floatValue();
    }

    public float getFactor() {
        return this.glintMult.getValue().floatValue();
    }

    public float getGlintRotate() {
        return this.glintRotate.getValue().floatValue();
    }
}
