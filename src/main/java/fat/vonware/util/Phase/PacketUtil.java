package fat.vonware.util.Phase;

import fat.vonware.util.MovementUtil;
import fat.vonware.util.Util;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.server.SPacketDisconnect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

public class PacketUtil
implements Util {
    public static void send(Packet<?> packet) {
        NetHandlerPlayClient connection = mc.getConnection();
        if (connection != null) {
            connection.sendPacket(packet);
        }
    }

    public static void disconnect(String message) {
        if (mc.getConnection() != null) {
            mc.getConnection().handleDisconnect(new SPacketDisconnect((ITextComponent)new TextComponentString(message)));
        }
    }

    public static void swing() {
        PacketUtil.swing(EnumHand.MAIN_HAND);
    }

    public static void swing(EnumHand hand) {
        PacketUtil.send(new CPacketAnimation(hand));
    }

    public static void rotate(float[] rotations) {
        PacketUtil.rotate(rotations, PacketUtil.mc.player.onGround);
    }

    public static void rotate(float[] rotations, boolean ground) {
        boolean isMoving = MovementUtil.isMoving();
        CPacketPlayer.PositionRotation packet = isMoving ? new CPacketPlayer.PositionRotation(PacketUtil.mc.player.posX, PacketUtil.mc.player.posY, PacketUtil.mc.player.posZ, rotations[0], rotations[1], ground) : new CPacketPlayer.Rotation(rotations[0], rotations[1], ground);
        PacketUtil.send(packet);
    }
}
