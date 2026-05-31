package fat.vonware.features.modules.combat;

import fat.vonware.Vonware;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.NCPUtil;
import fat.vonware.util.RenderMethods;
import fat.vonware.util.Timer;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class AntiRegear
extends Module {
    private final Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(176), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    private final Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(118), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    private final Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    private final Setting<Integer> alpha = new Setting<Integer>("Alpha", Integer.valueOf(60), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    private final Setting<Integer> outlineAlpha = new Setting<Integer>("O-Alpha", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.render.getValue());
    public Setting<Boolean> render = new Setting<Boolean>("Render", true);
    public Setting<Boolean> PickOnly = new Setting<Boolean>("Pickaxe Only", false);
    public Setting<Boolean> enderChest = new Setting<Boolean>("E-Chest Support", false);
    public Setting<Float> range = new Setting<Float>("Range", Float.valueOf(5.0f), Float.valueOf(1.0f), Float.valueOf(6.0f));
    public Setting<Float> delay = new Setting<Float>("Delay", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public Setting<Float> WallRange = new Setting<Float>("Wall-Range", Float.valueOf(3.0f), Float.valueOf(0.0f), Float.valueOf(6.0f));
    public Setting<Float> TargetRange = new Setting<Float>("Enemy-Range", Float.valueOf(5.0f), Float.valueOf(0.0f), Float.valueOf(12.0f));
    protected final Setting<RotationMode> rotationMode = new Setting<RotationMode>("Rotation Mode", RotationMode.Packet);
    public Setting<Boolean> strict = new Setting<Boolean>("Strict", true);
    private final Timer timer = new Timer();
    private boolean isBreakingBlock = false;
    private BlockPos breakingPos = null;

    public AntiRegear() {
        super("AntiRegear", "No regear 4 u", Module.Category.COMBAT, true, false, false);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        this.register(this.outlineAlpha);
        this.register(this.render);
        this.register(this.PickOnly);
        this.register(this.enderChest);
        this.register(this.range);
        this.register(this.delay);
        this.register(this.WallRange);
        this.register(this.TargetRange);
        this.register(this.rotationMode);
        this.register(this.strict);
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue() || !this.isBreakingBlock || this.breakingPos == null) {
            return;
        }
        Block block = AntiRegear.mc.world.getBlockState(this.breakingPos).getBlock();
        if (block instanceof BlockShulkerBox || this.enderChest.getValue().booleanValue() && block instanceof BlockEnderChest) {
            AxisAlignedBB bb = new AxisAlignedBB(this.breakingPos).offset(-AntiRegear.mc.getRenderManager().viewerPosX, -AntiRegear.mc.getRenderManager().viewerPosY, -AntiRegear.mc.getRenderManager().viewerPosZ);
            RenderMethods.startRender();
            RenderMethods.drawBox(bb, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()));
            RenderMethods.drawOutline(bb, 1.0f, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.outlineAlpha.getValue()));
            RenderMethods.endRender();
        }
    }

    @Override
    public void onUpdate() {
        if (!this.timer.passedMs((long)(this.delay.getValue().floatValue() * 1000.0f))) {
            return;
        }
        if (this.strict.getValue().booleanValue() && !AntiRegear.mc.player.onGround) {
            return;
        }
        this.isBreakingBlock = false;
        this.breakingPos = null;
        for (BlockPos pos : BlockPos.getAllInBox((BlockPos)AntiRegear.mc.player.getPosition().add((double)(-this.range.getValue().floatValue()), (double)(-this.range.getValue().floatValue()), (double)(-this.range.getValue().floatValue())), (BlockPos)AntiRegear.mc.player.getPosition().add((double)this.range.getValue().floatValue(), (double)this.range.getValue().floatValue(), (double)this.range.getValue().floatValue()))) {
            Block block = AntiRegear.mc.world.getBlockState(pos).getBlock();
            if (!(block instanceof BlockShulkerBox) && (!this.enderChest.getValue().booleanValue() || !(block instanceof BlockEnderChest))) continue;
            if (this.PickOnly.getValue().booleanValue() && !(AntiRegear.mc.player.inventory.getCurrentItem().getItem() instanceof ItemPickaxe)) {
                return;
            }
            if (this.isBlockBehindWall(pos) && pos.distanceSq((Vec3i)AntiRegear.mc.player.getPosition()) > (double)(this.WallRange.getValue().floatValue() * this.WallRange.getValue().floatValue()) || !this.isEnemyNearby(pos)) continue;
            this.faceBlock(pos);
            AntiRegear.mc.playerController.onPlayerDamageBlock(pos, EnumFacing.UP);
            AntiRegear.mc.player.swingArm(EnumHand.MAIN_HAND);
            this.timer.reset();
            this.isBreakingBlock = true;
            this.breakingPos = pos;
            break;
        }
    }

    private boolean isBlockBehindWall(BlockPos pos) {
        Vec3d posVec;
        Vec3d eyesPos = new Vec3d(AntiRegear.mc.player.posX, AntiRegear.mc.player.posY + (double)AntiRegear.mc.player.getEyeHeight(), AntiRegear.mc.player.posZ);
        RayTraceResult result = AntiRegear.mc.world.rayTraceBlocks(eyesPos, posVec = new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5), false, true, false);
        return result != null && result.typeOfHit == RayTraceResult.Type.BLOCK && !result.getBlockPos().equals((Object)pos);
    }

    private boolean isEnemyNearby(BlockPos pos) {
        for (EntityPlayer player : AntiRegear.mc.world.playerEntities) {
            if (player == AntiRegear.mc.player || Vonware.friendManager.isFriend(player.getName()) || !(player.getDistanceSq(pos) <= (double)(this.TargetRange.getValue().floatValue() * this.TargetRange.getValue().floatValue()))) continue;
            return true;
        }
        return false;
    }

    private void faceBlock(BlockPos pos) {
        Vec3d eyesPos = new Vec3d(AntiRegear.mc.player.posX, AntiRegear.mc.player.posY + (double)AntiRegear.mc.player.getEyeHeight(), AntiRegear.mc.player.posZ);
        Vec3d posVec = new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5);
        double diffX = posVec.x - eyesPos.x;
        double diffY = posVec.y - eyesPos.y;
        double diffZ = posVec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float)(Math.atan2(diffZ, diffX) * 57.29577951308232) - 90.0f;
        float pitch = (float)(-(Math.atan2(diffY, diffXZ) * 57.29577951308232));
        if (this.rotationMode.getValue() == RotationMode.Packet) {
            NCPUtil.PacketRotation(new float[]{yaw, pitch});
        } else {
            AntiRegear.mc.player.rotationYaw = yaw;
            AntiRegear.mc.player.rotationPitch = pitch;
        }
    }

    public static enum RotationMode {
        Packet,
        Vanilla;

    }
}
