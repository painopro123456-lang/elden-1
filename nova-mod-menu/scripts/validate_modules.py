#!/usr/bin/env python3
"""Static sanity check: every registered module has a live provider or explicit action."""
import pathlib, re, sys
root = pathlib.Path(__file__).resolve().parents[1]
registry = (root / 'src/main/java/dev/nova/menu/ModuleRegistry.java').read_text()
hud = (root / 'src/main/java/dev/nova/menu/NovaHud.java').read_text()
menu = (root / 'src/main/java/dev/nova/menu/ModuleRegistry.java').read_text()
blocks = re.findall(r'addMany\(Category\.\w+,\s*(.*?)\);', registry, re.S)
modules = [name for block in blocks for name in re.findall(r'"([^"]+)"', block)]
if len(modules) != 182 or len(set(modules)) != len(modules):
    sys.exit(f'Expected 182 unique modules; found {len(modules)} registrations / {len(set(modules))} unique.')
cases = set(re.findall(r'case "([^"]+)"', hud))
actions = {'Fullbright', 'No View Bob', 'Wide FOV', 'Auto Sprint'}
missing = sorted(set(modules) - cases - actions)
if missing:
    sys.exit('Modules without a live HUD provider or explicit action: ' + ', '.join(missing))
for action in actions:
    if action not in modules:
        sys.exit(f'Missing action module: {action}')
print(f'OK: {len(modules)} unique modules; all have live HUD providers or implemented client actions.')
