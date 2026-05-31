package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.DamageUtil;
import fat.vonware.util.PlayerUtil;
import java.awt.Color;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAir;
import net.minecraft.item.ItemStack;

public class Armor
extends HudModule {
    private final Setting<Boolean> armorPercent = new Setting<Boolean>("Percent Symbol", false);
    protected final Setting<Text> text = new Setting<Text>("Text", Text.OLD);
    protected final Setting<ArmorColor> color = new Setting<ArmorColor>("Color", ArmorColor.DAMAGE);

    public Armor() {
        super("Armor", "", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.armorPercent);
        this.register(this.text);
        this.register(this.color);
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (PlayerUtil.isSpectator()) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.enableTexture2D();
        RenderHelper.enableGUIStandardItemLighting();
        int width = (int)(event.getScreenWidth() / 2.0);
        int height = (int)event.getScreenHeight();
        int i2 = 15;
        int i4 = 3;
        int i3 = 3;
        while (i4 >= 0) {
            ItemStack stack = (ItemStack)Armor.mc.player.inventory.armorInventory.get(i3);
            if (!(stack.getItem() instanceof ItemAir)) {
                int y = height - Armor.getArmorY();
                int x = width + i2;
                int dmg = (int)DamageUtil.getDamageInPercent(stack);
                int color = new Color(stack.getItem().getRGBDurabilityForDisplay(stack)).getRGB();
                switch (this.color.getValue()) {
                    case GLOBAL: {
                        color = Global.getGlobalColor().getRGB();
                        break;
                    }
                    case ALTERNATIVE: {
                        color = this.getAltColor(dmg).getRGB();
                    }
                }
                GlStateManager.enableDepth();
                Armor.mc.getRenderItem().zLevel = 200.0f;
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y);
                mc.getRenderItem().renderItemOverlayIntoGUI(Armor.mc.fontRenderer, stack, x, y, "");
                Armor.mc.getRenderItem().zLevel = 0.0f;
                GlStateManager.enableTexture2D();
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                String count = stack.getCount() > 1 ? stack.getCount() + "" : "";
                Vonware.textManager.drawStringWithShadow(count, x + 19 - 2 - this.getWidth(count), y + 9, -1);
                i2 += 18;
                if (this.text.getValue() == Text.OLD) {
                    Vonware.textManager.drawStringWithShadow(dmg + (this.armorPercent.getValue() != false && dmg != 100 ? "%" : ""), x + 8 - this.getWidth(dmg + (this.armorPercent.getValue() != false && dmg != 100 ? "%" : "")) / 2, y - 8, color);
                } else {
                    GlStateManager.pushMatrix();
                    GlStateManager.scale((float)0.625f, (float)0.625f, (float)0.625f);
                    GlStateManager.disableDepth();
                    Vonware.textManager.drawStringWithShadow(dmg + (this.armorPercent.getValue() != false ? "%" : ""), (float)(this.armorPercent.getValue() == false ? 1 : 0) + (float)(x + this.getFixedArmorOffset(dmg)) * 1.6f, (float)y * 1.6f - 8.0f, color);
                    GlStateManager.enableDepth();
                    GlStateManager.scale((float)1.0f, (float)1.0f, (float)1.0f);
                    GlStateManager.popMatrix();
                }
            }
            i4 = --i3;
        }
        GlStateManager.enableDepth();
        GlStateManager.disableLighting();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
    }

    public static int getArmorY() {
        int y;
        if (Armor.mc.player.isInsideOfMaterial(Material.WATER) && Armor.mc.player.getAir() > 0 && !Armor.mc.player.capabilities.isCreativeMode) {
            y = 65;
        } else if (Armor.mc.player.getRidingEntity() != null && !Armor.mc.player.capabilities.isCreativeMode) {
            if (Armor.mc.player.getRidingEntity() instanceof EntityLivingBase) {
                EntityLivingBase entity = (EntityLivingBase)Armor.mc.player.getRidingEntity();
                y = (int)(45.0 + Math.ceil((entity.getMaxHealth() - 1.0f) / 20.0f) * 10.0);
            } else {
                y = 45;
            }
        } else {
            y = Armor.mc.player.capabilities.isCreativeMode ? (Armor.mc.player.isRidingHorse() ? 45 : 38) : 55;
        }
        return y;
    }

    public int getFixedArmorOffset(int percent) {
        if (percent == 100) {
            return 1;
        }
        if (percent < 10) {
            return 5;
        }
        return 3;
    }

    private Color getAltColor(int dura) {
        float red = 255.0f - (float)dura;
        float green = 0.0f;
        float blue = 155.0f + (float)dura;
        return new Color(red / 255.0f, 0.0f, blue / 255.0f);
    }

    public int getWidth(String text) {
        return Armor.mc.fontRenderer.getStringWidth(text);
    }

    public static enum Text {
        NEW,
        OLD;

    }

    public static enum ArmorColor {
        DAMAGE,
        GLOBAL,
        ALTERNATIVE;

    }
}
