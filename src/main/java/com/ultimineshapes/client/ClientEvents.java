package com.ultimineshapes.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.ultimineshapes.UltimineShapes;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    public static final KeyMapping OPEN_EDITOR = new KeyMapping(
            "key.ultimineshapes.open_editor", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SEMICOLON, "key.categories.ultimineshapes");

    private static boolean openRequested = false;

    private ClientEvents() {
    }

    @Mod.EventBusSubscriber(modid = UltimineShapes.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN_EDITOR);
        }
    }

    @Mod.EventBusSubscriber(modid = UltimineShapes.MOD_ID, value = Dist.CLIENT)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            BoxNameLanguage.ensureInstalled();

            Minecraft mc = Minecraft.getInstance();
            while (OPEN_EDITOR.consumeClick()) {
                openRequested = true;
            }
            // Opened a tick later so it isn't immediately closed by the chat screen (for /ultibox).
            if (openRequested && mc.player != null && mc.screen == null) {
                openRequested = false;
                mc.setScreen(new BoxEditorScreen());
            }
        }

        @SubscribeEvent
        public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
            ClientBoxes.sendToServer();
        }

        @SubscribeEvent
        public static void registerCommands(RegisterClientCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("ultibox").executes(ctx -> {
                openRequested = true;
                return 1;
            }));
        }
    }
}
