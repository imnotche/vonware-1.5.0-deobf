package fat.vonware.manager;

import fat.vonware.event.events.Render2DEvent;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.Feature;
import fat.vonware.features.gui.VonwareGui;
import fat.vonware.features.modules.Module;
import fat.vonware.features.modules.client.AntiChainPop;
import fat.vonware.features.modules.client.ChatSuffix;
import fat.vonware.features.modules.client.ClickGui;
import fat.vonware.features.modules.client.CustomFont;
import fat.vonware.features.modules.client.HudEditor;
import fat.vonware.features.modules.client.Manager;
import fat.vonware.features.modules.client.Monitor;
import fat.vonware.features.modules.client.RPC;
import fat.vonware.features.modules.combat.AntiRegear;
import fat.vonware.features.modules.combat.AutoArmor;
import fat.vonware.features.modules.combat.AutoCity;
import fat.vonware.features.modules.combat.AutoConcrete;
import fat.vonware.features.modules.combat.AutoPot;
import fat.vonware.features.modules.combat.AutoShulker;
import fat.vonware.features.modules.combat.Blocker;
import fat.vonware.features.modules.combat.Burrow;
import fat.vonware.features.modules.combat.FutureFacePlace;
import fat.vonware.features.modules.combat.FutureTweaker;
import fat.vonware.features.modules.combat.HoleFill;
import fat.vonware.features.modules.combat.NewBurrow;
import fat.vonware.features.modules.combat.ObiPlacer;
import fat.vonware.features.modules.combat.Offhand;
import fat.vonware.features.modules.combat.Offhand2;
import fat.vonware.features.modules.combat.PistonPush;
import fat.vonware.features.modules.combat.Quiver;
import fat.vonware.features.modules.combatz.FutureAutoCrystal;
import fat.vonware.features.modules.combatz.FutureAutoTrap;
import fat.vonware.features.modules.combatz.FutureStep;
import fat.vonware.features.modules.combatz.FutureTickShift;
import fat.vonware.features.modules.combatz.PacketFly;
import fat.vonware.features.modules.combatz.Speed;
import fat.vonware.features.modules.combatz.Surround;
import fat.vonware.features.modules.exploit.AirPlace;
import fat.vonware.features.modules.exploit.AutoFrameDupe;
import fat.vonware.features.modules.exploit.Cornerclip;
import fat.vonware.features.modules.exploit.InstantMine;
import fat.vonware.features.modules.hud.Armor;
import fat.vonware.features.modules.hud.ArrayListHUD;
import fat.vonware.features.modules.hud.Coords;
import fat.vonware.features.modules.hud.Detect;
import fat.vonware.features.modules.hud.DotGod;
import fat.vonware.features.modules.hud.Greeter;
import fat.vonware.features.modules.hud.HeightLimiterData;
import fat.vonware.features.modules.hud.Info;
import fat.vonware.features.modules.hud.InventoryPreview;
import fat.vonware.features.modules.hud.PVPResources;
import fat.vonware.features.modules.hud.RubberbandDetect;
import fat.vonware.features.modules.hud.StatusEffect;
import fat.vonware.features.modules.hud.TargetHUD;
import fat.vonware.features.modules.hud.TextRadar;
import fat.vonware.features.modules.hud.TotemHUD;
import fat.vonware.features.modules.hud.Watermark;
import fat.vonware.features.modules.misc.Announcer;
import fat.vonware.features.modules.misc.AutoEat;
import fat.vonware.features.modules.misc.AutoEat2;
import fat.vonware.features.modules.misc.AutoLog;
import fat.vonware.features.modules.misc.Chat;
import fat.vonware.features.modules.misc.CoordsReply;
import fat.vonware.features.modules.misc.MiddleClick;
import fat.vonware.features.modules.misc.NameHider;
import fat.vonware.features.modules.misc.NoUnicodeLag;
import fat.vonware.features.modules.misc.PopCounter;
import fat.vonware.features.modules.misc.ShulkerSpy;
import fat.vonware.features.modules.misc.SmartDisconnect;
import fat.vonware.features.modules.misc.Spammer;
import fat.vonware.features.modules.misc.VisualRange;
import fat.vonware.features.modules.movement.Anchor;
import fat.vonware.features.modules.movement.FastSwim;
import fat.vonware.features.modules.movement.FastSwimRewrite;
import fat.vonware.features.modules.movement.FastWeb;
import fat.vonware.features.modules.movement.GroundSpeed;
import fat.vonware.features.modules.movement.HoleSnap;
import fat.vonware.features.modules.movement.InstantSpeed;
import fat.vonware.features.modules.movement.PearlPhase;
import fat.vonware.features.modules.movement.Phase;
import fat.vonware.features.modules.movement.Step;
import fat.vonware.features.modules.movement.StepBoost;
import fat.vonware.features.modules.movement.TickAcceleration;
import fat.vonware.features.modules.player.ChestSwap;
import fat.vonware.features.modules.player.FakePlayer;
import fat.vonware.features.modules.player.FreeLook;
import fat.vonware.features.modules.player.MultiTask;
import fat.vonware.features.modules.player.PacketXP;
import fat.vonware.features.modules.player.Scaffold;
import fat.vonware.features.modules.render.Ambience;
import fat.vonware.features.modules.render.AuraRender;
import fat.vonware.features.modules.render.BlockHighlight;
import fat.vonware.features.modules.render.BurrowESP;
import fat.vonware.features.modules.render.Chams;
import fat.vonware.features.modules.render.CrystalChams;
import fat.vonware.features.modules.render.CrystalOptimizer;
import fat.vonware.features.modules.render.CrystalSpawns;
import fat.vonware.features.modules.render.CustomSky;
import fat.vonware.features.modules.render.ESP;
import fat.vonware.features.modules.render.GlintModify;
import fat.vonware.features.modules.render.HandSwitch;
import fat.vonware.features.modules.render.HoleESP;
import fat.vonware.features.modules.render.ItemNametags;
import fat.vonware.features.modules.render.KillEffects;
import fat.vonware.features.modules.render.LogoutSpots;
import fat.vonware.features.modules.render.Nametags;
import fat.vonware.features.modules.render.NoRender;
import fat.vonware.features.modules.render.PearlNametags;
import fat.vonware.features.modules.render.PlayerAnimation;
import fat.vonware.features.modules.render.PopChams;
import fat.vonware.features.modules.render.PopParticles;
import fat.vonware.features.modules.render.PortalESP;
import fat.vonware.features.modules.render.ShulkerViewer;
import fat.vonware.features.modules.render.Skeleton;
import fat.vonware.features.modules.render.SmallShield;
import fat.vonware.features.modules.render.SwingSpeed;
import fat.vonware.features.modules.render.Trails;
import fat.vonware.features.modules.render.Trajectories;
import fat.vonware.features.modules.render.Weather;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import org.lwjgl.input.Keyboard;

