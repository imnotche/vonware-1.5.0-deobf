package fat.vonware.features.gui.particle;

import fat.vonware.features.gui.particle.ParticleSystem;
import java.util.Random;
import org.lwjgl.opengl.Display;
import org.lwjgl.util.vector.Vector2f;

public class Particle {
    private float alpha;
    private final Vector2f pos;
    private static final Random random = new Random();
    private float size;
    private Vector2f velocity;

    public Particle(Vector2f velocity, float x, float y, float size) {
        this.velocity = velocity;
        this.pos = new Vector2f(x, y);
        this.size = size;
    }

    public static Particle generateParticle() {
        Vector2f velocity = new Vector2f((float)(Math.random() * 2.0 - 1.0), (float)(Math.random() * 2.0 - 1.0));
        float x = random.nextInt(Display.getWidth());
        float y = random.nextInt(Display.getHeight());
        float size = (float)(Math.random() * 4.0) + 1.0f;
        return new Particle(velocity, x, y, size);
    }

    public Vector2f getVelocity() {
        return this.velocity;
    }

    public void setVelocity(Vector2f velocity) {
        this.velocity = velocity;
    }

    public float getAlpha() {
        return this.alpha;
    }

    public float getDistanceTo(Particle particle1) {
        return this.getDistanceTo(particle1.getX(), particle1.getY());
    }

    public float getDistanceTo(float f, float f2) {
        return (float)ParticleSystem.distance(this.getX(), this.getY(), f, f2);
    }

    public float getSize() {
        return this.size;
    }

    public float getX() {
        return this.pos.getX();
    }

    public float getY() {
        return this.pos.getY();
    }

    public void setSize(float f) {
        this.size = f;
    }

    public void setX(float f) {
        this.pos.setX(f);
    }

    public void setY(float f) {
        this.pos.setY(f);
    }

    public void tick(int delta, float speed) {
        Vector2f pos = this.pos;
        pos.x += this.velocity.getX() * (float)delta * speed;
        Vector2f pos2 = this.pos;
        pos2.y += this.velocity.getY() * (float)delta * speed;
        if (this.alpha < 255.0f) {
            this.alpha += 0.05f * (float)delta;
        }
        if (this.pos.getX() > (float)Display.getWidth()) {
            this.pos.setX(0.0f);
        }
        if (this.pos.getX() < 0.0f) {
            this.pos.setX((float)Display.getWidth());
        }
        if (this.pos.getY() > (float)Display.getHeight()) {
            this.pos.setY(0.0f);
        }
        if (this.pos.getY() < 0.0f) {
            this.pos.setY((float)Display.getHeight());
        }
    }
}
