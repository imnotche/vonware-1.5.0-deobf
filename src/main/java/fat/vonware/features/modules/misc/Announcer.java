package fat.vonware.features.modules.misc;

import fat.vonware.features.command.Command;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.Announcer.Language;
import fat.vonware.util.EntityUtil;
import fat.vonware.util.MovementUtil;
import fat.vonware.util.Phase.PacketUtil;
import fat.vonware.util.Timer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketChatMessage;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class Announcer
extends Module {
    public Setting<Boolean> move = new Setting<Boolean>("Move", false);
    public Setting<Boolean> mine = new Setting<Boolean>("Break", false);
    public Setting<Boolean> place = new Setting<Boolean>("Place", false);
    public Setting<Boolean> eat = new Setting<Boolean>("Eat", false);
    public Setting<Boolean> cycle = new Setting<Boolean>("Cycle", false);
    public Setting<Integer> delay = new Setting<Integer>("Delay", 15, 1, 60);
    protected final Setting<Language> language = new Setting<Language>("Language", Language.ENGLISH);
    protected final Setting<AnnounceMode> mode = new Setting<AnnounceMode>("AnnounceMode", AnnounceMode.Broadcast);
    protected String walkMessage;
    protected String placeMessage;
    protected String breakMessage;
    protected String eatMessage;
    protected Timer timer;
    protected Timer moveTimer;
    protected Random random;
    protected Block brokenBlock;
    protected ItemStack placeStack;
    protected ItemStack foodStack;
    protected double speed;
    private final Language[] languages;
    private int count;
    protected LinkedHashMap<Type, Float> events;

    public Announcer() {
        super("Announcer", "", Module.Category.MISC, true, false, false);
        this.register(this.move);
        this.register(this.mine);
        this.register(this.place);
        this.register(this.eat);
        this.register(this.cycle);
        this.register(this.delay);
        this.register(this.language);
        this.register(this.mode);
        this.timer = new Timer();
        this.moveTimer = new Timer();
        this.random = new Random();
        this.events = new LinkedHashMap();
        this.languages = new Language[]{Language.ENGLISH, Language.SPANISH, Language.RUSSIAN, Language.GERMAN, Language.ARABIC, Language.FRENCH, Language.SWEDISH};
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && this.move.getValue().booleanValue()) {
            this.speed += MovementUtil.getDistance2D();
        }
    }

    @Override
    public void onUpdate() {
        float dist;
        if (Announcer.mc.player == null || Announcer.mc.world == null) {
            return;
        }
        this.setStrings();
        if (this.move.getValue().booleanValue() && this.moveTimer.passed(this.delay.getValue() * 1500) && (double)(dist = (float)this.speed) > 1.0) {
            this.events.put(Type.WALK, Float.valueOf(dist));
            this.speed = 0.0;
            this.moveTimer.reset();
        }
        if (!this.events.isEmpty() && this.timer.passed(this.delay.getValue() * 1000)) {
            try {
                int index = this.random.nextInt(this.events.entrySet().size());
                block6: for (int i = 0; i < this.events.entrySet().size(); ++i) {
                    ArrayList<Map.Entry<Type, Float>> list;
                    Map.Entry entry;
                    if (i != index || (entry = (Map.Entry)(list = new ArrayList<Map.Entry<Type, Float>>(this.events.entrySet())).get(i)).getValue() == null || entry.getKey() == null || EntityUtil.isDead((Entity)Announcer.mc.player)) continue;
                    switch (this.mode.getValue()) {
                        case Broadcast: {
                            PacketUtil.send(new CPacketChatMessage(this.getMessage((Type)((Object)entry.getKey()), ((Float)entry.getValue()).floatValue())));
                            continue block6;
                        }
                        case Clientside: {
                            Command.sendSilentMessage(this.getMessage((Type)((Object)entry.getKey()), ((Float)entry.getValue()).floatValue()));
                        }
                    }
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            if (this.cycle.getValue().booleanValue()) {
                if (this.count == 8) {
                    this.count = 0;
                }
                this.language.setValue(this.languages[this.count]);
                ++this.count;
            }
            this.timer.reset();
            this.events.clear();
        }
    }

    @SubscribeEvent
    public void onBreakBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (this.mine.getValue().booleanValue()) {
            this.brokenBlock = Announcer.mc.world.getBlockState(event.getPos()).getBlock();
            if (this.isValid(this.brokenBlock)) {
                this.addEvent(Type.BREAK);
            }
        }
    }

    @SubscribeEvent
    public void onPlaceBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack;
        if (this.place.getValue().booleanValue() && (stack = Announcer.mc.player.getHeldItemMainhand()).getItem() instanceof ItemBlock) {
            this.placeStack = stack;
            this.addEvent(Type.PLACE);
        }
    }

    private boolean isValid(Block block) {
        return !(block instanceof BlockAir) && !(block instanceof BlockLiquid);
    }

    private boolean isValid(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof ItemBlock || stack.getItem() instanceof ItemFood);
    }

    @SubscribeEvent
    public void onEat(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() == Announcer.mc.player && this.eat.getValue().booleanValue() && this.isValid(event.getItem())) {
            this.foodStack = event.getItem();
            this.addEvent(Type.EAT);
        }
    }

    @Override
    public void onDisable() {
        this.reset();
    }

    public void onWorldLoad() {
        this.reset();
    }

    protected void setStrings() {
        this.walkMessage = this.language.getValue().getWalkMessage();
        this.eatMessage = this.language.getValue().getEatMessage();
        this.placeMessage = this.language.getValue().getPlaceMessage();
        this.breakMessage = this.language.getValue().getBreakMessage();
    }

    @Override
    public void reset() {
        this.speed = 0.0;
        this.foodStack = null;
        this.placeStack = null;
        this.brokenBlock = null;
        this.moveTimer.reset();
        this.timer.reset();
    }

    protected void addEvent(Type type) {
        this.events.put(type, Float.valueOf(this.events.getOrDefault((Object)type, Float.valueOf(0.0f)).floatValue() + 1.0f));
    }

    protected String getMessage(Type type, float count) {
        String blockName = "";
        String itemName = "";
        switch (type) {
            case BREAK: {
                blockName = this.brokenBlock.getLocalizedName().toLowerCase();
                return this.breakMessage.replace("{amount}", count + "").replace("{name}", count > 1.0f ? "blocks of " + blockName : blockName).replace(".0", "");
            }
            case PLACE: {
                blockName = Announcer.capitalize(this.placeStack.getDisplayName().toLowerCase());
                return this.placeMessage.replace("{amount}", count + "").replace("{name}", count > 1.0f ? "blocks of " + blockName : blockName).replace(".0", "");
            }
            case EAT: {
                itemName = this.foodStack.getDisplayName();
                if (count > 1.0f && !itemName.endsWith("s")) {
                    itemName = itemName + "s";
                }
                return this.eatMessage.replace("{amount}", count + "").replace("{name}", itemName).replace(".0", "");
            }
            case WALK: {
                return this.walkMessage.replace("{blocks}", String.format("%.2f", Float.valueOf(count)) + "");
            }
        }
        return "[default]";
    }

    public static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public static enum AnnounceMode {
        Broadcast,
        Clientside;

    }

    public static enum Type {
        WALK,
        PLACE,
        BREAK,
        EAT;

    }
}
