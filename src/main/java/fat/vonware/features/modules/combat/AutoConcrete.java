package fat.vonware.features.modules.combat;

import fat.vonware.Vonware;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockPlaceModules.BlockPlaceUtil;
import fat.vonware.util.PlayerUtil;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockConcretePowder;
import net.minecraft.block.BlockObsidian;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public class AutoConcrete
extends Module {
    private final Setting<Double> range = new Setting<Double>("Range", 5.5, 0.0, 10.0);
    private final Setting<Boolean> packet = new Setting<Boolean>("Packet Place", true);
    private final Setting<Boolean> swing = new Setting<Boolean>("Swing", true);
    private final Setting<Boolean> rotate = new Setting<Boolean>("Rotate", false);
    private final Setting<Boolean> packetSwitch = new Setting<Boolean>("Packet Switch", true);
    private final Setting<Boolean> air = new Setting<Boolean>("Air Check", true);
    private final Setting<Boolean> disable = new Setting<Boolean>("Disable", true);
    private final Setting<Integer> delay = new Setting<Integer>("Delay", Integer.valueOf(5), Integer.valueOf(0), Integer.valueOf(100), v -> this.disable.getValue() == false);
    private final Setting<Double> maxTargetSpeed = new Setting<Double>("Max Target Speed", 10.0, 0.0, 50.0);
    private int waited = 0;
    private final BlockPos[] sides = new BlockPos[]{new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, -1), new BlockPos(0, 0, 1)};

    public AutoConcrete() {
        super("AutoConcrete", "Automatically places concrete blocks.", Module.Category.COMBAT, true, false, false);
        this.register(this.range);
        this.register(this.packet);
        this.register(this.swing);
        this.register(this.rotate);
        this.register(this.packetSwitch);
        this.register(this.air);
        this.register(this.disable);
        this.register(this.delay);
        this.register(this.maxTargetSpeed);
    }

    private void switchTo(int slot, Runnable runnable) {
        int oldslot = AutoConcrete.mc.player.inventory.currentItem;
        if (slot < 0 || slot == oldslot) {
            runnable.run();
            return;
        }
        if (slot < 9) {
            boolean packetSwitch = this.packetSwitch.getValue();
            if (packetSwitch) {
                AutoConcrete.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            } else {
                AutoConcrete.mc.player.inventory.currentItem = slot;
            }
            runnable.run();
            if (packetSwitch) {
                AutoConcrete.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(oldslot));
            } else {
                AutoConcrete.mc.player.inventory.currentItem = oldslot;
            }
        }
    }

    @Override
    public void onEnable() {
        this.waited = 100;
    }

    @Override
    public void onUpdate() {
        if (AutoConcrete.mc.world == null || AutoConcrete.mc.player == null || AutoConcrete.mc.player.isDead) {
            if (this.disable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        if (this.waited++ < this.delay.getValue()) {
            return;
        }
        this.waited = 0;
        int slot = BlockPlaceUtil.findHotbarBlock(BlockAnvil.class);
        if (slot == -1 && (slot = BlockPlaceUtil.findHotbarBlock(BlockConcretePowder.class)) == -1) {
            return;
        }
        EntityPlayer player = PlayerUtil.getNearestPlayer(this.range.getValue());
        if (Vonware.speedManager.getPlayerSpeed(player) > this.maxTargetSpeed.getValue()) {
            return;
        }
        if (player == null) {
            if (this.disable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        BlockPos pos = new BlockPos(player.posX, player.posY, player.posZ);
        if (!BlockPlaceUtil.airBlocks.contains(AutoConcrete.mc.world.getBlockState(pos).getBlock()) && this.air.getValue().booleanValue()) {
            if (this.disable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        BlockPos placePos = pos.up(2);
        if (this.intersectsWithEntity(placePos)) {
            return;
        }
        if (BlockPlaceUtil.getFirstFacing(placePos) == null) {
            int obby = BlockPlaceUtil.findHotbarBlock(BlockObsidian.class);
            if (obby == -1) {
                return;
            }
            boolean helped = false;
            for (BlockPos side : this.sides) {
                BlockPos helpingBlock = placePos.add((Vec3i)side);
                if (this.intersectsWithEntity(helpingBlock)) continue;
                if (BlockPlaceUtil.getFirstFacing(helpingBlock) != null) {
                    this.switchTo(obby, () -> BlockPlaceUtil.placeBlock(helpingBlock, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue()));
                    helped = true;
                    break;
                }
                if (this.intersectsWithEntity(helpingBlock.down())) continue;
                if (BlockPlaceUtil.getFirstFacing(helpingBlock.down()) != null) {
                    BlockPos blockPos = helpingBlock.down();
                    this.switchTo(obby, () -> {
                        BlockPlaceUtil.placeBlock(blockPos.down(), EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue());
                        BlockPlaceUtil.placeBlock(blockPos, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue());
                    });
                    helped = true;
                    break;
                }
                if (this.intersectsWithEntity(helpingBlock.down(2)) || BlockPlaceUtil.getFirstFacing(helpingBlock.down(2)) == null) continue;
                BlockPos blockPos2 = helpingBlock.down(2);
                this.switchTo(obby, () -> {
                    BlockPlaceUtil.placeBlock(blockPos2.down(2), EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue());
                    BlockPlaceUtil.placeBlock(blockPos2.down(), EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue());
                    BlockPlaceUtil.placeBlock(blockPos2, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue());
                });
                helped = true;
                break;
            }
            if (!helped) {
                return;
            }
        }
        this.switchTo(slot, () -> BlockPlaceUtil.placeBlock(placePos, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue()));
        if (this.disable.getValue().booleanValue()) {
            this.disable();
        }
    }

    private boolean intersectsWithEntity(BlockPos pos) {
        for (Entity entity : AutoConcrete.mc.world.loadedEntityList) {
            if (entity instanceof EntityItem || !new AxisAlignedBB(pos).intersects(entity.getEntityBoundingBox())) continue;
            return true;
        }
        return false;
    }
}
