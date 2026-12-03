# Ultimine Custom Shapes

An addon for [FTB Ultimine](https://www.curseforge.com/minecraft/mc-mods/ftb-ultimine-forge) that adds **Custom Box** shapes. Each one is its own entry in Ultimine's shape list, with a name and size you set in an in-game editor.

Built for Minecraft 1.20.1, Forge 47.x, FTB Ultimine 2001.1.x. The mod must be installed on both client and server (singleplayer handles that automatically).

## Usage

Open the editor with **`;`** (rebind under Controls → "Ultimine Custom Shapes") or by typing `/ultibox`.

| Editor part | What it does |
|---|---|
| Tabs at the top | Pick which box you're editing (3 by default) |
| Name | Shown in Ultimine's shape list instead of "Custom Box 1" |
| Length / Width / Height | Box size, 1–64 each, relative to where you look: length = away from you, width = sideways, height = up. Arrows change it by 1, or by 5 with Shift held |
| Block you hit (3×3 grid) | Where the block you hit sits on the front of the box. Default bottom left: the box grows to your right and upward |
| Mines | **Every block** in the box, or **Same type only** (see below) |

Changes are saved when you close the editor. Then hold your Ultimine key and scroll to your box; the outline shows what will be mined.

How the box is oriented:

- **Hit a wall**: length goes into the wall, away from you. Width runs left to right, height runs up.
- **Hit a floor**: the block you hit is the top row; the box goes down, and length runs in the direction you face.
- **Hit a ceiling**: the block you hit is the bottom row; the box goes up, and length runs in the direction you face.

The up/down part of "Block you hit" only applies to walls.

Your boxes are stored on your own computer in `config/ultimineshapes-boxes.json`, so they follow you into every world and server.

### Same type only

Matches the block you hit, plus blocks in the same group:

| Group | Includes |
|---|---|
| Stone | stone, deepslate, andesite, diorite, granite, tuff, cobblestone (and modded stone in those tags) |
| Nether | netherrack, basalt, blackstone |
| End | end stone |
| Dirt | dirt, grass, podzol, mud, moss… |
| Sand & gravel | sand, red sand, gravel |
| Sandstone, Terracotta, Ores, Wood (logs + planks), Leaves | each its own group |

### Examples

An 8×8 wall, 1 block thick, standing at its thin end and hitting the bottom block: length 8, width 1, height 8.

A 16×16×8 room: stand in a corner of where the room will go, facing into it, hit the floor-level block in front of you, with length 16, width 16, height 8. That's 2048 blocks, so raise Ultimine's `max_blocks` first (see below), or carve it in slices of 16 × 1 × 8.

## Settings

`config/ultimineshapes-common.toml`:

- `slots` (1–10, default 3): how many Custom Box entries appear in Ultimine's shape list. Needs a restart; on a server, the server and every client must use the same number.

Ultimine's own settings in `saves/<world>/serverconfig/ftbultimine-server.snbt` that matter:

- `max_blocks`: the box is cut off at this many blocks (nearest layers first). Default is 64. The editor warns when your box is bigger.
- Ultimine itself skips blocks that are **harder** than the block you hit, or that your tool can't harvest. Hitting stone won't take out deepslate or ores in the box; hit the hardest block if you want those too.
- Blocks in Ultimine's excluded-blocks tag are always skipped. Its `merge_tags_shaped` setting is not used by Custom Box; the "Mines" option replaces it.

## Development

See [docs/SETUP.md](docs/SETUP.md). Design decisions are in [docs/adr/](docs/adr/).

## License

MIT, see [LICENSE](LICENSE). The license file is also packed into the mod jar.
