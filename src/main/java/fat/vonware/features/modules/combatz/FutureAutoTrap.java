package fat.vonware.features.modules.combatz;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class FutureAutoTrap
extends Module {
    private double initialY;
    private final Setting<Boolean> disableOnJump = new Setting<Boolean>("Jump Disable", true);
    private final double maxRange = 5.0;

    public FutureAutoTrap() {
        super("AutoTrap", "", Module.Category.COMBATZ, true, false, false);
        this.register(this.disableOnJump);
    }

    @Override
    public String getDisplayInfo() {
        if (FutureAutoTrap.mc.player == null || FutureAutoTrap.mc.world == null) {
            return "No Players";
        }
        Optional<EntityPlayer> closestPlayer = FutureAutoTrap.mc.world.playerEntities.stream().filter(player -> player != FutureAutoTrap.mc.player && !player.isDead && (double)FutureAutoTrap.mc.player.getDistance((Entity)player) <= 5.0).min(Comparator.comparingDouble(player -> FutureAutoTrap.mc.player.getDistance((Entity)player)));
        return closestPlayer.map(EntityPlayer::func_70005_c_).orElse("No Players");
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (FutureAutoTrap.mc.player != null) {
            this.initialY = FutureAutoTrap.mc.player.posY;
        }
    }

    @Override
    public void onUpdate() {
        if (this.disableOnJump.getValue().booleanValue() && FutureAutoTrap.mc.player != null && FutureAutoTrap.mc.player.posY > this.initialY) {
            this.disable();
        }
    }
}
