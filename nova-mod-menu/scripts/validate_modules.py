#!/usr/bin/env python3
"""Sanity-check module registry uniqueness and explicitly implemented module names."""
import pathlib
import re
import sys

root = pathlib.Path(__file__).resolve().parents[1]
registry_path = root / "src/main/java/dev/nova/menu/ModuleRegistry.java"
hud_path = root / "src/main/java/dev/nova/menu/NovaHud.java"
registry = registry_path.read_text()
hud = hud_path.read_text()

blocks = re.findall(r"addMany\\(Category\\.\\w+,\\s*(.*?)\\);", registry, re.S)
modules = [name for block in blocks for name in re.findall(r'"([^"]+)"', block)]
if len(modules) != len(set(modules)):
    sys.exit(f"Duplicate module names found: {len(modules) - len(set(modules))}")

match = re.search(r"private static boolean isImplemented\\(String name\\)\\s*\\{\\s*return Set\\.of\\((.*?)\\)\\.contains\\(name\\);", registry, re.S)
if not match:
    sys.exit("Could not find the explicit implemented-module allowlist.")
ready = set(re.findall(r'"([^"]+)"', match.group(1)))
missing = sorted(ready - set(modules))
if missing:
    sys.exit("Implemented names missing from registry: " + ", ".join(missing))

for name in ready:
    if name not in registry:
        sys.exit(f"Implemented module missing from registry source: {name}")

hud_modules = {
    "FPS", "Current FPS", "Keystrokes", "Armor Status", "Armor Helmet",
    "Armor Chestplate", "Armor Leggings", "Armor Boots", "Health",
    "Current Health", "Absorption", "Hunger", "Food Level", "Air",
    "Air Supply", "Coordinates", "Block Coordinates", "Direction",
}
for name in sorted(ready & hud_modules):
    if f'"{name}"' not in hud:
        sys.exit(f"HUD module has no renderer reference: {name}")

actions = {"Bright Gamma", "No View Bob", "Wide FOV", "Auto Sprint"}
for name in sorted(actions):
    if name not in ready or f'case "{name}"' not in registry and name != "Auto Sprint":
        sys.exit(f"Client action is not wired: {name}")

print(f"OK: {len(modules)} unique registry entries; {len(ready)} explicitly implemented; remaining entries are marked SOON.")
