package fat.vonware.mixin.mixins;

import fat.vonware.Vonware;
import fat.vonware.features.modules.render.PopParticles;
import net.minecraft.client.particle.ParticleSimpleAnimated;
import net.minecraft.client.particle.ParticleTotem;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(value=Side.CLIENT)
@Mixin(value={ParticleTotem.class})
public abstract class MixinParticleTotem
extends ParticleSimpleAnimated {
    public MixinParticleTotem(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, 176, 8, -0.05f);
        this.motionX = xSpeedIn;
        this.motionY = ySpeedIn;
        this.motionZ = zSpeedIn;
    }

    @Inject(method={"<init>"}, at={@At(value="RETURN")})
    public void onParticleTotem(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, CallbackInfo info) {
        PopParticles popParticles = Vonware.moduleManager == null ? null : Vonware.moduleManager.getModuleByClass(PopParticles.class);
        if (popParticles != null && popParticles.isEnabled()) {
            if (PopParticles.mode.getValue().equals(PopParticles.ParticleType.TRANS)) {
                int rand = (int)(1.0 + Math.random() * 3.0);
                switch (rand) {
                    case 1: {
                        this.setRBGColorF(0.35686275f, 0.80784315f, 0.98039216f);
                        break;
                    }
                    case 2: {
                        this.setRBGColorF(1.0f, 1.0f, 1.0f);
                        break;
                    }
                    case 3: {
                        this.setRBGColorF(0.9607843f, 0.6627451f, 0.72156864f);
                        break;
                    }
                }
            } else {
                this.setRBGColorF((float)PopParticles.red.getValue().intValue() / 255.0f, (float)PopParticles.green.getValue().intValue() / 255.0f, (float)PopParticles.blue.getValue().intValue() / 255.0f);
            }
            this.setBaseAirFriction(0.6f);
            this.motionX *= PopParticles.duration.getValue().floatValue();
            this.motionY *= PopParticles.duration.getValue().floatValue();
            this.motionZ *= PopParticles.duration.getValue().floatValue();
        } else {
            this.particleScale *= 0.75f;
            this.particleMaxAge = 60 + this.rand.nextInt(12);
            if (this.rand.nextInt(4) == 0) {
                this.setRBGColorF(0.6f + this.rand.nextFloat() * 0.2f, 0.6f + this.rand.nextFloat() * 0.3f, this.rand.nextFloat() * 0.2f);
            } else {
                this.setRBGColorF(0.1f + this.rand.nextFloat() * 0.2f, 0.4f + this.rand.nextFloat() * 0.3f, this.rand.nextFloat() * 0.2f);
            }
            this.setBaseAirFriction(0.6f);
        }
    }
}
