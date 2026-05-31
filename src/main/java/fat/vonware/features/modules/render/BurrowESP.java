package fat.vonware.features.modules.render;

import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import fat.vonware.util.RenderUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

public class BurrowESP
extends Module {
    private static BurrowESP INSTANCE = new BurrowESP();
    public Setting<Integer> range = new Setting<Integer>("Range", 20, 5, 200);
    public Setting<Boolean> self = new Setting<Boolean>("Self", true);
    public Setting<Boolean> text = new Setting<Boolean>("Text", true);
    public Setting<String> textString = new Setting<String>("TextString", "BURROW", v -> this.text.getValue());
    public Setting<Boolean> rainbow = new Setting<Boolean>("Rainbow", false);
    public Setting<Integer> red = new Setting<Integer>("Red", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    public Setting<Integer> green = new Setting<Integer>("Green", Integer.valueOf(255), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    public Setting<Integer> blue = new Setting<Integer>("Blue", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(255), v -> this.rainbow.getValue() == false);
    public Setting<Integer> alpha = new Setting<Integer>("Alpha", 0, 0, 255);
    public Setting<Integer> outlineAlpha = new Setting<Integer>("OL-Alpha", 0, 0, 255);
    public Setting<Boolean> colorSync = new Setting<Boolean>("Color Sync", false);
    private final List<BlockPos> posList = new ArrayList<BlockPos>();
    private final RenderUtil renderUtil = new RenderUtil();

    public BurrowESP() {
        super("BurrowESP", "See who is in a burrow.", Module.Category.RENDER, false, false, false);
        this.register(this.range);
        this.register(this.self);
        this.register(this.text);
        this.register(this.textString);
        this.register(this.rainbow);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        this.register(this.outlineAlpha);
        this.register(this.colorSync);
        this.setInstance();
    }

    public static BurrowESP getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new BurrowESP();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @Override
    public void onTick() {
        this.posList.clear();
        for (EntityPlayer player : BurrowESP.mc.world.playerEntities) {
            BlockPos blockPos = new BlockPos(Math.floor(player.posX), Math.floor(player.posY + 0.2), Math.floor(player.posZ));
            if (BurrowESP.mc.world.getBlockState(blockPos).getBlock() != Blocks.ENDER_CHEST && BurrowESP.mc.world.getBlockState(blockPos).getBlock() != Blocks.OBSIDIAN || !(blockPos.distanceSq(BurrowESP.mc.player.posX, BurrowESP.mc.player.posY, BurrowESP.mc.player.posZ) <= (double)this.range.getValue().intValue()) || blockPos.distanceSq(BurrowESP.mc.player.posX, BurrowESP.mc.player.posY, BurrowESP.mc.player.posZ) <= 1.5 && !this.self.getValue().booleanValue()) continue;
            this.posList.add(blockPos);
        }
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        for (BlockPos blockPos : this.posList) {
            String s = this.textString.getValue().toUpperCase();
            if (this.text.getValue().booleanValue()) {
                this.renderUtil.drawText(blockPos, s, this.rainbow.getValue() != false ? ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()) : new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.outlineAlpha.getValue()));
            }
            RenderUtil.drawBoxESP(blockPos, this.colorSync.getValue() != false ? new Color(ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue(), ClickGui.getInstance().alpha.getValue()) : (this.rainbow.getValue() != false ? ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()) : new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.outlineAlpha.getValue())), 1.5f, true, true, this.alpha.getValue());
        }
    }
}
