package dev.joaoqueiroz.macrokeybind.lang.format

import com.intellij.formatting.FormattingContext
import com.intellij.formatting.FormattingModel
import com.intellij.formatting.FormattingModelBuilder
import com.intellij.formatting.FormattingModelProvider

class MacroFormattingModelBuilder : FormattingModelBuilder {

    override fun createModel(formattingContext: FormattingContext): FormattingModel {
        val rootBlock = MacroFormattingBlock(
            node = formattingContext.node,
            wrap = null,
            alignment = null,
            settings = formattingContext.codeStyleSettings
        )
        return FormattingModelProvider.createFormattingModelForPsiFile(
            formattingContext.containingFile,
            rootBlock,
            formattingContext.codeStyleSettings
        )
    }
}
