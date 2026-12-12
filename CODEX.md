# Nova: notes for Codex
Target: Minecraft 26.2, Fabric, Java 25, unobfuscated Mojang names (no mappings line).

## State
Batches 1 and 2 written. NOT compiled or tested yet.

## First task
Push, let .github/workflows/build.yml run, and fix compile errors. Check every
failing name against the real 26.2 classes; do not guess from older versions.
Then test each module in game.

## Adding modules
Add a class (or TextModule lambda) in Modules.ALL. Menu, HUD and config pick it up.
Only add a module when it really works; no placeholder toggles.

## Still to do
Reach 125 working modules, search, category tabs, options page,
tile icons, HUD position editing.
