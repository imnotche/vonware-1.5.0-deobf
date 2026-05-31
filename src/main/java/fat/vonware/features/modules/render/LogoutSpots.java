package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.ConnectionEvent;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Interpolation;
import fat.vonware.util.LogoutSpot;
import fat.vonware.util.MathUtil;
import fat.vonware.util.Render2DMethods;
import fat.vonware.util.RenderMethods;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class LogoutSpots
extends Module {
    public Setting<Boolean> global = new Setting<Boolean>("Global", false);
    public Setting<Boolean> textGlobal = new Setting<Boolean>("Text-Global", false);
    protected final Setting<RenderMode> render = new Setting<RenderMode>("Render Mode", RenderMode.BOX);
    public Setting<Boolean> syncBorder = new Setting<Boolean>("syncBorder", false);
    public Setting<Boolean> message = new Setting<Boolean>("Message", false);
    public Setting<Float> scaling = new Setting<Float>("Scale", Float.valueOf(0.2f), Float.valueOf(0.1f), Float.valueOf(1.0f));
    public Setting<Integer> yOffset = new Setting<Integer>("Y-Offset", 0, 0, 255);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.textGlobal.getValue() == false);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.textGlobal.getValue() == false);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.textGlobal.getValue() == false);
    private final Setting<Integer> outlinered = new Setting<Integer>("O-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.global.getValue() == false);
    private final Setting<Integer> outlinegreen = new Setting<Integer>("O-Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.global.getValue() == false);
    private final Setting<Integer> outlineblue = new Setting<Integer>("O-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.global.getValue() == false);
    private final Setting<Integer> boxred = new Setting<Integer>("Box-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue() == RenderMode.BOX && this.global.getValue() == false);
    private final Setting<Integer> boxgreen = new Setting<Integer>("Box-Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue() == RenderMode.BOX && this.global.getValue() == false);
    private final Setting<Integer> boxblue = new Setting<Integer>("Box-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue() == RenderMode.BOX && this.global.getValue() == false);
    private final Setting<Integer> outlineAlpha = new Setting<Integer>("Alpha", 140, 0, 255);
    private final Setting<Integer> boxAlpha = new Setting<Integer>("Box-Alpha", Integer.valueOf(30), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue() == RenderMode.BOX);
    public final Map<UUID, LogoutSpot> spots;

    public LogoutSpots() {
        super("LogoutSpots", "", Module.Category.RENDER, true, false, false);
        this.register(this.render);
        this.register(this.syncBorder);
        this.register(this.message);
        this.register(this.scaling);
        this.register(this.yOffset);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.outlinered);
        this.register(this.outlinegreen);
        this.register(this.outlineblue);
        this.register(this.boxred);
        this.register(this.boxgreen);
        this.register(this.boxblue);
        this.register(this.outlineAlpha);
        this.register(this.boxAlpha);
        this.register(this.global);
        this.register(this.textGlobal);
        this.spots = new ConcurrentHashMap<UUID, LogoutSpot>();
    }

    protected Color getBoxColorWithoutAlpha() {
        return new Color(this.boxred.getValue(), this.boxgreen.getValue(), this.boxblue.getValue());
    }

    protected Color getOutlineColorWithoutAlpha() {
        return new Color(this.outlinered.getValue(), this.outlinegreen.getValue(), this.outlineblue.getValue());
    }

    protected int getBoxAlpha() {
        return this.boxAlpha.getValue();
    }

    protected int getOutlineAlpha() {
        return this.outlineAlpha.getValue();
    }

    @Override
    @SubscribeEvent
    public void onRender3D(Render3DEvent event) {
        if (LogoutSpots.mc.player.ticksExisted < 20) {
            return;
        }
        if (this.spots.isEmpty()) {
            return;
        }
        ArrayList<LogoutSpot> spotList = new ArrayList<LogoutSpot>(this.spots.values());
        spotList.sort(Comparator.comparing(LogoutSpot::getDistance));
        Frustum frustum = Interpolation.createFrustum(RenderMethods.getEntity());
        for (LogoutSpot spot : spotList) {
            AxisAlignedBB bb = Interpolation.interpolateAxis(spot.getBoundingBox());
            if (!Interpolation.isInCamera(frustum, bb)) continue;
            switch (this.render.getValue()) {
                case BOX: {
                    RenderMethods.startRender();
                    Color boxColor = this.global.getValue() != false ? Global.getGlobalColor() : this.getBoxColorWithoutAlpha();
                    Color outlineColor = this.global.getValue() != false ? Global.getGlobalColor() : this.getOutlineColorWithoutAlpha();
                    RenderMethods.drawBox(bb, new Color(boxColor.getRed(), boxColor.getGreen(), boxColor.getBlue(), this.getBoxAlpha()));
                    RenderMethods.drawOutline(bb, 1.5f, new Color(outlineColor.getRed(), outlineColor.getGreen(), outlineColor.getBlue(), this.getOutlineAlpha()));
                    RenderMethods.endRender();
                    break;
                }
            }
            String text = spot.getName() + " logged out at " + MathUtil.round(spot.getX(), 2) + ", " + MathUtil.round(spot.getY(), 2) + ", " + MathUtil.round(spot.getZ(), 2);
            this.renderNameTag(text, bb);
        }
    }

    @Override
    public void onLogout() {
        this.spots.clear();
    }

    @SubscribeEvent
    public void onConnection(ConnectionEvent event) {
        if (event.getStage() == 0) {
            if (event.getName().equals(mc.getSession().getProfile().getName())) {
                return;
            }
            LogoutSpot spot = this.spots.remove(event.getUuid());
            if (this.message.getValue().booleanValue()) {
                String text;
                if (spot != null) {
                    Vec3d pos = spot.rounded();
                    text = TextFormatting.YELLOW + event.getName() + " is back at: " + pos.x + ", " + pos.y + ", " + pos.z + ".";
                } else {
                    EntityPlayer player = event.getEntity();
                    if (player == null) {
                        return;
                    }
                    text = TextFormatting.YELLOW + player.getName() + " joined at: %s, %s, %s.";
                    text = String.format(text, (int)player.posX, (int)player.posY, (int)player.posZ);
                }
                Vonware.LOGGER.info(text);
            }
        } else if (event.getStage() == 1) {
            EntityPlayer player = event.getEntity();
            if (player != null && player.getName().equals(mc.getSession().getProfile().getName())) {
                return;
            }
            if (this.message.getValue().booleanValue()) {
                String text = null;
                if (player != null) {
                    text = String.format(TextFormatting.YELLOW + player.getName() + " logged out at: %s, %s, %s.", (int)player.posX, (int)player.posY, (int)player.posZ);
                }
                if (text != null) {
                    Vonware.LOGGER.info(text);
                }
            }
            if (player != null) {
                LogoutSpot spot = new LogoutSpot(player);
                this.spots.put(player.getUniqueID(), spot);
            }
        }
    }

    @Override
    public void onDisable() {
        this.spots.clear();
    }

    public void onWorldLoad() {
        this.spots.clear();
    }

    protected Color getTextColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    protected void renderNameTag(String text, AxisAlignedBB interpolated) {
        double x = (interpolated.minX + interpolated.maxX) / 2.0;
        double y = (interpolated.minY + interpolated.maxY) / 2.0;
        double z = (interpolated.minZ + interpolated.maxZ) / 2.0;
        this.renderNameTag(text, x, y - 0.2, z);
    }

    protected void renderNameTag(String name, double x, double y, double z) {
        double distance = RenderMethods.getEntity().getDistance(x + LogoutSpots.mc.getRenderManager().viewerPosX, y + LogoutSpots.mc.getRenderManager().viewerPosY, z + LogoutSpots.mc.getRenderManager().viewerPosZ);
        int width = Vonware.textManager.getStringWidth(name) >> 1;
        double scale = 0.0018 + (double)MathUtil.fixedNametagScaling(this.scaling.getValue().floatValue()) * distance;
        if (distance <= 8.0) {
            scale = 0.0245;
        }
        GlStateManager.pushMatrix();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.translate((float)((float)x), (float)((float)y + 1.4f), (float)((float)z));
        GlStateManager.rotate((float)(-LogoutSpots.mc.getRenderManager().playerViewY), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.rotate((float)LogoutSpots.mc.getRenderManager().playerViewX, (float)(LogoutSpots.mc.gameSettings.thirdPersonView == 2 ? -1.0f : 1.0f), (float)0.0f, (float)0.0f);
        GlStateManager.scale((double)(-scale), (double)(-scale), (double)scale);
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        int borderCol = this.syncBorder.getValue() != false ? Global.getGlobalColor().getRGB() : 0x6F000000;
        Render2DMethods.drawNameTagRect(-width - 2, -(LogoutSpots.mc.fontRenderer.FONT_HEIGHT + this.yOffset.getValue()), (float)width + 2.0f, 1.5f, 0x53000000, borderCol, 1.4f);
        Color textColor = this.textGlobal.getValue() != false ? Global.getGlobalColor() : this.getTextColor();
        Vonware.textManager.drawString(name, -width, -8.0f, textColor.getRGB(), true);
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    public static enum RenderMode {
        BOX;

    }
}
