package fat.vonware.features.modules.render;

import fat.vonware.event.events.TotemPopEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class PopChams
extends Module {
    public static PopChams INSTANCE;
    public final Setting<Float> fadeTime = new Setting<Float>("Fade-Time", Float.valueOf(1.5f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public final Setting<Boolean> selfPop = new Setting<Boolean>("Self-Pop", false);
    public final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    public final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    public final Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    public final Setting<Integer> alpha = new Setting<Integer>("Alpha", 70, 0, 255);
    public final Setting<Integer> olRed = new Setting<Integer>("OL-Red", 255, 0, 255);
    public final Setting<Integer> olGreen = new Setting<Integer>("OL-Green", 255, 0, 255);
    public final Setting<Integer> olBlue = new Setting<Integer>("OL-Blue", 255, 0, 255);
    public final Setting<Integer> olAlpha = new Setting<Integer>("OL-Alpha", 190, 0, 255);
    public final Setting<Double> yAnimations = new Setting<Double>("Y-Animation", 0.0, -7.0, 7.0);
    public List<PopData> popDataList = new ArrayList<PopData>();

    public PopChams() {
        super("PopChams", "Chams but pop", Module.Category.RENDER, true, false, false);
        INSTANCE = this;
        this.register(this.fadeTime);
        this.register(this.selfPop);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        this.register(this.olRed);
        this.register(this.olGreen);
        this.register(this.olBlue);
        this.register(this.olAlpha);
        this.register(this.yAnimations);
    }

    @SubscribeEvent
    public void onTotemPop(TotemPopEvent event) {
        this.popDataList.add(new PopData(event.getEntity(), System.currentTimeMillis(), event.getEntity().posX, event.getEntity().posY, event.getEntity().posZ, event.getEntity() instanceof AbstractClientPlayer && ((AbstractClientPlayer)event.getEntity()).getSkinType().equals("slim")));
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        try {
            for (PopData data : this.popDataList) {
                EntityPlayer player = data.getPlayer();
                if (player == PopChams.mc.player && !this.selfPop.getValue().booleanValue()) continue;
                ModelPlayer model = data.getModel();
                double x = data.getX() - PopChams.mc.getRenderManager().viewerPosX;
                double y = data.getY() - PopChams.mc.getRenderManager().viewerPosY;
                y += this.yAnimations.getValue() * (double)(System.currentTimeMillis() - data.getTime()) / ((double)this.fadeTime.getValue().floatValue() * 1000.0);
                double z = data.getZ() - PopChams.mc.getRenderManager().viewerPosZ;
                GlStateManager.pushMatrix();
                GL11.glPushAttrib((int)1048575);
                GL11.glPushMatrix();
                GL11.glDisable((int)3008);
                GL11.glEnable((int)3042);
                GL11.glBlendFunc((int)770, (int)771);
                GL11.glDisable((int)3553);
                GL11.glDisable((int)2929);
                GL11.glDepthMask((boolean)false);
                GL11.glEnable((int)2884);
                GL11.glEnable((int)2848);
                GL11.glHint((int)3154, (int)4353);
                GL11.glDisable((int)2896);
                GlStateManager.translate((double)x, (double)y, (double)z);
                GlStateManager.rotate((float)(180.0f - data.yaw), (float)0.0f, (float)1.0f, (float)0.0f);
                Color boxColor = this.getColor();
                Color outlineColor = this.getOutlineColor();
                float maxBoxAlpha = boxColor.getAlpha();
                float maxOutlineAlpha = outlineColor.getAlpha();
                float alphaBoxAmount = maxBoxAlpha / (this.fadeTime.getValue().floatValue() * 1000.0f);
                float alphaOutlineAmount = maxOutlineAlpha / (this.fadeTime.getValue().floatValue() * 1000.0f);
                int fadeBoxAlpha = MathHelper.clamp((int)((int)((double)alphaBoxAmount * ((double)data.getTime() + (double)this.fadeTime.getValue().floatValue() * 1000.0 - (double)System.currentTimeMillis()))), (int)0, (int)((int)maxBoxAlpha));
                int fadeOutlineAlpha = MathHelper.clamp((int)((int)((double)alphaOutlineAmount * ((double)data.getTime() + (double)this.fadeTime.getValue().floatValue() * 1000.0 - (double)System.currentTimeMillis()))), (int)0, (int)((int)maxOutlineAlpha));
                Color box = new Color(boxColor.getRed(), boxColor.getGreen(), boxColor.getBlue(), fadeBoxAlpha);
                Color out = new Color(outlineColor.getRed(), outlineColor.getGreen(), outlineColor.getBlue(), fadeOutlineAlpha);
                GlStateManager.enableRescaleNormal();
                GlStateManager.scale((float)-1.0f, (float)-1.0f, (float)1.0f);
                double widthX = player.getEntityBoundingBox().maxX - player.getRenderBoundingBox().minX + 1.0;
                double widthZ = player.getEntityBoundingBox().maxZ - player.getEntityBoundingBox().minZ + 1.0;
                GlStateManager.scale((double)widthX, (double)player.height, (double)widthZ);
                GlStateManager.translate((float)0.0f, (float)-1.501f, (float)0.0f);
                PopChams.color(box);
                GL11.glPolygonMode((int)1032, (int)6914);
                model.render((Entity)data.player, data.limbSwing, data.limbSwingAmount, (float)data.ticksExisted, data.yawHead, data.pitch, 0.0625f);
                PopChams.color(out);
                GL11.glLineWidth((float)2.0f);
                GL11.glPolygonMode((int)1032, (int)6913);
                model.render((Entity)data.player, data.limbSwing, data.limbSwingAmount, (float)data.ticksExisted, data.yawHead, data.pitch, 0.0625f);
                GL11.glEnable((int)2896);
                GL11.glDisable((int)2848);
                GL11.glEnable((int)3553);
                GL11.glEnable((int)2929);
                GL11.glDisable((int)3042);
                GL11.glEnable((int)3008);
                GL11.glDepthMask((boolean)true);
                GL11.glCullFace((int)1029);
                GL11.glPopMatrix();
                GL11.glPopAttrib();
                GlStateManager.popMatrix();
            }
            this.popDataList.removeIf(e -> (double)e.getTime() + (double)this.fadeTime.getValue().floatValue() * 1000.0 < (double)System.currentTimeMillis());
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static void color(Color color) {
        GL11.glColor4f((float)((float)color.getRed() / 255.0f), (float)((float)color.getGreen() / 255.0f), (float)((float)color.getBlue() / 255.0f), (float)((float)color.getAlpha() / 255.0f));
    }

    public Color getColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue());
    }

    public Color getOutlineColor() {
        return new Color(this.olRed.getValue(), this.olGreen.getValue(), this.olBlue.getValue(), this.olAlpha.getValue());
    }

    public static class PopData {
        public EntityPlayer player;
        public ModelPlayer model;
        public long time;
        public float limbSwing;
        public float yaw;
        public float limbSwingAmount;
        public float yawHead;
        public float pitch;
        public int ticksExisted;
        public double x;
        public double y;
        public double z;

        public PopData(EntityPlayer player, long time, double x, double y, double z, boolean slim) {
            this.player = player;
            this.time = time;
            this.x = x;
            this.y = y - (player.isSneaking() ? 0.125 : 0.0);
            this.z = z;
            this.model = new ModelPlayer(0.0f, ((AbstractClientPlayer)player).getSkinType().equalsIgnoreCase("slim"));
            this.model.bipedBodyWear.showModel = false;
            this.model.bipedHeadwear.showModel = true;
            this.model.bipedHead.showModel = false;
            this.model.bipedRightArmwear.showModel = false;
            this.model.bipedRightLegwear.showModel = false;
            this.model.bipedLeftArmwear.showModel = false;
            this.model.bipedLeftLegwear.showModel = false;
            this.limbSwing = player.limbSwing;
            this.limbSwingAmount = player.limbSwingAmount;
            this.ticksExisted = player.ticksExisted;
            this.yawHead = player.rotationYawHead;
            this.pitch = player.rotationPitch;
            this.yaw = player.rotationYaw;
        }

        public EntityPlayer getPlayer() {
            return this.player;
        }

        public long getTime() {
            return this.time;
        }

        public double getX() {
            return this.x;
        }

        public double getY() {
            return this.y;
        }

        public double getZ() {
            return this.z;
        }

        public ModelPlayer getModel() {
            return this.model;
        }
    }
}
