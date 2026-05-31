package fat.vonware.features.modules.misc;

import fat.vonware.Vonware;
import fat.vonware.event.events.ConnectionEvent;
import fat.vonware.event.events.DeathEvent;
import fat.vonware.event.events.EntityWorldEvent;
import fat.vonware.event.events.TotemPopEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.util.HashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class PopCounter
extends Module {
    protected final Setting<PopMode> popType = new Setting<PopMode>("Mode", PopMode.Cartel);
    public final Setting<Boolean> self = new Setting<Boolean>("Self", true);
    protected final Setting<SelfType> selfType = new Setting<SelfType>("SelfType", SelfType.You, v -> this.self.getValue());
    public Setting<Boolean> clearOnLogout = new Setting<Boolean>("ClearOnLogout", true);
    public Setting<Boolean> clearOnVisRange = new Setting<Boolean>("clearOnVisRange", true);
    public static HashMap<String, Integer> TotemPopContainer = new HashMap();
    private boolean deathMessageSent = false;
    private final HashMap<String, Integer> lastPopMessageIds = new HashMap();

    public PopCounter() {
        super("PopCounter", "Kronum = P diddy", Module.Category.MISC, true, false, false);
        this.register(this.popType);
        this.register(this.self);
        this.register(this.selfType);
        this.register(this.clearOnLogout);
        this.register(this.clearOnVisRange);
    }

    @Override
    public void onEnable() {
        TotemPopContainer.clear();
        this.deathMessageSent = false;
    }

    @SubscribeEvent
    public void onTotemPop(TotemPopEvent event) {
        this.handleTotemPop(event.getEntity());
    }

    private void handleTotemPop(EntityPlayer player) {
        String message;
        if (player == null || !this.self.getValue().booleanValue() && player.equals((Object)PopCounter.mc.player)) {
            return;
        }
        String playerName = player.getName();
        int pops = TotemPopContainer.getOrDefault(playerName, 0) + 1;
        TotemPopContainer.put(playerName, pops);
        if (this.selfType.getValue() == SelfType.You && player.equals((Object)PopCounter.mc.player)) {
            message = this.getYouMessage(pops);
        } else if (this.popType.getValue() == PopMode.Vonware) {
            message = TextFormatting.DARK_GRAY + "[" + TextFormatting.DARK_AQUA + "PopCounter" + TextFormatting.DARK_GRAY + "] " + TextFormatting.GRAY + playerName + " popped " + pops + " " + (pops == 1 ? "totem" : "totems") + "!";
        } else if (this.popType.getValue() == PopMode.Cartel) {
            message = TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + "Cartel.CC" + TextFormatting.DARK_AQUA + "] " + TextFormatting.AQUA + playerName + " has popped " + TextFormatting.DARK_AQUA + pops + " " + TextFormatting.AQUA + (pops == 1 ? "Totem!" : "Totems!");
        } else if (this.popType.getValue() == PopMode.GhostMafiaClient) {
            message = TextFormatting.BLACK + "<GhostMafiaClient>" + TextFormatting.WHITE + " " + playerName + " has popped " + TextFormatting.GREEN + pops + " " + TextFormatting.WHITE + (pops == 1 ? "Totem!" : "Totems!");
        } else if (this.popType.getValue() == PopMode.Future) {
            message = TextFormatting.RED + "[Future] " + TextFormatting.GREEN + playerName + TextFormatting.GRAY + " just popped " + TextFormatting.GREEN + pops + TextFormatting.GRAY + " " + (pops == 1 ? "totem." : "totems.");
        } else if (this.popType.getValue() == PopMode.DotGod) {
            message = TextFormatting.DARK_PURPLE + "[" + TextFormatting.LIGHT_PURPLE + "DotGod.CC" + TextFormatting.DARK_PURPLE + "] " + TextFormatting.LIGHT_PURPLE + playerName + " has popped " + TextFormatting.RED + pops + " " + TextFormatting.LIGHT_PURPLE + (pops == 1 ? "time in total!" : "times in total!");
        } else if (this.popType.getValue() == PopMode.CatmiFan) {
            message = TextFormatting.WHITE + "[Catmi] " + TextFormatting.AQUA + playerName + TextFormatting.WHITE + " popped " + TextFormatting.LIGHT_PURPLE + pops + " " + TextFormatting.WHITE + (pops == 1 ? "totem." : "totems.");
        } else {
            return;
        }
        if (this.lastPopMessageIds.containsKey(playerName)) {
            Command.sendSilentMessage("", this.lastPopMessageIds.get(playerName));
        }
        int messageId = playerName.hashCode();
        Command.sendSilentMessage(message, messageId);
        this.lastPopMessageIds.put(playerName, messageId);
    }

    private String getYouMessage(int pops) {
        String message = this.popType.getValue() == PopMode.Vonware ? TextFormatting.DARK_GRAY + "[" + TextFormatting.DARK_AQUA + "PopCounter" + TextFormatting.DARK_GRAY + "] " + TextFormatting.GRAY + "You popped " + pops + " " + (pops == 1 ? "totem" : "totems") + "!" : (this.popType.getValue() == PopMode.Cartel ? TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + TextFormatting.AQUA + "You have popped " + TextFormatting.DARK_AQUA + pops + " " + TextFormatting.AQUA + (pops == 1 ? "Totem!" : "Totems!") : (this.popType.getValue() == PopMode.GhostMafiaClient ? TextFormatting.BLACK + "<GhostMafiaClient> " + TextFormatting.AQUA + "You " + TextFormatting.WHITE + "have popped " + TextFormatting.GREEN + pops + " " + TextFormatting.WHITE + (pops == 1 ? "Totem!" : "Totems!") : (this.popType.getValue() == PopMode.Future ? TextFormatting.RED + "[Future] " + TextFormatting.GREEN + "You" + TextFormatting.GRAY + " just popped " + TextFormatting.GREEN + pops + TextFormatting.GRAY + " " + (pops == 1 ? "totem." : "totems.") : (this.popType.getValue() == PopMode.DotGod ? TextFormatting.DARK_PURPLE + "[" + TextFormatting.LIGHT_PURPLE + "DotGod.CC" + TextFormatting.DARK_PURPLE + "] " + TextFormatting.LIGHT_PURPLE + "You have popped " + TextFormatting.RED + pops + " " + TextFormatting.LIGHT_PURPLE + (pops == 1 ? "time in total!" : "times in total!") : (this.popType.getValue() == PopMode.CatmiFan ? TextFormatting.WHITE + "[Catmi] " + TextFormatting.WHITE + "You " + TextFormatting.WHITE + "have popped " + TextFormatting.LIGHT_PURPLE + pops + " " + TextFormatting.WHITE + (pops == 1 ? "totem." : "totems.") : "")))));
        return message;
    }

    @SubscribeEvent
    public void onDeath(DeathEvent event) {
        this.handleDeath(event.getEntity());
    }

    private void handleDeath(EntityPlayer player) {
        if (player == null || !this.self.getValue().booleanValue() && player.equals((Object)PopCounter.mc.player)) {
            return;
        }
        String playerName = player.getName();
        int pops = TotemPopContainer.getOrDefault(playerName, 0);
        if (this.selfType.getValue() == SelfType.You && player.equals((Object)PopCounter.mc.player)) {
            if (!this.deathMessageSent) {
                String message = this.getYouDeathMessage(pops);
                Command.sendSilentMessage(message);
                this.deathMessageSent = true;
            }
        } else {
            String message;
            if (this.popType.getValue() == PopMode.Vonware) {
                message = TextFormatting.DARK_GRAY + "[" + TextFormatting.DARK_AQUA + "PopCounter" + TextFormatting.DARK_GRAY + "] " + TextFormatting.GRAY + playerName + " died after popping " + pops + " " + (pops == 1 ? "totem" : "totems") + "!";
            } else if (this.popType.getValue() == PopMode.Cartel) {
                message = TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + TextFormatting.AQUA + playerName + " died after popping " + TextFormatting.DARK_AQUA + pops + " " + TextFormatting.AQUA + (pops == 1 ? "Totem!" : "Totems!");
            } else if (this.popType.getValue() == PopMode.GhostMafiaClient) {
                message = TextFormatting.BLACK + "<GhostMafiaClient> " + TextFormatting.WHITE + playerName + " died after popping " + TextFormatting.RED + pops + " " + TextFormatting.WHITE + (pops == 1 ? "Totem!" : "Totems!");
            } else if (this.popType.getValue() == PopMode.Future) {
                message = TextFormatting.RED + "[Future] " + TextFormatting.GREEN + playerName + TextFormatting.GRAY + " died after popping " + TextFormatting.GREEN + pops + TextFormatting.GRAY + " " + (pops == 1 ? "totem." : "totems.");
            } else if (this.popType.getValue() == PopMode.DotGod) {
                message = TextFormatting.DARK_PURPLE + "[" + TextFormatting.LIGHT_PURPLE + "DotGod.CC" + TextFormatting.DARK_PURPLE + "] " + TextFormatting.LIGHT_PURPLE + playerName + " died after popping " + TextFormatting.GREEN + pops + " " + TextFormatting.LIGHT_PURPLE + (pops == 1 ? "time!" : "times!");
            } else if (this.popType.getValue() == PopMode.CatmiFan) {
                message = TextFormatting.WHITE + "[Catmi]" + TextFormatting.RED + playerName + TextFormatting.WHITE + " died after popping " + TextFormatting.DARK_PURPLE + pops + " " + TextFormatting.WHITE + (pops == 1 ? "totem." : "totems.");
            } else {
                return;
            }
            if (!this.deathMessageSent) {
                Command.sendSilentMessage(message);
                this.deathMessageSent = true;
            }
        }
    }

    private String getYouDeathMessage(int pops) {
        String message = this.popType.getValue() == PopMode.Vonware ? TextFormatting.DARK_GRAY + "[" + TextFormatting.DARK_AQUA + "PopCounter" + TextFormatting.DARK_GRAY + "] " + TextFormatting.GRAY + "You died after popping " + pops + " " + (pops == 1 ? "totem" : "totems") + "!" : (this.popType.getValue() == PopMode.Cartel ? TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + TextFormatting.AQUA + "You died after popping " + TextFormatting.DARK_AQUA + pops + " " + TextFormatting.AQUA + (pops == 1 ? "Totem!" : "Totems!") : (this.popType.getValue() == PopMode.GhostMafiaClient ? TextFormatting.BLACK + "<GhostMafiaClient> " + TextFormatting.AQUA + "You " + TextFormatting.WHITE + "died after popping " + TextFormatting.RED + pops + " " + TextFormatting.WHITE + (pops == 1 ? "Totem!" : "Totems!") : (this.popType.getValue() == PopMode.Future ? TextFormatting.RED + "[Future] " + TextFormatting.GREEN + "You" + TextFormatting.GRAY + " died after popping " + TextFormatting.GREEN + pops + TextFormatting.GRAY + " " + (pops == 1 ? "totem." : "totems.") : (this.popType.getValue() == PopMode.DotGod ? TextFormatting.DARK_PURPLE + "[" + TextFormatting.LIGHT_PURPLE + "DotGod.CC" + TextFormatting.DARK_PURPLE + "] " + TextFormatting.LIGHT_PURPLE + "You died after popping " + TextFormatting.GREEN + pops + " " + TextFormatting.LIGHT_PURPLE + (pops == 1 ? "time!" : "times!") : (this.popType.getValue() == PopMode.CatmiFan ? TextFormatting.WHITE + "[Catmi] " + TextFormatting.WHITE + "You " + TextFormatting.WHITE + "died after popping " + TextFormatting.DARK_PURPLE + pops + " " + TextFormatting.WHITE + (pops == 1 ? "totem." : "totems.") : "")))));
        return message;
    }

    @SubscribeEvent
    public void ClearOnLog(ConnectionEvent.Leave event) {
        if (this.clearOnLogout.getValue().booleanValue()) {
            TotemPopContainer.clear();
        }
    }

    @SubscribeEvent
    public void ClearOnVisualRange(EntityWorldEvent.Remove event) {
        if (this.clearOnVisRange.getValue().booleanValue() && event.getEntity() instanceof EntityPlayer) {
            TotemPopContainer.put(event.getEntity().getName(), 0);
        }
    }

    public static enum SelfType {
        You,
        Name;

    }

    public static enum PopMode {
        Vonware,
        Cartel,
        GhostMafiaClient,
        Future,
        DotGod,
        CatmiFan;

    }
}
