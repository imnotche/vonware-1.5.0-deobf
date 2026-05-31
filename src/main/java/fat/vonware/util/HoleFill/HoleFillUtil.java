package fat.vonware.util.HoleFill;

import fat.vonware.Vonware;
import fat.vonware.features.Feature;
import fat.vonware.features.modules.combat.HoleFill;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.Util;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCake;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class HoleFillUtil
implements Util {
    private static final List<BlockPos> tickCache = new ArrayList<BlockPos>();

    public static boolean placeBlock(BlockPos pos, boolean rotate, HoleFill.RotationType type) {
        if (Feature.fullNullCheck() || HoleFillUtil.mc.world == null || HoleFillUtil.mc.player == null) {
            return false;
        }
        Block block = HoleFillUtil.mc.world.getBlockState(pos).getBlock();
        if (!(block instanceof BlockAir) && !(block instanceof BlockLiquid)) {
            return false;
        }
        EnumFacing side = HoleFillUtil.getPlaceableSide(pos);
        if (side == null) {
            return false;
        }
        BlockPos neighbour = pos.offset(side);
        EnumFacing opposite = side.getOpposite();
        Vec3d hitVec = new Vec3d((Vec3i)neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
        if (!HoleFillUtil.mc.player.isSneaking() && HoleFillUtil.shouldShiftClick(neighbour)) {
            Objects.requireNonNull(mc.getConnection()).sendPacket((Packet)new CPacketEntityAction((Entity)HoleFillUtil.mc.player, CPacketEntityAction.Action.START_SNEAKING));
        }
        if (rotate) {
            float[] rotation = HoleFillUtil.getRotations(hitVec);
            HoleFillUtil.doRotation(type, rotation);
        }
        EnumActionResult action = HoleFillUtil.mc.playerController.processRightClickBlock(HoleFillUtil.mc.player, HoleFillUtil.mc.world, neighbour, opposite, hitVec, EnumHand.MAIN_HAND);
        if (HoleFillUtil.mc.player.isSneaking() && HoleFillUtil.shouldShiftClick(neighbour)) {
            Objects.requireNonNull(mc.getConnection()).sendPacket((Packet)new CPacketEntityAction((Entity)HoleFillUtil.mc.player, CPacketEntityAction.Action.STOP_SNEAKING));
        }
        if (action == EnumActionResult.SUCCESS) {
            HoleFillUtil.mc.player.swingArm(EnumHand.MAIN_HAND);
            tickCache.add(pos);
        }
        return action == EnumActionResult.SUCCESS;
    }

    public static boolean isBurrow(EntityPlayer target) {
        if (HoleFillUtil.mc.world == null || HoleFillUtil.mc.player == null || target == null) {
            return false;
        }
        BlockPos blockPos = new BlockPos(target.posX, target.posY, target.posZ);
        return HoleFillUtil.mc.world.getBlockState(blockPos).getBlock().equals(Blocks.OBSIDIAN) || HoleFillUtil.mc.world.getBlockState(blockPos).getBlock().equals(Blocks.ENDER_CHEST);
    }

    public static void doRotation(HoleFill.RotationType rotation, float[] angles) {
        if (Feature.fullNullCheck() || HoleFillUtil.mc.player == null) {
            return;
        }
        switch (rotation) {
            case Packet: {
                HoleFillUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(angles[0], angles[1], HoleFillUtil.mc.player.onGround));
                break;
            }
            case Normal: {
                Vonware.rotationManager.setRotations(angles[0], angles[1]);
            }
        }
    }

    @SubscribeEvent
    public void onUpdate(TickEvent.ClientTickEvent event) {
        tickCache.clear();
    }

    public static float[] getRotations(Vec3d vec3d) {
        return HoleFillUtil.getRotations(vec3d.x, vec3d.y, vec3d.z);
    }

    public static float[] getRotations(double x, double y, double z) {
        if (Feature.fullNullCheck() || HoleFillUtil.mc.player == null) {
            return new float[]{0.0f, 0.0f};
        }
        double xDiff = x - HoleFillUtil.mc.player.posX;
        double yDiff = y - EntityUtil.getEyeHeight((Entity)HoleFillUtil.mc.player);
        double zDiff = z - HoleFillUtil.mc.player.posZ;
        double dist = MathHelper.sqrt((double)(xDiff * xDiff + zDiff * zDiff));
        float yaw = (float)(Math.atan2(zDiff, xDiff) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(yDiff, dist) * 180.0 / Math.PI));
        float diff = yaw - HoleFillUtil.mc.player.rotationYaw;
        if (diff < -180.0f || diff > 180.0f) {
            float round = Math.round(Math.abs(diff / 360.0f));
            diff = diff < 0.0f ? diff + 360.0f * round : diff - 360.0f * round;
        }
        return new float[]{HoleFillUtil.mc.player.rotationYaw + diff, pitch};
    }

    public static EnumFacing getPlaceableSide(BlockPos pos) {
        if (Feature.fullNullCheck() || HoleFillUtil.mc.world == null) {
            return null;
        }
        for (EnumFacing side : EnumFacing.values()) {
            BlockPos neighbour = pos.offset(side);
            IBlockState blockState = HoleFillUtil.mc.world.getBlockState(neighbour);
            if (!blockState.getBlock().canCollideCheck(blockState, false) || tickCache.contains(neighbour) || blockState.getMaterial().isReplaceable()) continue;
            return side;
        }
        return null;
    }

    public static boolean shouldShiftClick(BlockPos pos) {
        if (Feature.fullNullCheck() || HoleFillUtil.mc.world == null) {
            return false;
        }
        Block block = HoleFillUtil.mc.world.getBlockState(pos).getBlock();
        TileEntity tileEntity = HoleFillUtil.mc.world.getTileEntity(pos);
        return tileEntity != null || block instanceof BlockBed || block instanceof BlockContainer || block instanceof BlockDoor || block instanceof BlockTrapDoor || block instanceof BlockFenceGate || block instanceof BlockButton || block instanceof BlockAnvil || block instanceof BlockWorkbench || block instanceof BlockCake || block instanceof BlockRedstoneDiode;
    }
}
