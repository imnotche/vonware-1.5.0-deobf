package fat.vonware.features.modules.hud;

import fat.vonware.Global;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Render2DMethods;
import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class InventoryPreview
extends HudModule {
    protected final Setting<ColorMode> mode = new Setting<ColorMode>("Color Mode", ColorMode.GLOBAL);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.mode.getValue() == ColorMode.CUSTOM);
    public Setting<Boolean> rectangle = new Setting<Boolean>("Rect", false);
    public Setting<Boolean> outline = new Setting<Boolean>("Outline", false);
    private final Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", true);

    public InventoryPreview() {
        super("InventoryPreview", "Displays a preview of the inventory", Module.Category.HUD, true, false, true, 148.0f, 52.0f);
        this.register(this.mode);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.rectangle);
        this.register(this.outline);
        this.register(this.autoPosition);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        if (this.autoPosition.getValue().booleanValue()) {
            this.rect.setX(522.0f);
            this.rect.setY(440.0f);
        } else {
            this.rect.setX(((Float)this.x.getValue()).floatValue());
            this.rect.setY(((Float)this.y.getValue()).floatValue());
        }
        Color color = this.mode.getValue() == ColorMode.CUSTOM ? new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()) : Global.getGlobalColor();
        if (this.rectangle.getValue().booleanValue()) {
            if (this.outline.getValue().booleanValue()) {
                Render2DMethods.drawBorderedRect(this.rect.getX(), this.rect.getY(), this.rect.getX() + 148.0f, this.rect.getY() + 52.0f, 0x3D000000, color.getRGB());
            } else {
                Render2DMethods.drawRect(this.rect.getX(), this.rect.getY(), this.rect.getX() + 148.0f, this.rect.getY() + 52.0f, 0x3D000000);
            }
        }
        GlStateManager.pushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < 27; ++i) {
            ItemStack stack = (ItemStack)InventoryPreview.mc.player.inventory.mainInventory.get(i + 9);
            int itemPosX = (int)(this.rect.getX() + (float)(i % 9 * 16));
            int itemPosY = (int)(this.rect.getY() + (float)(i / 9 * 16));
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, itemPosX, itemPosY);
            mc.getRenderItem().renderItemOverlayIntoGUI(InventoryPreview.mc.fontRenderer, stack, itemPosX, itemPosY, null);
        }
        InventoryPreview.mc.getRenderItem().zLevel = -5.0f;
        RenderHelper.disableStandardItemLighting();
        GlStateManager.popMatrix();
    }

    public static enum ColorMode {
        CUSTOM,
        GLOBAL;

    }
}
