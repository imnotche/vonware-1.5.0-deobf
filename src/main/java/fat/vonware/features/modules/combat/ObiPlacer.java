package fat.vonware.features.modules.combat;

import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockHighlight.SlideUtil;
import fat.vonware.util.BlockPlaceModules.BlockPlaceUtil;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.DamageUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.MathUtil;
import fat.vonware.util.RenderUtil;
import fat.vonware.util.Timer;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.block.BlockObsidian;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ObiPlacer
extends Module {
    public Setting<Boolean> render = new Setting<Boolean>("Render", true);
    public Setting<Boolean> outline = new Setting<Boolean>("Outline", Boolean.valueOf(true), v -> this.render.getValue());
    public Setting<Integer> outlineAlpha = new Setting<Integer>("Outline Alpha", Integer.valueOf(150), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue() != false && this.outline.getValue() != false);
    public Setting<Boolean> box = new Setting<Boolean>("Box", Boolean.valueOf(true), v -> this.render.getValue());
    public Setting<Integer> boxAlpha = new Setting<Integer>("Box Alpha", Integer.valueOf(70), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue() != false && this.box.getValue() != false);
    private final Setting<Integer> renderTime = new Setting<Integer>("Render Time", Integer.valueOf(3000), Integer.valueOf(0), Integer.valueOf(5000), v -> this.render.getValue());
    private final Setting<Integer> shrinkTime = new Setting<Integer>("Shrink Time", Integer.valueOf(600), Integer.valueOf(0), Integer.valueOf(5000), v -> this.render.getValue());
    private final Timer delayTimer = new Timer();
    private final Timer renderTimer = new Timer();
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    public Setting<Boolean> rotate = new Setting<Boolean>("Rotate", true);
    public Setting<Boolean> packet = new Setting<Boolean>("Packet", true);
    public Setting<Boolean> strictPlace = new Setting<Boolean>("Strict", false);
    public Setting<Boolean> checkRaytrace = new Setting<Boolean>("Check Raytrace", false);
    public Setting<Float> range = new Setting<Float>("Range", Float.valueOf(6.0f), Float.valueOf(0.0f), Float.valueOf(10.0f));
    public Setting<Float> wallsRange = new Setting<Float>("Walls Range", Float.valueOf(3.5f), Float.valueOf(0.0f), Float.valueOf(10.0f));
    public Setting<Integer> placeDelay = new Setting<Integer>("Place Delay", 1, 0, 20);
    public Setting<Float> minDmg = new Setting<Float>("Min Dmg", Float.valueOf(6.0f), Float.valueOf(0.0f), Float.valueOf(10.0f));
    public Setting<Float> placeRange = new Setting<Float>("Place Range", Float.valueOf(4.0f), Float.valueOf(1.0f), Float.valueOf(6.0f));
    private static ObiPlacer INSTANCE = new ObiPlacer();
    private BlockPos placePos;
    private SlideUtil shrinkTimer;

    public ObiPlacer() {
        super("ObiPlacer", "Auto place obsidian for crystal placement", Module.Category.COMBAT, true, false, false);
        this.register(this.render);
        this.register(this.outline);
        this.register(this.outlineAlpha);
        this.register(this.box);
        this.register(this.boxAlpha);
        this.register(this.renderTime);
        this.register(this.shrinkTime);
        this.register(this.rotate);
        this.register(this.packet);
        this.register(this.range);
        this.register(this.wallsRange);
        this.register(this.placeDelay);
        this.register(this.minDmg);
        this.register(this.placeRange);
        this.register(this.strictPlace);
        this.register(this.checkRaytrace);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.shrinkTimer = new SlideUtil(this.shrinkTime.getValue().intValue());
        this.setInstance();
    }

    public static ObiPlacer getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ObiPlacer();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @Override
    public void onUpdate() {
        EntityPlayer target = EntityUtil.getTarget(this.range.getValue().floatValue());
        if (!this.delayTimer.passedMs((long)this.placeDelay.getValue().intValue() * 100L) || target == null) {
            return;
        }
        this.placePos = this.getPlaceTarget((Entity)target);
        if (this.placePos != null && BlockPlaceUtil.canPlace(this.placePos)) {
            this.shrinkTimer = new SlideUtil(this.shrinkTime.getValue().intValue());
            this.delayTimer.reset();
            this.renderTimer.reset();
            this.placeBlock(this.placePos);
        }
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (this.placePos == null || this.renderTimer.passedMs(this.renderTime.getValue().intValue()) || this.renderTimer.passedMs(this.renderTime.getValue().intValue()) || !this.render.getValue().booleanValue()) {
            return;
        }
        if (ObiPlacer.mc.world.getBlockState(this.placePos).getBlock() == Blocks.AIR) {
            return;
        }
        if (ObiPlacer.mc.world.getBlockState(this.placePos).getBlock() == Blocks.FIRE) {
            return;
        }
        AxisAlignedBB axisAlignedBB = ObiPlacer.mc.world.getBlockState(this.placePos).getSelectedBoundingBox((World)ObiPlacer.mc.world, this.placePos).grow(this.shrinkTimer.easeInQuad() / 2.0 - 1.0);
        if (this.outline.getValue().booleanValue()) {
            RenderUtil.drawBBBox(axisAlignedBB, this.getColor(), this.outlineAlpha.getValue());
        }
        if (this.box.getValue().booleanValue()) {
            RenderUtil.drawBBFill(axisAlignedBB, this.getColor(), this.boxAlpha.getValue());
        }
    }

    protected Color getColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    private void placeBlock(BlockPos pos) {
        if (!BlockPlaceUtil.canPlace(pos)) {
            return;
        }
        int old = ObiPlacer.mc.player.inventory.currentItem;
        if (InventoryUtil.findHotbarClass(BlockObsidian.class) == -1) {
            return;
        }
        InventoryUtil.doSwap(InventoryUtil.findHotbarClass(BlockObsidian.class));
        BlockPlaceUtil.placeBlock(pos, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), false);
        InventoryUtil.doSwap(old);
    }

    @Override
    public String getInfo() {
        if (ObiPlacer.fullNullCheck()) {
            return null;
        }
        EntityPlayer target = EntityUtil.getTarget(this.range.getValue().floatValue());
        if (target != null) {
            return target.getName();
        }
        return null;
    }

    private boolean canPlaceCrystal(BlockPos pos) {
        BlockPos obsPos = pos.down();
        BlockPos boost = obsPos.up();
        BlockPos boost2 = obsPos.up(2);
        return (this.getBlock(obsPos) == Blocks.BEDROCK || this.getBlock(obsPos) == Blocks.OBSIDIAN) && this.getBlock(boost) == Blocks.AIR && this.getBlock(boost2) == Blocks.AIR && !this.checkEntity(boost2) && !this.checkEntity(boost);
    }

    private Block getBlock(BlockPos pos) {
        return ObiPlacer.mc.world.getBlockState(pos).getBlock();
    }

    private boolean checkEntity(BlockPos pos) {
        for (Entity entity : ObiPlacer.mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos))) {
            if (entity.isDead || entity instanceof EntityEnderCrystal) continue;
            return true;
        }
        return false;
    }

    public static boolean behindWall(BlockPos pos) {
        RayTraceResult result = ObiPlacer.mc.world.rayTraceBlocks(new Vec3d(ObiPlacer.mc.player.posX, ObiPlacer.mc.player.posY + (double)ObiPlacer.mc.player.getEyeHeight(), ObiPlacer.mc.player.posZ), new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() - 0.5, (double)pos.getZ() + 0.5));
        return (result == null || result.sideHit == null || ObiPlacer.mc.world.rayTraceBlocks(new Vec3d(ObiPlacer.mc.player.posX, ObiPlacer.mc.player.posY + (double)ObiPlacer.mc.player.getEyeHeight(), ObiPlacer.mc.player.posZ), new Vec3d((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5), false, true, false) != null) && ObiPlacer.mc.player.getDistance((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5) > (double)ObiPlacer.INSTANCE.wallsRange.getValue().floatValue();
    }

    private BlockPos getPlaceTarget(Entity target) {
        for (BlockPos pos : BlockUtil.getBox(5.0f, EntityUtil.getEntityPos(target).down())) {
            float f;
            if (!this.canPlaceCrystal(pos) || ObiPlacer.behindWall(pos) || !(ObiPlacer.mc.player.getDistance((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) <= (double)this.placeRange.getValue().floatValue())) continue;
            float damage = DamageUtil.calculateDamage(pos.down(), target);
            if (f <= this.minDmg.getValue().floatValue()) continue;
            return null;
        }
        BlockPos bestPos = null;
        float bestDamage = 0.0f;
        for (BlockPos pos2 : BlockUtil.getBox(this.range.getValue().floatValue())) {
            float f;
            if (!ObiPlacer.mc.world.isAirBlock(pos2) || !ObiPlacer.mc.world.isAirBlock(pos2.up()) || !ObiPlacer.mc.world.isAirBlock(pos2.up(2)) || !(ObiPlacer.mc.player.getDistance((double)pos2.getX() + 0.5, (double)pos2.getY() + 0.5, (double)pos2.getZ() + 0.5) <= (double)this.placeRange.getValue().floatValue()) || this.checkEntity(pos2.up()) || this.checkEntity(pos2.up(2)) || !BlockPlaceUtil.canPlace(pos2)) continue;
            BlockPos blockPos = new BlockPos(target.posX, target.posY + 0.5, target.posZ);
            if (!((double)pos2.getY() <= (double)blockPos.getY() - 0.5)) continue;
            float damage2 = DamageUtil.calculateDamage(pos2, target);
            if (!(f >= this.minDmg.getValue().floatValue()) || ObiPlacer.mc.player.getDistanceSq(pos2) >= MathUtil.square(this.wallsRange.getValue().floatValue()) && BlockUtil.rayTracePlaceCheck(pos2, true, 1.0f)) continue;
            if (bestPos == null) {
                bestDamage = damage2;
                bestPos = pos2;
                continue;
            }
            if (damage2 < bestDamage) continue;
            bestDamage = damage2;
            bestPos = pos2;
        }
        return bestPos;
    }
}
