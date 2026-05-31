package fat.vonware.features.modules.movement;

import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FastSwim
extends Module {
    public Setting<Boolean> water = new Setting<Boolean>("Water", true);
    public Setting<Float> waterHorizontal = new Setting<Float>("WaterHorizontal", Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(8.0f), v -> this.water.getValue());
    public Setting<Float> waterUp = new Setting<Float>("WaterUp", Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(8.0f), v -> this.water.getValue());
    public Setting<Float> waterDown = new Setting<Float>("WaterDown", Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(8.0f), v -> this.water.getValue());
    public Setting<Boolean> lava = new Setting<Boolean>("Lava", true);
    public Setting<Float> lavaHorizontal = new Setting<Float>("LavaHorizontal", Float.valueOf(2.89f), Float.valueOf(1.0f), Float.valueOf(8.0f), v -> this.lava.getValue());
    public Setting<Float> lavaUp = new Setting<Float>("LavaUp", Float.valueOf(3.08f), Float.valueOf(1.0f), Float.valueOf(8.0f), v -> this.lava.getValue());
    public Setting<Float> lavaDown = new Setting<Float>("LavaDown", Float.valueOf(2.09f), Float.valueOf(1.0f), Float.valueOf(8.0f), v -> this.lava.getValue());
    public Setting<Boolean> yStop = new Setting<Boolean>("No Y Fall", false);
    public Setting<Float> factor = new Setting<Float>("Factor", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(2.0f));
    private double lastHorizontalSpeed = 1.0;
    private double lastVerticalSpeed = 1.0;

    public FastSwim() {
        super("FastSwim", "Swim.", Module.Category.MOVEMENT, true, false, false);
        this.register(this.water);
        this.register(this.waterHorizontal);
        this.register(this.waterUp);
        this.register(this.waterDown);
        this.register(this.lava);
        this.register(this.lavaHorizontal);
        this.register(this.lavaUp);
        this.register(this.lavaDown);
        this.register(this.yStop);
        this.register(this.factor);
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (FastSwim.mc.player.isInLava() || FastSwim.mc.player.isInsideOfMaterial(Material.LAVA)) {
            if (this.lava.getValue().booleanValue()) {
                this.adjustSpeed(event, this.lavaHorizontal.getValue().floatValue(), FastSwim.mc.player.motionY > 0.0 ? (double)this.lavaUp.getValue().floatValue() : (double)this.lavaDown.getValue().floatValue(), this.factor.getValue().floatValue());
            }
        } else if ((FastSwim.mc.player.isInWater() || FastSwim.mc.player.isInsideOfMaterial(Material.WATER)) && this.water.getValue().booleanValue()) {
            this.adjustSpeed(event, this.waterHorizontal.getValue().floatValue(), FastSwim.mc.player.motionY > 0.0 ? (double)this.waterUp.getValue().floatValue() : (double)this.waterDown.getValue().floatValue(), this.factor.getValue().floatValue());
        }
        if (this.yStop.getValue().booleanValue()) {
            if (FastSwim.mc.gameSettings.keyBindSneak.isKeyDown()) {
                event.setY(-this.lavaDown.getValue().floatValue());
            } else if (FastSwim.mc.gameSettings.keyBindJump.isKeyDown()) {
                event.setY(this.lavaUp.getValue().floatValue());
            } else {
                event.setY(0.0);
            }
        }
    }

    private void adjustSpeed(MoveEvent event, double targetHorizontalSpeed, double targetVerticalSpeed, float resistanceFactor) {
        this.lastHorizontalSpeed = this.smoothTransition(this.lastHorizontalSpeed, targetHorizontalSpeed, 0.05);
        this.lastVerticalSpeed = this.smoothTransition(this.lastVerticalSpeed, targetVerticalSpeed, 0.05);
        event.setX(event.getX() * this.lastHorizontalSpeed * (double)resistanceFactor);
        event.setY(event.getY() * this.lastVerticalSpeed * (double)resistanceFactor);
        event.setZ(event.getZ() * this.lastHorizontalSpeed * (double)resistanceFactor);
    }

    private double smoothTransition(double current, double target, double factor) {
        return current + (target - current) * factor;
    }
}
