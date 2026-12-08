package dev.joaoqueiroz.macrokeybind.lang.model

import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets.ALL_VERSIONS
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets.V1_12_2_ONLY
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets.V1_5_2_ONLY
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets.V1_5_2_TO_1_8
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets.V1_8_PLUS

object MacroRegistry {

    private fun cmd(
        name: String,
        signature: String,
        summary: String,
        description: String,
        example: String,
        versions: Set<MacroVersion> = ALL_VERSIONS,
        category: String,
        takesArguments: Boolean = true,
        isControlFlow: Boolean = false
    ) = MacroCommandSpec(
        name = name,
        signature = signature,
        summary = summary,
        description = description,
        example = example,
        versions = versions,
        category = category,
        takesArguments = takesArguments,
        isControlFlow = isControlFlow
    )

    private fun env(
        name: String,
        type: String,
        summary: String,
        description: String,
        example: String,
        versions: Set<MacroVersion> = ALL_VERSIONS,
        category: String
    ) = MacroEnvVarSpec(
        name = name,
        type = type,
        summary = summary,
        description = description,
        example = example,
        versions = versions,
        category = category
    )

    val commands: List<MacroCommandSpec> = listOf(
        // --- Control Flow ---
        cmd("IF", "IF(<condition>)", "Conditional branch", "Executes the following block if <condition> evaluates to true.", "IF(HEALTH < 10)\n  ECHO(\"/heal\")\nENDIF", ALL_VERSIONS, "Control Flow", true, true),
        cmd("ELSEIF", "ELSEIF(<condition>)", "Secondary conditional branch", "Evaluates another condition if previous IF/ELSEIF branches were false.", "ELSEIF(HEALTH < 15)\n  LOG(\"Low HP\")", ALL_VERSIONS, "Control Flow", true, true),
        cmd("ELSE", "ELSE", "Fallback branch", "Executes when all preceding IF/ELSEIF conditions are false.", "ELSE\n  LOG(\"HP OK\")\nENDIF", ALL_VERSIONS, "Control Flow", false, true),
        cmd("ENDIF", "ENDIF", "End IF block", "Closes an IF / IFMATCHES / IFCONTAINS block.", "ENDIF", ALL_VERSIONS, "Control Flow", false, true),
        cmd("IIF", "IIF(<condition>, <trueText>, [falseText])", "Inline conditional chat/output", "Outputs <trueText> if <condition> is true, otherwise outputs [falseText].", "IIF(HEALTH < 10, \"/heal\", \"/feed\")", ALL_VERSIONS, "Control Flow", true, true),
        cmd("IFMATCHES", "IFMATCHES(<subject>, <pattern>, [&target], [group])", "Regex match conditional", "Enters block if <subject> matches regex <pattern>, optionally capturing into [&target].", "IFMATCHES(%CHATCLEAN%, \"^\\[VIP\\] (\\w+)\", &vip, 1)\n  LOG(\"VIP: %&vip%\")\nENDIF", ALL_VERSIONS, "Control Flow", true, true),
        cmd("IFCONTAINS", "IFCONTAINS(<haystack>, <needle>)", "Substring conditional", "Enters block if <haystack> contains <needle> (case-insensitive).", "IFCONTAINS(%CHATCLEAN%, \"joined the game\")\n  ECHO(\"Welcome!\")\nENDIF", ALL_VERSIONS, "Control Flow", true, true),
        cmd("IFBEGINSWITH", "IFBEGINSWITH(<text>, <prefix>)", "Prefix conditional", "Enters block if <text> begins with <prefix>.", "IFBEGINSWITH(%CHATCLEAN%, \"[PM]\")\n  LOG(\"Private message\")\nENDIF", V1_8_PLUS, "Control Flow", true, true),
        cmd("IFENDSWITH", "IFENDSWITH(<text>, <suffix>)", "Suffix conditional", "Enters block if <text> ends with <suffix>.", "IFENDSWITH(%ITEM%, \"_sword\")\n  LOG(\"Holding sword\")\nENDIF", V1_8_PLUS, "Control Flow", true, true),
        cmd("DO", "DO([count])", "Start loop block", "Starts a loop that repeats forever or [count] times until LOOP, WHILE, or UNTIL.", "DO(10)\n  KEY(attack)\n  WAIT(200ms)\nLOOP", ALL_VERSIONS, "Control Flow", true, true),
        cmd("LOOP", "LOOP", "End DO loop", "Ends a DO loop block and jumps back to DO.", "DO\n  WAIT(1)\nLOOP", ALL_VERSIONS, "Control Flow", false, true),
        cmd("WHILE", "WHILE(<condition>)", "Condition-checked loop end", "Repeats the preceding DO block while <condition> evaluates to true.", "DO\n  WAIT(500ms)\nWHILE(HEALTH < 20)", ALL_VERSIONS, "Control Flow", true, true),
        cmd("UNTIL", "UNTIL(<condition>)", "Negated condition loop end", "Repeats the preceding DO block until <condition> evaluates to true.", "DO\n  WAIT(500ms)\nUNTIL(HEALTH == 20)", ALL_VERSIONS, "Control Flow", true, true),
        cmd("FOR", "FOR(<#var>, <start>, <end>, [step])", "Numeric counter loop", "Loops <#var> from <start> to <end> (inclusive) with optional [step].", "FOR(#i, 0, 8)\n  SLOT(%#i%)\n  WAIT(100ms)\nNEXT", ALL_VERSIONS, "Control Flow", true, true),
        cmd("FOREACH", "FOREACH(<iterator>, [var...])", "Iterate over collection", "Iterates over a built-in iterator (players, effects, enchants, controls, etc.) or array.", "FOREACH(players)\n  LOG(%PLAYERNAME%)\nNEXT", ALL_VERSIONS, "Control Flow", true, true),
        cmd("NEXT", "NEXT", "End FOR/FOREACH loop", "Ends a FOR or FOREACH block.", "NEXT", ALL_VERSIONS, "Control Flow", false, true),
        cmd("BREAK", "BREAK", "Exit innermost loop", "Immediately breaks out of the innermost DO, FOR, or FOREACH loop.", "IF(HEALTH < 4)\n  BREAK\nENDIF", ALL_VERSIONS, "Control Flow", false, true),
        cmd("UNSAFE", "UNSAFE([maxTicks])", "Disable per-tick throttling", "Runs commands inside the block without the 1-tick/loop yield limit (up to [maxTicks]).", "UNSAFE(100)\n  FOR(#i, 0, 35)\n    // fast scan\n  NEXT\nENDUNSAFE", ALL_VERSIONS, "Control Flow", true, true),
        cmd("ENDUNSAFE", "ENDUNSAFE", "End UNSAFE block", "Restores normal tick scheduling after an UNSAFE block.", "ENDUNSAFE", ALL_VERSIONS, "Control Flow", false, true),

        // --- Execution & Timing ---
        cmd("WAIT", "WAIT(<time>)", "Pause script execution", "Pauses for <time> (e.g. 500ms, 10t for ticks, 2 for seconds).", "WAIT(500ms)", ALL_VERSIONS, "Execution"),
        cmd("EXEC", "EXEC(<file.txt>, [taskName], [params...])", "Run external macro script asynchronously", "Starts <file.txt> in a background macro task with optional [taskName] and arguments.", "EXEC(\"miner.txt\", \"minerTask\")", ALL_VERSIONS, "Execution"),
        cmd("STOP", "STOP([taskName])", "Stop running macro(s)", "Stops the specified macro task, or all running macros (or current macro) if omitted.", "STOP(\"minerTask\")", ALL_VERSIONS, "Execution", false),
        cmd("ISRUNNING", "ISRUNNING(<taskName>, [flag])", "Check if macro task is running", "Returns/sets [flag] to true if <taskName> is currently running.", "ISRUNNING(\"minerTask\", #active)", V1_8_PLUS, "Execution"),
        cmd("IMPORT", "IMPORT(<configName>)", "Import configuration", "Applies keybindings/settings from another MacroMod configuration.", "IMPORT(\"PvP\")", ALL_VERSIONS, "Execution"),
        cmd("UNIMPORT", "UNIMPORT(<configName>)", "Remove imported configuration", "Removes an imported overlay configuration.", "UNIMPORT(\"PvP\")", ALL_VERSIONS, "Execution"),
        cmd("CONFIG", "CONFIG(<configName>)", "Switch active configuration", "Switches the active Macro/Keybind Mod configuration profile.", "CONFIG(\"Factions\")", ALL_VERSIONS, "Execution"),

        // --- Chat & Display ---
        cmd("ECHO", "ECHO(<message>)", "Send chat message or server command", "Sends <message> directly to the server chat.", "ECHO(\"/home\")", ALL_VERSIONS, "Chat & Display"),
        cmd("LOG", "LOG(<message>)", "Print local chat message", "Prints <message> locally to the client chat window (supports & color codes).", "LOG(\"&aMacro started! HP: %HEALTH%\")", ALL_VERSIONS, "Chat & Display"),
        cmd("LOGTO", "LOGTO(<target>, <message>)", "Log to textarea or file", "Writes <message> to a GUI textarea control or a log file inside logs/.", "LOGTO(\"debug.txt\", \"Coords: %XPOS% %YPOS% %ZPOS%\")", ALL_VERSIONS, "Chat & Display"),
        cmd("LOGRAW", "LOGRAW(<json>)", "Print raw JSON text component", "Displays a formatted Minecraft JSON chat component locally.", "LOGRAW(\"{\\\"text\\\":\\\"Click me\\\",\\\"color\\\":\\\"aqua\\\"}\")", V1_8_PLUS, "Chat & Display"),
        cmd("CLEARCHAT", "CLEARCHAT", "Clear client chat history", "Clears all messages currently shown in the chat HUD.", "CLEARCHAT", ALL_VERSIONS, "Chat & Display", false),
        cmd("FILTER", "FILTER", "Suppress incoming chat message", "Used inside onChat/ChatFilter to block the current chat message from displaying.", "FILTER", ALL_VERSIONS, "Chat & Display", false),
        cmd("PASS", "PASS", "Allow filtered chat message", "Used inside ChatFilter to allow the message through.", "PASS", ALL_VERSIONS, "Chat & Display", false),
        cmd("MODIFY", "MODIFY(<newText>)", "Replace incoming chat message", "Used inside ChatFilter to rewrite the incoming chat message text.", "MODIFY(\"&7[Chat] %CHAT%\")", ALL_VERSIONS, "Chat & Display"),
        cmd("TITLE", "TITLE(<title>, [subtitle], [fadeIn], [stay], [fadeOut])", "Show on-screen title", "Displays a Minecraft title and optional subtitle locally.", "TITLE(\"&6Alert\", \"Low durability!\", 10, 40, 10)", V1_8_PLUS, "Chat & Display"),
        cmd("POPUPMESSAGE", "POPUPMESSAGE(<message>, [animate])", "Show actionbar popup message", "Displays a message above the hotbar (actionbar slot).", "POPUPMESSAGE(\"&eAutoFarm active\", true)", V1_8_PLUS, "Chat & Display"),
        cmd("TOAST", "TOAST(<type>, <icon>, <title>, [subtitle], [ticks])", "Show advancement-style toast", "Displays a 1.12.2 toast notification banner locally.", "TOAST(\"advancement\", \"diamond_sword\", \"Ready!\", \"PvP kit equipped\")", V1_12_2_ONLY, "Chat & Display"),
        cmd("ACHIEVEMENTGET", "ACHIEVEMENTGET(<text>, [item])", "Show achievement banner", "Displays a local achievement popup banner with optional item icon.", "ACHIEVEMENTGET(\"Macro Ready!\", \"diamond\")", V1_5_2_TO_1_8, "Chat & Display"),
        cmd("SHOWGUI", "SHOWGUI(<screenName>, [backScreen])", "Open custom MacroMod GUI screen", "Displays a custom GUI layout defined in MacroMod.", "SHOWGUI(\"hud_menu\")", ALL_VERSIONS, "Chat & Display"),
        cmd("GUI", "GUI([screenName])", "Open built-in Minecraft screen", "Opens a built-in screen (inventory, chat, options, controls, macrobind, etc.) or closes current GUI if empty.", "GUI(\"inventory\")", ALL_VERSIONS, "Chat & Display", false),
        cmd("SETLABEL", "SETLABEL(<labelName>, <text>, [binding])", "Update GUI label text", "Sets the displayed text (and optional variable binding) of a custom GUI label.", "SETLABEL(\"hp_lbl\", \"HP: %HEALTH%\")", ALL_VERSIONS, "Chat & Display"),
        cmd("SETPROPERTY", "SETPROPERTY(<controlName>, <property>, <value>)", "Modify GUI control property", "Updates a property (visible, colour, background, text, etc.) on a GUI control.", "SETPROPERTY(\"status_bar\", \"visible\", true)", ALL_VERSIONS, "Chat & Display"),
        cmd("GETPROPERTY", "GETPROPERTY(<controlName>, <property>, <&outVar>)", "Read GUI control property", "Reads a property from a GUI control into <&outVar>.", "GETPROPERTY(\"status_bar\", \"text\", &txt)", ALL_VERSIONS, "Chat & Display"),
        cmd("REPL", "REPL", "Open interactive Macro REPL", "Opens the interactive Macro/Keybind Mod REPL console.", "REPL", V1_12_2_ONLY, "Chat & Display", false),

        // --- Variables & Arrays ---
        cmd("SET", "SET(<var>, [value])", "Assign variable value", "Sets <var> to [value] (or true for boolean variables if [value] is omitted).", "SET(#count, 10)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("UNSET", "UNSET(<var>)", "Clear or reset variable", "Unsets/resets <var> (false for boolean, 0 for integer, empty for string).", "UNSET(@autofarm)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("TOGGLE", "TOGGLE(<boolVar>)", "Invert boolean variable", "Flips a boolean variable between true and false.", "TOGGLE(@autofarm)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("INC", "INC(<#var>, [amount])", "Increment integer variable", "Adds [amount] (default 1) to integer variable <#var>.", "INC(#kills, 1)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("DEC", "DEC(<#var>, [amount])", "Decrement integer variable", "Subtracts [amount] (default 1) from integer variable <#var>.", "DEC(#remaining, 1)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("RANDOM", "RANDOM(<#var>, [max], [min])", "Generate random integer", "Stores a random integer between [min] (default 0) and [max] into <#var>.", "RANDOM(#roll, 100, 1)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("PUSH", "PUSH(<array[]>, <value>)", "Append value to array", "Appends <value> to the end of <array[]>.", "PUSH(&targets[], \"Steve\")", ALL_VERSIONS, "Variables & Arrays"),
        cmd("POP", "POP(<array[]>, [outVar])", "Remove and return last array item", "Removes the last element from <array[]> and stores it in [outVar].", "POP(&targets[], &last)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("PUT", "PUT(<array[]>, <value>)", "Insert value into first empty slot or append", "Puts <value> into the first free slot of <array[]>.", "PUT(&queue[], \"task1\")", ALL_VERSIONS, "Variables & Arrays"),
        cmd("INDEXOF", "INDEXOF(<array[]>, <#outVar>, <value>, [caseSensitive])", "Find index in array", "Stores the index of <value> in <array[]> into <#outVar> (-1 if not found).", "INDEXOF(&targets[], #idx, \"Steve\")", ALL_VERSIONS, "Variables & Arrays"),
        cmd("ARRAYSIZE", "ARRAYSIZE(<array[]>, <#outVar>)", "Get array length", "Stores the number of elements in <array[]> into <#outVar>.", "ARRAYSIZE(&targets[], #len)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("JOIN", "JOIN(<glue>, <array[]>, <&outVar>)", "Join array elements into string", "Concatenates elements of <array[]> separated by <glue> into <&outVar>.", "JOIN(\", \", &targets[], &list)", ALL_VERSIONS, "Variables & Arrays"),
        cmd("SPLIT", "SPLIT(<separator>, <source>, <&array[]>)", "Split string into array", "Splits <source> by <separator> into <&array[]>.", "SPLIT(\" \", %CHATCLEAN%, &words[])", ALL_VERSIONS, "Variables & Arrays"),

        // --- Strings & Regex & Math ---
        cmd("MATCH", "MATCH(<subject>, <pattern>, [target...])", "Regex match extraction", "Matches <subject> against regex <pattern> and captures groups into target variables.", "MATCH(%CHATCLEAN%, \"Balance: \\$(\\d+)\", #bal)", ALL_VERSIONS, "Strings & Math"),
        cmd("REPLACE", "REPLACE(<&var>, <search>, [replace])", "Replace text in string variable", "Replaces all occurrences of <search> in <&var> with [replace].", "REPLACE(&msg, \"foo\", \"bar\")", ALL_VERSIONS, "Strings & Math"),
        cmd("REGEXREPLACE", "REGEXREPLACE(<&var>, <pattern>, [replace])", "Regex replace in string variable", "Replaces matches of regex <pattern> in <&var> with [replace].", "REGEXREPLACE(&msg, \"Â§.\", \"\")", V1_8_PLUS, "Strings & Math"),
        cmd("STRIP", "STRIP(<&outVar>, <text>)", "Strip Minecraft formatting codes", "Removes Â§ color/formatting codes from <text> and saves into <&outVar>.", "STRIP(&clean, %CHAT%)", ALL_VERSIONS, "Strings & Math"),
        cmd("UCASE", "UCASE(<text>, <&outVar>)", "Convert text to uppercase", "Stores uppercase version of <text> in <&outVar>.", "UCASE(%PLAYER%, &upper)", V1_8_PLUS, "Strings & Math"),
        cmd("LCASE", "LCASE(<text>, <&outVar>)", "Convert text to lowercase", "Stores lowercase version of <text> in <&outVar>.", "LCASE(%PLAYER%, &lower)", V1_8_PLUS, "Strings & Math"),
        cmd("STRINGSUB", "STRINGSUB(<text>, <start>, [length], <&outVar>)", "Substring extraction", "Extracts substring starting at <start> into <&outVar>.", "STRINGSUB(%CHATCLEAN%, 0, 5, &prefix)", V1_8_PLUS, "Strings & Math"),
        cmd("SQRT", "SQRT(<value>, <#outVar>)", "Integer square root", "Computes floor square root of <value> into <#outVar>.", "SQRT(%#distSq%, #dist)", V1_8_PLUS, "Strings & Math"),
        cmd("TIME", "TIME(<&outVar>, [format])", "Get formatted timestamp", "Formats the current system date/time using Java SimpleDateFormat into <&outVar>.", "TIME(&now, \"HH:mm:ss\")", ALL_VERSIONS, "Strings & Math"),
        cmd("EVAL", "EVAL(<#outVar>, <expression>)", "Evaluate expression", "Evaluates <expression> and stores result in <#outVar>.", "EVAL(#res, \"2 + 3 * 4\")", V1_8_PLUS, "Strings & Math"),

        // --- Input, Movement & Camera ---
        cmd("KEY", "KEY(<control>)", "Tap control binding for 1 tick", "Triggers a Minecraft control binding (attack, use, jump, forward, etc.) for one tick.", "KEY(attack)", ALL_VERSIONS, "Input & Movement"),
        cmd("KEYDOWN", "KEYDOWN(<control>)", "Hold control binding down", "Holds down a Minecraft control binding until KEYUP is called.", "KEYDOWN(forward)", ALL_VERSIONS, "Input & Movement"),
        cmd("KEYUP", "KEYUP(<control>)", "Release control binding", "Releases a previously held control binding.", "KEYUP(forward)", ALL_VERSIONS, "Input & Movement"),
        cmd("TOGGLEKEY", "TOGGLEKEY(<control>)", "Toggle held state of control binding", "Toggles whether <control> is held down.", "TOGGLEKEY(sneak)", ALL_VERSIONS, "Input & Movement"),
        cmd("PRESS", "PRESS(<lwjglKeyCode>)", "Simulate keyboard key press", "Presses a raw LWJGL key code.", "PRESS(65)", ALL_VERSIONS, "Input & Movement"),
        cmd("TYPE", "TYPE(<text>)", "Type text into active GUI field", "Types <text> as keyboard characters into an open GUI text field.", "TYPE(\"/msg \")", ALL_VERSIONS, "Input & Movement"),
        cmd("SPRINT", "SPRINT", "Enable sprinting", "Starts sprinting.", "SPRINT", ALL_VERSIONS, "Input & Movement", false),
        cmd("UNSPRINT", "UNSPRINT", "Disable sprinting", "Stops sprinting.", "UNSPRINT", ALL_VERSIONS, "Input & Movement", false),
        cmd("LOOK", "LOOK(<yaw>, <pitch>, [time])", "Rotate player view", "Turns player camera to (<yaw>, <pitch>) or relative (+/-) angles over optional [time].", "LOOK(+90, 0, 0.3)", ALL_VERSIONS, "Input & Movement"),
        cmd("LOOKS", "LOOKS(<yaw>, <pitch>, [time])", "Smoothly rotate player view", "Smoothly interpolates camera rotation to (<yaw>, <pitch>) over [time].", "LOOKS(0, 45, 0.5)", ALL_VERSIONS, "Input & Movement"),
        cmd("CALCYAWTO", "CALCYAWTO(<x>, <z>, [#yawVar], [#distVar])", "Calculate yaw and distance to coordinates", "Calculates horizontal yaw angle and distance from player to (<x>, <z>).", "CALCYAWTO(100, -250, #yaw, #dist)", V1_8_PLUS, "Input & Movement"),

        // --- Inventory & Crafting ---
        cmd("SLOT", "SLOT(<slotNumber>)", "Select hotbar slot", "Selects hotbar slot (1-9).", "SLOT(1)", ALL_VERSIONS, "Inventory"),
        cmd("GETSLOT", "GETSLOT(<itemId>, <#outVar>, [startSlot])", "Find item slot in open inventory", "Finds the first slot containing <itemId> starting at [startSlot] (-1 if not found).", "GETSLOT(\"cooked_beef\", #slot, 9)", ALL_VERSIONS, "Inventory"),
        cmd("GETSLOTITEM", "GETSLOTITEM(<slot>, <&idVar>, [#stackSizeVar], [#dataVar])", "Inspect item in slot", "Reads item ID, stack count, and metadata/damage of <slot>.", "GETSLOTITEM(0, &id, #count, #dmg)", ALL_VERSIONS, "Inventory"),
        cmd("GETSLOTITEMEXT", "GETSLOTITEMEXT(<slot>, <&idVar>, [#countVar], [#dataVar], <&nameVar>)", "Inspect item with display name", "Reads item ID, count, metadata, and custom display name of <slot>.", "GETSLOTITEMEXT(0, &id, #count, #dmg, &name)", V1_12_2_ONLY, "Inventory"),
        cmd("SLOTCLICK", "SLOTCLICK(<slot>, [button], [shift])", "Click inventory slot", "Clicks inventory <slot> (0=left, 1=right; shift=true for shift-click).", "SLOTCLICK(%#slot%, 0, true)", ALL_VERSIONS, "Inventory"),
        cmd("PICK", "PICK(<itemId...>)", "Select item from hotbar", "Selects the hotbar slot matching any listed item ID.", "PICK(\"diamond_sword\", \"iron_sword\")", ALL_VERSIONS, "Inventory"),
        cmd("CRAFT", "CRAFT(<itemId>, [amount], [throwAway], [verbose])", "Auto-craft item", "Crafts [amount] of <itemId> using inventory or open crafting table.", "CRAFT(\"torch\", 16)", ALL_VERSIONS, "Inventory"),
        cmd("CRAFTANDWAIT", "CRAFTANDWAIT(<itemId>, [amount], [throwAway], [verbose])", "Auto-craft item synchronously", "Crafts <itemId> and pauses the script until crafting completes.", "CRAFTANDWAIT(\"bread\", 4)", ALL_VERSIONS, "Inventory"),
        cmd("RESPAWN", "RESPAWN", "Respawn after death", "Clicks the Respawn button if the player is on the death screen.", "RESPAWN", ALL_VERSIONS, "Inventory", false),

        // --- World, Client & Audio ---
        cmd("GETID", "GETID(<x>, <y>, <z>, <&idVar>, [#dataVar])", "Get block ID at world coordinates", "Reads the block ID and metadata at (<x>, <y>, <z>).", "GETID(%XPOS%, %YPOS%, %ZPOS%, &block, #meta)", ALL_VERSIONS, "World & Client"),
        cmd("GETIDREL", "GETIDREL(<dx>, <dy>, <dz>, <&idVar>, [#dataVar])", "Get block ID relative to player", "Reads the block ID and metadata at player position + (<dx>, <dy>, <dz>).", "GETIDREL(0, -1, 0, &under, #meta)", ALL_VERSIONS, "World & Client"),
        cmd("GETITEMINFO", "GETITEMINFO(<itemId>, <&nameVar>, [#maxStackVar], <&typeVar>, <&dropIdVar>)", "Lookup item metadata", "Queries Minecraft item registry info for <itemId>.", "GETITEMINFO(\"diamond_pickaxe\", &name)", V1_8_PLUS, "World & Client"),
        cmd("TRACE", "TRACE(<distance>, [entities])", "Raytrace block or entity ahead", "Performs a raytrace up to <distance> blocks and populates TRACE* environment variables.", "TRACE(32, true)", V1_12_2_ONLY, "World & Client"),
        cmd("PLAYSOUND", "PLAYSOUND(<soundName>, [volume])", "Play client sound", "Plays a Minecraft sound resource locally.", "PLAYSOUND(\"entity.experience_orb.pickup\", 100)", ALL_VERSIONS, "World & Client"),
        cmd("VOLUME", "VOLUME(<level>, [category])", "Set sound volume", "Sets master or category sound volume (0-100).", "VOLUME(50, \"music\")", ALL_VERSIONS, "World & Client"),
        cmd("FOG", "FOG([distance])", "Set render distance", "Changes Minecraft render distance (far/normal/short/tiny or chunk count).", "FOG(12)", ALL_VERSIONS, "World & Client"),
        cmd("FOV", "FOV(<degrees>, [time])", "Set camera FOV", "Sets field of view (30-110), optionally interpolating over [time].", "FOV(90, 0.2)", ALL_VERSIONS, "World & Client"),
        cmd("GAMMA", "GAMMA(<level>, [time])", "Set brightness/gamma", "Changes client brightness level.", "GAMMA(100)", ALL_VERSIONS, "World & Client"),
        cmd("SENSITIVITY", "SENSITIVITY(<level>, [time])", "Set mouse sensitivity", "Changes mouse sensitivity (0-200).", "SENSITIVITY(100)", ALL_VERSIONS, "World & Client"),
        cmd("SETPROPERTY", "SETPROPERTY(<control>, <prop>, <value>)", "Set GUI control property", "Modifies a GUI control property.", "SETPROPERTY(\"btn\", \"colour\", \"#FF0000\")", ALL_VERSIONS, "Chat & Display"),
        cmd("BIND", "BIND(<controlName>, <keyCode>)", "Rebind Minecraft key", "Changes a Minecraft control keybinding.", "BIND(\"key.jump\", 57)", ALL_VERSIONS, "World & Client"),
        cmd("STORE", "STORE(<type>, <name>)", "Save current location or friend", "Saves current coordinates or target into a list (place, home, etc.).", "STORE(\"place\", \"base\")", ALL_VERSIONS, "World & Client"),
        cmd("STOREOVER", "STOREOVER(<type>, <name>)", "Overwrite saved entry", "Overwrites an existing stored place/home.", "STOREOVER(\"place\", \"base\")", ALL_VERSIONS, "World & Client"),
        cmd("DISCONNECT", "DISCONNECT", "Disconnect from current server", "Leaves the current multiplayer server or singleplayer world.", "DISCONNECT", ALL_VERSIONS, "World & Client", false),
        cmd("TEXTUREPACK", "TEXTUREPACK(<packName...>)", "Select texture pack (1.5.2)", "Switches the active texture pack in Minecraft 1.5.2.", "TEXTUREPACK(\"Faithful\")", V1_5_2_ONLY, "World & Client"),
        cmd("RESOURCEPACKS", "RESOURCEPACKS(<packName...>)", "Select active resource packs", "Enables the specified resource packs in order.", "RESOURCEPACKS(\"Faithful.zip\")", V1_8_PLUS, "World & Client"),
        cmd("RELOADRESOURCES", "RELOADRESOURCES", "Reload client resources", "Reloads active resource packs and textures.", "RELOADRESOURCES", V1_8_PLUS, "World & Client", false),
        cmd("SHADERGROUP", "SHADERGROUP([shaderJson])", "Activate or clear shader group", "Enables a built-in post-processing shader or clears it if omitted.", "SHADERGROUP(\"shaders/post/blur.json\")", V1_8_PLUS, "World & Client"),
        cmd("CAMERA", "CAMERA([mode])", "Set third-person camera mode", "Switches camera view (0=first person, 1=third person back, 2=front) or cycles if omitted.", "CAMERA(1)", V1_8_PLUS, "World & Client"),
        cmd("PLACESIGN", "PLACESIGN(<line1>, <line2>, <line3>, <line4>, [autoConfirm])", "Auto-fill sign text", "Populates sign lines automatically when placing a sign.", "PLACESIGN(\"[Shop]\", \"1\", \"B 10\", \"Diamond\", true)", ALL_VERSIONS, "World & Client"),
        cmd("SETSLOTITEM", "SETSLOTITEM(<itemId>, <slot>, [amount], [damage])", "Set creative inventory slot", "Sets an item into a slot (Creative mode only).", "SETSLOTITEM(\"diamond\", 0, 64)", ALL_VERSIONS, "Inventory"),
        cmd("CLEARDOWN", "CLEARDOWN", "Clear held keys", "Releases any keys currently held down by MacroMod.", "CLEARDOWN", ALL_VERSIONS, "Input & Movement", false),
        cmd("SETRES", "SETRES(<width>, <height>)", "Resize Minecraft window", "Changes window dimensions to <width>x<height>.", "SETRES(1280, 720)", ALL_VERSIONS, "World & Client")
    ).distinctBy { it.name }

    val envVars: List<MacroEnvVarSpec> = listOf(
        // --- Player & Vitals ---
        env("PLAYER", "String", "Local player username", "The username of the local Minecraft player.", "LOG(\"Player: %PLAYER%\")", ALL_VERSIONS, "Player"),
        env("UUID", "String", "Local player UUID", "The UUID string of the local player.", "LOG(%UUID%)", V1_8_PLUS, "Player"),
        env("DISPLAYNAME", "String", "Player display name", "Player's formatted display name (may include team prefix/suffix).", "LOG(%DISPLAYNAME%)", ALL_VERSIONS, "Player"),
        env("HEALTH", "Int", "Player health (0-20)", "Current health points in half-hearts (20 = full health).", "IF(HEALTH < 8)\n  ECHO(\"/heal\")\nENDIF", ALL_VERSIONS, "Player"),
        env("MAXHEALTH", "Int", "Maximum health", "Maximum health points of the player.", "LOG(\"%HEALTH%/%MAXHEALTH%\")", V1_8_PLUS, "Player"),
        env("ARMOR", "Int", "Armor points (0-20)", "Current total armor defense points.", "LOG(\"Armor: %ARMOR%\")", ALL_VERSIONS, "Player"),
        env("HUNGER", "Int", "Food level (0-20)", "Current hunger bar level (20 = full).", "IF(HUNGER < 14)\n  PICK(\"cooked_beef\")\nENDIF", ALL_VERSIONS, "Player"),
        env("SATURATION", "Int", "Saturation level", "Current hidden food saturation level.", "LOG(%SATURATION%)", V1_8_PLUS, "Player"),
        env("OXYGEN", "Int", "Air remaining (0-300)", "Remaining underwater air ticks (300 = full).", "IF(OXYGEN < 60)\n  KEYDOWN(jump)\nENDIF", ALL_VERSIONS, "Player"),
        env("LEVEL", "Int", "XP level", "Current experience level.", "LOG(\"XP Level: %LEVEL%\")", ALL_VERSIONS, "Player"),
        env("XP", "Int", "XP progress inside level", "Current experience points within the current level.", "LOG(%XP%)", ALL_VERSIONS, "Player"),
        env("TOTALXP", "Int", "Total accumulated XP", "Total experience points accumulated.", "LOG(%TOTALXP%)", ALL_VERSIONS, "Player"),
        env("MODE", "Int", "Game mode ID", "Current game mode (0=Survival, 1=Creative, 2=Adventure, 3=Spectator).", "IF(MODE == 1)\n  LOG(\"Creative\")\nENDIF", ALL_VERSIONS, "Player"),
        env("GAMEMODE", "String", "Game mode name", "Name of current game mode (SURVIVAL, CREATIVE, ADVENTURE, SPECTATOR).", "LOG(%GAMEMODE%)", V1_8_PLUS, "Player"),
        env("FLYING", "Boolean", "Whether player is flying", "True if the player is currently flying.", "IF(FLYING)\n  LOG(\"In flight\")\nENDIF", ALL_VERSIONS, "Player"),
        env("CANFLY", "Boolean", "Whether flight is allowed", "True if the player is allowed to fly.", "LOG(%CANFLY%)", V1_8_PLUS, "Player"),
        env("ONGROUND", "Boolean", "Whether player is on ground", "True when standing on a solid block.", "IF(ONGROUND)\n  KEY(jump)\nENDIF", ALL_VERSIONS, "Player"),
        env("INWATER", "Boolean", "Whether player is in water", "True if the player is currently submerged or in water.", "IF(INWATER)\n  KEYDOWN(jump)\nENDIF", ALL_VERSIONS, "Player"),
        env("SNEAKING", "Boolean", "Whether player is sneaking", "True if the player is currently crouching.", "IF(SNEAKING)\n  LOG(\"Sneaking\")\nENDIF", ALL_VERSIONS, "Player"),
        env("SPRINTING", "Boolean", "Whether player is sprinting", "True if the player is currently sprinting.", "LOG(%SPRINTING%)", ALL_VERSIONS, "Player"),
        env("VEHICLE", "String", "Current ridden vehicle/entity", "Name of the entity the player is riding (e.g. Boat, Minecart, Horse, none).", "LOG(%VEHICLE%)", ALL_VERSIONS, "Player"),
        env("BOWCHARGE", "Int", "Bow draw charge", "Current bow draw progress when aiming a bow.", "IF(BOWCHARGE >= 20)\n  KEYUP(use)\nENDIF", V1_8_PLUS, "Player"),
        env("ATTACKPOWER", "Int", "Attack cooldown percentage (0-100)", "Melee attack cooldown charge percentage (1.9+ combat).", "IF(ATTACKPOWER == 100)\n  KEY(attack)\nENDIF", V1_12_2_ONLY, "Player"),

        // --- Position & Camera ---
        env("XPOS", "Int", "Player X block coordinate", "Integer X coordinate of the player.", "LOG(\"%XPOS% %YPOS% %ZPOS%\")", ALL_VERSIONS, "Position & Camera"),
        env("YPOS", "Int", "Player Y block coordinate", "Integer Y coordinate of the player.", "LOG(\"Y=%YPOS%\")", ALL_VERSIONS, "Position & Camera"),
        env("ZPOS", "Int", "Player Z block coordinate", "Integer Z coordinate of the player.", "LOG(\"Z=%ZPOS%\")", ALL_VERSIONS, "Position & Camera"),
        env("XPOSF", "String", "Exact player X coordinate", "Floating-point X position formatted as string.", "LOG(%XPOSF%)", V1_8_PLUS, "Position & Camera"),
        env("YPOSF", "String", "Exact player Y coordinate", "Floating-point Y position formatted as string.", "LOG(%YPOSF%)", V1_8_PLUS, "Position & Camera"),
        env("ZPOSF", "String", "Exact player Z coordinate", "Floating-point Z position formatted as string.", "LOG(%ZPOSF%)", V1_8_PLUS, "Position & Camera"),
        env("YAW", "Int", "Camera yaw (0-359)", "Horizontal camera angle in degrees.", "LOG(\"Yaw: %YAW%\")", ALL_VERSIONS, "Position & Camera"),
        env("PITCH", "Int", "Camera pitch (-90 to 90)", "Vertical camera angle in degrees.", "LOG(\"Pitch: %PITCH%\")", ALL_VERSIONS, "Position & Camera"),
        env("CARDINALYAW", "Int", "Relative cardinal yaw", "Yaw normalized relative to cardinal directions.", "LOG(%CARDINALYAW%)", V1_8_PLUS, "Position & Camera"),
        env("DIRECTION", "String", "Facing cardinal letter (N/E/S/W)", "Single-letter cardinal direction the player is facing.", "LOG(\"Facing %DIRECTION%\")", ALL_VERSIONS, "Position & Camera"),
        env("DIMENSION", "String", "Current dimension name", "NETHER, SURFACE, or END.", "IF(DIMENSION == \"NETHER\")\n  LOG(\"In Nether\")\nENDIF", ALL_VERSIONS, "Position & Camera"),
        env("BIOME", "String", "Current biome name", "Name of the biome at the player's position.", "LOG(\"Biome: %BIOME%\")", ALL_VERSIONS, "Position & Camera"),
        env("LIGHT", "Int", "Light level at player (0-15)", "Combined sky/block light level at player's feet.", "IF(LIGHT < 8)\n  LOG(\"Dark!\")\nENDIF", ALL_VERSIONS, "Position & Camera"),
        env("CHUNKUPDATES", "Int", "Active chunk updates", "Number of chunk render updates per frame.", "LOG(%CHUNKUPDATES%)", ALL_VERSIONS, "Position & Camera"),

        // --- Held Items & Equipment ---
        env("ITEM", "String", "Held item ID", "Item ID in the selected main hand hotbar slot.", "LOG(\"Holding: %ITEM%\")", ALL_VERSIONS, "Items & Armor"),
        env("ITEMIDDMG", "String", "Held item ID with damage", "Held item formatted as id:damage.", "LOG(%ITEMIDDMG%)", V1_8_PLUS, "Items & Armor"),
        env("ITEMNAME", "String", "Held item display name", "Localized or custom display name of held item.", "LOG(%ITEMNAME%)", ALL_VERSIONS, "Items & Armor"),
        env("ITEMCODE", "String", "Held item internal code", "Internal item identifier string.", "LOG(%ITEMCODE%)", ALL_VERSIONS, "Items & Armor"),
        env("STACKSIZE", "Int", "Held item stack count", "Number of items in the currently held stack.", "IF(STACKSIZE < 5)\n  LOG(\"Running low!\")\nENDIF", ALL_VERSIONS, "Items & Armor"),
        env("DURABILITY", "Int", "Held item remaining durability", "Remaining uses before held item breaks.", "IF(DURABILITY < 20)\n  STOP()\nENDIF", ALL_VERSIONS, "Items & Armor"),
        env("INVSLOT", "Int", "Selected hotbar slot (1-9)", "Currently selected hotbar slot index (1 through 9).", "LOG(\"Slot %INVSLOT%\")", ALL_VERSIONS, "Items & Armor"),
        env("MAINHANDITEM", "String", "Main hand item ID", "Item ID in the main hand.", "LOG(%MAINHANDITEM%)", V1_12_2_ONLY, "Items & Armor"),
        env("MAINHANDITEMNAME", "String", "Main hand item display name", "Display name of the main hand item.", "LOG(%MAINHANDITEMNAME%)", V1_12_2_ONLY, "Items & Armor"),
        env("MAINHANDSTACKSIZE", "Int", "Main hand stack size", "Stack count in the main hand.", "LOG(%MAINHANDSTACKSIZE%)", V1_12_2_ONLY, "Items & Armor"),
        env("MAINHANDDURABILITY", "Int", "Main hand item durability", "Remaining durability of the main hand item.", "LOG(%MAINHANDDURABILITY%)", V1_12_2_ONLY, "Items & Armor"),
        env("OFFHANDITEM", "String", "Offhand item ID", "Item ID held in the offhand slot.", "IF(OFFHANDITEM != \"totem_of_undying\")\n  LOG(\"No totem!\")\nENDIF", V1_12_2_ONLY, "Items & Armor"),
        env("OFFHANDITEMNAME", "String", "Offhand item display name", "Display name of the offhand item.", "LOG(%OFFHANDITEMNAME%)", V1_12_2_ONLY, "Items & Armor"),
        env("OFFHANDSTACKSIZE", "Int", "Offhand stack size", "Stack count in the offhand slot.", "LOG(%OFFHANDSTACKSIZE%)", V1_12_2_ONLY, "Items & Armor"),
        env("OFFHANDDURABILITY", "Int", "Offhand item durability", "Remaining durability of the offhand item.", "LOG(%OFFHANDDURABILITY%)", V1_12_2_ONLY, "Items & Armor"),
        env("HELMID", "String", "Equipped helmet ID", "Item ID of equipped helmet.", "LOG(%HELMID%)", ALL_VERSIONS, "Items & Armor"),
        env("HELMDURABILITY", "Int", "Helmet durability", "Remaining durability of equipped helmet.", "IF(HELMDURABILITY < 15)\n  LOG(\"Helmet low!\")\nENDIF", ALL_VERSIONS, "Items & Armor"),
        env("CHESTPLATEID", "String", "Equipped chestplate ID", "Item ID of equipped chestplate.", "LOG(%CHESTPLATEID%)", ALL_VERSIONS, "Items & Armor"),
        env("CHESTPLATEDURABILITY", "Int", "Chestplate durability", "Remaining durability of equipped chestplate.", "LOG(%CHESTPLATEDURABILITY%)", ALL_VERSIONS, "Items & Armor"),
        env("LEGGINGSID", "String", "Equipped leggings ID", "Item ID of equipped leggings.", "LOG(%LEGGINGSID%)", ALL_VERSIONS, "Items & Armor"),
        env("LEGGINGSDURABILITY", "Int", "Leggings durability", "Remaining durability of equipped leggings.", "LOG(%LEGGINGSDURABILITY%)", ALL_VERSIONS, "Items & Armor"),
        env("BOOTSID", "String", "Equipped boots ID", "Item ID of equipped boots.", "LOG(%BOOTSID%)", ALL_VERSIONS, "Items & Armor"),
        env("BOOTSDURABILITY", "Int", "Boots durability", "Remaining durability of equipped boots.", "LOG(%BOOTSDURABILITY%)", ALL_VERSIONS, "Items & Armor"),

        // --- Hit & Raytrace ---
        env("HIT", "String", "Crosshair hit type", "TILE, ENTITY, or NONE depending on what the crosshair targets.", "IF(HIT == \"TILE\")\n  LOG(\"Block: %HITID%\")\nENDIF", ALL_VERSIONS, "Hit & Trace"),
        env("HITID", "String", "Targeted block/entity ID", "ID of the block or entity under the crosshair.", "LOG(%HITID%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITDATA", "Int", "Targeted block metadata", "Metadata value of the targeted block.", "LOG(%HITDATA%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITNAME", "String", "Targeted block/entity name", "Display name of targeted block or entity.", "LOG(%HITNAME%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITSIDE", "String", "Targeted block face", "Side of targeted block (N, S, E, W, T, B).", "LOG(%HITSIDE%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITX", "Int", "Targeted block X", "X coordinate of block under crosshair.", "LOG(%HITX%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITY", "Int", "Targeted block Y", "Y coordinate of block under crosshair.", "LOG(%HITY%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITZ", "Int", "Targeted block Z", "Z coordinate of block under crosshair.", "LOG(%HITZ%)", ALL_VERSIONS, "Hit & Trace"),
        env("HITUUID", "String", "Targeted entity UUID", "UUID of entity under crosshair (1.8+).", "LOG(%HITUUID%)", V1_8_PLUS, "Hit & Trace"),
        env("TRACETYPE", "String", "Raytrace result type", "TILE, ENTITY, or NONE populated by TRACE().", "TRACE(30)\nLOG(%TRACETYPE%: %TRACENAME%)", V1_12_2_ONLY, "Hit & Trace"),
        env("TRACEID", "String", "Raytraced block/entity ID", "ID found by the last TRACE() call.", "LOG(%TRACEID%)", V1_12_2_ONLY, "Hit & Trace"),
        env("TRACENAME", "String", "Raytraced block/entity name", "Name found by the last TRACE() call.", "LOG(%TRACENAME%)", V1_12_2_ONLY, "Hit & Trace"),
        env("TRACEX", "Int", "Raytrace hit X", "X coordinate from last TRACE() call.", "LOG(%TRACEX%)", V1_12_2_ONLY, "Hit & Trace"),
        env("TRACEY", "Int", "Raytrace hit Y", "Y coordinate from last TRACE() call.", "LOG(%TRACEY%)", V1_12_2_ONLY, "Hit & Trace"),
        env("TRACEZ", "Int", "Raytrace hit Z", "Z coordinate from last TRACE() call.", "LOG(%TRACEZ%)", V1_12_2_ONLY, "Hit & Trace"),

        // --- World, Server & Client ---
        env("SERVER", "String", "Connected server address", "Hostname/IP of current server or Singleplayer.", "LOG(%SERVER%)", ALL_VERSIONS, "World & Client"),
        env("SERVERNAME", "String", "Server list display name", "Custom name of server in multiplayer list.", "LOG(%SERVERNAME%)", ALL_VERSIONS, "World & Client"),
        env("ONLINEPLAYERS", "Int", "Number of online players", "Count of players currently listed in tab list.", "LOG(\"Online: %ONLINEPLAYERS%\")", ALL_VERSIONS, "World & Client"),
        env("MAXPLAYERS", "Int", "Server max player slots", "Maximum player capacity of the server.", "LOG(%MAXPLAYERS%)", ALL_VERSIONS, "World & Client"),
        env("PING", "Int", "Player latency in ms", "Estimated ping to server in milliseconds.", "LOG(\"Ping: %PING%ms\")", V1_8_PLUS, "World & Client"),
        env("FPS", "Int", "Frames per second", "Current client rendering FPS.", "LOG(\"FPS: %FPS%\")", ALL_VERSIONS, "World & Client"),
        env("TIME", "String", "System clock time", "Current local system time.", "LOG(%TIME%)", ALL_VERSIONS, "World & Client"),
        env("DATE", "String", "System date", "Current local date.", "LOG(%DATE%)", ALL_VERSIONS, "World & Client"),
        env("DATETIME", "String", "System date & time", "Current local date and time.", "LOG(%DATETIME%)", ALL_VERSIONS, "World & Client"),
        env("TIMESTAMP", "Int", "Unix timestamp (seconds)", "Current Unix epoch timestamp in seconds.", "LOG(%TIMESTAMP%)", V1_8_PLUS, "World & Client"),
        env("TICKS", "Int", "World time ticks (0-24000)", "Current in-game time of day in ticks.", "LOG(%TICKS%)", ALL_VERSIONS, "World & Client"),
        env("DAYTIME", "String", "Formatted in-game time", "In-game clock formatted as HH:MM.", "LOG(%DAYTIME%)", ALL_VERSIONS, "World & Client"),
        env("DAY", "Int", "In-game day number", "Current world day count.", "LOG(%DAY%)", V1_8_PLUS, "World & Client"),
        env("RAIN", "Int", "Rain strength (0-100)", "Current precipitation intensity.", "IF(RAIN > 0)\n  LOG(\"Raining\")\nENDIF", ALL_VERSIONS, "World & Client"),
        env("GUI", "String", "Active GUI screen name", "Class/name of the currently open Minecraft GUI (or NONE).", "IF(GUI == \"NONE\")\n  LOG(\"In game\")\nENDIF", ALL_VERSIONS, "World & Client"),
        env("CONTAINERSLOTS", "Int", "Total slots in open container", "Number of slots in the currently open chest/inventory.", "LOG(%CONTAINERSLOTS%)", V1_8_PLUS, "World & Client"),
        env("SHADERGROUP", "String", "Active shader group", "Current shader path (1.8+).", "LOG(%SHADERGROUP%)", V1_8_PLUS, "World & Client"),
        env("FOV", "Int", "Current FOV setting", "Current field of view setting.", "LOG(%FOV%)", ALL_VERSIONS, "World & Client"),
        env("GAMMA", "Int", "Current brightness setting", "Current gamma/brightness setting.", "LOG(%GAMMA%)", ALL_VERSIONS, "World & Client"),
        env("SENSITIVITY", "Int", "Current mouse sensitivity", "Current mouse sensitivity setting.", "LOG(%SENSITIVITY%)", ALL_VERSIONS, "World & Client"),
        env("DIFFICULTY", "String", "World difficulty", "PEACEFUL, EASY, NORMAL, or HARD.", "LOG(%DIFFICULTY%)", V1_8_PLUS, "World & Client"),

        // --- Event & Input State ---
        env("CHAT", "String", "Last chat message (with color codes)", "Full raw chat line received in onChat / ChatFilter.", "LOG(%CHAT%)", ALL_VERSIONS, "Events & Input"),
        env("CHATCLEAN", "String", "Last chat message (plain text)", "Last chat line with formatting codes stripped.", "IFCONTAINS(%CHATCLEAN%, \"[System]\")\n  LOG(\"Notice\")\nENDIF", ALL_VERSIONS, "Events & Input"),
        env("CHATMESSAGE", "String", "Chat message text", "Message portion of incoming chat (in ChatFilter).", "LOG(%CHATMESSAGE%)", V1_8_PLUS, "Events & Input"),
        env("CHATPLAYER", "String", "Chat sender name", "Detected sender player name in chat.", "LOG(%CHATPLAYER%)", V1_8_PLUS, "Events & Input"),
        env("JOINEDPLAYER", "String", "Player who joined server", "Username of the player who triggered onPlayerJoined.", "ECHO(\"Welcome %JOINEDPLAYER%!\")", ALL_VERSIONS, "Events & Input"),
        env("PICKUPID", "String", "Picked-up item ID", "Item ID that triggered onPickupItem.", "LOG(%PICKUPID%)", ALL_VERSIONS, "Events & Input"),
        env("PICKUPAMOUNT", "Int", "Picked-up item count", "Stack count of item in onPickupItem.", "LOG(%PICKUPAMOUNT%)", ALL_VERSIONS, "Events & Input"),
        env("CTRL", "Boolean", "Control key held", "True if Ctrl is currently pressed.", "IF(CTRL)\n  LOG(\"Ctrl held\")\nENDIF", ALL_VERSIONS, "Events & Input"),
        env("ALT", "Boolean", "Alt key held", "True if Alt is currently pressed.", "IF(ALT)\n  LOG(\"Alt held\")\nENDIF", ALL_VERSIONS, "Events & Input"),
        env("SHIFT", "Boolean", "Shift key held", "True if Shift is currently pressed.", "IF(SHIFT)\n  LOG(\"Shift held\")\nENDIF", ALL_VERSIONS, "Events & Input"),
        env("LMOUSE", "Boolean", "Left mouse button held", "True if left mouse button is pressed.", "IF(LMOUSE)\n  LOG(\"Clicking\")\nENDIF", ALL_VERSIONS, "Events & Input"),
        env("RMOUSE", "Boolean", "Right mouse button held", "True if right mouse button is pressed.", "IF(RMOUSE)\n  LOG(\"Right clicking\")\nENDIF", ALL_VERSIONS, "Events & Input"),
        env("MIDDLEMOUSE", "Boolean", "Middle mouse button held", "True if middle mouse button is pressed.", "LOG(%MIDDLEMOUSE%)", ALL_VERSIONS, "Events & Input"),
        env("KEYID", "Int", "Triggering key code", "LWJGL key code of the key that launched this macro.", "LOG(%KEYID%)", ALL_VERSIONS, "Events & Input"),
        env("KEYNAME", "String", "Triggering key name", "Name of the key that launched this macro.", "LOG(%KEYNAME%)", ALL_VERSIONS, "Events & Input"),

        // --- Iterator Variables ---
        env("PLAYERNAME", "String", "Current player in FOREACH(players)", "Username of current player during FOREACH(players).", "FOREACH(players)\n  LOG(%PLAYERNAME%)\nNEXT", ALL_VERSIONS, "Iterators"),
        env("EFFECT", "String", "Current potion effect name", "Effect name during FOREACH(effects).", "FOREACH(effects)\n  LOG(\"%EFFECT% (%EFFECTTIME%s)\")\nNEXT", ALL_VERSIONS, "Iterators"),
        env("EFFECTID", "Int", "Current potion effect ID", "Numeric potion ID during FOREACH(effects).", "LOG(%EFFECTID%)", ALL_VERSIONS, "Iterators"),
        env("EFFECTPOWER", "Int", "Current potion effect amplifier", "Effect level during FOREACH(effects).", "LOG(%EFFECTPOWER%)", ALL_VERSIONS, "Iterators"),
        env("EFFECTTIME", "Int", "Current potion effect remaining seconds", "Remaining duration in seconds during FOREACH(effects).", "LOG(%EFFECTTIME%)", ALL_VERSIONS, "Iterators"),
        env("ENCHANTMENT", "String", "Current enchantment string", "Enchantment name and level during FOREACH(enchants).", "FOREACH(enchants)\n  LOG(%ENCHANTMENT%)\nNEXT", ALL_VERSIONS, "Iterators"),
        env("ENCHANTMENTNAME", "String", "Current enchantment name", "Plain enchantment name during FOREACH(enchants).", "LOG(%ENCHANTMENTNAME%)", V1_8_PLUS, "Iterators"),
        env("ENCHANTMENTPOWER", "Int", "Current enchantment level", "Enchantment level during FOREACH(enchants).", "LOG(%ENCHANTMENTPOWER%)", V1_8_PLUS, "Iterators"),
        env("MACRONAME", "String", "Running macro task name", "Task name during FOREACH(running).", "FOREACH(running)\n  LOG(%MACRONAME%)\nNEXT", ALL_VERSIONS, "Iterators"),
        env("MACROID", "Int", "Running macro numeric ID", "Internal task ID during FOREACH(running).", "LOG(%MACROID%)", ALL_VERSIONS, "Iterators"),
        env("MACROTIME", "Int", "Running macro elapsed seconds", "Elapsed runtime in seconds during FOREACH(running).", "LOG(%MACROTIME%)", ALL_VERSIONS, "Iterators")
    ).distinctBy { it.name }

    val iterators: List<MacroIteratorSpec> = listOf(
        MacroIteratorSpec("players", "Online players on server", "Iterates over all online players (sets PLAYERNAME).", "FOREACH(players)\n  LOG(%PLAYERNAME%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("effects", "Active potion effects", "Iterates over active potion effects (sets EFFECT, EFFECTID, EFFECTPOWER, EFFECTTIME).", "FOREACH(effects)\n  LOG(%EFFECT%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("enchants", "Enchantments on held item", "Iterates over enchantments on currently held item (sets ENCHANTMENT, ENCHANTMENTNAME, ENCHANTMENTPOWER).", "FOREACH(enchants)\n  LOG(%ENCHANTMENT%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("controls", "Custom GUI controls", "Iterates over controls on current custom GUI screen.", "FOREACH(controls)\n  LOG(%CONTROLNAME%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("running", "Currently running macro tasks", "Iterates over active background macro tasks (sets MACRONAME, MACROID, MACROTIME).", "FOREACH(running)\n  LOG(%MACRONAME%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("env", "All environment variables", "Iterates over all environment variable names.", "FOREACH(env)\n  LOG(%VARNAME%)\nNEXT", V1_8_PLUS),
        MacroIteratorSpec("properties", "Properties of a GUI control", "Iterates over property names of a control.", "FOREACH(properties)\n  LOG(%PROPNAME%)\nNEXT", V1_8_PLUS),
        MacroIteratorSpec("resourcepacks", "Available resource packs", "Iterates over available resource packs.", "FOREACH(resourcepacks)\n  LOG(%RESOURCEPACK%)\nNEXT", V1_8_PLUS),
        MacroIteratorSpec("friends", "Saved friends list", "Iterates over entries in the MacroMod friends list.", "FOREACH(friends)\n  LOG(%FRIEND%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("homes", "Saved homes list", "Iterates over entries in the MacroMod homes list.", "FOREACH(homes)\n  LOG(%HOME%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("places", "Saved places list", "Iterates over entries in the MacroMod places list.", "FOREACH(places)\n  LOG(%PLACENAME%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("towns", "Saved towns list", "Iterates over entries in the MacroMod towns list.", "FOREACH(towns)\n  LOG(%TOWN%)\nNEXT", ALL_VERSIONS),
        MacroIteratorSpec("warps", "Saved warps list", "Iterates over entries in the MacroMod warps list.", "FOREACH(warps)\n  LOG(%WARP%)\nNEXT", ALL_VERSIONS)
    )

    val controlKeys: List<MacroControlKeySpec> = listOf(
        MacroControlKeySpec("forward", "Move forward (W)", "Walk/move forward binding.", "KEYDOWN(forward)", ALL_VERSIONS),
        MacroControlKeySpec("back", "Move backward (S)", "Walk/move backward binding.", "KEYDOWN(back)", ALL_VERSIONS),
        MacroControlKeySpec("left", "Strafe left (A)", "Move left binding.", "KEYDOWN(left)", ALL_VERSIONS),
        MacroControlKeySpec("right", "Strafe right (D)", "Move right binding.", "KEYDOWN(right)", ALL_VERSIONS),
        MacroControlKeySpec("jump", "Jump (Space)", "Jump / swim up binding.", "KEY(jump)", ALL_VERSIONS),
        MacroControlKeySpec("sneak", "Sneak / crouch (Shift)", "Sneak binding.", "TOGGLEKEY(sneak)", ALL_VERSIONS),
        MacroControlKeySpec("sprint", "Sprint (Ctrl)", "Sprint binding.", "KEYDOWN(sprint)", ALL_VERSIONS),
        MacroControlKeySpec("attack", "Attack / mine (Left click)", "Primary attack / break block binding.", "KEY(attack)", ALL_VERSIONS),
        MacroControlKeySpec("use", "Use item / place block (Right click)", "Secondary use / place binding.", "KEY(use)", ALL_VERSIONS),
        MacroControlKeySpec("pick", "Pick block (Middle click)", "Creative/survival pick block binding.", "KEY(pick)", ALL_VERSIONS),
        MacroControlKeySpec("drop", "Drop item (Q)", "Drop held item binding.", "KEY(drop)", ALL_VERSIONS),
        MacroControlKeySpec("inventory", "Open inventory (E)", "Open player inventory binding.", "KEY(inventory)", ALL_VERSIONS),
        MacroControlKeySpec("chat", "Open chat (T)", "Open chat input binding.", "KEY(chat)", ALL_VERSIONS),
        MacroControlKeySpec("command", "Open command prompt (/)", "Open chat with '/' prefix.", "KEY(command)", ALL_VERSIONS),
        MacroControlKeySpec("playerlist", "Show player list (Tab)", "Hold to show multiplayer tab list.", "KEYDOWN(playerlist)", ALL_VERSIONS),
        MacroControlKeySpec("swapHands", "Swap main/offhand item (F)", "Swap item between main hand and offhand (1.9+ / 1.12.2).", "KEY(swapHands)", V1_12_2_ONLY),
        MacroControlKeySpec("screenshot", "Take screenshot (F2)", "Capture screenshot binding.", "KEY(screenshot)", ALL_VERSIONS),
        MacroControlKeySpec("smoothcamera", "Toggle cinematic camera", "Toggle smooth camera mode.", "KEY(smoothcamera)", ALL_VERSIONS)
    )

    val parameters: List<MacroParameterSpec> = listOf(
        MacroParameterSpec("\$\$?", "\$\$?", "Text prompt parameter", "Prompts the user to enter free text when the macro runs.", "ECHO(\"/msg \$\$? Hello\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$i", "\$\$i", "Item picker parameter", "Opens the item selector and inserts the chosen item ID.", "PICK(\$\$i)", ALL_VERSIONS),
        MacroParameterSpec("\$\$i:d", "\$\$i:d", "Item+damage picker parameter", "Opens the item selector and inserts item ID with damage/metadata.", "CRAFT(\$\$i:d)", ALL_VERSIONS),
        MacroParameterSpec("\$\$u", "\$\$u", "Online player picker", "Prompts to select an online player username.", "ECHO(\"/tp \$\$u\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$h", "\$\$h", "Home picker", "Prompts to select a saved home.", "ECHO(\"/home \$\$h\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$w", "\$\$w", "Warp picker", "Prompts to select a saved warp.", "ECHO(\"/warp \$\$w\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$t", "\$\$t", "Town picker", "Prompts to select a saved town.", "ECHO(\"/t spawn \$\$t\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$f", "\$\$f", "Friend picker", "Prompts to select a saved friend.", "ECHO(\"/msg \$\$f hi\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$p", "\$\$p", "Place picker", "Prompts to select a saved place coordinate.", "LOG(\$\$p)", ALL_VERSIONS),
        MacroParameterSpec("\$\$0", "\$\$0", "Preset text list 0", "Prompts from preset list 0 (\$\$0 through \$\$9).", "ECHO(\$\$0)", ALL_VERSIONS),
        MacroParameterSpec("\$\$[name]", "\$\$[name]", "Named prompt parameter", "Prompts with custom label [name] and remembers per name.", "ECHO(\"/ban \$\$[player] \$\$[reason]\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$[[opt1,opt2]]", "\$\$[[opt1,opt2]]", "Inline choice list parameter", "Prompts user to choose from comma-separated options.", "ECHO(\"/gamemode \$\$[[survival,creative,spectator]]\")", ALL_VERSIONS),
        MacroParameterSpec("\$\$<file.mkb>", "\$\$<file.mkb>", "Include external script", "Inlines another script file at compile/load time.", "\$\$<helper.mkb>", ALL_VERSIONS),
        MacroParameterSpec("\$\$!", "\$\$!", "Stop prompt / place cursor", "Stops prompt expansion or places cursor in chat.", "TYPE(\"/msg \$\$!\")", ALL_VERSIONS)
    )

    private val commandMap: Map<String, MacroCommandSpec> = commands.associateBy { it.name.uppercase() }
    private val envVarMap: Map<String, MacroEnvVarSpec> = envVars.associateBy { it.name.uppercase() }
    private val iteratorMap: Map<String, MacroIteratorSpec> = iterators.associateBy { it.name.lowercase() }
    private val controlKeyMap: Map<String, MacroControlKeySpec> = controlKeys.associateBy { it.name.lowercase() }
    private val parameterMap: Map<String, MacroParameterSpec> = parameters.associateBy { it.token.lowercase() }

    val controlKeywordNames: Set<String> = commands.filter { it.isControlFlow }.map { it.name.uppercase() }.toSet()

    fun findCommand(name: String): MacroCommandSpec? = commandMap[name.uppercase()]
    fun findEnvVar(name: String): MacroEnvVarSpec? = envVarMap[name.uppercase()]
    fun findIterator(name: String): MacroIteratorSpec? = iteratorMap[name.lowercase()]
    fun findControlKey(name: String): MacroControlKeySpec? = controlKeyMap[name.lowercase()]
    fun findParameter(token: String): MacroParameterSpec? {
        val lower = token.lowercase()
        parameterMap[lower]?.let { return it }
        return when {
            lower.startsWith("$$[[") -> parameterMap["$$[[opt1,opt2]]"]
            lower.startsWith("$$[") -> parameterMap["$$[name]"]
            lower.startsWith("$$<") -> parameterMap["$$<file.mkb>"]
            lower.length == 3 && lower[2] in '0'..'9' -> parameterMap["$$0"]
            else -> null
        }
    }

    fun isControlKeyword(name: String): Boolean = name.uppercase() in controlKeywordNames
}
