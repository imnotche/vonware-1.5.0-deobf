package fat.vonware.mixin.mixins;

import fat.vonware.Vonware;
import fat.vonware.features.modules.render.Chams;
import fat.vonware.features.modules.render.Skeleton;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.RenderMethods;
import fat.vonware.util.Util;
import java.awt.Color;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={RenderLivingBase.class})
public abstract class MixinRenderLivingBase<T extends EntityLivingBase>
extends Render<T> {
    @Shadow
    private static final Logger LOGGER = LogManager.getLogger();
    @Shadow
    protected ModelBase mainModel;
    @Shadow
    protected boolean renderMarker;
    float red = 0.0f;
    float green = 0.0f;
    float blue = 0.0f;

    protected MixinRenderLivingBase(RenderManager renderManager) {
        super(renderManager);
    }

    @Inject(method={"renderLayers"}, at={@At(value="RETURN")})
    public void renderLayersHook(T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scaleIn, CallbackInfo ci) {
        Skeleton SKELETON = Vonware.moduleManager.getModuleByClass(Skeleton.class);
        if (SKELETON.isEnabled()) {
            SKELETON.onRenderModel(this.mainModel, (Entity)entitylivingbaseIn);
        }
    }

    @Inject(method={"renderModel"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V", shift=At.Shift.BEFORE)}, cancellable=true)
    private void renderModelHook(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo info) {
        Chams mod = Chams.INSTANCE;
        RenderLivingBase renderLiving = (RenderLivingBase)RenderLivingBase.class.cast((Object)this);
        ModelBase model = renderLiving.getMainModel();
        if (mod.isOn() && entity instanceof EntityPlayer) {
            Color color;
            Color rainbowColor;
            float newLimbSwingAmount;
            info.cancel();
            boolean isFriend = Vonware.friendManager.isFriend(entity.getName());
            float newLimbSwing = mod.noInterp.getValue() != false ? 0.0f : limbSwing;
            float f = newLimbSwingAmount = mod.noInterp.getValue() != false ? 0.0f : limbSwingAmount;
            if (!mod.self.getValue().booleanValue() && entity instanceof EntityPlayerSP) {
                model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                return;
            }
            if (mod.sneak.getValue().booleanValue()) {
                entity.setSneaking(true);
            }
            if (mod.model.getValue() == Chams.Model.Vanilla) {
                model.render(entity, newLimbSwing, newLimbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            } else if (mod.model.getValue() == Chams.Model.xqz) {
                GL11.glEnable((int)32823);
                GlStateManager.enablePolygonOffset();
                GL11.glPolygonOffset((float)1.0f, (float)-1000000.0f);
                if (mod.modelEnabled.getValue().booleanValue()) {
                    rainbowColor = ColorUtil.rainbow(0);
                    color = isFriend ? mod.getFriendColor() : (mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.modelalpha.getValue()) : mod.getModelColor());
                    RenderMethods.glColor(color);
                }
                model.render(entity, newLimbSwing, newLimbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                GL11.glDisable((int)32823);
                GlStateManager.disablePolygonOffset();
                GL11.glPolygonOffset((float)1.0f, (float)1000000.0f);
            }
            if (mod.wireframe.getValue().booleanValue()) {
                rainbowColor = ColorUtil.rainbow(0);
                color = isFriend ? mod.getFriendColor() : (mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.alpha.getValue()) : mod.getLineColor());
                GL11.glPushMatrix();
                GL11.glPushAttrib((int)1048575);
                GL11.glPolygonMode((int)1032, (int)6913);
                GL11.glDisable((int)3553);
                GL11.glDisable((int)2896);
                GL11.glDisable((int)2929);
                GL11.glEnable((int)2848);
                GL11.glEnable((int)3042);
                GlStateManager.blendFunc((int)770, (int)771);
                RenderMethods.glColor(color);
                GlStateManager.glLineWidth((float)mod.lineWidth.getValue().floatValue());
                model.render(entity, newLimbSwing, newLimbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                GL11.glPopAttrib();
                GL11.glPopMatrix();
            }
            if (mod.fill.getValue().booleanValue()) {
                rainbowColor = ColorUtil.rainbow(0);
                color = isFriend ? mod.getFriendColor() : (mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.alpha.getValue()) : mod.getColor());
                GL11.glPushAttrib((int)1048575);
                GL11.glDisable((int)3008);
                GL11.glDisable((int)3553);
                GL11.glDisable((int)2896);
                GL11.glEnable((int)3042);
                GL11.glBlendFunc((int)770, (int)771);
                GL11.glLineWidth((float)1.5f);
                GL11.glEnable((int)2960);
                if (mod.xqz.getValue().booleanValue()) {
                    GL11.glDisable((int)2929);
                    GL11.glDepthMask((boolean)false);
                }
                GL11.glEnable((int)10754);
                RenderMethods.glColor(color);
                model.render(entity, newLimbSwing, newLimbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                if (mod.xqz.getValue().booleanValue()) {
                    GL11.glEnable((int)2929);
                    GL11.glDepthMask((boolean)true);
                }
                GL11.glEnable((int)3042);
                GL11.glEnable((int)2896);
                GL11.glEnable((int)3553);
                GL11.glEnable((int)3008);
                GL11.glPopAttrib();
            }
            if (mod.glint.getValue().booleanValue()) {
                rainbowColor = ColorUtil.rainbow(0);
                color = isFriend ? mod.getFriendColor() : (mod.rainbow.getValue() != false ? new Color(rainbowColor.getRed(), rainbowColor.getGreen(), rainbowColor.getBlue(), mod.alpha.getValue()) : mod.getColor());
                GL11.glPushMatrix();
                GL11.glPushAttrib((int)1048575);
                GL11.glPolygonMode((int)1032, (int)6914);
                GL11.glDisable((int)2896);
                GL11.glDepthRange((double)0.0, (double)0.1);
                GL11.glEnable((int)3042);
                RenderMethods.glColor(color);
                GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_COLOR, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE);
                float f2 = (float)((EntityLivingBase)entity).ticksExisted + Util.mc.getRenderPartialTicks();
                Util.mc.getRenderManager().renderEngine.bindTexture(new ResourceLocation("textures/misc/enchanted_item_glint.png"));
                for (int i = 0; i < 2; ++i) {
                    GlStateManager.matrixMode((int)5890);
                    GlStateManager.loadIdentity();
                    GL11.glScalef((float)mod.glintStrength.getValue().floatValue(), (float)mod.glintStrength.getValue().floatValue(), (float)mod.glintStrength.getValue().floatValue());
                    GlStateManager.rotate((float)(30.0f - (float)i * 60.0f), (float)0.0f, (float)0.0f, (float)1.0f);
                    GlStateManager.translate((float)0.0f, (float)(f2 * (0.001f + (float)i * 0.003f * mod.glintSpeed.getValue().floatValue()) * 20.0f), (float)0.0f);
                    GlStateManager.matrixMode((int)5888);
                    model.render(entity, newLimbSwing, newLimbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                }
                GlStateManager.matrixMode((int)5890);
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode((int)5888);
                GL11.glDisable((int)3042);
                GL11.glDepthRange((double)0.0, (double)1.0);
                GL11.glEnable((int)2896);
                GL11.glPopAttrib();
                GL11.glPopMatrix();
            } else {
                model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            }
        }
    }
}
