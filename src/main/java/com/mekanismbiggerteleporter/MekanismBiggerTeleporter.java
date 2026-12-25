package com.mekanismbiggerteleporter;

import com.mekanismbiggerteleporter.network.PacketHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;

@Mod(MekanismBiggerTeleporter.MOD_ID)
public class MekanismBiggerTeleporter {
    public static final String MOD_ID = "mekanismbiggerteleporter";

    public MekanismBiggerTeleporter() {
        PacketHandler.init();
    }

    public static ResourceLocation makeId(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
