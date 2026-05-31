package fat.vonware.util;

import fat.vonware.util.Util;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class MathUtil
implements Util {
    public static double distanceTo(BlockPos blockPos) {
        return MathUtil.distanceTo(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public static double distanceTo(double x, double y, double z) {
        if (MathUtil.mc.player == null) {
            return 0.0;
        }
        float f = (float)(MathUtil.mc.player.posX - x);
        float g = (float)(MathUtil.mc.player.posY - y);
        float h = (float)(MathUtil.mc.player.posZ - z);
        return MathHelper.sqrt((float)(f * f + g * g + h * h));
    }

    public static float rad(float angle) {
        return (float)((double)angle * Math.PI / 180.0);
    }

    public static float fixedNametagScaling(float scale) {
        return scale * 0.01f;
    }

    public static Vec3d roundVec(Vec3d vec3d, int places) {
        return new Vec3d(MathUtil.round(vec3d.x, places), MathUtil.round(vec3d.y, places), MathUtil.round(vec3d.z, places));
    }

    public static double round(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.FLOOR);
        return bd.doubleValue();
    }

    public static double getDistance(double posX, double posY, double posZ) {
        double x = MathUtil.mc.player.posX - posX;
        double y = MathUtil.mc.player.posY - posY;
        double z = MathUtil.mc.player.posY - posZ;
        return MathHelper.sqrt((double)(x * x + y * y + z * z));
    }

    public static double getDistance(Entity entity) {
        double x = MathUtil.mc.player.posX - entity.posX;
        double y = MathUtil.mc.player.posY - entity.posY;
        double z = MathUtil.mc.player.posY - entity.posZ;
        return MathHelper.sqrt((double)(x * x + y * y + z * z));
    }

    public static int clamp(int num, int min, int max) {
        return num < min ? min : Math.min(num, max);
    }

    public static float clamp(float num, float min, float max) {
        return num < min ? min : Math.min(num, max);
    }

    public static double clamp(double num, double min, double max) {
        return num < min ? min : Math.min(num, max);
    }

    public static double square(double input) {
        return input * input;
    }

    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map, boolean descending) {
        LinkedList<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        if (descending) {
            list.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        } else {
            list.sort(Map.Entry.comparingByValue());
        }
        LinkedHashMap result = new LinkedHashMap();
        for (Map.Entry entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public static String getTimeOfDay() {
        Calendar c = Calendar.getInstance();
        int timeOfDay = c.get(11);
        if (timeOfDay < 12) {
            return "Good Morning, ";
        }
        if (timeOfDay < 16) {
            return "Good Afternoon, ";
        }
        if (timeOfDay < 21) {
            return "Good Evening, ";
        }
        return "Good Night, ";
    }

    public static float[] calcAngle(Vec3d from, Vec3d to) {
        double difX = to.x - from.x;
        double difY = (to.y - from.y) * -1.0;
        double difZ = to.z - from.z;
        double dist = MathHelper.sqrt((double)(difX * difX + difZ * difZ));
        return new float[]{(float)MathHelper.wrapDegrees((double)(Math.toDegrees(Math.atan2(difZ, difX)) - 90.0)), (float)MathHelper.wrapDegrees((double)Math.toDegrees(Math.atan2(difY, dist)))};
    }
}
