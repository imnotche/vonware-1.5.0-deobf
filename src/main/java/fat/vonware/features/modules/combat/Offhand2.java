package fat.vonware.features.modules.combat;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.PositionUtil;
import fat.vonware.util.holeesp.HoleUtil;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

public class Offhand2
extends Module {
    public Setting<Boolean> swordGap = new Setting<Boolean>("SwordGap", false);
    public Setting<Boolean> gapOverride = new Setting<Boolean>("GapOverride", false);
    public Setting<Boolean> recursive = new Setting<Boolean>("Recursive", false);
    public Setting<Boolean> lethal = new Setting<Boolean>("Lethal", false);
    public Setting<Float> health = new Setting<Float>("Health", Float.valueOf(16.0f), Float.valueOf(1.0f), Float.valueOf(20.0f));
    public Setting<Float> holeHealth = new Setting<Float>("HoleHealth", Float.valueOf(12.0f), Float.valueOf(1.0f), Float.valueOf(20.0f));
    protected final Setting<OffhandMode> mode = new Setting<OffhandMode>("Mode", OffhandMode.TOTEMS);
    protected final Map<Item, Integer> lastSlots;
    protected boolean lookedUp;
    protected boolean gap;
    protected boolean fent;

    public Offhand2() {
        super("Lithium-Offhand", "", Module.Category.COMBAT, true, false, false);
        this.register(this.swordGap);
        this.register(this.gapOverride);
        this.register(this.recursive);
        this.register(this.lethal);
        this.register(this.health);
        this.register(this.holeHealth);
        this.register(this.mode);
        this.lastSlots = new HashMap<Item, Integer>();
        this.fent = false;
    }

    @Override
    public void onUpdate() {
        if (Offhand2.mc.player != null && InventoryUtil.validScreen()) {
            if (this.swordGap.getValue().booleanValue()) {
                this.gap = Offhand2.mc.gameSettings.keyBindUseItem.isKeyDown() && Offhand2.mc.player.getHeldItemMainhand().getItem() instanceof ItemSword;
            }
            Item item = this.getItem(this.gap);
            this.switchToItem(item);
        }
    }

    protected void switchToItem(Item item) {
        ItemStack drag = Offhand2.mc.player.inventory.getItemStack();
        Item dragItem = drag.getItem();
        Item offhandItem = Offhand2.mc.player.getHeldItemOffhand().getItem();
        if (offhandItem != item) {
            if (dragItem == item) {
                this.fent = true;
                InventoryUtil.clickLocked(-2, 45, dragItem, offhandItem);
                this.fent = false;
                this.lookedUp = false;
            } else {
                Integer last = this.lastSlots.get(item);
                int slot = last != null && InventoryUtil.get(last).getItem() == item ? last.intValue() : this.findItem(item);
                if (slot != -1 && slot != -2) {
                    this.lastSlots.put(item, slot);
                    this.lookedUp = false;
                    Item slotItem = InventoryUtil.get(slot).getItem();
                    this.fent = true;
                    InventoryUtil.clickLocked(-1, slot, null, slotItem);
                    this.fent = false;
                }
            }
        } else if (!drag.isEmpty() && !this.lookedUp) {
            Integer lastSlot = this.lastSlots.get(dragItem);
            if (lastSlot != null && InventoryUtil.get(lastSlot).isEmpty()) {
                this.fent = true;
                InventoryUtil.clickLocked(-2, lastSlot, dragItem, InventoryUtil.get(lastSlot).getItem());
                this.fent = false;
            } else {
                int slot2 = this.findEmpty();
                if (slot2 != -1 && slot2 != -2) {
                    this.lastSlots.put(dragItem, slot2);
                    InventoryUtil.clickLocked(-2, slot2, dragItem, InventoryUtil.get(slot2).getItem());
                }
            }
            this.lookedUp = true;
        }
    }

    private int findItem(Item item) {
        for (int i = 9; i < (this.recursive.getValue() != false ? 45 : 36); ++i) {
            if (InventoryUtil.get(i).getItem() != item) continue;
            return i;
        }
        return -1;
    }

    private int findEmpty() {
        if (Offhand2.mc.player.inventory.getItemStack().getItem() == Items.AIR) {
            return -2;
        }
        for (int i = 9; i < 45; ++i) {
            if (InventoryUtil.get(i).getItem() != Items.AIR) continue;
            return i;
        }
        return -1;
    }

    protected Item getItem(boolean gapple) {
        Item item = Items.TOTEM_OF_UNDYING;
        if (this.lethal.getValue().booleanValue() && (Offhand2.mc.player.fallDistance > 10.0f || Offhand2.mc.player.capabilities.isFlying)) {
            return item;
        }
        boolean inHole = HoleUtil.isHole(PositionUtil.getPosition());
        if (EntityUtil.getHealth((Entity)Offhand2.mc.player) >= this.getHealth(inHole, gapple, this.gapOverride.getValue())) {
            item = !gapple ? this.mode.getValue().getItem() : Items.GOLDEN_APPLE;
        }
        return item;
    }

    protected float getHealth(boolean safe, boolean gapple, boolean antigap) {
        return gapple ? (antigap ? 0.0f : (safe ? this.holeHealth.getValue().floatValue() : this.health.getValue().floatValue())) : (safe ? this.holeHealth.getValue().floatValue() : this.health.getValue().floatValue());
    }

    public static enum OffhandMode {
        TOTEMS(Items.TOTEM_OF_UNDYING),
        CRYSTALS(Items.END_CRYSTAL),
        GAPPLES(Items.GOLDEN_APPLE),
        BED(Items.BED),
        SHIELD(Items.SHIELD);

        private final Item item;

        private OffhandMode(Item item) {
            this.item = item;
        }

        public Item getItem() {
            return this.item;
        }
    }
}
