package fat.vonware.features.modules.combat;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.FutureUtil;
import net.minecraft.entity.Entity;

public class FutureTweaker
extends Module {
    public Setting<Boolean> silentSwapFix = new Setting<Boolean>("SilentSwapFix", false);
    public Setting<Float> disableHealth = new Setting<Float>("Disable-Health", Float.valueOf(5.0f), Float.valueOf(0.1f), Float.valueOf(10.0f), v -> this.silentSwapFix.getValue());
    public Setting<Boolean> fallbackCheck = new Setting<Boolean>("FallbackCheck", Boolean.valueOf(false), v -> this.silentSwapFix.getValue());
    private boolean wasBelowDisableHealth = false;
    private long eatingStartTime = 0L;
    private int previousAppleCount = 0;

    public FutureTweaker() {
        super("FutureTweaker", "Future", Module.Category.COMBAT, true, false, false);
        this.register(this.silentSwapFix);
        this.register(this.disableHealth);
        this.register(this.fallbackCheck);
    }

    @Override
    public void onUpdate() {
        if (FutureTweaker.mc.player != null) {
            float currentHealth = FutureUtil.getHealth((Entity)FutureTweaker.mc.player, false);
            if (currentHealth < this.disableHealth.getValue().floatValue() && !this.wasBelowDisableHealth) {
                FutureTweaker.mc.player.sendChatMessage(".t AutoCrystal");
                this.wasBelowDisableHealth = true;
                this.eatingStartTime = System.currentTimeMillis();
                this.previousAppleCount = FutureUtil.getEnchantedGoldenAppleCount();
            } else if (this.wasBelowDisableHealth && FutureUtil.hasCompletedEatingCycle(this.eatingStartTime) && FutureUtil.hasAppleCountDecreased(this.previousAppleCount)) {
                FutureTweaker.mc.player.sendChatMessage(".t AutoCrystal");
                this.wasBelowDisableHealth = false;
            }
        }
    }
}
