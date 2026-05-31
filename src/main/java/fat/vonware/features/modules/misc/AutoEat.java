package fat.vonware.features.modules.misc;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class AutoEat
extends Module {
    private final Setting<Integer> health = new Setting<Integer>("Health", 10, 1, 36);
    private final Setting<Boolean> equal = new Setting<Boolean>("Equal", false);
    private final Setting<Boolean> crystalSafety = new Setting<Boolean>("Safety", false);
    boolean eating;
    boolean underCrystalAttack;

    public AutoEat() {
        super("AutoEatTEST", "", Module.Category.MISC, true, false, false);
        this.register(this.health);
        this.register(this.equal);
        this.register(this.crystalSafety);
        this.eating = false;
        this.underCrystalAttack = false;
    }

    @Override
    public void onDisable() {
        this.stopEating();
    }

    @Override
    public void onTick() {
        if (AutoEat.fullNullCheck()) {
            return;
        }
        if (AutoEat.mc.player.isCreative()) {
            return;
        }
        if (EntityUtil.isDead((Entity)AutoEat.mc.player)) {
            if (this.eating) {
                this.stopEating();
            }
            return;
        }
        this.checkCrystalDamage();
        if (this.shouldEat()) {
            EnumHand hand = null;
            if ((this.underCrystalAttack || !(AutoEat.mc.player.getHeldItemMainhand().getItem() instanceof ItemSword)) && this.isValid(AutoEat.mc.player.getHeldItemMainhand())) {
                hand = EnumHand.MAIN_HAND;
            }
            if (hand == null && this.isValid(AutoEat.mc.player.getHeldItemOffhand())) {
                hand = EnumHand.OFF_HAND;
            }
            if (hand != null) {
                this.eat(hand);
            } else {
                int slot = this.findHotbarFood();
                if (slot != -1) {
                    AutoEat.mc.player.inventory.currentItem = slot;
                }
            }
        } else if (this.eating) {
            this.stopEating();
        }
    }

    private void checkCrystalDamage() {
        this.underCrystalAttack = this.crystalSafety.getValue() != false ? EntityUtil.isUnderCrystalAttack() : false;
    }

    private int findHotbarFood() {
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = AutoEat.mc.player.inventory.getStackInSlot(i);
            if (stack == ItemStack.EMPTY || !this.isValid(stack)) continue;
            return i;
        }
        return -1;
    }

    private boolean shouldEat() {
        if (this.equal.getValue().booleanValue()) {
            return AutoEat.mc.player.getHealth() + AutoEat.mc.player.getAbsorptionAmount() <= (float)this.health.getValue().intValue();
        }
        return AutoEat.mc.player.getHealth() + AutoEat.mc.player.getAbsorptionAmount() < (float)this.health.getValue().intValue();
    }

    private void eat(EnumHand hand) {
        if (!this.eating || !AutoEat.mc.player.isHandActive() || AutoEat.mc.player.getActiveHand() != hand) {
            KeyBinding.setKeyBindState((int)AutoEat.mc.gameSettings.keyBindUseItem.getKeyCode(), (boolean)true);
            AutoEat.mc.playerController.processRightClick((EntityPlayer)AutoEat.mc.player, (World)AutoEat.mc.world, hand);
        }
        this.eating = true;
    }

    private void stopEating() {
        KeyBinding.setKeyBindState((int)AutoEat.mc.gameSettings.keyBindUseItem.getKeyCode(), (boolean)false);
        this.eating = false;
    }

    private boolean isValid(ItemStack itemStack) {
        Item item = itemStack.getItem();
        return item instanceof ItemFood && item != Items.CHORUS_FRUIT && !this.isBadFood(itemStack, (ItemFood)item) && AutoEat.mc.player.canEat(item == Items.GOLDEN_APPLE);
    }

    private boolean isBadFood(ItemStack itemStack, ItemFood item) {
        return item == Items.ROTTEN_FLESH || item == Items.SPIDER_EYE || item == Items.POISONOUS_POTATO || item == Items.FISH && (itemStack.getMetadata() == 3 || itemStack.getMetadata() == 2);
    }
}
