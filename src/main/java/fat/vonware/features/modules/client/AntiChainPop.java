package fat.vonware.features.modules.client;

import fat.vonware.Vonware;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class AntiChainPop
extends Module {
    private final Setting<Float> health = new Setting<Float>("Health", Float.valueOf(10.0f), Float.valueOf(0.0f), Float.valueOf(20.0f));
    private boolean wasBelowThreshold = false;

    public AntiChainPop() {
        super("AntiChainPop", "", Module.Category.CLIENT, true, false, false);
        this.register(this.health);
    }

    @Override
    public String getDisplayInfo() {
        if (AntiChainPop.mc.player != null) {
            float currentHealth = AntiChainPop.mc.player.getHealth();
            return "" + currentHealth;
        }
        return "Health: N/A";
    }

    @Override
    public void onUpdate() {
        if (AntiChainPop.mc.player != null) {
            float currentHealth = AntiChainPop.mc.player.getHealth();
            if (currentHealth <= this.health.getValue().floatValue()) {
                if (!this.wasBelowThreshold) {
                    Module holeSnap = Vonware.moduleManager.getModuleByName("HoleSnap");
                    if (holeSnap != null && !holeSnap.isEnabled()) {
                        holeSnap.enable();
                    }
                    this.wasBelowThreshold = true;
                }
            } else {
                this.wasBelowThreshold = false;
            }
        }
    }
}
