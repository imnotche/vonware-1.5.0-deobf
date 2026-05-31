package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import net.minecraft.client.settings.GameSettings;

public class HandSwitch
extends Module {
    public HandSwitch() {
        super("HandSwitch", "", Module.Category.RENDER, false, false, false);
    }

    @Override
    public void onEnable() {
        HandSwitch.mc.gameSettings.setOptionValue(GameSettings.Options.MAIN_HAND, 1);
    }

    @Override
    public void onDisable() {
        HandSwitch.mc.gameSettings.setOptionValue(GameSettings.Options.MAIN_HAND, 0);
    }
}
