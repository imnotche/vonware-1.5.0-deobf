package fat.vonware.util;

import fat.vonware.Vonware;
import fat.vonware.features.modules.combat.AutoCity;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.MathUtil;
import fat.vonware.util.Util;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class RotationUtil
implements Util {
    public static Vec3d getEyesPos() {
        return new Vec3d(RotationUtil.mc.player.posX, RotationUtil.mc.player.posY + (double)RotationUtil.mc.player.getEyeHeight(), RotationUtil.mc.player.posZ);
    }

    public static Vec3d getVec3d(float yaw, float pitch) {
        float vx = -MathHelper.sin((float)MathUtil.rad(yaw)) * MathHelper.cos((float)MathUtil.rad(pitch));
        float vz = MathHelper.cos((float)MathUtil.rad(yaw)) * MathHelper.cos((float)MathUtil.rad(pitch));
        float vy = -MathHelper.sin((float)MathUtil.rad(pitch));
        return new Vec3d((double)vx, (double)vy, (double)vz);
    }

    public static float[] getRotations(BlockPos pos) {
        return RotationUtil.getRotations((double)pos.getX() + 0.5, pos.getY(), (double)pos.getZ() + 0.5);
    }

    public static void doRotation(AutoCity.RotationType rotation, float[] angles) {
        switch (rotation) {
            case Packet: {
                RotationUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(angles[0], angles[1], RotationUtil.mc.player.onGround));
                break;
            }
            case Normal: {
                Vonware.rotationManager.setRotations(angles[0], angles[1]);
            }
        }
    }

    public static float[] getRotations(double x, double y, double z) {
        double xDiff = x - RotationUtil.mc.player.posX;
        double yDiff = y - EntityUtil.getEyeHeight((Entity)RotationUtil.mc.player);
        double zDiff = z - RotationUtil.mc.player.posZ;
        double dist = MathHelper.sqrt((double)(xDiff * xDiff + zDiff * zDiff));
        float yaw = (float)(Math.atan2(zDiff, xDiff) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(yDiff, dist) * 180.0 / Math.PI));
        float diff = yaw - RotationUtil.mc.player.rotationYaw;
        if (diff < -180.0f || diff > 180.0f) {
            float round = Math.round(Math.abs(diff / 360.0f));
            diff = diff < 0.0f ? diff + 360.0f * round : diff - 360.0f * round;
        }
        return new float[]{RotationUtil.mc.player.rotationYaw + diff, pitch};
    }

    public static void facePos(BlockPos blockPos) {
        EnumFacing enumFacing = BlockUtil.getFirstFacing(blockPos);
        if (enumFacing == null) {
            return;
        }
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        EnumFacing enumFacing2 = enumFacing.getOpposite();
        Vec3d vec3d = new Vec3d((Vec3i)blockPos2).add(0.5, 0.5, 0.5).add(new Vec3d(enumFacing2.getDirectionVec()).scale(0.5));
        RotationUtil.faceVector(vec3d, true);
    }

    public static float[] getLegitRotations(Vec3d vec) {
        Vec3d eyesPos = RotationUtil.getEyesPos();
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - eyesPos.y;
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ)));
        return new float[]{RotationUtil.mc.player.rotationYaw + MathHelper.wrapDegrees((float)(yaw - RotationUtil.mc.player.rotationYaw)), RotationUtil.mc.player.rotationPitch + MathHelper.wrapDegrees((float)(pitch - RotationUtil.mc.player.rotationPitch))};
    }

    public static void faceYawAndPitch(float yaw, float pitch) {
        RotationUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(yaw, pitch, RotationUtil.mc.player.onGround));
    }

    public static void faceVector(Vec3d vec, boolean normalizeAngle) {
        float[] rotations = RotationUtil.getLegitRotations(vec);
        RotationUtil.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(rotations[0], normalizeAngle ? (float)MathHelper.normalizeAngle((int)((int)rotations[1]), (int)360) : rotations[1], RotationUtil.mc.player.onGround));
    }

    public static int getDirection4D() {
        return MathHelper.floor((double)((double)(RotationUtil.mc.player.rotationYaw * 4.0f / 360.0f) + 0.5)) & 3;
    }

    public static String getDirection4D(boolean northRed) {
        int dirnumber = RotationUtil.getDirection4D();
        if (dirnumber == 0) {
            return "South (+Z)";
        }
        if (dirnumber == 1) {
            return "West (-X)";
        }
        if (dirnumber == 2) {
            return (northRed ? "\u00c2\u00a7c" : "") + "North (-Z)";
        }
        if (dirnumber == 3) {
            return "East (+X)";
        }
        return "Loading...";
    }
}
