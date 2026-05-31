package fat.vonware.mixin.mixins;

import com.google.common.base.Predicate;
import fat.vonware.Vonware;
import fat.vonware.features.modules.render.CustomSky;
import java.awt.Color;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={World.class})
public class MixinWorld {
    @Redirect(method={"getEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;Lcom/google/common/base/Predicate;)Ljava/util/List;"}, at=@At(value="INVOKE", target="Lnet/minecraft/world/chunk/Chunk;getEntitiesOfTypeWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lcom/google/common/base/Predicate;)V"))
    public <T extends Entity> void getEntitiesOfTypeWithinAABBHook(Chunk chunk, Class<? extends T> entityClass, AxisAlignedBB aabb, List<T> listToFill, Predicate<? super T> filter) {
        try {
            chunk.getEntitiesOfTypeWithinAABB(entityClass, aabb, listToFill, filter);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    @Inject(method={"getSkyColorBody"}, at={@At(value="RETURN")}, cancellable=true, remap=false)
    public void getSkyColorBody(Entity entityIn, float partialTicks, CallbackInfoReturnable<Vec3d> cir) {
        Color color;
        if (Vonware.moduleManager == null) {
            return;
        }
        CustomSky CUSTOM_SKY = Vonware.moduleManager.getModuleByClass(CustomSky.class);
        if (CUSTOM_SKY != null && CUSTOM_SKY.isEnabled() && CUSTOM_SKY.sky.getValue().booleanValue() && (color = CUSTOM_SKY.getSkyColor()) != null) {
            cir.setReturnValue(new Vec3d((float)color.getRed() / 255.0f, (float)color.getGreen() / 255.0f, (float)color.getBlue() / 255.0f));
        }
    }
}
