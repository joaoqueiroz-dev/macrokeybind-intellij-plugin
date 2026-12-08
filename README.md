# MacroKeybind Mod Support (IntelliJ IDEA)

Plugin para **IntelliJ IDEA** (e demais IDEs JetBrains) com suporte completo à linguagem de scripts do **Macro / Keybind Mod** (Mumfrey) para Minecraft **1.5.2**, **1.8** e **1.12.2**, usando a extensão `.mkb`.

## Recursos incluídos

- **Suporte à extensão `.mkb`** com ícone dedicado e configurações em *Settings → Editor → Color Scheme → MacroKeybind*.
- **Syntax Highlighting** para delimitadores `$${ }$$`, palavras de controle (`IF`/`ENDIF`, `DO`/`LOOP`, `FOR`/`NEXT`, `FOREACH`, `UNSAFE`), comandos nativos, variáveis globais (`@`, `@#`, `@&`), locais (`#`, `&`), variáveis de ambiente (`HEALTH`, `XPOS`, `CHATCLEAN`, etc.), expansões `%VAR%`, parâmetros (`$$?`, `$$i`, `$$u`, `$$[nome]`), includes `$$<arquivo.mkb>`, durações (`500ms`, `2t`, `1s`) e comentários (`//`, `/* ... */`).
- **Autocomplete contextual**:
  - Comandos e estruturas de controle com assinatura, versão mínima e inserção automática de `()`.
  - Variáveis de ambiente e variáveis declaradas no arquivo (inclusive dentro de `%...%` e strings como `"%HEA..."`).
  - Iteradores dentro de `FOREACH(...)` (`players`, `effects`, `enchants`, `controls`, `running`, etc.).
  - Controles dentro de `KEY(...)` / `KEYDOWN(...)` / `KEYUP(...)` (`forward`, `attack`, `use`, `swapHands`, etc.).
  - Parâmetros interativos ao digitar `$$`.
- **Documentação rápida (`Ctrl+Q` / hover)** com assinatura, categoria, versões suportadas e exemplo de uso.
- **Validação de blocos e compatibilidade de versão**:
  - Detecta blocos abertos sem fechamento (`IF` sem `ENDIF`, `DO` sem `LOOP`/`WHILE`/`UNTIL`, `FOR` sem `NEXT`, `UNSAFE` sem `ENDUNSAFE`) e fechamentos órfãos.
  - Em *Settings → Languages & Frameworks → MacroKeybind*, escolha a versão alvo (**All**, **1.5.2**, **1.8** ou **1.12.2**) para receber avisos caso use comandos/variáveis indisponíveis naquela versão (ex.: `OFFHANDITEM` ou `TOAST` em 1.5.2/1.8, ou `TEXTUREPACK` em 1.8/1.12.2).
- **Ergonomia de editor**: comentário rápido (`Ctrl+/`), pareamento de `$${ }$$`, `()`, `[]` e *code folding*.

## Como executar e testar

> Requer JDK 21 configurado.

```powershell
# Rodar todos os testes automatizados
.\gradlew.bat test

# Abrir uma instância sandbox do IntelliJ com o plugin carregado
.\gradlew.bat runIde

# Gerar o pacote instalável (.zip) em build/distributions/
.\gradlew.bat buildPlugin
```

## Como instalar no IntelliJ IDEA

1. Gere o `.zip` com `.\gradlew.bat buildPlugin` (saída em `build/distributions/macrokeybind-intellij-0.1.0-SNAPSHOT.zip`).
2. No IntelliJ IDEA, abra **Settings → Plugins → ⚙️ → Install Plugin from Disk...** e selecione o `.zip` gerado.
