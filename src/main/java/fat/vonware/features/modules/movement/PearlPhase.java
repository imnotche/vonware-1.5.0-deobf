package fat.vonware.features.modules.movement;

import fat.vonware.Vonware;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.NCPUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class PearlPhase
extends Module {
    protected final Setting<SwitchMode> switchMode = new Setting<SwitchMode>("Switch Mode", SwitchMode.Silent);
    protected final Setting<RotationMode> rotationMode = new Setting<RotationMode>("Rotation Mode", RotationMode.Packet);
    private final Setting<Integer> throwPitch = new Setting<Integer>("Pitch", 80, 0, 90);
    private final Setting<Boolean> smart = new Setting<Boolean>("Smart", false);
    private boolean pearlThrown = false;

    public PearlPhase() {
        super("PearlPhase", "", Module.Category.MOVEMENT, true, false, false);
        this.register(this.switchMode);
        this.register(this.rotationMode);
        this.register(this.throwPitch);
        this.register(this.smart);
    }

    @Override
    public void onEnable() {
        if (PearlPhase.mc.player != null && PearlPhase.mc.world != null) {
            float[] rotationAngles = new float[]{PearlPhase.mc.player.rotationYaw, this.throwPitch.getValue().intValue()};
            if (this.rotationMode.getValue() == RotationMode.Packet) {
                NCPUtil.PacketRotation(rotationAngles);
            } else {
                Vonware.rotationManager.setRotations(rotationAngles[0], rotationAngles[1]);
            }
            if (this.switchMode.getValue() == SwitchMode.Vanilla) {
                this.swapToPearlAndThrow();
            } else if (this.switchMode.getValue() == SwitchMode.Silent) {
                this.silentSwitchAndThrow();
            } else {
                this.throwPearl();
            }
            if (!this.smart.getValue().booleanValue()) {
                this.disable();
            }
        }
    }

    @Override
    public void onUpdate() {
        if (this.smart.getValue().booleanValue()) {
            if (PearlPhase.mc.player.rotationPitch >= (float)this.throwPitch.getValue().intValue() && !this.pearlThrown) {
                if (this.switchMode.getValue() == SwitchMode.Vanilla) {
                    this.swapToPearlAndThrow();
                } else if (this.switchMode.getValue() == SwitchMode.Silent) {
                    this.silentSwitchAndThrow();
                } else {
                    this.throwPearl();
                }
                this.pearlThrown = true;
            } else if (PearlPhase.mc.player.rotationPitch < (float)this.throwPitch.getValue().intValue()) {
                this.pearlThrown = false;
            }
        }
    }

    private void throwPearl() {
        if (PearlPhase.mc.player.getHeldItem(EnumHand.MAIN_HAND).getItem() == Items.ENDER_PEARL) {
            PearlPhase.mc.playerController.processRightClick((EntityPlayer)PearlPhase.mc.player, (World)PearlPhase.mc.world, EnumHand.MAIN_HAND);
        } else if (PearlPhase.mc.player.getHeldItem(EnumHand.OFF_HAND).getItem() == Items.ENDER_PEARL) {
            PearlPhase.mc.playerController.processRightClick((EntityPlayer)PearlPhase.mc.player, (World)PearlPhase.mc.world, EnumHand.OFF_HAND);
        } else {
            Command.sendSilentMessage("No ender pearl found in hand.");
        }
    }

    private void swapToPearlAndThrow() {
        int currentSlot = PearlPhase.mc.player.inventory.currentItem;
        int pearlSlot = this.findPearlInHotbar();
        if (pearlSlot != -1) {
            NCPUtil.SilentSwitch(pearlSlot);
            this.throwPearl();
            NCPUtil.SilentSwitch(currentSlot);
        } else {
            Command.sendSilentMessage("No ender pearl found in inventory.");
        }
    }

    private void silentSwitchAndThrow() {
        int currentSlot = PearlPhase.mc.player.inventory.currentItem;
        int pearlSlot = this.findPearlInHotbar();
        if (pearlSlot != -1) {
            NCPUtil.SilentSwitch(pearlSlot);
            this.throwPearl();
            NCPUtil.SilentSwitch(currentSlot);
        } else {
            Command.sendSilentMessage("No ender pearl found in inventory.");
        }
    }

    private int findPearlInHotbar() {
        for (int i = 0; i < 9; ++i) {
            if (PearlPhase.mc.player.inventory.getStackInSlot(i).getItem() != Items.ENDER_PEARL) continue;
            return i;
        }
        return -1;
    }

    public static enum RotationMode {
        Packet,
        Vanilla;

    }

    public static enum SwitchMode {
        Silent,
        Vanilla;

    }
}
