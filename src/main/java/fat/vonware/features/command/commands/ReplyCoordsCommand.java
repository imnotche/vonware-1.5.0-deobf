package fat.vonware.features.command.commands;

import fat.vonware.features.command.Command;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketChatMessage;

public class ReplyCoordsCommand
extends Command {
    public ReplyCoordsCommand() {
        super("rcoords", new String[0]);
    }

    @Override
    public void execute(String[] args) {
        ReplyCoordsCommand.mc.player.connection.sendPacket((Packet)new CPacketChatMessage("/r <Coordinates> X: " + Math.round(ReplyCoordsCommand.mc.player.posX) + " Y: " + Math.round(ReplyCoordsCommand.mc.player.posY) + " Z: " + Math.round(ReplyCoordsCommand.mc.player.posZ) + " in the " + (ReplyCoordsCommand.mc.player.dimension == 0 ? "OverWorld" : (ReplyCoordsCommand.mc.player.dimension == 1 ? "End" : (ReplyCoordsCommand.mc.player.dimension == -1 ? "Nether" : "failed to detect dimension")))));
    }
}
