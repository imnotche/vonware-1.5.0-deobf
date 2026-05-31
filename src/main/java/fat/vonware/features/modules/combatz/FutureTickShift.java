package fat.vonware.features.modules.combatz;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class FutureTickShift
extends Module {
    private final Setting<Integer> amount = new Setting<Integer>("Amount", 30, 0, 40);
    private final Setting<Integer> rechargeRate = new Setting<Integer>("RechargeRate", 3, 0, 10);
    private int ticksLeft;

    public FutureTickShift() {
        super("TickShift", "", Module.Category.COMBATZ, true, false, false);
        this.register(this.amount);
        this.register(this.rechargeRate);
    }

    @Override
    public void onEnable() {
        this.ticksLeft = this.amount.getValue();
    }

    @Override
    public void onUpdate() {
        if (FutureTickShift.mc.player != null) {
            this.ticksLeft = FutureTickShift.mc.player.moveForward != 0.0f || FutureTickShift.mc.player.moveStrafing != 0.0f ? Math.max(0, this.ticksLeft - 1) : Math.min(this.amount.getValue(), this.ticksLeft + this.rechargeRate.getValue());
        }
    }

    @Override
    public String getDisplayInfo() {
        return "" + this.ticksLeft;
    }
}
