# MacroKeybind Mod Support

[![JetBrains Marketplace Version](https://img.shields.io/jetbrains/plugin/v/37182-macrokeybind-mod-support)](https://plugins.jetbrains.com/plugin/37182-macrokeybind-mod-support)
[![JetBrains Marketplace Downloads](https://img.shields.io/jetbrains/plugin/d/37182-macrokeybind-mod-support)](https://plugins.jetbrains.com/plugin/37182-macrokeybind-mod-support)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Plugin for **IntelliJ IDEA** and other JetBrains IDEs (**2024.3+**) providing full language support for **Minecraft Macro / Keybind Mod** (Mumfrey) scripts (`.txt` and `.mkb`), covering Minecraft **1.5.2**, **1.8**, and **1.12.2**.

![MacroKeybind Mod Support overview](docs/screenshots/overview.png)

## Features

- **Native `.txt` and `.mkb` support:**
  - **Automatic `.txt` detection:** `.txt` files containing `$${` or located inside a `macros/` folder (e.g., `.minecraft/liteconfig/common/macros/`) are automatically recognized as MacroKeybind scripts without affecting ordinary `.txt` project files — including when opening, creating, or pasting `$${` into an open `.txt` file.
  - **Manual toggle:** right-click any `.txt` file (in the editor or Project view) and choose **Treat as MacroKeybind Script** / **Reset to Plain Text (.txt)**.
  - **New → MacroKeybind Script:** create ready-to-use `.txt` or `.mkb` scripts from templates (*Macro script*, *Toggle loop macro*, *Chat event macro*).
- **Syntax Highlighting & Minecraft Chat Colors:**
  - Customizable under *Settings → Editor → Color Scheme → MacroKeybind*.
  - Inline rendering of Minecraft color and formatting codes (`&0`–`&f`, `§0`–`§f`, `&l`, `&o`, `&n`, `&m`, `&k`, `&r`) inside quoted strings and unquoted arguments in commands such as `LOG(...)` and `ECHO(...)`.
  - Clickable color swatches in the editor gutter with live Minecraft chat preview tooltips, quick-doc preview (`Ctrl+Q` / hover), and a visual `Alt+Enter` color & formatting picker.
- **Context-Aware Autocomplete & Live Templates:**
  - Built-in commands and control-flow keywords with signatures, version badges, and automatic `()` insertion.
  - Environment variables and script-declared variables (including inside `%...%` and strings such as `"%HEA..."`).
  - Version-aware Minecraft item IDs inside `PICK`, `GETSLOT`, `CRAFT`, `CRAFTANDWAIT`, `GETITEMINFO`, `ACHIEVEMENTGET`, and `TOAST` (numeric IDs in `1.5.2`, string IDs in `1.8` / `1.12.2`).
  - Color codes when typing `&` or `§` (with color swatches), `$$<...>` file include paths, `FOREACH(...)` iterators, `KEY`/`KEYDOWN(...)` controls, and `$$` interactive parameters.
  - 12 built-in Live Templates (`script`, `toggle`, `loop`, `forinv`, `foreach`, `if`, `ifelse`, `ifhp`, `ifdur`, `chat`, `unsafe`, `logc`).
- **Navigation, Structure View & Refactoring (`Ctrl+Click` / `Shift+F6` / `Alt+7`):**
  - Navigate to included `.txt` / `.mkb` scripts via `$$<file>` with Quick Fix creation for missing files.
  - Variable usage highlighting (reads and writes) and single-file variable Rename (`Shift+F6`) across assignments, commands, and `%...%` expansions.
  - Structure View outline panel showing includes, variables, and `IF`/`DO`/`FOR`/`UNSAFE` block hierarchy.
- **Parameter Info, Auto-Formatting & One-Line Export (`Ctrl+P` / `Ctrl+Alt+L`):**
  - Parameter hints highlighting the active argument inside commands and control-flow headers.
  - Automatic block indentation (`$${ }$$`, `IF`/`ENDIF`, `DO`/`LOOP`/`WHILE`/`UNTIL`, `FOR`/`NEXT`, `UNSAFE`/`ENDUNSAFE`), line breaks after `;` and between consecutive commands, code folding, and delimiter matching (`$${ }$$`, `()`, `[]`), configurable under *Settings → Editor → Code Style → MacroKeybind*.
  - **Copy as One-Line Macro** action to minify multi-line scripts into a compact single-line `$${...}$$` macro for in-game keybindings.
- **Quick Documentation, Quick Fixes & Version Validation:**
  - Command signatures, descriptions, usage examples, argument count validation, unclosed-block error diagnostics, target Minecraft version compatibility warnings, and `Alt+Enter` Quick Fixes (close blocks, create include files, switch version, or replace version-specific commands).
  - Status Bar widget (`MacroKeybind: All / 1.5.2 / 1.8 / 1.12.2`) for one-click version switching directly from the editor.

## Screenshots

### Version-Aware Minecraft Item Autocomplete (`.txt` & `.mkb`)

![Minecraft item completion](docs/screenshots/item-completion.png)

### One-Line Export & Manual `.txt` Toggle

![Copy as One-Line Macro and manual txt toggle](docs/screenshots/quick-actions.png)

### New MacroKeybind Script Templates

![New MacroKeybind Script modal](docs/screenshots/new-script-templates.png)

## Installation

- **[JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37182-macrokeybind-mod-support):** open *Settings → Plugins → Marketplace*, search for **MacroKeybind Mod Support**, and click **Install** (or install directly from the Marketplace page).
- **Manual installation:** download the `.zip` archive from GitHub Releases (or build it locally with `buildPlugin`), then go to *Settings → Plugins → ⚙️ → Install Plugin from Disk...* and select the `.zip` file.

## Configuration

- **Language settings:** *Settings → Languages & Frameworks → MacroKeybind* — configure the target Minecraft version (**All**, **1.5.2**, **1.8**, or **1.12.2**), unknown command warnings, Minecraft color rendering, and automatic `.txt` detection.
- **Appearance & formatting:** *Settings → Editor → Color Scheme → MacroKeybind* and *Settings → Editor → Code Style → MacroKeybind*.

## Development & Verification

> Requires **JDK 21**.

```bash
# Run tests and verify plugin project configuration
./gradlew verifyPluginProjectConfiguration test

# Run the official IntelliJ Plugin Verifier (2024.3+ compatibility)
./gradlew verifyPlugin

# Launch a sandbox IntelliJ IDEA instance with the plugin loaded
./gradlew runIde

# Build the installable plugin archive (.zip) in build/distributions/
./gradlew buildPlugin
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

## CI/CD & Publishing

- [ci.yml](.github/workflows/ci.yml) runs tests and builds the plugin on every `pull_request` targeting `main`.
- [release.yml](.github/workflows/release.yml) runs on every `push` to `main` (and via manual `workflow_dispatch`), verifying, testing, and building the `.zip`, creating or updating the GitHub Release `v<version>` (matching `version` in [build.gradle.kts](build.gradle.kts)) with the downloadable `.zip` attached, and publishing new versions to JetBrains Marketplace when `PUBLISH_TOKEN` (and optionally `CERTIFICATE_CHAIN`, `PRIVATE_KEY`, and `PRIVATE_KEY_PASSWORD` for plugin signing) are configured in repository secrets.

## License

Distributed under the [MIT License](LICENSE).
