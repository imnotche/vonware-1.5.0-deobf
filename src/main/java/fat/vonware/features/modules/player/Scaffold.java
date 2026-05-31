package fat.vonware.features.modules.player;

import fat.vonware.event.events.MotionEvent;
import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockPlaceModules.BlockPlaceUtil;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.MovementUtil;
import fat.vonware.util.Timer;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Scaffold
extends Module {
    private final Setting<Boolean> smart = new Setting<Boolean>("Smart", false);
    private final Setting<Integer> health = new Setting<Integer>("Health", Integer.valueOf(5), Integer.valueOf(0), Integer.valueOf(20), v -> this.smart.getValue());
    private final Setting<Boolean> safeWalk = new Setting<Boolean>("SafeWalk", true);
    private final Setting<Boolean> extend = new Setting<Boolean>("Extend", true);
    private final Setting<Integer> extendBy = new Setting<Integer>("Extend By", Integer.valueOf(1), Integer.valueOf(0), Integer.valueOf(5), v -> this.extend.getValue());
    private final Setting<Boolean> breakCrystal = new Setting<Boolean>("Break Crystal", true);
    private final Setting<Boolean> rotate = new Setting<Boolean>("Rotate", true);
    private final Setting<Integer> rotateTimerSetting = new Setting<Integer>("Rotate Timer", Integer.valueOf(8), Integer.valueOf(0), Integer.valueOf(10), v -> this.rotate.getValue());
    private final Setting<Boolean> swing = new Setting<Boolean>("Swing", false);
    private final Setting<Integer> placeDelay = new Setting<Integer>("PlaceDelay", 1, 0, 5);
    private final Setting<SwapMode> autoSwap = new Setting<SwapMode>("AutoSwap", SwapMode.Silent);
    private final Setting<Boolean> search = new Setting<Boolean>("Search", true);
    private final Setting<Boolean> allowUp = new Setting<Boolean>("AllowUp", Boolean.valueOf(false), v -> this.search.getValue());
    private final Setting<Float> range = new Setting<Float>("Range", Float.valueOf(3.5f), Float.valueOf(2.5f), Float.valueOf(5.0f), v -> this.search.getValue());
    private final Setting<Boolean> tower = new Setting<Boolean>("Tower", true);
    private final Setting<Boolean> down = new Setting<Boolean>("Down", false);
    private final Setting<Boolean> sameY = new Setting<Boolean>("SameY", false);
    private final Setting<Float> yCheck = new Setting<Float>("YCheck", Float.valueOf(2.5f), Float.valueOf(2.5f), Float.valueOf(12.0f), v -> this.sameY.getValue());
    private final Setting<Boolean> airCheck = new Setting<Boolean>("AirCheck", Boolean.valueOf(true), v -> this.sameY.getValue());
    private final Timer timer = new Timer();
    private final Timer placeTimer = new Timer();
    private final Timer rotateTimer = new Timer();
    private BlockPos PlacePos;
    private float lastYaw;
    private float lastPitch;

    public Scaffold() {
        super("Scaffold", "Places blocks underneath you", Module.Category.PLAYER, true, false, false);
        this.register(this.safeWalk);
        this.register(this.extend);
        this.register(this.extendBy);
        this.register(this.breakCrystal);
        this.register(this.rotate);
        this.register(this.rotateTimerSetting);
        this.register(this.swing);
        this.register(this.placeDelay);
        this.register(this.autoSwap);
        this.register(this.search);
        this.register(this.allowUp);
        this.register(this.range);
        this.register(this.tower);
        this.register(this.down);
        this.register(this.sameY);
        this.register(this.yCheck);
        this.register(this.airCheck);
        this.register(this.smart);
        this.register(this.health);
        this.lastYaw = 0.0f;
        this.lastPitch = 0.0f;
    }

    @Override
    public String getDisplayInfo() {
        return "Instant";
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (!this.safeWalk.getValue().booleanValue()) {
            return;
        }
        if (this.down.getValue().booleanValue() && Scaffold.mc.gameSettings.keyBindSprint.isKeyDown()) {
            return;
        }
        double x = event.getX();
        double y = event.getY();
        double z = event.getZ();
        if (Scaffold.mc.player.onGround) {
            double increment = 0.05;
            while (x != 0.0 && this.isOffsetBBEmpty(x, -1.0, 0.0)) {
                if (x < 0.05 && x >= -0.05) {
                    x = 0.0;
                    continue;
                }
                if (x > 0.0) {
                    x -= 0.05;
                    continue;
                }
                x += 0.05;
            }
            while (z != 0.0 && this.isOffsetBBEmpty(0.0, -1.0, z)) {
                if (z < 0.05 && z >= -0.05) {
                    z = 0.0;
                    continue;
                }
                if (z > 0.0) {
                    z -= 0.05;
                    continue;
                }
                z += 0.05;
            }
            while (x != 0.0 && z != 0.0 && this.isOffsetBBEmpty(x, -1.0, z)) {
                if (z < 0.05 && z >= -0.05) {
                    z = 0.0;
                    continue;
                }
                if (z > 0.0) {
                    z -= 0.05;
                    continue;
                }
                z += 0.05;
            }
        }
        event.setX(x);
        event.setY(y);
        event.setZ(z);
    }

    public boolean isOffsetBBEmpty(double offsetX, double offsetY, double offsetZ) {
        EntityPlayerSP playerSP = Scaffold.mc.player;
        return Scaffold.mc.world.getCollisionBoxes((Entity)playerSP, playerSP.getEntityBoundingBox().offset(offsetX, offsetY, offsetZ)).isEmpty();
    }

    @Override
    public void onEnable() {
        this.PlacePos = new BlockPos(Scaffold.mc.player.posX, Scaffold.mc.player.posY - 1.0, Scaffold.mc.player.posZ);
        this.timer.reset();
    }

    @Override
    public void onTick() {
        if (!this.placeTimer.passedMs((long)this.placeDelay.getValue().intValue() * 100L)) {
            return;
        }
        if (this.PlacePos == null) {
            this.PlacePos = new BlockPos(Scaffold.mc.player.posX, Scaffold.mc.player.posY - 1.0, Scaffold.mc.player.posZ);
        }
        if (this.smart.getValue().booleanValue() && Scaffold.mc.player.getHealth() <= (float)this.health.getValue().intValue()) {
            this.disable();
            return;
        }
        this.doScaffold();
    }

    public void doScaffold() {
        if (!MovementUtil.isJumping()) {
            this.timer.reset();
        }
        if (this.tower.getValue().booleanValue() && this.breakCrystal.getValue().booleanValue()) {
            BlockUtil.breakCrystalInWay(this.PlacePos);
        }
        BlockPos blockPos = this.PlacePos = this.sameY.getValue() == false || Scaffold.mc.player.posY - (double)this.PlacePos.getY() > (double)this.yCheck.getValue().floatValue() || this.airCheck.getValue() != false && !BlockUtil.canReplace(new BlockPos(Scaffold.mc.player.posX, Scaffold.mc.player.posY - 1.0, Scaffold.mc.player.posZ)) || MovementUtil.isJumping() && !MovementUtil.isMoving() || new BlockPos(Scaffold.mc.player.posX, Scaffold.mc.player.posY - 1.0, Scaffold.mc.player.posZ).getY() < this.PlacePos.getY() ? new BlockPos(Scaffold.mc.player.posX, Scaffold.mc.player.posY - 1.0, Scaffold.mc.player.posZ) : new BlockPos(Scaffold.mc.player.posX, (double)this.PlacePos.getY(), Scaffold.mc.player.posZ);
        if (this.down.getValue().booleanValue() && Scaffold.mc.gameSettings.keyBindSprint.isKeyDown()) {
            this.PlacePos = new BlockPos(Scaffold.mc.player.posX, Scaffold.mc.player.posY - 2.0, Scaffold.mc.player.posZ);
        }
        EnumFacing facing = Scaffold.mc.player.getHorizontalFacing();
        if (MovementUtil.wasdKeys() && this.extend.getValue().booleanValue()) {
            int extendDistance = this.extendBy.getValue();
            for (int i = 1; i <= extendDistance; ++i) {
                BlockPos extendedPos = this.PlacePos.offset(facing, i);
                this.place(extendedPos);
            }
        }
        this.place(this.PlacePos);
    }

    @SubscribeEvent
    public final void onMotion(MotionEvent event) {
        if (!this.rotateTimer.passedMs((long)this.rotateTimerSetting.getValue().intValue() * 100L) && this.rotate.getValue().booleanValue()) {
            event.setYaw(this.lastYaw);
            event.setPitch(this.lastPitch);
        }
    }

    private void faceVector(Vec3d vec) {
        float[] rotations = EntityUtil.getLegitRotations(vec);
        this.lastYaw = rotations[0];
        this.lastPitch = rotations[1];
    }

    public void place(BlockPos pos) {
        if (pos.getDistance((int)Scaffold.mc.player.posX, (int)Scaffold.mc.player.posY, (int)Scaffold.mc.player.posZ) > 6.0) {
            return;
        }
        if (!BlockPlaceUtil.canReplace(pos)) {
            return;
        }
        if (this.search.getValue().booleanValue() && !BlockPlaceUtil.canBlockFacing(pos)) {
            BlockPos bestPos = null;
            double distance = 1000.0;
            boolean onlyDown = this.allowUp.getValue() == false;
            for (BlockPos pos2 : BlockUtil.getBox(this.range.getValue().floatValue(), pos)) {
                if (!BlockPlaceUtil.canPlace(pos2)) continue;
                if ((bestPos == null || pos.getDistance(pos2.getX(), pos2.getY(), pos2.getZ()) < distance) && !onlyDown) {
                    bestPos = pos2;
                    distance = pos.getDistance(pos2.getX(), pos2.getY(), pos2.getZ());
                }
                if (bestPos != null && pos.getDistance(pos2.getX(), pos2.getY(), pos2.getZ()) >= distance || pos.getY() < pos2.getY()) continue;
                bestPos = pos2;
                distance = pos.getDistance(pos2.getX(), pos2.getY(), pos2.getZ());
                onlyDown = true;
            }
            if (bestPos == null) {
                return;
            }
            pos = bestPos;
        }
        if (!BlockPlaceUtil.canPlace(pos)) {
            return;
        }
        int oldSlot = Scaffold.mc.player.inventory.currentItem;
        int newSlot = -1;
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = Scaffold.mc.player.inventory.getStackInSlot(i);
            if (InventoryUtil.isNull(stack) || !(stack.getItem() instanceof ItemBlock) || !Block.getBlockFromItem((Item)stack.getItem()).getDefaultState().isFullBlock()) continue;
            newSlot = i;
            break;
        }
        if (newSlot == -1) {
            return;
        }
        EnumFacing side = BlockPlaceUtil.getFirstFacing(pos);
        if (side == null) {
            return;
        }
        boolean switched = false;
        if (!(Scaffold.mc.player.getHeldItemMainhand().getItem() instanceof ItemBlock)) {
            if (this.autoSwap.getValue() == SwapMode.None) {
                return;
            }
            if (this.autoSwap.getValue() == SwapMode.Silent) {
                switched = true;
            }
            InventoryUtil.doSwap(newSlot);
        }
        if (MovementUtil.isJumping() && !MovementUtil.isMoving() && this.tower.getValue().booleanValue()) {
            Scaffold.mc.player.motionX = 0.0;
            Scaffold.mc.player.motionZ = 0.0;
            Scaffold.mc.player.jump();
            if (this.timer.passedMs(1500L)) {
                Scaffold.mc.player.motionY = -0.28;
                this.timer.reset();
            }
        }
        this.rotateTimer.reset();
        BlockPos neighbour = pos.offset(side);
        EnumFacing opposite = side.getOpposite();
        this.faceVector(new Vec3d((Vec3i)neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5)));
        this.placeTimer.reset();
        BlockPlaceUtil.placeBlock(pos, EnumHand.MAIN_HAND, this.rotate.getValue(), false, this.swing.getValue());
        if (switched) {
            InventoryUtil.doSwap(oldSlot);
        }
    }

    public static enum SwapMode {
        None,
        Normal,
        Silent;

    }
}
