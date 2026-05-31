package fat.vonware.features.modules;

import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.HUD.Rectangle;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HudModule
extends Module {
    public Rectangle rect;
    public final Setting<Float> x = new Setting<Float>("X", Float.valueOf(372.0f), Float.valueOf(1.0f), Float.valueOf(1500.0f));
    public final Setting<Float> y = new Setting<Float>("Y", Float.valueOf(205.0f), Float.valueOf(1.0f), Float.valueOf(1500.0f));

    public HudModule(String name, String description, Module.Category category, boolean hasListener, boolean hidden, boolean alwaysListening, float width, float height) {
        super(name, description, category, hasListener, hidden, alwaysListening);
        this.rect = new Rectangle(0.0f, 0.0f, width, height);
        this.rect.setX(this.x.getValue().floatValue());
        this.rect.setY(this.y.getValue().floatValue());
        this.register(this.x);
        this.register(this.y);
        this.unregister(this.bind);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        this.rect.setX(this.x.getValue().floatValue());
        this.rect.setY(this.y.getValue().floatValue());
    }
}
