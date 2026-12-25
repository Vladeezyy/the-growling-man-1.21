#!/usr/bin/env python3
"""26.3 -> 26.4, second pass over the MCreator + GeckoLib mods, after the knowledge base's scripts/port_264.py:
the renames that need no decision. Idempotent; run from the checkout root."""
import os, re, subprocess

def add_import(t, name):
    line = f'import {name};\n'
    return t if line in t else re.sub(r'(?m)^(package [^\n]+\n)', lambda m: m.group(1) + '\n' + line, t, count=1)

def port(t):
    # the network buffer only looks registries up (HolderGetter), and so do block entity saves
    t = re.sub(r'\b(\w*[bB]uf(?:fer)?)\.registryAccess\(\)', r'\1.registries()', t)
    if 'HolderLookup.Provider' in t:
        t = t.replace('HolderLookup.Provider', 'HolderGetter.Provider')
        t = add_import(t, 'net.minecraft.core.HolderGetter')
        if not re.search(r'\bHolderLookup\.', t):
            t = t.replace('import net.minecraft.core.HolderLookup;\n', '')
    t = re.sub(r'(?:net\.minecraft\.commands\.)?\bCommands\.LEVEL_', 'net.minecraft.commands.CommandPermissionLevels.LEVEL_', t)
    t = re.sub(r'\b(Fluids\.\w+(?:\.get\(\))?)\.getSource\(false\)', r'\1.getSource()', t)
    # 26.4 counts the fall distance before checkFallDamage: a flying mob that only skipped the check has to drop it
    t = t.replace('void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {\n\t}\n',
                  'void checkFallDamage(boolean onGroundIn, BlockState state, BlockPos pos) {\n\t\tthis.resetFallDistance();\n\t}\n')
    # spawns(type) alone leaves the egg without a dispenser behavior (26.3: every spawn egg had one)
    if '.spawns(' in t and 'DispenseBehaviorIds' not in t:
        t = re.sub(r'\.spawns\(((?:[^()]|\([^()]*\))*)\)', r'.spawns(\1).dispensed(DispenseBehaviorIds.SPAWN_EGG)', t)
        t = add_import(t, 'net.minecraft.core.dispenser.DispenseBehaviorIds')
    return t

changed = 0
for f in filter(os.path.exists, subprocess.check_output(['git', 'ls-files', '*.java'], text=True).split('\n')[:-1]):
    old = open(f, encoding='utf-8', newline='').read()
    new = port(old)
    if new != old:
        open(f, 'w', encoding='utf-8', newline='').write(new); changed += 1
print(changed, 'files changed')
