# Shortcuts & Live Templates

## Essential Editor Shortcuts

| Action | Windows / Linux | macOS | What it does |
| --- | --- | --- | --- |
| **Smart Autocomplete** | `Ctrl+Space` | `Ctrl+Space` | Commands, env/user variables (`%...%`), Minecraft items (`PICK`/`GETSLOT`/`CRAFT`), `$$<...>` file includes, `&`/`§` color codes, `FOREACH` iterators, and `KEY` controls |
| **Parameter Info** | `Ctrl+P` | `Cmd+P` | Highlights the active argument inside commands and `IF`/`DO`/`FOR`/`FOREACH` headers |
| **Quick Documentation** | `Ctrl+Q` | `F1` | Command signature, examples, supported versions, and live Minecraft chat color preview |
| **Reformat Code** | `Ctrl+Alt+L` | `Cmd+Option+L` | Auto-indents blocks and splits one-line `;`-separated macros into readable lines |
| **Go to Included File** | `Ctrl+Click` | `Cmd+Click` | Opens files referenced by `$$<helper.txt>` or `$$<sub/common.mkb>` |
| **Rename Variable** | `Shift+F6` | `Shift+F6` | Renames `@`, `#`, and `&` variables across assignments, commands, and `%...%` expansions |
| **Quick Fixes & Color Picker** | `Alt+Enter` | `Option+Enter` | Opens the visual Minecraft color picker, closes unclosed blocks, creates missing include files, or swaps version-specific commands |
| **Structure View** | `Alt+7` | `Cmd+7` | Outlines `$$<...>` includes, variables, and nested control-flow blocks |

## Visual Color Preview & Picker

Lines containing Minecraft color codes (`&0`–`&f`, `§0`–`§f`) display a clickable color swatch in the editor gutter.

- **Hover** the swatch to see a live Minecraft chat preview of the line.
- **Click** the swatch — or press `Alt+Enter` on any color code — to pick a new color or formatting code visually.

## Built-in Live Templates

Type any abbreviation inside a MacroKeybind script and press **Tab**:

| Abbreviation | Expands to |
| --- | --- |
| `script` | `$${ ... }$$` script wrapper |
| `toggle` | Full toggleable `@flag` loop macro with colored start/stop `LOG` |
| `loop` | `DO(count) ... WAIT(delay) ... LOOP` |
| `forinv` | `FOR(#slot, 9, 35) ... SLOTCLICK(%#slot%, 0, true) ... NEXT` |
| `foreach` | `FOREACH(iterator) ... NEXT` |
| `if` | `IF(condition) ... ENDIF` |
| `ifelse` | `IF(condition) ... ELSE ... ENDIF` |
| `ifhp` | Low-health check (`IF(HEALTH < 10) ... ECHO("/heal") ... ENDIF`) |
| `ifdur` | Low-durability guard (`IF(DURABILITY < 20) ... STOP() ... ENDIF`) |
| `chat` | Chat event regex matcher (`IFMATCHES(%CHATCLEAN%, "...") ... ENDIF`) |
| `unsafe` | `UNSAFE(ticks) ... ENDUNSAFE` |
| `logc` | Colored local chat `LOG(&8[&a&lTag&8] &7Message)` |
