#!/usr/bin/env python3
"""Sanity-check registry uniqueness and the explicitly implemented module allowlist."""
import pathlib
import re
import sys

root = pathlib.Path(__file__).resolve().parents[1]
registry = (root / "src/main/java/dev/nova/menu/ModuleRegistry.java").read_text()
hud = (root / "src/main/java/dev/nova/menu/NovaHud.java").read_text()

blocks = re.findall(r"addMany\(Category\.\w+,\s*(.*?)\);", registry, re.S)
modules = [name for block in blocks for name in re.findall(r'"([^"]+)"', block)]
if len(modules) != len(set(modules)):
    sys.exit(f"Duplicate module names: {len(modules) - len(set(modules))}")

match = re.search(
    r"private static boolean isImplemented\(String name\)\s*\{\s*return Set\.of\((.*?)\)\.contains\(name\);",
    registry,
    re.S,
)
if not match:
    sys.exit("Could not locate the implemented-module allowlist.")

ready = set(re.findall(r'"([^"]+)"', match.group(1)))
missing = sorted(ready - set(modules))
if missing:
    sys.exit("Implemented names missing from registry: " + ", ".join(missing))

hud_modules = {
    "FPS", "Current FPS", "Keystrokes", "Armor Status", "Armor Helmet",
    "Armor Chestplate", "Armor Leggings", "Armor Boots", "Health",
    "Current Health", "Absorption", "Hunger", "Food Level", "Air",
    "Air Supply", "Coordinates", "Block Coordinates", "Direction",
    "Saturation", "Experience", "Sprinting", "Horizontal Speed", "Yaw",
    "Pitch", "Velocity X", "Velocity Y", "Velocity Z", "On Ground",
    "Sneaking", "Swimming", "Fall Distance", "Health Percentage",
    "Hunger Percentage", "Max Health", "Health Missing", "Position X",
    "Position Y", "Position Z", "Block X", "Block Y", "Block Z",
}
for name in sorted(ready & hud_modules):
    if f'"{name}"' not in hud:
        sys.exit(f"HUD renderer reference missing: {name}")

actions = {"Bright Gamma", "No View Bob", "Wide FOV", "Auto Sprint"}
for name in sorted(actions):
    if name not in ready:
        sys.exit(f"Client action missing from allowlist: {name}")
    if name != "Auto Sprint" and f'case "{name}"' not in registry:
        sys.exit(f"Client action switch missing: {name}")

print(f"OK: {len(modules)} unique entries; {len(ready)} implemented; remaining entries are marked SOON.")
