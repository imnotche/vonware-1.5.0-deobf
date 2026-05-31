package fat.vonware.features.modules.player;

import fat.vonware.features.modules.Module;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemElytra;
import net.minecraft.item.ItemStack;

public class ChestSwap
extends Module {
    public ChestSwap() {
        super("ChestSwap", "Automatically swaps out chest armor with the best available armor or Elytra", Module.Category.PLAYER, true, false, false);
    }

    @Override
    public void onEnable() {
        if (ChestSwap.mc.player == null || ChestSwap.mc.world == null) {
            return;
        }
        ItemStack currentChestplate = ChestSwap.mc.player.inventoryContainer.getSlot(6).getStack();
        if (currentChestplate.isEmpty()) {
            int chestItemSlot = this.findChestItem(true);
            if (chestItemSlot != -1) {
                this.swapItem(chestItemSlot);
            }
        } else {
            int chestItemSlot = this.findChestItem(currentChestplate.getItem() instanceof ItemArmor);
            if (chestItemSlot != -1) {
                this.swapItem(chestItemSlot);
            }
        }
        this.toggle();
    }

    private void swapItem(int slot) {
        if (slot == -1) {
            return;
        }
        ChestSwap.mc.playerController.windowClick(ChestSwap.mc.player.inventoryContainer.windowId, slot, 0, ClickType.PICKUP, (EntityPlayer)ChestSwap.mc.player);
        ChestSwap.mc.playerController.windowClick(ChestSwap.mc.player.inventoryContainer.windowId, 6, 0, ClickType.PICKUP, (EntityPlayer)ChestSwap.mc.player);
        ChestSwap.mc.playerController.windowClick(ChestSwap.mc.player.inventoryContainer.windowId, slot, 0, ClickType.PICKUP, (EntityPlayer)ChestSwap.mc.player);
        ChestSwap.mc.playerController.updateController();
    }

    private int findChestItem(boolean preferElytra) {
        int bestSlot = -1;
        float highestProtection = 0.0f;
        for (int i = 0; i < ChestSwap.mc.player.inventoryContainer.getInventory().size(); ++i) {
            ItemStack stack;
            if (this.isIrrelevantSlot(i) || (stack = (ItemStack)ChestSwap.mc.player.inventoryContainer.getInventory().get(i)).isEmpty() || stack.getItem() == Items.AIR) continue;
            if (stack.getItem() instanceof ItemArmor) {
                float protection;
                ItemArmor armor = (ItemArmor)stack.getItem();
                if (armor.armorType != EntityEquipmentSlot.CHEST || !((protection = this.calculateProtection(armor, stack)) > highestProtection) || EnchantmentHelper.hasBindingCurse((ItemStack)stack)) continue;
                highestProtection = protection;
                bestSlot = i;
                continue;
            }
            if (!preferElytra || !(stack.getItem() instanceof ItemElytra)) continue;
            return i;
        }
        return bestSlot;
    }

    private boolean isIrrelevantSlot(int slot) {
        return slot == 0 || slot == 5 || slot == 6 || slot == 7 || slot == 8;
    }

    private float calculateProtection(ItemArmor armor, ItemStack stack) {
        float baseProtection = armor.damageReduceAmount;
        int protectionLevel = EnchantmentHelper.getEnchantmentLevel((Enchantment)Enchantments.PROTECTION, (ItemStack)stack);
        return baseProtection + (float)protectionLevel;
    }
}
