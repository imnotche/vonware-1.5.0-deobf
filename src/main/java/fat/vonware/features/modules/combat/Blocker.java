package fat.vonware.features.modules.combat;

import fat.vonware.Vonware;
import fat.vonware.event.events.PacketEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.BlockPlaceModules.BlockPlaceUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.MathUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.network.play.server.SPacketBlockBreakAnim;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Blocker
extends Module {
    private final Setting<TimeMode> time = new Setting<TimeMode>("Time Mode", TimeMode.OnUpdate);
    private final Setting<Integer> bpt = new Setting<Integer>("Blocks Per Tick", 3, 0, 20);
    private final Setting<Boolean> self = new Setting<Boolean>("Self", false);
    private final Setting<Boolean> smart = new Setting<Boolean>("Smart", false);
    private final Setting<Boolean> breakCrystal = new Setting<Boolean>("Break Crystal", true);
    private final Setting<Boolean> rotate = new Setting<Boolean>("Rotate", true);
    private final Setting<Boolean> packet = new Setting<Boolean>("Packet", true);
    private final Setting<Boolean> swing = new Setting<Boolean>("Swing", true);
    private final Setting<Boolean> packetSwitch = new Setting<Boolean>("Packet Switch", false);
    private final Setting<Boolean> check = new Setting<Boolean>("Switch Check", true);
    private final Setting<Boolean> packetBreak = new Setting<Boolean>("Packet Break", false);
    private final Setting<Boolean> antiWeakness = new Setting<Boolean>("Anti Weakness", true);
    private final Setting<Boolean> silentSwitch = new Setting<Boolean>("Silent Switch", true);
    BlockPos breakPos;
    private int obsidian;
    private int placeID;
    int placed;

    public Blocker() {
        super("Blocker", "no city", Module.Category.COMBAT, true, false, false);
        this.register(this.time);
        this.register(this.bpt);
        this.register(this.self);
        this.register(this.smart);
        this.register(this.breakCrystal);
        this.register(this.rotate);
        this.register(this.packet);
        this.register(this.swing);
        this.register(this.packetSwitch);
        this.register(this.check);
        this.register(this.packetBreak);
        this.register(this.antiWeakness);
        this.register(this.silentSwitch);
        this.obsidian = -1;
    }

    @SubscribeEvent
    public void onPacketSend(PacketEvent.Send event) {
        CPacketPlayerDigging packet;
        if (Blocker.mc.world == null || Blocker.mc.player == null) {
            return;
        }
        if (!this.self.getValue().booleanValue()) {
            return;
        }
        if (event.getPacket() instanceof CPacketPlayerDigging && (packet = (CPacketPlayerDigging)event.getPacket()).getAction() == CPacketPlayerDigging.Action.START_DESTROY_BLOCK) {
            this.breakPos = packet.getPosition();
            BlockPos player = EntityUtil.getPlayerPos((EntityPlayer)Blocker.mc.player);
            if (this.breakPos.equals((Object)player.add(1, 0, 0))) {
                this.placeID = 1;
            } else if (this.breakPos.equals((Object)player.add(-1, 0, 0))) {
                this.placeID = 2;
            } else if (this.breakPos.equals((Object)player.add(0, 0, 1))) {
                this.placeID = 3;
            } else if (this.breakPos.equals((Object)player.add(0, 0, -1))) {
                this.placeID = 4;
            } else if (this.breakPos.equals((Object)player.add(2, 0, 0))) {
                this.placeID = 5;
            } else if (this.breakPos.equals((Object)player.add(-2, 0, 0))) {
                this.placeID = 6;
            } else if (this.breakPos.equals((Object)player.add(0, 0, 2))) {
                this.placeID = 7;
            } else if (this.breakPos.equals((Object)player.add(0, 0, -2))) {
                this.placeID = 8;
            } else if (this.breakPos.equals((Object)player.add(1, 1, 0))) {
                this.placeID = 9;
            } else if (this.breakPos.equals((Object)player.add(-1, 1, 0))) {
                this.placeID = 10;
            } else if (this.breakPos.equals((Object)player.add(0, 1, 1))) {
                this.placeID = 11;
            } else if (this.breakPos.equals((Object)player.add(0, 1, -1))) {
                this.placeID = 12;
            } else if (this.breakPos.equals((Object)player.add(1, 0, 1))) {
                this.placeID = 13;
            } else if (this.breakPos.equals((Object)player.add(1, 0, -1))) {
                this.placeID = 14;
            } else if (this.breakPos.equals((Object)player.add(-1, 0, 1))) {
                this.placeID = 15;
            } else if (this.breakPos.equals((Object)player.add(-1, 0, -1))) {
                this.placeID = 16;
            }
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketEvent.Receive event) {
        if (Blocker.mc.world == null || Blocker.mc.player == null) {
            return;
        }
        if (event.getPacket() instanceof SPacketBlockBreakAnim) {
            SPacketBlockBreakAnim packet = (SPacketBlockBreakAnim)event.getPacket();
            this.breakPos = packet.getPosition();
            BlockPos player = EntityUtil.getPlayerPos((EntityPlayer)Blocker.mc.player);
            if (this.breakPos.equals((Object)player.add(1, 0, 0))) {
                this.placeID = 1;
            } else if (this.breakPos.equals((Object)player.add(-1, 0, 0))) {
                this.placeID = 2;
            } else if (this.breakPos.equals((Object)player.add(0, 0, 1))) {
                this.placeID = 3;
            } else if (this.breakPos.equals((Object)player.add(0, 0, -1))) {
                this.placeID = 4;
            } else if (this.breakPos.equals((Object)player.add(2, 0, 0))) {
                this.placeID = 5;
            } else if (this.breakPos.equals((Object)player.add(-2, 0, 0))) {
                this.placeID = 6;
            } else if (this.breakPos.equals((Object)player.add(0, 0, 2))) {
                this.placeID = 7;
            } else if (this.breakPos.equals((Object)player.add(0, 0, -2))) {
                this.placeID = 8;
            } else if (this.breakPos.equals((Object)player.add(1, 1, 0))) {
                this.placeID = 9;
            } else if (this.breakPos.equals((Object)player.add(-1, 1, 0))) {
                this.placeID = 10;
            } else if (this.breakPos.equals((Object)player.add(0, 1, 1))) {
                this.placeID = 11;
            } else if (this.breakPos.equals((Object)player.add(0, 1, -1))) {
                this.placeID = 12;
            } else if (this.breakPos.equals((Object)player.add(1, 0, 1))) {
                this.placeID = 13;
            } else if (this.breakPos.equals((Object)player.add(1, 0, -1))) {
                this.placeID = 14;
            } else if (this.breakPos.equals((Object)player.add(-1, 0, 1))) {
                this.placeID = 15;
            } else if (this.breakPos.equals((Object)player.add(-1, 0, -1))) {
                this.placeID = 16;
            }
        }
    }

    private void switchTo(int slot) {
        if (!(slot <= -1 || slot >= 9 || this.check.getValue().booleanValue() && Blocker.mc.player.inventory.currentItem == slot)) {
            if (this.packetSwitch.getValue().booleanValue()) {
                Blocker.mc.player.connection.sendPacket((Packet)new CPacketHeldItemChange(slot));
            } else {
                Blocker.mc.player.inventory.currentItem = slot;
            }
            Blocker.mc.playerController.updateController();
        }
    }

    public static boolean noHard(Block block) {
        return block != Blocks.BEDROCK;
    }

    @Override
    public void onUpdate() {
        if (this.time.getValue() == TimeMode.OnUpdate) {
            this.antiCity();
        }
        this.placed = 0;
    }

    @Override
    public void onTick() {
        if (this.time.getValue() == TimeMode.Tick) {
            this.antiCity();
        }
    }

    public void fast() {
        if (this.time.getValue() == TimeMode.Fast) {
            this.antiCity();
        }
    }

    public void antiCity() {
        if (Blocker.mc.world == null || Blocker.mc.player == null || Blocker.mc.player.isDead) {
            return;
        }
        if (Vonware.speedManager.getPlayerSpeed((EntityPlayer)Blocker.mc.player) >= 15.0) {
            return;
        }
        this.obsidian = BlockPlaceUtil.findHotbarBlock(BlockObsidian.class);
        if (this.obsidian == -1) {
            return;
        }
        BlockPos pos = EntityUtil.getPlayerPos((EntityPlayer)Blocker.mc.player);
        pos = new BlockPos((double)pos.getX(), (double)pos.getY() + 0.2, (double)pos.getZ());
        if (this.breakPos != null) {
            if ((this.breakPos.equals((Object)pos.add(1, 0, 0)) || this.breakPos.equals((Object)pos.add(1, 1, 0))) && this.isAir(pos.add(1, 0, 0)) && this.isAir(pos.add(1, 1, 0))) {
                if (this.breakPos.equals((Object)pos.add(1, 0, 0))) {
                    this.perform(pos.add(1, 1, 0));
                } else {
                    this.perform(pos.add(1, 0, 0));
                }
            }
            if ((this.breakPos.equals((Object)pos.add(-1, 0, 0)) || this.breakPos.equals((Object)pos.add(-1, 1, 0))) && this.isAir(pos.add(-1, 0, 0)) && this.isAir(pos.add(-1, 1, 0))) {
                if (this.breakPos.equals((Object)pos.add(-1, 0, 0))) {
                    this.perform(pos.add(-1, 1, 0));
                } else {
                    this.perform(pos.add(-1, 0, 0));
                }
            }
            if ((this.breakPos.equals((Object)pos.add(0, 0, 1)) || this.breakPos.equals((Object)pos.add(0, 1, 1))) && this.isAir(pos.add(0, 0, 1)) && this.isAir(pos.add(0, 1, 1))) {
                if (this.breakPos.equals((Object)pos.add(0, 0, 1))) {
                    this.perform(pos.add(0, 1, 1));
                } else {
                    this.perform(pos.add(0, 0, 1));
                }
            }
            if ((this.breakPos.equals((Object)pos.add(0, 0, -1)) || this.breakPos.equals((Object)pos.add(0, 1, -1))) && this.isAir(pos.add(0, 0, -1)) && this.isAir(pos.add(0, 1, -1))) {
                if (this.breakPos.equals((Object)pos.add(0, 0, -1))) {
                    this.perform(pos.add(0, 1, -1));
                } else {
                    this.perform(pos.add(0, 0, -1));
                }
            }
        }
        if (Blocker.noHard(this.getBlock(pos.add(1, 0, 0)).getBlock())) {
            if (this.placeID == 1) {
                this.perform(pos.add(2, 0, 0));
                this.perform(pos.add(1, 0, 1));
                this.perform(pos.add(1, 0, -1));
                this.perform(pos.add(1, 1, 0));
                if (Blocker.EntityCheck(pos.add(2, 0, 0))) {
                    this.perform(pos.add(3, 0, 0));
                    this.perform(pos.add(3, 1, 0));
                }
            }
            if (this.placeID == 5) {
                this.perform(pos.add(1, 0, 0));
                this.perform(pos.add(2, 1, 0));
                this.perform(pos.add(3, 0, 0));
            }
            if (this.placeID == 9) {
                this.perform(pos.add(1, 0, 0));
                this.perform(pos.add(2, 1, 0));
            }
            if (this.placeID == 13 || this.placeID == 14) {
                this.perform(pos.add(1, 0, 0));
            }
        }
        if (Blocker.noHard(this.getBlock(pos.add(-1, 0, 0)).getBlock())) {
            if (this.placeID == 2) {
                this.perform(pos.add(-2, 0, 0));
                this.perform(pos.add(-1, 0, 1));
                this.perform(pos.add(-1, 0, -1));
                this.perform(pos.add(-1, 1, 0));
                if (Blocker.EntityCheck(pos.add(-2, 0, 0))) {
                    this.perform(pos.add(-3, 0, 0));
                    this.perform(pos.add(-3, 1, 0));
                }
            }
            if (this.placeID == 6) {
                this.perform(pos.add(-1, 0, 0));
                this.perform(pos.add(-2, 1, 0));
                this.perform(pos.add(-3, 0, 0));
            }
            if (this.placeID == 10) {
                this.perform(pos.add(-1, 0, 0));
                this.perform(pos.add(-2, 1, 0));
            }
            if (this.placeID == 15 || this.placeID == 16) {
                this.perform(pos.add(-1, 0, 0));
            }
        }
        if (Blocker.noHard(this.getBlock(pos.add(0, 0, 1)).getBlock())) {
            if (this.placeID == 3) {
                this.perform(pos.add(0, 0, 2));
                this.perform(pos.add(1, 0, 1));
                this.perform(pos.add(-1, 0, 1));
                this.perform(pos.add(0, 1, 1));
                if (Blocker.EntityCheck(pos.add(0, 0, 2))) {
                    this.perform(pos.add(0, 0, 3));
                    this.perform(pos.add(0, 1, 3));
                }
            }
            if (this.placeID == 7) {
                this.perform(pos.add(0, 0, 1));
                this.perform(pos.add(0, 1, 2));
                this.perform(pos.add(0, 0, 3));
            }
            if (this.placeID == 11) {
                this.perform(pos.add(0, 0, 1));
                this.perform(pos.add(0, 1, 2));
            }
            if (this.placeID == 13 || this.placeID == 15) {
                this.perform(pos.add(0, 0, 1));
            }
        }
        if (Blocker.noHard(this.getBlock(pos.add(0, 0, -1)).getBlock())) {
            if (this.placeID == 4) {
                this.perform(pos.add(0, 0, -2));
                this.perform(pos.add(1, 0, -1));
                this.perform(pos.add(-1, 0, -1));
                this.perform(pos.add(0, 1, -1));
                if (Blocker.EntityCheck(pos.add(0, 0, -2))) {
                    this.perform(pos.add(0, 0, -3));
                    this.perform(pos.add(0, 1, -3));
                }
            }
            if (this.placeID == 8) {
                this.perform(pos.add(0, 0, -1));
                this.perform(pos.add(0, 1, -2));
                this.perform(pos.add(0, 0, -3));
            }
            if (this.placeID == 12) {
                this.perform(pos.add(0, 0, -1));
                this.perform(pos.add(0, 1, -2));
            }
            if (this.placeID == 14 || this.placeID == 16) {
                this.perform(pos.add(0, 0, -1));
            }
        }
        this.placeID = 0;
    }

    public static boolean EntityCheck(BlockPos pos) {
        for (Entity entity : Blocker.mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos))) {
            if (entity instanceof EntityItem || entity instanceof EntityXPOrb || entity == null) continue;
            return true;
        }
        return false;
    }

    private IBlockState getBlock(BlockPos block) {
        if (block == null) {
            return null;
        }
        return Blocker.mc.world.getBlockState(block);
    }

    private void breakCrystal(Entity crystal) {
        if (crystal == null) {
            return;
        }
        int oldSlot = Blocker.mc.player.inventory.currentItem;
        if (this.antiWeakness.getValue().booleanValue() && Blocker.mc.player.isPotionActive(MobEffects.WEAKNESS)) {
            int newSlot = -1;
            for (int i = 0; i < 9; ++i) {
                ItemStack stack = Blocker.mc.player.inventory.getStackInSlot(i);
                if (stack == ItemStack.EMPTY) continue;
                if (stack.getItem() instanceof ItemSword) {
                    newSlot = i;
                    break;
                }
                if (!(stack.getItem() instanceof ItemTool)) continue;
                newSlot = i;
            }
            if (newSlot != -1) {
                this.switchTo(newSlot);
            }
        }
        if (!this.packetBreak.getValue().booleanValue()) {
            Blocker.breakCrystal(crystal, this.swing.getValue());
        } else {
            Blocker.breakCrystalPacket(crystal, this.swing.getValue());
        }
        if (this.silentSwitch.getValue().booleanValue()) {
            this.switchTo(oldSlot);
        }
    }

    public static void breakCrystal(Entity crystal, boolean swing) {
        Blocker.mc.playerController.attackEntity((EntityPlayer)Blocker.mc.player, crystal);
        if (swing) {
            Blocker.mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    public static void breakCrystalPacket(Entity crystal, boolean swing) {
        Blocker.mc.player.connection.sendPacket((Packet)new CPacketUseEntity(crystal));
        if (swing) {
            Blocker.mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    private boolean isPos2(BlockPos pos1, BlockPos pos2) {
        return pos1 != null && pos2 != null && pos1.getX() == pos2.getX() && pos1.getY() == pos2.getY() && pos1.getZ() == pos2.getZ();
    }

    private void perform(BlockPos pos) {
        if (this.placed >= this.bpt.getValue()) {
            return;
        }
        BlockPos instantPos = null;
        if (Blocker.PlayerCheck(pos) || !this.CanPlace(pos) || this.smart.getValue().booleanValue() && this.isPos2(pos, instantPos)) {
            return;
        }
        if (this.breakCrystal.getValue().booleanValue()) {
            for (Entity entity : Blocker.mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos))) {
                if (!(entity instanceof EntityEnderCrystal)) continue;
                this.breakCrystal(entity);
            }
        }
        int old = Blocker.mc.player.inventory.currentItem;
        this.switchTo(this.obsidian);
        BlockPlaceUtil.placeBlock(pos, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.swing.getValue());
        this.switchTo(old);
        ++this.placed;
    }

    public boolean CanPlace(BlockPos block) {
        for (EnumFacing face : EnumFacing.VALUES) {
            if (!Blocker.isReplaceable(block) || BlockPlaceUtil.airBlocks.contains(this.getBlock(block.offset(face))) || !(Blocker.mc.player.getDistanceSq(block) <= MathUtil.square(5.0))) continue;
            return true;
        }
        return false;
    }

    public static boolean isReplaceable(BlockPos pos) {
        return BlockPlaceUtil.getState(pos).getMaterial().isReplaceable();
    }

    private boolean isAir(BlockPos block) {
        return Blocker.mc.world.getBlockState(block).getBlock() == Blocks.AIR;
    }

    public static boolean PlayerCheck(BlockPos pos) {
        for (Entity entity : Blocker.mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos))) {
            if (!(entity instanceof EntityPlayer)) continue;
            return true;
        }
        return false;
    }

    public static enum TimeMode {
        Tick,
        OnUpdate,
        Fast;

    }
}
