package com.ultimineshapes.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.ultimineshapes.BoxSettings;
import com.ultimineshapes.UltimineShapes;
import com.ultimineshapes.network.Network;
import com.ultimineshapes.network.SyncBoxesPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The player's boxes, stored on their own machine in config/ultimineshapes-boxes.json,
 * so they follow you into every world and server.
 */
public final class ClientBoxes {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static List<BoxSettings> boxes = null;

    private ClientBoxes() {
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(UltimineShapes.MOD_ID + "-boxes.json");
    }

    /** A copy of all slots, padded with defaults up to the registered slot count. */
    public static List<BoxSettings> all() {
        if (boxes == null) {
            boxes = load();
        }
        List<BoxSettings> copy = new ArrayList<>(boxes);
        for (int i = copy.size(); i < UltimineShapes.slotCount(); i++) {
            copy.add(BoxSettings.defaults(i));
        }
        return copy.subList(0, Math.min(copy.size(), UltimineShapes.slotCount()));
    }

    public static String displayName(int slot) {
        List<BoxSettings> list = all();
        return slot < list.size() ? displayName(list.get(slot), slot) : "Custom Box " + (slot + 1);
    }

    public static String displayName(BoxSettings box, int slot) {
        return box.name().isBlank() ? "Custom Box " + (slot + 1) : box.name();
    }

    /** Saves to disk, sends to the server and refreshes the names in Ultimine's shape list. */
    public static void setAll(List<BoxSettings> updated) {
        List<BoxSettings> merged = new ArrayList<>(boxes == null ? load() : boxes);
        for (int i = 0; i < updated.size(); i++) {
            BoxSettings b = updated.get(i).sanitized();
            if (i < merged.size()) {
                merged.set(i, b);
            } else {
                merged.add(b);
            }
        }
        boxes = merged;
        save();
        sendToServer();
        BoxNameLanguage.refresh();
    }

    public static void sendToServer() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && Network.CHANNEL.isRemotePresent(connection.getConnection())) {
            Network.CHANNEL.sendToServer(new SyncBoxesPacket(all()));
        }
    }

    private static List<BoxSettings> load() {
        List<BoxSettings> list = new ArrayList<>();
        Path path = file();
        if (Files.exists(path)) {
            try {
                JsonArray array = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonArray();
                for (JsonElement e : array) {
                    list.add(BoxSettings.fromJson(e.getAsJsonObject(), list.size()));
                }
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("Could not read {}, using defaults", path, e);
                list.clear();
            }
        }
        return list;
    }

    private static void save() {
        JsonArray array = new JsonArray();
        boxes.forEach(b -> array.add(b.toJson()));
        try {
            Files.writeString(file(), GSON.toJson(array), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Could not save {}", file(), e);
        }
    }
}
