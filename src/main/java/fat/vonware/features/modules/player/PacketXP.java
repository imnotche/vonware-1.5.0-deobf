package fat.vonware.features.modules.player;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Bind;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.Timer;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
import net.minecraft.util.EnumHand;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class PacketXP
extends Module {
    public static PacketXP INSTANCE;
    public Setting<Mode> mode = new Setting<Mode>("Mode", Mode.Key);
    public final Setting<Integer> delay = new Setting<Integer>("Delay", 1, 0, 5);
    private final Timer delayTimer;

    public PacketXP() {
        super("PacketXP", "xp", Module.Category.PLAYER, true, false, false);
        this.register(this.mode);
        this.register(this.delay);
        this.delayTimer = new Timer();
        INSTANCE = this;
    }

    @Override
    public void onTick() {
        if (!PacketXP.fullNullCheck() && this.mode.getValue() == Mode.MiddleClick && Mouse.isButtonDown((int)2)) {
            this.throwExp();
        } else if (this.check() && this.mode.getValue() == Mode.Key && Keyboard.isKeyDown((int)((Bind)this.bind.getValue()).getKey())) {
            this.enable();
            this.throwExp();
        }
        if (this.check() && this.mode.getValue() == Mode.Key && !Keyboard.isKeyDown((int)((Bind)this.bind.getValue()).getKey())) {
            this.disable();
        }
    }

    private void throwExp() {
        int oldSlot = PacketXP.mc.player.inventory.currentItem;
        int newSlot = InventoryUtil.findHotbarBlock(ItemExpBottle.class);
        if (newSlot != -1 && this.delayTimer.passedMs(this.delay.getValue() * 20)) {
            PacketXP.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(newSlot));
            PacketXP.mc.player.connection.sendPacket((Packet)new CPacketPlayerTryUseItem(EnumHand.MAIN_HAND));
            PacketXP.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(oldSlot));
            this.delayTimer.reset();
        }
    }

    private boolean check() {
        return !PacketXP.nullCheck() && !PacketXP.fullNullCheck() && ((Bind)this.bind.getValue()).getKey() != -1;
    }

    public static enum Mode {
        Key,
        MiddleClick;

    }
}
