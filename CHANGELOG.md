# Changelog

All notable changes to **MacroKeybind Mod Support** will be documented in this file.

## [1.0.0] - 2026-12-08

### Added
- Full language support for Minecraft Macro / Keybind Mod scripts (`.txt` and `.mkb`), targeting Minecraft **1.5.2**, **1.8**, and **1.12.2**.
- Automatic `.txt` detection (for files containing `$${` or placed under `macros/` folders) with live editor refresh and manual context-menu toggle (*Treat as MacroKeybind Script* / *Reset to Plain Text*).
- Syntax highlighting with customizable Color Scheme settings and semantic annotator checks (unclosed/stray control blocks, target Minecraft version warnings, and unknown command checks).
- Inline Minecraft chat color & formatting code rendering (`&0`–`&f`, `§0`–`§f`, `&l`, `&o`, `&n`, `&m`, `&k`, `&r`) inside quoted strings and unquoted `LOG`/`ECHO` arguments, plus `&`/`§` color autocomplete and chat-style hover preview.
- Context-aware autocomplete for built-in commands, environment variables, file variables, `FOREACH` iterators, `KEY`/`KEYDOWN` controls, and `$$` parameters.
- Quick documentation (`Ctrl+Q` / hover) with signatures, examples, and supported Minecraft versions.
- Auto-formatting (`Ctrl+Alt+L`), smart indentation on Enter, semicolon line breaking, and Code Style configuration.
- **New → MacroKeybind Script** templates for `.txt` and `.mkb` scripts.
- Code folding, brace matching (`$${ }$$`, `()`, `[]`), and comment toggling.
