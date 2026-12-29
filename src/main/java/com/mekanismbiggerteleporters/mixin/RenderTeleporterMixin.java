package com.mekanismbiggerteleporters.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import mekanism.client.render.RenderResizableCuboid.SideRender;
import mekanism.client.render.tileentity.RenderTeleporter;
import mekanism.client.render.tileentity.RenderTeleporter.TeleporterRenderState;
import mekanism.common.tile.TileEntityTeleporter;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderTeleporter.class)
public class RenderTeleporterMixin {
    @Inject(method = "extractRenderState(Lmekanism/common/tile/TileEntityTeleporter;Lmekanism/client/render/tileentity/RenderTeleporter$TeleporterRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At("TAIL"))
    private void extendPortal(TileEntityTeleporter tile, TeleporterRenderState state, float tick,
                              Vec3 camera, ModelFeatureRenderer.CrumblingOverlay overlay, CallbackInfo ci,
                              @Local Direction direction) {
        AABB box = tile.getTeleporterBoundingBox(direction);
        var origin = tile.getBlockPos();
        // Keep Mekanism's thin faces and expand only the two axes in the portal plane.
        if (state.minX == RenderTeleporter.MIN_SIDE_BOUND1) {
            state.renderAxis = SideRender.X_AXIS;
        } else {
            state.minX = (float) (box.minX - origin.getX());
            state.maxX = (float) (box.maxX - origin.getX());
        }
        if (state.minY == RenderTeleporter.MIN_SIDE_BOUND1) {
            state.renderAxis = SideRender.Y_AXIS;
        } else {
            state.minY = (float) (box.minY - origin.getY());
            state.maxY = (float) (box.maxY - origin.getY());
        }
        if (state.minZ == RenderTeleporter.MIN_SIDE_BOUND1) {
            state.renderAxis = SideRender.Z_AXIS;
        } else {
            state.minZ = (float) (box.minZ - origin.getZ());
            state.maxZ = (float) (box.maxZ - origin.getZ());
        }
    }
}
