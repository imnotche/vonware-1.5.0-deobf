package fat.vonware.mixin.mixins;

import fat.vonware.Vonware;
import fat.vonware.features.modules.render.CrystalChams;
import fat.vonware.features.modules.render.CrystalOptimizer;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.RenderMethods;
import fat.vonware.util.Util;
import java.awt.Color;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderEnderCrystal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RenderEnderCrystal.class}, priority=10000)
public class MixinRenderEnderCrystal {
    @Redirect(method={"doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"))
    public void renderModelBaseHook(ModelBase model, Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        CrystalChams mod = Vonware.moduleManager == null ? null : Vonware.moduleManager.getModuleByClass(CrystalChams.class);
        if (mod == null) {
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            return;
        }
        float newLimbSwingAmount = mod.changeSpeed.getValue() != false ? limbSwingAmount * mod.spinSpeed.getValue().floatValue() : limbSwingAmount;
        float newAgeInTicks = mod.changeSpeed.getValue() != false ? ageInTicks * mod.floatFactor.getValue().floatValue() : ageInTicks;
        if (mod.isOn()) {
            Color color;
            Color rainbowColor;
            GlStateManager.scale(mod.scale.getValue().floatValue(), mod.scale.getValue().floatValue(), mod.scale.getValue().floatValue());
            if (mod.model.getValue() == CrystalChams.Model.Vanilla) {
                model.render(entity, limbSwing, newLimbSwingAmount, newAgeInTicks, netHeadYaw, headPitch, scale);
            } else if (mod.model.getValue() == CrystalChams.Model.xqz) {
                GL11.glEnable(32823);
                GlStateManager.enablePolygonOffset();
                GL11.glPolygonOffset(1.0f, -1000000.0f);
                if (mod.model.getValue() == CrystalChams.Model.xqz) {
                    rainbowColor = ColorUtil.rainbow(0);
                    color = mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.modelalpha.getValue()) : mod.getModelColor();
                    RenderMethods.glColor(color);
                }
                model.render(entity, limbSwing, newLimbSwingAmount, newAgeInTicks, netHeadYaw, headPitch, scale);
                GL11.glDisable(32823);
                GlStateManager.disablePolygonOffset();
                GL11.glPolygonOffset(1.0f, 1000000.0f);
            }
            if (mod.wireframe.getValue().booleanValue()) {
                rainbowColor = ColorUtil.rainbow(0);
                color = mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.alpha.getValue()) : mod.getLineColor();
                GL11.glPushMatrix();
                GL11.glPushAttrib(1048575);
                GL11.glPolygonMode(1032, 6913);
                GL11.glDisable(3553);
                GL11.glDisable(2896);
                GL11.glDisable(2929);
                GL11.glEnable(2848);
                GL11.glEnable(3042);
                GlStateManager.blendFunc(770, 771);
                RenderMethods.glColor(color);
                GlStateManager.glLineWidth(mod.lineWidth.getValue().floatValue());
                model.render(entity, limbSwing, newLimbSwingAmount, newAgeInTicks, netHeadYaw, headPitch, scale);
                GL11.glPopAttrib();
                GL11.glPopMatrix();
            }
            if (mod.fill.getValue().booleanValue()) {
                rainbowColor = ColorUtil.rainbow(0);
                color = mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.alpha.getValue()) : mod.getColor();
                GL11.glPushAttrib(1048575);
                GL11.glDisable(3008);
                GL11.glDisable(3553);
                GL11.glDisable(2896);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glLineWidth(1.5f);
                GL11.glEnable(2960);
                if (mod.xqz.getValue().booleanValue()) {
                    GL11.glDisable(2929);
                    GL11.glDepthMask(false);
                }
                GL11.glEnable(10754);
                RenderMethods.glColor(color);
                model.render(entity, limbSwing, newLimbSwingAmount, newAgeInTicks, netHeadYaw, headPitch, scale);
                if (mod.xqz.getValue().booleanValue()) {
                    GL11.glEnable(2929);
                    GL11.glDepthMask(true);
                }
                GL11.glEnable(3042);
                GL11.glEnable(2896);
                GL11.glEnable(3553);
                GL11.glEnable(3008);
                GL11.glPopAttrib();
            }
            if (mod.glint.getValue().booleanValue() && entity instanceof EntityEnderCrystal) {
                rainbowColor = ColorUtil.rainbow(0);
                color = mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.alpha.getValue()) : mod.getColor();
                GL11.glPushMatrix();
                GL11.glPushAttrib(1048575);
                GL11.glPolygonMode(1032, 6914);
                GL11.glDisable(2896);
                GL11.glDepthRange(0.0, 0.1);
                GL11.glEnable(3042);
                RenderMethods.glColor(color);
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
                float f2 = (float)entity.ticksExisted + Util.mc.getRenderPartialTicks();
                Util.mc.getRenderManager().renderEngine.bindTexture(new ResourceLocation("textures/misc/enchanted_item_glint.png"));
                for (int i = 0; i < 2; ++i) {
                    GlStateManager.matrixMode(5890);
                    GlStateManager.loadIdentity();
                    GL11.glScalef(mod.glintStrength.getValue().floatValue(), mod.glintStrength.getValue().floatValue(), mod.glintStrength.getValue().floatValue());
                    GlStateManager.rotate(30.0f - (float)i * 60.0f, 0.0f, 0.0f, 1.0f);
                    GlStateManager.translate(0.0f, f2 * (0.001f + (float)i * 0.003f * mod.glintSpeed.getValue().floatValue()) * 20.0f, 0.0f);
                    GlStateManager.matrixMode(5888);
                    model.render(entity, limbSwing, newLimbSwingAmount, newAgeInTicks, netHeadYaw, headPitch, scale);
                }
                GlStateManager.matrixMode(5890);
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode(5888);
                GL11.glDisable(3042);
                GL11.glDepthRange(0.0, 1.0);
                GL11.glEnable(2896);
                GL11.glPopAttrib();
                GL11.glPopMatrix();
            }
            GlStateManager.scale(1.0f / mod.scale.getValue().floatValue(), 1.0f / mod.scale.getValue().floatValue(), 1.0f / mod.scale.getValue().floatValue());
        } else {
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        }
    }

    @Inject(method={"doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void onDoRender(EntityEnderCrystal entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        double distance;
        CrystalOptimizer crystalOptimizer = Vonware.moduleManager == null ? null : Vonware.moduleManager.getModuleByClass(CrystalOptimizer.class);
        if (crystalOptimizer != null && crystalOptimizer.isEnabled() && Util.mc.player != null && (distance = entity.getDistance(Util.mc.player)) > (double)CrystalOptimizer.getRange()) {
            ci.cancel();
        }
    }
}
