package fat.vonware.features.modules.client;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketChatMessage;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;

public class Manager
extends Module {
    private static Manager INSTANCE;
    public Setting<Notifier> notifier = new Setting<Notifier>("Command Notifier", Notifier.Vonware);
    public Setting<Boolean> friendNotifier = new Setting<Boolean>("Friend Notifier", false);
    public Setting<Boolean> gameTitleBoolean = new Setting<Boolean>("Game Title", false);
    public Setting<String> gameTitle = new Setting<String>("Cartel.cc", "cartel.cc", v -> this.gameTitleBoolean.getValue());

    public Manager() {
        super("Manager", "Change settings", Module.Category.CLIENT, true, false, true);
        this.register(this.notifier);
        this.register(this.friendNotifier);
        this.register(this.gameTitleBoolean);
        this.register(this.gameTitle);
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (this.gameTitleBoolean.getValue().booleanValue()) {
            Display.setTitle((String)this.gameTitle.getValue());
        }
    }

    public void alert(String name, boolean remove) {
        if (this.isEnabled() && this.friendNotifier.getValue().booleanValue() && mc.getConnection() != null) {
            String msg = remove ? "You've been Removed!" : "You've been Friended!";
            mc.getConnection().sendPacket((Packet)new CPacketChatMessage("/msg " + name + " " + msg));
        }
    }

    public static Manager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Manager();
        }
        return INSTANCE;
    }

    public static enum Notifier {
        Future,
        DotGod,
        Vonware,
        GhostMafiaClient,
        Cartel,
        CatmiFan;

    }
}
