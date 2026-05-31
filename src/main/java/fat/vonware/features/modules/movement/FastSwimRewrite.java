package fat.vonware.features.modules.movement;

import fat.vonware.event.events.MoveEvent;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.MovementUtil;
import fat.vonware.util.Timer;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FastSwimRewrite
extends Module {
    protected final Setting<Double> vWater = new Setting<Double>("V-Water", 1.0, 0.1, 20.0);
    protected final Setting<Double> downWater = new Setting<Double>("Down-Water", 1.0, 0.1, 20.0);
    protected final Setting<Double> hWater = new Setting<Double>("H-Water", 1.0, 0.1, 20.0);
    protected final Setting<Double> vLava = new Setting<Double>("Up-Lava", 1.0, 0.1, 20.0);
    protected final Setting<Double> downLava = new Setting<Double>("Down-Lava", 1.0, 0.1, 20.0);
    protected final Setting<Double> hLava = new Setting<Double>("H-Lava", 1.0, 0.1, 20.0);
    protected final Setting<Boolean> strafe = new Setting<Boolean>("Strafe", false);
    protected final Setting<Boolean> fall = new Setting<Boolean>("Fall", false);
    protected final Setting<Boolean> accelerate = new Setting<Boolean>("Accelerate", false);
    protected final Setting<Double> accelerateFactor = new Setting<Double>("Factor", 1.1, 0.1, 20.0);
    protected double lavaSpeed;
    protected double waterSpeed;
    private final Timer timer;

    public FastSwimRewrite() {
        super("3arthSwim", "", Module.Category.MOVEMENT, true, false, false);
        this.register(this.vWater);
        this.register(this.downWater);
        this.register(this.hWater);
        this.register(this.vLava);
        this.register(this.downLava);
        this.register(this.hLava);
        this.register(this.strafe);
        this.register(this.fall);
        this.register(this.accelerate);
        this.register(this.accelerateFactor);
        this.timer = new Timer();
    }

    @SubscribeEvent
    public void onHMovePacket(PacketEvent.Receive event) {
        this.waterSpeed = this.hWater.getValue();
        this.lavaSpeed = this.hLava.getValue();
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (this.strafe.getValue().booleanValue()) {
            if (!this.accelerate.getValue().booleanValue() && this.timer.passed(250L)) {
                if (!FastSwimRewrite.mc.player.onGround) {
                    if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.LAVA)) {
                        MovementUtil.strafe(event, (double)this.hLava.getValue());
                        this.handleVerticalMovement(event, this.downLava.getValue(), this.hLava.getValue());
                    } else if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.WATER)) {
                        MovementUtil.strafe(event, (double)this.hWater.getValue());
                        this.handleVerticalMovement(event, this.downWater.getValue(), this.hWater.getValue());
                    }
                }
            } else if (this.accelerate.getValue().booleanValue()) {
                if (!FastSwimRewrite.mc.player.onGround) {
                    if (this.timer.passed(250L)) {
                        if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.LAVA)) {
                            this.lavaSpeed *= this.accelerateFactor.getValue().doubleValue();
                        } else if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.WATER)) {
                            this.waterSpeed *= this.accelerateFactor.getValue().doubleValue();
                        }
                    }
                    if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.LAVA)) {
                        MovementUtil.strafe(event, this.lavaSpeed);
                        this.handleVerticalMovement(event, this.downLava.getValue(), this.hLava.getValue());
                    } else if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.WATER)) {
                        MovementUtil.strafe(event, this.waterSpeed);
                        this.handleVerticalMovement(event, this.downWater.getValue(), this.hWater.getValue());
                    }
                } else {
                    this.waterSpeed = this.hWater.getValue();
                    this.lavaSpeed = this.hLava.getValue();
                }
            }
        } else if (this.timer.passed(250L) && !FastSwimRewrite.mc.player.onGround) {
            if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.LAVA)) {
                event.setX(event.getX() * this.hLava.getValue());
                event.setY(event.getY() * this.vLava.getValue());
                event.setZ(event.getZ() * this.hLava.getValue());
            } else if (FastSwimRewrite.mc.player.isInsideOfMaterial(Material.WATER)) {
                event.setX(event.getX() * this.hWater.getValue());
                event.setY(event.getY() * this.vWater.getValue());
                event.setZ(event.getZ() * this.hWater.getValue());
            }
        }
    }

    private void handleVerticalMovement(MoveEvent event, double downValue, double upValue) {
        if (!this.fall.getValue().booleanValue()) {
            if (FastSwimRewrite.mc.gameSettings.keyBindSneak.isKeyDown()) {
                event.setY(-downValue);
            } else if (FastSwimRewrite.mc.gameSettings.keyBindJump.isKeyDown()) {
                event.setY(upValue);
            } else {
                event.setY(0.0);
            }
        }
    }
}
