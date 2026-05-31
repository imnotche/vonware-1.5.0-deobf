package fat.vonware.features.modules.combat;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.MathUtil;
import fat.vonware.util.MovementUtil;
import fat.vonware.util.RotationUtil;
import fat.vonware.util.holeesp.HoleUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class AutoCity
extends Module {
    public Setting<Boolean> smart = new Setting<Boolean>("Smart", false);
    public Setting<Boolean> rotate = new Setting<Boolean>("Rotate", false);
    public Setting<Boolean> burrow = new Setting<Boolean>("Burrow", true);
    public Setting<Boolean> NoSwing = new Setting<Boolean>("No Swing", false);
    public Setting<Boolean> move = new Setting<Boolean>("MovementCheck", false);
    public Setting<Boolean> holeCheck = new Setting<Boolean>("Hole Check", true);
    public Setting<Boolean> pickCheck = new Setting<Boolean>("PickCheck", false);
    public Setting<Float> targetRange = new Setting<Float>("Target Range", Float.valueOf(10.0f), Float.valueOf(2.0f), Float.valueOf(15.0f));
    public Setting<Float> resetRange = new Setting<Float>("Reset Range", Float.valueOf(4.0f), Float.valueOf(1.0f), Float.valueOf(6.0f));
    public Setting<Boolean> terrain = new Setting<Boolean>("Terrain", Boolean.valueOf(false), v -> this.burrow.getValue());
    protected final Setting<RotationType> type = new Setting<RotationType>("Rotation Mode", RotationType.Packet, v -> this.rotate.getValue());
    public Setting<Boolean> strict = new Setting<Boolean>("Strict", false);
    BlockPos mining;
    long startTime;
    EntityPlayer target;
    int old;
    boolean swapBack;

    public AutoCity() {
        super("AutoCity", "Automatically mines blocks to trap enemies.", Module.Category.COMBAT, true, false, false);
        this.register(this.terrain);
        this.register(this.smart);
        this.register(this.rotate);
        this.register(this.burrow);
        this.register(this.NoSwing);
        this.register(this.move);
        this.register(this.holeCheck);
        this.register(this.pickCheck);
        this.register(this.targetRange);
        this.register(this.resetRange);
        this.register(this.type);
        this.register(this.strict);
    }

    @Override
    public void onEnable() {
        this.startTime = 0L;
        this.old = 1;
        this.swapBack = false;
    }

    @Override
    public String getDisplayInfo() {
        if (AutoCity.mc.player == null) {
            return "";
        }
        if (this.target != null) {
            return this.target.getDisplayNameString().toLowerCase();
        }
        return ChatFormatting.WHITE + "None" + ChatFormatting.RESET;
    }

    @Override
    public void onUpdate() {
        int i;
        if (AutoCity.mc.player == null || AutoCity.mc.world == null) {
            return;
        }
        if (this.strict.getValue().booleanValue() && !AutoCity.mc.player.onGround) {
            return;
        }
        if (this.pickCheck.getValue().booleanValue() && (i = InventoryUtil.findHotbar(ItemPickaxe.class)) == -1) {
            Command.sendSilentMessage(ChatFormatting.BOLD + "No pickaxe found! Disabling AutoCity...");
            this.disable();
        }
        if (this.move.getValue().booleanValue() && MovementUtil.anyMovementKeys()) {
            return;
        }
        this.target = EntityUtil.getTarget(this.targetRange.getValue().doubleValue());
        if (this.target == null) {
            return;
        }
        if (Vonware.friendManager.isFriend(this.target)) {
            return;
        }
        if (this.mining != null) {
            if (AutoCity.mc.world.getBlockState(this.mining).getBlock() instanceof BlockAir) {
                this.mining = null;
                return;
            }
            if (this.holeCheck.getValue().booleanValue() && !HoleUtil.isHole(EntityUtil.getOtherPlayerPos(this.target)) && !EntityUtil.isBurrow(this.target)) {
                this.mining = null;
                return;
            }
            if (AutoCity.mc.player.getDistanceSq(this.mining) > MathUtil.square(this.resetRange.getValue().intValue())) {
                this.mining = null;
            }
        }
        if (this.mining == null && this.getBurrowBlock(this.target) != null && this.burrow.getValue().booleanValue()) {
            this.mine(this.getBurrowBlock(this.target));
        } else if (this.mining == null && HoleUtil.isHole(EntityUtil.getOtherPlayerPos(this.target)) && AutoCity.getCityBlockSurround(this.target) != null) {
            this.mine(AutoCity.getCityBlockSurround(this.target));
        }
    }

    private void mine(BlockPos blockPos) {
        if (AutoCity.mc.player.getDistanceSq(blockPos) > MathUtil.square(this.resetRange.getValue().floatValue())) {
            return;
        }
        if (this.rotate.getValue().booleanValue()) {
            float[] rotations = RotationUtil.getRotations(blockPos);
            RotationUtil.doRotation(this.type.getValue(), rotations);
        }
        this.checkAndBreakBlock(blockPos, this.smart.getValue());
        this.mining = blockPos;
        this.startTime = System.currentTimeMillis();
    }

    public void checkAndBreakBlock(BlockPos blockPos, boolean smart) {
        if (smart) {
            boolean shouldBreak = false;
            for (EnumFacing direction : EnumFacing.values()) {
                if (direction == EnumFacing.UP || direction == EnumFacing.DOWN) continue;
                BlockPos adjacentPos = blockPos.offset(direction);
                BlockPos belowAirPos = adjacentPos.down();
                if (AutoCity.mc.world.getBlockState(adjacentPos).getBlock() != Blocks.AIR || AutoCity.mc.world.getBlockState(belowAirPos).getBlock() != Blocks.OBSIDIAN && AutoCity.mc.world.getBlockState(belowAirPos).getBlock() != Blocks.BEDROCK) continue;
                shouldBreak = true;
                break;
            }
            if (shouldBreak) {
                AutoCity.mc.playerController.onPlayerDamageBlock(blockPos, EnumFacing.UP);
                if (!this.NoSwing.getValue().booleanValue()) {
                    AutoCity.mc.player.swingArm(EnumHand.MAIN_HAND);
                }
            }
        } else {
            AutoCity.mc.playerController.onPlayerDamageBlock(blockPos, EnumFacing.UP);
            if (!this.NoSwing.getValue().booleanValue()) {
                AutoCity.mc.player.swingArm(EnumHand.MAIN_HAND);
            }
        }
    }

    @Override
    public void onDisable() {
        this.mining = null;
        this.swapBack = false;
    }

    public static List<BlockPos> getSurroundBlocks(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        ArrayList<BlockPos> positions = new ArrayList<BlockPos>();
        for (EnumFacing direction : EnumFacing.values()) {
            BlockPos pos;
            if (direction == EnumFacing.UP || direction == EnumFacing.DOWN || AutoCity.mc.world.getBlockState(pos = EntityUtil.getOtherPlayerPos(player).offset(direction)).getBlock() != Blocks.OBSIDIAN || !AutoCity.canCityBlock(pos, direction)) continue;
            positions.add(pos);
        }
        return positions;
    }

    public BlockPos getBurrowBlock(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        BlockPos blockPos = new BlockPos(player.posX, player.posY, player.posZ);
        Block block = AutoCity.mc.world.getBlockState(blockPos).getBlock();
        if (block.equals(Blocks.OBSIDIAN) || block.equals(Blocks.ENDER_CHEST)) {
            return blockPos;
        }
        if (this.terrain.getValue().booleanValue() && (block.equals(Blocks.STONE) || block.equals(Blocks.COBBLESTONE) || block.equals(Blocks.DIRT) || block.equals(Blocks.GRAVEL) || block.equals(Blocks.SANDSTONE) || block.equals(Blocks.COAL_ORE) || block.equals(Blocks.IRON_ORE) || block.equals(Blocks.GOLD_ORE) || block.equals(Blocks.REDSTONE_ORE) || block.equals(Blocks.LAPIS_ORE) || block.equals(Blocks.DIAMOND_ORE) || block.equals(Blocks.EMERALD_ORE) || block.equals(Blocks.NETHERRACK) || block.equals(Blocks.STONE.getStateFromMeta(1).getBlock()) || block.equals(Blocks.STONE.getStateFromMeta(3).getBlock()) || block.equals(Blocks.STONE.getStateFromMeta(5).getBlock()))) {
            return blockPos;
        }
        return null;
    }

    public static BlockPos getCityBlockSurround(EntityPlayer player) {
        List<BlockPos> posList = AutoCity.getSurroundBlocks(player);
        posList.sort(Comparator.comparingDouble(MathUtil::distanceTo));
        return posList.isEmpty() ? null : posList.get(0);
    }

    public static boolean canCityBlock(BlockPos blockPos, EnumFacing direction) {
        return AutoCity.mc.world.getBlockState(blockPos.up()).getBlock() == Blocks.AIR || AutoCity.mc.world.getBlockState(blockPos.offset(direction)).getBlock() == Blocks.AIR && AutoCity.mc.world.getBlockState(blockPos.offset(direction).up()).getBlock() == Blocks.AIR && (AutoCity.mc.world.getBlockState(blockPos.offset(direction).down()).getBlock() == Blocks.OBSIDIAN || AutoCity.mc.world.getBlockState(blockPos.offset(direction).down()).getBlock() == Blocks.BEDROCK);
    }

    public static enum RotationType {
        Packet,
        Normal;

    }
}
