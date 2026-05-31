package fat.vonware.util;

import fat.vonware.Vonware;
import fat.vonware.util.MathUtil;
import fat.vonware.util.PositionUtil;
import fat.vonware.util.Util;
import fat.vonware.util.holeesp.HoleUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class EntityUtil
implements Util {
    private static final List<Block> burrowList = Arrays.asList(Blocks.BEDROCK, Blocks.OBSIDIAN, Blocks.ENDER_CHEST, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BEACON, Blocks.PISTON, Blocks.REDSTONE_BLOCK, Blocks.ENCHANTING_TABLE, Blocks.ANVIL);

    public static float[] getLegitRotations(Vec3d vec) {
        Vec3d eyesPos = EntityUtil.getEyesPos();
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - eyesPos.y;
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ)));
        return new float[]{EntityUtil.mc.player.rotationYaw + MathHelper.wrapDegrees((float)(yaw - EntityUtil.mc.player.rotationYaw)), EntityUtil.mc.player.rotationPitch + MathHelper.wrapDegrees((float)(pitch - EntityUtil.mc.player.rotationPitch))};
    }

    public static Vec3d getEyesPos() {
        return new Vec3d(EntityUtil.mc.player.posX, EntityUtil.mc.player.posY + (double)EntityUtil.mc.player.getEyeHeight(), EntityUtil.mc.player.posZ);
    }

    public static boolean isUnderCrystalAttack() {
        for (EntityEnderCrystal crystal : EntityUtil.mc.world.getEntitiesWithinAABB(EntityEnderCrystal.class, EntityUtil.mc.player.getEntityBoundingBox().grow(6.0))) {
            if (!(EntityUtil.calculateDamage(crystal, (EntityPlayer)EntityUtil.mc.player) > 6.0f)) continue;
            return true;
        }
        return false;
    }

    public static float calculateDamage(EntityEnderCrystal crystal, EntityPlayer player) {
        double distance = player.getDistance((Entity)crystal);
        if (distance > 12.0) {
            return 0.0f;
        }
        float baseDamage = 6.0f * (float)(1.0 - distance / 12.0);
        return Math.max(baseDamage - (float)player.getTotalArmorValue() * 0.15f, 0.0f);
    }

    public static boolean isPhasing() {
        return EntityUtil.isPhasing((EntityPlayer)EntityUtil.mc.player);
    }

    public static boolean isSuffocating(EntityPlayer player) {
        BlockPos playerPos = EntityUtil.getOtherPlayerPos(player);
        return EntityUtil.mc.world.getBlockState(playerPos.up()).getBlock() != Blocks.AIR;
    }

    public static List<BlockPos> getSphere(BlockPos loc, Double r, Double h, boolean hollow, boolean sphere, int plus_y) {
        ArrayList<BlockPos> circleBlocks = new ArrayList<BlockPos>();
        double cx = loc.getX();
        double cy = loc.getY();
        double cz = loc.getZ();
        for (double x = cx - r; x <= cx + r; x += 1.0) {
            block1: for (double z = cz - r; z <= cz + r; z += 1.0) {
                double y = sphere ? cy - r : cy - h;
                while (true) {
                    double d = sphere ? cy + r : cy + h;
                    if (!(y < d)) continue block1;
                    double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0.0);
                    if (dist < r * r && (!hollow || dist >= (r - 1.0) * (r - 1.0))) {
                        BlockPos l = new BlockPos(x, y + (double)plus_y, z);
                        circleBlocks.add(l);
                    }
                    y += 1.0;
                }
            }
        }
        return circleBlocks;
    }

    public static boolean isPhasing(EntityPlayer player) {
        AxisAlignedBB bb = player.getEntityBoundingBox();
        for (int x = MathHelper.floor((double)bb.minX); x < MathHelper.floor((double)bb.maxX) + 1; ++x) {
            for (int y = MathHelper.floor((double)bb.minY); y < MathHelper.floor((double)bb.maxY) + 1; ++y) {
                for (int z = MathHelper.floor((double)bb.minZ); z < MathHelper.floor((double)bb.maxZ) + 1; ++z) {
                    BlockPos pos = new BlockPos(x, y, z);
                    IBlockState state = EntityUtil.mc.world.getBlockState(pos);
                    AxisAlignedBB blockBB = state.getSelectedBoundingBox((World)EntityUtil.mc.world, pos);
                    if (!state.getMaterial().blocksMovement() || !bb.intersects(blockBB)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public static void setTimer(float speed) {
        EntityUtil.mc.timer.tickLength = 50.0f / speed;
    }

    public static void attackEntity(Entity entity, boolean packet, boolean swingArm) {
        if (packet) {
            EntityUtil.mc.player.connection.sendPacket((Packet)new CPacketUseEntity(entity));
        } else {
            EntityUtil.mc.playerController.attackEntity((EntityPlayer)EntityUtil.mc.player, entity);
        }
        if (swingArm) {
            EntityUtil.mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    public static int getDamagePercent(ItemStack stack) {
        return (int)((double)(stack.getMaxDamage() - stack.getItemDamage()) / Math.max(0.1, (double)stack.getMaxDamage()) * 100.0);
    }

    public static boolean isTrapped(EntityPlayer player) {
        List<Vec3d> poses = EntityUtil.getOffsetList(1, false);
        poses.addAll(EntityUtil.getOffsetList(0, false));
        poses.add(new Vec3d(0.0, 2.0, 0.0));
        for (Vec3d vec : poses) {
            Block block = EntityUtil.mc.world.getBlockState(new BlockPos((Entity)player).add(vec.x, vec.y, vec.z)).getBlock();
            if (block == Blocks.OBSIDIAN || block == Blocks.BEDROCK) continue;
            return false;
        }
        return true;
    }

    public static EntityPlayer getClosestEnemy() {
        EntityPlayer closest = null;
        double distance = 3.4028234663852886E38;
        for (EntityPlayer player : EntityUtil.mc.world.playerEntities) {
            if (!EntityUtil.isValid(player)) continue;
            Vec3d pos = EntityUtil.mc.player.getPositionVector();
            double dist = player.getDistanceSq(pos.x, pos.y, pos.z);
            if (dist >= distance) continue;
            closest = player;
            distance = dist;
        }
        return closest;
    }

    public static boolean isValid(EntityPlayer player) {
        return player != null && !EntityUtil.isDead((Entity)player) && !player.equals((Object)EntityUtil.mc.player) && !player.getName().equals(EntityUtil.mc.player.getName()) && !Vonware.friendManager.isFriend(player);
    }

    public static boolean isPlayerSafe(EntityPlayer player) {
        Vec3d playerVec = player.getPositionVector();
        BlockPos position = new BlockPos(playerVec);
        return HoleUtil.isHole(position) || EntityUtil.isInBurrow(player);
    }

    public static double getDistance(double p_X, double p_Y, double p_Z, double x, double y, double z) {
        double d0 = p_X - x;
        double d1 = p_Y - y;
        double d2 = p_Z - z;
        return MathHelper.sqrt((double)(d0 * d0 + d1 * d1 + d2 * d2));
    }

    public static boolean isSafe(Entity entity) {
        return EntityUtil.isSafe(entity, 0, false);
    }

    public static float getHealth(Entity entity, boolean absorption) {
        if (EntityUtil.isLiving(entity)) {
            EntityLivingBase livingBase = (EntityLivingBase)entity;
            return livingBase.getHealth() + (absorption ? livingBase.getAbsorptionAmount() : 0.0f);
        }
        return 0.0f;
    }

    public static boolean isInBurrow(EntityPlayer player) {
        BlockPos pos = PositionUtil.getPosition((Entity)player);
        return EntityUtil.isBurrow(pos, player) || EntityUtil.isBurrow(pos.up(), player);
    }

    public static boolean isBurrow(BlockPos pos, EntityPlayer player) {
        IBlockState state = EntityUtil.mc.world.getBlockState(pos);
        return burrowList.contains(state.getBlock()) && state.getBoundingBox((IBlockAccess)EntityUtil.mc.world, (BlockPos)pos).offset((BlockPos)pos).maxY > player.posY;
    }

    public static boolean isBurrow(EntityPlayer target) {
        if (EntityUtil.mc.world == null || EntityUtil.mc.player == null || target == null) {
            return false;
        }
        BlockPos blockPos = new BlockPos(target.posX, target.posY, target.posZ);
        return EntityUtil.mc.world.getBlockState(blockPos).getBlock().equals(Blocks.OBSIDIAN) || EntityUtil.mc.world.getBlockState(blockPos).getBlock().equals(Blocks.ENDER_CHEST);
    }

    public static double getEyeHeight(Entity entity) {
        return entity.posY + (double)entity.getEyeHeight();
    }

    public static BlockPos getOtherPlayerPos(EntityPlayer player) {
        double decimalPoint = player.posY - Math.floor(player.posY);
        return new BlockPos(player.posX, decimalPoint > 0.8 ? Math.floor(player.posY) + 1.0 : Math.floor(player.posY), player.posZ);
    }

    public static EntityPlayer getTarget(double targetRange) {
        return EntityUtil.mc.world.getLoadedEntityList().stream().filter(Objects::nonNull).filter(entity -> entity instanceof EntityPlayer).map(EntityPlayer.class::cast).filter(EntityUtil::isAlive).filter(entity -> !entity.getName().equals(EntityUtil.mc.player.getName())).filter(entity -> entity.getEntityId() != EntityUtil.mc.player.getEntityId()).filter(entity -> !Vonware.friendManager.isFriend(entity.getDisplayNameString())).filter(entity -> (double)EntityUtil.mc.player.getDistance(entity) <= targetRange).min(Comparator.comparingDouble(entity -> EntityUtil.mc.player.getDistance(entity))).orElse(null);
    }

    public static Vec3d[] getVarOffsets(int n, int n2, int n3) {
        List<Vec3d> list = EntityUtil.getVarOffsetList(n, n2, n3);
        Vec3d[] vec3dArray = new Vec3d[list.size()];
        return list.toArray(vec3dArray);
    }

    public static List<Vec3d> getVarOffsetList(int n, int n2, int n3) {
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>();
        arrayList.add(new Vec3d((double)n, (double)n2, (double)n3));
        return arrayList;
    }

    public static Vec3d interpolateEntity(Entity entity, float time) {
        return new Vec3d(entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)time, entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)time, entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)time);
    }

    public static Vec3d getInterpolatedPos(Entity entity, float partialTicks) {
        return new Vec3d(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ).add(EntityUtil.getInterpolatedAmount(entity, partialTicks));
    }

    public static Vec3d getInterpolatedAmount(Entity entity, double x, double y, double z) {
        return new Vec3d((entity.posX - entity.lastTickPosX) * x, (entity.posY - entity.lastTickPosY) * y, (entity.posZ - entity.lastTickPosZ) * z);
    }

    public static Vec3d getInterpolatedAmount(Entity entity, float partialTicks) {
        return EntityUtil.getInterpolatedAmount(entity, partialTicks, partialTicks, partialTicks);
    }

    public static boolean isSafe(Entity entity, int height, boolean floor) {
        return EntityUtil.getUnsafeBlocks(entity, height, floor).size() == 0;
    }

    public static BlockPos getPlayerPos(EntityPlayer player) {
        return new BlockPos(Math.floor(player.posX), Math.floor(player.posY), Math.floor(player.posZ));
    }

    public static BlockPos getEntityPos(Entity target) {
        return new BlockPos(target.posX, target.posY + 0.5, target.posZ);
    }

    public static List<Vec3d> getUnsafeBlocks(Entity entity, int height, boolean floor) {
        return EntityUtil.getUnsafeBlocksFromVec3d(entity.getPositionVector(), height, floor);
    }

    public static List<Vec3d> getUnsafeBlocksFromVec3d(Vec3d pos, int height, boolean floor) {
        ArrayList<Vec3d> vec3ds = new ArrayList<Vec3d>();
        for (Vec3d vector : EntityUtil.getOffsets(height, floor)) {
            BlockPos targetPos = new BlockPos(pos).add(vector.x, vector.y, vector.z);
            Block block = EntityUtil.mc.world.getBlockState(targetPos).getBlock();
            if (!(block instanceof BlockAir) && !(block instanceof BlockLiquid) && !(block instanceof BlockTallGrass) && !(block instanceof BlockFire) && !(block instanceof BlockDeadBush) && !(block instanceof BlockSnow)) continue;
            vec3ds.add(vector);
        }
        return vec3ds;
    }

    public static List<Vec3d> getOffsetList(int y, boolean floor) {
        ArrayList<Vec3d> offsets = new ArrayList<Vec3d>();
        offsets.add(new Vec3d(-1.0, (double)y, 0.0));
        offsets.add(new Vec3d(1.0, (double)y, 0.0));
        offsets.add(new Vec3d(0.0, (double)y, -1.0));
        offsets.add(new Vec3d(0.0, (double)y, 1.0));
        if (floor) {
            offsets.add(new Vec3d(0.0, (double)(y - 1), 0.0));
        }
        return offsets;
    }

    public static Vec3d[] getOffsets(int y, boolean floor) {
        List<Vec3d> offsets = EntityUtil.getOffsetList(y, floor);
        Vec3d[] array = new Vec3d[offsets.size()];
        return offsets.toArray(array);
    }

    public static boolean isLiving(Entity entity) {
        return entity instanceof EntityLivingBase;
    }

    public static boolean isAlive(Entity entity) {
        return EntityUtil.isLiving(entity) && !entity.isDead && ((EntityLivingBase)entity).getHealth() > 0.0f;
    }

    public static boolean isDead(Entity entity) {
        return !EntityUtil.isAlive(entity);
    }

    public static float getHealth(Entity entity) {
        if (EntityUtil.isLiving(entity)) {
            EntityLivingBase livingBase = (EntityLivingBase)entity;
            return livingBase.getHealth() + livingBase.getAbsorptionAmount();
        }
        return 0.0f;
    }

    public static boolean isntValid(Entity entity, double range) {
        return entity == null || EntityUtil.isDead(entity) || entity.equals((Object)EntityUtil.mc.player) || entity instanceof EntityPlayer && Vonware.friendManager.isFriend(entity.getName()) || EntityUtil.mc.player.getDistanceSq(entity) > MathUtil.square(range);
    }

    public static Color getColor(Entity entity, int red, int green, int blue, int alpha, boolean colorFriends) {
        Color color = new Color((float)red / 255.0f, (float)green / 255.0f, (float)blue / 255.0f, (float)alpha / 255.0f);
        if (entity instanceof EntityPlayer && colorFriends && Vonware.friendManager.isFriend((EntityPlayer)entity)) {
            color = new Color(0.33333334f, 1.0f, 1.0f, (float)alpha / 255.0f);
        }
        return color;
    }

    public static EntityPlayer getClosestEnemy(double distance) {
        EntityPlayer closest = null;
        for (EntityPlayer player : EntityUtil.mc.world.playerEntities) {
            if (EntityUtil.isntValid((Entity)player, distance)) continue;
            if (closest == null) {
                closest = player;
                continue;
            }
            if (!(EntityUtil.mc.player.getDistanceSq((Entity)player) < EntityUtil.mc.player.getDistanceSq((Entity)closest))) continue;
            closest = player;
        }
        return closest;
    }

    public static double[] forward(double speed) {
        float forward = EntityUtil.mc.player.movementInput.moveForward;
        float side = EntityUtil.mc.player.movementInput.moveStrafe;
        float yaw = EntityUtil.mc.player.prevRotationYaw + (EntityUtil.mc.player.rotationYaw - EntityUtil.mc.player.prevRotationYaw) * mc.getRenderPartialTicks();
        if (forward != 0.0f) {
            if (side > 0.0f) {
                yaw += (float)(forward > 0.0f ? -45 : 45);
            } else if (side < 0.0f) {
                yaw += (float)(forward > 0.0f ? 45 : -45);
            }
            side = 0.0f;
            if (forward > 0.0f) {
                forward = 1.0f;
            } else if (forward < 0.0f) {
                forward = -1.0f;
            }
        }
        double sin = Math.sin(Math.toRadians(yaw + 90.0f));
        double cos = Math.cos(Math.toRadians(yaw + 90.0f));
        double posX = (double)forward * speed * cos + (double)side * speed * sin;
        double posZ = (double)forward * speed * sin - (double)side * speed * cos;
        return new double[]{posX, posZ};
    }
}
