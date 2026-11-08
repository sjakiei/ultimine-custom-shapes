# Setup

## 1. From fresh clone to a running game

Requirements: JDK 17 (the build uses a Gradle toolchain and finds it automatically if installed), internet access for the first build.

```bash
./gradlew build        # builds build/libs/ultimineshapes-forge-1.20.1-<version>.jar
./gradlew runClient    # starts a dev Minecraft with Forge, FTB Ultimine and this mod
```

The first run downloads and decompiles Minecraft, which takes several minutes. In IntelliJ: *Open* the folder, let Gradle import, then run the `genIntellijRuns` task once to get run configurations.

To use the mod in a real instance, copy the jar from `build/libs/` into the instance's `mods/` folder (next to `ftb-ultimine-forge-*.jar`).

## 2. Environment variables

None.

## 3. Test data

None needed. `runClient` creates a fresh dev world in `run/` (git-ignored). Box settings are read from `run/config/ultimineshapes-boxes.json` (created when you first close the editor).

## 4. External dependencies

| Dependency | Source | Why |
|---|---|---|
| Minecraft Forge 1.20.1-47.4.20 | maven.minecraftforge.net | Mod loader |
| FTB Ultimine (forge) 2001.1.8 | maven.ftb.dev/releases | The shape API (`dev.ftb.mods.ftbultimine.shape`) |
| FTB Library (forge) 2001.2.13 | maven.ftb.dev/releases | Required by Ultimine at runtime |
| Architectury (forge) 9.2.14 | maven.architectury.dev | Required by Ultimine at runtime |

Versions are set in `gradle.properties` and match the "FTB Presents Architect's Exodus" modpack. The FTB jars are SRG-named production jars; `fg.deobf` in `build.gradle` remaps them to official names for compiling. The Gradle wrapper uses 8.14.3 (the MDK's 8.8 download from GitHub kept timing out); ForgeGradle 6 works fine with it.

### How the integration works

- **Shapes**: `UltimineShapes` registers one `CustomBoxShape` per slot (`slots` in `config/ultimineshapes-common.toml`) during `FMLCommonSetupEvent`, before Ultimine freezes its registry at server start. Shape names are `custom_box_1`, `custom_box_2`, ...; client and server must register the same number so the shape indices line up.
- **Block selection**: Ultimine calls `Shape.getBlocks(ShapeContext)` on the server, sends the result to the client for the outline, and does the breaking itself (tool, hardness and `max_blocks` checks). `CustomBoxShape` builds the box and filters with its own matcher (`BlockCategories` for "same type only"), still going through `BlockMatcher.actualCheck` so Ultimine's whitelist/excluded tags apply.
- **Settings**: owned by the client (`client/ClientBoxes`, `config/ultimineshapes-boxes.json`) and sent to the server with `network/SyncBoxesPacket` on login and whenever the editor closes. The server keeps them in memory per player (`ServerBoxes`) and clamps all values.
- **Names in Ultimine's shape list**: Ultimine renders `Component.translatable("ftbultimine.shape." + getName())`. `client/BoxNameLanguage` wraps the active `Language` and answers those keys with the player's names; every other key is delegated. Minecraft swaps the language on resource reload, so the client tick re-installs the wrapper. No mixins.
- **Editor**: `client/BoxEditorScreen`, opened by the `;` keybind or the client-side `/ultibox` command (`client/ClientEvents`).

## 5. Testing a change

1. `./gradlew runClient`, open a world.
2. Press `;` (or `/ultibox`). Rename box 1, set length 4, width 5, height 3, close.
3. Hold the Ultimine key and scroll: the shape list should show your name. Look at a wall: the outline should go 4 into the wall, 5 to the right and 3 up, with the block you look at as the bottom-left corner.
4. Try the other anchor spots, floor and ceiling hits, and "Same type only" on a mixed stone/dirt wall.
5. Set a size above `max_blocks`: the editor shows a warning and the outline stops at the limit.
6. Change language in Options and check the custom names still show.
