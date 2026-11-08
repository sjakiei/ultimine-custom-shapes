package com.ultimineshapes;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/ultimineshapes-common.toml */
public final class ShapesConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue SLOTS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        SLOTS = b.comment(
                        "How many Custom Box entries to add to Ultimine's shape list.",
                        "Needs a restart. On a server, the server and every client must use the same number.")
                .defineInRange("slots", 3, 1, 10);
        SPEC = b.build();
    }

    private ShapesConfig() {
    }
}
