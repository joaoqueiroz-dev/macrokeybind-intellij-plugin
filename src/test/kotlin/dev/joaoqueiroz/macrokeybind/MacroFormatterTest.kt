package dev.joaoqueiroz.macrokeybind

import com.intellij.application.options.CodeStyle
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.psi.codeStyle.CodeStyleManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage

class MacroFormatterTest : BasePlatformTestCase() {

    fun `test reformat nested blocks and comments`() {
        val unformatted = """
            $${'$'}{
            // comment at level 1
            IF(HEALTH < 10)
            ECHO("/heal")
            ELSEIF(HUNGER < 10)
            ECHO("/feed")
            ELSE
            FOR(#i, 0, 3)
            SLOT(%#i%)
            DO(2)
            KEY(attack)
            WHILE(@active)
            NEXT
            ENDIF
            UNSAFE(10)
            INC(#count, 1)
            ENDUNSAFE
            }${'$'}${'$'}
        """.trimIndent()

        val expected = """
            $${'$'}{
                // comment at level 1
                IF(HEALTH < 10)
                    ECHO("/heal")
                ELSEIF(HUNGER < 10)
                    ECHO("/feed")
                ELSE
                    FOR(#i, 0, 3)
                        SLOT(%#i%)
                        DO(2)
                            KEY(attack)
                        WHILE(@active)
                    NEXT
                ENDIF
                UNSAFE(10)
                    INC(#count, 1)
                ENDUNSAFE
            }${'$'}${'$'}
        """.trimIndent()

        myFixture.configureByText("format_blocks.mkb", unformatted)
        WriteCommandAction.runWriteCommandAction(project) {
            CodeStyleManager.getInstance(project).reformat(myFixture.file)
        }
        myFixture.checkResult(expected)
    }

    fun `test reformat spacing around operators commas parens and unary signs`() {
        val unformatted = """
            $${'$'}{
            #count=1+2
            SLOTCLICK( %#slot% ,0,true )
            IF(HEALTH<10&&!@paused)
            GETIDREL(0,-1,0,&block)
            LOOK(+90,-45)
            LOG("a+b , c")
            ENDIF
            }${'$'}${'$'}
        """.trimIndent()

        val expected = """
            $${'$'}{
                #count = 1 + 2
                SLOTCLICK(%#slot%, 0, true)
                IF(HEALTH < 10 && !@paused)
                    GETIDREL(0, -1, 0, &block)
                    LOOK(+90, -45)
                    LOG("a+b , c")
                ENDIF
            }${'$'}${'$'}
        """.trimIndent()

        myFixture.configureByText("format_spacing.mkb", unformatted)
        WriteCommandAction.runWriteCommandAction(project) {
            CodeStyleManager.getInstance(project).reformat(myFixture.file)
        }
        myFixture.checkResult(expected)
    }

    fun `test smart indent on enter inside script and if blocks`() {
        myFixture.configureByText("enter_script.mkb", "\$\${<caret>\n}\$\$")
        myFixture.type('\n')
        myFixture.checkResult("\$\${\n    <caret>\n}\$\$")

        myFixture.configureByText(
            "enter_if.mkb",
            """
            $${'$'}{
                IF(HEALTH < 10)<caret>
                ENDIF
            }${'$'}${'$'}
            """.trimIndent()
        )
        myFixture.type('\n')
        myFixture.checkResult(
            """
            $${'$'}{
                IF(HEALTH < 10)
                    <caret>
                ENDIF
            }${'$'}${'$'}
            """.trimIndent()
        )
    }

    fun `test custom indent size respected`() {
        val commonSettings = CodeStyle.getSettings(project).getCommonSettings(MacroLanguage)
        val indentOptions = commonSettings.indentOptions!!
        val originalIndent = indentOptions.INDENT_SIZE
        try {
            indentOptions.INDENT_SIZE = 2
            myFixture.configureByText(
                "custom_indent.mkb",
                """
                $${'$'}{
                IF(HEALTH < 10)
                ECHO("/heal")
                ENDIF
                }${'$'}${'$'}
                """.trimIndent()
            )
            WriteCommandAction.runWriteCommandAction(project) {
                CodeStyleManager.getInstance(project).reformat(myFixture.file)
            }
            myFixture.checkResult(
                """
                $${'$'}{
                  IF(HEALTH < 10)
                    ECHO("/heal")
                  ENDIF
                }${'$'}${'$'}
                """.trimIndent()
            )
        } finally {
            indentOptions.INDENT_SIZE = originalIndent
        }
    }

    fun `test reformat semicolon separated single line script`() {
        val singleLine = "\$\${IF(HEALTH<10);ECHO(\"/heal\");WAIT(500ms);ENDIF}\$\$"
        val expected = """
            $${'$'}{
                IF(HEALTH < 10);
                    ECHO("/heal");
                    WAIT(500ms);
                ENDIF
            }${'$'}${'$'}
        """.trimIndent()

        myFixture.configureByText("semicolon_single.mkb", singleLine)
        WriteCommandAction.runWriteCommandAction(project) {
            CodeStyleManager.getInstance(project).reformat(myFixture.file)
        }
        myFixture.checkResult(expected)
    }

    fun `test reformat multiple statements with semicolons else and loops`() {
        val input = "\$\${#a=1;#b=2;IF(HEALTH<10);ECHO(\"/heal\");ELSE;LOG(&cNo);ENDIF;DO(3);KEY(attack);WAIT(200ms);LOOP;}\$\$"
        val expected = """
            $${'$'}{
                #a = 1;
                #b = 2;
                IF(HEALTH < 10);
                    ECHO("/heal");
                ELSE;
                    LOG(&cNo);
                ENDIF;
                DO(3);
                    KEY(attack);
                    WAIT(200ms);
                LOOP;
            }${'$'}${'$'}
        """.trimIndent()

        myFixture.configureByText("semicolon_multi.mkb", input)
        WriteCommandAction.runWriteCommandAction(project) {
            CodeStyleManager.getInstance(project).reformat(myFixture.file)
        }
        myFixture.checkResult(expected)
    }

    fun `test reformat preserves bare commands and unquoted log prose`() {
        val input = """
            $${'$'}{
            ECHO hello
            LOG(&a[AutoFarm]! &fHP: 10/20)
            }${'$'}${'$'}
        """.trimIndent()

        val expected = """
            $${'$'}{
                ECHO hello
                LOG(&a[AutoFarm]! &fHP: 10/20)
            }${'$'}${'$'}
        """.trimIndent()

        myFixture.configureByText("bare_and_prose.mkb", input)
        WriteCommandAction.runWriteCommandAction(project) {
            CodeStyleManager.getInstance(project).reformat(myFixture.file)
        }
        myFixture.checkResult(expected)
    }

    fun `test reformat consecutive commands on same line without semicolon`() {
        val input = """
            $${'$'}{
            do(200);
            look(, 71)          pick(Cana de Açucar);
            loop;
            }${'$'}${'$'}
        """.trimIndent()

        val expected = """
            $${'$'}{
                do(200);
                    look(, 71)
                    pick(Cana de Açucar);
                loop;
            }${'$'}${'$'}
        """.trimIndent()

        myFixture.configureByText("consecutive_cmds.txt", input)
        WriteCommandAction.runWriteCommandAction(project) {
            CodeStyleManager.getInstance(project).reformat(myFixture.file)
        }
        myFixture.checkResult(expected)
    }
}
