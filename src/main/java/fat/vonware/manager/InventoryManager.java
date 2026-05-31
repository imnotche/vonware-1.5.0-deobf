package fat.vonware.manager;

import fat.vonware.event.events.PacketEvent;
import fat.vonware.util.Util;
import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class InventoryManager
implements Util {
    private int serverSlot = -1;

    public void syncSlot() {
        if (this.serverSlot != InventoryManager.mc.player.inventory.currentItem) {
            InventoryManager.mc.player.inventory.currentItem = this.serverSlot;
        }
    }

    public int searchSlot(Class<? extends Item> class_, InventoryRegion inventoryRegion) {
        int n = -1;
        for (int i = inventoryRegion.getStart(); i <= inventoryRegion.getBound(); ++i) {
            if (!class_.isInstance(InventoryManager.mc.player.inventory.getStackInSlot(i).getItem())) continue;
            n = i;
            break;
        }
        return n;
    }

    @SubscribeEvent
    public void onPacketSend(PacketEvent.Send send) {
        if (send.getPacket() instanceof CPacketHeldItemChange) {
            if (!InventoryPlayer.isHotbar((int)((CPacketHeldItemChange)send.getPacket()).getSlotId())) {
                send.setCanceled(true);
                return;
            }
            this.serverSlot = ((CPacketHeldItemChange)send.getPacket()).getSlotId();
        }
    }

    public int searchSlot(Item item, InventoryRegion inventoryRegion) {
        int n = -1;
        for (int i = inventoryRegion.getStart(); i < inventoryRegion.getBound(); ++i) {
            if (!InventoryManager.mc.player.inventory.getStackInSlot(i).getItem().equals(item)) continue;
            n = i;
            break;
        }
        return n;
    }

    public int searchSlot(Block[] arrblock, InventoryRegion inventoryRegion) {
        int n = -1;
        block0: for (int i = inventoryRegion.getStart(); i < inventoryRegion.getBound(); ++i) {
            for (Block block : arrblock) {
                if (n != -1 || !InventoryManager.mc.player.inventory.getStackInSlot(i).getItem().equals(Item.getItemFromBlock((Block)block))) continue;
                n = i;
                continue block0;
            }
        }
        return n;
    }

    public int getServerSlot() {
        return this.serverSlot;
    }

    public static enum Switch {
        NORMAL,
        PACKET,
        NONE;

    }

    public static enum InventoryRegion {
        INVENTORY(0, 45),
        HOTBAR(0, 8),
        CRAFTING(80, 83),
        ARMOR(100, 103);

        private final int start;
        private final int bound;

        private InventoryRegion(int n2, int n3) {
            this.start = n2;
            this.bound = n3;
        }

        public int getBound() {
            return this.bound;
        }

        public int getStart() {
            return this.start;
        }
    }
}
