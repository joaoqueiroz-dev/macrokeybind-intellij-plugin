# Getting Started

## Open your Minecraft macros folder

Open your existing Macro / Keybind Mod folder directly in IntelliJ IDEA (or any JetBrains IDE `2024.3+`):

- Default path: `.minecraft/liteconfig/common/macros/`

All `.txt` files inside a `macros/` folder — as well as any `.txt` file containing `$${` anywhere in your project — are automatically detected as MacroKeybind scripts without affecting ordinary plain-text files.

## Creating a new script

Right-click any folder in the **Project** view and choose **New → MacroKeybind Script**:

- **Macro script (`.txt`)** — standard script ready for Minecraft
- **Toggle loop macro (`.txt`)** — toggleable `@flag` loop boilerplate
- **Chat event macro (`.txt`)** — `IFMATCHES(%CHATCLEAN%, ...)` handler
- **Macro script (`.mkb`)** — dedicated extension for standalone projects

## Manual `.txt` toggle

If a `.txt` file does not start with `$${` and is outside `macros/`, right-click it in the editor or **Project** view and select **Treat as MacroKeybind Script**. You can switch it back anytime with **Reset to Plain Text (.txt)**.

## Selecting your target Minecraft version

Click the **`MacroKeybind: All`** widget in the bottom-right **Status Bar** to switch between **All (1.5.2 - 1.12.2)**, **Minecraft 1.5.2**, **Minecraft 1.8**, and **Minecraft 1.12.2**.

You can also customize settings under:

- **Settings → Languages & Frameworks → MacroKeybind** (target version, unknown command warnings, inline color rendering, `.txt` auto-detection)
- **Settings → Editor → Color Scheme → MacroKeybind**
- **Settings → Editor → Code Style → MacroKeybind**

## Going between IntelliJ and Minecraft keybinds

- **Minecraft → IntelliJ:** Paste a single-line macro (`$${IF(@up);UNSET(@up);STOP();ENDIF}$$`) into a `.txt` or `.mkb` file and press **Ctrl+Alt+L** (**Cmd+Option+L** on macOS) to split statements and indent every block cleanly.
- **IntelliJ → Minecraft:** Right-click in the editor and choose **Copy as One-Line Macro** (or select a snippet first) to strip comments, join statements with `;`, and copy a compact `$${...}$$` string ready to paste into an in-game keybind or button.
