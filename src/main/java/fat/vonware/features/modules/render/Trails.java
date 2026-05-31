package fat.vonware.features.modules.render;

import fat.vonware.event.events.PacketEvent;
import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.RenderUtil;
import fat.vonware.util.Trails.AnimationMode;
import fat.vonware.util.Trails.TimeAnimation;
import fat.vonware.util.Trails.Trace;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.network.play.server.SPacketDestroyEntities;
import net.minecraft.network.play.server.SPacketSpawnObject;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class Trails
extends Module {
    public static final Vec3d ORIGIN = new Vec3d(8.0, 64.0, 8.0);
    private final Setting<Boolean> arrows = new Setting<Boolean>("Arrows", true);
    private final Setting<Boolean> pearls = new Setting<Boolean>("Pearls", true);
    private final Setting<Boolean> snowballs = new Setting<Boolean>("Snowballs", true);
    private final Setting<Integer> time = new Setting<Integer>("Time", 1, 1, 10);
    private final Setting<Integer> red = new Setting<Integer>("Red", 100, 0, 255);
    private final Setting<Integer> green = new Setting<Integer>("Green", 24, 0, 255);
    private final Setting<Integer> blue = new Setting<Integer>("Blue", 250, 0, 255);
    private final Setting<Integer> alpha = new Setting<Integer>("Alpha", 230, 0, 255);
    private final Setting<Float> width = new Setting<Float>("Width", Float.valueOf(1.6f), Float.valueOf(0.1f), Float.valueOf(5.0f));
    protected Map<Integer, TimeAnimation> ids = new ConcurrentHashMap<Integer, TimeAnimation>();
    protected Map<Integer, List<Trace>> traceLists = new ConcurrentHashMap<Integer, List<Trace>>();
    protected Map<Integer, Trace> traces = new ConcurrentHashMap<Integer, Trace>();

    public Trails() {
        super("Trails", "Trails2", Module.Category.RENDER, true, false, false);
        this.register(this.arrows);
        this.register(this.pearls);
        this.register(this.snowballs);
        this.register(this.time);
        this.register(this.red);
        this.register(this.green);
        this.register(this.blue);
        this.register(this.alpha);
        this.register(this.width);
    }

    @Override
    public void onUpdate() {
        if (Trails.fullNullCheck()) {
            return;
        }
        if (this.ids.keySet().isEmpty()) {
            return;
        }
        for (Integer id : this.ids.keySet()) {
            if (id == null) continue;
            if (Trails.mc.world.loadedEntityList == null) {
                return;
            }
            if (Trails.mc.world.loadedEntityList.isEmpty()) {
                return;
            }
            Trace idTrace = this.traces.get(id);
            Entity entity = Trails.mc.world.getEntityByID(id.intValue());
            if (entity != null) {
                List<Trace.TracePos> trace;
                Vec3d vec3d;
                Vec3d vec = entity.getPositionVector();
                if (vec.equals((Object)ORIGIN)) continue;
                if (!this.traces.containsKey(id) || idTrace == null) {
                    this.traces.put(id, new Trace(0, null, Trails.mc.world.provider.getDimensionType(), vec, new ArrayList<Trace.TracePos>()));
                    idTrace = this.traces.get(id);
                }
                Vec3d vec3d2 = vec3d = (trace = idTrace.getTrace()).isEmpty() ? vec : trace.get(trace.size() - 1).getPos();
                if (!trace.isEmpty() && (vec.distanceTo(vec3d) > 100.0 || idTrace.getType() != Trails.mc.world.provider.getDimensionType())) {
                    this.traceLists.get(id).add(idTrace);
                    trace = new ArrayList<Trace.TracePos>();
                    this.traces.put(id, new Trace(this.traceLists.get(id).size() + 1, null, Trails.mc.world.provider.getDimensionType(), vec, new ArrayList<Trace.TracePos>()));
                }
                if (trace.isEmpty() || !vec.equals((Object)vec3d)) {
                    trace.add(new Trace.TracePos(vec));
                }
            }
            TimeAnimation animation = this.ids.get(id);
            if (entity instanceof EntityArrow && (entity.onGround || entity.collided || !entity.isAirBorne)) {
                animation.play();
            }
            if (animation == null || (double)this.alpha.getValue().intValue() - animation.getCurrent() > 0.0) continue;
            animation.stop();
            this.ids.remove(id);
            this.traceLists.remove(id);
            this.traces.remove(id);
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof SPacketSpawnObject) {
            SPacketSpawnObject packet = (SPacketSpawnObject)event.getPacket();
            if (this.pearls.getValue() != false && packet.getType() == 65 || this.arrows.getValue() != false && packet.getType() == 60 || this.snowballs.getValue().booleanValue() && packet.getType() == 61) {
                TimeAnimation animation = new TimeAnimation(this.time.getValue() * 1000, 0.0, this.alpha.getValue().intValue(), false, AnimationMode.LINEAR);
                animation.stop();
                this.ids.put(packet.getEntityID(), animation);
                this.traceLists.put(packet.getEntityID(), new ArrayList());
                this.traces.put(packet.getEntityID(), new Trace(0, null, Trails.mc.world.provider.getDimensionType(), new Vec3d(packet.getX(), packet.getY(), packet.getZ()), new ArrayList<Trace.TracePos>()));
            }
        }
        if (event.getPacket() instanceof SPacketDestroyEntities) {
            for (int id : ((SPacketDestroyEntities)event.getPacket()).getEntityIDs()) {
                if (!this.ids.containsKey(id)) continue;
                this.ids.get(id).play();
            }
        }
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (Trails.fullNullCheck()) {
            return;
        }
        RenderUtil.prepareGL3D();
        for (Map.Entry<Integer, List<Trace>> entry : this.traceLists.entrySet()) {
            GL11.glLineWidth((float)this.width.getValue().floatValue());
            TimeAnimation animation = this.ids.get(entry.getKey());
            animation.add(event.getPartialTicks());
            GL11.glColor4f((float)((float)this.red.getValue().intValue() / 255.0f), (float)((float)this.green.getValue().intValue() / 255.0f), (float)((float)this.blue.getValue().intValue() / 255.0f), (float)MathHelper.clamp((float)((float)((double)((float)this.alpha.getValue().intValue() / 255.0f) - animation.getCurrent() / 255.0)), (float)0.0f, (float)255.0f));
            entry.getValue().forEach(trace -> {
                GL11.glBegin((int)3);
                trace.getTrace().forEach(this::renderVec);
                GL11.glEnd();
            });
            GL11.glColor4f((float)((float)this.red.getValue().intValue() / 255.0f), (float)((float)this.green.getValue().intValue() / 255.0f), (float)((float)this.blue.getValue().intValue() / 255.0f), (float)MathHelper.clamp((float)((float)((double)((float)this.alpha.getValue().intValue() / 255.0f) - animation.getCurrent() / 255.0)), (float)0.0f, (float)255.0f));
            GL11.glBegin((int)3);
            Trace trace2 = this.traces.get(entry.getKey());
            if (trace2 != null) {
                trace2.getTrace().forEach(this::renderVec);
            }
            GL11.glEnd();
        }
        RenderUtil.releaseGL3D();
    }

    private void renderVec(Trace.TracePos tracePos) {
        double x = tracePos.getPos().x - Trails.mc.getRenderManager().renderPosX;
        double y = tracePos.getPos().y - Trails.mc.getRenderManager().renderPosY;
        double z = tracePos.getPos().z - Trails.mc.getRenderManager().renderPosZ;
        GL11.glVertex3d((double)x, (double)y, (double)z);
    }
}
