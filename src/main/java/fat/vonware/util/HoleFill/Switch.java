package fat.vonware.util.HoleFill;

import fat.vonware.features.modules.combat.HoleFill;
import fat.vonware.mixin.mixins.accessor.IPlayerControllerMP;
import fat.vonware.util.Util;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketClickWindow;
import net.minecraft.network.play.client.CPacketHeldItemChange;

public class Switch
implements Util {
    private static ItemStack stackAlt = null;
    private static int lastSlot = -1;
    private static ItemStack stackAltNew = null;

    public static void doSwitch(int slot, HoleFill.SwitchMode type) {
        if (Switch.mc.player == null || Switch.mc.world == null) {
            return;
        }
        if (type == HoleFill.SwitchMode.Silent) {
            Switch.mc.player.inventory.currentItem = slot;
            ((IPlayerControllerMP)Switch.mc.playerController).syncItem();
            return;
        }
        if (type == HoleFill.SwitchMode.SilentPacket) {
            Switch.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            ((IPlayerControllerMP)Switch.mc.playerController).syncItem();
            return;
        }
        if (type == HoleFill.SwitchMode.Slot) {
            lastSlot = Switch.mc.player.inventory.currentItem;
            stackAlt = Switch.mc.player.getHeldItemMainhand();
            if (Switch.mc.player.inventory.currentItem != (slot = Switch.convert(slot)) && slot > 35 && slot < 45) {
                Switch.mc.playerController.windowClick(0, slot, Switch.mc.player.inventory.currentItem, ClickType.SWAP, (EntityPlayer)Switch.mc.player);
            }
            stackAltNew = Switch.mc.player.getHeldItemMainhand();
        }
    }

    public static void switchBackAlt(int slot) {
        short id = Switch.mc.player.openContainer.getNextTransactionID(Switch.mc.player.inventory);
        ItemStack fakeStack = new ItemStack(Items.END_CRYSTAL, 64);
        int newSlot = Switch.convert(slot);
        int altSlot = Switch.convert(lastSlot);
        Slot currentSlot = (Slot)Switch.mc.player.inventoryContainer.inventorySlots.get(altSlot);
        Slot swapSlot = (Slot)Switch.mc.player.inventoryContainer.inventorySlots.get(newSlot);
        Switch.mc.player.connection.sendPacket((Packet)new CPacketClickWindow(0, newSlot, Switch.mc.player.inventory.currentItem, ClickType.SWAP, fakeStack, id));
        currentSlot.putStack(stackAlt);
        swapSlot.putStack(stackAltNew);
    }

    public static int convert(int slot) {
        if (slot == -2) {
            return 45;
        }
        if (slot > -1 && slot < 9) {
            return 36 + slot;
        }
        return slot;
    }
}
