package fat.vonware.features.modules.combat;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.PlayerUtil;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemBlock;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class AutoShulker
extends Module {
    protected final Setting<PlaceBlockMode> HowplaceBlock = new Setting<PlaceBlockMode>("Place Block", PlaceBlockMode.Looking);
    public Setting<Double> range = new Setting<Double>("Range", 5.0, 0.0, 10.0);
    public Setting<Double> yRange = new Setting<Double>("Y Range", 5.0, 0.0, 10.0);
    public Setting<Integer> tickDelay = new Setting<Integer>("Tick Delay", 5, 0, 10);
    public Setting<Boolean> inventory = new Setting<Boolean>("Inventory", true);
    public Setting<Integer> Slot = new Setting<Integer>("Slot", 1, 1, 9);
    public Setting<Boolean> packetPlace = new Setting<Boolean>("Packet Place", true);
    public Setting<Boolean> placeswing = new Setting<Boolean>("Place Swing", true);
    public Setting<Boolean> packetswing = new Setting<Boolean>("Packet Swing", true);
    public Setting<Boolean> packetSwitch = new Setting<Boolean>("Packet Switch", true);
    public Setting<Boolean> check = new Setting<Boolean>("Switch Check", true);
    private int delayTimeTicks;
    private BlockPos blockAim;
    private boolean looking;
    private boolean noSpace;
    private boolean materialsNeeded;
    private Vec3d lastHitVec;
    private int slot;
    private boolean swapped;

    public AutoShulker() {
        super("AutoShulker", "", Module.Category.COMBAT, true, false, false);
        this.register(this.HowplaceBlock);
        this.register(this.range);
        this.register(this.yRange);
        this.register(this.tickDelay);
        this.register(this.inventory);
        this.register(this.Slot);
        this.register(this.packetPlace);
        this.register(this.placeswing);
        this.register(this.packetswing);
        this.register(this.packetSwitch);
        this.register(this.check);
    }

    @Override
    public void onEnable() {
        this.initValues();
    }

    private void switchTo(int slot) {
        if (!(slot <= -1 || slot >= 9 || this.check.getValue().booleanValue() && AutoShulker.mc.player.inventory.currentItem == slot)) {
            if (this.packetSwitch.getValue().booleanValue()) {
                AutoShulker.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            } else {
                AutoShulker.mc.player.inventory.currentItem = slot;
            }
            AutoShulker.mc.playerController.updateController();
        }
    }

    private int getShulkerSlot() {
        for (int i = 0; i < AutoShulker.mc.player.inventory.mainInventory.size(); ++i) {
            if (!(AutoShulker.mc.player.inventory.getStackInSlot(i).getItem() instanceof ItemBlock) || !(((ItemBlock)AutoShulker.mc.player.inventory.getStackInSlot(i).getItem()).getBlock() instanceof BlockShulkerBox)) continue;
            return i;
        }
        return -1;
    }

    private void initValues() {
        int shulkerSlot;
        this.slot = shulkerSlot = this.getShulkerSlot();
        if (shulkerSlot == -1) {
            this.materialsNeeded = false;
            return;
        }
        this.materialsNeeded = true;
        if (this.HowplaceBlock.getValue() == PlaceBlockMode.Looking) {
            this.blockAim = AutoShulker.mc.objectMouseOver.getBlockPos();
            this.blockAim = this.blockAim.up();
            if (BlockUtil.getPlaceableSide(this.blockAim) == null) {
                this.looking = false;
                return;
            }
        } else if (this.HowplaceBlock.getValue() == PlaceBlockMode.Near) {
            for (Object sur : (Object)new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
                for (int h : new int[]{1, 0}) {
                    if (!(BlockUtil.getBlock(AutoShulker.mc.player.posX + (double)sur[0], AutoShulker.mc.player.posY + (double)h, AutoShulker.mc.player.posZ + (double)sur[1]) instanceof BlockAir) || BlockUtil.getPlaceableSide(new BlockPos(AutoShulker.mc.player.posX + (double)sur[0], AutoShulker.mc.player.posY + (double)h, AutoShulker.mc.player.posZ + (double)sur[1])) == null || !(BlockUtil.getBlock(AutoShulker.mc.player.posX + (double)sur[0], AutoShulker.mc.player.posY + (double)h + 1.0, AutoShulker.mc.player.posZ + (double)sur[1]) instanceof BlockAir) || this.intersectsWithEntity(new BlockPos(AutoShulker.mc.player.posX + (double)sur[0], AutoShulker.mc.player.posY + (double)h, AutoShulker.mc.player.posZ + (double)sur[1]))) continue;
                    this.blockAim = new BlockPos(AutoShulker.mc.player.posX + (double)sur[0], AutoShulker.mc.player.posY + (double)h, AutoShulker.mc.player.posZ + (double)sur[1]);
                    break;
                }
                if (this.blockAim == null) {
                    continue;
                }
                break;
            }
        } else {
            for (BlockPos pos : EntityUtil.getSphere(PlayerUtil.getEyesPos(), this.range.getValue(), this.yRange.getValue(), false, true, 0)) {
                if (!AutoShulker.mc.world.isAirBlock(pos) || !AutoShulker.mc.world.isAirBlock(pos.up()) || AutoShulker.mc.world.isAirBlock(pos.down()) || this.intersectsWithEntity(pos)) continue;
                this.blockAim = pos;
                break;
            }
        }
        if (this.blockAim == null) {
            this.noSpace = false;
            return;
        }
        EnumFacing side = EnumFacing.getDirectionFromEntityLiving((BlockPos)this.blockAim, (EntityLivingBase)AutoShulker.mc.player);
        BlockPos neighbour = this.blockAim.offset(side);
        EnumFacing opposite = side.getOpposite();
        this.lastHitVec = new Vec3d((Vec3i)neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
    }

    private boolean intersectsWithEntity(BlockPos pos) {
        for (Entity entity : AutoShulker.mc.world.loadedEntityList) {
            if (entity instanceof EntityItem || !new AxisAlignedBB(pos).intersects(entity.getEntityBoundingBox())) continue;
            return true;
        }
        return false;
    }

    @Override
    public void onUpdate() {
        if (AutoShulker.mc.player == null) {
            this.disable();
            return;
        }
        if (this.delayTimeTicks < this.tickDelay.getValue()) {
            ++this.delayTimeTicks;
            return;
        }
        this.delayTimeTicks = 0;
        if (this.blockAim == null || !this.materialsNeeded || this.looking || this.noSpace) {
            this.disable();
            return;
        }
        if (this.slot > 8 && !this.swapped) {
            if (!this.inventory.getValue().booleanValue()) {
                this.disable();
                return;
            }
            AutoShulker.mc.playerController.windowClick(0, this.slot, 0, ClickType.SWAP, (EntityPlayer)AutoShulker.mc.player);
            AutoShulker.mc.playerController.windowClick(0, this.Slot.getValue() + 35, 0, ClickType.SWAP, (EntityPlayer)AutoShulker.mc.player);
            AutoShulker.mc.playerController.windowClick(0, this.slot, 0, ClickType.SWAP, (EntityPlayer)AutoShulker.mc.player);
            AutoShulker.mc.playerController.updateController();
            this.swapped = true;
            if (this.tickDelay.getValue() != 0) {
                return;
            }
        }
        if (BlockUtil.getBlock(this.blockAim) instanceof BlockAir) {
            int oldslot = AutoShulker.mc.player.inventory.currentItem;
            this.switchTo(this.slot);
            BlockPos neighbour = this.blockAim.offset(EnumFacing.DOWN);
            EnumFacing opposite = EnumFacing.DOWN.getOpposite();
            Vec3d hitVec = new Vec3d((Vec3i)neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
            boolean sneak = false;
            if (BlockUtil.blackList.contains(AutoShulker.mc.world.getBlockState(neighbour).getBlock()) && !AutoShulker.mc.player.isSneaking()) {
                AutoShulker.mc.player.connection.sendPacket((Packet)new CPacketEntityAction((Entity)AutoShulker.mc.player, CPacketEntityAction.Action.START_SNEAKING));
                sneak = true;
            }
            BlockUtil.rightClickBlock(neighbour, hitVec, EnumHand.MAIN_HAND, opposite, this.packetPlace.getValue());
            if (sneak) {
                AutoShulker.mc.player.connection.sendPacket((Packet)new CPacketEntityAction((Entity)AutoShulker.mc.player, CPacketEntityAction.Action.STOP_SNEAKING));
            }
            if (this.placeswing.getValue().booleanValue()) {
                this.swing();
            }
            this.switchTo(oldslot);
            if (this.tickDelay.getValue() == 0) {
                this.openBlock();
            }
        } else {
            this.openBlock();
        }
    }

    private void swing() {
        if (this.packetswing.getValue().booleanValue()) {
            AutoShulker.mc.player.connection.sendPacket((Packet)new CPacketAnimation(EnumHand.MAIN_HAND));
        } else {
            AutoShulker.mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    private void openBlock() {
        EnumFacing side = EnumFacing.getDirectionFromEntityLiving((BlockPos)this.blockAim, (EntityLivingBase)AutoShulker.mc.player);
        BlockPos neighbour = this.blockAim.offset(side);
        EnumFacing opposite = side.getOpposite();
        Vec3d hitVec = new Vec3d((Vec3i)neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
        AutoShulker.mc.playerController.processRightClickBlock(AutoShulker.mc.player, AutoShulker.mc.world, this.blockAim, opposite, hitVec, EnumHand.MAIN_HAND);
        this.disable();
    }

    public static enum PlaceBlockMode {
        Near,
        Looking,
        Auto;

    }
}
