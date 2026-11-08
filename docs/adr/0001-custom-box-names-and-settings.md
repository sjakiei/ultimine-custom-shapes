# 1. Custom Box names via a Language wrapper, settings owned by the client

Date: 2026-11-08

## Context

Each named box should be its own entry in FTB Ultimine's shape list, showing the name the player typed. Ultimine's `ShapeRegistry` is frozen at server start, and it displays a shape as `Component.translatable("ftbultimine.shape." + shape.getName())`, so names can't be added as shapes at runtime or come from a static lang file.

The box settings must be known on the server (Ultimine computes the block list there) and editable from a client-side screen.

## Decision

- Register a fixed number of slots (`slots` config, default 3) as `custom_box_1..N` at setup.
- On the client, wrap the active `net.minecraft.locale.Language` and answer only the `ftbultimine.shape.custom_box_N` keys with the player's names. Re-install the wrapper every client tick if Minecraft replaced it.
- Store box settings on the client (`config/ultimineshapes-boxes.json`) and push them to the server on login and when the editor closes. The server keeps them in memory per player and sanitizes them.

## Reasoning

- A mixin into Ultimine's HUD code would tie us to Ultimine's internal method names and need a mixin/refmap build setup. The Language wrapper only depends on vanilla's `Language` API and Ultimine's public translation-key convention.
- Client-owned settings let your boxes follow you to every world and server, and need only one packet direction. The cost: the old `/ultibox size ...` server commands are gone; `/ultibox` now opens the editor.
- Fixed slots mean unused entries still show in the shape list. Lowering `slots` is the workaround.
