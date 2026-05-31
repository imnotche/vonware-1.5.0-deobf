package fat.vonware.util.HUD.HudElements;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import net.minecraft.util.text.TextFormatting;

public class TRUtil {
    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map) {
        LinkedList<Map.Entry<K, V>> list = new LinkedList<Map.Entry<K, V>>(map.entrySet());
        list.sort(Map.Entry.comparingByValue());
        LinkedHashMap result = new LinkedHashMap();
        for (Map.Entry entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public static String getDistanceColor(float distance) {
        if (distance >= 25.0f) {
            return TextFormatting.GREEN.toString();
        }
        if (distance > 15.0f) {
            return TextFormatting.YELLOW.toString();
        }
        return TextFormatting.RED.toString();
    }

    public static String getHealthColor(int health) {
        if (health >= 20) {
            return TextFormatting.GREEN.toString();
        }
        if (health >= 10) {
            return TextFormatting.YELLOW.toString();
        }
        if (health >= 5) {
            return TextFormatting.GOLD.toString();
        }
        return TextFormatting.RED.toString();
    }
}
