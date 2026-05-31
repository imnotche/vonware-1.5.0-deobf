package fat.vonware.mixin.mixins;

import fat.vonware.Vonware;
import fat.vonware.features.modules.render.ShulkerViewer;
import fat.vonware.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemShulkerBox;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiScreen.class})
public class MixinGuiScreen
extends Gui {
    public Minecraft mc = Minecraft.getMinecraft();

    @Inject(method={"renderToolTip"}, at={@At(value="HEAD")}, cancellable=true)
    public void renderToolTip(ItemStack stack, int x, int y, CallbackInfo ci) {
        ShulkerViewer shulkerViewer = Vonware.moduleManager == null ? null : Vonware.moduleManager.getModuleByClass(ShulkerViewer.class);
        if (stack.getItem() instanceof ItemShulkerBox && shulkerViewer != null && shulkerViewer.isEnabled()) {
            ci.cancel();
            NBTTagCompound tagCompound = stack.getTagCompound();
            if (tagCompound != null && tagCompound.hasKey("BlockEntityTag", 10) && tagCompound.getCompoundTag("BlockEntityTag").hasKey("Items", 9)) {
                NonNullList<ItemStack> itemList = NonNullList.withSize(27, ItemStack.EMPTY);
                ItemStackHelper.loadAllItems(tagCompound.getCompoundTag("BlockEntityTag"), itemList);
                GlStateManager.pushMatrix();
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                RenderUtil.drawRect((float)x - 2.0f, y, (float)x + 156.0f, (float)y + 54.0f, shulkerViewer.getColor().hashCode());
                this.mc.fontRenderer.drawString(stack.getDisplayName(), (float)x + 2.0f, (float)(y - this.mc.fontRenderer.FONT_HEIGHT) - 2.0f, -1, true);
                GlStateManager.enableDepth();
                this.mc.getRenderItem().zLevel = 150.0f;
                RenderHelper.enableGUIStandardItemLighting();
                int iX = x;
                int iY = y + 2;
                int j = 0;
                for (ItemStack itemStack : itemList) {
                    this.mc.getRenderItem().renderItemAndEffectIntoGUI(itemStack, iX, iY);
                    this.mc.getRenderItem().renderItemOverlayIntoGUI(this.mc.fontRenderer, itemStack, iX, iY, null);
                    iX += 17;
                    if (++j < 9) continue;
                    iY += 17;
                    iX = x;
                    j = 0;
                }
                RenderHelper.disableStandardItemLighting();
                this.mc.getRenderItem().zLevel = 0.0f;
                GlStateManager.enableLighting();
                GlStateManager.enableDepth();
                GlStateManager.popMatrix();
            }
        }
    }
}
