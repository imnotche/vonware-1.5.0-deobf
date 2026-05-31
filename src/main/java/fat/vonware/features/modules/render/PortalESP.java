package fat.vonware.features.modules.render;

import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.RenderUtil;
import fat.vonware.util.Timer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockPortal;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PortalESP
extends Module {
    private final List<BlockPos> blockPosArrayList = new ArrayList<BlockPos>();
    public Setting<Integer> distance = new Setting<Integer>("Distance", 60, 10, 100);
    public Setting<Integer> updateDelay = new Setting<Integer>("Update Delay", 2, 1, 5);
    public Setting<Boolean> box = new Setting<Boolean>("Box", false);
    public Setting<Integer> boxAlpha = new Setting<Integer>("Box Alpha", Integer.valueOf(125), Integer.valueOf(0), Integer.valueOf(255), v -> this.box.getValue());
    public Setting<Boolean> outline = new Setting<Boolean>("Outline", true);
    public Setting<Integer> outlineAlpha = new Setting<Integer>("Outline Alpha", Integer.valueOf(150), Integer.valueOf(0), Integer.valueOf(255), v -> this.outline.getValue());
    public final Setting<Float> outlineWidth = new Setting<Float>("OutlineWidth", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(4.0f), v -> this.outline.getValue());
    private final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    private static PortalESP INSTANCE = new PortalESP();
    private final Timer timer = new Timer();

    public PortalESP() {
        super("PortalESP", "Draws portals", Module.Category.RENDER, true, false, false);
        this.register(this.distance);
        this.register(this.updateDelay);
        this.register(this.box);
        this.register(this.boxAlpha);
        this.register(this.outline);
        this.register(this.outlineAlpha);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.outlineWidth);
        this.setInstance();
    }

    public static PortalESP getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new PortalESP();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    protected Color getColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    @Override
    public void onTick() {
        if (this.timer.passedMs((long)this.updateDelay.getValue().intValue() * 1000L)) {
            this.blockPosArrayList.clear();
            this.updateBlocks();
            this.timer.reset();
        }
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        for (BlockPos pos : this.blockPosArrayList) {
            this.drawBlock(pos);
        }
    }

    private void drawBlock(BlockPos pos) {
        AxisAlignedBB axisAlignedBB = PortalESP.mc.world.getBlockState(pos).getSelectedBoundingBox((World)PortalESP.mc.world, pos);
        if (this.outline.getValue().booleanValue()) {
            RenderUtil.drawBBBox(axisAlignedBB, this.getColor(), this.outlineAlpha.getValue());
        }
        if (this.box.getValue().booleanValue()) {
            RenderUtil.drawBoxESP(pos, this.getColor(), this.boxAlpha.getValue());
        }
    }

    private void updateBlocks() {
        for (BlockPos pos : BlockUtil.getBox(this.distance.getValue().intValue())) {
            if (!(PortalESP.mc.world.getBlockState(pos).getBlock() instanceof BlockPortal) && !(PortalESP.mc.world.getBlockState(pos).getBlock() instanceof BlockEndPortalFrame)) continue;
            this.blockPosArrayList.add(pos);
        }
    }
}
