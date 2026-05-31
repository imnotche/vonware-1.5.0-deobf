package fat.vonware.features.modules.movement;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.mixin.mixins.accessor.IMinecraft;
import fat.vonware.mixin.mixins.accessor.ITimer;

public class TickAcceleration
extends Module {
    public Setting<Float> multiplier = new Setting<Float>("Multiplier", Float.valueOf(2.0f), Float.valueOf(0.1f), Float.valueOf(10.0f));
    public Setting<Boolean> autoDisable = new Setting<Boolean>("Auto Disable", false);
    public Setting<Float> disableDelay = new Setting<Float>("Disable-After", Float.valueOf(2.0f), Float.valueOf(0.1f), Float.valueOf(10.0f), v -> this.autoDisable.getValue());
    public Setting<Boolean> strictAcceleration = new Setting<Boolean>("Strict", false);
    public Setting<Integer> tickIncrease = new Setting<Integer>("Tick Increase", Integer.valueOf(10), Integer.valueOf(0), Integer.valueOf(20), v -> this.strictAcceleration.getValue());
    private long activationTime = 0L;
    private float currentTickLength = 50.0f;

    public TickAcceleration() {
        super("TickAcceleration", "", Module.Category.MOVEMENT, true, false, false);
        this.register(this.multiplier);
        this.register(this.autoDisable);
        this.register(this.disableDelay);
        this.register(this.strictAcceleration);
        this.register(this.tickIncrease);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.activationTime = System.currentTimeMillis();
        this.resetTickSpeed();
    }

    @Override
    public void onDisable() {
        this.resetTickSpeed();
    }

    @Override
    public void onTick() {
        long elapsedTime;
        if (this.autoDisable.getValue().booleanValue() && (float)(elapsedTime = System.currentTimeMillis() - this.activationTime) >= this.disableDelay.getValue().floatValue() * 1000.0f) {
            this.disable();
            return;
        }
        this.adjustTickSpeed();
    }

    private void adjustTickSpeed() {
        float targetTickLength = 50.0f / this.multiplier.getValue().floatValue();
        if (this.strictAcceleration.getValue().booleanValue()) {
            if (this.currentTickLength < targetTickLength) {
                this.currentTickLength = Math.min(this.currentTickLength + (float)this.tickIncrease.getValue().intValue(), targetTickLength);
            } else if (this.currentTickLength > targetTickLength) {
                this.currentTickLength = targetTickLength;
            }
        } else {
            this.currentTickLength = targetTickLength;
        }
        ((ITimer)((IMinecraft)mc).getTimer()).setTickLength(this.currentTickLength);
    }

    private void resetTickSpeed() {
        this.currentTickLength = 50.0f;
        ((ITimer)((IMinecraft)mc).getTimer()).setTickLength(this.currentTickLength);
    }
}
