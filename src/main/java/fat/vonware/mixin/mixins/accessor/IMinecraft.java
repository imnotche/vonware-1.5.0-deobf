package fat.vonware.mixin.mixins.accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={Minecraft.class})
public interface IMinecraft {
    @Accessor(value="timer")
    Timer getTimer();

    @Accessor(value="rightClickDelayTimer")
    void setRightClickDelayTimer(int var1);
}
