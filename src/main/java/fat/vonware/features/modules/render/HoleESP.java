package fat.vonware.features.modules.render;

import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.Interpolation;
import fat.vonware.util.MathUtil;
import fat.vonware.util.PositionUtil;
import fat.vonware.util.RenderMethods;
import fat.vonware.util.RenderUtil;
import fat.vonware.util.holeesp.Hole;
import fat.vonware.util.holeesp.HoleUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import net.minecraft.block.BlockAir;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class HoleESP
extends Module {
    protected final Setting<Boolean> checkDuels = new Setting<Boolean>("Check Duels", false);
    protected final Setting<Integer> range = new Setting<Integer>("Range", 10, 1, 50);
    protected final Setting<Boolean> twoByOne = new Setting<Boolean>("Doubles", false);
    protected final Setting<Boolean> dynamic = new Setting<Boolean>("AutoVoidHeight", false);
    protected final Setting<Float> height = new Setting<Float>("Height", Float.valueOf(0.05f), Float.valueOf(-1.0f), Float.valueOf(1.0f));
    protected final Setting<Integer> alpha = new Setting<Integer>("Box Alpha", 21, 0, 255);
    protected final Setting<Float> heightVoid = new Setting<Float>("Void-Height", Float.valueOf(0.05f), Float.valueOf(-1.0f), Float.valueOf(1.0f), v -> this.voids.getValue());
    protected final Setting<Boolean> fadeAlpha = new Setting<Boolean>("Fade Alpha", false);
    public Setting<Boolean> glow = new Setting<Boolean>("Glow", false);
    public Setting<Boolean> glowEdges = new Setting<Boolean>("Glow Edges", Boolean.valueOf(false), v -> this.glow.getValue());
    protected final Setting<Outline> outlineMode = new Setting<Outline>("Outline Mode", Outline.Normal);
    protected final Setting<Integer> wireAlpha = new Setting<Integer>("Line Alpha", 125, 0, 255);
    protected final Setting<Float> lineWidth = new Setting<Float>("Line Width", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(4.0f));
    public Setting<Boolean> voids = new Setting<Boolean>("Void Holes", false);
    protected final Setting<Integer> voidRange = new Setting<Integer>("Void Range", Integer.valueOf(16), Integer.valueOf(1), Integer.valueOf(50), v -> this.voids.getValue());
    public Setting<Boolean> traps = new Setting<Boolean>("Trapped Holes", false);
    public Setting<Boolean> terrain = new Setting<Boolean>("Terrain Holes", false);
    public Setting<Integer> obbyRed = new Setting<Integer>("Obby Red", 255, 0, 255);
    public Setting<Integer> obbyGreen = new Setting<Integer>("Obby Green", 0, 0, 255);
    public Setting<Integer> obbyBlue = new Setting<Integer>("Obby Blue", 0, 0, 255);
    public Setting<Integer> mixedRed = new Setting<Integer>("Mixed Red", 255, 0, 255);
    public Setting<Integer> mixedGreen = new Setting<Integer>("Mixed Green", 0, 0, 255);
    public Setting<Integer> mixedBlue = new Setting<Integer>("Mixed Blue", 0, 0, 255);
    public Setting<Integer> bedrockRed = new Setting<Integer>("Bedrock Red", 0, 0, 255);
    public Setting<Integer> bedrockGreen = new Setting<Integer>("Bedrock Green", 255, 0, 255);
    public Setting<Integer> bedrockBlue = new Setting<Integer>("Bedrock Blue", 0, 0, 255);
    public Setting<Integer> voidRed = new Setting<Integer>("Void Red", Integer.valueOf(198), Integer.valueOf(0), Integer.valueOf(255), v -> this.voids.getValue());
    public Setting<Integer> voidGreen = new Setting<Integer>("Void Green", Integer.valueOf(142), Integer.valueOf(0), Integer.valueOf(255), v -> this.voids.getValue());
    public Setting<Integer> voidBlue = new Setting<Integer>("Void Blue", Integer.valueOf(247), Integer.valueOf(0), Integer.valueOf(255), v -> this.voids.getValue());
    public Setting<Integer> voidAlpha = new Setting<Integer>("Void Alpha", Integer.valueOf(30), Integer.valueOf(0), Integer.valueOf(255), v -> this.voids.getValue());
    public Setting<Integer> trapRed = new Setting<Integer>("Trap Red", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.traps.getValue());
    public Setting<Integer> trapGreen = new Setting<Integer>("Trap Green", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.traps.getValue());
    public Setting<Integer> trapBlue = new Setting<Integer>("Trap Blue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.traps.getValue());
    public Setting<Integer> terrainRed = new Setting<Integer>("Terrain Red", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.terrain.getValue());
    public Setting<Integer> terrainGreen = new Setting<Integer>("Terrain Green", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.terrain.getValue());
    public Setting<Integer> terrainBlue = new Setting<Integer>("Terrain Blue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.terrain.getValue());
    protected List<Hole> holes;
    protected List<BlockPos> voidHoles;
    public ExecutorService executorService;
    public Frustum frustum = new Frustum();

    public HoleESP() {
        super("HoleESP", "Highlights safe holes", Module.Category.RENDER, true, false, false);
        this.register(this.range);
        this.register(this.twoByOne);
        this.register(this.alpha);
        this.register(this.height);
        this.register(this.checkDuels);
        this.register(this.fadeAlpha);
        this.register(this.glow);
        this.register(this.glowEdges);
        this.register(this.outlineMode);
        this.register(this.wireAlpha);
        this.register(this.lineWidth);
        this.register(this.voids);
        this.register(this.voidRange);
        this.register(this.traps);
        this.register(this.terrain);
        this.register(this.obbyRed);
        this.register(this.obbyGreen);
        this.register(this.obbyBlue);
        this.register(this.mixedRed);
        this.register(this.mixedGreen);
        this.register(this.mixedBlue);
        this.register(this.bedrockRed);
        this.register(this.bedrockGreen);
        this.register(this.bedrockBlue);
        this.register(this.voidRed);
        this.register(this.voidGreen);
        this.register(this.voidBlue);
        this.register(this.trapRed);
        this.register(this.trapGreen);
        this.register(this.trapBlue);
        this.register(this.terrainRed);
        this.register(this.terrainGreen);
        this.register(this.terrainBlue);
        this.register(this.dynamic);
        this.register(this.heightVoid);
        this.register(this.voidAlpha);
        this.holes = new ArrayList<Hole>();
        this.voidHoles = new ArrayList<BlockPos>();
        this.executorService = Executors.newCachedThreadPool();
    }

    protected Color getBedrockColor() {
        return new Color(this.bedrockRed.getValue(), this.bedrockGreen.getValue(), this.bedrockBlue.getValue());
    }

    protected Color getObbyColor() {
        return new Color(this.obbyRed.getValue(), this.obbyGreen.getValue(), this.obbyBlue.getValue());
    }

    protected Color getVoidColor() {
        return new Color(this.voidRed.getValue(), this.voidGreen.getValue(), this.voidBlue.getValue());
    }

    protected Color getMixedColor() {
        return new Color(this.mixedRed.getValue(), this.mixedGreen.getValue(), this.mixedBlue.getValue());
    }

    protected Color getTrapColor() {
        return new Color(this.trapRed.getValue(), this.trapGreen.getValue(), this.trapBlue.getValue());
    }

    protected Color getTerrainColor() {
        return new Color(this.terrainRed.getValue(), this.terrainGreen.getValue(), this.terrainBlue.getValue());
    }

    @Override
    public void onUpdate() {
        if (HoleESP.mc.player == null || HoleESP.mc.world == null) {
            return;
        }
        this.executorService.submit(() -> {
            this.holes = HoleUtil.getHoles((Entity)HoleESP.mc.player, this.range.getValue().intValue(), this.twoByOne.getValue(), false, this.traps.getValue(), this.terrain.getValue());
            if (this.voids.getValue().booleanValue()) {
                this.voidHoles = this.getVoidHoles();
            }
        });
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (HoleESP.mc.player == null || HoleESP.mc.world == null) {
            return;
        }
        if (!this.holes.isEmpty()) {
            for (Hole hole : this.holes) {
                int lineAlpha;
                if (hole == null || !this.isInFrustum(hole.getFirst())) continue;
                Color color = new Color(-1);
                switch (hole.getSafety()) {
                    case OBBY: {
                        color = this.getObbyColor();
                        break;
                    }
                    case MIXED: {
                        color = this.getMixedColor();
                        break;
                    }
                    case BEDROCK: {
                        color = this.getBedrockColor();
                        break;
                    }
                    case TRAPPED: {
                        color = this.getTrapColor();
                        break;
                    }
                    case TERRAIN: {
                        color = this.getTerrainColor();
                    }
                }
                AxisAlignedBB bb = Interpolation.interpolatePos(hole.getFirst(), HoleUtil.isTrapHole(hole.getFirst()) ? 2.0f : this.height.getValue().floatValue());
                if (hole.getSecond() != null) {
                    bb = new AxisAlignedBB((double)hole.getFirst().getX() - HoleESP.mc.getRenderManager().viewerPosX, (double)hole.getFirst().getY() - HoleESP.mc.getRenderManager().viewerPosY, (double)hole.getFirst().getZ() - HoleESP.mc.getRenderManager().viewerPosZ, (double)(hole.getSecond().getX() + 1) - HoleESP.mc.getRenderManager().viewerPosX, (double)((float)hole.getSecond().getY() + this.height.getValue().floatValue()) - HoleESP.mc.getRenderManager().viewerPosY, (double)(hole.getSecond().getZ() + 1) - HoleESP.mc.getRenderManager().viewerPosZ);
                }
                int alpha = this.alpha.getValue();
                if (this.fadeAlpha.getValue().booleanValue()) {
                    double distance = HoleESP.mc.player.getDistanceSq((double)(hole.getFirst().getX() + 1), (double)hole.getFirst().getY(), (double)(hole.getFirst().getZ() + 1));
                    double tempAlpha = (MathUtil.square(this.range.getValue().intValue()) - distance) / MathUtil.square(this.range.getValue().intValue());
                    if (tempAlpha > 0.0 && tempAlpha < 1.0) {
                        alpha = MathUtil.clamp((int)(tempAlpha * 255.0), 0, 255);
                    }
                }
                if (alpha < 0) continue;
                int finalAlpha = this.fadeAlpha.getValue() != false ? (int)((double)alpha * 0.1) : alpha;
                int n = lineAlpha = this.fadeAlpha.getValue() != false ? finalAlpha * 4 : this.wireAlpha.getValue();
                if (this.glow.getValue().booleanValue()) {
                    RenderUtil.prepare();
                    RenderUtil.renderBB(7, bb, ColorUtil.changeAlpha(color, finalAlpha), ColorUtil.changeAlpha(color, 0));
                    AxisAlignedBB outlineBB = this.glowEdges.getValue() != false ? bb : new AxisAlignedBB(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.minY + (double)0.01f, bb.maxZ);
                    GlStateManager.glLineWidth((float)this.lineWidth.getValue().floatValue());
                    RenderUtil.renderBB(3, outlineBB, ColorUtil.changeAlpha(color, lineAlpha), ColorUtil.changeAlpha(color, 0));
                    RenderUtil.release();
                    continue;
                }
                RenderMethods.startRender();
                RenderMethods.drawBox(bb, ColorUtil.changeAlpha(color, finalAlpha));
                this.drawOutline(bb, this.lineWidth.getValue().floatValue(), ColorUtil.changeAlpha(color, lineAlpha));
                RenderMethods.endRender();
            }
        }
        if (!this.voidHoles.isEmpty() && this.voids.getValue().booleanValue()) {
            for (BlockPos pos : this.voidHoles) {
                AxisAlignedBB bb2;
                if (this.checkDuels.getValue().booleanValue() && HoleESP.mc.world.getWorldBorder().getClosestDistance((Entity)HoleESP.mc.player) <= (double)this.voidRange.getValue().intValue() || !this.isInFrustum(pos) || HoleESP.mc.player.getPositionVector().y > (double)this.voidRange.getValue().intValue()) continue;
                if (this.isInFrustum(pos) || this.dynamic.getValue().booleanValue()) {
                    if (HoleESP.mc.player.getPositionVector().y > (double)this.voidRange.getValue().intValue()) continue;
                    bb2 = Interpolation.interpolatePos(pos, this.dynamic.getValue() != false ? this.getDynamicHeight(pos) : this.heightVoid.getValue().floatValue());
                    RenderMethods.drawBox(bb2, ColorUtil.changeAlpha(this.getVoidColor(), this.voidAlpha.getValue()));
                    RenderMethods.drawOutline(bb2, this.lineWidth.getValue().floatValue(), ColorUtil.changeAlpha(this.getVoidColor(), this.wireAlpha.getValue()));
                }
                bb2 = Interpolation.interpolatePos(pos, this.height.getValue().floatValue());
                RenderMethods.startRender();
                RenderMethods.drawBox(bb2, ColorUtil.changeAlpha(this.getVoidColor(), this.voidAlpha.getValue()));
                RenderMethods.drawOutline(bb2, this.lineWidth.getValue().floatValue(), ColorUtil.changeAlpha(this.getVoidColor(), this.wireAlpha.getValue()));
                RenderMethods.endRender();
            }
        }
    }

    private float getDynamicHeight(BlockPos pos) {
        float height;
        for (height = 1.0f; HoleESP.mc.world.getBlockState(pos.up((int)height)).getBlock() instanceof BlockAir && height < 5.0f; height += 1.0f) {
        }
        return height;
    }

    private boolean isInFrustum(BlockPos pos) {
        Entity entity = mc.getRenderViewEntity();
        if (entity != null) {
            this.frustum.setPosition(entity.posX, entity.posY, entity.posZ);
            return this.frustum.isBoundingBoxInFrustum(new AxisAlignedBB(pos));
        }
        return false;
    }

    protected List<BlockPos> getVoidHoles() {
        BlockPos playerPos = PositionUtil.getPosition(RenderMethods.getEntity());
        return BlockUtil.getCircle(playerPos.add(0, -playerPos.getY(), 0), this.voidRange.getValue().intValue()).stream().filter(this::isVoid).collect(Collectors.toList());
    }

    private boolean isVoid(BlockPos pos) {
        return (HoleESP.mc.world.getBlockState(pos).getBlock() == Blocks.AIR || HoleESP.mc.world.getBlockState(pos).getBlock() != Blocks.BEDROCK) && pos.getY() < 1 && pos.getY() >= 0;
    }

    protected void drawOutline(AxisAlignedBB bb, float with, Color color) {
        switch (this.outlineMode.getValue()) {
            case Normal: {
                RenderMethods.drawOutline(bb, with, color);
                break;
            }
            case Cross: {
                RenderMethods.drawCross(bb, with, color);
                if ((double)this.height.getValue().floatValue() == 0.0) break;
                RenderMethods.drawOutline(bb, with, color);
            }
        }
    }

    public static enum Outline {
        Normal,
        Cross;

    }
}
