package fat.vonware.features.command.commands;

import fat.vonware.features.command.Command;
import java.util.HashSet;
import java.util.Set;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class IgnoreCommand
extends Command {
    private static final Set<String> ignoreList = new HashSet<String>();

    public IgnoreCommand() {
        super("ignore", new String[]{"ignore"});
        MinecraftForge.EVENT_BUS.register((Object)this);
    }

    @Override
    public void execute(String[] args) {
        String action;
        if (args.length < 1) {
            IgnoreCommand.sendMessage("Usage: .ignore <add|remove|list> <player>");
            return;
        }
        switch (action = args[0].toLowerCase()) {
            case "add": {
                if (args.length < 2) {
                    IgnoreCommand.sendMessage("Please specify a player to ignore.");
                    break;
                }
                String playerToAdd = args[1];
                if (ignoreList.add(playerToAdd.toLowerCase())) {
                    IgnoreCommand.sendMessage("Added " + playerToAdd + " to the ignore list.");
                    break;
                }
                IgnoreCommand.sendMessage(playerToAdd + " is already on the ignore list.");
                break;
            }
            case "remove": {
                if (args.length < 2) {
                    IgnoreCommand.sendMessage("Please specify a player to remove from the ignore list.");
                    break;
                }
                String playerToRemove = args[1];
                if (ignoreList.remove(playerToRemove.toLowerCase())) {
                    IgnoreCommand.sendMessage("Removed " + playerToRemove + " from the ignore list.");
                    break;
                }
                IgnoreCommand.sendMessage(playerToRemove + " is not on the ignore list.");
                break;
            }
            case "list": {
                if (ignoreList.isEmpty()) {
                    IgnoreCommand.sendMessage("The ignore list is empty.");
                    break;
                }
                IgnoreCommand.sendMessage("Ignore list: " + String.join((CharSequence)", ", ignoreList));
                break;
            }
            default: {
                IgnoreCommand.sendMessage("Invalid action. Usage: .ignore <add|remove|list> <player>");
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (event.getMessage() == null) {
            return;
        }
        String messageText = event.getMessage().getUnformattedText().toLowerCase();
        for (String ignoredPlayer : ignoreList) {
            if (!messageText.contains(ignoredPlayer.toLowerCase())) continue;
            event.setCanceled(true);
            return;
        }
    }
}
