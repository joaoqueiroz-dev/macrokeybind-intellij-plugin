package dev.joaoqueiroz.macrokeybind

import com.intellij.ide.structureView.TreeBasedStructureViewBuilder
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroStructureViewFactory

class MacroStructureViewTest : BasePlatformTestCase() {

    fun `test structure view lists includes variables and control flow blocks`() {
        myFixture.configureByText(
            "structure.mkb",
            """
            $${'$'}{
                $$<common.mkb>
                &prefix = "&a[Macro]"
                SET(@active, true)
                IF(@active)
                    DO(5)
                        WAIT(100ms)
                    LOOP
                ENDIF
            }${'$'}${'$'}
            """.trimIndent()
        )

        val builder = MacroStructureViewFactory().getStructureViewBuilder(myFixture.file) as TreeBasedStructureViewBuilder
        val model = builder.createStructureViewModel(myFixture.editor)
        try {
            val rootChildren = model.root.children
            val labels = rootChildren.mapNotNull { it.presentation.presentableText }
            assertEquals(
                listOf(
                    "$$<common.mkb>",
                    "&prefix = \"&a[Macro]\"",
                    "SET(@active, true)",
                    "IF(@active)"
                ),
                labels
            )

            val ifNode = rootChildren.last()
            val ifChildrenLabels = ifNode.children.mapNotNull { it.presentation.presentableText }
            assertEquals(listOf("DO(5)"), ifChildrenLabels)
        } finally {
            Disposer.dispose(model)
        }
    }
}
