package fat.vonware.features.modules.movement;

import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GroundSpeed
extends Module {
    private final Setting<Float> speedMulti = new Setting<Float>("Speed Multiplier", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(10.0f));
    public Setting<Boolean> strict = new Setting<Boolean>("Strict", false);
    public Setting<Boolean> ncp = new Setting<Boolean>("NCP", false);
    public Setting<Boolean> airSpeed = new Setting<Boolean>("Air Speed", false);
    private final Setting<Float> airSpeedMulti = new Setting<Float>("Air-Speed Multiplier", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(10.0f), v -> this.airSpeed.getValue());
    public Setting<Boolean> rotationFix = new Setting<Boolean>("Rotation Check", false);

    public GroundSpeed() {
        super("GroundSpeed", "For Modern Anarchy", Module.Category.MOVEMENT, true, false, false);
        this.register(this.speedMulti);
        this.register(this.strict);
        this.register(this.ncp);
        this.register(this.airSpeed);
        this.register(this.airSpeedMulti);
        this.register(this.rotationFix);
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        float deltaYaw;
        float prevYaw;
        float yaw;
        double[] direction = GroundSpeed.forward(this.speedMulti.getValue().floatValue());
        double x = event.getX();
        double z = event.getZ();
        if (this.rotationFix.getValue().booleanValue() && (yaw = GroundSpeed.mc.player.rotationYaw) != (prevYaw = GroundSpeed.mc.player.prevRotationYaw) && Math.abs(deltaYaw = yaw - prevYaw) > 10.0f) {
            GroundSpeed.mc.player.rotationYaw = yaw = prevYaw + deltaYaw * 0.1f;
        }
        if (GroundSpeed.mc.player.onGround) {
            if (this.ncp.getValue().booleanValue()) {
                x *= 0.8;
                z *= 0.8;
                if (this.strict.getValue().booleanValue()) {
                    x *= 0.5;
                    z *= 0.5;
                }
            } else if (this.strict.getValue().booleanValue()) {
                x *= 0.5;
                z *= 0.5;
            }
        } else if (this.airSpeed.getValue().booleanValue()) {
            x *= (double)this.airSpeedMulti.getValue().floatValue();
            z *= (double)this.airSpeedMulti.getValue().floatValue();
        }
        event.setX(x + direction[0]);
        event.setZ(z + direction[1]);
    }

    public static double[] forward(double speed) {
        float forward = GroundSpeed.mc.player.movementInput.moveForward;
        float side = GroundSpeed.mc.player.movementInput.moveStrafe;
        float yaw = GroundSpeed.mc.player.prevRotationYaw + (GroundSpeed.mc.player.rotationYaw - GroundSpeed.mc.player.prevRotationYaw) * mc.getRenderPartialTicks();
        if (forward != 0.0f) {
            if (side > 0.0f) {
                yaw += (float)(forward > 0.0f ? -45 : 45);
            } else if (side < 0.0f) {
                yaw += (float)(forward > 0.0f ? 45 : -45);
            }
            side = 0.0f;
            if (forward > 0.0f) {
                forward = 1.0f;
            } else if (forward < 0.0f) {
                forward = -1.0f;
            }
        }
        double sin = Math.sin(Math.toRadians(yaw + 90.0f));
        double cos = Math.cos(Math.toRadians(yaw + 90.0f));
        double posX = (double)forward * speed * cos + (double)side * speed * sin;
        double posZ = (double)forward * speed * sin - (double)side * speed * cos;
        return new double[]{posX, posZ};
    }
}
