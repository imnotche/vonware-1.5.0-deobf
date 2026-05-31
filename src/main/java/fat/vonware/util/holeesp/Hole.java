package fat.vonware.util.holeesp;

import fat.vonware.util.holeesp.Enums.SafetyEnum;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class Hole {
    private BlockPos first;
    private BlockPos second;
    private final SafetyEnum safety;

    public Hole(BlockPos first, SafetyEnum safety) {
        this.first = first;
        this.safety = safety;
    }

    public Hole(BlockPos first, BlockPos second, SafetyEnum safety) {
        this.first = first;
        this.second = second;
        this.safety = safety;
    }

    public void setFirst(BlockPos first) {
        this.first = first;
    }

    public BlockPos getFirst() {
        return this.first;
    }

    public void setSecond(BlockPos second) {
        this.second = second;
    }

    public BlockPos getSecond() {
        return this.second;
    }

    public SafetyEnum getSafety() {
        return this.safety;
    }

    public String toString() {
        return "Hole(" + this.first + ", " + this.second + ", " + (Object)((Object)this.safety) + ")";
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Hole)) {
            return false;
        }
        Hole hole = (Hole)obj;
        return this.first == hole.first && this.second == hole.second && this.safety == hole.safety;
    }

    public int hashCode() {
        return new HashCodeBuilder(17, 31).append((Object)this.first).append((Object)this.first).append((Object)this.safety).toHashCode();
    }
}
