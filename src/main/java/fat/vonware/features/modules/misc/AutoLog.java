package fat.vonware.features.modules.misc;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.event.events.EntityWorldEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.combat.Offhand;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.MathUtil;
import fat.vonware.util.Phase.PacketUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoLog
extends Module {
    public Setting<Boolean> onRender = new Setting<Boolean>("OnRender", false);
    public Setting<Boolean> fallDamage = new Setting<Boolean>("FallDamage", false);
    public Setting<Boolean> force = new Setting<Boolean>("Force", false);
    public Setting<Float> healthCount = new Setting<Float>("HealthCount", Float.valueOf(12.0f), Float.valueOf(1.0f), Float.valueOf(19.0f));
    public Setting<Integer> totemCount = new Setting<Integer>("TotemCount", 1, 0, 6);
    public Setting<Integer> threshold = new Setting<Integer>("Threshold", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.fallDamage.getValue());
    public Setting<Boolean> offhandCheck = new Setting<Boolean>("Offhand-Check", false);

    public AutoLog() {
        super("AutoLog", "NOT a pussy move", Module.Category.MISC, true, false, false);
        this.register(this.onRender);
        this.register(this.fallDamage);
        this.register(this.force);
        this.register(this.healthCount);
        this.register(this.totemCount);
        this.register(this.threshold);
        this.register(this.offhandCheck);
    }

    @Override
    public void onEnable() {
        if (this.offhandCheck.getValue().booleanValue() && !Offhand.getInstance().isOn()) {
            Command.sendSilentMessage(ChatFormatting.GRAY + "[Offhand-Check] This module can only be enabled with Offhand!");
            this.disable();
            return;
        }
        super.onEnable();
    }

    @SubscribeEvent
    public void onAdd(EntityWorldEvent.Add event) {
        if (event.getEntity() instanceof EntityPlayer && !Vonware.friendManager.isFriend((EntityPlayer)event.getEntity()) && this.onRender.getValue().booleanValue() && event.getEntity() != AutoLog.mc.player) {
            String disconnectMessage = "Logged because -> (" + event.getEntity().getName() + ") came into render distance";
            this.disconnect(disconnectMessage);
        }
    }

    @Override
    public void onUpdate() {
        int totems = 0;
        if (AutoLog.mc.player != null) {
            totems = InventoryUtil.getItemCount(Items.TOTEM_OF_UNDYING);
        }
        if (mc.isSingleplayer()) {
            return;
        }
        String totemMessage = "Logged out with " + MathUtil.round(AutoLog.mc.player.getHealth(), 2) + " hearts and " + totems + " totems remaining";
        if (totems <= this.totemCount.getValue() && AutoLog.mc.player.getHealth() <= this.healthCount.getValue().floatValue()) {
            this.disconnect(totemMessage);
        }
        if (AutoLog.mc.player.posY <= (double)this.threshold.getValue().intValue() && this.fallDamage.getValue().booleanValue() && totems <= this.totemCount.getValue()) {
            this.disconnect(totemMessage);
        }
    }

    protected void disconnect(String disconnectMessage) {
        if (this.force.getValue().booleanValue()) {
            PacketUtil.send(new CPacketHeldItemChange(-1));
        } else {
            PacketUtil.disconnect(disconnectMessage);
        }
        this.disable();
    }
}
