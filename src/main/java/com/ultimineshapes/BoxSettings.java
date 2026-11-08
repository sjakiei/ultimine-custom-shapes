package com.ultimineshapes;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Locale;

/**
 * One Custom Box slot, relative to where you look: length = away from you, width = sideways, height = up.
 * The client owns these (config/ultimineshapes-boxes.json) and sends them to the server, which uses them
 * to compute the blocks.
 */
public record BoxSettings(String name, int length, int width, int height, HAlign hAlign, VAlign vAlign, boolean matchAll) {
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 64;
    public static final int MAX_NAME = 32;

    /** Where the block you hit sits horizontally in the box (seen from where you stand). */
    public enum HAlign {
        LEFT, CENTER, RIGHT;

        public String label() {
            return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
        }
    }

    /** Where the block you hit sits vertically in the box. Only used when you hit a wall (side face). */
    public enum VAlign {
        TOP, CENTER, BOTTOM;

        public String label() {
            return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
        }
    }

    public static BoxSettings defaults(int slot) {
        return new BoxSettings("Box " + (slot + 1), 3, 3, 3, HAlign.LEFT, VAlign.BOTTOM, true);
    }

    public int volume() {
        return length * width * height;
    }

    public int size(int axis) {
        return switch (axis) {
            case 0 -> length;
            case 1 -> width;
            default -> height;
        };
    }

    public BoxSettings withSize(int axis, int value) {
        int v = clamp(value);
        return switch (axis) {
            case 0 -> new BoxSettings(name, v, width, height, hAlign, vAlign, matchAll);
            case 1 -> new BoxSettings(name, length, v, height, hAlign, vAlign, matchAll);
            default -> new BoxSettings(name, length, width, v, hAlign, vAlign, matchAll);
        };
    }

    public BoxSettings withName(String n) {
        return new BoxSettings(n, length, width, height, hAlign, vAlign, matchAll);
    }

    public BoxSettings withAnchor(HAlign h, VAlign v) {
        return new BoxSettings(name, length, width, height, h, v, matchAll);
    }

    public BoxSettings withMatchAll(boolean m) {
        return new BoxSettings(name, length, width, height, hAlign, vAlign, m);
    }

    /** Clamps everything to valid values; never trust what comes over the network or from disk. */
    public BoxSettings sanitized() {
        String n = name == null ? "" : name.strip();
        if (n.length() > MAX_NAME) {
            n = n.substring(0, MAX_NAME);
        }
        return new BoxSettings(n, clamp(length), clamp(width), clamp(height),
                hAlign == null ? HAlign.LEFT : hAlign, vAlign == null ? VAlign.BOTTOM : vAlign, matchAll);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(name, MAX_NAME);
        buf.writeVarInt(length);
        buf.writeVarInt(width);
        buf.writeVarInt(height);
        buf.writeEnum(hAlign);
        buf.writeEnum(vAlign);
        buf.writeBoolean(matchAll);
    }

    public static BoxSettings decode(FriendlyByteBuf buf) {
        return new BoxSettings(buf.readUtf(MAX_NAME), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readEnum(HAlign.class), buf.readEnum(VAlign.class), buf.readBoolean()).sanitized();
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("length", length);
        o.addProperty("width", width);
        o.addProperty("height", height);
        o.addProperty("halign", hAlign.name());
        o.addProperty("valign", vAlign.name());
        o.addProperty("matchAll", matchAll);
        return o;
    }

    public static BoxSettings fromJson(JsonObject o, int slot) {
        BoxSettings d = defaults(slot);
        return new BoxSettings(
                o.has("name") ? o.get("name").getAsString() : d.name(),
                o.has("length") ? o.get("length").getAsInt() : d.length(),
                o.has("width") ? o.get("width").getAsInt() : d.width(),
                o.has("height") ? o.get("height").getAsInt() : d.height(),
                parse(HAlign.class, o.has("halign") ? o.get("halign").getAsString() : "", d.hAlign()),
                parse(VAlign.class, o.has("valign") ? o.get("valign").getAsString() : "", d.vAlign()),
                o.has("matchAll") ? o.get("matchAll").getAsBoolean() : d.matchAll()).sanitized();
    }

    private static int clamp(int v) {
        return Math.max(MIN_SIZE, Math.min(MAX_SIZE, v));
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String name, E fallback) {
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
