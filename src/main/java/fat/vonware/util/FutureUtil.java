package fat.vonware.util;

import fat.vonware.util.Util;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemStack;

public class FutureUtil
implements Util {
    public static boolean hasCompletedEatingCycle(long eatingStartTime) {
        return System.currentTimeMillis() - eatingStartTime >= 1600L;
    }

    public static int getEnchantedGoldenAppleCount() {
        int count = 0;
        for (ItemStack stack : FutureUtil.mc.player.inventory.mainInventory) {
            if (!(stack.getItem() instanceof ItemAppleGold)) continue;
            count += stack.getCount();
        }
        return count;
    }

    public static boolean hasAppleCountDecreased(int previousAppleCount) {
        int currentAppleCount = FutureUtil.getEnchantedGoldenAppleCount();
        boolean decreased = currentAppleCount < previousAppleCount;
        return decreased;
    }

    public static float getHealth(Entity entity, boolean absorption) {
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase livingBase = (EntityLivingBase)entity;
            return livingBase.getHealth() + (absorption ? livingBase.getAbsorptionAmount() : 0.0f);
        }
        return 0.0f;
    }
}
