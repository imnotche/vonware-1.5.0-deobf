package fat.vonware.features.modules.misc;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class AutoEat2
extends Module {
    private final Setting<Mode> mode = new Setting<Mode>("Mode", Mode.Health);
    private final Setting<Integer> food = new Setting<Integer>("Food", Integer.valueOf(10), Integer.valueOf(1), Integer.valueOf(20), v -> this.mode.getValue() == Mode.Food);
    private final Setting<Boolean> goldenApple = new Setting<Boolean>("Only Gapples", Boolean.valueOf(false), v -> this.mode.getValue() == Mode.Health);
    private final Setting<Integer> health = new Setting<Integer>("Health", Integer.valueOf(20), Integer.valueOf(1), Integer.valueOf(36), v -> this.mode.getValue() == Mode.Health);
    private boolean isToEat;
    private boolean isReturned;
    private int oldSlot;
    private int newSlot;

    public AutoEat2() {
        super("AutoEat", "Find an food in hot bar if is hunger and automatically eat.", Module.Category.MISC, true, false, false);
        this.register(this.mode);
        this.register(this.food);
        this.register(this.goldenApple);
        this.register(this.health);
    }

    @Override
    public void onTick() {
        if (AutoEat2.fullNullCheck()) {
            return;
        }
        if (AutoEat2.mc.player.isCreative()) {
            return;
        }
        if (this.isToEat) {
            Item item;
            boolean flagM;
            boolean flagO = this.newSlot == 40;
            boolean bl = flagM = this.newSlot != 40;
            if (this.mode.getValue() == Mode.Health && !this.goldenApple.getValue().booleanValue() && AutoEat2.mc.player.getFoodStats().getFoodLevel() == 20) {
                this.isToEat = false;
            }
            this.isReturned = true;
            if (!flagO) {
                item = AutoEat2.mc.player.inventory.getStackInSlot(this.newSlot).getItem();
                if (this.doAccept(item)) {
                    AutoEat2.mc.player.inventory.currentItem = this.newSlot;
                    this.doEat();
                } else {
                    this.newSlot = this.findFoodSlot();
                    boolean bl2 = this.isToEat = this.newSlot == -1;
                }
            }
            if (!flagM) {
                item = AutoEat2.mc.player.inventory.getStackInSlot(this.newSlot).getItem();
                if (this.doAccept(item)) {
                    this.doEat();
                } else {
                    this.newSlot = this.findFoodSlot();
                    this.isToEat = this.newSlot == -1;
                }
            }
        } else if (this.isReturned) {
            AutoEat2.mc.gameSettings.keyBindUseItem.pressed = false;
            AutoEat2.mc.player.inventory.currentItem = this.oldSlot;
            this.isReturned = false;
        } else {
            this.oldSlot = AutoEat2.mc.player.inventory.currentItem;
        }
        int slot = this.findFoodSlot();
        if (slot != -1) {
            Item item = AutoEat2.mc.player.inventory.getStackInSlot(slot).getItem();
            switch (this.mode.getValue()) {
                case Health: {
                    this.isToEat = AutoEat2.mc.player.getHealth() <= (float)this.health.getValue().intValue() && (AutoEat2.mc.player.getFoodStats().getFoodLevel() != 20 || this.goldenApple.getValue() != false);
                    break;
                }
                case Food: {
                    this.isToEat = AutoEat2.mc.player.getFoodStats().getFoodLevel() <= this.food.getValue();
                }
            }
        }
    }

    public void doEat() {
        EnumHand hand = this.doAccept(AutoEat2.mc.player.getHeldItemOffhand().getItem()) ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
        AutoEat2.mc.gameSettings.keyBindUseItem.pressed = true;
        AutoEat2.mc.playerController.processRightClick((EntityPlayer)AutoEat2.mc.player, (World)AutoEat2.mc.world, hand);
    }

    public int findFoodSlot() {
        int slot = -1;
        if (this.doAccept(AutoEat2.mc.player.getHeldItemOffhand().getItem())) {
            return 40;
        }
        for (int i = 0; i < 9; ++i) {
            Item items = AutoEat2.mc.player.inventory.getStackInSlot(i).getItem();
            if (!this.doAccept(items)) continue;
            slot = i;
            break;
        }
        return slot;
    }

    public boolean doAccept(Item item) {
        boolean isAccepted = false;
        if (item == Items.GOLDEN_APPLE && this.goldenApple.getValue().booleanValue()) {
            isAccepted = true;
        } else if (item instanceof ItemFood && !this.goldenApple.getValue().booleanValue() && (item != Items.CHORUS_FRUIT || item != Items.ROTTEN_FLESH || item != Items.POISONOUS_POTATO || item != Items.SPIDER_EYE)) {
            isAccepted = true;
        }
        return isAccepted;
    }

    public static enum Mode {
        Health,
        Food;

    }
}
