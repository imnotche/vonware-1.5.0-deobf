package fat.vonware.mixin.mixins.accessor;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={EntityRenderer.class})
public interface IEntityRenderer {
    @Accessor(value="rendererUpdateCount")
    public int getRendererUpdateCount();

    @Accessor(value="rainXCoords")
    public float[] getRainXCoords();

    @Accessor(value="rainYCoords")
    public float[] getRainYCoords();

    @Invoker(value="setupCameraTransform")
    public void invokeSetupCameraTransform(float var1, int var2);
}
