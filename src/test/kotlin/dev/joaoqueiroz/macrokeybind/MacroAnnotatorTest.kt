package dev.joaoqueiroz.macrokeybind

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings

class MacroAnnotatorTest : BasePlatformTestCase() {

    fun `test valid script has no errors or warnings`() {
        MacroSettings.getInstance(project).targetVersion = TargetVersion.ALL
        myFixture.configureByText(
            "valid.mkb",
            """
            $${'$'}{
                IF(HEALTH < 10)
                    ECHO("/heal")
                ENDIF
                DO(3)
                    KEY(attack)
                    WAIT(500ms)
                LOOP
                FOR(#i, 1, 5)
                    LOG(%#i%)
                NEXT
            }${'$'}${'$'}
            """.trimIndent()
        )
        val highlights = myFixture.doHighlighting()
            .filter { it.severity == HighlightSeverity.ERROR || it.severity == HighlightSeverity.WARNING }
        assertTrue("Expected no errors/warnings, found: $highlights", highlights.isEmpty())
    }

    fun `test unclosed blocks produce errors`() {
        MacroSettings.getInstance(project).targetVersion = TargetVersion.ALL
        myFixture.configureByText(
            "unclosed.mkb",
            """
            $${'$'}{
                IF(HEALTH < 10)
                    ECHO("/heal")
            }${'$'}${'$'}
            """.trimIndent()
        )
        val errors = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.ERROR }
        assertTrue("Expected unclosed IF error, found: $errors", errors.any { it.description.contains("ENDIF") })
    }

    fun `test version compatibility warnings for 1_5_2 vs 1_12_2`() {
        val settings = MacroSettings.getInstance(project)
        val script = """
            $${'$'}{
                TEXTUREPACK("Faithful")
                TOAST("advancement", "diamond_sword", "Hi")
                LOG(%OFFHANDITEM%)
            }${'$'}${'$'}
        """.trimIndent()

        settings.targetVersion = TargetVersion.V1_5_2
        myFixture.configureByText("v152.mkb", script)
        val warnings152 = myFixture.doHighlighting()
            .filter { it.severity == HighlightSeverity.WARNING }
            .mapNotNull { it.description }
        assertTrue("Expected TOAST warning in 1.5.2: $warnings152", warnings152.any { "TOAST" in it })
        assertTrue("Expected OFFHANDITEM warning in 1.5.2: $warnings152", warnings152.any { "OFFHANDITEM" in it })
        assertFalse("Did not expect TEXTUREPACK warning in 1.5.2: $warnings152", warnings152.any { "TEXTUREPACK" in it })

        settings.targetVersion = TargetVersion.V1_12_2
        myFixture.configureByText("v1122.mkb", script)
        val warnings1122 = myFixture.doHighlighting()
            .filter { it.severity == HighlightSeverity.WARNING }
            .mapNotNull { it.description }
        assertTrue("Expected TEXTUREPACK warning in 1.12.2: $warnings1122", warnings1122.any { "TEXTUREPACK" in it })
        assertFalse("Did not expect TOAST warning in 1.12.2: $warnings1122", warnings1122.any { "TOAST" in it })
        assertFalse("Did not expect OFFHANDITEM warning in 1.12.2: $warnings1122", warnings1122.any { "OFFHANDITEM" in it })
    }
}
