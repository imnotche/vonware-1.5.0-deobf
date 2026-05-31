package fat.vonware.util.FakePlayer;

import com.mojang.authlib.GameProfile;
import fat.vonware.util.Util;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class FakePlayerUtil
implements Util {
    private static final Map<String, EntityOtherPlayerMP> players = new HashMap<String, EntityOtherPlayerMP>();

    public static void addFakePlayerToWorld(String label, String name, int id) {
        if (FakePlayerUtil.mc.player != null) {
            GameProfile profile = new GameProfile(UUID.randomUUID(), name);
            EntityOtherPlayerMP fake = new EntityOtherPlayerMP((World)FakePlayerUtil.mc.world, profile);
            fake.inventory.copyInventory(FakePlayerUtil.mc.player.inventory);
            fake.copyLocationAndAnglesFrom((Entity)FakePlayerUtil.mc.player);
            fake.setHealth(FakePlayerUtil.mc.player.getHealth());
            fake.setAbsorptionAmount(FakePlayerUtil.mc.player.getAbsorptionAmount());
            fake.onGround = FakePlayerUtil.mc.player.onGround;
            FakePlayerUtil.mc.world.addEntityToWorld(id, (Entity)fake);
            players.put(label, fake);
        }
    }

    public static void removeFakePlayerFromWorld(String label, int id) {
        if (FakePlayerUtil.mc.player != null) {
            FakePlayerUtil.mc.world.removeEntityFromWorld(id);
            players.remove(label);
        }
    }

    public static EntityOtherPlayerMP getPlayer(String label) {
        return players.get(label);
    }
}
