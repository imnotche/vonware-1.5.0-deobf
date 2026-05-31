package fat.vonware.features.modules.combatz;

import fat.vonware.Vonware;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Timer;
import java.util.LinkedList;
import java.util.Queue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FutureAutoCrystal
extends Module {
    private final Timer crystalPlacedTimer;
    private final Queue<Long> crystalPlacements;
    private final Queue<Long> crystalBreaks;
    private boolean actionPerformed = false;
    private long lastActionTime = 0L;
    private final Timer msSinceLastActionTimer;
    private double msSinceLastAction = 0.0;
    public final Setting<Boolean> multiTask = new Setting<Boolean>("MultiTask", true);
    public final Setting<Boolean> whileBreaking = new Setting<Boolean>("WhileBreaking", true);
    public final Setting<Boolean> rotate = new Setting<Boolean>("Rotate", false);
    public final Setting<YawStepMode> yawStep = new Setting<YawStepMode>("YawStep", YawStepMode.SEMI);
    public final Setting<Integer> yawStepThreshold = new Setting<Integer>("YawStepThreshold", 50, 0, 180);
    public final Setting<Boolean> swing = new Setting<Boolean>("Swing", true);
    public final Setting<Boolean> blockDestruction = new Setting<Boolean>("BlockDestruction", false);
    public final Setting<Float> breakSpeed = new Setting<Float>("BreakSpeed", Float.valueOf(20.0f), Float.valueOf(0.1f), Float.valueOf(20.0f));
    public final Setting<Float> attackDelay = new Setting<Float>("AttackDelay", Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public final Setting<Integer> ticksExisted = new Setting<Integer>("TicksExisted", 0, 0, 10);
    public final Setting<Float> breakRange = new Setting<Float>("BreakRange", Float.valueOf(5.0f), Float.valueOf(0.1f), Float.valueOf(6.0f));
    public final Setting<Float> breakWallRange = new Setting<Float>("BreakWallRange", Float.valueOf(3.0f), Float.valueOf(0.1f), Float.valueOf(6.0f));
    public final Setting<Boolean> boost = new Setting<Boolean>("Boost", false);
    public final Setting<Boolean> inhibit = new Setting<Boolean>("Inhibit", false);
    public final Setting<Float> placeSpeed = new Setting<Float>("PlaceSpeed", Float.valueOf(20.0f), Float.valueOf(0.1f), Float.valueOf(20.0f));
    public final Setting<Float> placeRange = new Setting<Float>("PlaceRange", Float.valueOf(5.0f), Float.valueOf(1.0f), Float.valueOf(6.0f));
    public final Setting<Float> placeWallRange = new Setting<Float>("PlaceWallRange", Float.valueOf(3.0f), Float.valueOf(1.0f), Float.valueOf(6.0f));
    public final Setting<Boolean> raytrace = new Setting<Boolean>("Raytrace", false);
    public final Setting<Boolean> protocol = new Setting<Boolean>("Protocol", false);
    public final Setting<Float> targetRange = new Setting<Float>("TargetRange", Float.valueOf(9.0f), Float.valueOf(1.0f), Float.valueOf(12.0f));
    public final Setting<Boolean> armorBreaker = new Setting<Boolean>("ArmorBreaker", true);
    public final Setting<Integer> armorScale = new Setting<Integer>("ArmorScale", 15, 0, 40);
    public final Setting<Float> minDmg = new Setting<Float>("MinDmg", Float.valueOf(8.0f), Float.valueOf(0.1f), Float.valueOf(12.0f));
    public final Setting<Float> maxSelfDamage = new Setting<Float>("MaxSelfDamage", Float.valueOf(6.0f), Float.valueOf(0.0f), Float.valueOf(36.0f));
    public final Setting<Float> lethalMultiplier = new Setting<Float>("LethalMultiplier", Float.valueOf(1.5f), Float.valueOf(0.1f), Float.valueOf(5.0f));
    public final Setting<SwapMode> swap = new Setting<SwapMode>("Swap", SwapMode.SILENT);
    public final Setting<Float> swapDelay = new Setting<Float>("SwapDelay", Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(5.0f));
    public final Setting<Integer> extrapolation = new Setting<Integer>("Extrapolation", 10, 0, 100);
    public final Setting<Boolean> renderAll = new Setting<Boolean>("RenderAll", false);

    public FutureAutoCrystal() {
        super("AutoCrystal", "Automatically places and attacks end crystals.", Module.Category.COMBATZ, true, false, false);
        this.crystalPlacedTimer = new Timer();
        this.crystalPlacements = new LinkedList<Long>();
        this.crystalBreaks = new LinkedList<Long>();
        this.msSinceLastActionTimer = new Timer();
        this.register(this.multiTask);
        this.register(this.whileBreaking);
        this.register(this.rotate);
        this.register(this.yawStep);
        this.register(this.yawStepThreshold);
        this.register(this.swing);
        this.register(this.blockDestruction);
        this.register(this.breakSpeed);
        this.register(this.attackDelay);
        this.register(this.ticksExisted);
        this.register(this.breakRange);
        this.register(this.breakWallRange);
        this.register(this.boost);
        this.register(this.inhibit);
        this.register(this.placeSpeed);
        this.register(this.placeRange);
        this.register(this.placeWallRange);
        this.register(this.raytrace);
        this.register(this.protocol);
        this.register(this.targetRange);
        this.register(this.armorBreaker);
        this.register(this.armorScale);
        this.register(this.minDmg);
        this.register(this.maxSelfDamage);
        this.register(this.lethalMultiplier);
        this.register(this.swap);
        this.register(this.swapDelay);
        this.register(this.extrapolation);
        this.register(this.renderAll);
    }

    @SubscribeEvent
    public void onPacketSend(PacketEvent.Send event) {
        CPacketUseEntity useEntityPacket;
        long currentTime = System.currentTimeMillis();
        if (event.getPacket() instanceof CPacketPlayerTryUseItemOnBlock) {
            CPacketPlayerTryUseItemOnBlock placePacket = (CPacketPlayerTryUseItemOnBlock)event.getPacket();
            if (this.isHoldingCrystal()) {
                this.crystalPlacements.add(currentTime);
                this.crystalPlacedTimer.reset();
                this.actionPerformed = true;
            }
        } else if (event.getPacket() instanceof CPacketUseEntity && (useEntityPacket = (CPacketUseEntity)event.getPacket()).getEntityFromWorld((World)FutureAutoCrystal.mc.world) instanceof EntityPlayer) {
            this.actionPerformed = true;
        }
        this.cleanUpQueue(this.crystalPlacements, currentTime);
        this.cleanUpQueue(this.crystalBreaks, currentTime);
    }

    @Override
    public void onUpdate() {
        long currentTime = System.currentTimeMillis();
        if (this.actionPerformed) {
            this.lastActionTime = currentTime;
        }
        if (this.msSinceLastActionTimer.passed(500L)) {
            if (this.actionPerformed) {
                this.msSinceLastAction = currentTime - this.lastActionTime;
            }
            this.msSinceLastActionTimer.reset();
        }
        this.cleanUpQueue(this.crystalPlacements, currentTime);
        this.cleanUpQueue(this.crystalBreaks, currentTime);
    }

    @Override
    public String getDisplayInfo() {
        EntityPlayer nearestPlayer = this.getNearestPlayer(6.0);
        if (nearestPlayer == null) {
            return String.format("%d, No Target, 0.0", Math.round((double)this.crystalPlacements.size() / 1.0 / 2.1));
        }
        double crystalsPerSecond = (double)this.crystalPlacements.size() / 1.0;
        this.cleanUpQueue(this.crystalPlacements, System.currentTimeMillis());
        long roundedCrystalsPerSecond = Math.round(crystalsPerSecond /= 2.0);
        String playerName = this.getDisplayName(nearestPlayer);
        if (playerName == null) {
            playerName = "No Target";
        }
        double distance = FutureAutoCrystal.mc.player.getDistance((Entity)nearestPlayer);
        return String.format("%d, %s, %.1f", roundedCrystalsPerSecond, playerName, distance);
    }

    private String getDisplayName(EntityPlayer player) {
        if (Vonware.friendManager.isFriend(player)) {
            return null;
        }
        return player.getName();
    }

    private EntityPlayer getNearestPlayer(double range) {
        EntityPlayer nearestPlayer = null;
        double nearestDistance = range;
        boolean friendInRange = false;
        for (EntityPlayer player : FutureAutoCrystal.mc.world.playerEntities) {
            if (player == FutureAutoCrystal.mc.player) continue;
            double distance = FutureAutoCrystal.mc.player.getDistance((Entity)player);
            if (Vonware.friendManager.isFriend(player)) {
                if (distance >= nearestDistance) continue;
                friendInRange = true;
                continue;
            }
            if (distance >= nearestDistance) continue;
            nearestDistance = distance;
            nearestPlayer = player;
        }
        return friendInRange && nearestPlayer == null ? null : nearestPlayer;
    }

    private boolean isHoldingCrystal() {
        return FutureAutoCrystal.mc.player.getHeldItemMainhand().getItem() == Items.END_CRYSTAL || FutureAutoCrystal.mc.player.getHeldItemOffhand().getItem() == Items.END_CRYSTAL;
    }

    private void cleanUpQueue(Queue<Long> queue, long currentTime) {
        while (!queue.isEmpty() && currentTime - queue.peek() > 1000L) {
            queue.poll();
        }
    }

    public void onCrystalBreak() {
        this.crystalBreaks.add(System.currentTimeMillis());
    }

    public static enum SwapMode {
        NONE,
        SILENT,
        NORMAL;

    }

    public static enum YawStepMode {
        OFF,
        SEMI,
        FULL;

    }
}
