package fat.vonware.features.modules.hud;

import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class StatusEffect
extends HudModule {
    public Setting<Boolean> speed = new Setting<Boolean>("Speed Status", false);
    public Setting<Boolean> mcFont = new Setting<Boolean>("Mc Font", false);
    public Setting<Boolean> weakness = new Setting<Boolean>("Weakness Status", false);
    public Setting<Integer> potionThreshold = new Setting<Integer>("Potion-Threshold", 20, 0, 60);
    public Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", false);
    public Setting<Integer> redSpeed = new Setting<Integer>("Flash red", Integer.valueOf(5), Integer.valueOf(0), Integer.valueOf(60), v -> this.speed.getValue());
    private final Color[] speedColors = new Color[]{Color.decode("#c0f5fc"), Color.decode("#b3f6ff"), Color.decode("#a1f4ff"), Color.decode("#90e9f5"), Color.decode("#81deeb"), Color.decode("#6bcedb")};
    private final Color[] weaknessColors = new Color[]{Color.decode("#895bc9"), Color.decode("#7e50bf"), Color.decode("#7145b0"), Color.decode("#5c3594"), Color.decode("#4c297d"), Color.decode("#3d1e69")};
    private final Color[] weaknessWornOffColors = new Color[]{Color.decode("#d64f4f"), Color.decode("#ff3333"), Color.decode("#ff0000"), Color.decode("#cc0000"), Color.decode("#990000")};
    private final Color[] redSpeedColors = new Color[]{Color.decode("#d64f4f"), Color.decode("#ff3333"), Color.decode("#ff0000"), Color.decode("#cc0000"), Color.decode("#990000")};
    private long weaknessEndTime = 0L;

    public StatusEffect() {
        super("StatusEffect", "StatusEffect", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.speed);
        this.register(this.weakness);
        this.register(this.potionThreshold);
        this.register(this.autoPosition);
        this.register(this.redSpeed);
        this.register(this.mcFont);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        int remainingSpeedTime;
        super.onRender2D(event);
        this.rect.setX(((Float)this.x.getValue()).floatValue());
        this.rect.setY(((Float)this.y.getValue()).floatValue());
        if (this.autoPosition.getValue().booleanValue()) {
            this.rect.setX(1.0f);
            this.rect.setY(254.0f);
        }
        if (this.speed.getValue().booleanValue() && (remainingSpeedTime = this.getRemainingSpeedTime()) <= this.potionThreshold.getValue()) {
            if (remainingSpeedTime > 0) {
                if (remainingSpeedTime <= this.redSpeed.getValue()) {
                    this.renderText("You have speed for " + remainingSpeedTime + " seconds", this.redSpeedColors, this.rect.getX(), this.rect.getY());
                } else {
                    this.renderText("You have speed for " + remainingSpeedTime + " seconds", this.speedColors, this.rect.getX(), this.rect.getY());
                }
            } else {
                this.renderText("No Speed effect on.", this.speedColors, this.rect.getX(), this.rect.getY());
            }
        }
        if (this.weakness.getValue().booleanValue()) {
            int remainingWeaknessTime = this.getRemainingWeaknessTime();
            if (remainingWeaknessTime > 0) {
                this.renderText("You have weakness for " + remainingWeaknessTime + " seconds", this.weaknessColors, this.rect.getX(), this.rect.getY() + 10.0f);
                this.weaknessEndTime = 0L;
            } else {
                long elapsedTime;
                if (this.weaknessEndTime == 0L) {
                    this.weaknessEndTime = System.currentTimeMillis();
                }
                if ((elapsedTime = System.currentTimeMillis() - this.weaknessEndTime) < 3000L) {
                    this.renderText("Weakness has worn off.", this.weaknessWornOffColors, this.rect.getX(), this.rect.getY() + 10.0f, 1.0f - (float)elapsedTime / 3000.0f);
                }
            }
        }
    }

    private int getRemainingSpeedTime() {
        PotionEffect speedEffect = Minecraft.getMinecraft().player.getActivePotionEffect(Potion.getPotionById((int)1));
        if (speedEffect != null) {
            return speedEffect.getDuration() / 20;
        }
        return 0;
    }

    private int getRemainingWeaknessTime() {
        PotionEffect weaknessEffect = Minecraft.getMinecraft().player.getActivePotionEffect(Potion.getPotionById((int)18));
        if (weaknessEffect != null) {
            return weaknessEffect.getDuration() / 20;
        }
        return 0;
    }

    private void renderText(String text, Color[] colors, float x, float y) {
        int color = this.getGradientColor(colors);
        if (this.mcFont.getValue().booleanValue()) {
            Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(text, x, y, color);
        } else {
            Vonware.textManager.drawStringWithShadow(text, x, y, color);
        }
    }

    private void renderText(String text, Color[] colors, float x, float y, float alpha) {
        int color = this.getGradientColor(colors);
        color = color & 0xFFFFFF | (int)(alpha * 255.0f) << 24;
        if (this.mcFont.getValue().booleanValue()) {
            Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(text, x, y, color);
        } else {
            Vonware.textManager.drawStringWithShadow(text, x, y, color);
        }
    }

    private int getGradientColor(Color[] colors) {
        long time = System.currentTimeMillis();
        int index = (int)(time / 1000L % (long)colors.length);
        int nextIndex = (index + 1) % colors.length;
        float ratio = (float)(time % 1000L) / 1000.0f;
        return this.interpolateColor(colors[index], colors[nextIndex], ratio);
    }

    private int interpolateColor(Color color1, Color color2, float ratio) {
        int red = (int)((float)color1.getRed() * (1.0f - ratio) + (float)color2.getRed() * ratio);
        int green = (int)((float)color1.getGreen() * (1.0f - ratio) + (float)color2.getGreen() * ratio);
        int blue = (int)((float)color1.getBlue() * (1.0f - ratio) + (float)color2.getBlue() * ratio);
        return new Color(red, green, blue).getRGB();
    }
}
