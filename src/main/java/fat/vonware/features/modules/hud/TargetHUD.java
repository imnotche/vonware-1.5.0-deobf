package fat.vonware.features.modules.hud;

import fat.vonware.Vonware;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.misc.PopCounter;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.MathUtil;
import fat.vonware.util.RenderUtil;
import java.awt.Color;
import java.util.Comparator;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class TargetHUD
extends HudModule {
    private final Setting<HealthColor> healthColor = new Setting<HealthColor>("Health Color", HealthColor.Auto);
    private final Setting<Float> range = new Setting<Float>("Range", Float.valueOf(500.0f), Float.valueOf(0.0f), Float.valueOf(600.0f));
    private final Setting<Integer> red = new Setting<Integer>("Red", 40, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 130, 0, 255);
    private final Setting<Integer> alpha = new Setting<Integer>("Alpha", 255, 0, 255);
    public float health;

    public TargetHUD() {
        super("TargetHUD", "", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.healthColor);
        this.register(this.range);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
    }

    @SubscribeEvent
    public void onRenderGameOverlay(RenderGameOverlayEvent.Text event) {
        EntityPlayer target;
        if (TargetHUD.mc.player != null && TargetHUD.mc.world != null && (target = (EntityPlayer)TargetHUD.mc.world.playerEntities.stream().filter(entity -> !Vonware.friendManager.isFriend((EntityPlayer)entity) && !entity.equals((Object)TargetHUD.mc.player) && !entity.isDead && entity.getDistance((Entity)TargetHUD.mc.player) <= this.range.getValue().floatValue()).min(Comparator.comparingDouble(entity -> entity.getDistance((Entity)TargetHUD.mc.player))).orElse(null)) != null) {
            this.rect.setX(this.rect.getX());
            this.rect.setY(this.rect.getY());
            this.drawRoundedRect(this.rect.getX(), this.rect.getY(), this.rect.getX() + 150.0f, this.rect.getY() + 54.0f, 6.0, new Color(20, 20, 20, 65).hashCode());
            this.drawOutlinedRoundedRect(this.rect.getX(), this.rect.getY(), this.rect.getX() + 150.0f, this.rect.getY() + 54.0f, 6.0, 3.0f, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()).hashCode());
            this.drawPlayerHeadTexture(this.rect.getX() + 5.0f, this.rect.getY() + 5.0f, 8.0f, 8.0f, 8, 8, 32, 32, 64.0f, 64.0f, (AbstractClientPlayer)target);
            Vonware.textManager.drawString("Name: " + target.getName(), this.rect.getX() + 40.0f, this.rect.getY() + 5.5f, -1, true);
            Vonware.textManager.drawString("Pops: " + PopCounter.TotemPopContainer.getOrDefault(target.getName(), 0), this.rect.getX() + 40.0f, this.rect.getY() + 14.0f, -1, true);
            Vonware.textManager.drawString("Distance: " + MathUtil.round(target.getDistance((Entity)TargetHUD.mc.player), 1), this.rect.getX() + 80.0f, this.rect.getY() + 14.0f, -1, true);
            float health = target.getHealth() + target.getAbsorptionAmount();
            this.health += (health * 3.5f - this.health) * 0.075f;
            if (this.healthColor.getValue() == HealthColor.Auto) {
                RenderUtil.drawRect(this.rect.getX() + 5.0f, this.rect.getY() + 43.0f, this.rect.getX() + this.health, this.rect.getY() + 48.0f, this.getColorByHealth(health).hashCode());
            } else if (this.healthColor.getValue() == HealthColor.Rainbow) {
                Color rainbowColor = ColorUtil.rainbow((int)(this.rect.getX() + 5.0f));
                RenderUtil.drawRect(this.rect.getX() + 5.0f, this.rect.getY() + 43.0f, this.rect.getX() + this.health, this.rect.getY() + 48.0f, rainbowColor.hashCode());
            }
            Vonware.textManager.drawString(MathUtil.round(health, 1) + "", this.rect.getX() + 6.0f + (this.healthColor.getValue() == HealthColor.Rainbow ? this.health * 0.91f + 4.0f : this.health) + 3.0f, this.rect.getY() + 42.0f, -1, true);
            GlStateManager.pushMatrix();
            float xPos = this.rect.getX() + 85.0f;
            for (ItemStack armor : target.inventory.armorInventory) {
                GlStateManager.enableDepth();
                TargetHUD.mc.getItemRenderer().itemRenderer.renderItemAndEffectIntoGUI(armor, (int)xPos, (int)(this.rect.getY() + 23.0f));
                TargetHUD.mc.getItemRenderer().itemRenderer.renderItemOverlayIntoGUI(TargetHUD.mc.fontRenderer, armor, (int)xPos, (int)(this.rect.getY() + 23.0f), "");
                GlStateManager.enableTexture2D();
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                xPos -= 15.0f;
            }
            GlStateManager.popMatrix();
        }
    }

    public Color getColorByHealth(float health) {
        if (health >= 20.0f && health <= 36.0f) {
            return new Color(0, 255, 10, 168);
        }
        if (health < 20.0f && health >= 10.0f) {
            return new Color(255, 255, 63, 192);
        }
        return new Color(255, 77, 86, 178);
    }

    public void drawPlayerHeadTexture(float x, float y, float u, float v, int uWidth, int vHeight, int width, int height, float tileWidth, float tileHeight, AbstractClientPlayer target) {
        ResourceLocation skinLocation = target.getLocationSkin();
        mc.getTextureManager().bindTexture(skinLocation);
        GlStateManager.pushMatrix();
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        Gui.drawScaledCustomSizeModalRect((int)((int)x), (int)((int)y), (float)u, (float)v, (int)uWidth, (int)vHeight, (int)width, (int)height, (float)tileWidth, (float)tileHeight);
        GlStateManager.popMatrix();
    }

    public void drawOutlinedRoundedRect(double x, double y, double width, double height, double radius, float lineWidth, int color) {
        int i;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate((int)770, (int)771, (int)1, (int)0);
        float a = (float)(color >> 24 & 0xFF) / 255.0f;
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        GL11.glPushAttrib((int)0);
        GL11.glScaled((double)0.5, (double)0.5, (double)0.5);
        x *= 2.0;
        y *= 2.0;
        width *= 2.0;
        height *= 2.0;
        GL11.glLineWidth((float)lineWidth);
        GL11.glDisable((int)3553);
        GL11.glColor4f((float)r, (float)g, (float)b, (float)a);
        GL11.glEnable((int)2848);
        GL11.glBegin((int)2);
        for (i = 0; i <= 90; i += 3) {
            GL11.glVertex2d((double)(x + radius + Math.sin((double)i * Math.PI / 180.0) * radius * -1.0), (double)(y + radius + Math.cos((double)i * Math.PI / 180.0) * radius * -1.0));
        }
        for (i = 90; i <= 180; i += 3) {
            GL11.glVertex2d((double)(x + radius + Math.sin((double)i * Math.PI / 180.0) * radius * -1.0), (double)(height - radius + Math.cos((double)i * Math.PI / 180.0) * radius * -1.0));
        }
        for (i = 0; i <= 90; i += 3) {
            GL11.glVertex2d((double)(width - radius + Math.sin((double)i * Math.PI / 180.0) * radius), (double)(height - radius + Math.cos((double)i * Math.PI / 180.0) * radius));
        }
        for (i = 90; i <= 180; i += 3) {
            GL11.glVertex2d((double)(width - radius + Math.sin((double)i * Math.PI / 180.0) * radius), (double)(y + radius + Math.cos((double)i * Math.PI / 180.0) * radius));
        }
        GL11.glEnd();
        GL11.glEnable((int)3553);
        GL11.glDisable((int)2848);
        GL11.glEnable((int)3553);
        GL11.glScaled((double)2.0, (double)2.0, (double)2.0);
        GL11.glPopAttrib();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        GlStateManager.resetColor();
    }

    public void drawRoundedRect(double x, double y, double width, double height, double radius, int color) {
        int i;
        GlStateManager.pushMatrix();
        GL11.glEnable((int)3042);
        GL11.glDisable((int)3553);
        float a = (float)(color >> 24 & 0xFF) / 255.0f;
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        GL11.glPushAttrib((int)0);
        GL11.glScaled((double)0.5, (double)0.5, (double)0.5);
        x *= 2.0;
        y *= 2.0;
        width *= 2.0;
        height *= 2.0;
        GL11.glColor4f((float)r, (float)g, (float)b, (float)a);
        GL11.glEnable((int)2848);
        GL11.glBegin((int)9);
        for (i = 0; i <= 90; i += 3) {
            GL11.glVertex2d((double)(x + radius + Math.sin((double)i * Math.PI / 180.0) * radius * -1.0), (double)(y + radius + Math.cos((double)i * Math.PI / 180.0) * radius * -1.0));
        }
        for (i = 90; i <= 180; i += 3) {
            GL11.glVertex2d((double)(x + radius + Math.sin((double)i * Math.PI / 180.0) * radius * -1.0), (double)(height - radius + Math.cos((double)i * Math.PI / 180.0) * radius * -1.0));
        }
        for (i = 0; i <= 90; i += 3) {
            GL11.glVertex2d((double)(width - radius + Math.sin((double)i * Math.PI / 180.0) * radius), (double)(height - radius + Math.cos((double)i * Math.PI / 180.0) * radius));
        }
        for (i = 90; i <= 180; i += 3) {
            GL11.glVertex2d((double)(width - radius + Math.sin((double)i * Math.PI / 180.0) * radius), (double)(y + radius + Math.cos((double)i * Math.PI / 180.0) * radius));
        }
        GL11.glEnd();
        GL11.glEnable((int)3553);
        GL11.glDisable((int)3042);
        GL11.glDisable((int)2848);
        GL11.glScaled((double)2.0, (double)2.0, (double)2.0);
        GL11.glPopAttrib();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        GlStateManager.resetColor();
    }

    public static enum HealthColor {
        Rainbow,
        Auto;

    }
}
