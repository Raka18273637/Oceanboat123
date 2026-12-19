package com.oceanboat;

import net.minecraft.entity.item.EntityBoat;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "oceanboat", name = "Ocean Boat", version = "1.0",
     clientSideOnly = true, acceptedMinecraftVersions = "[1.12.2]")
public class OceanBoatMod {

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Configuration c = new Configuration(e.getSuggestedConfigurationFile());
        c.load();
        WaveMath.height = c.getFloat("waveHeight", "general", 1.5f, 0.1f, 5.0f,
                "Harus SAMA dengan WAVE_HEIGHT di shader OceanWaves");
        WaveMath.speed = c.getFloat("waveSpeed", "general", 1.0f, 0.1f, 5.0f,
                "Harus SAMA dengan WAVE_SPEED di shader OceanWaves");
        WaveMath.tilt = c.getFloat("tiltStrength", "general", 1.0f, 0.0f, 2.0f,
                "Kekuatan miring kapal (0 = tidak miring, cuma naik turun)");
        WaveMath.onlyWithShader = c.getBoolean("onlyWithShader", "general", true,
                "Kapal hanya bergoyang saat shader OptiFine aktif");
        if (c.hasChanged()) c.save();

        WaveMath.init();
        RenderingRegistry.registerEntityRenderingHandler(EntityBoat.class,
                manager -> new RenderOceanBoat(manager));
        MinecraftForge.EVENT_BUS.register(new RiderHandler());
    }
}
