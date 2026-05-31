package fat.vonware.features.modules.render;

import fat.vonware.Vonware;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ItemNametags
extends Module {
    public Setting<Boolean> scaling = new Setting<Boolean>("Scale", true);
    public Setting<Boolean> smartScale = new Setting<Boolean>("SmartScale", true);
    public Setting<Float> factor = new Setting<Float>("Factor", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(1.0f));
    public Setting<Float> size = new Setting<Float>("Size", Float.valueOf(3.0f), Float.valueOf(0.1f), Float.valueOf(3.5f));
    private final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    private final ICamera frustum = new Frustum();

    public ItemNametags() {
        super("ItemNametags", "", Module.Category.RENDER, true, false, false);
        this.register(this.scaling);
        this.register(this.smartScale);
        this.register(this.factor);
        this.register(this.size);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
    }

    @Override
    @SubscribeEvent
    public void onRender3D(Render3DEvent event) {
        if (mc.getRenderViewEntity() == null) {
            return;
        }
        this.frustum.setPosition(ItemNametags.mc.getRenderViewEntity().posX, ItemNametags.mc.getRenderViewEntity().posY, ItemNametags.mc.getRenderViewEntity().posZ);
        List<Entity> entities = ItemNametags.mc.world.loadedEntityList;
        int size = entities.size();
        float partialTicks = mc.getRenderPartialTicks();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        GlStateManager.enableTexture2D();
        GlStateManager.disableDepth();
        for (int i = 0; i < size; ++i) {
            Entity entity = (Entity)entities.get(i);
            if (!(entity instanceof EntityItem) || !this.frustum.isBoundingBoxInFrustum(entity.getRenderBoundingBox())) continue;
            double x = this.interpolate(entity.lastTickPosX, entity.posX, partialTicks) - ItemNametags.mc.renderManager.renderPosX;
            double y = this.interpolate(entity.lastTickPosY, entity.posY, partialTicks) - ItemNametags.mc.renderManager.renderPosY;
            double z = this.interpolate(entity.lastTickPosZ, entity.posZ, partialTicks) - ItemNametags.mc.renderManager.renderPosZ;
            this.renderNameTag((EntityItem)entity, x, y, z, mc.getRenderPartialTicks());
        }
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
    }

    private void renderNameTag(EntityItem item, double x, double y, double z, float delta) {
        Entity camera = mc.getRenderViewEntity();
        assert (camera != null);
        double originalPositionX = camera.posX;
        double originalPositionY = camera.posY;
        double originalPositionZ = camera.posZ;
        camera.posX = this.interpolate(camera.prevPosX, camera.posX, delta);
        camera.posY = this.interpolate(camera.prevPosY, camera.posY, delta);
        camera.posZ = this.interpolate(camera.prevPosZ, camera.posZ, delta);
        String displayTag = item.getItem().getItem().getItemStackDisplayName(item.getItem()) + " x" + item.getItem().stackSize;
        double distance = camera.getDistance(x + ItemNametags.mc.getRenderManager().viewerPosX, y + ItemNametags.mc.getRenderManager().viewerPosY, z + ItemNametags.mc.getRenderManager().viewerPosZ);
        int width = Vonware.textManager.getStringWidth(displayTag) / 2;
        if (distance <= 8.0 && this.smartScale.getValue().booleanValue()) {
            distance = 8.0;
        }
        double scale = (0.0018 + (double)this.size.getValue().floatValue() * (distance * (double)this.factor.getValue().floatValue())) / 1000.0;
        if (!this.scaling.getValue().booleanValue()) {
            scale = (double)this.size.getValue().floatValue() / 100.0;
        }
        int r = this.red.getValue();
        int g = this.green.getValue();
        int b = this.blue.getValue();
        int color = (r << 16) + (g << 8) + b;
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)((float)x), (float)((float)y), (float)((float)z));
        GlStateManager.rotate((float)(-ItemNametags.mc.getRenderManager().playerViewY), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.rotate((float)ItemNametags.mc.getRenderManager().playerViewX, (float)(ItemNametags.mc.gameSettings.thirdPersonView == 2 ? -1.0f : 1.0f), (float)0.0f, (float)0.0f);
        GlStateManager.scale((double)(-scale), (double)(-scale), (double)scale);
        Vonware.textManager.drawStringWithShadow(displayTag, -width, -8.0f, color);
        GlStateManager.popMatrix();
        camera.posX = originalPositionX;
        camera.posY = originalPositionY;
        camera.posZ = originalPositionZ;
    }

    private double interpolate(double previous, double current, float delta) {
        return previous + (current - previous) * (double)delta;
    }
}
