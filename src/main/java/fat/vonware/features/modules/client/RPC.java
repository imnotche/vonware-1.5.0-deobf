package fat.vonware.features.modules.client;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.DiscordPresence;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class RPC
extends Module {
    public static RPC INSTANCE;
    public Setting<Mode> mode = new Setting<Mode>("RPC Mode", Mode.CARTEL);
    public Setting<Boolean> showserverip = new Setting<Boolean>("Show IP", true);
    public Setting<Boolean> showusername = new Setting<Boolean>("Show User", true);

    public RPC() {
        super("DiscordRPC", "Discord", Module.Category.CLIENT, false, false, false);
        this.register(this.mode);
        this.register(this.showserverip);
        this.register(this.showusername);
        this.enabled.setValue(false);
        this.drawn.setValue(false);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        DiscordPresence.start();
        Command.sendSilentMessage(ChatFormatting.GRAY + "DiscordRPC Started");
    }

    @Override
    public void onDisable() {
        DiscordPresence.stop();
        Command.sendSilentMessage(ChatFormatting.GRAY + "DiscordRPC Stopped");
    }

    public static enum Mode {
        CARTEL,
        VONWARE,
        DotGod;

    }
}
