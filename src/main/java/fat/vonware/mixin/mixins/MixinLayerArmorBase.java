package fat.vonware.mixin.mixins;

import fat.vonware.Vonware;
import fat.vonware.features.modules.render.GlintModify;
import fat.vonware.features.modules.render.NoRender;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LayerArmorBase.class})
public class MixinLayerArmorBase {
    @Inject(method={"doRenderLayer"}, at={@At(value="HEAD")}, cancellable=true)
    public void doRenderLayer(EntityLivingBase entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        NoRender noRender = this.getNoRender();
        if (noRender != null && noRender.isEnabled() && noRender.noArmor.getValue() == NoRender.NoArmor.ALL) {
            ci.cancel();
        }
    }

    @Redirect(method={"renderEnchantedGlint"}, at=@At(value="INVOKE", target="net/minecraft/client/renderer/GlStateManager.color(FFFF)V", ordinal=1))
    private static void renderEnchantedGlint(float red, float green, float blue, float alpha) {
        if (Vonware.moduleManager == null) {
            GlStateManager.color(red, green, blue, alpha);
            return;
        }
        GlintModify GLINT_MODIFY = Vonware.moduleManager.getModuleByClass(GlintModify.class);
        if (GLINT_MODIFY != null && GLINT_MODIFY.isArmorGlint()) {
            GlStateManager.color((float)GLINT_MODIFY.getEnchantColor().getRed() / 255.0f, (float)GLINT_MODIFY.getEnchantColor().getGreen() / 255.0f, (float)GLINT_MODIFY.getEnchantColor().getBlue() / 255.0f, (float)GLINT_MODIFY.getEnchantColor().getAlpha());
        } else {
            GlStateManager.color(red, green, blue, alpha);
        }
    }

    @Inject(method={"renderArmorLayer"}, at={@At(value="HEAD")}, cancellable=true)
    public void renderArmorLayer(EntityLivingBase entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, EntityEquipmentSlot slotIn, CallbackInfo ci) {
        NoRender noRender = this.getNoRender();
        if (noRender != null && noRender.isEnabled() && noRender.noArmor.getValue() == NoRender.NoArmor.HELMET && slotIn == EntityEquipmentSlot.HEAD) {
            ci.cancel();
        }
    }

    private NoRender getNoRender() {
        return Vonware.moduleManager == null ? null : Vonware.moduleManager.getModuleByClass(NoRender.class);
    }
}
