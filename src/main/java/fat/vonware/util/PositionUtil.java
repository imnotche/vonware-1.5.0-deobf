package fat.vonware.util;

import fat.vonware.util.Util;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PositionUtil
implements Util {
    public static BlockPos getPosition() {
        return PositionUtil.getPosition((Entity)PositionUtil.mc.player);
    }

    public static BlockPos getPosition(Entity entity) {
        return PositionUtil.getPosition(entity, 0.0);
    }

    public static BlockPos getPosition(Entity entity, double yOffset) {
        double y = entity.posY + yOffset;
        if (entity.posY - Math.floor(entity.posY) > 0.5) {
            y = Math.ceil(entity.posY);
        }
        return new BlockPos(entity.posX, y, entity.posZ);
    }

    public static Vec3d getEyesPos() {
        return PositionUtil.getEyesPos((Entity)PositionUtil.mc.player);
    }

    public static Vec3d getEyesPos(Entity entity) {
        return new Vec3d(entity.posX, PositionUtil.getEyeHeight(entity), entity.posZ);
    }

    public static double getEyeHeight(Entity entity) {
        return entity.posY + (double)entity.getEyeHeight();
    }
}
