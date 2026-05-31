package fat.vonware.features.modules.render;

import fat.vonware.Global;
import fat.vonware.Vonware;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.misc.PopCounter;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.DamageUtil;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.Interpolation;
import fat.vonware.util.MathUtil;
import fat.vonware.util.PositionUtil;
import fat.vonware.util.Render2DMethods;
import fat.vonware.util.RenderMethods;
import fat.vonware.util.TextUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;

public class Nametags
extends Module {
    public Setting<Boolean> armor = new Setting<Boolean>("Armor", true);
    public Setting<Boolean> enchants = new Setting<Boolean>("Enchants", true);
    public Setting<Boolean> simple = new Setting<Boolean>("Simple", false);
    public Setting<Boolean> simpleSwords = new Setting<Boolean>("SimpleSwords", false);
    public Setting<Boolean> superSimple = new Setting<Boolean>("SuperSimple", false);
    public Setting<Boolean> lowercase = new Setting<Boolean>("LowerCase", false);
    public Setting<Boolean> durability = new Setting<Boolean>("Durability", true);
    public Setting<Boolean> itemStack = new Setting<Boolean>("ItemStack", true);
    public Setting<Boolean> invisibles = new Setting<Boolean>("Invisibles", true);
    public Setting<Boolean> entityId = new Setting<Boolean>("Entity-ID", false);
    public Setting<Boolean> gameMode = new Setting<Boolean>("Gamemode", false);
    public Setting<Boolean> totemPops = new Setting<Boolean>("Totem-Pops", true);
    public Setting<Boolean> burrow = new Setting<Boolean>("Burrow", true);
    public Setting<Boolean> syncBorder = new Setting<Boolean>("SyncBorder", false);
    public Setting<Boolean> holeColor = new Setting<Boolean>("HoleColor", false);
    public Setting<Boolean> userAlias = new Setting<Boolean>("UserAlias", false);
    public Setting<Boolean> customPopColor = new Setting<Boolean>("CustomPopColor", false);
    public Setting<Float> scaling = new Setting<Float>("Scaling", Float.valueOf(0.3f), Float.valueOf(0.1f), Float.valueOf(1.0f));
    public Setting<Float> opacity = new Setting<Float>("Opacity", Float.valueOf(0.5f), Float.valueOf(0.0f), Float.valueOf(1.0f));
    public Setting<Float> outlineOpacity = new Setting<Float>("OutlineOpacity", Float.valueOf(0.75f), Float.valueOf(0.0f), Float.valueOf(1.0f));
    private final Setting<Integer> yOffset = new Setting<Integer>("Y-Offset", 0, 0, 255);
    protected final Setting<PingEnum> ping = new Setting<PingEnum>("Ping", PingEnum.NORMAL);
    protected final Setting<SneakEnum> sneak = new Setting<SneakEnum>("Sneak", SneakEnum.NONE);
    protected final Setting<TextFormatting> popColors = new Setting<TextFormatting>("Pop Colors", TextFormatting.DARK_PURPLE, v -> this.customPopColor.getValue());
    private final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 255, 0, 255);
    private final Setting<Integer> friendred = new Setting<Integer>("F-Red", 102, 0, 255);
    private final Setting<Integer> friendgreen = new Setting<Integer>("F-Green", 255, 0, 255);
    private final Setting<Integer> friendblue = new Setting<Integer>("F-Blue", 255, 0, 255);
    private final Setting<Integer> borderred = new Setting<Integer>("Border-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.syncBorder.getValue() == false);
    private final Setting<Integer> bordergreen = new Setting<Integer>("Border-Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.syncBorder.getValue() == false);
    private final Setting<Integer> borderblue = new Setting<Integer>("Border-Blue", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.syncBorder.getValue() == false);
    private final Setting<Integer> burrowred = new Setting<Integer>("Burrow-Red", Integer.valueOf(140), Integer.valueOf(0), Integer.valueOf(255), v -> this.burrow.getValue());
    private final Setting<Integer> burrowgreen = new Setting<Integer>("Burrow-Green", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.burrow.getValue());
    private final Setting<Integer> burrowblue = new Setting<Integer>("Burrow-Blue", Integer.valueOf(140), Integer.valueOf(0), Integer.valueOf(255), v -> this.burrow.getValue());
    private final Setting<Integer> invisred = new Setting<Integer>("Invis-Red", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.invisibles.getValue());
    private final Setting<Integer> invisgreen = new Setting<Integer>("Invis-Green", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.invisibles.getValue());
    private final Setting<Integer> invisblue = new Setting<Integer>("Invis-Blue", Integer.valueOf(74), Integer.valueOf(0), Integer.valueOf(255), v -> this.invisibles.getValue());
    protected final List<Block> burrowList = Arrays.asList(Blocks.BEDROCK, Blocks.OBSIDIAN, Blocks.ENDER_CHEST, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BEACON, Blocks.PISTON, Blocks.REDSTONE_BLOCK, Blocks.ENCHANTING_TABLE, Blocks.ANVIL);

    public Nametags() {
        super("Nametags", "", Module.Category.RENDER, true, false, false);
        this.register(this.armor);
        this.register(this.enchants);
        this.register(this.simple);
        this.register(this.simpleSwords);
        this.register(this.superSimple);
        this.register(this.lowercase);
        this.register(this.durability);
        this.register(this.itemStack);
        this.register(this.invisibles);
        this.register(this.entityId);
        this.register(this.gameMode);
        this.register(this.totemPops);
        this.register(this.burrow);
        this.register(this.syncBorder);
        this.register(this.holeColor);
        this.register(this.userAlias);
        this.register(this.customPopColor);
        this.register(this.scaling);
        this.register(this.opacity);
        this.register(this.outlineOpacity);
        this.register(this.yOffset);
        this.register(this.ping);
        this.register(this.sneak);
        this.register(this.popColors);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.friendred);
        this.register(this.friendgreen);
        this.register(this.friendblue);
        this.register(this.borderred);
        this.register(this.bordergreen);
        this.register(this.borderblue);
        this.register(this.burrowred);
        this.register(this.burrowgreen);
        this.register(this.burrowblue);
        this.register(this.invisred);
        this.register(this.invisgreen);
        this.register(this.invisblue);
    }

    protected Color getFriendColour() {
        return new Color(this.friendred.getValue(), this.friendgreen.getValue(), this.friendblue.getValue());
    }

    protected Color getNametagColor() {
        return new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue());
    }

    protected Color getInvisColor() {
        return new Color(this.invisred.getValue(), this.invisgreen.getValue(), this.invisblue.getValue());
    }

    protected Color getBurrowColor() {
        return new Color(this.burrowred.getValue(), this.burrowgreen.getValue(), this.burrowblue.getValue());
    }

    protected Color getBorderColor() {
        return new Color(this.borderred.getValue(), this.bordergreen.getValue(), this.borderblue.getValue());
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        Entity renderEntity = RenderMethods.getEntity();
        Frustum frustum = Interpolation.createFrustum(renderEntity);
        Vec3d interp = Interpolation.interpolateEntity(renderEntity);
        List<EntityPlayer> playerList = Nametags.mc.world.playerEntities;
        playerList.sort(Comparator.comparing(player -> Float.valueOf(Nametags.mc.player.getDistance((Entity)player))));
        for (EntityPlayer player2 : playerList) {
            AxisAlignedBB bb = player2.getEntityBoundingBox();
            Vec3d vec = Interpolation.interpolateEntity((Entity)player2);
            if (!frustum.isBoundingBoxInFrustum(bb.expand(0.75, 0.75, 0.75)) || player2 == renderEntity || EntityUtil.isDead((Entity)player2) || player2.isInvisible() && !this.invisibles.getValue().booleanValue()) continue;
            this.renderNameTag(player2, vec.x, vec.y, vec.z, interp);
        }
    }

    private void renderNameTag(EntityPlayer player, double x, double y, double z, Vec3d mcPlayerInterpolation) {
        double tempY = y + (player.isSneaking() ? 0.5 : 0.7);
        double xDist = mcPlayerInterpolation.x - x;
        double yDist = mcPlayerInterpolation.y - y;
        double zDist = mcPlayerInterpolation.z - z;
        y = MathHelper.sqrt((double)(xDist * xDist + yDist * yDist + zDist * zDist));
        String displayTag = this.getDisplayTag(player);
        int width = Vonware.textManager.getStringWidth(displayTag) / 2;
        double scale = 0.0018 + (double)MathUtil.fixedNametagScaling(this.scaling.getValue().floatValue()) * y;
        if (y <= 8.0) {
            scale = 0.0245;
        }
        GlStateManager.pushMatrix();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.enablePolygonOffset();
        GlStateManager.doPolygonOffset((float)1.0f, (float)-1500000.0f);
        GlStateManager.disableLighting();
        GlStateManager.translate((float)((float)x), (float)((float)tempY + 1.4f), (float)((float)z));
        GlStateManager.rotate((float)(-Nametags.mc.getRenderManager().playerViewY), (float)0.0f, (float)1.0f, (float)0.0f);
        float xRot = Nametags.mc.gameSettings.thirdPersonView == 2 ? -1.0f : 1.0f;
        GlStateManager.rotate((float)Nametags.mc.getRenderManager().playerViewX, (float)xRot, (float)0.0f, (float)0.0f);
        GlStateManager.scale((double)(-scale), (double)(-scale), (double)scale);
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.enableBlend();
        if (this.opacity.getValue().floatValue() >= 0.2f) {
            int alpha = (int)(this.outlineOpacity.getValue().floatValue() * 255.0f);
            int border = ColorUtil.changeAlpha(new Color(this.getBorderColor(player)), alpha).getRGB();
            int green = ColorUtil.changeAlpha(new Color(-15415296), alpha).getRGB();
            int red = ColorUtil.changeAlpha(new Color(-3669996), alpha).getRGB();
            int holeColor = EntityUtil.isPlayerSafe(player) ? green : red;
            Render2DMethods.drawNameTagRect(-width - 2, -(Nametags.mc.fontRenderer.FONT_HEIGHT + this.yOffset.getValue()), (float)width + 2.0f, 1.5f, (int)(127.0f * this.opacity.getValue().floatValue()) << 24, this.holeColor.getValue() != false ? holeColor : border, 1.4f);
        }
        Vonware.textManager.drawStringWithShadow(displayTag, -width, -8.0f, this.getNameColor(player));
        GlStateManager.disableBlend();
        GlStateManager.pushMatrix();
        ItemStack heldItemMainhand = player.getHeldItemMainhand();
        ItemStack heldItemOffhand = player.getHeldItemOffhand();
        int xOffset = 0;
        int enchantOffset = 0;
        int armorSize = 3;
        int i = 3;
        while (i >= 0) {
            ItemStack itemStack = (ItemStack)player.inventory.armorInventory.get(armorSize);
            if (!itemStack.isEmpty()) {
                int size;
                xOffset -= 8;
                if (this.enchants.getValue().booleanValue() && !this.simple.getValue().booleanValue() && (size = EnchantmentHelper.getEnchantments((ItemStack)itemStack).size()) > enchantOffset) {
                    enchantOffset = size;
                }
            }
            i = --armorSize;
        }
        if (!heldItemOffhand.isEmpty() && this.armor.getValue().booleanValue() || this.durability.getValue().booleanValue() && heldItemOffhand.isItemStackDamageable()) {
            int size2;
            xOffset -= 8;
            if (this.enchants.getValue().booleanValue() && !this.simple.getValue().booleanValue() && (size2 = EnchantmentHelper.getEnchantments((ItemStack)heldItemOffhand).size()) > enchantOffset) {
                enchantOffset = size2;
            }
        }
        if (!heldItemMainhand.isEmpty()) {
            int size3;
            if (this.enchants.getValue().booleanValue() && !this.simple.getValue().booleanValue() && (size3 = EnchantmentHelper.getEnchantments((ItemStack)heldItemMainhand).size()) > enchantOffset) {
                enchantOffset = size3;
            }
            int armorOffset = this.getOffset(enchantOffset);
            if (this.armor.getValue().booleanValue() || this.durability.getValue().booleanValue() && heldItemMainhand.isItemStackDamageable()) {
                xOffset -= 8;
            }
            if (this.armor.getValue().booleanValue()) {
                int oldOffset = armorOffset;
                armorOffset -= 32;
                this.renderStack(heldItemMainhand, xOffset, oldOffset, enchantOffset);
            }
            if (this.durability.getValue().booleanValue() && heldItemMainhand.isItemStackDamageable()) {
                this.renderDurability(heldItemMainhand, xOffset, armorOffset);
            }
            if (this.itemStack.getValue().booleanValue()) {
                this.renderText(heldItemMainhand, armorOffset - (this.durability.getValue() != false ? 10 : 2));
            }
            if (this.armor.getValue().booleanValue() || this.durability.getValue().booleanValue() && heldItemMainhand.isItemStackDamageable()) {
                xOffset += 16;
            }
        }
        int armorSizeI = 3;
        int i2 = 3;
        while (i2 >= 0) {
            ItemStack itemStack2 = (ItemStack)player.inventory.armorInventory.get(armorSizeI);
            if (!itemStack2.isEmpty()) {
                int fixedEnchantOffset = this.getOffset(enchantOffset);
                if (this.armor.getValue().booleanValue()) {
                    int oldEnchantOffset = fixedEnchantOffset;
                    fixedEnchantOffset -= 32;
                    this.renderStack(itemStack2, xOffset, oldEnchantOffset, enchantOffset);
                }
                if (this.durability.getValue().booleanValue() && itemStack2.isItemStackDamageable()) {
                    this.renderDurability(itemStack2, xOffset, fixedEnchantOffset);
                }
                xOffset += 16;
            }
            i2 = --armorSizeI;
        }
        if (!heldItemOffhand.isEmpty()) {
            int fixedEnchantOffsetI = this.getOffset(enchantOffset);
            if (this.armor.getValue().booleanValue()) {
                int oldEnchantOffsetI = fixedEnchantOffsetI;
                fixedEnchantOffsetI -= 32;
                this.renderStack(heldItemOffhand, xOffset, oldEnchantOffsetI, enchantOffset);
            }
            if (this.durability.getValue().booleanValue() && heldItemOffhand.isItemStackDamageable()) {
                this.renderDurability(heldItemOffhand, xOffset, fixedEnchantOffsetI);
            }
        }
        GlStateManager.popMatrix();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.disablePolygonOffset();
        GlStateManager.doPolygonOffset((float)1.0f, (float)1500000.0f);
        GlStateManager.popMatrix();
    }

    private int getOffset(int offset) {
        int fixedOffset;
        int n = fixedOffset = this.armor.getValue() != false ? -26 : -27;
        if (offset > 4) {
            fixedOffset -= (offset - 4) * 8;
        }
        return fixedOffset;
    }

    protected void renderStack(ItemStack stack, int x, int y, int enchHeight) {
        GlStateManager.pushMatrix();
        GlStateManager.depthMask((boolean)true);
        GlStateManager.clear((int)256);
        RenderHelper.enableStandardItemLighting();
        Nametags.mc.getRenderItem().zLevel = -150.0f;
        GlStateManager.disableAlpha();
        GlStateManager.enableDepth();
        GlStateManager.disableCull();
        int height = enchHeight > 4 ? (enchHeight - 4) * 8 / 2 : 0;
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y + height);
        mc.getRenderItem().renderItemOverlays(Nametags.mc.fontRenderer, stack, x, y + height);
        Nametags.mc.getRenderItem().zLevel = 0.0f;
        RenderHelper.disableStandardItemLighting();
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.scale((float)0.5f, (float)0.5f, (float)0.5f);
        GlStateManager.disableDepth();
        if (this.enchants.getValue().booleanValue()) {
            this.renderEnchants(stack, x, y - 24);
        }
        GlStateManager.enableDepth();
        GlStateManager.scale((float)2.0f, (float)2.0f, (float)2.0f);
        GlStateManager.popMatrix();
    }

    private void renderEnchants(ItemStack stack, int xOffset, int yOffset) {
        Set<Enchantment> e = EnchantmentHelper.getEnchantments((ItemStack)stack).keySet();
        ArrayList<String> enchantTexts = new ArrayList<String>(e.size());
        for (Enchantment enchantment : e) {
            if (!(this.simple.getValue() == false || enchantment.getName().contains("all") || enchantment.getName().contains("knockback") && this.simpleSwords.getValue() == false || enchantment.getName().contains("fire") && this.simpleSwords.getValue() == false || enchantment.getName().contains("arrowDamage") || enchantment.getName().contains("explosion") || enchantment.getName().contains("fall") && this.superSimple.getValue() == false || enchantment.getName().contains("durability") && this.superSimple.getValue() == false || enchantment.getName().contains("mending") && this.superSimple.getValue() == false)) continue;
            enchantTexts.add(this.getEnchantText(enchantment, EnchantmentHelper.getEnchantmentLevel((Enchantment)enchantment, (ItemStack)stack)));
        }
        for (String enchantment2 : enchantTexts) {
            if (enchantment2 == null) continue;
            Vonware.textManager.drawStringWithShadow(this.lowercase.getValue() != false ? enchantment2.toLowerCase() : TextUtil.capitalize(enchantment2), (float)xOffset * 2.0f, yOffset, -1);
            yOffset += 8;
        }
        if (stack.getItem().equals(Items.GOLDEN_APPLE) && stack.hasEffect()) {
            Vonware.textManager.drawStringWithShadow("God", (float)xOffset * 2.0f, yOffset, -3977919);
        }
    }

    private String getEnchantText(Enchantment ench, int lvl) {
        int lvlOffset;
        ResourceLocation resource = Enchantment.REGISTRY.getNameForObject(ench);
        String name = resource == null ? ench.getName() : resource.toString();
        int n = lvlOffset = lvl > 1 ? 12 : 13;
        if (name.length() > lvlOffset) {
            name = name.substring(10, lvlOffset);
        }
        if (lvl > 1) {
            name = name + lvl;
        }
        return name.length() < 2 ? name : TextUtil.getFixedName(name);
    }

    protected void renderText(ItemStack stack, float y) {
        GlStateManager.scale((float)0.5f, (float)0.5f, (float)0.5f);
        GlStateManager.disableDepth();
        String name = stack.getDisplayName();
        Vonware.textManager.drawStringWithShadow(name, -Vonware.textManager.getStringWidth(name) >> 1, y, -1);
        GlStateManager.enableDepth();
        GlStateManager.scale((float)2.0f, (float)2.0f, (float)2.0f);
    }

    protected void renderDurability(ItemStack stack, float x, float y) {
        int percent = (int)DamageUtil.getDamageInPercent(stack);
        GlStateManager.scale((float)0.5f, (float)0.5f, (float)0.5f);
        GlStateManager.disableDepth();
        Vonware.textManager.drawStringWithShadow(percent + "%", x * 2.0f, y, stack.getItem().getRGBDurabilityForDisplay(stack));
        GlStateManager.enableDepth();
        GlStateManager.scale((float)2.0f, (float)2.0f, (float)2.0f);
    }

    protected String getDisplayTag(EntityPlayer player) {
        HashMap<String, Integer> registry;
        int popCount;
        double health;
        String displayName = player.getDisplayName().getFormattedText();
        if (this.userAlias.getValue().booleanValue()) {
            String playerName = player.getName();
            if (Vonware.friendManager.isFriend(playerName) && !Vonware.friendManager.isAliasSameAsLabel(playerName)) {
                displayName = Vonware.friendManager.getFriend(playerName).getUsername();
            }
            if (displayName.contains(Nametags.mc.player.getName())) {
                displayName = "You";
            }
        }
        String color = (health = Math.ceil(EntityUtil.getHealth((Entity)player))) > 18.0 ? TextFormatting.GREEN.toString() : (health > 16.0 ? TextFormatting.DARK_GREEN.toString() : (health > 12.0 ? TextFormatting.YELLOW.toString() : (health > 8.0 ? TextFormatting.GOLD.toString() : (health > 5.0 ? TextFormatting.RED.toString() : TextFormatting.DARK_RED.toString()))));
        String idString = "";
        if (this.entityId.getValue().booleanValue()) {
            idString = idString + " ID: " + player.getEntityId();
        }
        String gameModeStr = "";
        if (this.gameMode.getValue().booleanValue()) {
            gameModeStr = player.isCreative() ? gameModeStr + " [C]" : (player.isSpectator() ? gameModeStr + " [I]" : gameModeStr + " [S]");
        }
        String pingStr = "";
        if (this.ping.getValue() != PingEnum.NONE) {
            try {
                int responseTime = Objects.requireNonNull(mc.getConnection()).getPlayerInfo(player.getUniqueID()).getResponseTime();
                switch (this.ping.getValue()) {
                    case COLORED: {
                        pingStr = pingStr + " " + this.getPingColor(responseTime) + responseTime + "ms";
                        break;
                    }
                    case NORMAL: {
                        pingStr = pingStr + " " + responseTime + "ms";
                    }
                }
            }
            catch (Exception responseTime) {
                // empty catch block
            }
        }
        String popStr = "";
        if (this.totemPops.getValue().booleanValue() && (popCount = (registry = PopCounter.TotemPopContainer).getOrDefault(player.getName(), 0).intValue()) > 0) {
            popStr = popStr + this.getPopColor(popCount) + " -" + popCount;
        }
        displayName = displayName + idString + gameModeStr + pingStr + color + " " + (int)health + popStr;
        return displayName;
    }

    protected int getNameColor(EntityPlayer player) {
        BlockPos pos;
        IBlockState state;
        if (Vonware.friendManager.isFriend(player)) {
            return this.getFriendColour().getRGB();
        }
        if (this.burrow.getValue().booleanValue() && this.burrowList.contains((state = Nametags.mc.world.getBlockState(pos = PositionUtil.getPosition((Entity)player))).getBlock()) && state.getBoundingBox((IBlockAccess)Nametags.mc.world, (BlockPos)pos).offset((BlockPos)pos).maxY > player.posY) {
            return this.getBurrowColor().getRGB();
        }
        if (player.isInvisible()) {
            return this.getInvisColor().getRGB();
        }
        if (mc.getConnection() != null && mc.getConnection().getPlayerInfo(player.getUniqueID()) == null) {
            return this.getInvisColor().getRGB();
        }
        if (player.isSneaking() && this.sneak.getValue() != SneakEnum.NONE) {
            return this.sneak.getValue() == SneakEnum.LIGHT ? 0xFF9900 : -6676491;
        }
        return this.getNametagColor().getRGB();
    }

    protected int getBorderColor(EntityPlayer player) {
        if (Vonware.friendManager.isFriend(player) && this.syncBorder.getValue().booleanValue()) {
            return this.getFriendColour().getRGB();
        }
        return this.syncBorder.getValue() != false ? Global.getGlobalColor().getRGB() : (int)(127.0f * this.outlineOpacity.getValue().floatValue()) << 24;
    }

    private String getPopColor(int pops) {
        if (this.customPopColor.getValue().booleanValue()) {
            return this.popColors.getValue().toString();
        }
        if (pops == 1) {
            return TextFormatting.GREEN.toString();
        }
        if (pops == 2) {
            return TextFormatting.DARK_GREEN.toString();
        }
        if (pops == 3) {
            return TextFormatting.YELLOW.toString();
        }
        if (pops == 4) {
            return TextFormatting.GOLD.toString();
        }
        if (pops == 5) {
            return TextFormatting.RED.toString();
        }
        return TextFormatting.DARK_RED.toString();
    }

    private String getPingColor(int ping) {
        if (ping > 200) {
            return TextFormatting.RED.toString();
        }
        if (ping > 100) {
            return TextFormatting.YELLOW.toString();
        }
        return TextFormatting.GREEN.toString();
    }

    public static enum SneakEnum {
        NONE,
        DARK,
        LIGHT;

    }

    public static enum PingEnum {
        NORMAL,
        COLORED,
        NONE;

    }
}
