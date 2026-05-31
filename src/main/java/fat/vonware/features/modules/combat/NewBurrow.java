package fat.vonware.features.modules.combat;

import com.google.common.collect.Sets;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.Timer;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class NewBurrow
extends Module {
    public Setting<Float> vClip = new Setting<Float>("V-Clip", Float.valueOf(-9.0f), Float.valueOf(-256.0f), Float.valueOf(256.0f));
    public Setting<Float> minDown = new Setting<Float>("Min-Down", Float.valueOf(3.0f), Float.valueOf(0.0f), Float.valueOf(1337.0f));
    public Setting<Float> maxDown = new Setting<Float>("Max-Down", Float.valueOf(10.0f), Float.valueOf(0.0f), Float.valueOf(1337.0f));
    public Setting<Float> minUp = new Setting<Float>("Min-Up", Float.valueOf(3.0f), Float.valueOf(0.0f), Float.valueOf(1337.0f));
    public Setting<Float> maxUp = new Setting<Float>("Max-Up", Float.valueOf(10.0f), Float.valueOf(0.0f), Float.valueOf(1337.0f));
    public Setting<Float> scaleFactor = new Setting<Float>("Scale-Factor", Float.valueOf(1.0f), Float.valueOf(0.1f), Float.valueOf(10.0f));
    public Setting<Integer> scaleDelay = new Setting<Integer>("Scale-Delay", 250, 0, 1000);
    public Setting<Integer> cooldown = new Setting<Integer>("Cooldown", 500, 0, 500);
    public Setting<Integer> delay = new Setting<Integer>("Delay", 100, 0, 1000);
    public Setting<Boolean> scaleDown = new Setting<Boolean>("Scale-Down", false);
    public Setting<Boolean> scaleVelocity = new Setting<Boolean>("Scale-Velocity", false);
    public Setting<Boolean> scaleExplosion = new Setting<Boolean>("Scale-Explosion", false);
    public Setting<Boolean> attackBefore = new Setting<Boolean>("Attack-Before", false);
    public Setting<Boolean> antiWeakness = new Setting<Boolean>("AntiWeakness", false);
    public Setting<Boolean> attack = new Setting<Boolean>("Attack", false);
    public Setting<Boolean> deltaY = new Setting<Boolean>("Delta-Y", true);
    public Setting<Boolean> placeDisable = new Setting<Boolean>("PlaceDisable", false);
    public Setting<Boolean> wait = new Setting<Boolean>("Wait", true);
    public Setting<Boolean> highBlock = new Setting<Boolean>("HighBlock", false);
    public Setting<Boolean> evade = new Setting<Boolean>("Evade", false);
    public Setting<Boolean> noVoid = new Setting<Boolean>("NoVoid", false);
    public Setting<Boolean> conflict = new Setting<Boolean>("Conflict", true);
    public Setting<Boolean> onGround = new Setting<Boolean>("OnGround", true);
    public Setting<Boolean> allowUp = new Setting<Boolean>("Allow-Up", false);
    public Setting<Boolean> beacon = new Setting<Boolean>("Beacon", false);
    public Setting<Boolean> echest = new Setting<Boolean>("E-Chest", false);
    public Setting<Boolean> anvil = new Setting<Boolean>("Anvil", false);
    public Setting<Boolean> rotate = new Setting<Boolean>("Rotate", true);
    public Setting<Boolean> discrete = new Setting<Boolean>("Discrete", true);
    public Setting<Boolean> air = new Setting<Boolean>("Air", false);
    public Setting<Boolean> fallback = new Setting<Boolean>("Fallback", true);
    public Setting<Boolean> skipZero = new Setting<Boolean>("SkipZero", true);
    private final Setting<OffsetMode> offsetMode = new Setting<OffsetMode>("Mode", OffsetMode.Smart);
    protected final Timer scaleTimer = new Timer();
    protected final Timer timer = new Timer();
    protected double motionY;
    protected BlockPos startPos;
    private volatile double last_x;
    private volatile double last_y;
    private volatile double last_z;
    public static final Set<Block> BAD_BLOCKS = Sets.newHashSet(Blocks.ENDER_CHEST, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.CRAFTING_TABLE, Blocks.ANVIL, Blocks.BREWING_STAND, Blocks.HOPPER, Blocks.DROPPER, Blocks.DISPENSER, Blocks.TRAPDOOR, Blocks.ENCHANTING_TABLE);
    public static final Set<Block> SHULKERS = Sets.newHashSet(Blocks.WHITE_SHULKER_BOX, Blocks.ORANGE_SHULKER_BOX, Blocks.MAGENTA_SHULKER_BOX, Blocks.LIGHT_BLUE_SHULKER_BOX, Blocks.YELLOW_SHULKER_BOX, Blocks.LIME_SHULKER_BOX, Blocks.PINK_SHULKER_BOX, Blocks.GRAY_SHULKER_BOX, Blocks.SILVER_SHULKER_BOX, Blocks.CYAN_SHULKER_BOX, Blocks.PURPLE_SHULKER_BOX, Blocks.BLUE_SHULKER_BOX, Blocks.BROWN_SHULKER_BOX, Blocks.GREEN_SHULKER_BOX, Blocks.RED_SHULKER_BOX, Blocks.BLACK_SHULKER_BOX);

    public NewBurrow() {
        super("3arthBurrow", "", Module.Category.COMBAT, true, false, false);
        this.register(this.vClip);
        this.register(this.minDown);
        this.register(this.maxDown);
        this.register(this.minUp);
        this.register(this.maxUp);
        this.register(this.scaleFactor);
        this.register(this.scaleDelay);
        this.register(this.cooldown);
        this.register(this.delay);
        this.register(this.scaleDown);
        this.register(this.scaleVelocity);
        this.register(this.scaleExplosion);
        this.register(this.attackBefore);
        this.register(this.antiWeakness);
        this.register(this.attack);
        this.register(this.deltaY);
        this.register(this.placeDisable);
        this.register(this.wait);
        this.register(this.highBlock);
        this.register(this.evade);
        this.register(this.noVoid);
        this.register(this.conflict);
        this.register(this.onGround);
        this.register(this.allowUp);
        this.register(this.beacon);
        this.register(this.echest);
        this.register(this.anvil);
        this.register(this.rotate);
        this.register(this.discrete);
        this.register(this.air);
        this.register(this.fallback);
        this.register(this.skipZero);
        this.register(this.offsetMode);
    }

    @Override
    public void onEnable() {
        this.timer.reset();
        if (NewBurrow.mc.world == null || NewBurrow.mc.player == null) {
            return;
        }
        this.startPos = this.getPlayerPos();
    }

    protected void attack(Packet<?> attacking, int slot) {
        if (slot != -1) {
            NewBurrow.switchToHotbarSlot(slot, true);
        }
        NewBurrow.send(attacking);
        this.swing(EnumHand.MAIN_HAND);
    }

    public static void send(Packet<?> packet) {
        NetHandlerPlayClient connection = mc.getConnection();
        if (connection != null) {
            connection.sendPacket(packet);
        }
    }

    public void swing(EnumHand hand) {
        NewBurrow.swingPacket(hand);
    }

    public static void swingPacket(EnumHand hand) {
        Objects.requireNonNull(mc.getConnection()).sendPacket((Packet)new CPacketAnimation(hand));
    }

    public static void switchToHotbarSlot(int slot, boolean silent) {
        if (NewBurrow.mc.player.inventory.currentItem == slot || slot < 0) {
            return;
        }
        if (silent) {
            NewBurrow.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            NewBurrow.mc.playerController.updateController();
        } else {
            NewBurrow.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            NewBurrow.mc.player.inventory.currentItem = slot;
            NewBurrow.mc.playerController.updateController();
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getStage() != 0) {
            return;
        }
        if (event.getPacket() instanceof SPacketExplosion && this.scaleExplosion.getValue().booleanValue()) {
            this.motionY = ((SPacketExplosion)event.getPacket()).getMotionY();
            this.scaleTimer.reset();
        }
        if (event.getPacket() instanceof SPacketExplosion) {
            if (this.scaleVelocity.getValue().booleanValue()) {
                return;
            }
            EntityPlayerSP playerSP = NewBurrow.mc.player;
            if (playerSP != null) {
                this.motionY = (double)((SPacketExplosion)event.getPacket()).getMotionY() / 8000.0;
                this.scaleTimer.reset();
            }
        }
        if (event.getPacket() instanceof SPacketPlayerPosLook) {
            SPacketPlayerPosLook packet = (SPacketPlayerPosLook)event.getPacket();
            double x = packet.getX();
            double y = packet.getY();
            double z = packet.getZ();
            if (packet.getFlags().contains(SPacketPlayerPosLook.EnumFlags.X)) {
                x += NewBurrow.mc.player.posX;
            }
            if (packet.getFlags().contains(SPacketPlayerPosLook.EnumFlags.Y)) {
                y += NewBurrow.mc.player.posY;
            }
            if (packet.getFlags().contains(SPacketPlayerPosLook.EnumFlags.Z)) {
                z += NewBurrow.mc.player.posZ;
            }
            this.last_x = MathHelper.clamp((double)x, (double)-3.0E7, (double)3.0E7);
            this.last_y = y;
            this.last_z = MathHelper.clamp((double)z, (double)-3.0E7, (double)3.0E7);
        }
    }

    @Override
    public void onUpdate() {
        int slot;
        BlockPos upUp;
        IBlockState upState;
        BlockPos currentPos;
        if (this.wait.getValue().booleanValue() && !(currentPos = this.getPlayerPos()).equals((Object)this.startPos)) {
            this.disable();
            return;
        }
        if (this.isInsideBlock()) {
            return;
        }
        EntityPlayerSP rEntity = NewBurrow.mc.player;
        BlockPos pos = NewBurrow.getPosition((Entity)rEntity);
        if (!NewBurrow.mc.world.getBlockState(pos).getMaterial().isReplaceable()) {
            if (!this.wait.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        BlockPos posHead = NewBurrow.getPosition((Entity)rEntity).up().up();
        if (!NewBurrow.mc.world.getBlockState(posHead).getMaterial().isReplaceable() && this.wait.getValue().booleanValue()) {
            return;
        }
        Packet<?> attacking = null;
        boolean crystals = false;
        float currentDmg = Float.MAX_VALUE;
        for (Entity entity : NewBurrow.mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos))) {
            if (entity == null || NewBurrow.mc.player.equals((Object)entity) || !entity.preventEntitySpawning) continue;
            if (entity instanceof EntityEnderCrystal && this.attack.getValue().booleanValue()) {
                EntityUtil.attackEntity(entity, true, true);
                crystals = true;
                continue;
            }
            if (!this.wait.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        int weaknessSlot = -1;
        if (crystals) {
            if (attacking == null) {
                if (!this.wait.getValue().booleanValue()) {
                    this.disable();
                }
                return;
            }
            if (!(NewBurrow.canBreakWeakness(true) || this.antiWeakness.getValue().booleanValue() && this.cooldown.getValue() == 0 && (weaknessSlot = NewBurrow.findAntiWeakness()) != -1)) {
                if (!this.wait.getValue().booleanValue()) {
                    this.disable();
                }
                return;
            }
        }
        if (!this.allowUp.getValue().booleanValue() && (upState = NewBurrow.mc.world.getBlockState(upUp = pos.up(2))).getMaterial().blocksMovement()) {
            if (!this.wait.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        int n = this.anvil.getValue() != false ? InventoryUtil.findHotbarBlock(Blocks.ANVIL) : (this.beacon.getValue() != false ? InventoryUtil.findHotbarBlock((Block)Blocks.BEACON) : (slot = this.echest.getValue() != false || NewBurrow.mc.world.getBlockState(pos.down()).getBlock() == Blocks.ENDER_CHEST ? InventoryUtil.findHotbarBlock(Blocks.ENDER_CHEST) : InventoryUtil.findHotbarBlock(BlockObsidian.class)));
        if (slot == -1) {
            Command.sendMessage("No Block found!");
            return;
        }
        EnumFacing f = BlockUtil.getFacing(pos);
        if (f == null) {
            if (!this.wait.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        double y = this.applyScale(this.getY((Entity)rEntity, this.offsetMode.getValue()));
        if (Double.isNaN(y)) {
            return;
        }
        BlockPos on = pos.offset(f);
        float[] r = NewBurrow.getRotations(on, f.getOpposite(), (Entity)rEntity);
        RayTraceResult result = NewBurrow.getRayTraceResultWithEntity(r[0], r[1], (Entity)rEntity);
        float[] vec = NewBurrow.hitVecToPlaceVec(on, result.hitVec);
        boolean sneaking = !NewBurrow.shouldSneak(on, true);
        EntityPlayerSP finalREntity = rEntity;
        int finalWeaknessSlot = weaknessSlot;
        Packet<?> finalAttacking = attacking;
        if (this.singlePlayerCheck(pos)) {
            if (!this.wait.getValue().booleanValue() || this.placeDisable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        int lastSlot = NewBurrow.mc.player.inventory.currentItem;
        if (this.attackBefore.getValue().booleanValue() && finalAttacking != null) {
            this.attack(finalAttacking, finalWeaknessSlot);
        }
        if (this.conflict.getValue().booleanValue() || this.rotate.getValue().booleanValue()) {
            if (this.rotate.getValue().booleanValue()) {
                if (finalREntity.getPositionVector().equals((Object)this.getVec())) {
                    NewBurrow.doRotation(r[0], r[1], true);
                } else {
                    NewBurrow.doPosRot(finalREntity.posX, finalREntity.posY, finalREntity.posZ, r[0], r[1], true);
                }
            } else {
                NewBurrow.doPosition(finalREntity.posX, finalREntity.posY, finalREntity.posZ, true);
            }
        }
        NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 0.42, this.onGround.getValue());
        NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 0.75, this.onGround.getValue());
        NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 1.01, this.onGround.getValue());
        NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 1.16, this.onGround.getValue());
        InventoryUtil.switchToHotbarSlot(slot, false);
        if (!sneaking) {
            NewBurrow.mc.player.connection.sendPacket((Packet)new CPacketEntityAction((Entity)NewBurrow.mc.player, CPacketEntityAction.Action.START_SNEAKING));
        }
        NewBurrow.place(on, f.getOpposite(), slot, vec[0], vec[1], vec[2]);
        if (this.highBlock.getValue().booleanValue()) {
            NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 1.67, this.onGround.getValue());
            NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 2.01, this.onGround.getValue());
            NewBurrow.doY((Entity)finalREntity, finalREntity.posY + 2.42, this.onGround.getValue());
            BlockPos highPos = pos.up();
            EnumFacing face = EnumFacing.DOWN;
            NewBurrow.place(highPos.offset(face), face.getOpposite(), slot, vec[0], vec[1], vec[2]);
        }
        NewBurrow.swing(slot);
        InventoryUtil.switchToHotbarSlot(lastSlot, false);
        if (!sneaking) {
            NewBurrow.mc.player.connection.sendPacket((Packet)new CPacketEntityAction((Entity)NewBurrow.mc.player, CPacketEntityAction.Action.STOP_SNEAKING));
        }
        NewBurrow.doY((Entity)rEntity, y, false);
        this.timer.reset();
        if (!this.wait.getValue().booleanValue() || this.placeDisable.getValue().booleanValue()) {
            this.disable();
        }
    }

    public static void swing(int slot) {
        NewBurrow.mc.player.connection.sendPacket((Packet)new CPacketAnimation(NewBurrow.getHand(slot)));
    }

    public Vec3d getVec() {
        return new Vec3d(this.last_x, this.last_y, this.last_z);
    }

    public static float[] getRotations(BlockPos pos, EnumFacing facing, Entity from) {
        return NewBurrow.getRotations(pos, facing, from, (IBlockAccess)NewBurrow.mc.world, NewBurrow.mc.world.getBlockState(pos));
    }

    public static float[] getRotations(BlockPos pos, EnumFacing facing, Entity from, IBlockAccess world, IBlockState state) {
        AxisAlignedBB bb = state.getBoundingBox(world, pos);
        double x = (double)pos.getX() + (bb.minX + bb.maxX) / 2.0;
        double y = (double)pos.getY() + (bb.minY + bb.maxY) / 2.0;
        double z = (double)pos.getZ() + (bb.minZ + bb.maxZ) / 2.0;
        if (facing != null) {
            x += (double)facing.getDirectionVec().getX() * ((bb.minX + bb.maxX) / 2.0);
            y += (double)facing.getDirectionVec().getY() * ((bb.minY + bb.maxY) / 2.0);
            z += (double)facing.getDirectionVec().getZ() * ((bb.minZ + bb.maxZ) / 2.0);
        }
        return NewBurrow.getRotations(x, y, z, from);
    }

    public static float[] getRotations(double x, double y, double z, Entity f) {
        return NewBurrow.getRotations(x, y, z, f.posX, f.posY, f.posZ, f.getEyeHeight());
    }

    public static float[] getRotations(double x, double y, double z, double fromX, double fromY, double fromZ, float fromHeight) {
        double xDiff = x - fromX;
        double yDiff = y - (fromY + (double)fromHeight);
        double zDiff = z - fromZ;
        double dist = MathHelper.sqrt((double)(xDiff * xDiff + zDiff * zDiff));
        float yaw = (float)(Math.atan2(zDiff, xDiff) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float)(-(Math.atan2(yDiff, dist) * 180.0 / Math.PI));
        float prevYaw = NewBurrow.mc.player.rotationYaw;
        float diff = yaw - prevYaw;
        if (diff < -180.0f || diff > 180.0f) {
            float round = Math.round(Math.abs(diff / 360.0f));
            diff = diff < 0.0f ? diff + 360.0f * round : diff - 360.0f * round;
        }
        return new float[]{prevYaw + diff, pitch};
    }

    public static void doRotation(float yaw, float pitch, boolean onGround) {
        NewBurrow.mc.player.connection.sendPacket((Packet)NewBurrow.rotation(yaw, pitch, onGround));
    }

    public static CPacketPlayer rotation(float yaw, float pitch, boolean onGround) {
        return new CPacketPlayer.Rotation(yaw, pitch, onGround);
    }

    protected double getY(Entity entity, OffsetMode mode) {
        if (mode == OffsetMode.Constant) {
            double y = entity.posY + (double)this.vClip.getValue().floatValue();
            if (this.evade.getValue().booleanValue() && Math.abs(y) < 1.0) {
                y = -1.0;
            }
            return y;
        }
        double d = this.getY(entity, this.minDown.getValue().floatValue(), this.maxDown.getValue().floatValue(), true);
        if (Double.isNaN(d) && Double.isNaN(d = this.getY(entity, -this.minUp.getValue().floatValue(), -this.maxUp.getValue().floatValue(), false)) && this.fallback.getValue().booleanValue()) {
            return this.getY(entity, OffsetMode.Constant);
        }
        return d;
    }

    public static void doY(Entity entity, double y, boolean onGround) {
        NewBurrow.doPosition(entity.posX, y, entity.posZ, onGround);
    }

    public static void doPosition(double x, double y, double z, boolean onGround) {
        NewBurrow.mc.player.connection.sendPacket((Packet)NewBurrow.position(x, y, z, onGround));
    }

    public static CPacketPlayer position(double x, double y, double z) {
        return NewBurrow.position(x, y, z, NewBurrow.mc.player.onGround);
    }

    public static CPacketPlayer position(double x, double y, double z, boolean onGround) {
        return new CPacketPlayer.Position(x, y, z, onGround);
    }

    public static void doPosRot(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        NewBurrow.mc.player.connection.sendPacket((Packet)NewBurrow.positionRotation(x, y, z, yaw, pitch, onGround));
    }

    public static CPacketPlayer positionRotation(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        return new CPacketPlayer.PositionRotation(x, y, z, yaw, pitch, onGround);
    }

    public static void place(BlockPos on, EnumFacing facing, int slot, float x, float y, float z) {
        try {
            NewBurrow.place(on, facing, NewBurrow.getHand(slot), x, y, z);
        }
        catch (Exception e) {
            Command.sendMessage("Failed to place the block");
        }
    }

    public static EnumHand getHand(int slot) {
        return slot == -2 ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
    }

    public static void place(BlockPos on, EnumFacing facing, EnumHand hand, float x, float y, float z) {
        try {
            NewBurrow.mc.player.connection.sendPacket((Packet)new CPacketPlayerTryUseItemOnBlock(on, facing, hand, x, y, z));
        }
        catch (Exception exception) {
            Command.sendMessage("Failed to place the block");
        }
    }

    protected double getY(Entity entity, double min, double max, boolean add) {
        if (min > max && add || max > min && !add) {
            return Double.NaN;
        }
        double x = entity.posX;
        double y = entity.posY;
        double z = entity.posZ;
        boolean air = false;
        double lastOff = 0.0;
        BlockPos last = null;
        double off = min;
        while (add ? off < max : off > max) {
            BlockPos pos = new BlockPos(x, y - off, z);
            if (!this.noVoid.getValue().booleanValue() || pos.getY() >= 0) {
                if (this.skipZero.getValue().booleanValue() && Math.abs(y) < 1.0) {
                    air = false;
                    last = pos;
                    lastOff = y - off;
                } else {
                    IBlockState state = NewBurrow.mc.world.getBlockState(pos);
                    if (!this.air.getValue().booleanValue() && !state.getMaterial().blocksMovement() || state.getBlock() == Blocks.AIR) {
                        if (air) {
                            if (add) {
                                return this.discrete.getValue() != false ? (double)pos.getY() : y - off;
                            }
                            return this.discrete.getValue() != false ? (double)last.getY() : lastOff;
                        }
                        air = true;
                    } else {
                        air = false;
                    }
                    last = pos;
                    lastOff = y - off;
                }
            }
            off = add ? (off = off + 1.0) : (off = off - 1.0);
        }
        return Double.NaN;
    }

    protected double applyScale(double value) {
        if (value < NewBurrow.mc.player.posY && this.scaleDown.getValue() == false || this.scaleExplosion.getValue() == false && this.scaleVelocity.getValue() == false || this.scaleTimer.passedMs(this.scaleDelay.getValue().intValue()) || this.motionY == 0.0) {
            return value;
        }
        value = value < NewBurrow.mc.player.posY ? (value -= this.motionY * (double)this.scaleFactor.getValue().floatValue()) : (value += this.motionY * (double)this.scaleFactor.getValue().floatValue());
        return this.discrete.getValue() != false ? Math.floor(value) : value;
    }

    protected BlockPos getPlayerPos() {
        return this.deltaY.getValue() != false && Math.abs(NewBurrow.mc.player.motionY) > 0.1 ? new BlockPos((Entity)NewBurrow.mc.player) : NewBurrow.getPosition((Entity)NewBurrow.mc.player);
    }

    public static BlockPos getPosition(Entity entity) {
        return NewBurrow.getPosition(entity, 0.0);
    }

    public static BlockPos getPosition(Entity entity, double yOffset) {
        double y = entity.posY + yOffset;
        if (entity.posY - Math.floor(entity.posY) > 0.5) {
            y = Math.ceil(entity.posY);
        }
        return new BlockPos(entity.posX, y, entity.posZ);
    }

    protected boolean isInsideBlock() {
        double x = NewBurrow.mc.player.posX;
        double y = NewBurrow.mc.player.posY + 0.2;
        double z = NewBurrow.mc.player.posZ;
        return NewBurrow.mc.world.getBlockState(new BlockPos(x, y, z)).getMaterial().blocksMovement() || !NewBurrow.mc.player.collidedVertically;
    }

    protected boolean singlePlayerCheck(BlockPos pos) {
        if (mc.isSingleplayer()) {
            EntityPlayerMP player = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(NewBurrow.mc.player.getUniqueID());
            if (player == null) {
                this.disable();
                return true;
            }
            player.getEntityWorld().setBlockState(pos, this.echest.getValue() != false ? Blocks.ENDER_CHEST.getDefaultState() : Blocks.OBSIDIAN.getDefaultState());
            NewBurrow.mc.world.setBlockState(pos, this.echest.getValue() != false ? Blocks.ENDER_CHEST.getDefaultState() : Blocks.OBSIDIAN.getDefaultState());
            return true;
        }
        return false;
    }

    public static boolean canBreakWeakness(boolean checkStack) {
        if (!NewBurrow.mc.player.isPotionActive(MobEffects.WEAKNESS)) {
            return true;
        }
        int strengthAmp = 0;
        PotionEffect effect = NewBurrow.mc.player.getActivePotionEffect(MobEffects.STRENGTH);
        if (effect != null) {
            strengthAmp = effect.getAmplifier();
        }
        if (strengthAmp >= 1) {
            return true;
        }
        return checkStack && NewBurrow.canBreakWeakness(NewBurrow.mc.player.getHeldItemMainhand());
    }

    public static boolean canBreakWeakness(ItemStack stack) {
        return stack.getItem() instanceof ItemSword;
    }

    public static boolean shouldSneak(BlockPos pos, boolean manager) {
        return NewBurrow.shouldSneak(pos, (IBlockAccess)NewBurrow.mc.world, manager);
    }

    public static boolean shouldSneak(BlockPos pos, IBlockAccess provider, boolean manager) {
        return NewBurrow.shouldSneak(provider.getBlockState(pos).getBlock(), manager);
    }

    public static boolean shouldSneak(Block block, boolean manager) {
        if (manager && NewBurrow.mc.player.isSneaking()) {
            return false;
        }
        return BAD_BLOCKS.contains(block) || SHULKERS.contains(block);
    }

    public static float[] hitVecToPlaceVec(BlockPos pos, Vec3d hitVec) {
        float x = (float)(hitVec.x - (double)pos.getX());
        float y = (float)(hitVec.y - (double)pos.getY());
        float z = (float)(hitVec.z - (double)pos.getZ());
        return new float[]{x, y, z};
    }

    public static RayTraceResult getRayTraceResultWithEntity(float yaw, float pitch, Entity from) {
        return NewBurrow.getRayTraceResult(yaw, pitch, NewBurrow.mc.playerController.getBlockReachDistance(), from);
    }

    public static RayTraceResult getRayTraceResult(float yaw, float pitch, float d, Entity from) {
        Vec3d vec3d = NewBurrow.getEyePos(from);
        Vec3d lookVec = NewBurrow.getVec3d(yaw, pitch);
        Vec3d rotations = vec3d.add(lookVec.x * (double)d, lookVec.y * (double)d, lookVec.z * (double)d);
        return Optional.ofNullable(NewBurrow.mc.world.rayTraceBlocks(vec3d, rotations, false, false, false)).orElseGet(() -> new RayTraceResult(RayTraceResult.Type.MISS, new Vec3d(0.5, 1.0, 0.5), EnumFacing.UP, BlockPos.ORIGIN));
    }

    public static Vec3d getVec3d(float yaw, float pitch) {
        float vx = -MathHelper.sin((float)NewBurrow.rad(yaw)) * MathHelper.cos((float)NewBurrow.rad(pitch));
        float vz = MathHelper.cos((float)NewBurrow.rad(yaw)) * MathHelper.cos((float)NewBurrow.rad(pitch));
        float vy = -MathHelper.sin((float)NewBurrow.rad(pitch));
        return new Vec3d((double)vx, (double)vy, (double)vz);
    }

    public static float rad(float angle) {
        return (float)((double)angle * Math.PI / 180.0);
    }

    public static Vec3d getEyePos(Entity entity) {
        return new Vec3d(entity.posX, NewBurrow.getEyeHeight(entity), entity.posZ);
    }

    public static double getEyeHeight() {
        return NewBurrow.getEyeHeight((Entity)NewBurrow.mc.player);
    }

    public static double getEyeHeight(Entity entity) {
        return entity.posY + (double)entity.getEyeHeight();
    }

    public static int findAntiWeakness() {
        int slot = -1;
        for (int i = 8; i > -1; --i) {
            if (!NewBurrow.canBreakWeakness(NewBurrow.mc.player.inventory.getStackInSlot(i))) continue;
            slot = i;
            if (NewBurrow.mc.player.inventory.currentItem == i) break;
        }
        return slot;
    }

    public static enum OffsetMode {
        Constant,
        Smart;

    }
}
