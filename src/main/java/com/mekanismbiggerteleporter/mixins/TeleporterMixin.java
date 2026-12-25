package com.mekanismbiggerteleporter.mixins;

import com.mekanismbiggerteleporter.network.PacketHandler;
import com.mekanismbiggerteleporter.network.PacketPortalAreaFX;
import com.mekanismbiggerteleporter.util.BiggerTeleporterUtil;
import com.mekanismbiggerteleporter.util.Frame;
import com.mekanismbiggerteleporter.util.TeleporterFrame;
import it.unimi.dsi.fastutil.longs.Long2ObjectArrayMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import mekanism.common.tile.TileEntityTeleporter;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityTeleporter.class, remap = false)
public abstract class TeleporterMixin extends TileEntityMekanism implements TeleporterFrame {
    public TeleporterMixin(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        super(null, pos, state);
    }

    @Shadow
    protected abstract boolean isFrame(Long2ObjectMap<ChunkAccess> chunkMap,
                                       Object2BooleanMap<BlockPos> cachedIsFrame,
                                       int xOffset, int yOffset, int zOffset);

    @Shadow
    protected abstract AABB getTeleporterBoundingBox(Direction frameDirection);

    @Shadow
    private boolean frameRotated;

    @Shadow
    private @Nullable Direction frameDirection;

    @Shadow private @Nullable AABB teleportBounds;
    @Unique private Frame biggerFrame = Frame.DEFAULT;

    @Override
    public Frame mbt$getFrame() {
        return biggerFrame;
    }

    @Inject(method = "getFrameDirection", at = @At("HEAD"), cancellable = true)
    private void findFrameDirection(CallbackInfoReturnable<Direction> cir) {
        Long2ObjectMap<ChunkAccess> chunks = new Long2ObjectArrayMap<>(3);
        Object2BooleanMap<BlockPos> cache = new Object2BooleanOpenHashMap<>();
        for (Direction direction : Direction.values()) {
            Frame.FrameBlockChecker checker = (depth, offset, rotated) -> {
                Direction width = BiggerTeleporterUtil.widthDirection(direction, rotated);
                return isFrame(chunks, cache,
                        depth * direction.getStepX() + offset * width.getStepX(),
                        depth * direction.getStepY() + offset * width.getStepY(),
                        depth * direction.getStepZ() + offset * width.getStepZ());
            };
            Frame frame = Frame.findFrame(checker);
            if (frame != null) {
                frameRotated = frame.rotated();
                // Mekanism only refreshes bounds when the direction changes.
                if (!frame.equals(biggerFrame)) {
                    biggerFrame = frame;
                    if (frameDirection == direction) teleportBounds = getTeleporterBoundingBox(direction);
                }
                cir.setReturnValue(direction);
                return;
            }
        }
        biggerFrame = Frame.DEFAULT;
        frameRotated = false;
        teleportBounds = null;
        cir.setReturnValue(null);
    }

    @Inject(method = "getTeleporterBoundingBox", at = @At("HEAD"), cancellable = true)
    private void portalBounds(Direction direction, CallbackInfoReturnable<AABB> cir) {
        BlockPos origin = worldPosition;
        Direction width = BiggerTeleporterUtil.widthDirection(direction, frameRotated);
        int interiorHalfWidth = biggerFrame.width() / 2 - 1;
        BlockPos start = origin.relative(direction).relative(width, -interiorHalfWidth);
        BlockPos end = origin.relative(direction, biggerFrame.height() - 2).relative(width, interiorHalfWidth);
        cir.setReturnValue(new AABB(start).minmax(new AABB(end)));
    }

    @Inject(method = "alignPlayer", at = @At("HEAD"), cancellable = true)
    private static void alignPlayerForPortal(ServerPlayer player, BlockPos target, TileEntityTeleporter tile,
                                             CallbackInfo ci) {
        Direction direction = tile.frameDirection();
        Level level = tile.getLevel();
        if (direction == null || level == null) return;
        Direction normal = BiggerTeleporterUtil.portalNormal(direction, tile.frameRotated());
        if (normal == Direction.UP) {
            ci.cancel();
            return;
        }
        if (!level.isEmptyBlock(target.relative(normal))) normal = normal.getOpposite();
        if (level.isEmptyBlock(target.relative(normal))) {
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), normal.toYRot(), player.getXRot());
        }
        ci.cancel();
    }

    @Inject(method = "getTeleporterTargetPos", at = @At("HEAD"), cancellable = true)
    private void targetPosition(CallbackInfoReturnable<BlockPos> cir) {
        if (frameDirection == null || (frameRotated && frameDirection.getAxis().isHorizontal())) return;
        AABB box = getTeleporterBoundingBox(frameDirection);
        cir.setReturnValue(BlockPos.containing((box.minX + box.maxX) / 2, box.minY, (box.minZ + box.maxZ) / 2));
    }

    @Inject(method = "sendTeleportParticles", at = @At("HEAD"), cancellable = true)
    private void sendExtendedParticles(CallbackInfo ci) {
        TileEntityTeleporter tile = (TileEntityTeleporter) (Object) this;
        Direction direction = tile.frameDirection();
        if (direction == null || !(tile.getLevel() instanceof ServerLevel level)
                || (biggerFrame.width() == 3 && biggerFrame.height() == 4)) return;
        AABB box = getTeleporterBoundingBox(direction);
        PacketHandler.sendToPlayersTrackingChunk(level, tile.getBlockPos(),
                new PacketPortalAreaFX(BlockPos.containing(box.minX, box.minY, box.minZ),
                        BlockPos.containing(box.maxX, box.maxY, box.maxZ),
                        BiggerTeleporterUtil.getParticlesCount(tile, box),
                        BiggerTeleporterUtil.portalNormal(direction, frameRotated)));
        ci.cancel();
    }
}
