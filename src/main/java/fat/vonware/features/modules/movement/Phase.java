package fat.vonware.features.modules.movement;

import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.MovementUtil;
import fat.vonware.util.Phase.PacketUtil;
import fat.vonware.util.Timer;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Phase
extends Module {
    public Setting<Boolean> shiftDown = new Setting<Boolean>("ShiftDown", true);
    public Setting<Boolean> longerOnVoid = new Setting<Boolean>("LongerIfVoid", false);
    public Setting<Boolean> antiVoid = new Setting<Boolean>("AntiVoid", true);
    public Setting<Float> speed = new Setting<Float>("Speed", Float.valueOf(3.0f), Float.valueOf(1.0f), Float.valueOf(10.0f));
    public Setting<Float> delay = new Setting<Float>("Delay", Float.valueOf(3.0f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public Setting<Float> shiftDelay = new Setting<Float>("ShiftDelay", Float.valueOf(4.0f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public Setting<Integer> minCollisions = new Setting<Integer>("MinCollisions", 1, 0, 10);
    protected final Setting<PacketType> type = new Setting<PacketType>("Phase Mode", PacketType.UP);
    protected final Timer timer;
    protected int collisions;
    protected final Timer shiftTimer;

    public Phase() {
        super("Phase", "Strict Phase", Module.Category.MOVEMENT, true, false, false);
        this.register(this.shiftDown);
        this.register(this.longerOnVoid);
        this.register(this.antiVoid);
        this.register(this.speed);
        this.register(this.delay);
        this.register(this.shiftDelay);
        this.register(this.minCollisions);
        this.register(this.type);
        this.timer = new Timer();
        this.shiftTimer = new Timer();
    }

    @Override
    public void onLogout() {
        this.disable();
    }

    @SubscribeEvent
    public void onPhase(MoveEvent event) {
        float shiftDelay;
        boolean isVoid = Phase.mc.player.posY == 1.0 && this.longerOnVoid.getValue() != false && !this.shiftDelay.getValue().equals(this.shiftDelay.getMin());
        float f = shiftDelay = isVoid ? this.shiftDelay.getValue().floatValue() * 2.0f : this.shiftDelay.getValue().floatValue();
        if (Phase.mc.gameSettings.keyBindSneak.isKeyDown() && EntityUtil.isPhasing() && this.shiftDown.getValue().booleanValue() && Phase.mc.player.collidedVertically && this.shiftTimer.passed((long)(shiftDelay * 100.0f))) {
            if (this.antiVoid.getValue().booleanValue() && Phase.mc.player.posY == 1.0) {
                return;
            }
            double offset = Phase.mc.player.posY - 0.0042123;
            Phase.mc.player.setPosition(Phase.mc.player.posX, offset, Phase.mc.player.posZ);
            this.sendPackets(Phase.mc.player.posX, offset, Phase.mc.player.posZ);
            Phase.mc.player.motionX = 0.0;
            Phase.mc.player.motionY = 0.0;
            Phase.mc.player.motionZ = 0.0;
            event.setX(0.0);
            event.setY(0.0);
            event.setZ(0.0);
            this.shiftTimer.reset();
        }
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        boolean valid;
        boolean bl = valid = EntityUtil.isPhasing() && !Phase.mc.player.isOnLadder() && Phase.mc.player.collidedHorizontally;
        this.collisions = valid ? ++this.collisions : 0;
        if (this.collisions >= this.minCollisions.getValue() && valid && this.timer.passed((long)(this.delay.getValue().floatValue() * 100.0f))) {
            double[] movement = MovementUtil.directionSpeed(this.speed.getValue().floatValue() / 100.0f);
            double xSpeed = Phase.mc.player.posX + movement[0];
            double zSpeed = Phase.mc.player.posZ + movement[1];
            Phase.mc.player.setPosition(xSpeed, Phase.mc.player.posY, zSpeed);
            this.sendPackets(xSpeed, Phase.mc.player.posY, zSpeed);
            Phase.mc.player.motionX = 0.0;
            Phase.mc.player.motionY = 0.0;
            Phase.mc.player.motionZ = 0.0;
            event.setX(0.0);
            event.setY(0.0);
            event.setZ(0.0);
            this.timer.reset();
            this.collisions = 0;
        }
    }

    protected void sendPackets(double x, double y, double z) {
        PacketUtil.send(new CPacketPlayer.Position(x, y, z, true));
        if (!mc.isSingleplayer()) {
            PacketUtil.send(new CPacketPlayer.Position(x, y + this.type.getValue().getYPos(), z, true));
        }
    }

    public static enum PacketType {
        UP(1337.0),
        DOWN(-1337.0),
        ZERO(0.0);

        private final double yPos;

        private PacketType(double yPos) {
            this.yPos = yPos;
        }

        public double getYPos() {
            return this.yPos;
        }
    }
}
