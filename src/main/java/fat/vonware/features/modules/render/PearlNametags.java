package fat.vonware.features.modules.render;

import fat.vonware.Vonware;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.misc.NameHider;
import fat.vonware.features.setting.Setting;
import fat.vonware.manager.TextManager;
import fat.vonware.util.Interpolation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class PearlNametags
extends Module {
    public Setting<Boolean> pearlTags = new Setting<Boolean>("PearlNametags", true);
    public Setting<Boolean> scaling = new Setting<Boolean>("Scale", true);
    public Setting<Boolean> smartScale = new Setting<Boolean>("SmartScale", true);
    public Setting<Float> factor = new Setting<Float>("Factor", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(1.0f));
    public Setting<Float> size = new Setting<Float>("Size", Float.valueOf(1.3f), Float.valueOf(0.1f), Float.valueOf(3.0f));
    private final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    private final TextManager textManager = new TextManager();
    private final Map<EntityEnderPearl, String> pearlThrowers = new HashMap<EntityEnderPearl, String>();

    public PearlNametags() {
        super("PearlNametags", "Draws a nametag with your name on a pearl", Module.Category.RENDER, true, false, false);
        this.register(this.pearlTags);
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
        if (!this.pearlTags.getValue().booleanValue()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null) {
            return;
        }
        List<EntityEnderPearl> pearls = mc.world.getEntitiesWithinAABB(EntityEnderPearl.class, new AxisAlignedBB(player.posX - 50.0, player.posY - 50.0, player.posZ - 50.0, player.posX + 50.0, player.posY + 50.0, player.posZ + 50.0));
        for (EntityEnderPearl pearl : pearls) {
            String throwerName = this.pearlThrowers.get(pearl);
            if (throwerName == null) continue;
            this.renderNametag(pearl, throwerName, event.getPartialTicks());
        }
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        EntityEnderPearl pearl;
        EntityPlayer thrower;
        if (event.getEntity() instanceof EntityEnderPearl && (thrower = this.findThrower(pearl = (EntityEnderPearl)event.getEntity())) != null) {
            this.pearlThrowers.put(pearl, thrower.getName());
        }
    }

    private EntityPlayer findThrower(EntityEnderPearl pearl) {
        Minecraft mc = Minecraft.getMinecraft();
        for (EntityPlayer player : mc.world.playerEntities) {
            if (!(player.getDistance((Entity)pearl) < 5.0f)) continue;
            return player;
        }
        return null;
    }

    private void renderNametag(EntityEnderPearl pearl, String name, float partialTicks) {
        EntityPlayer thrower;
        Minecraft mc = Minecraft.getMinecraft();
        Vec3d interpolatedPos = Interpolation.interpolateEntity((Entity)pearl);
        Entity camera = mc.getRenderViewEntity();
        assert (camera != null);
        double originalPositionX = camera.posX;
        double originalPositionY = camera.posY;
        double originalPositionZ = camera.posZ;
        camera.posX = this.interpolate(camera.prevPosX, camera.posX, partialTicks);
        camera.posY = this.interpolate(camera.prevPosY, camera.posY, partialTicks);
        camera.posZ = this.interpolate(camera.prevPosZ, camera.posZ, partialTicks);
        double distance = camera.getDistance(interpolatedPos.x + mc.getRenderManager().viewerPosX, interpolatedPos.y + mc.getRenderManager().viewerPosY, interpolatedPos.z + mc.getRenderManager().viewerPosZ);
        int width = this.textManager.getStringWidth(name) / 2;
        if (distance <= 8.0 && this.smartScale.getValue().booleanValue()) {
            distance = 8.0;
        }
        double scale = (0.0018 + (double)this.size.getValue().floatValue() * (distance * (double)this.factor.getValue().floatValue())) / 1000.0;
        if (!this.scaling.getValue().booleanValue()) {
            scale = (double)this.size.getValue().floatValue() / 100.0;
        }
        if ((name == null || name.isEmpty()) && (thrower = this.findThrower(pearl)) != null) {
            name = thrower.getName();
            this.pearlThrowers.put(pearl, name);
        }
        if (NameHider.INSTANCE.isEnabled() && name.equals(mc.player.getName())) {
            name = NameHider.INSTANCE.newName.getValue();
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)interpolatedPos.x, (double)(interpolatedPos.y + 0.5), (double)interpolatedPos.z);
        GlStateManager.rotate((float)(-mc.getRenderManager().playerViewY), (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.rotate((float)mc.getRenderManager().playerViewX, (float)(mc.gameSettings.thirdPersonView == 2 ? -1.0f : 1.0f), (float)0.0f, (float)0.0f);
        GlStateManager.scale((double)(-scale), (double)(-scale), (double)scale);
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        int color = this.red.getValue() << 16 | this.green.getValue() << 8 | this.blue.getValue();
        PearlNametags.drawNameTagRect(-width - 1, -9.0f, width + 1, 1.0f, 0, 0, 1.0f);
        if (Vonware.moduleManager.getModuleByName("CustomFont").isEnabled()) {
            this.textManager.drawStringWithShadow(name, (float)(-this.textManager.getStringWidth(name)) / 2.0f, -8.0f, color);
        } else {
            mc.fontRenderer.drawStringWithShadow(name, (float)(-mc.fontRenderer.getStringWidth(name)) / 2.0f, -8.0f, color);
        }
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
        camera.posX = originalPositionX;
        camera.posY = originalPositionY;
        camera.posZ = originalPositionZ;
    }

    private double interpolate(double prev, double current, float delta) {
        return prev + (current - prev) * (double)delta;
    }

    public static void drawNameTagRect(float left, float top, float right, float bottom, int color, int border, float width) {
        PearlNametags.quickDrawRect(left, top, right, bottom, color, false);
        GL11.glLineWidth((float)width);
        PearlNametags.quickDrawRect(left, top, right, bottom, border, true);
    }

    public static void quickDrawRect(float x, float y, float x2, float y2, int color, boolean line) {
        float a = (float)(color >> 24 & 0xFF) / 255.0f;
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate((int)770, (int)771, (int)1, (int)0);
        bufferbuilder.begin(line ? 2 : 7, DefaultVertexFormats.POSITION_COLOR);
        bufferbuilder.pos((double)x, (double)y2, 0.0).color(r, g, b, a).endVertex();
        bufferbuilder.pos((double)x2, (double)y2, 0.0).color(r, g, b, a).endVertex();
        bufferbuilder.pos((double)x2, (double)y, 0.0).color(r, g, b, a).endVertex();
        bufferbuilder.pos((double)x, (double)y, 0.0).color(r, g, b, a).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }
}
