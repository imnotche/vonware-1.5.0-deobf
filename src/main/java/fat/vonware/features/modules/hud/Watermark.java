package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import java.awt.Color;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Watermark
extends HudModule {
    protected final Setting<Mode> mode = new Setting<Mode>("Mode", Mode.GLOBAL);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == Mode.CUSTOM);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == Mode.CUSTOM);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == Mode.CUSTOM);
    private final Setting<WatermarkMode> watermarkMode = new Setting<WatermarkMode>("WatermarkMode", WatermarkMode.VONWARE);
    private final Setting<String> spoofwatermark = new Setting<String>("GreeterName", "slapahoe.cc", v -> this.watermarkMode.getValue() == WatermarkMode.CUSTOM);
    public Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", false);
    public Setting<Boolean> FuturePos = new Setting<Boolean>("FuturePos", false);
    private final Setting<Boolean> pulse = new Setting<Boolean>("Pulse", false);
    private final Setting<Integer> pulseSpeed = new Setting<Integer>("PulseSpeed", 5, 1, 10);
    private long pulseProgress = 0L;

    public Watermark() {
        super("Watermark", "Mark of water", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.mode);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.watermarkMode);
        this.register(this.spoofwatermark);
        this.register(this.autoPosition);
        this.register(this.FuturePos);
        this.register(this.pulse);
        this.register(this.pulseSpeed);
    }

    private Color pulseColor(Color color, int index) {
        float[] hsb = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsb);
        float brightness = Math.abs(((float)(this.pulseProgress % 2000L) / Float.intBitsToFloat(Float.floatToIntBits(0.0013786979f) ^ 0x7ECEB56D) + (float)index / 14.0f * Float.intBitsToFloat(Float.floatToIntBits(0.09192204f) ^ 0x7DBC419F)) % Float.intBitsToFloat(Float.floatToIntBits(0.7858098f) ^ 0x7F492AD5) - Float.intBitsToFloat(Float.floatToIntBits(6.46708f) ^ 0x7F4EF252));
        brightness = Float.intBitsToFloat(Float.floatToIntBits(18.996923f) ^ 0x7E97F9B3) + Float.intBitsToFloat(Float.floatToIntBits(2.7958195f) ^ 0x7F32EEB5) * brightness;
        hsb[2] = brightness % Float.intBitsToFloat(Float.floatToIntBits(0.8992331f) ^ 0x7F663424);
        return new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        float yPos;
        float xPos;
        super.onRender2D(event);
        if (this.autoPosition.getValue().booleanValue()) {
            xPos = 3.0f;
            yPos = 3.0f;
        } else if (this.FuturePos.getValue().booleanValue()) {
            xPos = 2.0f;
            yPos = 12.0f;
        } else {
            xPos = this.rect.getX();
            yPos = this.rect.getY();
        }
        int color = this.mode.getValue() == Mode.GLOBAL ? ColorUtil.toRGBA(ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue()) : ColorUtil.toRGBA(this.red.getValue(), this.green.getValue(), this.blue.getValue());
        String string = "";
        switch (this.watermarkMode.getValue()) {
            case VONWARE: {
                string = "Vonware v1.5.0+build.4783a9e";
                break;
            }
            case FUTURE_BETA: {
                string = "Future v2.13.5-extern+364e45c92654d";
                break;
            }
            case BlazyCC: {
                string = "Blazy.cc";
                break;
            }
            case CARTEL: {
                string = Vonware.MODNAME;
                break;
            }
            case CARTELTWO: {
                string = Vonware.MODNAME + "-Beta-" + Vonware.MODVER;
                break;
            }
            case KEN_CARSON: {
                string = "KenCarson.cc";
                break;
            }
            case CUSTOM: {
                string = this.spoofwatermark.getValue();
            }
        }
        if (this.pulse.getValue().booleanValue()) {
            color = this.pulseColor(Global.getGlobalColor(), 0).getRGB();
            this.pulseProgress += (long)this.pulseSpeed.getValue().intValue();
        }
        if (ClickGui.getInstance().rainbow.getValue().booleanValue()) {
            if (ClickGui.getInstance().rainbowModeHud.getValue() == ClickGui.rainbowMode.Static) {
                this.renderer.drawString(string, xPos, yPos, ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(), true);
            } else {
                int[] arrayOfInt = new int[]{1};
                char[] stringToCharArray = string.toCharArray();
                float f = 0.0f;
                for (char c : stringToCharArray) {
                    this.renderer.drawString(String.valueOf(c), xPos + f, yPos, ColorUtil.rainbow(arrayOfInt[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(), true);
                    f += (float)this.renderer.getStringWidth(String.valueOf(c));
                    arrayOfInt[0] = arrayOfInt[0] + 1;
                }
            }
        } else {
            this.renderer.drawString(string, xPos, yPos, color, true);
        }
    }

    public static enum Mode {
        CUSTOM,
        GLOBAL;

    }

    public static enum WatermarkMode {
        VONWARE,
        FUTURE_BETA,
        BlazyCC,
        CARTEL,
        CARTELTWO,
        KEN_CARSON,
        CUSTOM;

    }
}
