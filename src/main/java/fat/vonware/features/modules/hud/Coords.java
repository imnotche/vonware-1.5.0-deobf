package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.RenderMethods;
import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

public class Coords
extends HudModule {
    private final Setting<Brackets> brackets = new Setting<Brackets>("BracketsColor", Brackets.GRAY, "Color of the brackets for arraylist and coordinates");
    private final Setting<Boolean> netherCoords = new Setting<Boolean>("NetherCoords", Boolean.valueOf(true), "Draws our nether coordinates");
    private final Setting<Boolean> rotations = new Setting<Boolean>("Rotations", Boolean.valueOf(false), "Draws yaw and pitch");
    private final Setting<Boolean> direction = new Setting<Boolean>("Direction", Boolean.valueOf(false), "Draws the direction you are looking");

    public Coords() {
        super("Coords", "Draws coordinates", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.brackets);
        this.register(this.netherCoords);
        this.register(this.rotations);
        this.register(this.direction);
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        boolean dir;
        Entity player = RenderMethods.getEntity();
        Color globalColor = Global.getGlobalColor();
        int globalColorInt = globalColor.getRGB() & 0xFFFFFF;
        String coordsString = "XYZ " + this.getInfoColour(true) + this.getRoundedDouble(player.posX) + this.brackets.getValue().getColor() + ", " + this.getInfoColour(true) + this.getRoundedDouble(player.posY) + this.brackets.getValue().getColor() + ", " + this.getInfoColour(true) + this.getRoundedDouble(player.posZ);
        if (this.netherCoords.getValue().booleanValue()) {
            coordsString = coordsString + this.brackets.getValue().getColor() + " [" + this.getInfoColour(true) + this.getRoundedDouble(this.getDimensionCoord(player.posX)) + this.brackets.getValue().getColor() + ", " + this.getInfoColour(true) + this.getRoundedDouble(this.getDimensionCoord(player.posZ)) + this.brackets.getValue().getColor() + "]";
        }
        String directionString = this.getDirectionString();
        boolean chatOpen = Coords.mc.ingameGUI.getChatGUI().getChatOpen();
        float x = ((Float)this.x.getValue()).floatValue();
        float y = ((Float)this.y.getValue()).floatValue();
        if (chatOpen) {
            y -= 12.0f;
        }
        if (this.rotations.getValue().booleanValue()) {
            if (chatOpen) {
                Vonware.textManager.drawString(this.getInfoColour(false) + "Yaw: " + this.getInfoColour(true) + String.format("%.2f", Float.valueOf(MathHelper.wrapDegrees((float)player.rotationYaw))) + this.getInfoColour(false) + " Pitch: " + this.getInfoColour(true) + String.format("%.2f", Float.valueOf(MathHelper.wrapDegrees((float)player.rotationPitch))), x, y - 10.0f, globalColorInt, true);
            } else {
                Vonware.textManager.drawString(this.getInfoColour(false) + "Yaw: " + this.getInfoColour(true) + String.format("%.2f", Float.valueOf(MathHelper.wrapDegrees((float)player.rotationYaw))), x, y - 20.0f, globalColorInt, true);
                Vonware.textManager.drawString(this.getInfoColour(false) + "Pitch: " + this.getInfoColour(true) + String.format("%.2f", Float.valueOf(MathHelper.wrapDegrees((float)player.rotationPitch))), x, y - 10.0f, globalColorInt, true);
            }
        }
        if (dir = this.direction.getValue().booleanValue()) {
            String finalString = coordsString + directionString;
            Vonware.textManager.drawString(finalString, x, y, globalColorInt, true);
        } else {
            Vonware.textManager.drawString(coordsString, x, y, globalColorInt, true);
        }
    }

    private double getDimensionCoord(double coord) {
        if (Coords.mc.player.dimension == -1) {
            return coord * 8.0;
        }
        if (Coords.mc.player.dimension == 0) {
            return coord / 8.0;
        }
        return coord;
    }

    private String getRoundedDouble(double pos) {
        return String.format("%.2f", pos);
    }

    private String getDirectionString() {
        switch (Coords.mc.player.getHorizontalFacing()) {
            case SOUTH: {
                return this.brackets.getValue().getColor() + " [" + this.getInfoColour(true) + "+Z" + this.brackets.getValue().getColor() + "]";
            }
            case WEST: {
                return this.brackets.getValue().getColor() + " [" + this.getInfoColour(true) + "-X" + this.brackets.getValue().getColor() + "]";
            }
            case NORTH: {
                return this.brackets.getValue().getColor() + " [" + this.getInfoColour(true) + "-Z" + this.brackets.getValue().getColor() + "]";
            }
        }
        return this.brackets.getValue().getColor() + " [" + this.getInfoColour(true) + "+X" + this.brackets.getValue().getColor() + "]";
    }

    public String getInfoColour(boolean white) {
        if (white) {
            return TextFormatting.WHITE.toString();
        }
        return TextFormatting.RESET.toString();
    }

    public static enum Brackets {
        WHITE(TextFormatting.WHITE.toString()),
        GRAY(TextFormatting.GRAY.toString()),
        DARK_GRAY(TextFormatting.DARK_GRAY.toString());

        final String s;

        private Brackets(String s) {
            this.s = s;
        }

        public String getColor() {
            return this.s;
        }
    }
}
