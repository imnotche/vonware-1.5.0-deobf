package fat.vonware.features.modules.render;

import fat.vonware.event.events.Packet;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class SwingSpeed
extends Module {
    public static Setting<AnimationVersion> AnimationsVersion = new Setting<AnimationVersion>("Version", AnimationVersion.OneDotEight);
    public static Setting<Boolean> playersDisableAnimations = new Setting<Boolean>("Disable Animations", false);
    public static Setting<Boolean> changeMainhand = new Setting<Boolean>("Change Mainhand", true);
    public static Setting<Float> mainhand = new Setting<Float>("Mainhand", Float.valueOf(Float.intBitsToFloat(Float.floatToIntBits(4.7509747f) ^ 0x7F1807FC)), Float.valueOf(Float.intBitsToFloat(Float.floatToIntBits(1.63819E38f) ^ 0x7EF67CC9)), Float.valueOf(Float.intBitsToFloat(Float.floatToIntBits(30.789412f) ^ 0x7E7650B7)));
    public static Setting<Boolean> changeOffhand = new Setting<Boolean>("Change Offhand", true);
    public static Setting<Float> offhand = new Setting<Float>("Offhand", Float.valueOf(Float.intBitsToFloat(Float.floatToIntBits(15.8065405f) ^ 0x7EFCE797)), Float.valueOf(Float.intBitsToFloat(Float.floatToIntBits(3.3688825E38f) ^ 0x7F7D7251)), Float.valueOf(Float.intBitsToFloat(Float.floatToIntBits(7.3325067f) ^ 0x7F6AA3E5)));
    public static Setting<Integer> changeSwing = new Setting<Integer>("Swing Speed", 6, 0, 20);
    public static Setting<Integer> swingDelay = new Setting<Integer>("Swing Delay", 6, 1, 20);
    public static Setting<Hand> hand = new Setting<Hand>("Hand", Hand.OFFHAND);

    public SwingSpeed() {
        super("SwingModify", "Allows you to change animations in your hand", Module.Category.RENDER, true, false, false);
        this.register(AnimationsVersion);
        this.register(playersDisableAnimations);
        this.register(changeMainhand);
        this.register(mainhand);
        this.register(changeOffhand);
        this.register(offhand);
        this.register(changeSwing);
        this.register(swingDelay);
        this.register(hand);
    }

    @Override
    public void onUpdate() {
        if (SwingSpeed.mc.world == null || SwingSpeed.mc.player == null || SwingSpeed.mc.entityRenderer == null || SwingSpeed.mc.entityRenderer.itemRenderer == null) {
            return;
        }
        if (playersDisableAnimations.getValue().booleanValue()) {
            for (EntityPlayer player : SwingSpeed.mc.world.playerEntities) {
                player.limbSwing = Float.intBitsToFloat(Float.floatToIntBits(1.8755627E38f) ^ 0x7F0D1A06);
                player.limbSwingAmount = Float.intBitsToFloat(Float.floatToIntBits(6.103741E37f) ^ 0x7E37AD83);
                player.prevLimbSwingAmount = Float.intBitsToFloat(Float.floatToIntBits(4.8253957E37f) ^ 0x7E11357F);
            }
        }
        if (changeMainhand.getValue().booleanValue() && SwingSpeed.mc.entityRenderer.itemRenderer.equippedProgressMainHand != mainhand.getValue().floatValue()) {
            SwingSpeed.mc.entityRenderer.itemRenderer.equippedProgressMainHand = mainhand.getValue().floatValue();
            SwingSpeed.mc.entityRenderer.itemRenderer.itemStackMainHand = SwingSpeed.mc.player.getHeldItemMainhand();
        }
        if (changeOffhand.getValue().booleanValue() && SwingSpeed.mc.entityRenderer.itemRenderer.equippedProgressOffHand != offhand.getValue().floatValue()) {
            SwingSpeed.mc.entityRenderer.itemRenderer.equippedProgressOffHand = offhand.getValue().floatValue();
            SwingSpeed.mc.entityRenderer.itemRenderer.itemStackOffHand = SwingSpeed.mc.player.getHeldItemOffhand();
        }
        if (AnimationsVersion.getValue() == AnimationVersion.OneDotEight && (double)SwingSpeed.mc.entityRenderer.itemRenderer.prevEquippedProgressMainHand >= 0.9) {
            SwingSpeed.mc.entityRenderer.itemRenderer.equippedProgressMainHand = 1.0f;
            SwingSpeed.mc.entityRenderer.itemRenderer.itemStackMainHand = SwingSpeed.mc.player.getHeldItemMainhand();
        }
        if (hand.getValue().equals(Hand.OFFHAND)) {
            SwingSpeed.mc.player.swingingHand = EnumHand.OFF_HAND;
        }
        if (hand.getValue().equals(Hand.MAINHAND)) {
            SwingSpeed.mc.player.swingingHand = EnumHand.MAIN_HAND;
        }
    }

    @SubscribeEvent
    public void onPacket(Packet event) {
        if (SwingSpeed.nullCheck() || event.getType() == Packet.Type.INCOMING) {
            return;
        }
        if (event.getPacket() instanceof CPacketAnimation) {
            event.setCanceled(true);
        }
    }

    public enum Hand {
        OFFHAND,
        MAINHAND,
        PACKETSWING

    }

    public enum AnimationVersion {
        OneDotEight,
        OneDotTwelve

    }
}
