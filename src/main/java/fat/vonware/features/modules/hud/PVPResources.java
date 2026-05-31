package fat.vonware.features.modules.hud;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.features.modules.HudModule;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class PVPResources
extends HudModule {
    public static final String MODVER = "v1.5.0";
    public Setting<Boolean> customWatermark = new Setting<Boolean>("Custom Watermark", false);
    public Setting<String> watermarkString = new Setting<String>("Cartel.cc", "Cartel.cc");
    public Setting<Boolean> watermark = new Setting<Boolean>("Watermark", Boolean.valueOf(false), v -> this.customWatermark.getValue() == false);
    public Setting<Boolean> totems = new Setting<Boolean>("Totems", false);
    public Setting<Boolean> xpBottles = new Setting<Boolean>("XPBottles", false);
    public Setting<Boolean> goldenApples = new Setting<Boolean>("Golden Apples", false);
    public Setting<Boolean> crystals = new Setting<Boolean>("Crystals", false);
    public Setting<Boolean> beds = new Setting<Boolean>("Beds", false);
    public Setting<Boolean> autoPosition = new Setting<Boolean>("AutoPos", false);
    public Setting<Boolean> healthPots = new Setting<Boolean>("Health Pots", false);

    public PVPResources() {
        super("PVPResources", "Shows you PVP information about your inventory", Module.Category.HUD, true, false, false, 100.0f, 50.0f);
        this.register(this.customWatermark);
        this.register(this.watermarkString);
        this.register(this.watermark);
        this.register(this.totems);
        this.register(this.xpBottles);
        this.register(this.goldenApples);
        this.register(this.crystals);
        this.register(this.beds);
        this.register(this.autoPosition);
        this.register(this.healthPots);
    }

    @Override
    @SubscribeEvent
    public void onRender2D(Render2DEvent event) {
        float yPos;
        float xPos;
        super.onRender2D(event);
        if (this.autoPosition.getValue().booleanValue()) {
            xPos = 1.0f;
            yPos = 313.0f;
        } else {
            xPos = this.rect.getX();
            yPos = this.rect.getY();
        }
        int color = ColorUtil.toRGBA(ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue());
        if (this.watermark.getValue().booleanValue()) {
            String displayWatermark = this.customWatermark.getValue() != false ? this.watermarkString.getValue() : "Vonware v1.5.0";
            Vonware.textManager.drawStringWithShadow(displayWatermark, xPos, yPos, color);
            yPos += 10.0f;
        }
        if (this.totems.getValue().booleanValue()) {
            int totemCount = this.getItemCount(Items.TOTEM_OF_UNDYING);
            Vonware.textManager.drawStringWithShadow("Totems: " + ChatFormatting.WHITE + totemCount, xPos, yPos, color);
            yPos += 10.0f;
        }
        if (this.xpBottles.getValue().booleanValue()) {
            int xpBottleCount = this.getItemCount(Items.EXPERIENCE_BOTTLE);
            Vonware.textManager.drawStringWithShadow("XP: " + ChatFormatting.WHITE + xpBottleCount, xPos, yPos, color);
            yPos += 10.0f;
        }
        if (this.goldenApples.getValue().booleanValue()) {
            int goldenAppleCount = this.getItemCount(Items.GOLDEN_APPLE);
            Vonware.textManager.drawStringWithShadow("Gaps: " + ChatFormatting.WHITE + goldenAppleCount, xPos, yPos, color);
            yPos += 10.0f;
        }
        if (this.crystals.getValue().booleanValue()) {
            int crystalCount = this.getItemCount(Items.END_CRYSTAL);
            Vonware.textManager.drawStringWithShadow("Crystals: " + ChatFormatting.WHITE + crystalCount, xPos, yPos, color);
            yPos += 10.0f;
        }
        if (this.beds.getValue().booleanValue()) {
            int bedCount = this.getItemCount(Items.BED);
            Vonware.textManager.drawStringWithShadow("Beds: " + ChatFormatting.WHITE + bedCount, xPos, yPos, color);
            yPos += 10.0f;
        }
        if (this.healthPots.getValue().booleanValue()) {
            int healthPotCount = this.getHealthSplashPotionCount();
            Vonware.textManager.drawStringWithShadow("Pots: " + ChatFormatting.WHITE + healthPotCount, xPos, yPos, color);
            yPos += 10.0f;
        }
    }

    private int getItemCount(Item item) {
        int count = 0;
        for (ItemStack stack : Minecraft.getMinecraft().player.inventory.mainInventory) {
            if (stack.getItem() != item) continue;
            count += stack.getCount();
        }
        return count;
    }

    private int getHealthSplashPotionCount() {
        int count = 0;
        block0: for (ItemStack stack : Minecraft.getMinecraft().player.inventory.mainInventory) {
            if (stack.getItem() != Items.SPLASH_POTION) continue;
            for (PotionEffect effect : PotionUtils.getEffectsFromStack((ItemStack)stack)) {
                if (effect.getPotion() != MobEffects.INSTANT_HEALTH) continue;
                count += stack.getCount();
                continue block0;
            }
        }
        return count;
    }
}
