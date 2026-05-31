package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.RenderMethods;
import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.math.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

public class AuraRender
extends Module {
    protected final Setting<Priority> priority = new Setting<Priority>("Priority", Priority.Distance);
    protected final Setting<RenderMode> renderMode = new Setting<RenderMode>("Render Mode", RenderMode.Jello);
    public final Setting<Float> width = new Setting<Float>("Width", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(1.0f), v -> this.renderMode.getValue() == RenderMode.Jello);
    public final Setting<Float> height = new Setting<Float>("Height", Float.valueOf(2.0f), Float.valueOf(0.1f), Float.valueOf(2.0f), v -> this.renderMode.getValue() == RenderMode.Jello);
    public final Setting<Float> range = new Setting<Float>("Range", Float.valueOf(6.0f), Float.valueOf(0.0f), Float.valueOf(12.0f), v -> this.renderMode.getValue() == RenderMode.Jello);
    public final Setting<Float> speed = new Setting<Float>("Speed", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(5.0f), v -> this.renderMode.getValue() == RenderMode.Jello);
    public final Setting<Boolean> globalColor = new Setting<Boolean>("Global", false);
    public final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalColor.getValue() == false);
    public final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalColor.getValue() == false);
    public final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalColor.getValue() == false);
    public final Setting<Integer> outlineAlpha = new Setting<Integer>("Outline Alpha", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.renderMode.getValue() == RenderMode.Outline || this.renderMode.getValue() == RenderMode.Both);
    private final Setting<Float> lineWidth = new Setting<Float>("LineWidth", Float.valueOf(0.1f), Float.valueOf(0.1f), Float.valueOf(5.0f), v -> this.renderMode.getValue() == RenderMode.Outline || this.renderMode.getValue() == RenderMode.Both);
    public final Setting<Integer> boxAlpha = new Setting<Integer>("Box Alpha", Integer.valueOf(60), Integer.valueOf(0), Integer.valueOf(255), v -> this.renderMode.getValue() == RenderMode.Box || this.renderMode.getValue() == RenderMode.Both);

    public AuraRender() {
        super("AuraRender", "Render for Aura", Module.Category.RENDER, true, false, false);
        this.register(this.width);
        this.register(this.height);
        this.register(this.range);
        this.register(this.speed);
        this.register(this.globalColor);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.priority);
        this.register(this.renderMode);
        this.register(this.outlineAlpha);
        this.register(this.lineWidth);
        this.register(this.boxAlpha);
    }

    private EntityPlayer getPriorityPlayer() {
        EntityPlayer target = null;
        double closestDistance = Double.MAX_VALUE;
        float lowestHealth = Float.MAX_VALUE;
        float renderRange = this.range.getValue().floatValue();
        for (Entity entity : AuraRender.mc.world.loadedEntityList) {
            EntityPlayer player;
            double distance;
            if (!(entity instanceof EntityPlayer) || entity == AuraRender.mc.player || Vonware.friendManager.isFriend((EntityPlayer)entity) || (distance = AuraRender.mc.player.getDistanceSq((Entity)(player = (EntityPlayer)entity))) > (double)(renderRange * renderRange)) continue;
            switch (this.priority.getValue()) {
                case Distance: {
                    if (!(distance < closestDistance)) break;
                    closestDistance = distance;
                    target = player;
                    break;
                }
                case Health: {
                    float playerHealth = player.getHealth();
                    if (!(playerHealth < lowestHealth)) break;
                    lowestHealth = playerHealth;
                    target = player;
                }
            }
        }
        return target;
    }

    private Color getRenderColor() {
        return this.globalColor.getValue() != false ? Global.getGlobalColor() : new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    private void renderBoxAndOutline(EntityPlayer player) {
        AxisAlignedBB bb = player.getEntityBoundingBox().offset(-AuraRender.mc.getRenderManager().viewerPosX, -AuraRender.mc.getRenderManager().viewerPosY, -AuraRender.mc.getRenderManager().viewerPosZ);
        Color boxColor = new Color(this.getRenderColor().getRed(), this.getRenderColor().getGreen(), this.getRenderColor().getBlue(), this.boxAlpha.getValue());
        Color outlineColor = new Color(this.getRenderColor().getRed(), this.getRenderColor().getGreen(), this.getRenderColor().getBlue(), this.outlineAlpha.getValue());
        RenderMethods.drawBox(bb, boxColor);
        RenderMethods.drawOutline(bb, this.lineWidth.getValue().floatValue(), outlineColor);
    }

    @Override
    public void onRender3D(Render3DEvent render3DEvent) {
        ItemStack heldItem = AuraRender.mc.player.getHeldItemMainhand();
        if (!(heldItem.getItem() instanceof ItemSword)) {
            return;
        }
        EntityPlayer targetPlayer = this.getPriorityPlayer();
        if (targetPlayer == null) {
            return;
        }
        switch (this.renderMode.getValue()) {
            case Jello: {
                this.renderJello(targetPlayer);
                break;
            }
            case Outline: {
                AxisAlignedBB bbOutline = targetPlayer.getEntityBoundingBox().offset(-AuraRender.mc.getRenderManager().viewerPosX, -AuraRender.mc.getRenderManager().viewerPosY, -AuraRender.mc.getRenderManager().viewerPosZ);
                Color outlineColor = new Color(this.getRenderColor().getRed(), this.getRenderColor().getGreen(), this.getRenderColor().getBlue(), this.outlineAlpha.getValue());
                RenderMethods.drawOutline(bbOutline, this.lineWidth.getValue().floatValue(), outlineColor);
                break;
            }
            case Box: {
                AxisAlignedBB bbBox = targetPlayer.getEntityBoundingBox().offset(-AuraRender.mc.getRenderManager().viewerPosX, -AuraRender.mc.getRenderManager().viewerPosY, -AuraRender.mc.getRenderManager().viewerPosZ);
                Color boxColor = new Color(this.getRenderColor().getRed(), this.getRenderColor().getGreen(), this.getRenderColor().getBlue(), this.boxAlpha.getValue());
                RenderMethods.drawBox(bbBox, boxColor);
                break;
            }
            case Both: {
                this.renderBoxAndOutline(targetPlayer);
            }
        }
    }

    private double easeInOutQuad(double d) {
        return d < 0.5 ? 2.0 * d * d : 1.0 - Math.pow(-2.0 * d + 2.0, 2.0) / 2.0;
    }

    private void renderJello(EntityPlayer targetPlayer) {
        double d = 1500.0 / (double)this.speed.getValue().floatValue();
        double d2 = (double)System.currentTimeMillis() % d;
        boolean bl = d2 > d / 2.0;
        double d3 = d2 / (d / 2.0);
        d3 = !bl ? 1.0 - d3 : d3 - 1.0;
        d3 = this.easeInOutQuad(d3);
        AuraRender.mc.entityRenderer.disableLightmap();
        GL11.glPushMatrix();
        GL11.glDisable((int)3553);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glEnable((int)2848);
        GL11.glEnable((int)3042);
        GL11.glDisable((int)2929);
        GL11.glDisable((int)2884);
        GL11.glShadeModel((int)7425);
        AuraRender.mc.entityRenderer.disableLightmap();
        float d4 = this.width.getValue().floatValue();
        float d5 = this.height.getValue().floatValue();
        double d6 = targetPlayer.lastTickPosX + (targetPlayer.posX - targetPlayer.lastTickPosX) * (double)mc.getRenderPartialTicks() - AuraRender.mc.getRenderManager().viewerPosX;
        double d7 = targetPlayer.lastTickPosY + (targetPlayer.posY - targetPlayer.lastTickPosY) * (double)mc.getRenderPartialTicks() - AuraRender.mc.getRenderManager().viewerPosY + (double)d5 * d3;
        double d8 = targetPlayer.lastTickPosZ + (targetPlayer.posZ - targetPlayer.lastTickPosZ) * (double)mc.getRenderPartialTicks() - AuraRender.mc.getRenderManager().viewerPosZ;
        double d9 = (double)d5 / 3.0 * (d3 > 0.5 ? 1.0 - d3 : d3) * (double)(bl ? -1 : 1);
        for (int i = 0; i < 360; i += 5) {
            Color color = this.globalColor.getValue() != false ? Global.getGlobalColor() : new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
            double d10 = d6 - Math.sin((double)i * Math.PI / 180.0) * (double)d4;
            double d11 = d8 + Math.cos((double)i * Math.PI / 180.0) * (double)d4;
            double d12 = d6 - Math.sin((double)(i - 5) * Math.PI / 180.0) * (double)d4;
            double d13 = d8 + Math.cos((double)(i - 5) * Math.PI / 180.0) * (double)d4;
            GL11.glBegin((int)7);
            GL11.glColor4f((float)((float)ColorUtil.pulseColor(color, 200, 1).getRed() / 255.0f), (float)((float)ColorUtil.pulseColor(color, 200, 1).getGreen() / 255.0f), (float)((float)ColorUtil.pulseColor(color, 200, 1).getBlue() / 255.0f), (float)0.0f);
            GL11.glVertex3d((double)d10, (double)(d7 + d9), (double)d11);
            GL11.glVertex3d((double)d12, (double)(d7 + d9), (double)d13);
            GL11.glColor4f((float)((float)ColorUtil.pulseColor(color, 200, 1).getRed() / 255.0f), (float)((float)ColorUtil.pulseColor(color, 200, 1).getGreen() / 255.0f), (float)((float)ColorUtil.pulseColor(color, 200, 1).getBlue() / 255.0f), (float)200.0f);
            GL11.glVertex3d((double)d12, (double)d7, (double)d13);
            GL11.glVertex3d((double)d10, (double)d7, (double)d11);
            GL11.glEnd();
            GL11.glBegin((int)2);
            GL11.glVertex3d((double)d12, (double)d7, (double)d13);
            GL11.glVertex3d((double)d10, (double)d7, (double)d11);
            GL11.glEnd();
        }
        GL11.glEnable((int)2884);
        GL11.glShadeModel((int)7424);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GL11.glEnable((int)2929);
        GL11.glDisable((int)2848);
        GL11.glDisable((int)3042);
        GL11.glEnable((int)3553);
        GL11.glPopMatrix();
    }

    public static enum RenderMode {
        Jello,
        Outline,
        Box,
        Both;

    }

    public static enum Priority {
        Distance,
        Health;

    }
}
