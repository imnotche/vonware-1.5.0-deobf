package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.DeathEvent;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.Interpolation;
import fat.vonware.util.RenderMethods;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class Skeleton
extends Module {
    public Setting<Boolean> globalColor = new Setting<Boolean>("Global", true);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalColor.getValue() == false);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalColor.getValue() == false);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.globalColor.getValue() == false);
    private final Setting<Integer> friendRed = new Setting<Integer>("F-Red", 102, 0, 255);
    private final Setting<Integer> friendGreen = new Setting<Integer>("F-Green", 255, 0, 255);
    private final Setting<Integer> friendBlue = new Setting<Integer>("F-Blue", 255, 0, 255);
    private final Setting<Float> lineWidth = new Setting<Float>("", Float.valueOf(1.2f), Float.valueOf(0.1f), Float.valueOf(4.0f));
    protected final Map<EntityPlayer, float[][]> rotationList;

    public Skeleton() {
        super("Skeleton", "", Module.Category.RENDER, true, false, false);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.friendRed);
        this.register(this.friendGreen);
        this.register(this.friendBlue);
        this.register(this.lineWidth);
        this.register(this.globalColor);
        this.rotationList = new HashMap<EntityPlayer, float[][]>();
    }

    protected Color getColor() {
        if (this.globalColor.getValue().booleanValue()) {
            return Global.getGlobalColor();
        }
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    protected Color getFriendColour() {
        return new Color(this.friendRed.getValue(), this.friendGreen.getValue(), this.friendBlue.getValue());
    }

    public void onRenderModel(ModelBase modelBase, Entity entity) {
        if (entity instanceof EntityPlayer && modelBase instanceof ModelBiped) {
            this.rotationList.put((EntityPlayer)entity, this.getBipedRotations((ModelBiped)modelBase));
        }
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        boolean lightning = GL11.glIsEnabled((int)2896);
        boolean blend = GL11.glIsEnabled((int)3042);
        boolean texture = GL11.glIsEnabled((int)3553);
        boolean depth = GL11.glIsEnabled((int)2929);
        boolean lineSmooth = GL11.glIsEnabled((int)2848);
        if (lightning) {
            GL11.glDisable((int)2896);
        }
        if (!blend) {
            GL11.glEnable((int)3042);
        }
        GL11.glLineWidth((float)this.getLineWidth());
        if (texture) {
            GL11.glDisable((int)3553);
        }
        if (depth) {
            GL11.glDisable((int)2929);
        }
        if (!lineSmooth) {
            GL11.glEnable((int)2848);
        }
        GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GL11.glHint((int)3154, (int)4354);
        GlStateManager.depthMask((boolean)false);
        Entity renderEntity = RenderMethods.getEntity();
        Frustum frustum = Interpolation.createFrustum(renderEntity);
        List<EntityPlayer> playerList = Skeleton.mc.world.playerEntities;
        EntityPlayerSP o = Skeleton.mc.player;
        this.rotationList.keySet().removeIf(player -> player == null || player.equals(o) || player.isPlayerSleeping() || player.isSpectator() || EntityUtil.isDead((Entity)player));
        for (EntityPlayer player2 : playerList) {
            AxisAlignedBB bb;
            if (player2 == null || !frustum.isBoundingBoxInFrustum(bb = player2.getEntityBoundingBox()) || this.rotationList.get(player2) == null) continue;
            this.renderSkeleton(player2, this.rotationList.get(player2));
        }
        GlStateManager.depthMask((boolean)true);
        if (!lineSmooth) {
            GL11.glDisable((int)2848);
        }
        if (depth) {
            GL11.glEnable((int)2929);
        }
        if (texture) {
            GL11.glEnable((int)3553);
        }
        if (!blend) {
            GL11.glDisable((int)3042);
        }
        if (lightning) {
            GL11.glEnable((int)2896);
        }
    }

    @SubscribeEvent
    public void onDeath(DeathEvent event) {
        if (event.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = event.getEntity();
            this.rotationList.keySet().remove(player);
        }
    }

    protected void renderSkeleton(EntityPlayer player, float[][] rotations) {
        float sneak;
        GlStateManager.pushMatrix();
        if (Vonware.friendManager.isFriend(player)) {
            Color frdColor = this.getFriendColour();
            GlStateManager.color((float)((float)frdColor.getRed() / 255.0f), (float)((float)frdColor.getGreen() / 255.0f), (float)((float)frdColor.getBlue() / 255.0f), (float)((float)this.getColor().getAlpha() / 255.0f));
        } else {
            Color color = this.getColor();
            GlStateManager.color((float)((float)color.getRed() / 255.0f), (float)((float)color.getGreen() / 255.0f), (float)((float)color.getBlue() / 255.0f), (float)((float)color.getAlpha() / 255.0f));
        }
        Vec3d interpolateEntity = Interpolation.interpolateEntity((Entity)player);
        GlStateManager.translate((double)interpolateEntity.x, (double)interpolateEntity.y, (double)interpolateEntity.z);
        GlStateManager.rotate((float)(-player.renderYawOffset), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.translate((double)0.0, (double)0.0, (double)(player.isSneaking() ? -0.235 : 0.0));
        float f = sneak = player.isSneaking() ? 0.6f : 0.75f;
        if (player.isElytraFlying()) {
            float f2 = (float)player.getTicksElytraFlying() + mc.getRenderPartialTicks();
            float f22 = MathHelper.clamp((float)(f2 * f2 / 100.0f), (float)0.0f, (float)1.0f);
            GlStateManager.rotate((float)(f22 * (90.0f - player.rotationPitch)), (float)1.0f, (float)0.0f, (float)0.0f);
            Vec3d vec3d = player.getLook(mc.getRenderPartialTicks());
            double d0 = player.motionX * player.motionX + player.motionZ * player.motionZ;
            double d2 = vec3d.x * vec3d.x + vec3d.z * vec3d.z;
            if (d0 > 0.0 && d2 > 0.0) {
                double d3 = (player.motionX * vec3d.x + player.motionZ * vec3d.z) / (Math.sqrt(d0) * Math.sqrt(d2));
                double d4 = player.motionX * vec3d.z - player.motionZ * vec3d.x;
                GlStateManager.rotate((float)((float)(Math.signum(d4) * Math.acos(d3)) * 180.0f / (float)Math.PI), (float)0.0f, (float)1.0f, (float)0.0f);
            }
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)-0.125, (double)sneak, (double)0.0);
        if (rotations[3][0] != 0.0f) {
            GlStateManager.rotate((float)(rotations[3][0] * 57.295776f), (float)1.0f, (float)0.0f, (float)0.0f);
        }
        if (rotations[3][1] != 0.0f) {
            GlStateManager.rotate((float)(rotations[3][1] * 57.295776f), (float)0.0f, (float)1.0f, (float)0.0f);
        }
        if (rotations[3][2] != 0.0f) {
            GlStateManager.rotate((float)(rotations[3][2] * 57.295776f), (float)0.0f, (float)0.0f, (float)1.0f);
        }
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)0.0, (double)0.0);
        GL11.glVertex2d((double)0.0, (double)(-sneak));
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)0.125, (double)sneak, (double)0.0);
        if (rotations[4][0] != 0.0f) {
            GlStateManager.rotate((float)(rotations[4][0] * 57.295776f), (float)1.0f, (float)0.0f, (float)0.0f);
        }
        if (rotations[4][1] != 0.0f) {
            GlStateManager.rotate((float)(rotations[4][1] * 57.295776f), (float)0.0f, (float)1.0f, (float)0.0f);
        }
        if (rotations[4][2] != 0.0f) {
            GlStateManager.rotate((float)(rotations[4][2] * 57.295776f), (float)0.0f, (float)0.0f, (float)1.0f);
        }
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)0.0, (double)0.0);
        GL11.glVertex2d((double)0.0, (double)(-sneak));
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.translate((double)0.0, (double)0.0, (double)(player.isSneaking() ? 0.25 : 0.0));
        GlStateManager.pushMatrix();
        double sneakOffset = 0.0;
        if (player.isSneaking()) {
            sneakOffset = -0.05;
        }
        GlStateManager.translate((double)0.0, (double)sneakOffset, (double)(player.isSneaking() ? -0.01725 : 0.0));
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)-0.375, (double)((double)sneak + 0.55), (double)0.0);
        if (rotations[1][0] != 0.0f) {
            GlStateManager.rotate((float)(rotations[1][0] * 57.295776f), (float)1.0f, (float)0.0f, (float)0.0f);
        }
        if (rotations[1][1] != 0.0f) {
            GlStateManager.rotate((float)(rotations[1][1] * 57.295776f), (float)0.0f, (float)1.0f, (float)0.0f);
        }
        if (rotations[1][2] != 0.0f) {
            GlStateManager.rotate((float)(-rotations[1][2] * 57.295776f), (float)0.0f, (float)0.0f, (float)1.0f);
        }
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)0.0, (double)0.0);
        GL11.glVertex2d((double)0.0, (double)-0.5);
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)0.375, (double)((double)sneak + 0.55), (double)0.0);
        if (rotations[2][0] != 0.0f) {
            GlStateManager.rotate((float)(rotations[2][0] * 57.295776f), (float)1.0f, (float)0.0f, (float)0.0f);
        }
        if (rotations[2][1] != 0.0f) {
            GlStateManager.rotate((float)(rotations[2][1] * 57.295776f), (float)0.0f, (float)1.0f, (float)0.0f);
        }
        if (rotations[2][2] != 0.0f) {
            GlStateManager.rotate((float)(-rotations[2][2] * 57.295776f), (float)0.0f, (float)0.0f, (float)1.0f);
        }
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)0.0, (double)0.0);
        GL11.glVertex2d((double)0.0, (double)-0.5);
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)0.0, (double)((double)sneak + 0.55), (double)0.0);
        if (rotations[0][0] != 0.0f) {
            GlStateManager.rotate((float)(rotations[0][0] * 57.295776f), (float)1.0f, (float)0.0f, (float)0.0f);
        }
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)0.0, (double)0.0);
        GL11.glVertex2d((double)0.0, (double)0.3);
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.popMatrix();
        GlStateManager.rotate((float)(player.isSneaking() ? 25.0f : 0.0f), (float)1.0f, (float)0.0f, (float)0.0f);
        if (player.isSneaking()) {
            sneakOffset = -0.16175;
        }
        GlStateManager.translate((double)0.0, (double)sneakOffset, (double)(player.isSneaking() ? -0.48025 : 0.0));
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)0.0, (double)sneak, (double)0.0);
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)-0.125, (double)0.0);
        GL11.glVertex2d((double)0.125, (double)0.0);
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)0.0, (double)sneak, (double)0.0);
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)0.0, (double)0.0);
        GL11.glVertex2d((double)0.0, (double)0.55);
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)0.0, (double)((double)sneak + 0.55), (double)0.0);
        GlStateManager.glBegin((int)3);
        GL11.glVertex2d((double)-0.375, (double)0.0);
        GL11.glVertex2d((double)0.375, (double)0.0);
        GlStateManager.glEnd();
        GlStateManager.popMatrix();
        GlStateManager.popMatrix();
    }

    private float[][] getBipedRotations(ModelBiped biped) {
        float[][] rotations = new float[5][];
        float[] headRotation = new float[]{biped.bipedHead.rotateAngleX, biped.bipedHead.rotateAngleY, biped.bipedHead.rotateAngleZ};
        rotations[0] = headRotation;
        float[] rightArmRotation = new float[]{biped.bipedRightArm.rotateAngleX, biped.bipedRightArm.rotateAngleY, biped.bipedRightArm.rotateAngleZ};
        rotations[1] = rightArmRotation;
        float[] leftArmRotation = new float[]{biped.bipedLeftArm.rotateAngleX, biped.bipedLeftArm.rotateAngleY, biped.bipedLeftArm.rotateAngleZ};
        rotations[2] = leftArmRotation;
        float[] rightLegRotation = new float[]{biped.bipedRightLeg.rotateAngleX, biped.bipedRightLeg.rotateAngleY, biped.bipedRightLeg.rotateAngleZ};
        rotations[3] = rightLegRotation;
        float[] leftLegRotation = new float[]{biped.bipedLeftLeg.rotateAngleX, biped.bipedLeftLeg.rotateAngleY, biped.bipedLeftLeg.rotateAngleZ};
        rotations[4] = leftLegRotation;
        return rotations;
    }

    protected float getLineWidth() {
        return this.lineWidth.getValue().floatValue();
    }
}
