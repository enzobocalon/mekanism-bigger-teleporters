package com.mekanismbiggerteleporters.util;

import mekanism.common.content.teleporter.TeleporterFrequency;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.tile.TileEntityTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.phys.AABB;

public class BiggerTeleporterUtil {

    public static final int MAX_PARTICLES_TOTAL = 8192;
    public static final int MAX_PARTICLES_PER_BLOCK = 30;

    public static Direction widthDirection(Direction direction, boolean rotated) {
        if (rotated) return direction.getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
        return direction.getAxis() == Direction.Axis.Y ? Direction.EAST : Direction.UP;
    }

    public static Direction portalNormal(Direction direction, boolean rotated) {
        Direction width = widthDirection(direction, rotated);
        if (direction.getAxis().isHorizontal() && width.getAxis().isHorizontal()) return Direction.UP;
        return direction.getAxis() == Direction.Axis.X || width.getAxis() == Direction.Axis.X
                ? Direction.NORTH : Direction.WEST;
    }

    public static double calculateTeleportersDistance(TileEntityTeleporter tile) {
        TeleporterFrequency frequency = tile.getFrequencyComponent().getFrequency(FrequencyType.TELEPORTER);
        if (frequency == null) {
            return -1;
        }

        GlobalPos tilePos = GlobalPos.of(tile.getLevel().dimension(), tile.getBlockPos());
        GlobalPos targetTeleporter = frequency.getClosestCoords(tilePos);

        if (targetTeleporter == null || !tilePos.dimension().equals(targetTeleporter.dimension())) {
            return -1;
        }

        BlockPos thisTeleporterPos = tilePos.pos();
        BlockPos targetTeleporterPos = targetTeleporter.pos();

        double dx = targetTeleporterPos.getX() - thisTeleporterPos.getX();
        double dy = targetTeleporterPos.getY() - thisTeleporterPos.getY();
        double dz = targetTeleporterPos.getZ() - thisTeleporterPos.getZ();

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static int calculatePortalArea(AABB box) {
        int sizeX = (int) Math.ceil(box.maxX - box.minX);
        int sizeY = (int) Math.ceil(box.maxY - box.minY);
        int sizeZ = (int) Math.ceil(box.maxZ - box.minZ);

        return Math.max(Math.max(sizeX * sizeY, sizeX * sizeZ), sizeY * sizeZ);
    }

    public static int getParticlesCount(TileEntityTeleporter tile, AABB box) {
        int portalArea = calculatePortalArea(box);
        double teleportersDistance = calculateTeleportersDistance(tile);

        int particlesPerBlock = MAX_PARTICLES_TOTAL / portalArea;

        if (teleportersDistance > 0 && teleportersDistance <= 32) {
            particlesPerBlock = (int) (particlesPerBlock * 0.75);
        }

        return Math.max(1, Math.min(particlesPerBlock, MAX_PARTICLES_PER_BLOCK));
    }

}
