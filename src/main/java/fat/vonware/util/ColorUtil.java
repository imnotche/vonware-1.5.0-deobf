package fat.vonware.util;

import fat.vonware.features.modules.client.ClickGui;
import java.awt.Color;
import net.minecraft.util.math.MathHelper;

public class ColorUtil {
    public static Color rainbow(int delay) {
        double rainbowState = Math.ceil((double)(System.currentTimeMillis() + (long)delay) / 20.0);
        return Color.getHSBColor((float)((rainbowState %= 360.0) / 360.0), ClickGui.getInstance().rainbowSaturation.getValue().floatValue() / 255.0f, ClickGui.getInstance().rainbowBrightness.getValue().floatValue() / 255.0f);
    }

    public static int injectAlpha(int color, int alpha) {
        return ColorUtil.toRGBA(new Color(color).getRed(), new Color(color).getGreen(), new Color(color).getBlue(), alpha);
    }

    public static int toARGB(int r, int g, int b, int a) {
        return new Color(r, g, b, a).getRGB();
    }

    public static int toRGBA(int r, int g, int b) {
        return ColorUtil.toRGBA(r, g, b, 255);
    }

    public static int toRGBA(int r, int g, int b, int a) {
        return (r << 16) + (g << 8) + b + (a << 24);
    }

    public static int toRGBA(float r, float g, float b, float a) {
        return ColorUtil.toRGBA((int)(r * 255.0f), (int)(g * 255.0f), (int)(b * 255.0f), (int)(a * 255.0f));
    }

    public static Color pulseColor(Color color, int n, int n2) {
        float[] fArray = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), fArray);
        float f = Math.abs(((float)(System.currentTimeMillis() % 2000L) / Float.intBitsToFloat(Float.floatToIntBits(0.0013786979f) ^ 0x7ECEB56D) + (float)n / (float)n2 * Float.intBitsToFloat(Float.floatToIntBits(0.09192204f) ^ 0x7DBC419F)) % Float.intBitsToFloat(Float.floatToIntBits(0.7858098f) ^ 0x7F492AD5) - Float.intBitsToFloat(Float.floatToIntBits(6.46708f) ^ 0x7F4EF252));
        f = Float.intBitsToFloat(Float.floatToIntBits(18.996923f) ^ 0x7E97F9B3) + Float.intBitsToFloat(Float.floatToIntBits(2.7958195f) ^ 0x7F32EEB5) * f;
        fArray[2] = f % Float.intBitsToFloat(Float.floatToIntBits(0.8992331f) ^ 0x7F663424);
        return new Color(Color.HSBtoRGB(fArray[0], fArray[1], fArray[2]));
    }

    public static double fade(double value, double max) {
        double fadeAmount = ColorUtil.normalize((double)System.currentTimeMillis() - value, max);
        int alpha = (int)(fadeAmount * 255.0);
        alpha = MathHelper.clamp((int)alpha, (int)0, (int)255);
        alpha = 255 - alpha;
        return alpha;
    }

    private static double normalize(double value, double max) {
        return (value - 0.0) / (max - 0.0);
    }

    public static Color changeAlpha(Color origColor, int alpha) {
        return new Color(origColor.getRed(), origColor.getGreen(), origColor.getBlue(), alpha);
    }

    public static float[] toArray(int color) {
        return new float[]{(float)(color >> 16 & 0xFF) / 255.0f, (float)(color >> 8 & 0xFF) / 255.0f, (float)(color & 0xFF) / 255.0f, (float)(color >> 24 & 0xFF) / 255.0f};
    }

    public static Color flowingGradient(long currentTime, int startR, int startG, int startB, int endR, int endG, int endB, int gradientSpeed) {
        float duration = (long)gradientSpeed * 1000L;
        float cycle = (float)currentTime % (2.0f * duration) / duration;
        if (cycle > 1.0f) {
            cycle = 2.0f - cycle;
        }
        int red = (int)((float)startR + (float)(endR - startR) * cycle);
        int green = (int)((float)startG + (float)(endG - startG) * cycle);
        int blue = (int)((float)startB + (float)(endB - startB) * cycle);
        return new Color(red, green, blue);
    }

    public static int toRGBA(float[] colors) {
        if (colors.length != 4) {
            throw new IllegalArgumentException("colors[] must have a length of 4!");
        }
        return ColorUtil.toRGBA(colors[0], colors[1], colors[2], colors[3]);
    }

    public static int toRGBA(double[] colors) {
        if (colors.length != 4) {
            throw new IllegalArgumentException("colors[] must have a length of 4!");
        }
        return ColorUtil.toRGBA((float)colors[0], (float)colors[1], (float)colors[2], (float)colors[3]);
    }

    public static int toRGBA(Color color) {
        return ColorUtil.toRGBA(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    private Color getTransColorGradient(long time, int counter) {
        float speed = 0.001f;
        float hue = (float)((time + (long)(counter * 100)) % 360L) / 360.0f;
        Color[] transColors = new Color[]{new Color(85, 205, 252), new Color(247, 168, 184), new Color(255, 255, 255)};
        int index = (int)(hue * (float)transColors.length % (float)transColors.length);
        int nextIndex = (index + 1) % transColors.length;
        float blend = hue * (float)transColors.length % 1.0f;
        return this.blendColors(transColors[index], transColors[nextIndex], blend);
    }

    private Color blendColors(Color color1, Color color2, float ratio) {
        int red = (int)((float)color1.getRed() * (1.0f - ratio) + (float)color2.getRed() * ratio);
        int green = (int)((float)color1.getGreen() * (1.0f - ratio) + (float)color2.getGreen() * ratio);
        int blue = (int)((float)color1.getBlue() * (1.0f - ratio) + (float)color2.getBlue() * ratio);
        return new Color(red, green, blue);
    }

    public static Color transColor(int delay) {
        Color[] transColors = new Color[]{new Color(85, 205, 252), new Color(247, 168, 184), new Color(255, 255, 255)};
        double time = (double)(System.currentTimeMillis() + (long)delay) / 1000.0;
        int index = (int)(time % (double)transColors.length);
        int nextIndex = (index + 1) % transColors.length;
        float factor = (float)(time % 1.0);
        Color currentColor = transColors[index];
        Color nextColor = transColors[nextIndex];
        int red = (int)((float)currentColor.getRed() * (1.0f - factor) + (float)nextColor.getRed() * factor);
        int green = (int)((float)currentColor.getGreen() * (1.0f - factor) + (float)nextColor.getGreen() * factor);
        int blue = (int)((float)currentColor.getBlue() * (1.0f - factor) + (float)nextColor.getBlue() * factor);
        return new Color(red, green, blue);
    }
}
