package fat.vonware.features.modules.combat;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Global;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.HoleFill.HoleFillUtil;
import fat.vonware.util.HoleFill.HoleUtil;
import fat.vonware.util.HoleFill.Switch;
import fat.vonware.util.Interpolation;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.RenderMethods;
import fat.vonware.util.RotationUtil;
import fat.vonware.util.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.BlockWeb;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HoleFill
extends Module {
    private final Setting<Float> xDist = new Setting<Float>("xDist", Float.valueOf(3.5f), Float.valueOf(0.1f), Float.valueOf(6.0f), "range for filling holes horizontally");
    private final Setting<Float> yDist = new Setting<Float>("yDist", Float.valueOf(2.0f), Float.valueOf(0.1f), Float.valueOf(6.0f), "range for filling holes vertically");
    private final Setting<Boolean> smart = new Setting<Boolean>("Smart", Boolean.valueOf(true), "Automatically places blocks but only if there is an enemy nearby");
    private final Setting<Float> smartTargetRange = new Setting<Float>("Enemy Range", Float.valueOf(5.0f), Float.valueOf(1.0f), Float.valueOf(10.0f), v -> this.smart.getValue(), "Enemy range");
    private final Setting<Float> smartBlockRange = new Setting<Float>("Block Range", Float.valueOf(2.0f), Float.valueOf(0.3f), Float.valueOf(5.0f), v -> this.smart.getValue(), "the distance the enemy has to be from the hole to be HoleFilled");
    private final Setting<Boolean> selfRange = new Setting<Boolean>("Safety", Boolean.valueOf(true), "a Boolean value for No Self Range");
    private final Setting<Float> noSelfRange = new Setting<Float>("Self-Range", Float.valueOf(2.0f), Float.valueOf(0.3f), Float.valueOf(5.0f), v -> this.selfRange.getValue(), "How close a hole can be to us before it is considered HoleFilling ourself");
    private final Setting<SwitchMode> switchMode = new Setting<SwitchMode>("SwitchMode", SwitchMode.Silent, "The Switch Mode");
    private final Setting<Float> wallRange = new Setting<Float>("Wall-Range", Float.valueOf(3.0f), Float.valueOf(1.0f), Float.valueOf(10.0f), "how far the player can place a block through a wall");
    private final Setting<Integer> delay = new Setting<Integer>("Delay", Integer.valueOf(50), Integer.valueOf(0), Integer.valueOf(1000), "the place delay");
    private final Setting<Integer> blocksPerTick = new Setting<Integer>("BPT", Integer.valueOf(3), Integer.valueOf(1), Integer.valueOf(10), "how many blocks can place per tick");
    private final Setting<Boolean> disableAfter = new Setting<Boolean>("Disable", Boolean.valueOf(false), "Auto Disable");
    private final Setting<Boolean> onlyWebs = new Setting<Boolean>("Only Webs", Boolean.valueOf(false), "only uses webs to HoleFill");
    private final Setting<Boolean> onGround = new Setting<Boolean>("On Ground", Boolean.valueOf(true), "will only place if the player is on the ground");
    private final Setting<Boolean> self = new Setting<Boolean>("Self Hole Check", Boolean.valueOf(false), "only HoleFills if the player is in a hole");
    private final Setting<Boolean> rotate = new Setting<Boolean>("Rotate", Boolean.valueOf(true), "Rotate");
    private final Setting<RotationType> type = new Setting<RotationType>("Rotation Type", RotationType.Packet, v -> this.rotate.getValue());
    private final Setting<Boolean> doubles = new Setting<Boolean>("2x1", Boolean.valueOf(false), "HoleFills 2x1 holes");
    private final Setting<Boolean> render = new Setting<Boolean>("Render", Boolean.valueOf(true), "Renders 3D for the placements of the hole fill");
    private final Setting<Float> lineWidth = new Setting<Float>("LineWidth", Float.valueOf(1.3f), Float.valueOf(0.1f), Float.valueOf(4.0f), v -> this.render.getValue(), "LineWidth of the box for 3D render");
    private final Setting<Boolean> inventoryCheck = new Setting<Boolean>("Inventory Check", Boolean.valueOf(false), "disables the module if the player does not have obsidian or ender chests");
    private final Timer timer = new Timer();
    List<HoleUtil.Hole> holes = new ArrayList<HoleUtil.Hole>();
    EntityPlayer target = null;

    public HoleFill() {
        super("HoleFill", "", Module.Category.COMBAT, true, false, false);
        this.register(this.xDist);
        this.register(this.yDist);
        this.register(this.switchMode);
        this.register(this.wallRange);
        this.register(this.delay);
        this.register(this.blocksPerTick);
        this.register(this.disableAfter);
        this.register(this.onGround);
        this.register(this.self);
        this.register(this.rotate);
        this.register(this.type);
        this.register(this.doubles);
        this.register(this.smart);
        this.register(this.smartTargetRange);
        this.register(this.smartBlockRange);
        this.register(this.inventoryCheck);
        this.register(this.render);
        this.register(this.lineWidth);
        this.register(this.onlyWebs);
        this.register(this.selfRange);
        this.register(this.noSelfRange);
    }

    @Override
    @SubscribeEvent
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue()) {
            return;
        }
        RenderMethods.startRender();
        for (HoleUtil.Hole hole : this.holes) {
            AxisAlignedBB holeBB = hole.doubleHole ? new AxisAlignedBB((double)hole.pos1.getX(), (double)hole.pos1.getY(), (double)hole.pos1.getZ(), (double)(hole.pos2.getX() + 1), (double)(hole.pos2.getY() + 1), (double)(hole.pos2.getZ() + 1)) : new AxisAlignedBB(hole.pos1);
            RenderMethods.drawOutline(Interpolation.interpolateAxis(holeBB), this.lineWidth.getValue().floatValue(), Global.getGlobalColor());
        }
        RenderMethods.endRender();
    }

    @Override
    public void onEnable() {
        this.timer.reset();
    }

    @Override
    public void onUpdate() {
        BlockPos testPos;
        if (this.inventoryCheck.getValue().booleanValue()) {
            InventoryUtil.check(this);
        }
        if (HoleFill.fullNullCheck() || HoleFill.mc.player.noClip || EntityUtil.isSuffocating((EntityPlayer)HoleFill.mc.player)) {
            return;
        }
        if (this.onGround.getValue().booleanValue() && !HoleFill.mc.player.onGround) {
            return;
        }
        if (this.self.getValue().booleanValue() && !HoleUtil.isHole(HoleFill.mc.player.getPosition()) && !HoleFillUtil.isBurrow((EntityPlayer)HoleFill.mc.player)) {
            return;
        }
        this.target = EntityUtil.getTarget(this.smartTargetRange.getValue().doubleValue());
        if (this.target != null && (HoleUtil.isHole(testPos = new BlockPos(this.target.posX + 0.5, this.target.posY + 0.5, this.target.posZ + 0.5)) || HoleFillUtil.isBurrow(this.target))) {
            return;
        }
        int blocksPlaced = 0;
        if (this.timer.passedMs(this.delay.getValue().intValue())) {
            int blockSlot;
            this.loadHoles();
            if (this.holes == null || this.holes.isEmpty()) {
                if (this.disableAfter.getValue().booleanValue()) {
                    Command.sendSilentMessage(ChatFormatting.BOLD + "All holes filled, disabling HoleFiller...");
                    this.disable();
                }
                return;
            }
            int oldSlot = HoleFill.mc.player.inventory.currentItem;
            if (!this.hasBlockForHoleFilling()) {
                return;
            }
            if (this.onlyWebs.getValue().booleanValue()) {
                blockSlot = InventoryUtil.findHotbarBlock(BlockWeb.class);
            } else {
                int obsidianSlot = InventoryUtil.findHotbarBlock(BlockObsidian.class);
                int chestSlot = InventoryUtil.findHotbarBlock(BlockEnderChest.class);
                blockSlot = obsidianSlot == -1 ? chestSlot : obsidianSlot;
            }
            boolean switched = false;
            for (HoleUtil.Hole hole : this.holes) {
                if (!switched) {
                    Switch.doSwitch(blockSlot, this.switchMode.getValue());
                    switched = true;
                }
                if (hole.doubleHole) {
                    HoleFillUtil.placeBlock(hole.pos1, this.rotate.getValue(), this.type.getValue());
                    HoleFillUtil.placeBlock(hole.pos2, this.rotate.getValue(), this.type.getValue());
                } else {
                    HoleFillUtil.placeBlock(hole.pos1, this.rotate.getValue(), this.type.getValue());
                }
                if (++blocksPlaced < this.blocksPerTick.getValue()) continue;
                break;
            }
            if (this.switchMode.getValue() == SwitchMode.Slot) {
                Switch.switchBackAlt(blockSlot);
            } else {
                Switch.doSwitch(oldSlot, this.switchMode.getValue());
            }
            this.timer.reset();
        }
    }

    private boolean hasBlockForHoleFilling() {
        int blockSlot;
        if (this.onlyWebs.getValue().booleanValue()) {
            blockSlot = InventoryUtil.findHotbarBlock(BlockWeb.class);
        } else {
            int obsidianSlot = InventoryUtil.findHotbarBlock(BlockObsidian.class);
            int chestSlot = InventoryUtil.findHotbarBlock(BlockEnderChest.class);
            blockSlot = obsidianSlot == -1 ? chestSlot : obsidianSlot;
        }
        return blockSlot != -1;
    }

    public void loadHoles() {
        this.holes = HoleUtil.getHoles(this.xDist.getValue().doubleValue(), HoleFill.mc.player.getPosition(), this.doubles.getValue()).stream().filter(hole -> {
            boolean isAllowedHole = true;
            AxisAlignedBB bb = hole.doubleHole ? new AxisAlignedBB((double)hole.pos1.getX(), (double)hole.pos1.getY(), (double)hole.pos1.getZ(), (double)(hole.pos2.getX() + 1), (double)(hole.pos2.getY() + 1), (double)(hole.pos2.getZ() + 1)) : new AxisAlignedBB(hole.pos1);
            for (Entity e : HoleFill.mc.world.getEntitiesWithinAABB(Entity.class, bb)) {
                if (e instanceof EntityItem) continue;
                isAllowedHole = false;
                break;
            }
            return isAllowedHole;
        }).filter(hole -> {
            boolean isAllowedSmart = false;
            if (this.smart.getValue().booleanValue()) {
                if (this.target != null && this.target.getDistance((double)hole.pos1.getX() + 0.5, (double)(hole.pos1.getY() + 1), (double)hole.pos1.getZ() + 0.5) < this.smartBlockRange.getValue().doubleValue()) {
                    isAllowedSmart = true;
                }
            } else {
                isAllowedSmart = true;
            }
            return isAllowedSmart;
        }).filter(hole -> {
            double distanceToHole;
            boolean isVerticalAllowed;
            BlockPos pos = hole.pos1.add(0, 1, 0);
            boolean bl = isVerticalAllowed = (double)hole.pos1.getY() - HoleFill.mc.player.posY <= (double)this.yDist.getValue().floatValue();
            if (this.selfRange.getValue().booleanValue() && (distanceToHole = HoleFill.mc.player.getDistance((double)hole.pos1.getX(), (double)hole.pos1.getY(), (double)hole.pos1.getZ())) < (double)this.noSelfRange.getValue().floatValue()) {
                return false;
            }
            boolean raytrace = HoleFill.mc.world.rayTraceBlocks(RotationUtil.getEyesPos(), new Vec3d((Vec3i)pos)) != null;
            return !raytrace || HoleFill.mc.player.getDistance((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()) <= this.wallRange.getValue().doubleValue() && isVerticalAllowed;
        }).collect(Collectors.toList());
    }

    @Override
    public String getDisplayInfo() {
        if (HoleFill.mc.player == null || HoleFill.mc.world == null) {
            return "";
        }
        if (this.target != null) {
            if (this.holes == null) {
                return ChatFormatting.RED + this.target.getDisplayName().getFormattedText().toLowerCase() + ChatFormatting.RESET;
            }
            return this.target.getDisplayName().getFormattedText().toLowerCase();
        }
        return ChatFormatting.RED + "None" + ChatFormatting.RESET;
    }

    public static enum RotationType {
        Packet,
        Normal;

    }

    public static enum SwitchMode {
        Silent,
        SilentPacket,
        Slot;

    }
}
