package fat.vonware.features.gui.particle;

import fat.vonware.features.gui.particle.Particle;
import fat.vonware.features.modules.client.ClickGui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ParticleSystem {
    private static final float SPEED = 0.1f;
    private final List<Particle> particleList = new ArrayList<Particle>();

    public ParticleSystem(int initAmount) {
        this.addParticles(initAmount);
    }

    public void addParticles(int n) {
        for (int i = 0; i < n; ++i) {
            this.particleList.add(Particle.generateParticle());
        }
    }

    public static double distance(float x, float y, float x1, float y1) {
        return Math.sqrt((x - x1) * (x - x1) + (y - y1) * (y - y1));
    }

    public void tick(int delta) {
        for (Particle particle : this.particleList) {
            particle.tick(delta, 0.1f);
        }
    }

    private void drawLine(float f, float f2, float f3, float f4, float r, float g, float b, float a) {
        GL11.glColor4f((float)r, (float)g, (float)b, (float)a);
        GL11.glLineWidth((float)0.5f);
        GL11.glBegin((int)1);
        GL11.glVertex2f((float)f, (float)f2);
        GL11.glVertex2f((float)f3, (float)f4);
        GL11.glEnd();
    }

    public void render() {
        GL11.glPushMatrix();
        GL11.glEnable((int)3042);
        GL11.glDisable((int)3553);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glDisable((int)2884);
        GL11.glDisable((int)3553);
        GL11.glDisable((int)2929);
        GL11.glDepthMask((boolean)false);
        if (Minecraft.getMinecraft().currentScreen == null) {
            return;
        }
        for (Particle particle : this.particleList) {
            GL11.glColor4f((float)((float)ClickGui.getInstance().pRed.getValue().intValue() / 255.0f), (float)((float)ClickGui.getInstance().pGreen.getValue().intValue() / 255.0f), (float)((float)ClickGui.getInstance().pBlue.getValue().intValue() / 255.0f), (float)((float)ClickGui.getInstance().pAlpha.getValue().intValue() / 255.0f));
            GL11.glPointSize((float)particle.getSize());
            GL11.glBegin((int)0);
            GL11.glVertex2f((float)particle.getX(), (float)particle.getY());
            GL11.glEnd();
            int Width = Mouse.getEventX() * Minecraft.getMinecraft().currentScreen.width / Minecraft.getMinecraft().displayWidth;
            int Height = Minecraft.getMinecraft().currentScreen.height - Mouse.getEventY() * Minecraft.getMinecraft().currentScreen.height / Minecraft.getMinecraft().displayHeight - 1;
            float nearestDistance = 0.0f;
            Particle nearestParticle = null;
            int dist = 100;
            for (Particle particle2 : this.particleList) {
                float distance = particle.getDistanceTo(particle2);
                if (!(distance <= 100.0f) || !(ParticleSystem.distance(Width, Height, particle.getX(), particle.getY()) <= 100.0) && !(ParticleSystem.distance(Width, Height, particle2.getX(), particle2.getY()) <= 100.0) || nearestDistance > 0.0f && distance > nearestDistance) continue;
                nearestDistance = distance;
                nearestParticle = particle2;
            }
            if (nearestParticle == null) continue;
            float alpha = Math.min(1.0f, Math.min(1.0f, 1.0f - nearestDistance / 100.0f));
            this.drawLine(particle.getX(), particle.getY(), nearestParticle.getX(), nearestParticle.getY(), (float)ClickGui.getInstance().pRed.getValue().intValue() / 255.0f, (float)ClickGui.getInstance().pGreen.getValue().intValue() / 255.0f, (float)ClickGui.getInstance().pBlue.getValue().intValue() / 255.0f, alpha);
        }
        GL11.glPushMatrix();
        GL11.glTranslatef((float)0.5f, (float)0.5f, (float)0.5f);
        GL11.glNormal3f((float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glEnable((int)3553);
        GL11.glPopMatrix();
        GL11.glDepthMask((boolean)true);
        GL11.glEnable((int)2884);
        GL11.glEnable((int)3553);
        GL11.glEnable((int)2929);
        GL11.glEnable((int)3553);
        GL11.glDisable((int)3042);
        GL11.glPopMatrix();
    }
}
