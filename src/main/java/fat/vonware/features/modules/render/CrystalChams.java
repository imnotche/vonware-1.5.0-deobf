package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.Color;

public class CrystalChams
extends Module {
    public static CrystalChams INSTANCE;
    private final Setting<Page> page = new Setting<Page>("Settings", Page.Main);
    public Setting<Boolean> fill = new Setting<Boolean>("Fill", Boolean.valueOf(true), v -> this.page.getValue() == Page.Main);
    public Setting<Boolean> xqz = new Setting<Boolean>("XQZ", Boolean.valueOf(true), v -> this.page.getValue() == Page.Main && this.fill.getValue() != false);
    public Setting<Boolean> wireframe = new Setting<Boolean>("Wireframe", Boolean.valueOf(true), v -> this.page.getValue() == Page.Main);
    public Setting<Model> model = new Setting<Model>("Model", Model.xqz, v -> this.page.getValue() == Page.Main);
    public Setting<Boolean> glint = new Setting<Boolean>("Glint", Boolean.valueOf(false), v -> this.page.getValue() == Page.Main);
    public Setting<Float> scale = new Setting<Float>("Scale", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(1.0f), v -> this.page.getValue() == Page.Main);
    public Setting<Boolean> changeSpeed = new Setting<Boolean>("ChangeSpeed", Boolean.valueOf(false), v -> this.page.getValue() == Page.Main);
    public Setting<Float> spinSpeed = new Setting<Float>("SpinSpeed", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(10.0f), v -> this.page.getValue() == Page.Main && this.changeSpeed.getValue() != false);
    public Setting<Float> floatFactor = new Setting<Float>("FloatFactor", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(1.0f), v -> this.page.getValue() == Page.Main && this.changeSpeed.getValue() != false);
    public Setting<Float> lineWidth = new Setting<Float>("LineWidth", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(3.0f), v -> this.page.getValue() == Page.Colors);
    public Setting<Boolean> rainbow = new Setting<Boolean>("Rainbow", Boolean.valueOf(false), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> alpha = new Setting<Integer>("Alpha", Integer.valueOf(85), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> linered = new Setting<Integer>("O-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> linegreen = new Setting<Integer>("O-Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> lineblue = new Setting<Integer>("O-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> linealpha = new Setting<Integer>("O-Alpha", Integer.valueOf(85), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> modelred = new Setting<Integer>("Model-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> modelgreen = new Setting<Integer>("Model-Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> modelblue = new Setting<Integer>("Model-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Integer> modelalpha = new Setting<Integer>("Model-Alpha", Integer.valueOf(85), Integer.valueOf(0), Integer.valueOf(255), v -> this.page.getValue() == Page.Colors);
    public final Setting<Float> glintStrength = new Setting<Float>("GlintStrength", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(5.0f), v -> this.page.getValue() == Page.Main);
    public final Setting<Float> glintSpeed = new Setting<Float>("GlintSpeed", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(5.0f), v -> this.page.getValue() == Page.Main);

    public CrystalChams() {
        super("CrystalChams", "Draws a pretty ESP around end crystals.", Module.Category.RENDER, true, false, false);
        this.register(this.page);
        this.register(this.fill);
        this.register(this.xqz);
        this.register(this.wireframe);
        this.register(this.model);
        this.register(this.glint);
        this.register(this.scale);
        this.register(this.changeSpeed);
        this.register(this.spinSpeed);
        this.register(this.floatFactor);
        this.register(this.lineWidth);
        this.register(this.rainbow);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        this.register(this.linered);
        this.register(this.linegreen);
        this.register(this.lineblue);
        this.register(this.linealpha);
        this.register(this.modelred);
        this.register(this.modelgreen);
        this.register(this.modelblue);
        this.register(this.modelalpha);
        this.register(this.glintStrength);
        this.register(this.glintSpeed);
        INSTANCE = this;
    }

    public Color getColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue());
    }

    public Color getLineColor() {
        return new Color(this.linered.getValue(), this.linegreen.getValue(), this.lineblue.getValue(), this.linealpha.getValue());
    }

    public Color getModelColor() {
        return new Color(this.modelred.getValue(), this.modelgreen.getValue(), this.modelblue.getValue(), this.modelalpha.getValue());
    }

    @Override
    public String getInfo() {
        String info = null;
        if (this.fill.getValue().booleanValue()) {
            info = "Fill";
        } else if (this.wireframe.getValue().booleanValue()) {
            info = "Wireframe";
        }
        if (this.wireframe.getValue().booleanValue() && this.fill.getValue().booleanValue()) {
            info = "Both";
        }
        return info;
    }

    public static enum Model {
        xqz,
        Vanilla,
        Off;

    }

    public static enum Page {
        Colors,
        Main;

    }
}
