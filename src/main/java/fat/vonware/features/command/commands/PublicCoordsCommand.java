package fat.vonware.features.command.commands;

import fat.vonware.features.command.Command;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketChatMessage;

public class PublicCoordsCommand
extends Command {
    public PublicCoordsCommand() {
        super("pcoords", new String[0]);
    }

    @Override
    public void execute(String[] args) {
        PublicCoordsCommand.mc.player.connection.sendPacket((Packet)new CPacketChatMessage("<Coordinates> X: " + Math.round(PublicCoordsCommand.mc.player.posX) + " Y: " + Math.round(PublicCoordsCommand.mc.player.posY) + " Z: " + Math.round(PublicCoordsCommand.mc.player.posZ) + " in the " + (PublicCoordsCommand.mc.player.dimension == 0 ? "OverWorld" : (PublicCoordsCommand.mc.player.dimension == 1 ? "End" : (PublicCoordsCommand.mc.player.dimension == -1 ? "Nether" : "failed to detect dimension")))));
    }
}
