package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.ESP.RenderPosition;
import fat.vonware.util.Interpolation;
import fat.vonware.util.RenderMethods;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ESP
extends Module {
    protected final Setting<RenderMode> mode = new Setting<RenderMode>("Mode", RenderMode.Both);
    public Setting<Boolean> items = new Setting<Boolean>("Items", true);
    public Setting<Boolean> xpBottles = new Setting<Boolean>("XP-Bottles", true);
    public Setting<Boolean> pearls = new Setting<Boolean>("Pearls", false);
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    private final Setting<Integer> boxAlpha = new Setting<Integer>("Alpha", 85, 0, 255);
    private final Setting<Float> lineWidth = new Setting<Float>("LineWidth", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(4.0f));
    public final Setting<Boolean> rainbow = new Setting<Boolean>("Rainbow", false);
    public Setting<Float> rainbowSaturation = new Setting<Float>("Saturation", Float.valueOf(0.8f), Float.valueOf(0.0f), Float.valueOf(1.0f), v -> this.rainbow.getValue());
    public Setting<Float> rainbowBrightness = new Setting<Float>("Brightness", Float.valueOf(0.8f), Float.valueOf(0.0f), Float.valueOf(1.0f), v -> this.rainbow.getValue());
    public Setting<Boolean> globalColor = new Setting<Boolean>("Global", false);
    protected final List<RenderPosition> positions;

    public ESP() {
        super("ESP", "", Module.Category.RENDER, true, false, false);
        this.register(this.mode);
        this.register(this.items);
        this.register(this.xpBottles);
        this.register(this.pearls);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.boxAlpha);
        this.register(this.lineWidth);
        this.register(this.rainbow);
        this.register(this.rainbowSaturation);
        this.register(this.rainbowBrightness);
        this.register(this.globalColor);
        this.positions = new ArrayList<RenderPosition>();
    }

    @Override
    public void onUpdate() {
        if (this.rainbow.getValue().booleanValue()) {
            this.cycleRainbow();
        }
    }

    public void cycleRainbow() {
        float[] fArray = new float[]{(float)(System.currentTimeMillis() % 11520L) / 11520.0f};
        float saturation = this.rainbowSaturation.getValue().floatValue();
        float brightness = this.rainbowBrightness.getValue().floatValue();
        int n = Color.HSBtoRGB(fArray[0], saturation, brightness);
        this.red.setValue(n >> 16 & 0xFF);
        this.green.setValue(n >> 8 & 0xFF);
        this.blue.setValue(n & 0xFF);
    }

    @Override
    @SubscribeEvent
    public void onRender3D(Render3DEvent event) {
        Entity renderEntity = RenderMethods.getEntity();
        Frustum frustum = Interpolation.createFrustum(renderEntity);
        List<Entity> entityList = ESP.mc.world.loadedEntityList;
        entityList.sort(Comparator.comparing(entity -> Float.valueOf(ESP.mc.player.getDistance(entity))));
        RenderMethods.startRender();
        for (Entity entity2 : entityList) {
            AxisAlignedBB bb = entity2.getEntityBoundingBox();
            Vec3d vec = Interpolation.interpolateEntity(entity2);
            if (!frustum.isBoundingBoxInFrustum(bb)) continue;
            if (this.isValid(entity2) && this.mode.getValue() != RenderMode.None) {
                Color color = this.getColor();
                this.render(new AxisAlignedBB(0.0, 0.0, 0.0, (double)entity2.width, (double)entity2.height, (double)entity2.width).offset(vec.x - (double)(entity2.width / 2.0f), vec.y + 0.05, vec.z - (double)(entity2.width / 2.0f)).grow(0.05), color);
            }
            for (RenderPosition pos : this.positions) {
                AxisAlignedBB box = Interpolation.interpolatePos(pos.getPos());
                switch (this.mode.getValue()) {
                    case Box: {
                        RenderMethods.drawBox(box, this.getBoxColor());
                        break;
                    }
                    case Outline: {
                        RenderMethods.drawOutline(box, this.lineWidth.getValue().floatValue(), this.getColor());
                        break;
                    }
                    case Both: {
                        RenderMethods.drawBox(box, this.getBoxColor());
                        RenderMethods.drawOutline(box, this.lineWidth.getValue().floatValue(), this.getColor());
                    }
                }
            }
        }
        RenderMethods.endRender();
    }

    protected Color getColor() {
        if (this.globalColor.getValue().booleanValue()) {
            Color globalColor = Global.getGlobalColor();
            return new Color(globalColor.getRed(), globalColor.getGreen(), globalColor.getBlue());
        }
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    protected Color getBoxColor() {
        if (this.globalColor.getValue().booleanValue()) {
            Color globalColor = Global.getGlobalColor();
            return ColorUtil.changeAlpha(globalColor, this.boxAlpha.getValue());
        }
        return ColorUtil.changeAlpha(this.getColor(), this.boxAlpha.getValue());
    }

    protected boolean isValid(Entity entity) {
        boolean valid = false;
        if (entity instanceof EntityItem && this.items.getValue().booleanValue()) {
            valid = true;
        } else if (entity instanceof EntityExpBottle && this.xpBottles.getValue().booleanValue()) {
            valid = true;
        } else if (entity instanceof EntityEnderPearl && this.pearls.getValue().booleanValue()) {
            valid = true;
        }
        return valid;
    }

    protected void render(AxisAlignedBB bb, Color color) {
        switch (this.mode.getValue()) {
            case Box: {
                this.renderBox(bb);
                break;
            }
            case Outline: {
                this.renderOutline(bb, color);
                break;
            }
            case Both: {
                this.renderBox(bb);
                this.renderOutline(bb, color);
            }
        }
    }

    protected void renderBox(AxisAlignedBB bb) {
        RenderMethods.drawBox(bb, this.getBoxColor());
    }

    public void renderOutline(AxisAlignedBB bb, Color color) {
        RenderMethods.drawOutline(bb, this.lineWidth.getValue().floatValue(), color);
    }

    public static enum RenderMode {
        Box,
        Outline,
        Both,
        None;

    }
}
