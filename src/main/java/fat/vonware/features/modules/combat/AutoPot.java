package fat.vonware.features.modules.combat;

import com.google.common.collect.Sets;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.InventoryUtil;
import fat.vonware.util.Timer;
import java.util.Objects;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSplashPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AutoPot
extends Module {
    private static final Set<Block> BAD_BLOCKS = Sets.newHashSet(Blocks.AIR, Blocks.WATER, Blocks.LAVA, Blocks.PORTAL, Blocks.END_PORTAL);
    protected final Setting<Pages> pages = new Setting<Pages>("Page", Pages.Health);
    protected final Setting<Boolean> heal = new Setting<Boolean>("HealPot", true);
    protected final Setting<Integer> healthThreshold = new Setting<Integer>("HealthThreshold", 15, 1, 19);
    protected final Setting<Integer> healthDelay = new Setting<Integer>("ThrowDelay", 100, 0, 1000);
    protected final Setting<Boolean> speed = new Setting<Boolean>("SpeedPot", true);
    protected final Setting<Integer> speedDelay = new Setting<Integer>("SpeedDelay", 100, 0, 1000);
    protected final Setting<Boolean> refill = new Setting<Boolean>("Refill", false);
    protected final Setting<refillModes> refillMode = new Setting<refillModes>("Refill Mode", refillModes.Quick);
    protected final Setting<Boolean> switchBack = new Setting<Boolean>("SwitchBack", true);
    protected final Setting<Boolean> onlyGround = new Setting<Boolean>("Only Ground", false);
    protected final Setting<RotationMode> rotationMode = new Setting<RotationMode>("Rotation Style", RotationMode.Normal);
    protected final Setting<Integer> customPitch = new Setting<Integer>("Custom Pitch", 90, -90, 90);
    protected final Setting<Boolean> movementCorrect = new Setting<Boolean>("Movement Correction", false);
    protected final Setting<Boolean> extraMoveCorrect = new Setting<Boolean>("Extra Move Correction", false);
    protected final Setting<Integer> extraMoveValue = new Setting<Integer>("Extra Move Value", 1, 1, 10);
    protected final Setting<AirRots> airRots = new Setting<AirRots>("Air Rotations", AirRots.Add);
    protected final Setting<Boolean> redoFromCamera = new Setting<Boolean>("Redo-From-Camera", false);
    private final Timer healthStopWatch = new Timer();
    private final Timer speedStopWatch = new Timer();
    int incrementalMsgId = 100000;

    public AutoPot() {
        super("AutoPot", "black", Module.Category.COMBAT, true, false, false);
        this.register(this.pages);
        this.register(this.heal);
        this.register(this.healthThreshold);
        this.register(this.healthDelay);
        this.register(this.speed);
        this.register(this.speedDelay);
        this.register(this.refill);
        this.register(this.refillMode);
        this.register(this.switchBack);
        this.register(this.onlyGround);
        this.register(this.rotationMode);
        this.register(this.customPitch);
        this.register(this.movementCorrect);
        this.register(this.extraMoveCorrect);
        this.register(this.extraMoveValue);
        this.register(this.airRots);
        this.register(this.redoFromCamera);
    }

    @Override
    public void onEnable() {
        this.resetStopWatches();
    }

    @Override
    public void onDisable() {
        this.resetStopWatches();
    }

    @Override
    public void onUpdate() {
        if (AutoPot.mc.player == null || AutoPot.mc.world == null) {
            return;
        }
        this.update();
    }

    @Override
    public String getDisplayInfo() {
        if (!AutoPot.mc.player.isPotionActive(MobEffects.SPEED)) {
            return "Health: " + InventoryUtil.getCount(Item.getItemById((int)6));
        }
        int remainingTime = Objects.requireNonNull(AutoPot.mc.player.getActivePotionEffect(MobEffects.SPEED)).getDuration();
        return "\u00a7bSpeed: " + remainingTime / 20 + "s";
    }

    private void update() {
        int i;
        if (this.heal.getValue().booleanValue() && (AutoPot.mc.player.onGround || !this.onlyGround.getValue().booleanValue()) && this.healthStopWatch.passed(this.healthDelay.getValue().intValue()) && AutoPot.mc.player.getHealth() < (float)this.healthThreshold.getValue().intValue()) {
            i = this.findPotions(MobEffects.INSTANT_HEALTH, 2);
            if (i == -1) {
                i = this.findPotions(MobEffects.INSTANT_HEALTH, 1);
            }
            if (i != -1) {
                this.switchThrowPot(i);
                this.healthStopWatch.reset();
            }
        }
        if (this.speed.getValue().booleanValue() && this.speedStopWatch.passed(this.speedDelay.getValue().intValue()) && AutoPot.mc.player.getActivePotionEffects().stream().noneMatch(potionEffect -> potionEffect.getPotion() == MobEffects.SPEED)) {
            i = this.findPotions(MobEffects.SPEED, 2);
            if (i == -1) {
                i = this.findPotions(MobEffects.SPEED, 1);
            }
            if (i != -1) {
                this.switchThrowPot(i);
                this.speedStopWatch.reset();
            }
        }
        if (this.refill.getValue().booleanValue()) {
            switch (this.refillMode.getValue()) {
                case Pickup: {
                    if (AutoPot.mc.player.inventory.getCurrentItem().getItem() != Items.SPLASH_POTION) break;
                    for (i = 0; i < 45; ++i) {
                        ItemStack stacks = AutoPot.mc.player.openContainer.getSlot(i).getStack();
                        if (stacks.isEmpty()) continue;
                        ItemPotion itemMine = Items.SPLASH_POTION;
                        if (AutoPot.mc.player.getHeldItemMainhand().isEmpty() || AutoPot.mc.currentScreen instanceof GuiChest || stacks.getItem() != itemMine) continue;
                        AutoPot.mc.playerController.windowClick(0, i, 1, ClickType.PICKUP, (EntityPlayer)AutoPot.mc.player);
                        AutoPot.mc.playerController.windowClick(0, 36, 1, ClickType.PICKUP, (EntityPlayer)AutoPot.mc.player);
                    }
                    break;
                }
                case Quick: {
                    if (AutoPot.mc.player.inventory.getCurrentItem().getItem() != Items.SPLASH_POTION) break;
                    for (i = 0; i < 45; ++i) {
                        ItemStack stacks = AutoPot.mc.player.openContainer.getSlot(i).getStack();
                        if (stacks.isEmpty()) continue;
                        ItemPotion itemMine = Items.SPLASH_POTION;
                        if (AutoPot.mc.player.getHeldItemMainhand().isEmpty() || AutoPot.mc.currentScreen instanceof GuiChest || stacks.getItem() != itemMine) continue;
                        AutoPot.mc.playerController.windowClick(0, i, 1, ClickType.QUICK_MOVE, (EntityPlayer)AutoPot.mc.player);
                        AutoPot.mc.playerController.windowClick(0, 36, 1, ClickType.QUICK_MOVE, (EntityPlayer)AutoPot.mc.player);
                    }
                    break;
                }
                case Swap: {
                    if (AutoPot.mc.player.inventory.getCurrentItem().getItem() != Items.SPLASH_POTION) break;
                    for (i = 0; i < 45; ++i) {
                        ItemStack stacks = AutoPot.mc.player.openContainer.getSlot(i).getStack();
                        if (stacks.isEmpty()) continue;
                        ItemPotion itemMine = Items.SPLASH_POTION;
                        if (AutoPot.mc.player.getHeldItemMainhand().isEmpty() || AutoPot.mc.currentScreen instanceof GuiChest || stacks.getItem() != itemMine) continue;
                        AutoPot.mc.playerController.windowClick(0, i, 1, ClickType.SWAP, (EntityPlayer)AutoPot.mc.player);
                        AutoPot.mc.playerController.windowClick(0, 36, 1, ClickType.SWAP, (EntityPlayer)AutoPot.mc.player);
                    }
                    break;
                }
            }
        }
    }

    private void switchThrowPot(int slot) {
        int oldSlot = AutoPot.mc.player.inventory.currentItem;
        float[] rotation = this.getRotationStyle();
        InventoryUtil.switchTo(slot);
        if (rotation != null) {
            ++this.incrementalMsgId;
            if (AutoPot.mc.player.movementInput.forwardKeyDown && !AutoPot.mc.player.movementInput.leftKeyDown && !AutoPot.mc.player.movementInput.rightKeyDown) {
                rotation[0] = rotation[0] - 5.0f;
                if (AutoPot.mc.player.isSprinting()) {
                    rotation[0] = rotation[0] - 2.0f;
                }
                if (this.extraMoveCorrect.getValue().booleanValue()) {
                    rotation[0] = rotation[0] - (float)this.extraMoveValue.getValue().intValue();
                }
                if (!AutoPot.mc.player.onGround && !this.onlyGround.getValue().booleanValue()) {
                    if (this.airRots.getValue() == AirRots.Add) {
                        rotation[0] = rotation[0] - 2.0f;
                    } else if (this.airRots.getValue() == AirRots.NoRotate) {
                        rotation[0] = AutoPot.mc.player.cameraPitch;
                        rotation[1] = AutoPot.mc.player.cameraYaw;
                    } else if (this.airRots.getValue() == AirRots.Redo) {
                        rotation[0] = AutoPot.mc.player.cameraPitch + 15.0f;
                    }
                }
            }
            AutoPot.mc.player.connection.sendPacket((Packet)new CPacketPlayer.Rotation(rotation[1], rotation[0], AutoPot.mc.player.onGround));
            AutoPot.mc.playerController.processRightClick((EntityPlayer)AutoPot.mc.player, (World)AutoPot.mc.world, EnumHand.MAIN_HAND);
            InventoryUtil.switchTo(oldSlot);
        }
        InventoryUtil.switchTo(oldSlot);
    }

    public float[] getRotationStyle() {
        float[] fArray;
        if (this.rotationMode.getValue() == RotationMode.Normal) {
            return this.findBestRotation();
        }
        if (this.rotationMode.getValue() == RotationMode.Simple) {
            return new float[]{90.0f, AutoPot.mc.player.cameraYaw};
        }
        if (this.rotationMode.getValue() == RotationMode.Custom) {
            float[] fArray2 = new float[2];
            fArray2[0] = this.customPitch.getValue().intValue();
            fArray = fArray2;
            fArray2[1] = AutoPot.mc.player.cameraYaw;
        } else {
            fArray = null;
        }
        return fArray;
    }

    public float[] findBestRotation() {
        float[] fArray;
        if (!BAD_BLOCKS.contains(AutoPot.mc.world.getBlockState(new BlockPos(AutoPot.mc.player.posX, AutoPot.mc.player.posY, AutoPot.mc.player.posZ)).getBlock())) {
            return new float[]{90.0f, AutoPot.mc.player.rotationYaw};
        }
        if (!BAD_BLOCKS.contains(AutoPot.mc.world.getBlockState(new BlockPos(AutoPot.mc.player.posX, AutoPot.mc.player.posY - 1.0, AutoPot.mc.player.posZ)).getBlock())) {
            return new float[]{90.0f, AutoPot.mc.player.rotationYaw};
        }
        if (!BAD_BLOCKS.contains(AutoPot.mc.world.getBlockState(new BlockPos(AutoPot.mc.player.posX, AutoPot.mc.player.posY + 2.0, AutoPot.mc.player.posZ)).getBlock())) {
            float[] fArray2 = new float[2];
            fArray2[0] = -90.0f;
            fArray = fArray2;
            fArray2[1] = AutoPot.mc.player.rotationYaw;
        } else {
            fArray = null;
        }
        return fArray;
    }

    private int findPotions(Potion effect, int amplifier) {
        int slot = InventoryUtil.findInHotbar(itemStack -> this.potCheck((ItemStack)itemStack, effect, amplifier));
        return slot;
    }

    private boolean potCheck(ItemStack itemStack, Potion effect, int amplifier) {
        boolean isSplashPot = itemStack.getItem() instanceof ItemSplashPotion;
        boolean hasCorrectEffect = PotionUtils.getEffectsFromStack((ItemStack)itemStack).stream().anyMatch(potEffect -> potEffect.getPotion() == effect && potEffect.getAmplifier() == amplifier);
        return isSplashPot && hasCorrectEffect;
    }

    private void resetStopWatches() {
        this.healthStopWatch.reset();
        this.speedStopWatch.reset();
    }

    private static enum Pages {
        Speed,
        Health,
        Misc,
        Rotation;

    }

    private static enum AirRots {
        Add,
        Redo,
        NoRotate;

    }

    public static enum RotationMode {
        Normal,
        Custom,
        Simple;

    }

    public static enum refillModes {
        Pickup,
        Quick,
        Swap;

    }
}
