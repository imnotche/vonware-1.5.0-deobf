package fat.vonware.features.modules.movement;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.event.events.MoveEvent;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.Feature;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.mixin.mixins.accessor.IMinecraft;
import fat.vonware.mixin.mixins.accessor.ITimer;
import fat.vonware.util.HoleSnap.HoleSnapUtil;
import fat.vonware.util.PlayerUtil;
import fat.vonware.util.Timer;
import net.minecraft.init.Blocks;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HoleSnap
extends Module {
    public Setting<Boolean> useTimer = new Setting<Boolean>("Use Timer", true);
    public Setting<Boolean> jump = new Setting<Boolean>("Jump", false);
    public Setting<Boolean> safety = new Setting<Boolean>("Safety", true);
    private final Setting<Integer> range = new Setting<Integer>("Range", 4, 1, 6);
    private final Setting<Integer> timerTime = new Setting<Integer>("Timer Time", Integer.valueOf(25), Integer.valueOf(10), Integer.valueOf(100), v -> this.useTimer.getValue());
    public Setting<Float> stepHeight = new Setting<Float>("Step Height", Float.valueOf(2.0f), Float.valueOf(0.8f), Float.valueOf(2.0f), v -> this.stepMode.getValue() != StepMode.None);
    public Setting<Float> timerAmount = new Setting<Float>("Timer Amount", Float.valueOf(13.5f), Float.valueOf(1.0f), Float.valueOf(30.0f), v -> this.useTimer.getValue());
    private final Setting<StepMode> stepMode = new Setting<StepMode>("Step Mode", StepMode.Future);
    private HoleSnapUtil.Hole hole;
    private int stuckTime;
    private int boosted;
    private final Timer stepTimer;
    private final ITimer timer;
    private float oldTimer;

    public HoleSnap() {
        super("Holesnap", "Snaps into the closest hole", Module.Category.MOVEMENT, true, false, false);
        this.register(this.useTimer);
        this.register(this.jump);
        this.register(this.safety);
        this.register(this.range);
        this.register(this.timerTime);
        this.register(this.stepHeight);
        this.register(this.timerAmount);
        this.register(this.stepMode);
        this.stuckTime = 0;
        this.boosted = 0;
        this.stepTimer = new Timer();
        this.timer = (ITimer)((IMinecraft)mc).getTimer();
    }

    @Override
    public void onEnable() {
        if (Feature.fullNullCheck()) {
            return;
        }
        if (HoleSnap.mc.player.isSpectator()) {
            Command.sendSilentMessage(ChatFormatting.GRAY + "Unable to HoleSnap player in spectator mode.");
            this.disable();
            return;
        }
        this.stuckTime = 0;
        this.boosted = 0;
        this.oldTimer = this.timer.getTickLength();
        this.timer.setTickLength(this.oldTimer / this.timerAmount.getValue().floatValue());
        this.hole = HoleSnapUtil.getTargetHoleVec3D(this.range.getValue().intValue());
        if (this.hole == null || this.safety.getValue().booleanValue() && !this.isSafeHole(this.hole)) {
            Command.sendSilentMessage(ChatFormatting.GRAY + "No holes in range.");
            this.disable();
            return;
        }
        if (this.jump.getValue().booleanValue() && HoleSnap.mc.player.onGround) {
            HoleSnap.mc.player.jump();
        }
        if (this.stepMode.getValue() == StepMode.Future) {
            HoleSnap.mc.player.sendChatMessage(".t step");
        }
    }

    @Override
    public void onDisable() {
        if (Feature.fullNullCheck()) {
            return;
        }
        HoleSnap.mc.player.stepHeight = 0.6f;
        this.timer.setTickLength(this.oldTimer);
        if (this.stepMode.getValue() == StepMode.Future) {
            HoleSnap.mc.player.sendChatMessage(".t step");
        }
    }

    @Override
    public void onUpdate() {
        if (Feature.fullNullCheck()) {
            return;
        }
        ++this.boosted;
        if (this.boosted >= this.timerTime.getValue()) {
            this.timer.setTickLength(this.oldTimer);
        }
        if (HoleSnap.mc.player.isInLava() || HoleSnap.mc.player.isInWater()) {
            Command.sendSilentMessage(TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + TextFormatting.AQUA + "Unable to HoleSnap in liquid!");
            this.disable();
        }
    }

    @SubscribeEvent
    public void onLagback(PacketEvent.Receive event) {
        if (event.getPacket() instanceof SPacketPlayerPosLook) {
            Command.sendSilentMessage(TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + TextFormatting.AQUA + "Rubberband detected, disabling.");
            this.disable();
        }
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (HoleSnap.fullNullCheck()) {
            return;
        }
        if (HoleSnapUtil.isHole(HoleSnapUtil.getPlayerPos())) {
            this.disable();
            return;
        }
        if (this.hole != null && HoleSnap.mc.world.getBlockState(this.hole.pos1).getBlock() == Blocks.AIR) {
            Vec3d targetPos;
            double tolerance = 0.1;
            if (this.hole.getPos2() != null) {
                targetPos = this.getCenterOfDoubleHole(this.hole);
                if (HoleSnap.mc.player.getPositionVector().distanceTo(targetPos) < 0.1) {
                    this.disable();
                    return;
                }
            } else {
                BlockPos pos = this.hole.pos1;
                targetPos = new Vec3d((double)pos.getX() + 0.5, HoleSnap.mc.player.posY, (double)pos.getZ() + 0.5);
            }
            Vec3d playerPos = HoleSnap.mc.player.getPositionVector();
            double yawRad = Math.toRadians(this.getRotationTo((Vec3d)playerPos, (Vec3d)targetPos).x);
            double dist = playerPos.distanceTo(targetPos);
            double speed = HoleSnap.mc.player.onGround ? -Math.min(0.2805, dist / 2.0) : -PlayerUtil.getDefaultMoveSpeed() + 0.02;
            event.setX(-Math.sin(yawRad) * speed);
            event.setZ(Math.cos(yawRad) * speed);
            if (HoleSnap.mc.player.collidedHorizontally && HoleSnap.mc.player.onGround) {
                ++this.stuckTime;
                if (this.stepMode.getValue() != StepMode.None && this.stepTimer.passedMs(200L)) {
                    HoleSnap.mc.player.stepHeight = this.stepHeight.getValue().floatValue();
                }
                if (this.stepMode.getValue().equals((Object)StepMode.NCP)) {
                    double sHeight = HoleSnap.mc.player.getEntityBoundingBox().minY - HoleSnap.mc.player.posY;
                    if (sHeight <= 0.0 || sHeight > (double)this.stepHeight.getValue().floatValue()) {
                        return;
                    }
                    double[] offsets = PlayerUtil.stepOffset(sHeight);
                    if (offsets != null && offsets.length > 1) {
                        for (double offset : offsets) {
                            HoleSnap.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(HoleSnap.mc.player.posX, HoleSnap.mc.player.posY + offset, HoleSnap.mc.player.posZ, false));
                        }
                        this.stepTimer.reset();
                    }
                }
                if (this.stuckTime == 10) {
                    this.disable();
                }
            } else {
                HoleSnap.mc.player.stepHeight = 0.6f;
            }
        } else {
            Command.sendSilentMessage(ChatFormatting.GRAY + "No holes in range.");
            this.disable();
        }
    }

    private boolean isSafeHole(HoleSnapUtil.Hole hole) {
        return HoleSnap.mc.world.getBlockState(hole.pos1.up()).getBlock() == Blocks.AIR && HoleSnap.mc.world.getBlockState(hole.pos1.up(2)).getBlock() == Blocks.AIR;
    }

    private Vec3d getCenterOfDoubleHole(HoleSnapUtil.Hole hole) {
        BlockPos pos1 = hole.getPos1();
        BlockPos pos2 = hole.getPos2();
        double centerX = (double)(pos1.getX() + pos2.getX()) / 2.0;
        double centerZ = (double)(pos1.getZ() + pos2.getZ()) / 2.0;
        return new Vec3d(centerX + 0.5, HoleSnap.mc.player.posY, centerZ + 0.5);
    }

    public double normalizeAngle(Double angleIn) {
        double d;
        double angle = angleIn;
        angle %= 360.0;
        if (d >= 180.0) {
            angle -= 360.0;
        }
        if (angle < -180.0) {
            angle += 360.0;
        }
        return angle;
    }

    public Vec2f getRotationTo(Vec3d posTo, Vec3d posFrom) {
        return this.getRotationFromVec(posTo.subtract(posFrom));
    }

    public Vec2f getRotationFromVec(Vec3d vec) {
        double xz = Math.hypot(vec.x, vec.z);
        float yaw = (float)this.normalizeAngle(Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0);
        float pitch = (float)this.normalizeAngle(Math.toDegrees(-Math.atan2(vec.y, xz)));
        return new Vec2f(yaw, pitch);
    }

    private static enum StepMode {
        None,
        Vanilla,
        NCP,
        Future;

    }
}
