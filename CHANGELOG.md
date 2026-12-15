# Changelog

All notable changes to **MacroKeybind Mod Support** will be documented in this file.

## [1.1.0] - 2026-12-14

### Added
- **Parameter Info (`Ctrl+P`):** live parameter hints with active parameter highlighting inside built-in commands and control blocks (`IF`, `DO`, `FOR`, `FOREACH`, `UNSAFE`).
- **Live Templates:** 12 snippets under the `MacroKeybind` context (`script`, `toggle`, `loop`, `forinv`, `foreach`, `if`, `ifelse`, `ifhp`, `ifdur`, `chat`, `unsafe`, `logc`).
- **Minecraft Item Autocomplete:** version-aware item suggestions inside `PICK`, `GETSLOT`, `CRAFT`, `CRAFTANDWAIT`, `GETITEMINFO`, `ACHIEVEMENTGET`, and `TOAST` (numeric legacy IDs for `1.5.2`, string IDs for `1.8` and `1.12.2`).
- **Copy as One-Line Macro:** right-click/edit action that strips comments, collapses newlines into `;` statement separators, and copies a ready-to-paste `$${...}$$` macro.
- **Visual Color Preview & Selector:** clickable gutter color swatches with live Minecraft chat preview tooltips and an `Alt+Enter` visual color & formatting picker.
- **Status Bar Target Version Widget:** one-click `MacroKeybind: <version>` selector in the IDE status bar to switch between `All`, `1.5.2`, `1.8`, and `1.12.2`.
- **File Include Support (`$$<file>`):** `Ctrl+Click` navigation to referenced `.txt`/`.mkb` scripts, path autocomplete inside `$$<...>`, and *Create macro file* Quick Fix for missing includes.
- **Smart Quick Fixes & Arity Validation:** argument count diagnostics for built-in commands plus `Alt+Enter` Quick Fixes to close unclosed blocks (`ENDIF`, `LOOP`, `NEXT`, `ENDUNSAFE`), swap version-specific commands (`TEXTUREPACK` ↔ `RESOURCEPACKS`, `ACHIEVEMENTGET` ↔ `TOAST`), or switch target Minecraft version.
- **Variable Usages & Rename (`Shift+F6`):** highlights read/write occurrences under the caret and renames `@`/`#`/`&` variables cleanly across assignments, command calls, and `%...%` expansions.
- **Structure View (`Alt+7`):** outline panel displaying includes, variables, and nested `IF`/`DO`/`FOR`/`UNSAFE` blocks.

### Changed
- Replaced deprecated `DaemonCodeAnalyzer.restart(PsiFile)` call with `DaemonCodeAnalyzer.settingsChanged()` for zero Plugin Verifier warnings.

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
