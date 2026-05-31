package fat.vonware.features.modules.movement;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Bind;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Timer;
import fat.vonware.util.holeesp.Enums.SafetyEnum;
import fat.vonware.util.holeesp.Hole;
import fat.vonware.util.holeesp.HoleUtil;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.math.BlockPos;

public class StepBoost
extends Module {
    protected final Setting<Mode> mode = new Setting<Mode>("Mode", Mode.Smart);
    public Setting<Float> tickShiftDelay = new Setting<Float>("Delay", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(5.0f), v -> this.mode.getValue() == Mode.Smart);
    public final Setting<Bind> keyBind = new Setting<Bind>("Step Bind", new Bind(-1), v -> this.mode.getValue() == Mode.Bind);
    private boolean wasPressed = false;
    private boolean wasInHole = false;
    private final Timer timer = new Timer();

    public StepBoost() {
        super("StepBoost", "Step Boost", Module.Category.MOVEMENT, true, false, false);
        this.register(this.tickShiftDelay);
        this.register(this.mode);
        this.register(this.keyBind);
    }

    @Override
    public String getDisplayInfo() {
        return this.mode.getValue().name();
    }

    @Override
    public void onUpdate() {
        if (this.mode.getValue() == Mode.Smart) {
            boolean inHole = this.isInHole();
            if (inHole && !this.wasInHole && !(StepBoost.mc.currentScreen instanceof GuiChat)) {
                StepBoost.mc.player.sendChatMessage(".t TickShift");
                this.wasInHole = true;
                this.timer.reset();
            } else if (!inHole && this.wasInHole) {
                if (this.timer.passedMs((long)(this.tickShiftDelay.getValue().floatValue() * 1000.0f))) {
                    StepBoost.mc.player.sendChatMessage(".t TickShift");
                    this.wasInHole = false;
                }
            } else if (!inHole) {
                this.timer.reset();
            }
        } else if (this.mode.getValue() == Mode.Bind) {
            if (this.keyBind.getValue().isDown()) {
                if (!this.wasPressed && !(StepBoost.mc.currentScreen instanceof GuiChat)) {
                    StepBoost.mc.player.sendChatMessage(".t TickShift");
                    this.wasPressed = true;
                }
            } else {
                this.wasPressed = false;
            }
        }
    }

    private boolean isInHole() {
        BlockPos playerPos = new BlockPos(StepBoost.mc.player.posX, StepBoost.mc.player.posY, StepBoost.mc.player.posZ);
        Hole hole = HoleUtil.getHole(playerPos, false);
        return hole != null && (hole.getSafety() == SafetyEnum.BEDROCK || hole.getSafety() == SafetyEnum.OBBY || hole.getSafety() == SafetyEnum.MIXED);
    }

    public static enum Mode {
        Smart,
        Bind;

    }
}
