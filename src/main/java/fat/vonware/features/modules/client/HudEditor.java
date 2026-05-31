package fat.vonware.features.modules.client;

import fat.vonware.features.gui.VonwareGui;
import fat.vonware.features.modules.Module;
import fat.vonware.util.Util;
import net.minecraft.client.gui.GuiScreen;

public class HudEditor
extends Module {
    public HudEditor() {
        super("HudEditor", "Passcode oni-chan :3", Module.Category.CLIENT, true, false, false);
    }

    @Override
    public void onEnable() {
        Util.mc.displayGuiScreen((GuiScreen)new VonwareGui(true));
        this.disable();
    }
}
