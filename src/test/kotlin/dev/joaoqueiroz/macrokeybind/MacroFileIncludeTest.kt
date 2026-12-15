package dev.joaoqueiroz.macrokeybind

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFileInclude

class MacroFileIncludeTest : BasePlatformTestCase() {

    fun `test file include resolves sibling and subdirectory targets`() {
        val helper = myFixture.addFileToProject("macros/helper.txt", "\$\${\nLOG(&aHelper)\n}\$\$")
        val sub = myFixture.addFileToProject("macros/sub/common.mkb", "\$\${\nLOG(&bCommon)\n}\$\$")
        val main = myFixture.addFileToProject("macros/main.mkb", "\$\${\n$$<helper.txt>\n$$<sub/common.mkb>\n}\$\$")

        val includes = PsiTreeUtil.findChildrenOfType(main, MacroFileInclude::class.java).toList()
        assertEquals(2, includes.size)
        assertEquals(helper.virtualFile, includes[0].reference?.resolve()?.containingFile?.virtualFile)
        assertEquals(sub.virtualFile, includes[1].reference?.resolve()?.containingFile?.virtualFile)
    }

    fun `test file include completion suggests matching macro files`() {
        myFixture.addFileToProject("macros/helper.txt", "\$\${\nLOG(&aHelper)\n}\$\$")
        myFixture.addFileToProject("macros/other.mkb", "\$\${\nLOG(&bOther)\n}\$\$")
        val main = myFixture.addFileToProject("macros/complete.mkb", "\$\${\n$$<he<caret>>\n}\$\$")
        myFixture.configureFromExistingVirtualFile(main.virtualFile)

        val items = myFixture.completeBasic()
        if (items == null) {
            assertTrue(myFixture.editor.document.text.contains("$$<helper.txt>"))
        } else {
            val strings = items.map { it.lookupString }
            assertTrue("Expected helper.txt in $strings", "helper.txt" in strings)
        }
    }

    fun `test unresolved include warns and offers create file quick fix`() {
        val main = myFixture.addFileToProject("macros/missing_ref.mkb", "\$\${\n$$<missing_helper.mkb>\n}\$\$")
        myFixture.configureFromExistingVirtualFile(main.virtualFile)

        val warnings = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.WARNING }
        assertTrue(
            "Expected unresolved include warning, got: ${warnings.map { it.description }}",
            warnings.any { it.description == "Unresolved macro include 'missing_helper.mkb'" }
        )

        val fix = myFixture.getAllQuickFixes().firstOrNull { it.text == "Create macro file 'missing_helper.mkb'" }
        assertNotNull("Expected Create macro file quick fix", fix)
        myFixture.launchAction(fix!!)

        val created = main.virtualFile.parent.findChild("missing_helper.mkb")
        assertNotNull("Expected missing_helper.mkb to be created", created)
        val createdPsi = myFixture.psiManager.findFile(created!!)
        assertTrue("Expected created file to be MacroFile", createdPsi is MacroFile)
    }
}
