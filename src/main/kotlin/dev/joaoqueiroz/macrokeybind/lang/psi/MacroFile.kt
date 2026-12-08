package dev.joaoqueiroz.macrokeybind.lang.psi

import com.intellij.extapi.psi.PsiFileBase
import com.intellij.openapi.fileTypes.FileType
import com.intellij.psi.FileViewProvider
import dev.joaoqueiroz.macrokeybind.lang.MacroFileType
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage

class MacroFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, MacroLanguage) {
    override fun getFileType(): FileType = MacroFileType.INSTANCE
    override fun toString(): String = "MacroKeybind File"
}
