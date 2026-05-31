package fat.vonware.util.BlockPlaceModules;

import fat.vonware.features.modules.combat.ObiPlacer;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.Util;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class BlockPlaceUtil
implements Util {
    public static final List airBlocks;
    public static final List blackList;
    public static final List shulkerList;

    public static void placeBlock(BlockPos pos, EnumHand hand, boolean rotate, boolean packet, boolean swing) {
        if (pos == null || !BlockPlaceUtil.isAir(pos)) {
            return;
        }
        EnumFacing side = BlockPlaceUtil.getFirstFacing(pos);
        if (side == null) {
            return;
        }
        BlockPos neighbour = pos.offset(side);
        EnumFacing opposite = side.getOpposite();
        Vec3d hitVec = new Vec3d((Vec3i)neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
        boolean sneak = false;
        if (!BlockPlaceUtil.mc.player.isSneaking() && blackList.contains(BlockPlaceUtil.getBlock(neighbour))) {
            BlockPlaceUtil.mc.player.connection.sendPacket((Packet)new CPacketEntityAction((Entity)BlockPlaceUtil.mc.player, CPacketEntityAction.Action.START_SNEAKING));
            BlockPlaceUtil.mc.player.setSneaking(true);
            sneak = true;
        }
        if (rotate) {
            BlockPlaceUtil.faceVector(hitVec, true);
        }
        BlockPlaceUtil.rightClickBlock(neighbour, hitVec, hand, opposite, packet, swing);
        if (sneak) {
            BlockPlaceUtil.mc.player.connection.sendPacket((Packet)new CPacketEntityAction((Entity)BlockPlaceUtil.mc.player, CPacketEntityAction.Action.STOP_SNEAKING));
        }
        BlockPlaceUtil.mc.rightClickDelayTimer = 4;
    }

    public static EnumFacing getRayTraceFacing(BlockPos pos, EnumFacing facing) {
        RayTraceResult result = BlockPlaceUtil.mc.world.rayTraceBlocks(new Vec3d(BlockPlaceUtil.mc.player.posX, BlockPlaceUtil.mc.player.posY + (double)BlockPlaceUtil.mc.player.getEyeHeight(), BlockPlaceUtil.mc.player.posZ), new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() - 0.5, (double)pos.getZ() + 0.5));
        if (result == null || result.sideHit == null) {
            return facing;
        }
        return result.sideHit;
    }

    public static void breakCrystal(Entity crystal, boolean swing) {
        BlockPlaceUtil.mc.playerController.attackEntity((EntityPlayer)BlockPlaceUtil.mc.player, crystal);
        if (swing) {
            BlockPlaceUtil.mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    public static void breakCrystalPacket(Entity crystal, boolean swing) {
        BlockPlaceUtil.mc.player.connection.sendPacket((Packet)new CPacketUseEntity(crystal));
        if (swing) {
            BlockPlaceUtil.mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    public static int findHotbarBlock(Class clazz) {
        for (int i = 0; i < 9; ++i) {
            Block block;
            ItemStack stack = BlockPlaceUtil.mc.player.inventory.getStackInSlot(i);
            if (stack == ItemStack.EMPTY) continue;
            if (clazz.isInstance(stack.getItem())) {
                return i;
            }
            if (!(stack.getItem() instanceof ItemBlock) || !clazz.isInstance(block = ((ItemBlock)stack.getItem()).getBlock())) continue;
            return i;
        }
        return -1;
    }

    public static void sendPlayerRot(float yaw, float pitch, boolean onGround) {
        EntityUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(yaw, pitch, onGround));
    }

    public static boolean canPlace(BlockPos pos) {
        return BlockPlaceUtil.mc.player.getDistance((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) <= 6.0 && BlockPlaceUtil.canBlockFacing(pos) && BlockPlaceUtil.canReplace(pos) && BlockPlaceUtil.strictPlaceCheck(pos) && !BlockPlaceUtil.checkEntity(pos);
    }

    public static boolean checkEntity(BlockPos pos) {
        for (Entity entity : BlockPlaceUtil.mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos))) {
            if (entity.isDead || entity instanceof EntityItem || entity instanceof EntityXPOrb || entity instanceof EntityExpBottle || entity instanceof EntityArrow || entity instanceof EntityArmorStand) continue;
            return true;
        }
        return false;
    }

    public static boolean strictPlaceCheck(BlockPos pos) {
        if (!ObiPlacer.getInstance().strictPlace.getValue().booleanValue()) {
            return true;
        }
        for (EnumFacing side : BlockPlaceUtil.getPlacableFacings(pos, true, ObiPlacer.getInstance().checkRaytrace.getValue())) {
            if (!BlockPlaceUtil.canClick(pos.offset(side))) continue;
            return true;
        }
        return false;
    }

    public static boolean canClick(BlockPos pos) {
        return BlockPlaceUtil.mc.world.getBlockState(pos).getBlock().canCollideCheck(BlockPlaceUtil.mc.world.getBlockState(pos), false);
    }

    public static List<EnumFacing> getPlacableFacings(BlockPos pos, boolean strictDirection, boolean rayTrace) {
        ArrayList<EnumFacing> validFacings = new ArrayList<EnumFacing>();
        for (EnumFacing side : EnumFacing.values()) {
            if (BlockPlaceUtil.getRaytrace(pos, side)) continue;
            BlockPlaceUtil.getPlaceFacing(pos, strictDirection, validFacings, side);
        }
        for (EnumFacing side : EnumFacing.values()) {
            if (rayTrace && BlockPlaceUtil.getRaytrace(pos, side)) continue;
            BlockPlaceUtil.getPlaceFacing(pos, strictDirection, validFacings, side);
        }
        return validFacings;
    }

    private static boolean getRaytrace(BlockPos pos, EnumFacing side) {
        Vec3d testVec = new Vec3d((Vec3i)pos).add(0.5, 0.5, 0.5).add(new Vec3d(side.getDirectionVec()).scale(0.5));
        RayTraceResult result = BlockPlaceUtil.mc.world.rayTraceBlocks(BlockPlaceUtil.mc.player.getPositionEyes(1.0f), testVec);
        return result != null && result.typeOfHit != RayTraceResult.Type.MISS;
    }

    public static ArrayList<EnumFacing> checkAxis(double diff, EnumFacing negativeSide, EnumFacing positiveSide, boolean bothIfInRange) {
        ArrayList<EnumFacing> valid = new ArrayList<EnumFacing>();
        if (diff < -0.5) {
            valid.add(negativeSide);
        }
        if (diff > 0.5) {
            valid.add(positiveSide);
        }
        if (bothIfInRange) {
            if (!valid.contains(negativeSide)) {
                valid.add(negativeSide);
            }
            if (!valid.contains(positiveSide)) {
                valid.add(positiveSide);
            }
        }
        return valid;
    }

    private static void getPlaceFacing(BlockPos pos, boolean strictDirection, ArrayList<EnumFacing> validFacings, EnumFacing side) {
        IBlockState blockState3;
        BlockPos neighbour = pos.offset(side);
        if (strictDirection) {
            Vec3d eyePos = BlockPlaceUtil.mc.player.getPositionEyes(1.0f);
            Vec3d blockCenter = new Vec3d((double)neighbour.getX() + 0.5, (double)neighbour.getY() + 0.5, (double)neighbour.getZ() + 0.5);
            IBlockState blockState2 = BlockPlaceUtil.mc.world.getBlockState(neighbour);
            boolean isFullBox = blockState2.getBlock() == Blocks.AIR || blockState2.isFullBlock();
            ArrayList<EnumFacing> validAxis = new ArrayList<EnumFacing>();
            validAxis.addAll(BlockPlaceUtil.checkAxis(eyePos.x - blockCenter.x, EnumFacing.WEST, EnumFacing.EAST, !isFullBox));
            validAxis.addAll(BlockPlaceUtil.checkAxis(eyePos.y - blockCenter.y, EnumFacing.DOWN, EnumFacing.UP, true));
            validAxis.addAll(BlockPlaceUtil.checkAxis(eyePos.z - blockCenter.z, EnumFacing.NORTH, EnumFacing.SOUTH, !isFullBox));
            if (!validAxis.contains(side.getOpposite())) {
                return;
            }
        }
        if (!(blockState3 = BlockPlaceUtil.mc.world.getBlockState(neighbour)).getBlock().canCollideCheck(blockState3, false) || blockState3.getMaterial().isReplaceable()) {
            return;
        }
        validFacings.add(side);
    }

    public static boolean canReplace(BlockPos pos) {
        return BlockPlaceUtil.getState(pos).getMaterial().isReplaceable();
    }

    public static boolean canBlockFacing(BlockPos pos) {
        boolean airCheck = false;
        for (EnumFacing side : EnumFacing.values()) {
            if (!BlockPlaceUtil.canClick(pos.offset(side))) continue;
            airCheck = true;
        }
        return airCheck;
    }

    public static EnumFacing getFirstFacing(BlockPos pos) {
        if (pos == null) {
            return null;
        }
        Iterator<EnumFacing> iterator = BlockPlaceUtil.getPossibleSides(pos).iterator();
        if (iterator.hasNext()) {
            EnumFacing facing = iterator.next();
            return facing;
        }
        return null;
    }

    public static List<EnumFacing> getPossibleSides(BlockPos pos) {
        ArrayList<EnumFacing> facings = new ArrayList<EnumFacing>();
        if (BlockPlaceUtil.mc.world == null || pos == null) {
            return facings;
        }
        for (EnumFacing side : EnumFacing.VALUES) {
            BlockPos neighbour = pos.offset(side);
            IBlockState blockState = BlockPlaceUtil.mc.world.getBlockState(neighbour);
            if (!blockState.getBlock().canCollideCheck(blockState, false) || blockState.getMaterial().isReplaceable() || !BlockPlaceUtil.canBeClicked(neighbour)) continue;
            facings.add(side);
        }
        return facings;
    }

    public static boolean canBeClicked(BlockPos pos) {
        return BlockPlaceUtil.getBlock(pos).canCollideCheck(BlockPlaceUtil.getState(pos), false);
    }

    public static Block getBlock(BlockPos pos) {
        return BlockPlaceUtil.getState(pos).getBlock();
    }

    public static Block getBlock(double x, double y, double z) {
        return BlockPlaceUtil.mc.world.getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    public static IBlockState getState(BlockPos pos) {
        return BlockPlaceUtil.mc.world.getBlockState(pos);
    }

    public static void rightClickBlock(BlockPos pos, Vec3d vec, EnumHand hand, EnumFacing direction, boolean packet, boolean swing) {
        if (pos == null || vec == null || hand == null || direction == null) {
            return;
        }
        if (packet) {
            float f = (float)(vec.x - (double)pos.getX());
            float f2 = (float)(vec.y - (double)pos.getY());
            float f3 = (float)(vec.z - (double)pos.getZ());
            BlockPlaceUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayerTryUseItemOnBlock(pos, direction, hand, f, f2, f3));
        } else {
            BlockPlaceUtil.mc.playerController.processRightClickBlock(BlockPlaceUtil.mc.player, BlockPlaceUtil.mc.world, pos, direction, vec, hand);
        }
        if (swing) {
            BlockPlaceUtil.mc.player.swingArm(hand);
        }
    }

    public static void faceVector(Vec3d vec, boolean normalizeAngle) {
        float[] rotations = BlockPlaceUtil.getLegitRotations(vec);
        BlockPlaceUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(rotations[0], normalizeAngle ? (float)MathHelper.normalizeAngle((int)((int)rotations[1]), (int)360) : rotations[1], BlockPlaceUtil.mc.player.onGround));
    }

    public static float[] getLegitRotations(Vec3d vec) {
        Vec3d eyesPos = BlockPlaceUtil.getEyesPos();
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - eyesPos.y;
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ)));
        return new float[]{BlockPlaceUtil.mc.player.rotationYaw + MathHelper.wrapDegrees((float)(yaw - BlockPlaceUtil.mc.player.rotationYaw)), BlockPlaceUtil.mc.player.rotationPitch + MathHelper.wrapDegrees((float)(pitch - BlockPlaceUtil.mc.player.rotationPitch))};
    }

    public static Vec3d getEyesPos() {
        return new Vec3d(BlockPlaceUtil.mc.player.posX, BlockPlaceUtil.mc.player.posY + (double)BlockPlaceUtil.mc.player.getEyeHeight(), BlockPlaceUtil.mc.player.posZ);
    }

    public static boolean isAir(BlockPos blockPos) {
        return BlockPlaceUtil.isAir(BlockPlaceUtil.mc.world.getBlockState(blockPos).getBlock());
    }

    public static boolean isAir(Block block) {
        return airBlocks.contains(block);
    }

    static {
        shulkerList = Arrays.asList(Blocks.WHITE_SHULKER_BOX, Blocks.ORANGE_SHULKER_BOX, Blocks.MAGENTA_SHULKER_BOX, Blocks.LIGHT_BLUE_SHULKER_BOX, Blocks.YELLOW_SHULKER_BOX, Blocks.LIME_SHULKER_BOX, Blocks.PINK_SHULKER_BOX, Blocks.GRAY_SHULKER_BOX, Blocks.SILVER_SHULKER_BOX, Blocks.CYAN_SHULKER_BOX, Blocks.PURPLE_SHULKER_BOX, Blocks.BLUE_SHULKER_BOX, Blocks.BROWN_SHULKER_BOX, Blocks.GREEN_SHULKER_BOX, Blocks.RED_SHULKER_BOX, Blocks.BLACK_SHULKER_BOX);
        blackList = Arrays.asList(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST, Blocks.ANVIL, Blocks.WOODEN_BUTTON, Blocks.STONE_BUTTON, Blocks.UNPOWERED_COMPARATOR, Blocks.UNPOWERED_REPEATER, Blocks.POWERED_REPEATER, Blocks.POWERED_COMPARATOR, Blocks.OAK_FENCE_GATE, Blocks.SPRUCE_FENCE_GATE, Blocks.BIRCH_FENCE_GATE, Blocks.JUNGLE_FENCE_GATE, Blocks.DARK_OAK_FENCE_GATE, Blocks.ACACIA_FENCE_GATE, Blocks.BREWING_STAND, Blocks.DISPENSER, Blocks.DROPPER, Blocks.LEVER, Blocks.NOTEBLOCK, Blocks.JUKEBOX, Blocks.BEACON, Blocks.BED, Blocks.FURNACE, Blocks.OAK_DOOR, Blocks.SPRUCE_DOOR, Blocks.BIRCH_DOOR, Blocks.JUNGLE_DOOR, Blocks.ACACIA_DOOR, Blocks.DARK_OAK_DOOR, Blocks.CAKE, Blocks.ENCHANTING_TABLE, Blocks.DRAGON_EGG, Blocks.HOPPER, Blocks.REPEATING_COMMAND_BLOCK, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.CRAFTING_TABLE, Blocks.WALL_SIGN, Blocks.STANDING_SIGN, shulkerList);
        airBlocks = Arrays.asList(Blocks.AIR, Blocks.LAVA, Blocks.FLOWING_LAVA, Blocks.WATER, Blocks.FLOWING_WATER, Blocks.FIRE, Blocks.VINE, Blocks.SNOW_LAYER, Blocks.TALLGRASS);
    }
}
