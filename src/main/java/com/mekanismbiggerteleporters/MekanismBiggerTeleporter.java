package com.mekanismbiggerteleporters;

import com.mekanismbiggerteleporters.network.PacketHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(MekanismBiggerTeleporter.MOD_ID)
public class MekanismBiggerTeleporter {
    public static final String MOD_ID = "mekanismbiggerteleporter";

    public MekanismBiggerTeleporter(IEventBus modEventBus) {
        PacketHandler.init(modEventBus);
    }
}
