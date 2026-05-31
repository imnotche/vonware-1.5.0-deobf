package fat.vonware.features.modules.render;

import fat.vonware.event.events.Render3DEvent;
import fat.vonware.features.modules.Module;
import fat.vonware.features.setting.Setting;
import fat.vonware.util.ColorUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import org.lwjgl.opengl.GL11;

public class CrystalSpawns
extends Module {
    private static CrystalSpawns INSTANCE = new CrystalSpawns();
    private final Setting<Boolean> Rainbow = new Setting<Boolean>("Rainbow", true);
    private final Setting<Integer> Red = new Setting<Integer>("Red", 150, 0, 255);
    private final Setting<Integer> Green = new Setting<Integer>("Green", 0, 0, 255);
    private final Setting<Integer> Blue = new Setting<Integer>("Blue", 150, 0, 255);
    public static HashMap<UUID, Thingering> thingers = new HashMap();

    public CrystalSpawns() {
        super("C-Spawns", "CrystalSpawns", Module.Category.RENDER, true, false, false);
        this.register(this.Rainbow);
        this.register(this.Red);
        this.register(this.Green);
        this.register(this.Blue);
        this.setInstance();
    }

    public static CrystalSpawns getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new CrystalSpawns();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    @Override
    public void onUpdate() {
        for (Entity entity : CrystalSpawns.mc.world.loadedEntityList) {
            if (!(entity instanceof EntityEnderCrystal) || thingers.containsKey(entity.getUniqueID())) continue;
            thingers.put(entity.getUniqueID(), new Thingering(this, entity));
            CrystalSpawns.thingers.get(entity.getUniqueID()).starTime = System.currentTimeMillis();
        }
    }

    @Override
    public void onRender3D(Render3DEvent eventRender3D) {
        if (CrystalSpawns.mc.player == null || CrystalSpawns.mc.world == null) {
            return;
        }
        for (Map.Entry<UUID, Thingering> entry : thingers.entrySet()) {
            if (System.currentTimeMillis() - entry.getValue().starTime >= 1500L) continue;
            float opacity = Float.intBitsToFloat(Float.floatToIntBits(1.2886874E38f) ^ 0x7EC1E66F);
            long time = System.currentTimeMillis();
            long duration = time - entry.getValue().starTime;
            if (duration < 1500L) {
                opacity = Float.intBitsToFloat(Float.floatToIntBits(13.7902155f) ^ 0x7EDCA4B9) - (float)duration / Float.intBitsToFloat(Float.floatToIntBits(6.1687006E-4f) ^ 0x7E9A3573);
            }
            CrystalSpawns.drawCircle(entry.getValue().entity, eventRender3D.getPartialTicks(), Double.longBitsToDouble(Double.doubleToLongBits(205.3116845075892) ^ 0x7F89A9F951C9D87FL), (float)(System.currentTimeMillis() - entry.getValue().starTime) / Float.intBitsToFloat(Float.floatToIntBits(0.025765074f) ^ 0x7E1B1147), opacity);
        }
    }

    public static void drawCircle(Entity entity, float partialTicks, double rad, float plusY, float alpha) {
        GL11.glPushMatrix();
        GL11.glDisable(3553);
        CrystalSpawns.startSmooth();
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glLineWidth(Float.intBitsToFloat(Float.floatToIntBits(0.8191538f) ^ 0x7F11B410));
        GL11.glBegin(3);
        double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)partialTicks - CrystalSpawns.mc.getRenderManager().viewerPosX;
        double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)partialTicks - CrystalSpawns.mc.getRenderManager().viewerPosY;
        double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)partialTicks - CrystalSpawns.mc.getRenderManager().viewerPosZ;
        for (int i = 0; i <= 90; ++i) {
            if (CrystalSpawns.getInstance().Rainbow.getValue().booleanValue()) {
                GL11.glColor4f((float)ColorUtil.rainbow(50).getRed() / 255.0f, (float)ColorUtil.rainbow(50).getGreen() / 255.0f, (float)ColorUtil.rainbow(50).getBlue() / 255.0f, alpha);
            } else {
                GL11.glColor4f((float)CrystalSpawns.getInstance().Red.getValue().intValue() / 255.0f, (float)CrystalSpawns.getInstance().Green.getValue().intValue() / 255.0f, (float)CrystalSpawns.getInstance().Blue.getValue().intValue() / 255.0f, alpha);
            }
            GL11.glVertex3d(x + rad * Math.cos((double)i * Double.longBitsToDouble(Double.doubleToLongBits(0.038923223119235344) ^ 0x7FBACC45F0F011C7L) / Double.longBitsToDouble(Double.doubleToLongBits(0.010043755046771538) ^ 0x7FC211D1FBA3AC6BL)), y + (double)(plusY / Float.intBitsToFloat(Float.floatToIntBits(0.13022153f) ^ 0x7F2558CB)), z + rad * Math.sin((double)i * Double.longBitsToDouble(Double.doubleToLongBits(0.012655047216797511) ^ 0x7F90CB18FB234FBFL) / Double.longBitsToDouble(Double.doubleToLongBits(0.00992417958121009) ^ 0x7FC2D320D5ED6BD3L)));
        }
        GL11.glEnd();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        CrystalSpawns.endSmooth();
        GL11.glEnable(3553);
        GL11.glPopMatrix();
    }

    public static void startSmooth() {
        GL11.glEnable(2848);
        GL11.glEnable(2881);
        GL11.glEnable(2832);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glHint(3154, 4354);
        GL11.glHint(3155, 4354);
        GL11.glHint(3153, 4354);
    }

    public static void endSmooth() {
        GL11.glDisable(2848);
        GL11.glDisable(2881);
        GL11.glEnable(2832);
    }

    public static class Thingering {
        public Entity entity;
        public long starTime;
        public CrystalSpawns this$0;

        public Thingering(CrystalSpawns this$0, Entity entity) {
            this.this$0 = this$0;
            this.entity = entity;
            this.starTime = 0L;
        }
    }
}
