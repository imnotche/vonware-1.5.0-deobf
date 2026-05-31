package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HeightLimiterData
extends HudModule {
    public final Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPosition", true);

    public HeightLimiterData() {
        super("HeightLimiterData", "Displays the remaining height on 2bpvp", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.autoPosition);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        if (HeightLimiterData.mc.player != null && HeightLimiterData.mc.world != null) {
            double maxHeight = 31.0;
            double playerY = HeightLimiterData.mc.player.posY;
            double heightLeft = maxHeight - playerY;
            String displayText = heightLeft <= 0.0 ? "Max Height" : String.format("Height Left %.1f", heightLeft);
            if (this.autoPosition.getValue().booleanValue()) {
                this.rect.setX(1.0f);
                this.rect.setY(267.0f);
            } else {
                this.rect.setX(((Float)this.x.getValue()).floatValue());
                this.rect.setY(((Float)this.y.getValue()).floatValue());
            }
            int color = Global.getGlobalColor().getRGB();
            Vonware.textManager.drawStringWithShadow(displayText, this.rect.getX(), this.rect.getY(), color);
        }
    }
}
