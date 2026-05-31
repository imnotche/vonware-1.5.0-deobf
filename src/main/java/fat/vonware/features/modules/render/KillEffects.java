package fat.vonware.features.modules.render;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.world.World;

public class KillEffects
extends Module {
    public Setting<Boolean> lightning = new Setting<Boolean>("Lightning", true);
    public Setting<Integer> amount = new Setting<Integer>("Number Lightning", Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(10), v -> this.lightning.getValue());
    public Setting<Boolean> sound = new Setting<Boolean>("Sound", true);
    public Setting<Integer> numberSound = new Setting<Integer>("Number Sound", Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(10), v -> this.sound.getValue());
    ArrayList<EntityPlayer> playersDead;

    public KillEffects() {
        super("KillEffects", "Effects when you kill.", Module.Category.RENDER, true, false, false);
        this.register(this.lightning);
        this.register(this.amount);
        this.register(this.sound);
        this.register(this.numberSound);
        this.playersDead = new ArrayList();
    }

    @Override
    public void onEnable() {
        this.playersDead.clear();
    }

    @Override
    public void onUpdate() {
        if (KillEffects.mc.world == null) {
            this.playersDead.clear();
            return;
        }
        AtomicInteger i = new AtomicInteger();
        AtomicInteger j = new AtomicInteger();
        KillEffects.mc.world.playerEntities.forEach(entity -> {
            if (this.playersDead.contains(entity)) {
                if (entity.getHealth() > 0.0f) {
                    this.playersDead.remove(entity);
                }
            } else if (entity.getHealth() == 0.0f) {
                if (this.lightning.getValue().booleanValue()) {
                    i.set(0);
                    while (i.get() < this.amount.getValue()) {
                        KillEffects.mc.world.spawnEntity((Entity)new EntityLightningBolt((World)KillEffects.mc.world, entity.posX, entity.posY, entity.posZ, true));
                        i.incrementAndGet();
                    }
                }
                if (this.sound.getValue().booleanValue()) {
                    j.set(0);
                    while (j.get() < this.numberSound.getValue()) {
                        KillEffects.mc.player.playSound(SoundEvents.ENTITY_LIGHTNING_THUNDER, 0.5f, 1.0f);
                        j.incrementAndGet();
                    }
                }
                this.playersDead.add((EntityPlayer)entity);
            }
        });
    }
}
