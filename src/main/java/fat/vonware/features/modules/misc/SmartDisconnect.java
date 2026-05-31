package fat.vonware.features.modules.misc;

import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class SmartDisconnect
extends Module {
    public Setting<Integer> timeout = this.register(new Setting<Integer>("Timeout", 3000, 0, 30000));
    private long last = Long.MAX_VALUE;

    public SmartDisconnect() {
        super("SmartDisconnect", "epic auto jqq but with a taste of passcode's ping", Module.Category.MISC, true, false, false);
    }

    @Override
    public void onTick() {
        if (mc.getConnection() != null && System.currentTimeMillis() - this.last >= (long)this.timeout.getValue().intValue()) {
            mc.getConnection().getNetworkManager().closeChannel((ITextComponent)new TextComponentString("[SmartDisconnect] " + Minecraft.getMinecraft().getCurrentServerData().serverIP + " Has not replied for " + this.timeout.getValue() + "ms."));
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketEvent.Receive event) {
        this.last = System.currentTimeMillis();
    }
}
