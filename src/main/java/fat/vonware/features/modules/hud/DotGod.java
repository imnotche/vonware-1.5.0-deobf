package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import java.awt.Color;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class DotGod
extends HudModule {
    protected boolean isTargetTrapped;
    protected boolean targetExists;
    protected boolean isTargetInRange;
    protected final Setting<ColorMode> mode = new Setting<ColorMode>("Color Mode", ColorMode.GLOBAL);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    public Setting<String> name = new Setting<String>("Name", "DotGod.cc");
    public Setting<Boolean> watermark = new Setting<Boolean>("Watermark", false);
    public Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPosition", false);

    public DotGod() {
        super("DotGod", "", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.name);
        this.register(this.watermark);
        this.register(this.autoPosition);
        this.register(this.mode);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        int offsetY = 0;
        if (this.autoPosition.getValue().booleanValue()) {
            this.rect.setX(1.0f);
            this.rect.setY(267.0f);
        } else {
            this.rect.setX(((Float)this.x.getValue()).floatValue());
            this.rect.setY(((Float)this.y.getValue()).floatValue());
        }
        float x = this.rect.getX();
        float y = this.rect.getY();
        EntityPlayer closestPlayer = EntityUtil.getClosestEnemy();
        this.targetExists = closestPlayer != null;
        this.isTargetTrapped = this.targetExists && EntityUtil.isTrapped(closestPlayer);
        this.isTargetInRange = this.targetExists;
        if (this.watermark.getValue().booleanValue()) {
            Vonware.textManager.drawStringWithShadow(this.name.getValue(), x, y, this.getNameColor());
            offsetY += 10;
        }
        Vonware.textManager.drawString("PLR", x, y + (float)offsetY, this.isTargetInRange ? Color.GREEN.getRGB() : Color.RED.getRGB(), true);
        Vonware.textManager.drawString("HTR", x, y + (float)(offsetY += 10), this.isTargetInRange ? Color.GREEN.getRGB() : Color.RED.getRGB(), true);
        int totemCount = InventoryUtil.getItemCount(Items.TOTEM_OF_UNDYING);
        Vonware.textManager.drawString(String.valueOf(totemCount), x, y + (float)(offsetY += 10), totemCount == 0 ? Color.RED.getRGB() : Color.GREEN.getRGB(), true);
        int ping = this.calculatePing();
        Vonware.textManager.drawString("PING " + ping, x, y + (float)(offsetY += 10), this.getPingColor(ping), true);
        Vonware.textManager.drawString("LBY", x, y + (float)(offsetY += 10), this.isTargetTrapped && this.targetExists ? Color.GREEN.getRGB() : Color.RED.getRGB(), true);
    }

    private int getNameColor() {
        if (this.mode.getValue() == ColorMode.CUSTOM) {
            return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB();
        }
        return Global.getGlobalColor().getRGB();
    }

    private int getPingColor(int ping) {
        if (ping >= 0 && ping <= 80) {
            return Color.GREEN.getRGB();
        }
        if (ping >= 81 && ping <= 125) {
            return Color.YELLOW.getRGB();
        }
        if (ping >= 126) {
            return Color.RED.getRGB();
        }
        return Color.WHITE.getRGB();
    }

    private int calculatePing() {
        if (mc.getConnection() != null && mc.getConnection().getPlayerInfo(DotGod.mc.player.getUniqueID()) != null) {
            return mc.getConnection().getPlayerInfo(DotGod.mc.player.getUniqueID()).getResponseTime();
        }
        return -1;
    }

    public static enum ColorMode {
        CUSTOM,
        GLOBAL;

    }
}
