package fat.vonware.features.modules.client;

import fat.vonware.Vonware;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.util.text.TextFormatting;

public class Monitor
extends Module {
    private final Setting<Boolean> ping = new Setting<Boolean>("Ping", false);
    private final Setting<Boolean> fps = new Setting<Boolean>("FPS", false);
    private final Setting<Boolean> armorStand = new Setting<Boolean>("Lag Machine Detect", false);
    private final Setting<Integer> pingThreshold = new Setting<Integer>("Ping Threshold", Integer.valueOf(100), Integer.valueOf(1), Integer.valueOf(150), v -> this.ping.getValue());
    private final Setting<Integer> fpsDropThreshold = new Setting<Integer>("FPS Drop Threshold", Integer.valueOf(50), Integer.valueOf(1), Integer.valueOf(150), v -> this.fps.getValue());
    private final Setting<Integer> entityAmount = new Setting<Integer>("Entity Amount", 500, 100, 3000);
    private int lastPing = 0;
    private int lastFPS = 0;
    private int lastEntityCountMessage = 0;
    private boolean lastPingAlert = false;
    private boolean lastArmorStandAlert = false;
    private final String prefix = TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] ";

    public Monitor() {
        super("Monitor", "Monitors ping and FPS performance", Module.Category.CLIENT, true, false, false);
        this.register(this.ping);
        this.register(this.fps);
        this.register(this.armorStand);
        this.register(this.pingThreshold);
        this.register(this.fpsDropThreshold);
        this.register(this.entityAmount);
    }

    @Override
    public void onTick() {
        if (Monitor.fullNullCheck()) {
            return;
        }
        if (this.ping.getValue().booleanValue()) {
            int currentPing = this.getPing();
            if (currentPing - this.lastPing >= this.pingThreshold.getValue() && !this.lastPingAlert) {
                Command.sendSilentMessage(this.prefix + TextFormatting.AQUA + "Internet Connection is poor, high ping detected: " + TextFormatting.DARK_AQUA + currentPing + "ms" + TextFormatting.AQUA + " (last: " + TextFormatting.DARK_AQUA + this.lastPing + "ms" + TextFormatting.AQUA + ")");
                this.lastPingAlert = true;
            } else if (currentPing - this.lastPing < this.pingThreshold.getValue()) {
                this.lastPingAlert = false;
            }
            this.lastPing = currentPing;
        }
        if (this.fps.getValue().booleanValue()) {
            int currentFPS = this.getFPS();
            int entitiesNearby = this.getEntityCount();
            int armorStandCount = this.getArmorStandCount();
            if (this.lastFPS - currentFPS >= this.fpsDropThreshold.getValue()) {
                if (this.armorStand.getValue().booleanValue() && armorStandCount > 50 && !this.lastArmorStandAlert) {
                    Command.sendSilentMessage(this.prefix + TextFormatting.AQUA + "FPS decrease caused by Lag Machine: detected " + TextFormatting.DARK_AQUA + armorStandCount + TextFormatting.AQUA + " armor stands nearby.");
                    this.lastArmorStandAlert = true;
                } else if (entitiesNearby >= this.entityAmount.getValue() && entitiesNearby != this.lastEntityCountMessage) {
                    Command.sendSilentMessage(this.prefix + TextFormatting.AQUA + "FPS drop caused by " + TextFormatting.DARK_AQUA + entitiesNearby + TextFormatting.AQUA + " entities near you.");
                    this.lastEntityCountMessage = entitiesNearby;
                    this.lastArmorStandAlert = false;
                } else if (entitiesNearby < this.entityAmount.getValue() && this.lastEntityCountMessage != -1) {
                    Command.sendSilentMessage(this.prefix + TextFormatting.AQUA + "Significant FPS drop detected: " + TextFormatting.DARK_AQUA + currentFPS + TextFormatting.AQUA + " (last: " + TextFormatting.DARK_AQUA + this.lastFPS + TextFormatting.AQUA + ")");
                    this.lastEntityCountMessage = -1;
                    this.lastArmorStandAlert = false;
                }
            }
            this.lastFPS = currentFPS;
        }
    }

    private int getPing() {
        if (Monitor.fullNullCheck()) {
            return 0;
        }
        if (mc.getConnection() != null && mc.getConnection().getPlayerInfo(Monitor.mc.player.getUniqueID()) != null) {
            return mc.getConnection().getPlayerInfo(Monitor.mc.player.getUniqueID()).getResponseTime();
        }
        return 0;
    }

    private int getFPS() {
        if (Monitor.fullNullCheck()) {
            return 0;
        }
        return Minecraft.getDebugFPS();
    }

    private int getEntityCount() {
        if (Monitor.fullNullCheck()) {
            return 0;
        }
        return (int)Monitor.mc.world.loadedEntityList.stream().filter(entity -> entity != Monitor.mc.player && Monitor.mc.player.getDistance(entity) <= 50.0f).count();
    }

    private int getArmorStandCount() {
        if (Monitor.fullNullCheck()) {
            return 0;
        }
        return (int)Monitor.mc.world.loadedEntityList.stream().filter(entity -> entity instanceof EntityArmorStand && Monitor.mc.player.getDistance(entity) <= 50.0f).count();
    }
}
