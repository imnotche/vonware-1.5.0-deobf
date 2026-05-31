package fat.vonware.features.modules.misc;

import fat.vonware.Vonware;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.MathUtil;
import java.util.HashMap;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CoordsReply
extends Module {
    private final Setting<Boolean> coords = new Setting<Boolean>("CoordReply", true);
    private final Setting<Integer> maxDistance = new Setting<Integer>("MaxDistance", 1000, 0, 10000);
    private final Setting<Boolean> simpleReply = new Setting<Boolean>("Simple", false);

    public CoordsReply() {
        super("CoordsReply", "auto reply rbh", Module.Category.MISC, true, false, false);
        this.register(this.coords);
        this.register(this.maxDistance);
        this.register(this.simpleReply);
    }

    @SubscribeEvent
    public void onPacketReceive(PacketEvent.Receive e) {
        SPacketChat p;
        String unformatted;
        if (CoordsReply.fullNullCheck() || this.isDisabled()) {
            return;
        }
        if (e.getPacket() instanceof SPacketChat && ((unformatted = (p = (SPacketChat)e.getPacket()).getChatComponent().getUnformattedText()).contains("says: ") || unformatted.contains("whispers: "))) {
            String ign = unformatted.split(" ")[0];
            if (CoordsReply.mc.player.getName().equals(ign) || !Vonware.friendManager.isFriend(ign) || MathUtil.getDistance(CoordsReply.mc.player.posX, CoordsReply.mc.player.posY, CoordsReply.mc.player.posZ) > (double)this.maxDistance.getValue().intValue()) {
                return;
            }
            String msg = unformatted.toLowerCase();
            if (msg.contains("my coordinates are")) {
                return;
            }
            if (this.coords.getValue().booleanValue() && msg.matches(".*(cord|coord|coords|cords|wya|where are u|where are you|where r u|where ru).*") && !msg.matches(".*(discord|record).*")) {
                int x = (int)CoordsReply.mc.player.posX;
                int y = (int)CoordsReply.mc.player.posY;
                int z = (int)CoordsReply.mc.player.posZ;
                String dimension = this.getDimensionName(CoordsReply.mc.player.dimension);
                if (this.simpleReply.getValue().booleanValue()) {
                    CoordsReply.mc.player.sendChatMessage("/msg " + ign + " <Coords> " + x + ", " + y + ", " + z + " in the " + dimension);
                } else {
                    CoordsReply.mc.player.sendChatMessage("/msg " + ign + " My coordinates are X: " + x + " Y: " + y + " Z: " + z + " in the " + dimension);
                }
            }
        }
    }

    private String getDimensionName(int dimensionId) {
        HashMap<Integer, String> dimensionMap = new HashMap<Integer, String>();
        dimensionMap.put(0, "OverWorld");
        dimensionMap.put(1, "End");
        dimensionMap.put(-1, "Nether");
        return dimensionMap.getOrDefault(dimensionId, "failed to detect dimension");
    }
}
