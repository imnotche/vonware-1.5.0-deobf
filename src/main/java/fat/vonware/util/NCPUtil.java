package fat.vonware.util;

import fat.vonware.Vonware;
import fat.vonware.mixin.mixins.accessor.IPlayerControllerMP;
import fat.vonware.util.Util;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.network.play.client.CPacketPlayer;

public class NCPUtil
implements Util {
    public static void PacketRotation(float[] angles) {
        NCPUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(angles[0], angles[1], NCPUtil.mc.player.onGround));
    }

    public static void VanillaRotation(float[] angles) {
        Vonware.rotationManager.setRotations(angles[0], angles[1]);
    }

    public static void SilentSwitch(int slot) {
        if (slot >= 0 && slot < 9 && NCPUtil.mc.player.inventory.currentItem != slot) {
            NCPUtil.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            NCPUtil.mc.player.inventory.currentItem = slot;
        }
    }

    public static void switchTo(int slot) {
        if (NCPUtil.mc.player.inventory.currentItem != slot && slot > -1 && slot < 9) {
            NCPUtil.mc.player.inventory.currentItem = slot;
            NCPUtil.syncItem();
        }
    }

    public static void recoverSlot(int originalSlot) {
        if (originalSlot >= 0 && originalSlot < 9 && NCPUtil.mc.player.inventory.currentItem != originalSlot) {
            NCPUtil.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(originalSlot));
            NCPUtil.mc.player.inventory.currentItem = originalSlot;
        }
    }

    public static void syncItem() {
        ((IPlayerControllerMP)NCPUtil.mc.playerController).syncItem();
    }

    public static void switchToAlt(int slot) {
        if (NCPUtil.mc.player.inventory.currentItem != (slot = NCPUtil.hotbarToInventory(slot)) && slot > 35 && slot < 45) {
            NCPUtil.mc.playerController.windowClick(0, slot, NCPUtil.mc.player.inventory.currentItem, ClickType.SWAP, (EntityPlayer)NCPUtil.mc.player);
        }
    }

    public static int hotbarToInventory(int slot) {
        if (slot == -2) {
            return 45;
        }
        if (slot > -1 && slot < 9) {
            return 36 + slot;
        }
        return slot;
    }
}
