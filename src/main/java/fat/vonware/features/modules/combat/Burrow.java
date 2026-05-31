package fat.vonware.features.modules.combat;

import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.NCPUtil;
import fat.vonware.util.RotationUtil;
import fat.vonware.util.Timer;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Burrow
extends Module {
    public Setting<Boolean> antiWeakness = new Setting<Boolean>("Anti Weakness", true);
    public Setting<Boolean> rotate = new Setting<Boolean>("Rotate", true);
    public Setting<Mode> mode = new Setting<Mode>("Mode", Mode.BOTH);
    public Setting<Float> timer = new Setting<Float>("Timer", Float.valueOf(8.0f), Float.valueOf(1.0f), Float.valueOf(8.0f));
    public Setting<Boolean> breakCrystal = new Setting<Boolean>("Break Crystal", true);
    public Setting<Boolean> autoCenter = new Setting<Boolean>("Auto Center", false);
    public Setting<Integer> timeoutTicks = new Setting<Integer>("Timeout Ticks", 10, 0, 100);
    public Setting<Boolean> autoDisable = new Setting<Boolean>("Auto Disable", true);
    private Map<Type, Float> events = new HashMap<Type, Float>();
    private Timer timerval = new Timer();
    public long velocityTime;
    public int ticksEnabled;

    public Burrow() {
        super("Burrow", "burrow but burrow", Module.Category.COMBAT, true, false, false);
        this.register(this.mode);
        this.register(this.timer);
        this.register(this.breakCrystal);
        this.register(this.autoCenter);
        this.register(this.timeoutTicks);
        this.register(this.autoDisable);
        this.register(this.rotate);
        this.register(this.antiWeakness);
    }

    @Override
    public void onEnable() {
        if (Burrow.mc.player == null || Burrow.mc.world == null || !Burrow.mc.player.onGround || Burrow.mc.player.posY - Burrow.mc.player.prevPosY > (double)0.01f || !this.canPlace(new BlockPos(Burrow.mc.player.getPositionVector()))) {
            Burrow.mc.timer.tickLength = 50.0f;
            return;
        }
        if (this.autoCenter.getValue().booleanValue()) {
            double base;
            double x = Math.floor(Burrow.mc.player.posX) + 0.5 - Burrow.mc.player.posX;
            double z = Math.floor(Burrow.mc.player.posZ) + 0.5 - Burrow.mc.player.posZ;
            double speed = Math.hypot(x, z);
            double d = base = Burrow.mc.player.isSneaking() ? (double)0.057f : (double)0.287f;
            if (speed > base) {
                x *= base / speed;
                z *= base / speed;
            }
            Burrow.mc.player.motionX = x;
            Burrow.mc.player.motionZ = z;
        }
        Burrow.mc.timer.tickLength = 50.0f / this.timer.getValue().floatValue();
        this.ticksEnabled = 0;
    }

    @Override
    public void onDisable() {
        Burrow.mc.timer.tickLength = 50.0f;
        this.ticksEnabled = 0;
    }

    @Override
    public void onUpdate() {
        if (Burrow.mc.player == null || Burrow.mc.world == null || !Burrow.mc.player.onGround || Burrow.mc.player.posY - Burrow.mc.player.prevPosY > (double)0.01f || !this.canPlace(new BlockPos(Burrow.mc.player.getPositionVector()))) {
            Burrow.mc.timer.tickLength = 50.0f;
            return;
        }
        ++this.ticksEnabled;
        if (this.ticksEnabled >= this.timeoutTicks.getValue()) {
            Burrow.mc.timer.tickLength = 50.0f;
            this.disable();
        }
        BlockPos pos = new BlockPos(Burrow.mc.player.getPositionVector());
        Block blockToUse = null;
        switch (this.mode.getValue()) {
            case OBSIDIAN: {
                blockToUse = Blocks.OBSIDIAN;
                break;
            }
            case ENDER_CHEST: {
                blockToUse = Blocks.ENDER_CHEST;
                break;
            }
            case BOTH: {
                if (InventoryUtil.findHotbarBlock(Blocks.OBSIDIAN) != -1) {
                    blockToUse = Blocks.OBSIDIAN;
                    break;
                }
                if (InventoryUtil.findHotbarBlock(Blocks.ENDER_CHEST) != -1) {
                    blockToUse = Blocks.ENDER_CHEST;
                    break;
                }
                if (InventoryUtil.findHotbarBlock((Block)Blocks.PISTON) == -1) break;
                blockToUse = Blocks.PISTON;
            }
        }
        if (this.antiWeakness.getValue().booleanValue() && Burrow.mc.player.isPotionActive(MobEffects.WEAKNESS)) {
            List<Entity> nearbyEntities = Burrow.mc.world.getEntitiesWithinAABB(Entity.class, Burrow.mc.player.getEntityBoundingBox().grow(5.0));
            for (Entity entity : nearbyEntities) {
                if (!(entity instanceof EntityEnderCrystal)) continue;
                int originalSlot = Burrow.mc.player.inventory.currentItem;
                int swordSlot = InventoryUtil.getItemFromHotbar(Items.DIAMOND_SWORD);
                if (swordSlot == -1) continue;
                NCPUtil.switchTo(swordSlot);
                Burrow.mc.playerController.attackEntity((EntityPlayer)Burrow.mc.player, entity);
                NCPUtil.switchTo(originalSlot);
            }
        }
        if (blockToUse != null && InventoryUtil.findHotbarBlock(blockToUse) != -1) {
            if (this.breakCrystal.getValue().booleanValue()) {
                this.breakCrystal(pos);
            }
            if (this.rotate.getValue().booleanValue()) {
                float[] rotations = RotationUtil.getRotations(pos);
                Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(rotations[0], rotations[1], Burrow.mc.player.onGround));
            }
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.PositionRotation(Burrow.mc.player.posX, Burrow.mc.player.posY + 0.42, Burrow.mc.player.posZ, Burrow.mc.player.rotationYaw, 90.0f, false));
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 0.75, Burrow.mc.player.posZ, false));
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 1.0, Burrow.mc.player.posZ, false));
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 1.17, Burrow.mc.player.posZ, false));
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 1.17, Burrow.mc.player.posZ, false));
            int oldSlot = Burrow.mc.player.inventory.currentItem;
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(InventoryUtil.findHotbarBlock(blockToUse)));
            BlockUtil.placeBlock(pos, EnumHand.MAIN_HAND, false, true, true);
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(oldSlot));
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 1.24, Burrow.mc.player.posZ, false));
            if (this.velocityTime > System.currentTimeMillis()) {
                Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 3.34, Burrow.mc.player.posZ, false));
                Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY - 1.0, Burrow.mc.player.posZ, false));
            } else {
                Burrow.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Position(Burrow.mc.player.posX, Burrow.mc.player.posY + 2.34, Burrow.mc.player.posZ, false));
            }
            if (this.autoDisable.getValue().booleanValue()) {
                this.disable();
            }
        }
        this.timerval.reset();
        this.events.clear();
    }

    @SubscribeEvent
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof SPacketExplosion && ((SPacketExplosion)event.getPacket()).posY > 2.0 && this.velocityTime <= System.currentTimeMillis()) {
            this.velocityTime = System.currentTimeMillis() + 3000L;
        }
    }

    public void breakCrystal(BlockPos pos) {
        for (Entity entity : Burrow.mc.world.loadedEntityList) {
            if (!(entity instanceof EntityEnderCrystal) || !entity.getEntityBoundingBox().intersects(new AxisAlignedBB(pos))) continue;
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketUseEntity(entity));
            Burrow.mc.player.connection.sendPacket((Packet)new CPacketAnimation(EnumHand.MAIN_HAND));
            break;
        }
    }

    public boolean canPlace(BlockPos pos) {
        return Math.abs(Burrow.mc.player.posX - (double)((float)pos.getX() + 0.5f)) < (double)0.79f && Math.abs(Burrow.mc.player.posZ - (double)((float)pos.getZ() + 0.5f)) < (double)0.79f && Burrow.mc.world.getBlockState(pos).getMaterial().isReplaceable() && !Burrow.mc.world.getBlockState(pos.down()).getMaterial().isReplaceable() && Burrow.mc.world.getBlockState(pos.up().up()).getCollisionBoundingBox((IBlockAccess)Burrow.mc.world, pos.up().up()) == null;
    }

    public static enum Mode {
        OBSIDIAN,
        ENDER_CHEST,
        BOTH;

    }
}
