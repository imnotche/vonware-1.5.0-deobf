package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.modules.misc.NameHider;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.MathUtil;
import java.awt.Color;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Greeter
extends HudModule {
    private final Setting<GreeterMode> greeter = new Setting<GreeterMode>("Greeter", GreeterMode.TIME);
    private final Setting<String> spoofGreeter = new Setting<String>("GreeterName", "Meow welcome :3", v -> this.greeter.getValue() == GreeterMode.CUSTOM);
    public Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", false);
    public Setting<Boolean> autoCenter = new Setting<Boolean>("AutoCenter", false);
    public Setting<Boolean> white = new Setting<Boolean>("White Name", false);
    public Setting<Boolean> twentyFour = new Setting<Boolean>("TwentyFour", Boolean.valueOf(false), v -> this.greeter.getValue() == GreeterMode.REALTIME);
    public Setting<Boolean> seconds = new Setting<Boolean>("Show Seconds", Boolean.valueOf(false), v -> this.greeter.getValue() == GreeterMode.REALTIME);
    public Setting<Boolean> pulse = new Setting<Boolean>("Pulse", false);
    private final Setting<Integer> pulseSpeed = new Setting<Integer>("PulseSpeed", 5, 1, 10);
    private long pulseProgress = 0L;

    public Greeter() {
        super("Greeter", "Displays a greeting message on the HUD", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.greeter);
        this.register(this.spoofGreeter);
        this.register(this.autoPosition);
        this.register(this.autoCenter);
        this.register(this.white);
        this.register(this.twentyFour);
        this.register(this.seconds);
        this.register(this.pulse);
        this.register(this.pulseSpeed);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        float xPos;
        super.onRender2D(event);
        if (this.greeter.getValue() == GreeterMode.NONE) {
            return;
        }
        float yPos = this.autoPosition.getValue() != false ? 2.0f : this.rect.getY();
        String text = this.getText();
        float f = xPos = this.autoPosition.getValue() != false ? 385.0f : this.rect.getX();
        if (this.autoCenter.getValue().booleanValue()) {
            xPos = (float)((event.getScreenWidth() - (double)this.renderer.getStringWidth(text)) / 2.0);
        }
        int color = ColorUtil.toRGBA(ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue());
        if (this.pulse.getValue().booleanValue()) {
            color = this.pulseColor(Global.getGlobalColor(), 0).getRGB();
            this.pulseProgress += (long)this.pulseSpeed.getValue().intValue();
        }
        if (ClickGui.getInstance().rainbow.getValue().booleanValue()) {
            if (ClickGui.getInstance().rainbowModeHud.getValue() == ClickGui.rainbowMode.Static) {
                this.renderer.drawString(text, xPos, yPos, ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(), true);
            } else {
                this.renderRainbowText(text, xPos, yPos);
            }
        } else {
            this.renderer.drawString(text, xPos, yPos, color, true);
        }
    }

    private String getText() {
        String name = this.getSpoofedName();
        if (this.white.getValue().booleanValue()) {
            name = TextFormatting.WHITE + name + TextFormatting.RESET;
        }
        switch (this.greeter.getValue()) {
            case TIME: {
                return MathUtil.getTimeOfDay() + name;
            }
            case REALTIME: {
                return this.getRealTime();
            }
            case CHRISTMAS: {
                return "MERRY CHRISTMAS, " + name;
            }
            case LONG: {
                return "Welcome to Vonware, " + name;
            }
            case CUSTOM: {
                return this.spoofGreeter.getValue();
            }
        }
        return "Welcome, " + name + " :^)";
    }

    private String getRealTime() {
        LocalTime currentTime = LocalTime.now();
        DateTimeFormatter formatter = this.twentyFour.getValue() != false ? (this.seconds.getValue() != false ? DateTimeFormatter.ofPattern("HH:mm:ss") : DateTimeFormatter.ofPattern("HH:mm")) : (this.seconds.getValue() != false ? DateTimeFormatter.ofPattern("hh:mm:ss a") : DateTimeFormatter.ofPattern("hh:mm a"));
        return currentTime.format(formatter);
    }

    private void renderRainbowText(String text, float xPos, float yPos) {
        int[] counter = new int[]{1};
        float i = 0.0f;
        for (char c : text.toCharArray()) {
            this.renderer.drawString(String.valueOf(c), xPos + i, yPos, ColorUtil.rainbow(counter[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(), true);
            i += (float)this.renderer.getStringWidth(String.valueOf(c));
            counter[0] = counter[0] + 1;
        }
    }

    public String getSpoofedName() {
        NameHider nameHiderModule = Vonware.moduleManager.getModuleByClass(NameHider.class);
        return nameHiderModule != null && nameHiderModule.isEnabled() ? nameHiderModule.newName.getValue() : Greeter.mc.player.getName();
    }

    private Color pulseColor(Color color, int index) {
        float[] hsb = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsb);
        float brightness = Math.abs(((float)(this.pulseProgress % 2000L) / Float.intBitsToFloat(Float.floatToIntBits(0.0013786979f) ^ 0x7ECEB56D) + (float)index / 14.0f * Float.intBitsToFloat(Float.floatToIntBits(0.09192204f) ^ 0x7DBC419F)) % Float.intBitsToFloat(Float.floatToIntBits(0.7858098f) ^ 0x7F492AD5) - Float.intBitsToFloat(Float.floatToIntBits(6.46708f) ^ 0x7F4EF252));
        brightness = Float.intBitsToFloat(Float.floatToIntBits(18.996923f) ^ 0x7E97F9B3) + Float.intBitsToFloat(Float.floatToIntBits(2.7958195f) ^ 0x7F32EEB5) * brightness;
        hsb[2] = brightness % Float.intBitsToFloat(Float.floatToIntBits(0.8992331f) ^ 0x7F663424);
        return new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
    }

    public static enum GreeterMode {
        NONE,
        NAME,
        TIME,
        REALTIME,
        CHRISTMAS,
        LONG,
        CUSTOM;

    }
}
