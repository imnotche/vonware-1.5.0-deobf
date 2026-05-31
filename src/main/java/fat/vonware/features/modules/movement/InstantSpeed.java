package fat.vonware.features.modules.movement;

import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import java.util.Objects;
import net.minecraft.init.MobEffects;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class InstantSpeed
extends Module {
    public Setting<Boolean> lavaStop = new Setting<Boolean>("Lava Stop", false);
    public Setting<Boolean> waterStop = new Setting<Boolean>("Water Stop", false);
    private static InstantSpeed INSTANCE = new InstantSpeed();

    public InstantSpeed() {
        super("InstantSpeed", "instant speed", Module.Category.MOVEMENT, true, false, false);
        this.register(this.lavaStop);
        this.register(this.waterStop);
        this.setInstance();
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (this.shouldDisable()) {
            return;
        }
        double[] speed = EntityUtil.forward(InstantSpeed.getSpeed(true));
        event.setX(speed[0]);
        event.setZ(speed[1]);
    }

    public static InstantSpeed getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new InstantSpeed();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    public static double getSpeed(boolean slowness) {
        int amplifier;
        double defaultSpeed = 0.2873;
        if (InstantSpeed.mc.player.isPotionActive(MobEffects.SPEED)) {
            amplifier = Objects.requireNonNull(InstantSpeed.mc.player.getActivePotionEffect(MobEffects.SPEED)).getAmplifier();
            defaultSpeed *= 1.0 + 0.2 * (double)(amplifier + 1);
        }
        if (slowness && InstantSpeed.mc.player.isPotionActive(MobEffects.SLOWNESS)) {
            amplifier = Objects.requireNonNull(InstantSpeed.mc.player.getActivePotionEffect(MobEffects.SLOWNESS)).getAmplifier();
            defaultSpeed /= 1.0 + 0.2 * (double)(amplifier + 1);
        }
        return defaultSpeed;
    }

    private boolean shouldDisable() {
        if (this.lavaStop.getValue().booleanValue() && InstantSpeed.mc.player.isInLava()) {
            this.disable();
            return true;
        }
        if (this.waterStop.getValue().booleanValue() && InstantSpeed.mc.player.isInWater()) {
            this.disable();
            return true;
        }
        return false;
    }
}
