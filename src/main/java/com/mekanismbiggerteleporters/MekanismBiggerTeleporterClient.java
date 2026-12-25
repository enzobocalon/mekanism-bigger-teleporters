package com.mekanismbiggerteleporters;

import com.mekanismbiggerteleporters.client.ClientPacketHandler;
import com.mekanismbiggerteleporters.network.ClientPacketDispatcher;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = MekanismBiggerTeleporter.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = MekanismBiggerTeleporter.MOD_ID, value = Dist.CLIENT)
public class MekanismBiggerTeleporterClient {
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        ClientPacketDispatcher.registerPortalAreaFxHandler(ClientPacketHandler::handlePortalAreaFx);
    }
}
