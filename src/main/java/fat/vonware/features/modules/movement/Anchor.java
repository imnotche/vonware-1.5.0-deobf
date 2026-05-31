package fat.vonware.features.modules.movement;

import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.PlayerUtil;
import fat.vonware.util.PositionUtil;
import fat.vonware.util.holeesp.Hole;
import fat.vonware.util.holeesp.HoleUtil;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Anchor
extends Module {
    private final Setting<Integer> pitch = new Setting<Integer>("Pitch", 37, 0, 90);
    private final Setting<Boolean> doubles = new Setting<Boolean>("Doubles", true);
    private final Setting<Boolean> stopMotion = new Setting<Boolean>("StopMotion", false);
    private final Setting<Boolean> pullDown = new Setting<Boolean>("PullDown", false);
    private final Setting<Boolean> terrain = new Setting<Boolean>("Terrain", false);
    protected boolean anchoring;

    public Anchor() {
        super("Anchor", "Pulls you down into holes", Module.Category.MOVEMENT, true, false, false);
        this.register(this.pitch);
        this.register(this.doubles);
        this.register(this.stopMotion);
        this.register(this.pullDown);
        this.register(this.terrain);
        this.anchoring = false;
    }

    @Override
    public void onEnable() {
        this.anchoring = false;
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (PlayerUtil.isNull()) {
            return;
        }
        if (Anchor.mc.player.rotationPitch < (float)this.pitch.getValue().intValue()) {
            this.anchoring = false;
            return;
        }
        BlockPos playerPos = PositionUtil.getPosition();
        IBlockState headState = Anchor.mc.world.getBlockState(playerPos.up());
        boolean head = false;
        if (headState.getBlock() != Blocks.AIR) {
            boolean bl = head = headState.getBoundingBox((IBlockAccess)Anchor.mc.world, (BlockPos)playerPos).offset((BlockPos)playerPos).maxY > Anchor.mc.player.posY;
        }
        if (EntityUtil.isInBurrow((EntityPlayer)Anchor.mc.player) || HoleUtil.isHole(PositionUtil.getPosition()) || head) {
            this.anchoring = false;
            return;
        }
        int height = 5;
        for (int i = 0; i <= height; ++i) {
            if (Anchor.mc.world.isAirBlock(playerPos.down(i + 1))) {
                this.anchoring = false;
                continue;
            }
            Hole hole = HoleUtil.getHole(playerPos.down(i), this.doubles.getValue(), this.terrain.getValue());
            if (hole == null) {
                this.anchoring = false;
                break;
            }
            Vec3d vec = HoleUtil.getCenter(hole);
            if (this.stopMotion.getValue().booleanValue()) {
                Anchor.mc.player.motionX = 0.0;
                Anchor.mc.player.motionZ = 0.0;
                Anchor.mc.player.movementInput.moveForward = 0.0f;
                Anchor.mc.player.movementInput.moveStrafe = 0.0f;
            }
            if (Anchor.mc.player.motionY > -0.1 && this.pullDown.getValue().booleanValue()) {
                Anchor.mc.player.motionY = -0.1;
            }
            double xSpeed = vec.x - Anchor.mc.player.posX;
            double zSpeed = vec.z - Anchor.mc.player.posZ;
            event.setX(xSpeed / 2.0);
            event.setZ(zSpeed / 2.0);
            this.anchoring = true;
        }
    }

    public boolean isAnchoring() {
        return this.isEnabled() && this.anchoring;
    }
}
