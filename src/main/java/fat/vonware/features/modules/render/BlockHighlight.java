package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockHighlight.SlideUtil;
import fat.vonware.util.RenderMethods;
import java.awt.Color;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class BlockHighlight
extends Module {
    public Setting<Boolean> box = new Setting<Boolean>("Box", false);
    public Setting<Boolean> outline = new Setting<Boolean>("Outline", true);
    public Setting<Boolean> globalColor = new Setting<Boolean>("Global", false);
    private final Setting<Boolean> slide = new Setting<Boolean>("Slide", false);
    private final Setting<Float> animationTime = new Setting<Float>("Animation Time", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(10.0f), v -> this.slide.getValue());
    private final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    private final Setting<Integer> alpha = new Setting<Integer>("Alpha", 255, 0, 255);
    private final Setting<Integer> boxAlpha = new Setting<Integer>("Box-Alpha", Integer.valueOf(15), Integer.valueOf(0), Integer.valueOf(255), v -> this.box.getValue());
    private final Setting<Float> lineWidth = new Setting<Float>("LineWidth", Float.valueOf(0.1f), Float.valueOf(0.1f), Float.valueOf(5.0f), v -> this.outline.getValue());
    BlockPos lastPos;
    SlideUtil fade = new SlideUtil((long)(this.animationTime.getValue().floatValue() * 1000.0f));
    AxisAlignedBB renderBB;

    public BlockHighlight() {
        super("BlockHighlight", "Highlights the block you look at.", Module.Category.RENDER, true, false, false);
        this.register(this.animationTime);
        this.register(this.outline);
        this.register(this.box);
        this.register(this.lineWidth);
        this.register(this.slide);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        this.register(this.boxAlpha);
        this.register(this.globalColor);
    }

    private Color getOutlineColor() {
        if (this.globalColor.getValue().booleanValue()) {
            return new Color(Global.getRed(), Global.getGreen(), Global.getBlue(), this.alpha.getValue());
        }
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue());
    }

    private Color getBoxColor() {
        if (this.globalColor.getValue().booleanValue()) {
            return new Color(Global.getRed(), Global.getGreen(), Global.getBlue(), this.boxAlpha.getValue());
        }
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.boxAlpha.getValue());
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        RayTraceResult ray = BlockHighlight.mc.objectMouseOver;
        if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos pos = ray.getBlockPos();
            if (this.lastPos == null) {
                this.lastPos = pos;
                this.renderBB = BlockHighlight.mc.world.getBlockState(pos).getSelectedBoundingBox((World)BlockHighlight.mc.world, pos).grow(0.002);
            }
            if (!this.lastPos.equals((Object)ray.getBlockPos())) {
                this.lastPos = ray.getBlockPos();
                if (this.slide.getValue().booleanValue()) {
                    this.fade = new SlideUtil((long)(this.animationTime.getValue().floatValue() * 1000.0f));
                }
            }
            AxisAlignedBB bb2 = BlockHighlight.mc.world.getBlockState(pos).getSelectedBoundingBox((World)BlockHighlight.mc.world, pos).grow(0.002);
            this.renderBB = this.slide.getValue() != false ? new AxisAlignedBB(this.renderBB.minX - (this.renderBB.minX - bb2.minX) * this.fade.easeOutQuad(), this.renderBB.minY - (this.renderBB.minY - bb2.minY) * this.fade.easeOutQuad(), this.renderBB.minZ - (this.renderBB.minZ - bb2.minZ) * this.fade.easeOutQuad(), this.renderBB.maxX - (this.renderBB.maxX - bb2.maxX) * this.fade.easeOutQuad(), this.renderBB.maxY - (this.renderBB.maxY - bb2.maxY) * this.fade.easeOutQuad(), this.renderBB.maxZ - (this.renderBB.maxZ - bb2.maxZ) * this.fade.easeOutQuad()) : bb2;
            Color outlineColor = this.getOutlineColor();
            Color boxColor = this.getBoxColor();
            RenderMethods.drawBlockHighlightAnimation(this.renderBB, outlineColor, false, boxColor, this.lineWidth.getValue().floatValue(), this.outline.getValue(), this.box.getValue(), this.boxAlpha.getValue(), false);
        }
    }
}
