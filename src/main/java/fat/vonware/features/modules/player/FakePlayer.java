package fat.vonware.features.modules.player;

import fat.vonware.event.events.DeathEvent;
import fat.vonware.event.events.MoveEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.FakePlayer.FakePlayerUtil;
import fat.vonware.util.FakePlayer.Position;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FakePlayer
extends Module {
    public Setting<Boolean> record = new Setting<Boolean>("Record", false);
    public Setting<Boolean> playRecording = new Setting<Boolean>("PlayRecording", false);
    public Setting<String> name = new Setting<String>("Name", "Vonware");
    protected final int playerId = -2147483647;
    protected final ArrayList<Position> playerPositions;
    private boolean wasRecording;
    private int ticks;
    private int i;

    public FakePlayer() {
        super("FakePlayer", "Spawns a Fake Player", Module.Category.PLAYER, true, false, false);
        this.register(this.record);
        this.register(this.playRecording);
        this.register(this.name);
        this.playerPositions = new ArrayList();
    }

    @Override
    public String getDisplayInfo() {
        return this.name.getValue();
    }

    @Override
    public void onEnable() {
        this.playRecording.setValue(false);
        this.record.setValue(false);
        FakePlayerUtil.addFakePlayerToWorld("fakeplayer_module", this.name.getValue(), -2147483647);
    }

    @SubscribeEvent
    public void onDeath(DeathEvent event) {
        if (event.getEntity() == FakePlayer.mc.player) {
            this.disable();
        }
    }

    @Override
    public void onLogout() {
        this.disable();
    }

    @SubscribeEvent
    public void onMove(MoveEvent event) {
        if (this.getPlayer() == null) {
            return;
        }
        if (event.getStage() == 1 && !this.record.getValue().booleanValue()) {
            if (this.playRecording.getValue().booleanValue()) {
                if (this.playerPositions.isEmpty()) {
                    this.playRecording.setValue(false);
                    Command.sendSilentMessage("No recordings to play");
                    return;
                }
                if (this.i >= this.playerPositions.size()) {
                    this.i = 0;
                }
                if (this.ticks++ % 2 == 0) {
                    Position p = this.playerPositions.get(this.i++);
                    this.getPlayer().rotationYaw = p.getYaw();
                    this.getPlayer().rotationPitch = p.getPitch();
                    this.getPlayer().rotationYawHead = p.getHead();
                    this.getPlayer().setPositionAndRotationDirect(p.getX(), p.getY(), p.getZ(), p.getYaw(), p.getPitch(), 3, false);
                    this.getPlayer().motionX = p.getMotionX();
                    this.getPlayer().motionY = p.getMotionY();
                    this.getPlayer().motionZ = p.getMotionZ();
                    this.getPlayer().setSneaking(p.isSneaking());
                }
            } else {
                this.i = 0;
                this.getPlayer().motionX = 0.0;
                this.getPlayer().motionY = 0.0;
                this.getPlayer().motionZ = 0.0;
            }
        } else if (event.getStage() == 2 && this.record.getValue().booleanValue()) {
            this.playRecording.setValue(false);
            this.getPlayer().motionX = 0.0;
            this.getPlayer().motionY = 0.0;
            this.getPlayer().motionZ = 0.0;
            if (!this.wasRecording) {
                this.playerPositions.clear();
                this.wasRecording = true;
            }
            if (this.ticks++ % 2 == 0) {
                this.playerPositions.add(new Position((EntityPlayer)FakePlayer.mc.player));
            }
        }
    }

    private EntityOtherPlayerMP getPlayer() {
        return FakePlayerUtil.getPlayer("fakeplayer_module");
    }

    @Override
    public void onDisable() {
        this.playRecording.setValue(false);
        this.record.setValue(false);
        this.clearPositions();
        FakePlayerUtil.removeFakePlayerFromWorld("fakeplayer_module", -2147483647);
    }

    public void onWorldLoad() {
        if (this.isEnabled()) {
            this.disable();
        }
    }

    private void clearPositions() {
        if (!this.playerPositions.isEmpty()) {
            this.playerPositions.clear();
        }
    }

    public List<Position> getPlayerPositions() {
        return this.playerPositions;
    }
}
