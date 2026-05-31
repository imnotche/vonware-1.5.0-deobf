package fat.vonware.util;

import fat.vonware.util.Util;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Interpolation
implements Util {
    public static Vec3d interpolateEntity(Entity entity) {
        double x = Interpolation.interpolateLastTickPos(entity.posX, entity.lastTickPosX) - Interpolation.getRenderPosX();
        double y = Interpolation.interpolateLastTickPos(entity.posY, entity.lastTickPosY) - Interpolation.getRenderPosY();
        double z = Interpolation.interpolateLastTickPos(entity.posZ, entity.lastTickPosZ) - Interpolation.getRenderPosZ();
        return new Vec3d(x, y, z);
    }

    public static boolean isInCamera(Frustum frustum, AxisAlignedBB bb) {
        return frustum.isBoundingBoxInFrustum(new AxisAlignedBB(bb.minX + Interpolation.mc.getRenderManager().viewerPosX, bb.minY + Interpolation.mc.getRenderManager().viewerPosY, bb.minZ + Interpolation.mc.getRenderManager().viewerPosZ, bb.maxX + Interpolation.mc.getRenderManager().viewerPosX, bb.maxY + Interpolation.mc.getRenderManager().viewerPosY, bb.maxZ + Interpolation.mc.getRenderManager().viewerPosZ));
    }

    public static double interpolateLastTickPos(double pos, double lastTickPos) {
        return lastTickPos + (pos - lastTickPos) * (double)mc.getRenderPartialTicks();
    }

    public static AxisAlignedBB interpolatePos(BlockPos pos) {
        return Interpolation.interpolatePos(pos, 1.0f);
    }

    public static AxisAlignedBB interpolatePos(BlockPos pos, float height) {
        return new AxisAlignedBB((double)pos.getX() - Interpolation.mc.getRenderManager().viewerPosX, (double)pos.getY() - Interpolation.mc.getRenderManager().viewerPosY, (double)pos.getZ() - Interpolation.mc.getRenderManager().viewerPosZ, (double)pos.getX() - Interpolation.mc.getRenderManager().viewerPosX + 1.0, (double)pos.getY() - Interpolation.mc.getRenderManager().viewerPosY + (double)height, (double)pos.getZ() - Interpolation.mc.getRenderManager().viewerPosZ + 1.0);
    }

    public static AxisAlignedBB interpolateAxis(AxisAlignedBB bb) {
        return new AxisAlignedBB(bb.minX - Interpolation.mc.getRenderManager().viewerPosX, bb.minY - Interpolation.mc.getRenderManager().viewerPosY, bb.minZ - Interpolation.mc.getRenderManager().viewerPosZ, bb.maxX - Interpolation.mc.getRenderManager().viewerPosX, bb.maxY - Interpolation.mc.getRenderManager().viewerPosY, bb.maxZ - Interpolation.mc.getRenderManager().viewerPosZ);
    }

    public static double getRenderPosX() {
        return Interpolation.mc.getRenderManager().renderPosX;
    }

    public static double getRenderPosY() {
        return Interpolation.mc.getRenderManager().renderPosY;
    }

    public static double getRenderPosZ() {
        return Interpolation.mc.getRenderManager().renderPosZ;
    }

    public static Frustum createFrustum(Entity entity) {
        Frustum frustum = new Frustum();
        Interpolation.setFrustum(frustum, entity);
        return frustum;
    }

    public static void setFrustum(Frustum frustum, Entity entity) {
        double x = Interpolation.interpolateLastTickPos(entity.posX, entity.lastTickPosX);
        double y = Interpolation.interpolateLastTickPos(entity.posY, entity.lastTickPosY);
        double z = Interpolation.interpolateLastTickPos(entity.posZ, entity.lastTickPosZ);
        frustum.setPosition(x, y, z);
    }

    public static Vec3d interpolatedEyePos() {
        return Interpolation.mc.player.getPositionEyes(mc.getRenderPartialTicks());
    }

    public static Vec3d interpolatedEyeVec() {
        return Interpolation.mc.player.getLook(mc.getRenderPartialTicks());
    }

    public static Vec3d interpolatedEyeVec(EntityPlayer player) {
        return player.getLook(mc.getRenderPartialTicks());
    }

    public static Vec3d interpolateEntity(BlockPos start, BlockPos end, float progress) {
        double x = (float)start.getX() + (float)(end.getX() - start.getX()) * progress;
        double y = (float)start.getY() + (float)(end.getY() - start.getY()) * progress;
        double z = (float)start.getZ() + (float)(end.getZ() - start.getZ()) * progress;
        return new Vec3d(x, y, z);
    }

    public static AxisAlignedBB offsetRenderPos(AxisAlignedBB bb) {
        return bb.offset(-Interpolation.getRenderPosX(), -Interpolation.getRenderPosY(), -Interpolation.getRenderPosZ());
    }
}
