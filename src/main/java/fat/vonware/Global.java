package fat.vonware;

import fat.vonware.features.modules.client.ClickGui;
import java.awt.Color;

public class Global {
    public static int getRed() {
        return ClickGui.getInstance().red.getValue();
    }

    public static int getGreen() {
        return ClickGui.getInstance().green.getValue();
    }

    public static int getBlue() {
        return ClickGui.getInstance().blue.getValue();
    }

    public static int getAlpha() {
        return ClickGui.getInstance().alpha.getValue();
    }

    public static Color getGlobalColor() {
        return new Color(Global.getRed(), Global.getGreen(), Global.getBlue());
    }

    public static Color getGlobalColorWithAlpha() {
        return new Color(Global.getRed(), Global.getGreen(), Global.getBlue(), Global.getAlpha());
    }
}
