package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.Color;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CustomSky
extends Module {
    public Setting<Boolean> sky = new Setting<Boolean>("Sky", false);
    private final Setting<Boolean> fog = new Setting<Boolean>("Fog", true);
    private final Setting<Integer> red = new Setting<Integer>("Sky Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.sky.getValue());
    private final Setting<Integer> green = new Setting<Integer>("Sky Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.sky.getValue());
    private final Setting<Integer> blue = new Setting<Integer>("Sky Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.sky.getValue());
    private final Setting<Integer> fogRed = new Setting<Integer>("Fog Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.fog.getValue());
    private final Setting<Integer> fogGreen = new Setting<Integer>("Fog Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.fog.getValue());
    private final Setting<Integer> fogBlue = new Setting<Integer>("Fog Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.fog.getValue());

    public CustomSky() {
        super("CustomSky", "", Module.Category.RENDER, true, false, false);
        this.register(this.sky);
        this.register(this.fog);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.fogRed);
        this.register(this.fogGreen);
        this.register(this.fogBlue);
    }

    @SubscribeEvent
    public void fogColors(EntityViewRenderEvent.FogColors event) {
        if (this.fog.getValue().booleanValue()) {
            event.setRed((float)this.fogRed.getValue().intValue() / 255.0f);
            event.setGreen((float)this.fogGreen.getValue().intValue() / 255.0f);
            event.setBlue((float)this.fogBlue.getValue().intValue() / 255.0f);
        }
    }

    public Color getSkyColor() {
        if (this.sky.getValue().booleanValue()) {
            return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
        }
        return null;
    }
}
