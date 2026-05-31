package fat.vonware.mixin.mixins.accessor;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={PlayerControllerMP.class})
public interface IPlayerControllerMP {
    @Accessor(value="currentPlayerItem")
    public void setCurrentPlayerItem(int var1);

    @Accessor(value="isHittingBlock")
    public void setHittingBlock(boolean var1);

    @Accessor(value="blockHitDelay")
    public void setBlockHitDelay(int var1);

    @Invoker(value="syncCurrentPlayItem")
    public void syncItem();
}
