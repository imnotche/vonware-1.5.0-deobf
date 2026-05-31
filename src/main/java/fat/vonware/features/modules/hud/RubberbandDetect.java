package fat.vonware.features.modules.hud;

import fat.vonware.Vonware;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.exploit.Cornerclip;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Timer;
import java.awt.Color;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class RubberbandDetect
extends HudModule {
    private boolean isRubberbanding = false;
    private final Timer rubberbandTimer = new Timer();
    private float fadeAlpha = 1.0f;
    private long lastPacketTime = 0L;
    private static final long MAX_PACKET_TIME_DIFF = 500L;
    private static final long FADE_START_TIME = 500L;
    private final Color[] gradientColors = new Color[]{Color.decode("#ff0000"), Color.decode("#e60000"), Color.decode("#cc0000"), Color.decode("#b30000"), Color.decode("#990000")};
    public Setting<Boolean> renderText = new Setting<Boolean>("Render Text", false);

    public RubberbandDetect() {
        super("Rubberband Detect", "Detects rubberbanding or lagback", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.renderText);
    }

    @SubscribeEvent
    public void onPacket(PacketEvent event) {
        if (!RubberbandDetect.fullNullCheck() && RubberbandDetect.spawnCheck() && !Cornerclip.getInstance().isOn() && event.getPacket() instanceof SPacketPlayerPosLook) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastPacketTime > 500L) {
                this.isRubberbanding = true;
                this.rubberbandTimer.reset();
            }
            this.lastPacketTime = currentTime;
        }
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        if (RubberbandDetect.fullNullCheck()) {
            return;
        }
        if (this.isRubberbanding && this.renderText.getValue().booleanValue()) {
            String message = "Server lagged you back!";
            float elapsedTime = (float)this.rubberbandTimer.getPassedTimeMs() / 1000.0f;
            String displayMessage = String.format("%s (%.1f seconds)", message, Float.valueOf(elapsedTime));
            int gradientColor = this.getGradientColor(this.gradientColors);
            Vonware.textManager.drawStringWithShadow(displayMessage, ((Float)this.x.getValue()).floatValue(), ((Float)this.y.getValue()).floatValue(), this.applyAlphaToColor(gradientColor, this.fadeAlpha));
            if (elapsedTime > 0.5f) {
                this.fadeAlpha = 1.0f - (elapsedTime - 0.5f) * 2.0f;
                if (this.fadeAlpha <= 0.0f) {
                    this.isRubberbanding = false;
                }
            }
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

    private int applyAlphaToColor(int color, float alpha) {
        Color c = new Color(color);
        int red = c.getRed();
        int green = c.getGreen();
        int blue = c.getBlue();
        int alphaInt = Math.min(255, Math.max(0, (int)(alpha * 255.0f)));
        return new Color(red, green, blue, alphaInt).getRGB();
    }
}
