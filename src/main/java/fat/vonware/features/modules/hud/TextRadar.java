package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.misc.PopCounter;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.HUD.HudElements.TRUtil;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TextRadar
extends HudModule {
    protected final Setting<ColorMode> mode = new Setting<ColorMode>("Player Color", ColorMode.GLOBAL);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    public Setting<Boolean> health = new Setting<Boolean>("Health", false);
    public Setting<Boolean> distance = new Setting<Boolean>("Distance", false);
    public Setting<Boolean> pops = new Setting<Boolean>("TotemPops", false);
    public Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", false);
    public Setting<Boolean> futurePosition = new Setting<Boolean>("FuturePos", false);

    public TextRadar() {
        super("TextRadar", "", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.health);
        this.register(this.distance);
        this.register(this.pops);
        this.register(this.autoPosition);
        this.register(this.futurePosition);
        this.register(this.mode);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        this.rect.setX(((Float)this.x.getValue()).floatValue());
        this.rect.setY(((Float)this.y.getValue()).floatValue());
        if (this.autoPosition.getValue().booleanValue()) {
            this.rect.setX(1.0f);
            this.rect.setY(25.0f);
        }
        if (this.futurePosition.getValue().booleanValue()) {
            this.rect.setX(1.0f);
            this.rect.setY(15.0f);
        }
        int offset = 0;
        List<EntityPlayer> playersList = TextRadar.mc.world.playerEntities;
        Map<String, Integer> players = new HashMap();
        for (EntityPlayer entityPlayer : playersList) {
            if (entityPlayer == null || entityPlayer == TextRadar.mc.player || entityPlayer.isDead) continue;
            String playerName = entityPlayer.getName();
            int health = (int)EntityUtil.getHealth((Entity)entityPlayer);
            String hpStr = this.health.getValue() != false ? TRUtil.getHealthColor(health) + health : "";
            float distance = TextRadar.mc.player.getDistance((Entity)entityPlayer);
            String distStr = this.distance.getValue() != false ? TextFormatting.GRAY + "[" + TRUtil.getDistanceColor(distance) + (int)distance + "m" + TextFormatting.GRAY + "] " : "";
            String pops = "";
            HashMap<String, Integer> registry = PopCounter.TotemPopContainer;
            pops = pops + (this.pops.getValue().booleanValue() ? (registry.containsKey(entityPlayer.getName()) ? " -" + registry.get(entityPlayer.getName()) : "") : "");
            String radarStr = distStr + TextFormatting.RESET + (Vonware.friendManager.isFriend(playerName) ? TextFormatting.AQUA : "") + playerName + " " + hpStr + TextFormatting.WHITE + pops;
            players.put(radarStr, (int)TextRadar.mc.player.getDistance((Entity)entityPlayer));
        }
        if (players.isEmpty()) {
            return;
        }
        players = TRUtil.sortByValue(players);
        for (Map.Entry entry : players.entrySet()) {
            int color = this.mode.getValue() == ColorMode.CUSTOM ? new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB() : Global.getGlobalColor().getRGB();
            Vonware.textManager.drawStringWithShadow((String)entry.getKey(), this.rect.getX(), this.rect.getY() + (float)offset, color);
            offset += 10;
        }
    }

    public static enum ColorMode {
        CUSTOM,
        GLOBAL;

    }
}
