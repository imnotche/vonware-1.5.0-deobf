package fat.vonware.features.command.commands;

import fat.vonware.features.command.Command;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketChatMessage;

public class CoordsCommand
extends Command {
    public CoordsCommand() {
        super("coords", new String[]{"<playername>"});
    }

    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            Command.sendMessage("Please enter a player name");
            return;
        }
        CoordsCommand.mc.player.connection.sendPacket(new CPacketChatMessage("/msg " + args[0] + " My coordinates are X: " + Math.round(CoordsCommand.mc.player.posX) + " Y: " + Math.round(CoordsCommand.mc.player.posY) + " Z: " + Math.round(CoordsCommand.mc.player.posZ) + " in the " + (CoordsCommand.mc.player.dimension == 0 ? "OverWorld" : (CoordsCommand.mc.player.dimension == 1 ? "End" : (CoordsCommand.mc.player.dimension == -1 ? "Nether" : "failed to detect dimension")))));
    }
}
