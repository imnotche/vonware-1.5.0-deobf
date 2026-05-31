package fat.vonware.util;

import fat.vonware.util.ColorUtil;
import fat.vonware.util.Interpolation;
import fat.vonware.util.RenderUtil;
import fat.vonware.util.Util;
import java.awt.Color;
import java.util.Objects;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import org.lwjgl.opengl.GL11;

public class RenderMethods
implements Util {
    public static Entity getEntity() {
        return mc.getRenderViewEntity() == null ? RenderMethods.mc.player : mc.getRenderViewEntity();
    }

    public static void glColor(Color color) {
        GL11.glColor4f((float)((float)color.getRed() / 255.0f), (float)((float)color.getGreen() / 255.0f), (float)((float)color.getBlue() / 255.0f), (float)((float)color.getAlpha() / 255.0f));
    }

    public static void glColor(int color) {
        float red = (float)(color >> 16 & 0xFF) / 255.0f;
        float green = (float)(color >> 8 & 0xFF) / 255.0f;
        float blue = (float)(color & 0xFF) / 255.0f;
        float alpha = (float)(color >> 24 & 0xFF) / 255.0f;
        GL11.glColor4f((float)red, (float)green, (float)blue, (float)alpha);
    }

    public static void startRender() {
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
    }

    public static void endRender() {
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
    }

    public static void drawBlockHighlightAnimation(AxisAlignedBB bbPos, Color color, boolean secondC, Color secondColor, float lineWidth, boolean outline, boolean box, int boxAlpha, boolean depth) {
        AxisAlignedBB bb = Interpolation.interpolateAxis(bbPos);
        RenderUtil.camera.setPosition(Objects.requireNonNull(RenderUtil.mc.getRenderViewEntity()).posX, RenderUtil.mc.getRenderViewEntity().posY, RenderUtil.mc.getRenderViewEntity().posZ);
        if (RenderUtil.camera.isBoundingBoxInFrustum(bbPos)) {
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            if (depth) {
                GlStateManager.enableDepth();
                GlStateManager.tryBlendFuncSeparate((int)770, (int)771, (int)0, (int)1);
                GlStateManager.disableTexture2D();
                GlStateManager.depthMask((boolean)true);
            } else {
                GlStateManager.disableDepth();
                GlStateManager.tryBlendFuncSeparate((int)770, (int)771, (int)0, (int)1);
                GlStateManager.disableTexture2D();
                GlStateManager.depthMask((boolean)false);
            }
            GL11.glEnable((int)2848);
            GL11.glHint((int)3154, (int)4354);
            GL11.glLineWidth((float)lineWidth);
            if (box) {
                RenderMethods.color(new Color(color.getRed(), color.getGreen(), color.getBlue(), boxAlpha));
                RenderMethods.fillBox(bb);
            }
            if (outline) {
                RenderMethods.drawBlockOutline(bb, secondC ? secondColor : color, lineWidth, false);
            }
            GL11.glDisable((int)2848);
            GlStateManager.depthMask((boolean)true);
            GlStateManager.enableDepth();
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }

    public static void drawBlockOutline(AxisAlignedBB bb, Color color, float lineWidth, boolean depth) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2896);
        GL11.glDisable((int)3553);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        GL11.glLineWidth((float)lineWidth);
        RenderMethods.color(color);
        RenderMethods.fillOutline(bb);
        GL11.glLineWidth((float)1.0f);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)2929);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }

    public static void drawBox(AxisAlignedBB bb) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2896);
        GL11.glDisable((int)3553);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        RenderMethods.fillBox(bb);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)2929);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }

    public static void drawBox(AxisAlignedBB bb, Color color) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2896);
        GL11.glDisable((int)3553);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        RenderMethods.color(color);
        RenderMethods.fillBox(bb);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)2929);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }

    public static void drawOutline(AxisAlignedBB bb, float lineWidth) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2896);
        GL11.glDisable((int)3553);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        GL11.glLineWidth((float)lineWidth);
        RenderMethods.fillOutline(bb);
        GL11.glLineWidth((float)1.0f);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)2929);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }

    public static void drawCross(AxisAlignedBB bb, float lineWidth, Color color) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2896);
        GL11.glDisable((int)3553);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        GL11.glLineWidth((float)lineWidth);
        RenderMethods.color(color);
        RenderMethods.fillCross(bb);
        GL11.glLineWidth((float)1.0f);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)2929);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }

    public static void fillCross(AxisAlignedBB bb) {
        if (bb != null) {
            GL11.glBegin((int)1);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glEnd();
        }
    }

    public static void drawOutline(AxisAlignedBB bb, float lineWidth, Color color) {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2896);
        GL11.glDisable((int)3553);
        GL11.glEnable((int)2848);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        GL11.glLineWidth((float)lineWidth);
        RenderMethods.color(color);
        RenderMethods.fillOutline(bb);
        GL11.glLineWidth((float)1.0f);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2896);
        GL11.glEnable((int)2929);
        GL11.glDepthMask((boolean)true);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }

    public static void fillOutline(AxisAlignedBB bb) {
        if (bb != null) {
            GL11.glBegin((int)1);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.minY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.minZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.maxX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.maxZ);
            GL11.glVertex3d((double)bb.minX, (double)bb.maxY, (double)bb.minZ);
            GL11.glEnd();
        }
    }

    public static void fillBox(AxisAlignedBB boundingBox) {
        if (boundingBox != null) {
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.maxY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
            GL11.glBegin((int)7);
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.minZ));
            GL11.glVertex3d((double)((float)boundingBox.minX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glVertex3d((double)((float)boundingBox.maxX), (double)((float)boundingBox.minY), (double)((float)boundingBox.maxZ));
            GL11.glEnd();
        }
    }

    public static void color(Color color) {
        GL11.glColor4f((float)((float)color.getRed() / 255.0f), (float)((float)color.getGreen() / 255.0f), (float)((float)color.getBlue() / 255.0f), (float)((float)color.getAlpha() / 255.0f));
    }

    public static void color(int color) {
        float[] color4f = ColorUtil.toArray(color);
        GL11.glColor4f((float)color4f[0], (float)color4f[1], (float)color4f[2], (float)color4f[3]);
    }

    public static void color(float r, float g, float b, float a) {
        GL11.glColor4f((float)r, (float)g, (float)b, (float)a);
    }
}
