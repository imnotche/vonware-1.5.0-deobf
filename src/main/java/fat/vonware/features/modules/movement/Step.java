package fat.vonware.features.modules.movement;

import fat.vonware.event.events.StepEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import net.minecraft.block.material.Material;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Step
extends Module {
    private final Setting<StepMode> mode = new Setting<StepMode>("Step Mode", StepMode.NCP);
    private final Setting<Integer> stepHeight = new Setting<Integer>("Height", 2, 1, 5);
    private final Setting<Boolean> turnOff = new Setting<Boolean>("Disable", false);
    private static Step instance;

    public Step() {
        super("Step", "Uppsies", Module.Category.MOVEMENT, true, false, false);
        this.register(this.stepHeight);
        this.register(this.turnOff);
        this.register(this.mode);
        instance = this;
    }

    public static Step getInstance() {
        if (instance == null) {
            instance = new Step();
        }
        return instance;
    }

    @Override
    public String getDisplayInfo() {
        return this.mode.getValue().name();
    }

    @SubscribeEvent
    public void onStep(StepEvent event) {
        if (Step.mc.player.onGround && !Step.mc.player.isInsideOfMaterial(Material.WATER) && !Step.mc.player.isInsideOfMaterial(Material.LAVA) && Step.mc.player.collidedVertically && Step.mc.player.fallDistance == 0.0f && !Step.mc.gameSettings.keyBindJump.isPressed() && !Step.mc.player.isOnLadder()) {
            event.setHeight(this.stepHeight.getValue().intValue());
            double rheight = Step.mc.player.getEntityBoundingBox().minY - Step.mc.player.posY;
            if (rheight >= 0.625) {
                if (this.mode.getValue() == StepMode.NCP) {
                    this.ncpStep(rheight);
                } else if (this.mode.getValue() == StepMode.Vanilla) {
                    this.vanillaStep(rheight);
                }
                if (this.turnOff.getValue().booleanValue()) {
                    this.disable();
                }
            }
        } else {
            event.setHeight(0.6f);
        }
    }

    private void ncpStep(double height) {
        block12: {
            double posZ;
            double posX;
            double y;
            block11: {
                y = Step.mc.player.posY;
                posX = Step.mc.player.posX;
                posZ = Step.mc.player.posZ;
                if (!(height < 1.1)) break block11;
                double first = 0.42;
                double second = 0.75;
                if (height != 1.0) {
                    first *= height;
                    second *= height;
                    if (first > 0.425) {
                        first = 0.425;
                    }
                    if (second > 0.78) {
                        second = 0.78;
                    }
                    if (second < 0.49) {
                        second = 0.49;
                    }
                }
                Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + first, posZ, false));
                if (!(y + second < y + height)) break block12;
                Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + second, posZ, false));
                break block12;
            }
            if (height < 1.6) {
                double[] offset;
                for (double off : offset = new double[]{0.42, 0.33, 0.24, 0.083, -0.078}) {
                    Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + off, posZ, false));
                }
            } else if (height < 2.1) {
                double[] heights;
                for (double off : heights = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869}) {
                    Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + off, posZ, false));
                }
            } else {
                double[] heights;
                for (double off : heights = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.907}) {
                    Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + off, posZ, false));
                }
            }
        }
    }

    @Override
    public void onDisable() {
        Step.mc.player.stepHeight = 0.5f;
        EntityUtil.setTimer(1.0f);
    }

    private void vanillaStep(double height) {
        double y = Step.mc.player.posY;
        double posX = Step.mc.player.posX;
        double posZ = Step.mc.player.posZ;
        if (height < 1.1) {
            Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + 0.42, posZ, false));
        } else {
            Step.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(posX, y + 0.75, posZ, false));
        }
    }

    public static enum StepMode {
        NCP,
        Vanilla;

    }
}
