package fat.vonware.features.modules.misc;

import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.TextUtil;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Chat
extends Module {
    public Setting<Boolean> clean = new Setting<Boolean>("Clean", true);
    public Setting<Boolean> greenText = new Setting<Boolean>("Green Text", false);
    public Setting<Boolean> infinite = new Setting<Boolean>("Infinite", false);
    public Setting<Boolean> time = new Setting<Boolean>("TimeStamps", false);
    public final Setting<Bracket> bracket = new Setting<Bracket>("Bracket", Bracket.TRIANGLE, v -> this.time.getValue());
    public final Setting<TextUtil.Color> bracketColor = new Setting<TextUtil.Color>("BracketColor", TextUtil.Color.DARK_AQUA, v -> this.time.getValue());
    public final Setting<TextUtil.Color> timeColor = new Setting<TextUtil.Color>("TimeColor", TextUtil.Color.AQUA, v -> this.time.getValue());
    private static Chat INSTANCE;

    public Chat() {
        super("Chat", "", Module.Category.MISC, true, false, false);
        this.register(this.clean);
        this.register(this.greenText);
        this.register(this.infinite);
        this.register(this.time);
        this.register(this.bracket);
        this.register(this.bracketColor);
        this.register(this.timeColor);
        this.setInstance();
    }

    @SubscribeEvent
    public void onClientChatReceived(ClientChatReceivedEvent event) {
        if (this.time.getValue().booleanValue()) {
            Date date = new Date();
            SimpleDateFormat dateFormatter = new SimpleDateFormat("HH:mm");
            String strDate = dateFormatter.format(date);
            String leBracket1 = this.bracket.getValue() == Bracket.TRIANGLE ? "<" : "[";
            String leBracket2 = this.bracket.getValue() == Bracket.TRIANGLE ? ">" : "]";
            String bracketStart = TextUtil.coloredString(leBracket1, this.bracketColor.getValue());
            String bracketEnd = TextUtil.coloredString(leBracket2, this.bracketColor.getValue());
            String timestamp = TextUtil.coloredString(strDate, this.timeColor.getValue());
            TextComponentString time = new TextComponentString(bracketStart + timestamp + bracketEnd + " ");
            event.setMessage(time.appendSibling(event.getMessage()));
        }
    }

    private void setInstance() {
        INSTANCE = this;
    }

    public static Chat getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Chat();
        }
        return INSTANCE;
    }

    @SubscribeEvent
    public void onChatMessage(ClientChatEvent event) {
        String message;
        String newMessage = message = event.getMessage();
        if (this.greenText.getValue().booleanValue()) {
            if (message.startsWith("/") || message.startsWith("!") || message.startsWith("+") || message.startsWith(".") || message.startsWith(",") || message.startsWith("-")) {
                return;
            }
            newMessage = "> " + newMessage;
        }
        event.setMessage(newMessage);
    }

    public static enum Bracket {
        SQUARE,
        TRIANGLE;

    }
}
