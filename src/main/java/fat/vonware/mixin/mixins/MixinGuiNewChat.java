package fat.vonware.mixin.mixins;

import fat.vonware.features.modules.misc.Chat;
import java.util.List;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={GuiNewChat.class})
public class MixinGuiNewChat
extends Gui {
    @Redirect(method={"drawChat"}, at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V"))
    private void drawRectHook(int left, int top, int right, int bottom, int color) {
        Gui.drawRect((int)left, (int)top, (int)right, (int)bottom, (int)(Chat.getInstance().isOn() && Chat.getInstance().clean.getValue() != false ? 0 : color));
    }

    @Redirect(method={"setChatLine"}, at=@At(value="INVOKE", target="Ljava/util/List;size()I", ordinal=0))
    public int drawnChatLinesSize(List<ChatLine> list) {
        return Chat.getInstance().isOn() && Chat.getInstance().infinite.getValue() != false ? -2147483647 : list.size();
    }

    @Redirect(method={"setChatLine"}, at=@At(value="INVOKE", target="Ljava/util/List;size()I", ordinal=2))
    public int chatLinesSize(List<ChatLine> list) {
        return Chat.getInstance().isOn() && Chat.getInstance().infinite.getValue() != false ? -2147483647 : list.size();
    }
}
