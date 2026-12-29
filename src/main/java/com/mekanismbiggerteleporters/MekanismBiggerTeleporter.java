package com.mekanismbiggerteleporters;

import com.mekanismbiggerteleporters.network.PacketPortalAreaFX;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(MekanismBiggerTeleporter.MOD_ID)
public class MekanismBiggerTeleporter {
    public static final String MOD_ID = "mekanismbiggerteleporter";

    public MekanismBiggerTeleporter(IEventBus bus) {
        bus.addListener(this::registerPackets);
    }

    private void registerPackets(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(PacketPortalAreaFX.TYPE, PacketPortalAreaFX.STREAM_CODEC, PacketPortalAreaFX::handle);
    }
}
