package fat.vonware.features.modules.hud;

import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.manager.TextManager;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.EntityUtil;
import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Detect
extends HudModule {
    private final Setting<Boolean> phaseDetect = new Setting<Boolean>("Phase-Detect", false);
    private final Setting<Boolean> autoPosition = new Setting<Boolean>("Auto-Position", false);
    private final Setting<Boolean> rainbowMode = new Setting<Boolean>("Rainbow", false);
    private final Setting<Float> scale = new Setting<Float>("Scale", Float.valueOf(1.0f), Float.valueOf(0.5f), Float.valueOf(5.0f));
    private final TextManager textManager = new TextManager();
    private final Color[] gradientColors = new Color[]{Color.decode("#ffffff"), Color.decode("#d4d4d4"), Color.decode("#adadad"), Color.decode("#8c8b8b"), Color.decode("#636262")};

    public Detect() {
        super("Detect", "", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.phaseDetect);
        this.register(this.autoPosition);
        this.register(this.rainbowMode);
        this.register(this.scale);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        if (this.phaseDetect.getValue().booleanValue() && EntityUtil.isPhasing() && Detect.mc.gameSettings.thirdPersonView == 0) {
            int color;
            if (this.autoPosition.getValue().booleanValue()) {
                this.rect.setX(364.0f);
                this.rect.setY(236.0f);
            } else {
                this.rect.setX(((Float)this.x.getValue()).floatValue());
                this.rect.setY(((Float)this.y.getValue()).floatValue());
            }
            float posX = this.rect.getX();
            float posY = this.rect.getY();
            if (this.rainbowMode.getValue().booleanValue()) {
                Color rainbowColor = ColorUtil.rainbow(0);
                color = rainbowColor.getRGB();
            } else {
                color = this.getGradientColor(this.gradientColors);
            }
            float textScale = this.scale.getValue().floatValue();
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)posX, (float)posY, (float)0.0f);
            GlStateManager.scale((float)textScale, (float)textScale, (float)1.0f);
            this.textManager.drawStringWithShadow("Currently Phased", 0.0f, 0.0f, color);
            GlStateManager.popMatrix();
        }
    }

    private int getGradientColor(Color[] colors) {
        long time = System.currentTimeMillis();
        int index = (int)(time / 1000L % (long)colors.length);
        int nextIndex = (index + 1) % colors.length;
        float ratio = (float)(time % 1000L) / 1000.0f;
        return this.interpolateColor(colors[index], colors[nextIndex], ratio);
    }

    private int interpolateColor(Color color1, Color color2, float ratio) {
        int red = (int)((float)color1.getRed() * (1.0f - ratio) + (float)color2.getRed() * ratio);
        int green = (int)((float)color1.getGreen() * (1.0f - ratio) + (float)color2.getGreen() * ratio);
        int blue = (int)((float)color1.getBlue() * (1.0f - ratio) + (float)color2.getBlue() * ratio);
        return new Color(red, green, blue).getRGB();
    }
}
