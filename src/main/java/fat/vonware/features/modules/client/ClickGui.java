package fat.vonware.features.modules.client;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.ClientEvent;
import fat.vonware.event.events.KeyPressedEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.gui.VonwareGui;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Bind;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.Util;
import java.awt.Color;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenOptionsSounds;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public class ClickGui
extends Module {
    private static ClickGui INSTANCE = new ClickGui();
    public Setting<String> prefix = new Setting<String>("Prefix", ",");
    public Setting<Boolean> guiMove = new Setting<Boolean>("GuiMove", true);
    private static KeyBinding[] keys = new KeyBinding[]{ClickGui.mc.gameSettings.keyBindForward, ClickGui.mc.gameSettings.keyBindBack, ClickGui.mc.gameSettings.keyBindLeft, ClickGui.mc.gameSettings.keyBindRight, ClickGui.mc.gameSettings.keyBindJump, ClickGui.mc.gameSettings.keyBindSprint};
    public Setting<Boolean> customFov = new Setting<Boolean>("CustomFov", false);
    public Setting<Boolean> globalBackground = new Setting<Boolean>("Global BG", true);
    public Setting<Float> fov = new Setting<Float>("Fov", Float.valueOf(150.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), v -> this.customFov.getValue());
    public Setting<Integer> red = new Setting<Integer>("Red", 179, 0, 255);
    public Setting<Integer> green = new Setting<Integer>("Green", 220, 0, 255);
    public Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    public Setting<Integer> hoverAlpha = new Setting<Integer>("Alpha", 180, 0, 255);
    public Setting<Integer> bgred = new Setting<Integer>("BG-Red", Integer.valueOf(179), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalBackground.getValue() == false);
    public Setting<Integer> bggreen = new Setting<Integer>("BG-Green", Integer.valueOf(220), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalBackground.getValue() == false);
    public Setting<Integer> bgblue = new Setting<Integer>("BG-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalBackground.getValue() == false);
    public Setting<Integer> bgalpha = new Setting<Integer>("BG-Alpha", 60, 0, 255);
    public Setting<Integer> alpha = new Setting<Integer>("HoverAlpha", 102, 0, 255);
    public Setting<Boolean> rainbow = new Setting<Boolean>("Rainbow", false);
    public Setting<rainbowMode> rainbowModeHud = new Setting<rainbowMode>("HRainbowMode", rainbowMode.Static, v -> this.rainbow.getValue());
    public Setting<rainbowModeArray> rainbowModeA = new Setting<rainbowModeArray>("ARainbowMode", rainbowModeArray.Static, v -> this.rainbow.getValue());
    public Setting<Integer> rainbowHue = new Setting<Integer>("Delay", Integer.valueOf(240), Integer.valueOf(0), Integer.valueOf(600), v -> this.rainbow.getValue());
    public Setting<Float> rainbowBrightness = new Setting<Float>("Brightness ", Float.valueOf(150.0f), Float.valueOf(1.0f), Float.valueOf(255.0f), v -> this.rainbow.getValue());
    public Setting<Float> rainbowSaturation = new Setting<Float>("Saturation", Float.valueOf(150.0f), Float.valueOf(1.0f), Float.valueOf(255.0f), v -> this.rainbow.getValue());
    private VonwareGui click;
    public Setting<Mode> particleMode = new Setting<Mode>("Particle", Mode.None);
    public Setting<Integer> pSpeed = new Setting<Integer>("Particle Speed", Integer.valueOf(8), Integer.valueOf(1), Integer.valueOf(15), v -> this.particleMode.getValue() == Mode.Normal);
    public Setting<Integer> pRed = new Setting<Integer>("Particle Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.particleMode.getValue() == Mode.Normal);
    public Setting<Integer> pGreen = new Setting<Integer>("Particle Green", Integer.valueOf(160), Integer.valueOf(0), Integer.valueOf(255), v -> this.particleMode.getValue() == Mode.Normal);
    public Setting<Integer> pBlue = new Setting<Integer>("Particle Blue", Integer.valueOf(96), Integer.valueOf(0), Integer.valueOf(255), v -> this.particleMode.getValue() == Mode.Normal);
    public Setting<Integer> pAlpha = new Setting<Integer>("Particle Alpha", Integer.valueOf(195), Integer.valueOf(0), Integer.valueOf(255), v -> this.particleMode.getValue() == Mode.Normal);
    public final Setting<Integer> height = new Setting<Integer>("ButtonHeight", 4, 1, 5);

    public ClickGui() {
        super("ClickGui", "Opens the ClickGui", Module.Category.CLIENT, true, false, false);
        this.register(this.prefix);
        this.register(this.guiMove);
        this.register(this.customFov);
        this.register(this.fov);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.hoverAlpha);
        this.register(this.bgred);
        this.register(this.bggreen);
        this.register(this.bgblue);
        this.register(this.bgalpha);
        this.register(this.alpha);
        this.register(this.rainbow);
        this.register(this.rainbowModeHud);
        this.register(this.rainbowModeA);
        this.register(this.rainbowHue);
        this.register(this.rainbowBrightness);
        this.register(this.rainbowSaturation);
        this.register(this.particleMode);
        this.register(this.pSpeed);
        this.register(this.pRed);
        this.register(this.pGreen);
        this.register(this.pBlue);
        this.register(this.pAlpha);
        this.register(this.globalBackground);
        this.setInstance();
        this.bind.setValue(new Bind(38));
    }

    public static ClickGui getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ClickGui();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onKeyEvent(KeyPressedEvent event) {
        if (this.guiMove.getValue().booleanValue() && event.getStage() == 0 && !(ClickGui.mc.currentScreen instanceof GuiChat)) {
            event.info = event.pressed;
        }
    }

    @Override
    public void onUpdate() {
        block3: {
            block4: {
                if (this.customFov.getValue().booleanValue()) {
                    ClickGui.mc.gameSettings.setOptionFloatValue(GameSettings.Options.FOV, this.fov.getValue().floatValue());
                }
                if (!this.guiMove.getValue().booleanValue()) break block3;
                if (!(ClickGui.mc.currentScreen instanceof GuiOptions) && !(ClickGui.mc.currentScreen instanceof GuiVideoSettings) && !(ClickGui.mc.currentScreen instanceof GuiScreenOptionsSounds) && !(ClickGui.mc.currentScreen instanceof GuiContainer) && !(ClickGui.mc.currentScreen instanceof GuiIngameMenu) && !(ClickGui.mc.currentScreen instanceof VonwareGui)) break block4;
                for (KeyBinding bind : keys) {
                    KeyBinding.setKeyBindState((int)bind.getKeyCode(), (boolean)Keyboard.isKeyDown((int)bind.getKeyCode()));
                }
                break block3;
            }
            if (ClickGui.mc.currentScreen != null) break block3;
            for (KeyBinding bind : keys) {
                if (Keyboard.isKeyDown((int)bind.getKeyCode())) continue;
                KeyBinding.setKeyBindState((int)bind.getKeyCode(), (boolean)false);
            }
        }
    }

    @SubscribeEvent
    public void onSettingChange(ClientEvent event) {
        if (event.getStage() == 2 && event.getSetting().getFeature().equals(this)) {
            if (event.getSetting().equals(this.prefix)) {
                Vonware.commandManager.setPrefix(this.prefix.getPlannedValue());
                Command.sendMessage("Prefix set to " + ChatFormatting.DARK_GRAY + Vonware.commandManager.getPrefix());
            }
            Vonware.colorManager.setColor(this.red.getPlannedValue(), this.green.getPlannedValue(), this.blue.getPlannedValue(), this.hoverAlpha.getPlannedValue());
        }
    }

    public Color getGuiColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue());
    }

    public Color getGuiBackgroundColor() {
        if (this.globalBackground.getValue().booleanValue()) {
            Color globalColor = Global.getGlobalColor();
            return ColorUtil.changeAlpha(globalColor, this.bgalpha.getValue());
        }
        return new Color(this.bgred.getValue(), this.bggreen.getValue(), this.bgblue.getValue(), this.bgalpha.getValue());
    }

    @Override
    public void onEnable() {
        Util.mc.displayGuiScreen((GuiScreen)new VonwareGui(false));
    }

    @Override
    public void onLoad() {
        Vonware.colorManager.setColor(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.hoverAlpha.getValue());
        Vonware.commandManager.setPrefix(this.prefix.getValue());
    }

    @Override
    public void onTick() {
        if (!(ClickGui.mc.currentScreen instanceof VonwareGui)) {
            this.disable();
        }
    }

    public int getButtonHeight() {
        return 11 + this.height.getValue();
    }

    public static enum rainbowMode {
        Static,
        Sideway;

    }

    public static enum Mode {
        Normal,
        Snowing,
        None;

    }

    public static enum rainbowModeArray {
        Static,
        Up;

    }
}