public class ModuleManager
extends Feature {
    public ArrayList<Module> modules = new ArrayList();
    public List<Module> sortedModules = new ArrayList<Module>();
    public List<String> sortedModulesABC = new ArrayList<String>();

    public void init() {
        this.modules.add(new ClickGui());
        this.modules.add(new HudEditor());
        this.modules.add(new RPC());
        this.modules.add(new CustomFont());
        this.modules.add(new ChatSuffix());
        this.modules.add(new NoUnicodeLag());
        this.modules.add(new VisualRange());
        this.modules.add(new Monitor());
        this.modules.add(new AntiChainPop());
        this.modules.add(new Manager());
        this.modules.add(new FutureAutoCrystal());
        this.modules.add(new Speed());
        this.modules.add(new FutureStep());
        this.modules.add(new Surround());
        this.modules.add(new FutureAutoTrap());
        this.modules.add(new PacketFly());
        this.modules.add(new Watermark());
        this.modules.add(new Detect());
        this.modules.add(new StatusEffect());
        this.modules.add(new InventoryPreview());
        this.modules.add(new TextRadar());
        this.modules.add(new TotemHUD());
        this.modules.add(new PVPResources());
        this.modules.add(new Coords());
        this.modules.add(new Greeter());
        this.modules.add(new DotGod());
        this.modules.add(new Armor());
        this.modules.add(new TargetHUD());
        this.modules.add(new RubberbandDetect());
        this.modules.add(new ArrayListHUD());
        this.modules.add(new Info());
        this.modules.add(new HeightLimiterData());
        this.modules.add(new FutureFacePlace());
        this.modules.add(new HoleFill());
        this.modules.add(new AutoShulker());
        this.modules.add(new AutoConcrete());
        this.modules.add(new Burrow());
        this.modules.add(new FutureTweaker());
        this.modules.add(new Blocker());
        this.modules.add(new AntiRegear());
        this.modules.add(new AutoPot());
        this.modules.add(new PistonPush());
        this.modules.add(new Quiver());
        this.modules.add(new Offhand());
        this.modules.add(new Offhand2());
        this.modules.add(new AutoCity());
        this.modules.add(new AutoArmor());
        this.modules.add(new ObiPlacer());
        this.modules.add(new Cornerclip());
        this.modules.add(new AutoFrameDupe());
        this.modules.add(new AirPlace());
        this.modules.add(new Announcer());
        this.modules.add(new PopCounter());
        this.modules.add(new AutoLog());
        this.modules.add(new NewBurrow());
        this.modules.add(new NameHider());
        this.modules.add(new Spammer());
        this.modules.add(new MiddleClick());
        this.modules.add(new SmartDisconnect());
        this.modules.add(new CoordsReply());
        this.modules.add(new AutoEat2());
        this.modules.add(new ShulkerSpy());
        this.modules.add(new Chat());
        this.modules.add(new AutoEat());
        this.modules.add(new InstantSpeed());
        this.modules.add(new FastSwimRewrite());
        this.modules.add(new PearlPhase());
        this.modules.add(new StepBoost());
        this.modules.add(new Anchor());
        this.modules.add(new HoleSnap());
        this.modules.add(new Phase());
        this.modules.add(new FastSwim());
        this.modules.add(new FastWeb());
        this.modules.add(new TickAcceleration());
        this.modules.add(new FutureTickShift());
        this.modules.add(new GroundSpeed());
        this.modules.add(new Step());
        this.modules.add(new MultiTask());
        this.modules.add(new ChestSwap());
        this.modules.add(new FakePlayer());
        this.modules.add(new FreeLook());
        this.modules.add(new InstantMine());
        this.modules.add(new HandSwitch());
        this.modules.add(new PacketXP());
        this.modules.add(new Scaffold());
        this.modules.add(new ESP());
        this.modules.add(new CrystalOptimizer());
        this.modules.add(new PortalESP());
        this.modules.add(new PlayerAnimation());
        this.modules.add(new Chams());
        this.modules.add(new Nametags());
        this.modules.add(new AuraRender());
        this.modules.add(new LogoutSpots());
        this.modules.add(new PopParticles());
        this.modules.add(new PearlNametags());
        this.modules.add(new CustomSky());
        this.modules.add(new ItemNametags());
        this.modules.add(new BurrowESP());
        this.modules.add(new SwingSpeed());
        this.modules.add(new Skeleton());
        this.modules.add(new NoRender());
        this.modules.add(new CrystalSpawns());
        this.modules.add(new HoleESP());
        this.modules.add(new Ambience());
        this.modules.add(new PopChams());
        this.modules.add(new BlockHighlight());
        this.modules.add(new ShulkerViewer());
        this.modules.add(new SmallShield());
        this.modules.add(new Weather());
        this.modules.add(new KillEffects());
        this.modules.add(new Trails());
        this.modules.add(new GlintModify());
        this.modules.add(new CrystalChams());
        this.modules.add(new Trajectories());
    }

    public Module getModuleByName(String name) {
        int size = this.modules.size();
        for (int i = 0; i < size; ++i) {
            Module module = this.modules.get(i);
            if (!module.getName().equalsIgnoreCase(name)) continue;
            return module;
        }
        return null;
    }

    public <T extends Module> T getModuleByClass(Class<T> clazz) {
        int size = this.modules.size();
        for (int i = 0; i < size; ++i) {
            Module module = this.modules.get(i);
            if (!clazz.isInstance(module)) continue;
            return (T)module;
        }
        return null;
    }

    public ArrayList<Module> getModules() {
        return this.modules;
    }

    public void enableModule(Class<Module> clazz) {
        Module module = this.getModuleByClass(clazz);
        if (module != null) {
            module.enable();
        }
    }

    public void disableModule(Class<Module> clazz) {
        Module module = this.getModuleByClass(clazz);
        if (module != null) {
            module.disable();
        }
    }

    public void enableModule(String name) {
        Module module = this.getModuleByName(name);
        if (module != null) {
            module.enable();
        }
    }

    public void disableModule(String name) {
        Module module = this.getModuleByName(name);
        if (module != null) {
            module.disable();
        }
    }

    public boolean isModuleEnabled(String name) {
        Module module = this.getModuleByName(name);
        return module != null && module.isOn();
    }

    public boolean isModuleEnabled(Class<? extends Module> clazz) {
        Module module = this.getModuleByClass(clazz);
        return module != null && module.isOn();
    }

    public Module getModuleByDisplayName(String displayName) {
        for (Module module : this.modules) {
            if (!module.getDisplayName().equalsIgnoreCase(displayName)) continue;
            return module;
        }
        return null;
    }

    public ArrayList<Module> getEnabledModules() {
        ArrayList<Module> enabledModules = new ArrayList<Module>();
        for (Module module : this.modules) {
            if (!module.isEnabled()) continue;
            enabledModules.add(module);
        }
        return enabledModules;
    }

    public ArrayList<String> getEnabledModulesName() {
        ArrayList<String> enabledModules = new ArrayList<String>();
        for (Module module : this.modules) {
            if (!module.isEnabled() || !module.isDrawn()) continue;
            enabledModules.add(module.getFullArrayString());
        }
        return enabledModules;
    }

    public ArrayList<Module> getModulesByCategory(Module.Category category) {
        ArrayList<Module> modulesCategory = new ArrayList<Module>();
        this.modules.forEach(module -> {
            if (module.getCategory() == category) {
                modulesCategory.add(module);
            }
        });
        return modulesCategory;
    }

    public List<Module.Category> getCategories() {
        return Arrays.asList(Module.Category.values());
    }

    public void onLoad() {
        this.modules.stream().filter(Module::listening).forEach(arg_0 -> MinecraftForge.EVENT_BUS.register(arg_0));
        this.modules.forEach(Module::onLoad);
    }

    public void onUpdate() {
        this.modules.stream().filter(Feature::isEnabled).forEach(Module::onUpdate);
    }

    public void onTick() {
        this.modules.stream().filter(Feature::isEnabled).forEach(Module::onTick);
    }

    public void onRender2D(Render2DEvent event) {
        this.modules.stream().filter(Feature::isEnabled).forEach(module -> module.onRender2D(event));
    }

    public void onRender3D(Render3DEvent event) {
        this.modules.stream().filter(Feature::isEnabled).forEach(module -> module.onRender3D(event));
    }

    public void sortModules(boolean reverse) {
        this.sortedModules = this.getEnabledModules().stream().filter(Module::isDrawn).sorted(Comparator.comparing(module -> this.renderer.getStringWidth(module.getFullArrayString()) * (reverse ? -1 : 1))).collect(Collectors.toList());
    }

    public void sortModulesABC() {
        this.sortedModulesABC = new ArrayList<String>(this.getEnabledModulesName());
        this.sortedModulesABC.sort(String.CASE_INSENSITIVE_ORDER);
    }

    public void onLogout() {
        this.modules.forEach(Module::onLogout);
    }

    public void onLogin() {
        this.modules.forEach(Module::onLogin);
    }

    public void onUnload() {
        this.modules.forEach(arg_0 -> MinecraftForge.EVENT_BUS.unregister(arg_0));
        this.modules.forEach(Module::onUnload);
    }

    public void onUnloadPost() {
        for (Module module : this.modules) {
            module.enabled.setValue(false);
        }
    }

    public void onKeyPressed(int eventKey) {
        if (eventKey == 0 || !Keyboard.getEventKeyState() || ModuleManager.mc.currentScreen instanceof VonwareGui) {
            return;
        }
        this.modules.forEach(module -> {
            if (module.getBind().getKey() == eventKey) {
                module.toggle();
            }
        });
    }
}
