package fat.vonware.features.modules.combat;

import fat.vonware.Vonware;
import fat.vonware.features.gui.VonwareGui;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.player.PacketXP;
import fat.vonware.features.setting.Bind;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.MathUtil;
import fat.vonware.util.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class AutoArmor
extends Module {
    private final Setting<Boolean> autoMend = new Setting<Boolean>("AutoMend", false);
    private final Setting<Integer> closestEnemy = new Setting<Integer>("EnemyRange", Integer.valueOf(8), Integer.valueOf(1), Integer.valueOf(20), v -> this.autoMend.getValue());
    private final Setting<Integer> helmetThreshold = new Setting<Integer>("Helmet%", Integer.valueOf(80), Integer.valueOf(1), Integer.valueOf(100), v -> this.autoMend.getValue());
    private final Setting<Integer> chestThreshold = new Setting<Integer>("Chest%", Integer.valueOf(80), Integer.valueOf(1), Integer.valueOf(100), v -> this.autoMend.getValue());
    private final Setting<Integer> legThreshold = new Setting<Integer>("Legs%", Integer.valueOf(80), Integer.valueOf(1), Integer.valueOf(100), v -> this.autoMend.getValue());
    private final Setting<Integer> bootsThreshold = new Setting<Integer>("Boots%", Integer.valueOf(80), Integer.valueOf(1), Integer.valueOf(100), v -> this.autoMend.getValue());
    private final Setting<Boolean> save = new Setting<Boolean>("Save", false);
    private final Setting<Integer> saveThreshold = new Setting<Integer>("Save%", Integer.valueOf(5), Integer.valueOf(1), Integer.valueOf(100), v -> this.save.getValue());
    private final Setting<Integer> delay = new Setting<Integer>("Delay", 50, 0, 500);
    private final Setting<Integer> actions = new Setting<Integer>("Actions", 3, 1, 12);
    private final Setting<Boolean> curse = new Setting<Boolean>("CurseOfBinding", false);
    private final Setting<Boolean> tps = new Setting<Boolean>("TpsSync", true);
    private final Setting<Boolean> updateController = new Setting<Boolean>("Update", true);
    private final Setting<Boolean> shiftClick = new Setting<Boolean>("ShiftClick", false);
    private final Setting<Bind> elytraBind = new Setting<Bind>("Elytra", new Bind(-1));
    private final Setting<Bind> noHelmBind = new Setting<Bind>("NoHelmet", new Bind(-1));
    private final Setting<Boolean> XCarry = new Setting<Boolean>("X-Carry", false);
    private final Timer timer;
    private final Timer elytraTimer;
    private final Queue<InventoryUtil.QueuedTask> queuedTaskList;
    private final List<Integer> doneSlots;
    private boolean elytraOn;
    private boolean helmOff;

    public AutoArmor() {
        super("AutoArmor", "Puts Armor on for you.", Module.Category.COMBAT, true, false, false);
        this.register(this.autoMend);
        this.register(this.closestEnemy);
        this.register(this.helmetThreshold);
        this.register(this.chestThreshold);
        this.register(this.legThreshold);
        this.register(this.bootsThreshold);
        this.register(this.save);
        this.register(this.saveThreshold);
        this.register(this.delay);
        this.register(this.actions);
        this.register(this.curse);
        this.register(this.tps);
        this.register(this.updateController);
        this.register(this.shiftClick);
        this.register(this.elytraBind);
        this.register(this.noHelmBind);
        this.register(this.XCarry);
        this.timer = new Timer();
        this.elytraTimer = new Timer();
        this.queuedTaskList = new ConcurrentLinkedQueue<InventoryUtil.QueuedTask>();
        this.doneSlots = new ArrayList<Integer>();
    }

    @Override
    public void onDisable() {
        this.queuedTaskList.clear();
        this.doneSlots.clear();
        this.elytraOn = false;
        this.helmOff = false;
    }

    @Override
    public String getInfo() {
        if (this.elytraOn) {
            return "Elytra";
        }
        return null;
    }

    @Override
    public void onLogout() {
        this.queuedTaskList.clear();
        this.doneSlots.clear();
    }

    @Override
    public void onLogin() {
        this.timer.reset();
        this.elytraTimer.reset();
    }

    @Override
    public void onTick() {
        if (AutoArmor.fullNullCheck() || AutoArmor.mc.currentScreen instanceof GuiContainer && !(AutoArmor.mc.currentScreen instanceof GuiInventory)) {
            return;
        }
        if (this.queuedTaskList.isEmpty()) {
            int slot7;
            int slot6;
            int slot4;
            ItemStack helm;
            boolean throwingExp;
            PacketXP packetExp = PacketXP.INSTANCE;
            boolean bl = throwingExp = InventoryUtil.holdingItem(ItemExpBottle.class) && AutoArmor.mc.gameSettings.keyBindUseItem.isKeyDown() || packetExp.mode.getValue() == PacketXP.Mode.Key && packetExp.isOn() && ((Bind)packetExp.bind.getValue()).getKey() != -1 || packetExp.isOn() && packetExp.mode.getValue() == PacketXP.Mode.MiddleClick && Mouse.isButtonDown((int)2);
            if (this.autoMend.getValue().booleanValue() && throwingExp && (this.isSafe() || EntityUtil.isSafe((Entity)AutoArmor.mc.player, 1, false))) {
                ItemStack helm2 = AutoArmor.mc.player.inventoryContainer.getSlot(5).getStack();
                if (!helm2.isEmpty && EntityUtil.getDamagePercent(helm2) >= this.helmetThreshold.getValue()) {
                    this.takeOffSlot(5);
                }
                ItemStack chest2 = AutoArmor.mc.player.inventoryContainer.getSlot(6).getStack();
                if (!chest2.isEmpty && EntityUtil.getDamagePercent(chest2) >= this.chestThreshold.getValue()) {
                    this.takeOffSlot(6);
                }
                ItemStack legging2 = AutoArmor.mc.player.inventoryContainer.getSlot(7).getStack();
                if (!legging2.isEmpty && EntityUtil.getDamagePercent(legging2) >= this.legThreshold.getValue()) {
                    this.takeOffSlot(7);
                }
                ItemStack feet2 = AutoArmor.mc.player.inventoryContainer.getSlot(8).getStack();
                if (!feet2.isEmpty && EntityUtil.getDamagePercent(feet2) >= this.bootsThreshold.getValue()) {
                    this.takeOffSlot(8);
                }
                return;
            }
            if (this.save.getValue().booleanValue()) {
                helm = AutoArmor.mc.player.inventoryContainer.getSlot(5).getStack();
                if (this.save.getValue().booleanValue() && !helm.isEmpty && EntityUtil.getDamagePercent(helm) <= this.saveThreshold.getValue()) {
                    this.takeOffSlot(5);
                }
                ItemStack chest2 = AutoArmor.mc.player.inventoryContainer.getSlot(6).getStack();
                if (this.save.getValue().booleanValue() && !chest2.isEmpty && EntityUtil.getDamagePercent(chest2) <= this.saveThreshold.getValue()) {
                    this.takeOffSlot(6);
                }
                ItemStack legging2 = AutoArmor.mc.player.inventoryContainer.getSlot(7).getStack();
                if (this.save.getValue().booleanValue() && !legging2.isEmpty && EntityUtil.getDamagePercent(legging2) <= this.saveThreshold.getValue()) {
                    this.takeOffSlot(7);
                }
                ItemStack feet2 = AutoArmor.mc.player.inventoryContainer.getSlot(8).getStack();
                if (this.save.getValue().booleanValue() && !feet2.isEmpty && EntityUtil.getDamagePercent(feet2) <= this.saveThreshold.getValue()) {
                    this.takeOffSlot(8);
                }
            }
            helm = AutoArmor.mc.player.inventoryContainer.getSlot(5).getStack();
            if (!this.helmOff && helm.getItem() == Items.AIR && (slot4 = InventoryUtil.findArmorSlot(EntityEquipmentSlot.HEAD, this.curse.getValue(), this.XCarry.getValue())) != -1) {
                this.getSlotOn(5, slot4);
            } else if (this.helmOff && helm.getItem() != Items.AIR) {
                this.takeOffSlot(5);
            }
            ItemStack chest3 = AutoArmor.mc.player.inventoryContainer.getSlot(6).getStack();
            if (chest3.getItem() == Items.AIR) {
                if (this.queuedTaskList.isEmpty()) {
                    int slot5;
                    if (this.elytraOn && this.elytraTimer.passedMs(500L)) {
                        int elytraSlot = InventoryUtil.findItemInventorySlot(Items.ELYTRA, false, this.XCarry.getValue());
                        if (elytraSlot != -1) {
                            if (elytraSlot < 5 && elytraSlot > 1 || !this.shiftClick.getValue().booleanValue()) {
                                this.queuedTaskList.add(new InventoryUtil.QueuedTask(elytraSlot));
                                this.queuedTaskList.add(new InventoryUtil.QueuedTask(6));
                            } else {
                                this.queuedTaskList.add(new InventoryUtil.QueuedTask(elytraSlot, true));
                            }
                            if (this.updateController.getValue().booleanValue()) {
                                this.queuedTaskList.add(new InventoryUtil.QueuedTask());
                            }
                            this.elytraTimer.reset();
                        }
                    } else if (!this.elytraOn && (slot5 = InventoryUtil.findArmorSlot(EntityEquipmentSlot.CHEST, this.curse.getValue(), this.XCarry.getValue())) != -1) {
                        this.getSlotOn(6, slot5);
                    }
                }
            } else if (this.elytraOn && chest3.getItem() != Items.ELYTRA && this.elytraTimer.passedMs(500L)) {
                if (this.queuedTaskList.isEmpty()) {
                    int slot5 = InventoryUtil.findItemInventorySlot(Items.ELYTRA, false, this.XCarry.getValue());
                    if (slot5 != -1) {
                        this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot5));
                        this.queuedTaskList.add(new InventoryUtil.QueuedTask(6));
                        this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot5));
                        if (this.updateController.getValue().booleanValue()) {
                            this.queuedTaskList.add(new InventoryUtil.QueuedTask());
                        }
                    }
                    this.elytraTimer.reset();
                }
            } else if (!this.elytraOn && chest3.getItem() == Items.ELYTRA && this.elytraTimer.passedMs(500L) && this.queuedTaskList.isEmpty()) {
                int slot5 = InventoryUtil.findItemInventorySlot((Item)Items.DIAMOND_CHESTPLATE, false, this.XCarry.getValue());
                if (slot5 == -1 && (slot5 = InventoryUtil.findItemInventorySlot((Item)Items.IRON_CHESTPLATE, false, this.XCarry.getValue())) == -1 && (slot5 = InventoryUtil.findItemInventorySlot((Item)Items.GOLDEN_CHESTPLATE, false, this.XCarry.getValue())) == -1 && (slot5 = InventoryUtil.findItemInventorySlot((Item)Items.CHAINMAIL_CHESTPLATE, false, this.XCarry.getValue())) == -1) {
                    slot5 = InventoryUtil.findItemInventorySlot((Item)Items.LEATHER_CHESTPLATE, false, this.XCarry.getValue());
                }
                if (slot5 != -1) {
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot5));
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask(6));
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot5));
                    if (this.updateController.getValue().booleanValue()) {
                        this.queuedTaskList.add(new InventoryUtil.QueuedTask());
                    }
                }
                this.elytraTimer.reset();
            }
            AutoArmor.mc.player.inventoryContainer.getSlot(7).getStack();
            if (AutoArmor.mc.player.inventoryContainer.getSlot(7).getStack().getItem() == Items.AIR && (slot6 = InventoryUtil.findArmorSlot(EntityEquipmentSlot.LEGS, this.curse.getValue(), this.XCarry.getValue())) != -1) {
                this.getSlotOn(7, slot6);
            }
            AutoArmor.mc.player.inventoryContainer.getSlot(8).getStack();
            if (AutoArmor.mc.player.inventoryContainer.getSlot(8).getStack().getItem() == Items.AIR && (slot7 = InventoryUtil.findArmorSlot(EntityEquipmentSlot.FEET, this.curse.getValue(), this.XCarry.getValue())) != -1) {
                this.getSlotOn(8, slot7);
            }
        }
        if (this.timer.passedMs((int)((float)this.delay.getValue().intValue() * (this.tps.getValue() != false ? Vonware.serverManager.getTpsFactor() : 1.0f)))) {
            if (!this.queuedTaskList.isEmpty()) {
                for (int i = 0; i < this.actions.getValue(); ++i) {
                    InventoryUtil.QueuedTask queuedTask = this.queuedTaskList.poll();
                    if (queuedTask == null) continue;
                    queuedTask.run();
                }
            }
            this.timer.reset();
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (Keyboard.getEventKeyState() && !(AutoArmor.mc.currentScreen instanceof VonwareGui) && this.elytraBind.getValue().getKey() == Keyboard.getEventKey()) {
            boolean bl = this.elytraOn = !this.elytraOn;
        }
        if (Keyboard.getEventKeyState() && !(AutoArmor.mc.currentScreen instanceof VonwareGui) && this.noHelmBind.getValue().getKey() == Keyboard.getEventKey()) {
            this.helmOff = !this.helmOff;
        }
    }

    private void takeOffSlot(int slot) {
        if (this.queuedTaskList.isEmpty()) {
            int target = -1;
            for (int i : InventoryUtil.findEmptySlots(this.XCarry.getValue())) {
                if (this.doneSlots.contains(target)) continue;
                target = i;
                this.doneSlots.add(i);
            }
            if (target != -1) {
                if (target < 5 && target > 0 || !this.shiftClick.getValue().booleanValue()) {
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot));
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask(target));
                } else {
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot, true));
                }
                if (this.updateController.getValue().booleanValue()) {
                    this.queuedTaskList.add(new InventoryUtil.QueuedTask());
                }
            }
        }
    }

    private void getSlotOn(int slot, int target) {
        if (this.queuedTaskList.isEmpty()) {
            this.doneSlots.remove((Object)target);
            if (target < 5 && target > 0 || !this.shiftClick.getValue().booleanValue()) {
                this.queuedTaskList.add(new InventoryUtil.QueuedTask(target));
                this.queuedTaskList.add(new InventoryUtil.QueuedTask(slot));
            } else {
                this.queuedTaskList.add(new InventoryUtil.QueuedTask(target, true));
            }
            if (this.updateController.getValue().booleanValue()) {
                this.queuedTaskList.add(new InventoryUtil.QueuedTask());
            }
        }
    }

    private boolean isSafe() {
        EntityPlayer closest = EntityUtil.getClosestEnemy(this.closestEnemy.getValue().intValue());
        return closest == null || AutoArmor.mc.player.getDistanceSq((Entity)closest) >= MathUtil.square(this.closestEnemy.getValue().intValue());
    }
}
