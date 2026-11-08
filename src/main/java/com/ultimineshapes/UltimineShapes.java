package com.ultimineshapes;

import com.ultimineshapes.network.Network;
import dev.ftb.mods.ftbultimine.shape.ShapeRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(UltimineShapes.MOD_ID)
public class UltimineShapes {
    public static final String MOD_ID = "ultimineshapes";

    private static int slotCount = 0;

    public UltimineShapes() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ShapesConfig.SPEC);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.addListener(ServerBoxes::onLogout);
    }

    /** Number of Custom Box shapes registered with Ultimine. */
    public static int slotCount() {
        return slotCount;
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        Network.register();
        // Ultimine freezes its shape registry when a server starts, so register during setup.
        // Runs on both client and server, which keeps the shape list (and its indices) in sync.
        event.enqueueWork(() -> {
            int n = ShapesConfig.SLOTS.get();
            for (int i = 0; i < n; i++) {
                ShapeRegistry.register(new CustomBoxShape(i));
            }
            slotCount = n;
        });
    }
}
