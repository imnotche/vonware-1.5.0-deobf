package fat.vonware.util.HoleSnap;

import fat.vonware.util.PlayerUtil;
import fat.vonware.util.Util;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class HoleSnapUtil {
    public static BlockPos[] holeOffsets = new BlockPos[]{new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(0, -1, 0)};
    public static final Block[] TERRAIN_BLOCKS = new Block[]{Blocks.STONE, Blocks.GRAVEL, Blocks.SAND, Blocks.DIRT, Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.REDSTONE_ORE, Blocks.LAPIS_ORE, Blocks.EMERALD_ORE, Blocks.NETHERRACK, Blocks.END_STONE};

    public static boolean isInHole(Entity entity) {
        BlockPos pos = PlayerUtil.getPlayerPos(entity);
        return HoleSnapUtil.isObbyHole(pos) || HoleSnapUtil.isBedrockHoles(pos) || HoleSnapUtil.isMixedHole(pos);
    }

    public static BlockPos getPlayerPos() {
        double decimalPoint = Util.mc.player.posY - Math.floor(Util.mc.player.posY);
        return new BlockPos(Util.mc.player.posX, decimalPoint > 0.8 ? Math.floor(Util.mc.player.posY) + 1.0 : Math.floor(Util.mc.player.posY), Util.mc.player.posZ);
    }

    public static Hole getTargetHoleVec3D(double targetRange) {
        return HoleSnapUtil.getHoles(targetRange, HoleSnapUtil.getPlayerPos(), true).stream().filter(hole -> Util.mc.player.getPositionVector().distanceTo(new Vec3d((double)hole.pos1.getX() + 0.5, Util.mc.player.posY, (double)hole.pos1.getZ() + 0.5)) <= targetRange).min(Comparator.comparingDouble(hole -> Util.mc.player.getPositionVector().distanceTo(new Vec3d((double)hole.pos1.getX() + 0.5, Util.mc.player.posY, (double)hole.pos1.getZ() + 0.5)))).orElse(null);
    }

    public static boolean isHole(BlockPos pos) {
        int amount = 0;
        for (BlockPos p : holeOffsets) {
            if (Util.mc.world.getBlockState(pos.add((Vec3i)p)).getMaterial().isReplaceable()) continue;
            ++amount;
        }
        return amount == 5;
    }

    public static boolean isObsidian(BlockPos pos) {
        Block block = Util.mc.world.getBlockState(pos).getBlock();
        return block == Blocks.OBSIDIAN || block == Blocks.ENDER_CHEST || block == Blocks.ANVIL;
    }

    public static boolean isTerrainBlock(Block block) {
        for (Block terrainBlock : TERRAIN_BLOCKS) {
            if (block != terrainBlock) continue;
            return true;
        }
        return false;
    }

    public static boolean isPureTerrainHole(BlockPos pos) {
        boolean isHole = true;
        for (BlockPos off : holeOffsets) {
            Block block = Util.mc.world.getBlockState(pos.add((Vec3i)off)).getBlock();
            if (HoleSnapUtil.isTerrainBlock(block)) continue;
            isHole = false;
            break;
        }
        return isHole && Util.mc.world.getBlockState(pos.add(0, 2, 0)).getBlock() == Blocks.AIR && Util.mc.world.getBlockState(pos.add(0, 1, 0)).getBlock() == Blocks.AIR;
    }

    public static boolean isObbyHole(BlockPos pos) {
        boolean isHole = true;
        int obsidianCount = 0;
        for (BlockPos off : holeOffsets) {
            Block block = Util.mc.world.getBlockState(pos.add((Vec3i)off)).getBlock();
            if (!HoleSnapUtil.isSafeBlock(pos.add((Vec3i)off))) {
                isHole = false;
                continue;
            }
            if (!HoleSnapUtil.isObsidian(pos.add((Vec3i)off))) continue;
            ++obsidianCount;
        }
        if (Util.mc.world.getBlockState(pos.add(0, 2, 0)).getBlock() != Blocks.AIR || Util.mc.world.getBlockState(pos.add(0, 1, 0)).getBlock() != Blocks.AIR || obsidianCount < 1) {
            isHole = false;
        }
        return isHole;
    }

    public static boolean isBedrockHoles(BlockPos pos) {
        boolean isHole = true;
        for (BlockPos off : holeOffsets) {
            Block block = Util.mc.world.getBlockState(pos.add((Vec3i)off)).getBlock();
            if (block == Blocks.BEDROCK) continue;
            isHole = false;
            break;
        }
        return isHole && Util.mc.world.getBlockState(pos.add(0, 2, 0)).getBlock() == Blocks.AIR && Util.mc.world.getBlockState(pos.add(0, 1, 0)).getBlock() == Blocks.AIR;
    }

    public static boolean isMixedHole(BlockPos pos) {
        boolean isHole = true;
        boolean hasBedrock = false;
        boolean hasObsidian = false;
        for (BlockPos off : holeOffsets) {
            Block block = Util.mc.world.getBlockState(pos.add((Vec3i)off)).getBlock();
            if (block == Blocks.BEDROCK) {
                hasBedrock = true;
                continue;
            }
            if (HoleSnapUtil.isObsidian(pos.add((Vec3i)off))) {
                hasObsidian = true;
                continue;
            }
            if (HoleSnapUtil.isSafeBlock(pos.add((Vec3i)off))) continue;
            isHole = false;
        }
        return isHole && hasBedrock && hasObsidian && Util.mc.world.getBlockState(pos.add(0, 2, 0)).getBlock() == Blocks.AIR && Util.mc.world.getBlockState(pos.add(0, 1, 0)).getBlock() == Blocks.AIR;
    }

    public static Hole isDoubleHole(BlockPos pos) {
        boolean bedrock = false;
        boolean obsidian = false;
        if (HoleSnapUtil.checkOffset(pos, 1, 0)) {
            bedrock = Util.mc.world.getBlockState(pos.add(1, 0, 0)).getBlock() == Blocks.BEDROCK;
            obsidian = HoleSnapUtil.isObsidian(pos.add(1, 0, 0));
            return new Hole(bedrock, obsidian, pos, pos.add(1, 0, 0));
        }
        if (HoleSnapUtil.checkOffset(pos, 0, 1)) {
            bedrock = Util.mc.world.getBlockState(pos.add(0, 0, 1)).getBlock() == Blocks.BEDROCK;
            obsidian = HoleSnapUtil.isObsidian(pos.add(0, 0, 1));
            return new Hole(bedrock, obsidian, pos, pos.add(0, 0, 1));
        }
        return null;
    }

    public static boolean checkOffset(BlockPos pos, int offX, int offZ) {
        return Util.mc.world.getBlockState(pos).getBlock() == Blocks.AIR && Util.mc.world.getBlockState(pos.add(offX, 0, offZ)).getBlock() == Blocks.AIR && HoleSnapUtil.isSafeBlock(pos.add(0, -1, 0)) && HoleSnapUtil.isSafeBlock(pos.add(offX, -1, offZ)) && HoleSnapUtil.isSafeBlock(pos.add(offX * 2, 0, offZ * 2)) && HoleSnapUtil.isSafeBlock(pos.add(-offX, 0, -offZ)) && HoleSnapUtil.isSafeBlock(pos.add(offZ, 0, offX)) && HoleSnapUtil.isSafeBlock(pos.add(-offZ, 0, -offX)) && HoleSnapUtil.isSafeBlock(pos.add(offX, 0, offZ).add(offZ, 0, offX)) && HoleSnapUtil.isSafeBlock(pos.add(offX, 0, offZ).add(-offZ, 0, -offX));
    }

    public static boolean isSafeBlock(BlockPos pos) {
        Block block = Util.mc.world.getBlockState(pos).getBlock();
        return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK || block == Blocks.ENDER_CHEST;
    }

    public static List<Hole> getHoles(double range, BlockPos playerPos, boolean doubles) {
        ArrayList<Hole> holes = new ArrayList<Hole>();
        List<BlockPos> circle = HoleSnapUtil.getSphere(range, playerPos, true, false);
        for (BlockPos pos : circle) {
            Hole doubleHole;
            if (Util.mc.world.getBlockState(pos).getBlock() != Blocks.AIR) continue;
            if (HoleSnapUtil.isObbyHole(pos)) {
                holes.add(new Hole(false, true, pos));
                continue;
            }
            if (HoleSnapUtil.isBedrockHoles(pos)) {
                holes.add(new Hole(true, false, pos));
                continue;
            }
            if (HoleSnapUtil.isPureTerrainHole(pos)) {
                holes.add(new Hole(false, false, pos, null));
                continue;
            }
            if (HoleSnapUtil.isMixedHole(pos)) {
                holes.add(new Hole(true, false, pos));
                continue;
            }
            if (!doubles || (doubleHole = HoleSnapUtil.isDoubleHole(pos)) == null || Util.mc.world.getBlockState(doubleHole.pos1.add(0, 1, 0)).getBlock() != Blocks.AIR || Util.mc.world.getBlockState(doubleHole.pos2.add(0, 1, 0)).getBlock() != Blocks.AIR) continue;
            holes.add(doubleHole);
        }
        return holes;
    }

    public static List<BlockPos> getSphere(double range, BlockPos pos, boolean sphere, boolean hollow) {
        ArrayList<BlockPos> circleBlocks = new ArrayList<BlockPos>();
        int cx = pos.getX();
        int cy = pos.getY();
        int cz = pos.getZ();
        int x = cx - (int)range;
        while ((double)x <= (double)cx + range) {
            int z = cz - (int)range;
            while ((double)z <= (double)cz + range) {
                int y = sphere ? cy - (int)range : cy;
                while (true) {
                    double d = y;
                    double d2 = sphere ? (double)cy + range : (double)cy + range;
                    if (!(d < d2)) break;
                    double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0);
                    if (dist < range * range && (!hollow || dist >= (range - 1.0) * (range - 1.0))) {
                        circleBlocks.add(new BlockPos(x, y, z));
                    }
                    ++y;
                }
                ++z;
            }
            ++x;
        }
        return circleBlocks;
    }

    public static class Hole {
        public boolean bedrock;
        public boolean obsidian;
        public boolean doubleHole;
        public boolean terrain;
        public BlockPos pos1;
        public BlockPos pos2;

        public Hole(boolean bedrock, boolean obsidian, BlockPos pos1, BlockPos pos2) {
            this.bedrock = bedrock;
            this.obsidian = obsidian;
            this.doubleHole = this.doubleHole;
            this.terrain = this.terrain;
            this.pos1 = pos1;
            this.pos2 = pos2;
        }

        public Hole(boolean bedrock, boolean obsidian, BlockPos pos1) {
            this(bedrock, obsidian, pos1, null);
        }

        public BlockPos getPos1() {
            return this.pos1;
        }

        public BlockPos getPos2() {
            return this.pos2;
        }
    }
}
