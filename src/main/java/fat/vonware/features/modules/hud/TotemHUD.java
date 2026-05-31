package fat.vonware.features.modules.hud;

import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.RenderUtil;
import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class TotemHUD
extends HudModule {
    private static final ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
    protected final Setting<Mode> mode = new Setting<Mode>("Mode", Mode.GLOBAL);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == Mode.CUSTOM);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == Mode.CUSTOM);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == Mode.CUSTOM);
    private final Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", true);
    private final Setting<Boolean> totemCrosshair = new Setting<Boolean>("CrossHair", false);
    private final Setting<Boolean> pulse = new Setting<Boolean>("Pulse", false);
    private final Setting<Integer> pulseSpeed = new Setting<Integer>("PulseSpeed", 5, 1, 10);
    private long pulseProgress = 0L;

    public TotemHUD() {
        super("Totem", "HUD OF TOTEM :3", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.mode);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.autoPosition);
        this.register(this.totemCrosshair);
        this.register(this.pulse);
        this.register(this.pulseSpeed);
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        super.onRender2D(event);
        this.renderTotemHUD();
    }

    @Override
    public String getDisplayInfo() {
        int totems = TotemHUD.mc.player.inventory.mainInventory.stream().filter(itemStack -> itemStack.getItem() == Items.TOTEM_OF_UNDYING).mapToInt(ItemStack::func_190916_E).sum();
        if (TotemHUD.mc.player.getHeldItemOffhand().getItem() == Items.TOTEM_OF_UNDYING) {
            totems += TotemHUD.mc.player.getHeldItemOffhand().getCount();
        }
        return totems > 0 ? "" + totems : null;
    }

    public void renderTotemHUD() {
        int totems = TotemHUD.mc.player.inventory.mainInventory.stream().filter(itemStack -> itemStack.getItem() == Items.TOTEM_OF_UNDYING).mapToInt(ItemStack::func_190916_E).sum();
        if (TotemHUD.mc.player.getHeldItemOffhand().getItem() == Items.TOTEM_OF_UNDYING) {
            totems += TotemHUD.mc.player.getHeldItemOffhand().getCount();
        }
        if (totems > 0) {
            int color;
            int yPos;
            int xPos;
            GlStateManager.enableTexture2D();
            if (this.totemCrosshair.getValue().booleanValue()) {
                xPos = 419;
                yPos = 240;
            } else if (this.autoPosition.getValue().booleanValue()) {
                xPos = 419;
                yPos = 443;
            } else {
                xPos = (int)this.rect.getX();
                yPos = (int)this.rect.getY();
            }
            GlStateManager.enableDepth();
            RenderUtil.itemRender.zLevel = 200.0f;
            RenderUtil.itemRender.renderItemAndEffectIntoGUI(totem, xPos, yPos);
            RenderUtil.itemRender.renderItemOverlayIntoGUI(TotemHUD.mc.fontRenderer, totem, xPos, yPos, "");
            RenderUtil.itemRender.zLevel = 0.0f;
            GlStateManager.enableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            if (this.pulse.getValue().booleanValue()) {
                color = this.pulseColor(this.getTotemColor(), 0).getRGB();
                this.pulseProgress += (long)this.pulseSpeed.getValue().intValue();
            } else if (this.mode.getValue() == Mode.CUSTOM) {
                color = this.red.getValue() << 16 | this.green.getValue() << 8 | this.blue.getValue();
            } else {
                ClickGui clickGui = ClickGui.getInstance();
                color = clickGui.red.getValue() << 16 | clickGui.green.getValue() << 8 | clickGui.blue.getValue();
            }
            this.renderer.drawStringWithShadow(totems + "", xPos + 19 - 2 - this.renderer.getStringWidth(totems + ""), yPos + 9, color);
            GlStateManager.enableDepth();
            GlStateManager.disableLighting();
        }
    }

    private Color getTotemColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    private Color pulseColor(Color color, int index) {
        float[] hsb = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsb);
        float brightness = Math.abs(((float)(this.pulseProgress % 2000L) / Float.intBitsToFloat(Float.floatToIntBits(0.0013786979f) ^ 0x7ECEB56D) + (float)index / 14.0f * Float.intBitsToFloat(Float.floatToIntBits(0.09192204f) ^ 0x7DBC419F)) % Float.intBitsToFloat(Float.floatToIntBits(0.7858098f) ^ 0x7F492AD5) - Float.intBitsToFloat(Float.floatToIntBits(6.46708f) ^ 0x7F4EF252));
        brightness = Float.intBitsToFloat(Float.floatToIntBits(18.996923f) ^ 0x7E97F9B3) + Float.intBitsToFloat(Float.floatToIntBits(2.7958195f) ^ 0x7F32EEB5) * brightness;
        hsb[2] = brightness % Float.intBitsToFloat(Float.floatToIntBits(0.8992331f) ^ 0x7F663424);
        return new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));
    }

    public static enum Mode {
        CUSTOM,
        GLOBAL;

    }
}
