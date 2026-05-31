package fat.vonware.util;

import fat.vonware.util.ColorUtil;
import fat.vonware.util.Util;
import java.awt.Color;
import java.awt.Rectangle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class Render2DMethods
implements Util {
    private static final Tessellator tessellator = Tessellator.getInstance();

    public static void drawNameTagRect(float left, float top, float right, float bottom, int color, int border, float width) {
        Render2DMethods.quickDrawRect(left, top, right, bottom, color, false);
        GL11.glLineWidth(width);
        Render2DMethods.quickDrawRect(left, top, right, bottom, border, true);
    }

    public static void quickDrawRect(float x, float y, float x2, float y2, int color, boolean line) {
        float a = (float)(color >> 24 & 0xFF) / 255.0f;
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        bufferbuilder.begin(line ? 2 : 7, DefaultVertexFormats.POSITION_COLOR);
        bufferbuilder.pos(x, y2, 0.0).color(r, g, b, a).endVertex();
        bufferbuilder.pos(x2, y2, 0.0).color(r, g, b, a).endVertex();
        bufferbuilder.pos(x2, y, 0.0).color(r, g, b, a).endVertex();
        bufferbuilder.pos(x, y, 0.0).color(r, g, b, a).endVertex();
        tessellator.draw();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRect(Rectangle rectangle, int color) {
        Render2DMethods.drawRect(rectangle.x, rectangle.y, rectangle.x + rectangle.width, rectangle.y + rectangle.height, color);
    }

    public static void drawRect(float x, float y, float x1, float y1, int color, float lineWidth) {
        float alpha = (float)(color >> 24 & 0xFF) / 255.0f;
        float red = (float)(color >> 16 & 0xFF) / 255.0f;
        float green = (float)(color >> 8 & 0xFF) / 255.0f;
        float blue = (float)(color & 0xFF) / 255.0f;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GL11.glLineWidth(lineWidth);
        BufferBuilder builder = tessellator.getBuffer();
        builder.begin(7, DefaultVertexFormats.POSITION_COLOR);
        builder.pos(x, y1, 0.0).color(red, green, blue, alpha).endVertex();
        builder.pos(x1, y1, 0.0).color(red, green, blue, alpha).endVertex();
        builder.pos(x1, y, 0.0).color(red, green, blue, alpha).endVertex();
        builder.pos(x, y, 0.0).color(red, green, blue, alpha).endVertex();
        tessellator.draw();
        GL11.glLineWidth(1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRect(float x, float y, float x1, float y1, int color) {
        float alpha = (float)(color >> 24 & 0xFF) / 255.0f;
        float red = (float)(color >> 16 & 0xFF) / 255.0f;
        float green = (float)(color >> 8 & 0xFF) / 255.0f;
        float blue = (float)(color & 0xFF) / 255.0f;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        BufferBuilder builder = tessellator.getBuffer();
        builder.begin(7, DefaultVertexFormats.POSITION_COLOR);
        builder.pos(x, y1, 0.0).color(red, green, blue, alpha).endVertex();
        builder.pos(x1, y1, 0.0).color(red, green, blue, alpha).endVertex();
        builder.pos(x1, y, 0.0).color(red, green, blue, alpha).endVertex();
        builder.pos(x, y, 0.0).color(red, green, blue, alpha).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRect(float x, float y, float x1, float y1) {
        BufferBuilder builder = tessellator.getBuffer();
        builder.begin(7, DefaultVertexFormats.POSITION);
        builder.pos(x, y1, 0.0).endVertex();
        builder.pos(x1, y1, 0.0).endVertex();
        builder.pos(x1, y, 0.0).endVertex();
        builder.pos(x, y, 0.0).endVertex();
        tessellator.draw();
    }

    public static void drawOutline(float x, float y, float width, float height, float lineWidth, int color) {
        Render2DMethods.drawRect(x + lineWidth, y, x - lineWidth, y + lineWidth, color);
        Render2DMethods.drawRect(x + lineWidth, y, width - lineWidth, y + lineWidth, color);
        Render2DMethods.drawRect(x, y, x + lineWidth, height, color);
        Render2DMethods.drawRect(width - lineWidth, y, width, height, color);
        Render2DMethods.drawRect(x + lineWidth, height - lineWidth, width - lineWidth, height, color);
    }

    public static void drawBorderedRect(float x, float y, float x1, float y1, int insideC, int borderC) {
        Render2DMethods.enableGL2D();
        GL11.glScalef(0.5f, 0.5f, 0.5f);
        Render2DMethods.drawVLine(x *= 2.0f, y *= 2.0f, (y1 *= 2.0f) - 1.0f, borderC);
        Render2DMethods.drawVLine((x1 *= 2.0f) - 1.0f, y, y1, borderC);
        Render2DMethods.drawHLine(x, x1 - 1.0f, y, borderC);
        Render2DMethods.drawHLine(x, x1 - 2.0f, y1 - 1.0f, borderC);
        Render2DMethods.drawRect(x + 1.0f, y + 1.0f, x1 - 1.0f, y1 - 1.0f, insideC);
        GL11.glScalef(2.0f, 2.0f, 2.0f);
        Render2DMethods.disableGL2D();
    }

    public static void disableGL2D(boolean ignored) {
        GL11.glEnable(3553);
        GL11.glDisable(3042);
        GL11.glEnable(2929);
        GL11.glDisable(2848);
        GL11.glHint(3154, 4352);
        GL11.glHint(3155, 4352);
    }

    public static void enableGL2D(boolean ignored) {
        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glBlendFunc(770, 771);
        GL11.glDepthMask(true);
        GL11.glEnable(2848);
        GL11.glHint(3154, 4354);
        GL11.glHint(3155, 4354);
    }

    public static void drawRect(float x, float y, float x1, float y1, int color, int ignored) {
        Render2DMethods.enableGL2D(false);
        Render2DMethods.glColor(color);
        GL11.glBegin(7);
        GL11.glVertex2f(x, y1);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x1, y);
        GL11.glVertex2f(x, y);
        GL11.glEnd();
        Render2DMethods.disableGL2D(false);
    }

    public static void enableGL2D() {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }

    public static void disableGL2D() {
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawGradientRect(float left, float top, float right, float bottom, boolean sideways, int topColor, int bottomColor) {
        float alpha = (float)(topColor >> 24 & 0xFF) / 255.0f;
        float red = (float)(topColor >> 16 & 0xFF) / 255.0f;
        float green = (float)(topColor >> 8 & 0xFF) / 255.0f;
        float blue = (float)(topColor & 0xFF) / 255.0f;
        float alpha2 = (float)(bottomColor >> 24 & 0xFF) / 255.0f;
        float red2 = (float)(bottomColor >> 16 & 0xFF) / 255.0f;
        float green2 = (float)(bottomColor >> 8 & 0xFF) / 255.0f;
        float blue2 = (float)(bottomColor & 0xFF) / 255.0f;
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.shadeModel(7425);
        BufferBuilder builder = tessellator.getBuffer();
        builder.begin(7, DefaultVertexFormats.POSITION_COLOR);
        if (sideways) {
            builder.pos(left, top, 0.0).color(red, green, blue, alpha).endVertex();
            builder.pos(left, bottom, 0.0).color(red, green, blue, alpha).endVertex();
            builder.pos(right, bottom, 0.0).color(red2, green2, blue2, alpha2).endVertex();
            builder.pos(right, top, 0.0).color(red2, green2, blue2, alpha2).endVertex();
        } else {
            builder.pos(right, top, 0.0).color(red, green, blue, alpha).endVertex();
            builder.pos(left, top, 0.0).color(red, green, blue, alpha).endVertex();
            builder.pos(left, bottom, 0.0).color(red2, green2, blue2, alpha2).endVertex();
            builder.pos(right, bottom, 0.0).color(red2, green2, blue2, alpha2).endVertex();
        }
        tessellator.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawGlow(double x, double y, double x1, double y1, int color) {
        Color col = new Color(color);
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.shadeModel(7425);
        Render2DMethods.drawVGradientRect((int)x, (int)y, (int)x1, (int)(y + (y1 - y) / 2.0), color, ColorUtil.changeAlpha(new Color(color), 0).getRGB());
        Render2DMethods.drawVGradientRect((int)x, (int)(y + (y1 - y) / 2.0), (int)x1, (int)y1, color, ColorUtil.changeAlpha(new Color(color), 0).getRGB());
        int radius = (int)((y1 - y) / 2.0);
        Render2DMethods.drawPolygonPart(x, y + (y1 - y) / 2.0, radius, 0, color, ColorUtil.changeAlpha(new Color(color), 0).getRGB());
        Render2DMethods.drawPolygonPart(x, y + (y1 - y) / 2.0, radius, 1, color, ColorUtil.changeAlpha(new Color(color), 0).getRGB());
        Render2DMethods.drawPolygonPart(x1, y + (y1 - y) / 2.0, radius, 2, color, ColorUtil.changeAlpha(new Color(color), 0).getRGB());
        Render2DMethods.drawPolygonPart(x1, y + (y1 - y) / 2.0, radius, 3, color, ColorUtil.changeAlpha(new Color(color), 0).getRGB());
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }

    public static void drawVGradientRect(float left, float top, float right, float bottom, int startColor, int endColor) {
        float f = (float)(startColor >> 24 & 0xFF) / 255.0f;
        float f2 = (float)(startColor >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(startColor >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(startColor & 0xFF) / 255.0f;
        float f5 = (float)(endColor >> 24 & 0xFF) / 255.0f;
        float f6 = (float)(endColor >> 16 & 0xFF) / 255.0f;
        float f7 = (float)(endColor >> 8 & 0xFF) / 255.0f;
        float f8 = (float)(endColor & 0xFF) / 255.0f;
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.shadeModel(7425);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
        bufferbuilder.pos(right, top, 0.0).color(f2, f3, f4, f).endVertex();
        bufferbuilder.pos(left, top, 0.0).color(f2, f3, f4, f).endVertex();
        bufferbuilder.pos(left, bottom, 0.0).color(f6, f7, f8, f5).endVertex();
        bufferbuilder.pos(right, bottom, 0.0).color(f6, f7, f8, f5).endVertex();
        tessellator.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }

    public static void drawPolygonPart(double x, double y, int radius, int part, int color, int endcolor) {
        float alpha = (float)(color >> 24 & 0xFF) / 255.0f;
        float red = (float)(color >> 16 & 0xFF) / 255.0f;
        float green = (float)(color >> 8 & 0xFF) / 255.0f;
        float blue = (float)(color & 0xFF) / 255.0f;
        float alpha2 = (float)(endcolor >> 24 & 0xFF) / 255.0f;
        float red2 = (float)(endcolor >> 16 & 0xFF) / 255.0f;
        float green2 = (float)(endcolor >> 8 & 0xFF) / 255.0f;
        float blue2 = (float)(endcolor & 0xFF) / 255.0f;
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.shadeModel(7425);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(6, DefaultVertexFormats.POSITION_COLOR);
        bufferbuilder.pos(x, y, 0.0).color(red, green, blue, alpha).endVertex();
        for (int i = part * 90; i <= part * 90 + 90; ++i) {
            double angle = Math.PI * 2 * (double)i / 360.0 + Math.toRadians(180.0);
            bufferbuilder.pos(x + Math.sin(angle) * (double)radius, y + Math.cos(angle) * (double)radius, 0.0).color(red2, green2, blue2, alpha2).endVertex();
        }
        tessellator.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }

    public static void drawHLine(float x, float y, float x1, int y1) {
        if (y < x) {
            float var5 = x;
            x = y;
            y = var5;
        }
        Render2DMethods.drawRect(x, x1, y + 1.0f, x1 + 1.0f, y1);
    }

    public static void drawVLine(float x, float y, float x1, int y1) {
        if (x1 < y) {
            float var5 = y;
            y = x1;
            x1 = var5;
        }
        Render2DMethods.drawRect(x, y + 1.0f, x + 1.0f, x1, y1);
    }

    public static void glColor(int hex) {
        GL11.glColor4f((float)(hex >> 24 & 0xFF) / 255.0f, (float)(hex >> 8 & 0xFF) / 255.0f, (float)(hex & 0xFF) / 255.0f, (float)(hex >> 24 & 0xFF) / 255.0f);
    }
}
