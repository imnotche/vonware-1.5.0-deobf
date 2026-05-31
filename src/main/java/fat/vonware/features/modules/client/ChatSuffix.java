package fat.vonware.features.modules.client;

import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.network.play.client.CPacketChatMessage;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ChatSuffix
extends Module {
    public Setting<Mode> mode = new Setting<Mode>("Mode", Mode.Original);
    public String suffix;

    public ChatSuffix() {
        super("ChatSuffix", "suffix but chat", Module.Category.CLIENT, true, false, false);
        this.register(this.mode);
    }

    @Override
    public void onUpdate() {
        this.suffix = this.mode.getValue() == Mode.Original ? "\u23d0 \u2756 \uff36\u2661\u03b7\uff57\u15e9\u2c64\u03b5.\u1572\u0454\u03bd \u2756" : (this.mode.getValue() == Mode.Phobos ? "\u23d0 \u1d18\u029c\u1d0f\u0299\u1d0f\ua731" : (this.mode.getValue() == Mode.FakeDotGod ? "\u23d0 \uff24\uff4f\uff54\uff27\uff4f\uff44\uff0e\uff23\uff23" : (this.mode.getValue() == Mode.CartelCC ? "\u23d0 \u2102\u0e04\u0280\u01ac\u0454\u14aa.\uff43\uff43" : (this.mode.getValue() == Mode.TripleSix ? " \u23d0 \u1d1b\u0280\u026a\u1d29\u029f\u1d07\u0455\u026a\u0445" : (this.mode.getValue() == Mode.Catmi ? "| \u1d04\u1d00\u1d1b\u1d0d\u026a" : "\u2733\u039e\uff36\uff4f\uff4e\uff57\uff41\uff52\uff45.\u0432\uff45\u01ac\u023a\u039e\u2733")))));
    }

    @SubscribeEvent
    public void onPacketSend(PacketEvent.Send event) {
        if (event.getPacket() instanceof CPacketChatMessage) {
            String message = ((CPacketChatMessage)event.getPacket()).message;
            if (message.startsWith("/")) {
                return;
            }
            ((CPacketChatMessage)event.getPacket()).message = message + " " + this.suffix;
        }
    }

    public static enum Mode {
        Original,
        CartelCC,
        Phobos,
        FakeDotGod,
        TripleSix,
        Catmi,
        Beta;

    }
}
