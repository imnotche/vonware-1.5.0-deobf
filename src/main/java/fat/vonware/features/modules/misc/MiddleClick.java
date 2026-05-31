package fat.vonware.features.modules.misc;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.Phase.PacketUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import org.lwjgl.input.Mouse;

public class MiddleClick
extends Module {
    private boolean clicked = false;
    public Setting<Boolean> pearl = new Setting<Boolean>("Pearl", true);
    public Setting<Boolean> friend = new Setting<Boolean>("Friend", true);

    public MiddleClick() {
        super("MiddleClick", "", Module.Category.MISC, true, false, false);
        this.register(this.pearl);
        this.register(this.friend);
    }

    @Override
    public void onUpdate() {
        if (MiddleClick.fullNullCheck()) {
            return;
        }
        if (MiddleClick.mc.currentScreen == null && Mouse.isButtonDown((int)2)) {
            if (!this.clicked && MiddleClick.mc.currentScreen == null) {
                this.onClick();
                this.clicked = true;
            }
        } else {
            this.clicked = false;
        }
    }

    private void onClick() {
        if (this.friend.getValue().booleanValue()) {
            this.handleFriend();
        }
        if (this.pearl.getValue().booleanValue()) {
            this.handlePearl();
        }
    }

    private void handleFriend() {
        Entity entity;
        RayTraceResult rayTraceResult = MiddleClick.mc.objectMouseOver;
        if (rayTraceResult != null && rayTraceResult.typeOfHit == RayTraceResult.Type.ENTITY && (entity = rayTraceResult.entityHit) instanceof EntityPlayer) {
            if (Vonware.friendManager.isFriend(entity.getName())) {
                Vonware.friendManager.removeFriend(entity.getName());
                Command.sendMessage(ChatFormatting.RED + entity.getName() + ChatFormatting.RED + " has been unfriended.");
            } else {
                Vonware.friendManager.addFriend(entity.getName());
                Command.sendMessage(ChatFormatting.AQUA + entity.getName() + ChatFormatting.AQUA + " has been friended.");
            }
        }
    }

    private void handlePearl() {
        int pearlSlot = InventoryUtil.getItemFromHotbar(Items.ENDER_PEARL);
        int lastSlot = MiddleClick.mc.player.inventory.currentItem;
        if (pearlSlot != -1) {
            InventoryUtil.switchTo(pearlSlot);
            PacketUtil.send(new CPacketPlayerTryUseItem(EnumHand.MAIN_HAND));
            InventoryUtil.switchTo(lastSlot);
        }
    }
}
