package com.ultimineshapes.client;

import com.ultimineshapes.CustomBoxShape;
import com.ultimineshapes.UltimineShapes;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * Ultimine shows a shape's name as the translation of "ftbultimine.shape.<name>". This wraps the active
 * language so those keys for our slots resolve to the names the player typed; every other key goes
 * straight to the real language.
 *
 * Minecraft replaces the language when it (re)loads, so the client tick re-installs the wrapper.
 */
public class BoxNameLanguage extends Language {
    private static final String PREFIX = "ftbultimine.shape." + CustomBoxShape.NAME_PREFIX;

    private final Language delegate;

    private BoxNameLanguage(Language delegate) {
        this.delegate = delegate;
    }

    public static void ensureInstalled() {
        Language current = Language.getInstance();
        if (!(current instanceof BoxNameLanguage)) {
            Language.inject(new BoxNameLanguage(current));
        }
    }

    /** Installs a fresh wrapper so text components that cached the old names re-translate. */
    public static void refresh() {
        Language current = Language.getInstance();
        Language base = current instanceof BoxNameLanguage wrapper ? wrapper.delegate : current;
        Language.inject(new BoxNameLanguage(base));
    }

    private static int slotOf(String key) {
        if (!key.startsWith(PREFIX)) {
            return -1;
        }
        try {
            int slot = Integer.parseInt(key.substring(PREFIX.length())) - 1;
            return slot >= 0 && slot < UltimineShapes.slotCount() ? slot : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public String getOrDefault(String key, String fallback) {
        int slot = slotOf(key);
        return slot >= 0 ? ClientBoxes.displayName(slot) : delegate.getOrDefault(key, fallback);
    }

    @Override
    public boolean has(String key) {
        return slotOf(key) >= 0 || delegate.has(key);
    }

    @Override
    public boolean isDefaultRightToLeft() {
        return delegate.isDefaultRightToLeft();
    }

    @Override
    public FormattedCharSequence getVisualOrder(FormattedText text) {
        return delegate.getVisualOrder(text);
    }
}
