package fat.vonware.features.modules.combat;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;

public class FutureFacePlace
extends Module {
    public final Setting<Float> base = new Setting<Float>("BaseDamage", Float.valueOf(6.0f), Float.valueOf(0.0f), Float.valueOf(20.0f));
    public final Setting<Float> enableDamage = new Setting<Float>("Faceplace", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(6.0f));

    public FutureFacePlace() {
        super("FutureMinDamage", "", Module.Category.COMBAT, true, false, false);
        this.register(this.base);
        this.register(this.enableDamage);
    }

    @Override
    public void onDisable() {
        if (FutureFacePlace.mc.player == null || FutureFacePlace.mc.world == null) {
            return;
        }
        FutureFacePlace.mc.player.sendChatMessage(".Autocrystal mindamage " + this.base.getValue());
    }

    @Override
    public void onEnable() {
        if (FutureFacePlace.mc.player == null || FutureFacePlace.mc.world == null) {
            return;
        }
        FutureFacePlace.mc.player.sendChatMessage(".Autocrystal mindamage " + this.enableDamage.getValue());
    }
}
