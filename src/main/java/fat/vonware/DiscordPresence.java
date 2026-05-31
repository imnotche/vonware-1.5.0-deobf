package fat.vonware;

import club.minnced.discord.rpc.DiscordEventHandlers;
import club.minnced.discord.rpc.DiscordRPC;
import club.minnced.discord.rpc.DiscordRichPresence;
import fat.vonware.features.modules.client.RPC;
import fat.vonware.features.modules.misc.NameHider;
import net.minecraft.client.Minecraft;

public class DiscordPresence {
    public static final String VONWARE_ID = "1166905811457540166";
    public static final String CARTEL_ID = "1283237859062710344";
    public static final String DotGod_ID = "1292272815428337754";
    public static final DiscordRichPresence VONWARE_PRESENCE = new DiscordRichPresence();
    public static final DiscordRichPresence CARTEL_PRESENCE = new DiscordRichPresence();
    public static final DiscordRichPresence DotGod_PRESENCE = new DiscordRichPresence();
    public static final DiscordRPC VONWARE_RPC = DiscordRPC.INSTANCE;
    public static final DiscordRPC CARTEL_RPC = DiscordRPC.INSTANCE;
    public static final DiscordRPC DotGod_RPC = DiscordRPC.INSTANCE;
    private static Thread presenceThread;

    public static void start() {
        DiscordEventHandlers handlers = new DiscordEventHandlers();
        handlers.disconnected = (errorCode, message) -> System.out.println("Discord RPC disconnected, errorCode: " + errorCode + ", message: " + message);
        if (RPC.INSTANCE.mode.getValue() == RPC.Mode.VONWARE) {
            DiscordPresence.VONWARE_PRESENCE.startTimestamp = System.currentTimeMillis() / 1000L;
            VONWARE_RPC.Discord_Initialize(VONWARE_ID, handlers, true, null);
        } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.CARTEL) {
            DiscordPresence.CARTEL_PRESENCE.startTimestamp = System.currentTimeMillis() / 1000L;
            CARTEL_RPC.Discord_Initialize(CARTEL_ID, handlers, true, null);
        } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.DotGod) {
            DiscordPresence.DotGod_PRESENCE.startTimestamp = System.currentTimeMillis() / 1000L;
            DotGod_RPC.Discord_Initialize(DotGod_ID, handlers, true, null);
        }
        presenceThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    if (RPC.INSTANCE.showserverip.getValue().booleanValue()) {
                        String details;
                        String string = Minecraft.getMinecraft().isIntegratedServerRunning() ? "SinglePlayer" : (details = Minecraft.getMinecraft().getCurrentServerData() != null ? Minecraft.getMinecraft().getCurrentServerData().serverIP.toLowerCase() : "Main Menu");
                        if (RPC.INSTANCE.mode.getValue() == RPC.Mode.VONWARE) {
                            DiscordPresence.VONWARE_PRESENCE.details = details;
                        } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.CARTEL) {
                            DiscordPresence.CARTEL_PRESENCE.details = details;
                        } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.DotGod) {
                            DiscordPresence.DotGod_PRESENCE.details = details;
                        }
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.VONWARE) {
                        DiscordPresence.VONWARE_PRESENCE.details = "";
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.CARTEL) {
                        DiscordPresence.CARTEL_PRESENCE.details = "";
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.DotGod) {
                        DiscordPresence.DotGod_PRESENCE.details = "";
                    }
                    if (RPC.INSTANCE.showusername.getValue().booleanValue()) {
                        String state = "Playing as " + (NameHider.INSTANCE.isEnabled() ? NameHider.INSTANCE.newName.getValue() : Minecraft.getMinecraft().getSession().getUsername());
                        if (RPC.INSTANCE.mode.getValue() == RPC.Mode.VONWARE) {
                            DiscordPresence.VONWARE_PRESENCE.state = state;
                        } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.CARTEL) {
                            DiscordPresence.CARTEL_PRESENCE.state = state;
                        } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.DotGod) {
                            DiscordPresence.DotGod_PRESENCE.state = state;
                        }
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.VONWARE) {
                        DiscordPresence.VONWARE_PRESENCE.state = "";
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.CARTEL) {
                        DiscordPresence.CARTEL_PRESENCE.state = "";
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.DotGod) {
                        DiscordPresence.DotGod_PRESENCE.state = "";
                    }
                    if (RPC.INSTANCE.mode.getValue() == RPC.Mode.VONWARE) {
                        DiscordPresence.VONWARE_PRESENCE.largeImageKey = "vonware1";
                        DiscordPresence.VONWARE_PRESENCE.largeImageText = "Killin the opp's";
                        VONWARE_RPC.Discord_UpdatePresence(VONWARE_PRESENCE);
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.CARTEL) {
                        DiscordPresence.CARTEL_PRESENCE.largeImageKey = "cartel5";
                        DiscordPresence.CARTEL_PRESENCE.largeImageText = "Cartel.cc-Beta-v1.5.0+build.4783a9e";
                        CARTEL_RPC.Discord_UpdatePresence(CARTEL_PRESENCE);
                    } else if (RPC.INSTANCE.mode.getValue() == RPC.Mode.DotGod) {
                        DiscordPresence.DotGod_PRESENCE.largeImageKey = "dotgod2";
                        DiscordPresence.DotGod_PRESENCE.largeImageText = "elite_tier.pl";
                        DiscordPresence.DotGod_PRESENCE.smallImageKey = "dot5_2";
                        DiscordPresence.DotGod_PRESENCE.smallImageText = "Elite";
                        DotGod_RPC.Discord_UpdatePresence(DotGod_PRESENCE);
                    }
                    Thread.sleep(3000L);
                }
                catch (Exception exception) {}
            }
        });
        presenceThread.start();
    }

    public static void stop() {
        if (presenceThread != null && !presenceThread.isInterrupted()) {
            presenceThread.interrupt();
        }
        VONWARE_RPC.Discord_Shutdown();
        VONWARE_RPC.Discord_ClearPresence();
        CARTEL_RPC.Discord_Shutdown();
        CARTEL_RPC.Discord_ClearPresence();
    }
}
