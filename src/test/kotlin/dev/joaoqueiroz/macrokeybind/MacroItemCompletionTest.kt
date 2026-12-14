package dev.joaoqueiroz.macrokeybind

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings

class MacroItemCompletionTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            MacroSettings.getInstance(project).targetVersion = TargetVersion.ALL
        } finally {
            super.tearDown()
        }
    }

    fun `test quoted item completion in PICK`() {
        myFixture.configureByText("test.mkb", "\$\${\nPICK(\"diamond_<caret>\")\n}\$\$")
        val items = myFixture.completeBasic()
        assertNotNull("Expected item completion popup", items)
        val strings = items!!.map { it.lookupString }
        assertTrue("Expected diamond_sword in $strings", "diamond_sword" in strings)
        assertTrue("Expected diamond_pickaxe in $strings", "diamond_pickaxe" in strings)
    }

    fun `test second argument in PICK also completes items`() {
        myFixture.configureByText("test.mkb", "\$\${\nPICK(\"diamond_sword\", \"iron_<caret>\")\n}\$\$")
        val items = myFixture.completeBasic()
        val strings = items!!.map { it.lookupString }
        assertTrue("Expected iron_sword in $strings", "iron_sword" in strings)
    }

    fun `test GETSLOT completes items only in first argument`() {
        myFixture.configureByText("test.mkb", "\$\${\nGETSLOT(\"cooked_<caret>\", #slot)\n}\$\$")
        val firstArgItems = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected cooked_beef in $firstArgItems", "cooked_beef" in firstArgItems)

        myFixture.configureByText("test.mkb", "\$\${\n#slot = 0\n#slot_alt = 1\nGETSLOT(\"cooked_beef\", #s<caret>)\n}\$\$")
        val secondArgItems = myFixture.completeBasic()?.map { it.lookupString }.orEmpty()
        assertFalse("Did not expect cooked_beef item completion on 2nd arg of GETSLOT", "cooked_beef" in secondArgItems)
        assertTrue("Expected #slot variable completion on 2nd arg, got $secondArgItems", "#slot" in secondArgItems)
    }

    fun `test 1_5_2 target version suggests numeric IDs and filters newer items`() {
        MacroSettings.getInstance(project).targetVersion = TargetVersion.V1_5_2
        myFixture.configureByText("test.mkb", "\$\${\nPICK(<caret>)\n}\$\$")
        val strings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected numeric ID 276 (diamond_sword) in $strings", "276" in strings)
        assertFalse("Did not expect 1.12.2 totem numeric ID 449 in 1.5.2 mode", "449" in strings)
    }

    fun `test 1_12_2 target version includes totem_of_undying`() {
        MacroSettings.getInstance(project).targetVersion = TargetVersion.V1_12_2
        myFixture.configureByText("test.mkb", "\$\${\nPICK(\"totem<caret>\")\n}\$\$")
        myFixture.completeBasic()
        assertTrue(
            "Expected totem_of_undying completed, got:\n${myFixture.editor.document.text}",
            myFixture.editor.document.text.contains("totem_of_undying")
        )
    }
}
