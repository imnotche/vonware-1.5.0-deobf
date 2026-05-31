package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.ClientEvent;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockHighlight.SlideUtil;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.RenderUtil;
import fat.vonware.util.Timer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ArrayListHUD
extends Module {
    private final Setting<Integer> listX = new Setting<Integer>("X", 0, 0, 2000);
    private final Setting<Integer> listY = new Setting<Integer>("Y", 10, 1, 2000);
    private final Setting<Integer> animationTime = new Setting<Integer>("AnimationTime", 300, 0, 1000);
    public Setting<Boolean> space = new Setting<Boolean>("Space", false);
    private final Setting<Boolean> reverse = new Setting<Boolean>("Reverse", false);
    private final Setting<Boolean> globalColor = new Setting<Boolean>("Global Color", true);
    private final Setting<Boolean> fps = new Setting<Boolean>("Fps", true);
    private final Setting<Boolean> onlyDrawn = new Setting<Boolean>("OnlyDrawn", true);
    private final Setting<Boolean> onlyBind = new Setting<Boolean>("OnlyBind", false);
    private final Setting<Boolean> animationY = new Setting<Boolean>("AnimationY", true);
    private final Setting<ColorMode> colorMode = new Setting<ColorMode>("ColorMode", ColorMode.Pulse);
    private final Setting<Integer> rainbowSpeed = new Setting<Integer>("RainbowSpeed", Integer.valueOf(200), Integer.valueOf(1), Integer.valueOf(400), v -> this.colorMode.getValue() == ColorMode.Rainbow || this.colorMode.getValue() == ColorMode.PulseRainbow);
    private final Setting<Float> saturation = new Setting<Float>("Saturation", Float.valueOf(130.0f), Float.valueOf(1.0f), Float.valueOf(255.0f), v -> this.colorMode.getValue() == ColorMode.Rainbow || this.colorMode.getValue() == ColorMode.PulseRainbow);
    private final Setting<Integer> pulseSpeed = new Setting<Integer>("PulseSpeed", Integer.valueOf(100), Integer.valueOf(1), Integer.valueOf(400), v -> this.colorMode.getValue() == ColorMode.Pulse || this.colorMode.getValue() == ColorMode.PulseRainbow);
    public final Setting<Integer> rainbowDelay = new Setting<Integer>("Delay", Integer.valueOf(350), Integer.valueOf(0), Integer.valueOf(600), v -> this.colorMode.getValue() == ColorMode.Rainbow);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.colorMode.getValue() == ColorMode.Custom);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.colorMode.getValue() == ColorMode.Custom);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.colorMode.getValue() == ColorMode.Custom);
    private final Setting<Boolean> Siderect = new Setting<Boolean>("Rect", true);
    private final Setting<Boolean> backGround = new Setting<Boolean>("BackGround", true);
    private final Setting<Boolean> bgSync = new Setting<Boolean>("Sync", Boolean.valueOf(false), v -> this.backGround.getValue());
    private final Setting<Integer> bgred = new Setting<Integer>("B-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.backGround.getValue());
    private final Setting<Integer> bggreen = new Setting<Integer>("B-Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.backGround.getValue());
    private final Setting<Integer> bgblue = new Setting<Integer>("B-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.backGround.getValue());
    private final Setting<Integer> bgalpha = new Setting<Integer>("B-Alpha", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.backGround.getValue());
    private static ArrayListHUD INSTANCE = new ArrayListHUD();
    private List<Modules> Map = new ArrayList<Modules>();
    private final Timer updateTimer = new Timer();
    private boolean needUpdate = false;
    private int progress = 0;
    private int pulseProgress = 0;

    public ArrayListHUD() {
        super("ArrayListRewrite", "Displays a customizable list of modules on the screen", Module.Category.CLIENT, true, false, false);
        this.register(this.listX);
        this.register(this.listY);
        this.register(this.animationTime);
        this.register(this.reverse);
        this.register(this.fps);
        this.register(this.onlyDrawn);
        this.register(this.onlyBind);
        this.register(this.animationY);
        this.register(this.colorMode);
        this.register(this.rainbowSpeed);
        this.register(this.saturation);
        this.register(this.pulseSpeed);
        this.register(this.rainbowDelay);
        this.register(this.Siderect);
        this.register(this.backGround);
        this.register(this.bgSync);
        this.register(this.space);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.bgred);
        this.register(this.bggreen);
        this.register(this.bgblue);
        this.register(this.bgalpha);
        this.register(this.globalColor);
        this.setInstance();
    }

    protected Color getColor() {
        if (this.globalColor.getValue().booleanValue()) {
            Color globalColor = Global.getGlobalColor();
            return new Color(globalColor.getRed(), globalColor.getGreen(), globalColor.getBlue());
        }
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    protected Color getBackGroundColor() {
        return new Color(this.bgred.getValue(), this.bggreen.getValue(), this.bgblue.getValue(), this.bgalpha.getValue());
    }

    public static ArrayListHUD getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ArrayListHUD();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @Override
    public void onLoad() {
        for (Module module : Vonware.moduleManager.getModules()) {
            this.Map.add(new Modules(module));
        }
    }

    @Override
    public void onLogin() {
        this.needUpdate = true;
    }

    @SubscribeEvent
    public void clientEvent(ClientEvent event) {
        if (!this.updateTimer.passedMs(5000L)) {
            return;
        }
        this.updateTimer.reset();
        this.needUpdate = true;
    }

    @Override
    public void onTick() {
        this.progress += this.rainbowSpeed.getValue().intValue();
        this.pulseProgress += this.pulseSpeed.getValue().intValue();
    }

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent event) {
        if (this.fps.getValue().booleanValue()) {
            return;
        }
        this.doRender();
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (!this.fps.getValue().booleanValue()) {
            return;
        }
        this.doRender();
    }

    private void doRender() {
        if (ArrayListHUD.fullNullCheck()) {
            return;
        }
        if (this.needUpdate) {
            this.Map = this.Map.stream().sorted((mod1, mod2) -> Integer.compare(Vonware.textManager.getStringWidth(mod2.module.getFullArrayString()), Vonware.textManager.getStringWidth(mod1.module.getFullArrayString()))).collect(Collectors.toList());
        }
        int lastY = this.listY.getValue();
        int counter = 20;
        for (Modules modules : this.Map) {
            int showX;
            int y;
            int x;
            double size;
            if (!modules.module.isDrawn() && this.onlyDrawn.getValue().booleanValue() || this.onlyBind.getValue().booleanValue() && modules.module.getBind().getKey() == -1) continue;
            modules.fade.setLength(this.animationTime.getValue().intValue());
            if (modules.module.isOn()) {
                modules.enable();
            } else {
                modules.disable();
            }
            modules.updateName();
            String displayString = modules.module.getFullArrayString();
            if (!this.reverse.getValue().booleanValue()) {
                if (modules.isEnabled) {
                    size = modules.fade.easeOutQuad();
                    x = (int)((double)Vonware.textManager.getStringWidth(displayString) * size);
                    y = modules.lastY = (int)((double)Vonware.textManager.getFontHeight2() * size);
                    modules.lastX = x;
                } else {
                    size = Math.abs(modules.fade.easeOutQuad() - 1.0);
                    x = (int)((double)modules.lastX * size);
                    y = (int)((double)modules.lastY * size);
                    if (size <= 0.0) {
                        continue;
                    }
                }
            } else if (modules.isEnabled) {
                size = Math.abs(modules.fade.easeOutQuad() - 1.0);
                x = (int)((double)Vonware.textManager.getStringWidth(displayString) * size);
                size = modules.fade.easeOutQuad();
                y = modules.lastY = (int)((double)Vonware.textManager.getFontHeight2() * size);
                modules.lastX = x;
            } else {
                size = modules.fade.easeOutQuad();
                x = (int)((double)Vonware.textManager.getStringWidth(displayString) * size) + modules.lastX;
                size = Math.abs(modules.fade.easeOutQuad() - 1.0);
                y = (int)((double)modules.lastY * size);
                if (size <= 0.0 || x >= Vonware.textManager.getStringWidth(displayString)) continue;
            }
            x += (int)(20.0 * Math.abs(modules.change.easeOutQuad() - 1.0));
            ++counter;
            if (!this.reverse.getValue().booleanValue()) {
                showX = Vonware.textManager.scaledWidth - x - this.listX.getValue() - (this.Siderect.getValue() != false ? 2 : 0);
                if (this.backGround.getValue().booleanValue()) {
                    RenderUtil.drawRect(showX, lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) - 1, (float)Vonware.textManager.scaledWidth - (float)this.listX.getValue().intValue(), lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) + Vonware.textManager.getFontHeight2() - 1, this.bgSync.getValue() != false ? ColorUtil.injectAlpha(this.getColor(counter), this.getColor().getAlpha()) : this.getBackGroundColor().getRGB());
                }
                if (this.Siderect.getValue().booleanValue()) {
                    RenderUtil.drawRect(Vonware.textManager.scaledWidth - this.listX.getValue() - 1, lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) - 1, Vonware.textManager.scaledWidth - this.listX.getValue(), lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) + Vonware.textManager.getFontHeight2(), this.getColor(counter));
                }
            } else {
                showX = -x + this.listX.getValue() + (this.Siderect.getValue() != false ? 2 : 0);
                if (this.Siderect.getValue().booleanValue()) {
                    RenderUtil.drawRect(this.listX.getValue().intValue(), lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) - 1, this.listX.getValue() + 1, lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) + Vonware.textManager.getFontHeight2() - 1, this.getColor(counter));
                }
                if (this.backGround.getValue().booleanValue()) {
                    RenderUtil.drawRect(this.listX.getValue().intValue(), lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) - 1, Math.abs(x - Vonware.textManager.getStringWidth(displayString)) + (this.Siderect.getValue() != false ? 2 : 0), lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0) + Vonware.textManager.getFontHeight2() - 1, this.bgSync.getValue() != false ? ColorUtil.injectAlpha(this.getColor(counter), this.getBackGroundColor().getAlpha()) : this.getBackGroundColor().getRGB());
                }
            }
            Vonware.textManager.drawString(displayString, showX, lastY - (this.animationY.getValue() != false ? Math.abs(y - Vonware.textManager.getFontHeight2()) : 0), this.getColor(counter), true);
            lastY += y;
        }
    }

    private int getColor(int counter) {
        if (this.colorMode.getValue() != ColorMode.Custom) {
            return this.rainbow(counter).getRGB();
        }
        return this.getColor().getRGB();
    }

    private Color rainbow(int delay) {
        double rainbowState = Math.ceil((double)(this.progress + delay * this.rainbowDelay.getValue()) / 20.0);
        if (this.colorMode.getValue() == ColorMode.Pulse) {
            return this.pulseColor(this.getColor(), delay);
        }
        if (this.colorMode.getValue() == ColorMode.Rainbow) {
            return Color.getHSBColor((float)(rainbowState % 360.0 / 360.0), this.saturation.getValue().floatValue() / 255.0f, 1.0f);
        }
        return this.pulseColor(Color.getHSBColor((float)(rainbowState % 360.0 / 360.0), this.saturation.getValue().floatValue() / 255.0f, 1.0f), delay);
    }

    private Color pulseColor(Color color, int index) {
        float[] hsb = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsb);
        float brightness = Math.abs(((float)((long)this.pulseProgress % 2000L) / Float.intBitsToFloat(Float.floatToIntBits(0.0013786979f) ^ 0x7ECEB56D) + (float)index / 14.0f * Float.intBitsToFloat(Float.floatToIntBits(0.09192204f) ^ 0x7DBC419F)) % Float.intBitsToFloat(Float.floatToIntBits(0.7858098f) ^ 0x7F492AD5) - Float.intBitsToFloat(Float.floatToIntBits(6.46708f) ^ 0x7F4EF252));
        brightness = Float.intBitsToFloat(Float.floatToIntBits(18.996923f) ^ 0x7E97F9B3) + Float.intBitsToFloat(Float.floatToIntBits(2.7958195f) ^ 0x7F32EEB5) * brightness;
        hsb[2] = brightness % Float.intBitsToFloat(Float.floatToIntBits(0.8992331f) ^ 0x7F663424);
        return new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
    }

    private static enum ColorMode {
        Custom,
        Pulse,
        Rainbow,
        PulseRainbow;

    }

    public static class Modules {
        public final SlideUtil fade;
        public final SlideUtil change;
        public boolean isEnabled = false;
        public final Module module;
        public int lastX = 0;
        public int lastY = 0;
        public String lastName;

        public Modules(Module module) {
            this.module = module;
            this.fade = new SlideUtil(500L);
            this.change = new SlideUtil(200L);
            this.lastName = module.getArrayListInfo();
        }

        public void enable() {
            if (this.isEnabled) {
                return;
            }
            this.isEnabled = true;
            this.fade.reset();
        }

        public void disable() {
            if (!this.isEnabled) {
                return;
            }
            this.isEnabled = false;
            this.fade.reset();
        }

        public void updateName() {
            String currentName = this.module.getArrayListInfo();
            if (!this.lastName.equals(currentName)) {
                this.lastName = currentName;
                this.change.reset();
            }
        }
    }
}
