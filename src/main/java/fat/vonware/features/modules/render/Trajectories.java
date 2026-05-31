package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Interpolation;
import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemLingeringPotion;
import net.minecraft.item.ItemSplashPotion;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class Trajectories
extends Module {
    protected final Setting<ColorMode> mode = new Setting<ColorMode>("Player Color", ColorMode.GLOBAL);
    public Setting<Boolean> prediction = new Setting<Boolean>("Prediction", true);
    public Setting<Boolean> landing = new Setting<Boolean>("Landing", true);
    public Setting<Boolean> outline = new Setting<Boolean>("Outline", false);
    public Setting<Float> lineWidth = new Setting<Float>("LineWidth", Float.valueOf(1.5f), Float.valueOf(1.0f), Float.valueOf(5.0f));
    public Setting<Float> outlineWidth = new Setting<Float>("OutlineWidth", Float.valueOf(0.5f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public Setting<Float> scale = new Setting<Float>("Scale", Float.valueOf(0.5f), Float.valueOf(0.1f), Float.valueOf(3.0f));
    private final Setting<Integer> boxRed = new Setting<Integer>("BoxRed", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.landing.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> boxGreen = new Setting<Integer>("BoxGreen", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.landing.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> boxBlue = new Setting<Integer>("BoxBlue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.landing.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> boxAlpha = new Setting<Integer>("BoxAlpha", Integer.valueOf(75), Integer.valueOf(0), Integer.valueOf(255), v -> this.landing.getValue());
    private final Setting<Integer> outlineRed = new Setting<Integer>("OutlineRed", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.outline.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> outlineGreen = new Setting<Integer>("OutlineGreen", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.outline.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> outlineBlue = new Setting<Integer>("OutlineBlue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.outline.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> outlineAlpha = new Setting<Integer>("OutlineAlpha", Integer.valueOf(150), Integer.valueOf(0), Integer.valueOf(255), v -> this.outline.getValue());
    private final Setting<Integer> predictRed = new Setting<Integer>("PredictRed", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.prediction.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> predictGreen = new Setting<Integer>("PredictGreen", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.prediction.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> predictBlue = new Setting<Integer>("PredictBlue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.prediction.getValue() != false && this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> predictAlpha = new Setting<Integer>("PredictAlpha", Integer.valueOf(150), Integer.valueOf(0), Integer.valueOf(255), v -> this.prediction.getValue());

    public Trajectories() {
        super("Trajectories", "meow", Module.Category.RENDER, true, false, false);
        this.register(this.prediction);
        this.register(this.landing);
        this.register(this.outline);
        this.register(this.lineWidth);
        this.register(this.outlineWidth);
        this.register(this.scale);
        this.register(this.boxRed);
        this.register(this.boxGreen);
        this.register(this.boxBlue);
        this.register(this.boxAlpha);
        this.register(this.outlineRed);
        this.register(this.outlineGreen);
        this.register(this.outlineBlue);
        this.register(this.outlineAlpha);
        this.register(this.predictRed);
        this.register(this.predictGreen);
        this.register(this.predictBlue);
        this.register(this.predictAlpha);
        this.register(this.mode);
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (!(this.isHolding((Item)Items.BOW) && Trajectories.mc.player.isHandActive() || this.isHolding(Items.SNOWBALL) || this.isHolding(Items.ENDER_PEARL) || this.isHolding(Items.EGG) || this.isHolding(Items.EXPERIENCE_BOTTLE))) {
            return;
        }
        Item item = Trajectories.mc.player.getHeldItemMainhand().getItem();
        boolean bow = this.isHolding((Item)Items.BOW);
        double interpolationX = Interpolation.getRenderPosX();
        double interpolationY = Interpolation.getRenderPosY();
        double interpolationZ = Interpolation.getRenderPosZ();
        double posX = interpolationX - (double)(MathHelper.cos((float)(Trajectories.mc.player.rotationYaw / 180.0f * (float)Math.PI)) * 0.16f);
        double posY = interpolationY + (double)Trajectories.mc.player.getEyeHeight() - 0.1000000014901161;
        double posZ = interpolationZ - (double)(MathHelper.sin((float)(Trajectories.mc.player.rotationYaw / 180.0f * (float)Math.PI)) * 0.16f);
        float maxDist = this.getDistance(item);
        double motionX = -MathHelper.sin((float)(Trajectories.mc.player.rotationYaw / 180.0f * (float)Math.PI)) * MathHelper.cos((float)(Trajectories.mc.player.rotationPitch / 180.0f * (float)Math.PI)) * maxDist;
        double motionY = -MathHelper.sin((float)((Trajectories.mc.player.rotationPitch - (float)this.getThrowPitch(item)) / 180.0f * 3.141593f)) * maxDist;
        double motionZ = MathHelper.cos((float)(Trajectories.mc.player.rotationYaw / 180.0f * (float)Math.PI)) * MathHelper.cos((float)(Trajectories.mc.player.rotationPitch / 180.0f * (float)Math.PI)) * maxDist;
        float power = this.calculatePower();
        float distance = MathHelper.sqrt((double)(motionX * motionX + motionY * motionY + motionZ * motionZ));
        float pow = (item instanceof ItemBow ? power * 2.0f : 1.0f) * this.getThrowVelocity(item);
        motionX /= (double)distance;
        motionY /= (double)distance;
        motionZ /= (double)distance;
        motionY *= (double)pow;
        motionZ *= (double)pow;
        motionX *= (double)pow;
        if (!Trajectories.mc.player.onGround) {
            motionY += Trajectories.mc.player.motionY;
        }
        this.setup(this.lineWidth.getValue().floatValue());
        boolean hasLanded = false;
        RayTraceResult landingPosition = null;
        while (!hasLanded && posY > 0.0) {
            Vec3d present = new Vec3d(posX, posY, posZ);
            Vec3d future = new Vec3d(posX + motionX, posY + motionY, posZ + motionZ);
            RayTraceResult possibleLandingStrip = Trajectories.mc.world.rayTraceBlocks(present, future, false, true, false);
            if (possibleLandingStrip != null) {
                if (possibleLandingStrip.typeOfHit != RayTraceResult.Type.MISS) {
                    landingPosition = possibleLandingStrip;
                    hasLanded = true;
                }
            } else {
                float size = bow ? 0.3f : 0.25f;
                AxisAlignedBB arrowBox = new AxisAlignedBB(posX - (double)size, posY - (double)size, posZ - (double)size, posX + (double)size, posY + (double)size, posZ + (double)size);
                ArrayList<Entity> entities = this.getEntitiesWithinAABB(arrowBox.offset(motionX, motionY, motionZ).expand(1.0, 1.0, 1.0));
                for (Entity entity : entities) {
                    AxisAlignedBB var8;
                    RayTraceResult possibleEntityLanding;
                    if (!entity.canBeCollidedWith() || entity == Trajectories.mc.player || (possibleEntityLanding = (var8 = entity.getEntityBoundingBox().expand((double)0.2f, (double)0.2f, (double)0.2f)).calculateIntercept(present, future)) == null) continue;
                    hasLanded = true;
                    landingPosition = possibleEntityLanding;
                }
            }
            posX += motionX;
            posY += motionY;
            posZ += motionZ;
            motionX *= (double)0.99f;
            motionY *= (double)0.99f;
            motionZ *= (double)0.99f;
            motionY -= (double)this.getGravity(Trajectories.mc.player.getHeldItemMainhand().getItem());
            if (!this.prediction.getValue().booleanValue()) continue;
            if (this.mode.getValue() == ColorMode.CUSTOM) {
                GL11.glColor4f((float)((float)this.predictRed.getValue().intValue() / 255.0f), (float)((float)this.predictGreen.getValue().intValue() / 255.0f), (float)((float)this.predictBlue.getValue().intValue() / 255.0f), (float)((float)this.predictAlpha.getValue().intValue() / 255.0f));
            } else {
                Color globalColor = Global.getGlobalColor();
                GL11.glColor4f((float)((float)globalColor.getRed() / 255.0f), (float)((float)globalColor.getGreen() / 255.0f), (float)((float)globalColor.getBlue() / 255.0f), (float)((float)this.predictAlpha.getValue().intValue() / 255.0f));
            }
            GL11.glVertex3d((double)(posX - interpolationX), (double)(posY - interpolationY), (double)(posZ - interpolationZ));
        }
        GL11.glEnd();
        GL11.glPushMatrix();
        GL11.glTranslated((double)(posX - interpolationX), (double)(posY - interpolationY), (double)(posZ - interpolationZ));
        if (this.landing.getValue().booleanValue() && landingPosition != null && landingPosition.typeOfHit == RayTraceResult.Type.BLOCK) {
            Color globalColor;
            int land = landingPosition.sideHit.getIndex();
            switch (land) {
                case 1: {
                    GL11.glRotatef((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                    break;
                }
                case 2: {
                    GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                    break;
                }
                case 3: {
                    GL11.glRotatef((float)-90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                    break;
                }
                case 4: {
                    GL11.glRotatef((float)-90.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                    break;
                }
                case 5: {
                    GL11.glRotatef((float)90.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                }
            }
            GL11.glRotatef((float)-90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
            GL11.glScalef((float)(this.scale.getValue().floatValue() / 10.0f), (float)(this.scale.getValue().floatValue() / 10.0f), (float)(this.scale.getValue().floatValue() / 10.0f));
            if (this.outline.getValue().booleanValue()) {
                if (this.mode.getValue() == ColorMode.CUSTOM) {
                    Trajectories.outline(new Color(this.outlineRed.getValue(), this.outlineGreen.getValue(), this.outlineBlue.getValue(), this.outlineAlpha.getValue()).getRGB(), this.outlineWidth.getValue().floatValue());
                } else {
                    globalColor = Global.getGlobalColor();
                    Trajectories.outline(new Color(globalColor.getRed(), globalColor.getGreen(), globalColor.getBlue(), this.outlineAlpha.getValue()).getRGB(), this.outlineWidth.getValue().floatValue());
                }
            }
            if (this.mode.getValue() == ColorMode.CUSTOM) {
                Trajectories.box(-8.25f, -8.25f, 8.25f, 8.25f, new Color(this.boxRed.getValue(), this.boxGreen.getValue(), this.boxBlue.getValue(), this.boxAlpha.getValue()).getRGB());
            } else {
                globalColor = Global.getGlobalColor();
                Trajectories.box(-8.25f, -8.25f, 8.25f, 8.25f, new Color(globalColor.getRed(), globalColor.getGreen(), globalColor.getBlue(), this.boxAlpha.getValue()).getRGB());
            }
        }
        GL11.glPopMatrix();
        GL11.glDisable((int)3042);
        GL11.glDepthMask((boolean)true);
        GL11.glEnable((int)3553);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GL11.glEnable((int)2929);
        GL11.glDisable((int)2848);
        GL11.glPopMatrix();
    }

    private void setup(float width) {
        GL11.glEnable((int)3553);
        GL11.glDisable((int)2896);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glPushMatrix();
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GL11.glDisable((int)3553);
        GL11.glDepthMask((boolean)false);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glEnable((int)3042);
        GL11.glLineWidth((float)width);
        GL11.glBegin((int)3);
    }

    private boolean isHolding(Item item) {
        return Trajectories.mc.player.getHeldItem(EnumHand.MAIN_HAND).getItem() == item || Trajectories.mc.player.getHeldItem(EnumHand.OFF_HAND).getItem() == item;
    }

    private static void outline(int color, float thickness) {
        Trajectories.box(-8.25f + thickness, 8.25f - thickness, 8.25f, 8.25f, color);
        Trajectories.box(-8.25f + thickness, -8.25f, 8.25f, -8.25f + thickness, color);
        Trajectories.box(-8.25f, -8.25f, -8.25f + thickness, 8.25f, color);
        Trajectories.box(8.25f - thickness, -8.25f + thickness, 8.25f, 8.25f - thickness, color);
    }

    private static void box(float x1, float y1, float x2, float y2, int color) {
        GlStateManager.color((float)0.0f, (float)0.0f, (float)0.0f);
        GL11.glColor4f((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
        float f = (float)(color >> 24 & 0xFF) / 255.0f;
        float f2 = (float)(color >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(color >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(color & 0xFF) / 255.0f;
        GL11.glEnable((int)3042);
        GL11.glDisable((int)3553);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glEnable((int)2848);
        GL11.glPushMatrix();
        GL11.glColor4f((float)f2, (float)f3, (float)f4, (float)f);
        GL11.glBegin((int)7);
        GL11.glVertex2d((double)x2, (double)y1);
        GL11.glVertex2d((double)x1, (double)y1);
        GL11.glVertex2d((double)x1, (double)y2);
        GL11.glVertex2d((double)x2, (double)y2);
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glEnable((int)3553);
        GL11.glDisable((int)3042);
        GL11.glDisable((int)2848);
    }

    protected float calculatePower() {
        int var6 = 72000 - Trajectories.mc.player.getItemInUseCount();
        float power = (float)var6 / 20.0f;
        if ((power = (power * power + power * 2.0f) / 3.0f) > 1.0f) {
            power = 1.0f;
        }
        return power;
    }

    protected int getThrowPitch(Item item) {
        if (item instanceof ItemSplashPotion || item instanceof ItemLingeringPotion || item instanceof ItemExpBottle) {
            return 20;
        }
        return 0;
    }

    protected float getGravity(Item item) {
        if (item instanceof ItemBow || item instanceof ItemSplashPotion || item instanceof ItemLingeringPotion || item instanceof ItemExpBottle) {
            return 0.05f;
        }
        return 0.03f;
    }

    protected float getThrowVelocity(Item item) {
        if (item instanceof ItemSplashPotion || item instanceof ItemLingeringPotion) {
            return 0.5f;
        }
        if (item instanceof ItemExpBottle) {
            return 0.59f;
        }
        return 1.5f;
    }

    protected float getDistance(Item item) {
        return item instanceof ItemBow ? 1.0f : 0.4f;
    }

    protected ArrayList<Entity> getEntitiesWithinAABB(AxisAlignedBB bb) {
        ArrayList<Entity> list = new ArrayList<Entity>();
        int chunkMinX = MathHelper.floor((double)((bb.minX - 2.0) / 16.0));
        int chunkMaxX = MathHelper.floor((double)((bb.maxX + 2.0) / 16.0));
        int chunkMinZ = MathHelper.floor((double)((bb.minZ - 2.0) / 16.0));
        int chunkMaxZ = MathHelper.floor((double)((bb.maxZ + 2.0) / 16.0));
        for (int x = chunkMinX; x <= chunkMaxX; ++x) {
            for (int z = chunkMinZ; z <= chunkMaxZ; ++z) {
                if (Trajectories.mc.world.getChunkProvider().getLoadedChunk(x, z) == null) continue;
                Trajectories.mc.world.getChunk(x, z).getEntitiesWithinAABBForEntity((Entity)Trajectories.mc.player, bb, list, EntitySelectors.NOT_SPECTATING);
            }
        }
        return list;
    }

    public static enum ColorMode {
        CUSTOM,
        GLOBAL;

    }
}
