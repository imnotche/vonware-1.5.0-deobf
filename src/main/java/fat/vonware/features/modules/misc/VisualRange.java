package fat.vonware.features.modules.misc;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Util;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;

public class VisualRange
extends Module {
    public Setting<Boolean> VisualRangeSound = new Setting<Boolean>("Sound", true);
    public Setting<Boolean> coords = new Setting<Boolean>("Coords", false);
    public Setting<Boolean> leaving = new Setting<Boolean>("Leaving", true);
    private List<EntityPlayer> knownPlayers = new ArrayList<EntityPlayer>();

    public VisualRange() {
        super("VisualRange", "Visual range", Module.Category.MISC, true, false, false);
        this.register(this.VisualRangeSound);
        this.register(this.coords);
        this.register(this.leaving);
    }

    @Override
    public void onEnable() {
        ArrayList people = new ArrayList();
        this.knownPlayers = new ArrayList<EntityPlayer>();
    }

    @Override
    public void onUpdate() {
        ArrayList<EntityPlayer> tickPlayerList = new ArrayList<EntityPlayer>(VisualRange.mc.world.playerEntities);
        if (tickPlayerList.size() > 0) {
            for (EntityPlayer player : tickPlayerList) {
                if (player.getName().equals(VisualRange.mc.player.getName()) || this.knownPlayers.contains(player)) continue;
                this.knownPlayers.add(player);
                if (Vonware.friendManager.isFriend(player)) {
                    Command.sendSilentMessage("\u00a73" + player.getName() + "\u00a7b" + ChatFormatting.GRAY + " Has entered your Visual Range" + (this.coords.getValue() != false ? " at " + (int)player.posX + ", " + (int)player.posY + ", " + (int)player.posZ + "!" : ""));
                } else {
                    Command.sendSilentMessage("\u00a73" + player.getName() + "\u00a7b" + ChatFormatting.GRAY + " Has entered your Visual Range" + (this.coords.getValue() != false ? " at " + (int)player.posX + ", " + (int)player.posY + ", " + (int)player.posZ + "!" : ""));
                }
                if (this.VisualRangeSound.getValue().booleanValue()) {
                    VisualRange.mc.player.playSound(SoundEvents.BLOCK_NOTE_BELL, 1.0f, 1.0f);
                }
                return;
            }
        }
        if (this.knownPlayers.size() > 0) {
            for (EntityPlayer player : this.knownPlayers) {
                if (tickPlayerList.contains(player)) continue;
                this.knownPlayers.remove(player);
                if (this.leaving.getValue().booleanValue()) {
                    if (Vonware.friendManager.isFriend(player)) {
                        Command.sendSilentMessage("\u00a73" + player.getName() + "\u00a7r" + ChatFormatting.GRAY + " Has left your Visual Range" + (this.coords.getValue() != false ? " at " + (int)player.posX + ", " + (int)player.posY + ", " + (int)player.posZ + "!" : ""));
                    } else {
                        Command.sendSilentMessage("\u00a73" + player.getName() + "\u00a7r" + ChatFormatting.GRAY + " Has left your Visual Range" + (this.coords.getValue() != false ? " at " + (int)player.posX + ", " + (int)player.posY + ", " + (int)player.posZ + "!" : ""));
                    }
                }
                return;
            }
        }
        if (Util.mc.world == null | Util.mc.player == null) {
            return;
        }
        ArrayList<String> peoplenew = new ArrayList<String>();
        List<EntityPlayer> playerEntities = Util.mc.world.playerEntities;
        for (EntityPlayer e : playerEntities) {
            if (e.getName().equals(Util.mc.player.getName())) continue;
            peoplenew.add(e.getName());
        }
    }
}
