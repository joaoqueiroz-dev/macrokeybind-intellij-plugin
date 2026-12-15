# Minecraft Versions

**MacroKeybind Mod Support** understands the differences between **Minecraft 1.5.2**, **1.8**, and **1.12.2** — switching the target version in the Status Bar updates item autocomplete and compatibility diagnostics immediately.

## Item ID Autocomplete by Version

Inside item-taking commands (`PICK`, `GETSLOT`, `CRAFT`, `CRAFTANDWAIT`, `GETITEMINFO`, `ACHIEVEMENTGET`, and `TOAST`), autocomplete adapts to your selected Minecraft version:

- **Minecraft 1.5.2:** suggests legacy numeric IDs (e.g., `276` for Diamond Sword, `338` for Sugar Canes, `364` for Steak, `351:15` for Bone Meal, `322:1` for Enchanted Golden Apple) and filters out newer items. You can still search by item name (e.g., typing `diamond` or `steak`).
- **Minecraft 1.8 & 1.12.2:** suggests string IDs (e.g., `diamond_sword`, `reeds`, `cooked_beef`, plus version additions like `prismarine`, `sea_lantern`, `slime` in `1.8+` and `totem_of_undying`, `shield`, `elytra`, `observer` in `1.12.2`).

## Version-Specific Commands & Variables

| Feature / Area | Minecraft 1.5.2 | Minecraft 1.8 | Minecraft 1.12.2 |
| --- | --- | --- | --- |
| Resource / Texture Packs | `TEXTUREPACK(...)` | `RESOURCEPACKS(...)` | `RESOURCEPACKS(...)` |
| Local Notifications | `ACHIEVEMENTGET(...)` | `ACHIEVEMENTGET(...)` | `TOAST(...)` |
| Chat & Titles | `LOG`, `ECHO`, `MODIFY` | + `TITLE`, `LOGRAW`, `REGEXREPLACE` | + `TITLE`, `LOGRAW`, `REGEXREPLACE` |
| Player & Combat Vars | `HEALTH`, `HUNGER`, `DURABILITY`, `MODE` | + `UUID`, `GAMEMODE`, `MAXHEALTH`, `SATURATION`, `BOWCHARGE` | + `OFFHANDITEM`, `ATTACKPOWER`, `GETSLOTITEMEXT`, `KEY(swapHands)` |

## Automatic Diagnostics & Quick Fixes

When a script uses a command, keyword, or environment variable unavailable in your selected target version, the plugin highlights it with a warning and offers `Alt+Enter` Quick Fixes to:

- **Replace the command** with its version equivalent (e.g., `TEXTUREPACK` ↔ `RESOURCEPACKS`, `ACHIEVEMENTGET` ↔ `TOAST`);
- **Switch the target Minecraft version** in one click.
