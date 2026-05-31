package fat.vonware.features.modules.render;

import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class PlayerAnimation
extends Module {
    protected final Setting<Mode> mode = new Setting<Mode>("Mode", Mode.Crouch);

    public PlayerAnimation() {
        super("PlayerTweaks", "T", Module.Category.RENDER, true, false, false);
        this.register(this.mode);
    }

    @Override
    public void onUpdate() {
        for (EntityPlayer player : PlayerAnimation.mc.world.playerEntities) {
            if (this.mode.getValue() == Mode.Crouch && player != PlayerAnimation.mc.player) {
                player.setSneaking(true);
                continue;
            }
            if (this.mode.getValue() != Mode.Still || player == PlayerAnimation.mc.player) continue;
            player.setSneaking(false);
        }
    }

    @Override
    public void onDisable() {
        for (EntityPlayer player : PlayerAnimation.mc.world.playerEntities) {
            if (this.mode.getValue() == Mode.Crouch && player != PlayerAnimation.mc.player) {
                player.setSneaking(true);
                continue;
            }
            if (this.mode.getValue() != Mode.Still || player == PlayerAnimation.mc.player) continue;
            player.setSneaking(false);
        }
    }

    @Override
    @SubscribeEvent
    public void onRender3D(Render3DEvent e) {
        for (EntityPlayer player : PlayerAnimation.mc.world.playerEntities) {
            if (this.mode.getValue() != Mode.Still || player == PlayerAnimation.mc.player) continue;
            player.limbSwing = 0.0f;
            player.limbSwingAmount = 0.0f;
        }
    }

    public static enum Mode {
        Crouch,
        Still;

    }
}
