package fat.vonware.features.modules.client;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.event.events.ClientEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.GraphicsEnvironment;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CustomFont
extends Module {
    private static CustomFont INSTANCE = new CustomFont();
    public Setting<String> fontName = new Setting<String>("FontName", "Verdana");
    public Setting<Boolean> antiAlias = new Setting<Boolean>("AntiAlias", true);
    public Setting<Boolean> fractionalMetrics = new Setting<Boolean>("Metrics", true);
    public Setting<Integer> fontSize = new Setting<Integer>("Size", 18, 12, 30);
    public Setting<Integer> fontStyle = new Setting<Integer>("Style", 0, 0, 3);
    private boolean reloadFont = false;

    public CustomFont() {
        super("CustomFont", "CustomFont for all of the clients text. Use the font command.", Module.Category.CLIENT, true, false, false);
        this.register(this.fontName);
        this.register(this.antiAlias);
        this.register(this.fractionalMetrics);
        this.register(this.fontSize);
        this.register(this.fontStyle);
        this.setInstance();
    }

    public static CustomFont getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new CustomFont();
        }
        return INSTANCE;
    }

    public static boolean checkFont(String font, boolean message) {
        String[] fonts;
        for (String s : fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (!message && s.equals(font)) {
                return true;
            }
            if (!message) continue;
            Command.sendMessage(s);
        }
        return false;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onSettingChange(ClientEvent event) {
        Setting setting;
        if (event.getStage() == 2 && (setting = event.getSetting()) != null && setting.getFeature().equals(this)) {
            if (setting.getName().equals("FontName") && !CustomFont.checkFont(setting.getPlannedValue().toString(), false)) {
                Command.sendMessage(ChatFormatting.RED + "That font doesnt exist.");
                event.setCanceled(true);
                return;
            }
            this.reloadFont = true;
        }
    }

    @Override
    public void onTick() {
        if (this.reloadFont) {
            Vonware.textManager.init(false);
            this.reloadFont = false;
        }
    }
}
