package fat.vonware.features.modules.player;

import fat.vonware.event.events.TurnEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FreeLook
extends Module {
    private float dYaw;
    private float dPitch = 0.0f;
    private Setting<Boolean> autoThirdPerson = this.register(new Setting<Boolean>("AutoThirdPerson", true));

    public FreeLook() {
        super("FreeLook", "FreeLook", Module.Category.PLAYER, true, false, false);
    }

    @Override
    public void onEnable() {
        this.dYaw = 0.0f;
        this.dPitch = 0.0f;
        if (this.autoThirdPerson.getValue().booleanValue()) {
            FreeLook.mc.gameSettings.thirdPersonView = 1;
        }
    }

    @Override
    public void onDisable() {
        if (this.autoThirdPerson.getValue().booleanValue()) {
            FreeLook.mc.gameSettings.thirdPersonView = 0;
        }
    }

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (FreeLook.mc.gameSettings.thirdPersonView > 0) {
            event.setYaw(event.getYaw() + this.dYaw);
            event.setPitch(event.getPitch() + this.dPitch);
        }
    }

    @SubscribeEvent
    public void onTurnEvent(TurnEvent event) {
        if (FreeLook.mc.gameSettings.thirdPersonView > 0) {
            this.dYaw += (float)((double)event.getYaw() * 0.15);
            this.dPitch -= (float)((double)event.getPitch() * 0.15);
            this.dPitch = MathHelper.clamp((float)this.dPitch, (float)-90.0f, (float)90.0f);
            event.isCancelable();
        }
    }
}
