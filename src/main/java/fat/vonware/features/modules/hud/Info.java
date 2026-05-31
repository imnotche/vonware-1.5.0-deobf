package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.TextFormatting;

public class Info
extends HudModule {
    private final Setting<Boolean> speed = new Setting<Boolean>("Speed", Boolean.valueOf(true), "Your speed");
    private final Setting<Boolean> ping = new Setting<Boolean>("Ping", Boolean.valueOf(true), "Your response time to the server.");
    private final Setting<Boolean> tps = new Setting<Boolean>("TPS", Boolean.valueOf(false), "Ticks per second of the server.");
    private final Setting<Boolean> fps = new Setting<Boolean>("FPS", Boolean.valueOf(true), "Your frames per second.");
    private final Setting<Potions> potions = new Setting<Potions>("Potions", Potions.WHITE, "Your active potions");
    private final Setting<Boolean> gray = new Setting<Boolean>("Gray", Boolean.valueOf(false), "Makes the text elements gray but not numerical values");

    public Info() {
        super("Info", "Renders info elements on your screen", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.speed);
        this.register(this.ping);
        this.register(this.tps);
        this.register(this.fps);
        this.register(this.potions);
        this.register(this.gray);
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (Info.fullNullCheck()) {
            return;
        }
        int width = this.renderer.scaledWidth;
        int height = this.renderer.scaledHeight;
        ArrayList<TextElement> textElements = new ArrayList<TextElement>();
        this.addTextElement(textElements, "Speed ", Vonware.speedManager.getSpeedKpH() + " km/h", this.speed.getValue());
        this.addTextElement(textElements, "TPS ", Vonware.serverManager.getTPS() + " [" + Vonware.serverManager.getCurrentTps() + "]", this.tps.getValue());
        this.addTextElement(textElements, "Ping ", Vonware.serverManager.getPing() + "ms", this.ping.getValue());
        this.addTextElement(textElements, "FPS ", String.valueOf(Minecraft.getDebugFPS()), this.fps.getValue());
        textElements.sort(Comparator.comparingInt(e -> -e.width));
        int lineHeight = 10;
        int padding = 2;
        int yPosition = height - 2;
        if (Info.mc.ingameGUI.getChatGUI().getChatOpen()) {
            yPosition -= 12;
        }
        if (this.potions.getValue() != Potions.OFF) {
            String color = this.potions.getValue() == Potions.GRAY ? TextFormatting.GRAY.toString() : TextFormatting.WHITE.toString();
            boolean brackets = this.potions.getValue() == Potions.BRACKETED;
            for (PotionEffect effect : Info.mc.player.getActivePotionEffects()) {
                String potStr = I18n.format((String)effect.getEffectName(), (Object[])new Object[0]) + (effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "") + " " + color + (brackets ? TextFormatting.GRAY + "[" + TextFormatting.WHITE : "") + Potion.getPotionDurationString((PotionEffect)effect, (float)1.0f) + (brackets ? TextFormatting.GRAY + "]" : "");
                int potionWidth = this.renderer.getStringWidth(potStr);
                int xPosition = Math.max(width - potionWidth - 2, 2);
                int potionColor = this.potions.getValue() != Potions.NONE ? effect.getPotion().getLiquidColor() : Global.getGlobalColor().getRGB();
                this.renderer.drawString(potStr, xPosition, yPosition - lineHeight, potionColor, true);
                yPosition -= lineHeight;
            }
        }
        int counter = 0;
        for (TextElement textElement : textElements) {
            int xPosition = Math.max(width - textElement.width - 2, 2);
            String prefixColor = this.gray.getValue() != false ? TextFormatting.GRAY.toString() : "";
            int elementColor = ClickGui.getInstance().rainbow.getValue() != false ? ColorUtil.rainbow(counter * ClickGui.getInstance().rainbowHue.getValue()).getRGB() : ColorUtil.toRGBA(ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue());
            this.renderer.drawString(prefixColor + textElement.prefix, xPosition, yPosition - lineHeight, elementColor, true);
            this.renderer.drawString(TextFormatting.WHITE + textElement.value, xPosition + this.renderer.getStringWidth(textElement.prefix), yPosition - lineHeight, 0xFFFFFF, true);
            yPosition -= lineHeight;
            ++counter;
        }
    }

    private void addTextElement(List<TextElement> textElements, String prefix, String value, boolean condition) {
        if (condition) {
            String fullText = prefix + value;
            textElements.add(new TextElement(prefix, value, this.renderer.getStringWidth(fullText)));
        }
    }

    public static enum Potions {
        OFF,
        NONE,
        WHITE,
        GRAY,
        BRACKETED;

    }

    private static class TextElement {
        String prefix;
        String value;
        int width;

        TextElement(String prefix, String value, int width) {
            this.prefix = prefix;
            this.value = value;
            this.width = width;
        }
    }
}
