package fat.vonware.features.modules;

import com.mojang.realmsclient.gui.ChatFormatting;
import fat.vonware.Vonware;
import fat.vonware.event.events.ClientEvent;
import fat.vonware.event.events.Render2DEvent;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.Feature;
import fat.vonware.features.command.Command;
import fat.vonware.features.modules.client.Manager;
import fat.vonware.features.modules.hud.ArrayListHUD;
import fat.vonware.features.setting.Bind;
import fat.vonware.features.setting.Setting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;

public class Module
extends Feature {
    private final String description;
    private final Category category;
    public Setting<Boolean> enabled = this.register(new Setting<Boolean>("Enabled", false));
    public Setting<Boolean> drawn = this.register(new Setting<Boolean>("Drawn", true));
    public Setting<Bind> bind = this.register(new Setting<Bind>("Keybind", new Bind(-1)));
    public Setting<String> displayName;
    public boolean hasListener;
    public boolean alwaysListening;
    public boolean hidden;
    public float arrayListOffset = 0.0f;
    public float arrayListVOffset = 0.0f;
    public float offset;
    public float vOffset;
    public boolean sliding;

    public Module(String name, String description, Category category, boolean hasListener, boolean hidden, boolean alwaysListening) {
        super(name);
        this.displayName = this.register(new Setting<String>("DisplayName", name));
        this.description = description;
        this.category = category;
        this.hasListener = hasListener;
        this.hidden = hidden;
        this.alwaysListening = alwaysListening;
    }

    public boolean isSliding() {
        return this.sliding;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onToggle() {
    }

    public void onLoad() {
    }

    public void onTick() {
    }

    public void onLogin() {
    }

    public void onLogout() {
    }

    public void onUpdate() {
    }

    public void onRender2D(Render2DEvent event) {
    }

    public void onRender3D(Render3DEvent event) {
    }

    public void onUnload() {
    }

    public String getDisplayInfo() {
        return null;
    }

    public String getArrayListInfo() {
        return (ArrayListHUD.getInstance().space.getValue() != false ? Vonware.textManager.capitalSpace(this.getDisplayName()) : this.getDisplayName()) + ChatFormatting.GRAY + (this.getInfo() != null ? " [" + ChatFormatting.WHITE + this.getInfo() + ChatFormatting.GRAY + "]" : "");
    }

    public String getFullArrayString() {
        return this.getDisplayName() + ChatFormatting.GRAY + (this.getDisplayInfo() != null ? " [" + ChatFormatting.WHITE + this.getDisplayInfo() + ChatFormatting.GRAY + "]" : "");
    }

    public boolean isOn() {
        return this.enabled.getValue();
    }

    public boolean isOff() {
        return this.enabled.getValue() == false;
    }

    public void setEnabled(boolean enabled) {
        if (enabled) {
            this.enable();
        } else {
            this.disable();
        }
    }

    public void enable() {
        this.enabled.setValue(Boolean.TRUE);
        this.onToggle();
        this.onEnable();
        Module.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion((ITextComponent)this.getNotifierOn(), 1);
        if (this.isOn() && this.hasListener && !this.alwaysListening) {
            MinecraftForge.EVENT_BUS.register((Object)this);
        }
    }

    public void disable() {
        if (this.hasListener && !this.alwaysListening) {
            MinecraftForge.EVENT_BUS.unregister((Object)this);
        }
        this.enabled.setValue(false);
        Module.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion((ITextComponent)this.getNotifierOff(), 1);
        this.onToggle();
        this.onDisable();
    }

    public TextComponentString getNotifierOn() {
        if (Manager.getInstance().isEnabled()) {
            switch (Manager.getInstance().notifier.getValue()) {
                case Vonware: {
                    TextComponentString text = new TextComponentString(Vonware.commandManager.getClientMessage() + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.GRAY + " has been" + ChatFormatting.GREEN + ChatFormatting.BOLD + " enabled!");
                    return text;
                }
                case Cartel: {
                    TextComponentString text = new TextComponentString(TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.AQUA + " was" + ChatFormatting.GREEN + ChatFormatting.BOLD + " enabled!");
                    return text;
                }
                case Future: {
                    TextComponentString text = new TextComponentString(ChatFormatting.RED + "[Future] " + ChatFormatting.GRAY + this.getDisplayName() + " toggled " + ChatFormatting.GREEN + "on" + ChatFormatting.GRAY + ".");
                    return text;
                }
                case GhostMafiaClient: {
                    TextComponentString text = new TextComponentString(Vonware.commandManager.getClientMessage() + ChatFormatting.BLACK + "<GhostMafiaClient> " + ChatFormatting.WHITE + this.getDisplayName() + ChatFormatting.GRAY + " was" + ChatFormatting.GREEN + ChatFormatting.BOLD + " enabled!");
                    return text;
                }
                case DotGod: {
                    TextComponentString text = new TextComponentString(ChatFormatting.DARK_PURPLE + "[" + ChatFormatting.LIGHT_PURPLE + "DotGod.CC" + ChatFormatting.DARK_PURPLE + "] " + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.LIGHT_PURPLE + " was " + ChatFormatting.GREEN + "enabled.");
                    return text;
                }
                case CatmiFan: {
                    TextComponentString text = new TextComponentString(ChatFormatting.WHITE + "[Catmi] " + ChatFormatting.GREEN + this.getDisplayName() + " enabled.");
                    return text;
                }
            }
        }
        TextComponentString text = new TextComponentString(Vonware.commandManager.getClientMessage() + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.GRAY + " has been" + ChatFormatting.GREEN + ChatFormatting.BOLD + " enabled!");
        return text;
    }

    public TextComponentString getNotifierOff() {
        if (Manager.getInstance().isEnabled()) {
            switch (Manager.getInstance().notifier.getValue()) {
                case Vonware: {
                    TextComponentString text = new TextComponentString(Vonware.commandManager.getClientMessage() + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.GRAY + " has been" + ChatFormatting.RED + ChatFormatting.BOLD + " disabled!");
                    return text;
                }
                case Cartel: {
                    TextComponentString text = new TextComponentString(TextFormatting.DARK_AQUA + "[" + TextFormatting.AQUA + Vonware.MODNAME + TextFormatting.DARK_AQUA + "] " + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.AQUA + " was" + ChatFormatting.RED + ChatFormatting.BOLD + " disabled!");
                    return text;
                }
                case Future: {
                    TextComponentString text = new TextComponentString(ChatFormatting.RED + "[Future] " + ChatFormatting.GRAY + this.getDisplayName() + " toggled " + ChatFormatting.RED + "off" + ChatFormatting.GRAY + ".");
                    return text;
                }
                case GhostMafiaClient: {
                    TextComponentString text = new TextComponentString(Vonware.commandManager.getClientMessage() + ChatFormatting.BLACK + "<GhostMafiaClient> " + ChatFormatting.WHITE + this.getDisplayName() + ChatFormatting.GRAY + " was" + ChatFormatting.RED + ChatFormatting.BOLD + " disabled!");
                    return text;
                }
                case DotGod: {
                    TextComponentString text = new TextComponentString(ChatFormatting.DARK_PURPLE + "[" + ChatFormatting.LIGHT_PURPLE + "DotGod.CC" + ChatFormatting.DARK_PURPLE + "] " + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.LIGHT_PURPLE + " was " + ChatFormatting.RED + "disabled.");
                    return text;
                }
                case CatmiFan: {
                    TextComponentString text = new TextComponentString(ChatFormatting.WHITE + "[Catmi] " + ChatFormatting.RED + this.getDisplayName() + " disabled.");
                    return text;
                }
            }
        }
        TextComponentString text = new TextComponentString(Vonware.commandManager.getClientMessage() + ChatFormatting.DARK_AQUA + this.getDisplayName() + ChatFormatting.GRAY + " has been" + ChatFormatting.RED + ChatFormatting.BOLD + " disabled!");
        return text;
    }

    public void toggle() {
        ClientEvent event = new ClientEvent(!this.isEnabled() ? 1 : 0, this);
        MinecraftForge.EVENT_BUS.post((Event)event);
        if (!event.isCanceled()) {
            this.setEnabled(!this.isEnabled());
        }
    }

    public String getDisplayName() {
        return this.displayName.getValue();
    }

    public void setDisplayName(String name) {
        Module module = Vonware.moduleManager.getModuleByDisplayName(name);
        Module originalModule = Vonware.moduleManager.getModuleByName(name);
        if (module == null && originalModule == null) {
            Command.sendMessage(this.getDisplayName() + ", name: " + this.getName() + ", has been renamed to: " + name);
            this.displayName.setValue(name);
            return;
        }
        Command.sendMessage(ChatFormatting.RED + "A module of this name already exists.");
    }

    public String getDescription() {
        return this.description;
    }

    public boolean isDrawn() {
        return this.drawn.getValue();
    }

    public void setDrawn(boolean drawn) {
        this.drawn.setValue(drawn);
    }

    public Category getCategory() {
        return this.category;
    }

    public String getInfo() {
        return null;
    }

    public Bind getBind() {
        return this.bind.getValue();
    }

    public void setBind(int key) {
        this.bind.setValue(new Bind(key));
    }

    public boolean listening() {
        return this.hasListener && this.isOn() || this.alwaysListening;
    }

    public static enum Category {
        COMBAT("Combat"),
        EXPLOIT("Exploit"),
        MISC("Misc"),
        PLAYER("Player"),
        MOVEMENT("Movement"),
        RENDER("Render"),
        COMBATZ("Secret"),
        HUD("HUD"),
        CLIENT("Client");

        private final String name;

        private Category(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }
    }
}
