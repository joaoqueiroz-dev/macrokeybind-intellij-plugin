# MacroKeybind Mod Support (IntelliJ IDEA)

Plugin para **IntelliJ IDEA** e demais IDEs JetBrains (**2024.3+**) com suporte completo à linguagem de scripts do **Macro / Keybind Mod** (Mumfrey) para Minecraft **1.5.2**, **1.8** e **1.12.2**, compatível com arquivos **`.txt`** (usados diretamente pelo mod no Minecraft) e **`.mkb`**.

## Recursos incluídos

- **Suporte nativo a `.txt` e `.mkb`:**
  - **Detecção automática de `.txt`:** arquivos `.txt` que contenham `$${` ou estejam dentro de uma pasta `macros/` (ex.: `.minecraft/liteconfig/common/macros/`) são reconhecidos automaticamente como scripts MacroKeybind, sem afetar arquivos `.txt` comuns do projeto (inclusive ao abrir, criar ou colar `$${` em um `.txt` aberto).
  - **Alternância manual:** clique com o botão direito em qualquer `.txt` (no editor ou na árvore de arquivos) e escolha **Treat as MacroKeybind Script** / **Reset to Plain Text (.txt)**.
  - **Menu New → MacroKeybind Script:** cria novos scripts `.txt` (ou `.mkb`) prontos a partir de templates (*Macro script*, *Toggle loop macro*, *Chat event macro*).
- **Syntax Highlighting & Cores do Minecraft:**
  - Destaque configurável em *Settings → Editor → Color Scheme → MacroKeybind*.
  - Colorização inline de códigos de cor e formatação do Minecraft (`&0`–`&f`, `§0`–`§f`, `&l`, `&o`, `&n`, `&m`, `&k`, `&r`) dentro de strings e argumentos sem aspas em comandos como `LOG(...)` e `ECHO(...)`.
  - Preview estilo chat do Minecraft ao passar o cursor (`Ctrl+Q`) sobre textos coloridos.
- **Autocomplete contextual:**
  - Comandos e estruturas de controle com assinatura, versão mínima e inserção automática de `()`.
  - Variáveis de ambiente e variáveis declaradas no arquivo (inclusive dentro de `%...%` e strings como `"%HEA..."`).
  - Códigos de cor ao digitar `&` ou `§` (com quadradinho colorido), iteradores em `FOREACH(...)`, controles em `KEY`/`KEYDOWN(...)` e parâmetros `$$`.
- **Auto-formatação e Code Style (`Ctrl+Alt+L`):**
  - Indentação automática de blocos (`$${ }$$`, `IF`/`ENDIF`, `DO`/`LOOP`/`WHILE`/`UNTIL`, `FOR`/`NEXT`, `UNSAFE`/`ENDUNSAFE`), quebra automática de linhas após `;` e entre comandos consecutivos, e configuração em *Settings → Editor → Code Style → MacroKeybind*.
- **Documentação rápida (`Ctrl+Q`) e validação de versão:**
  - Em *Settings → Languages & Frameworks → MacroKeybind*, configure a versão alvo (**All**, **1.5.2**, **1.8** ou **1.12.2**), visualização de cores do Minecraft e detecção automática de `.txt`.

## Como executar, testar e verificar

> Requer JDK 21 configurado.

```powershell
# Rodar testes e checar configuração do plugin
.\gradlew.bat verifyPluginProjectConfiguration test

# Executar o IntelliJ Plugin Verifier oficial (compatibilidade 2024.3+)
.\gradlew.bat verifyPlugin

# Abrir uma instância sandbox do IntelliJ com o plugin carregado
.\gradlew.bat runIde

# Gerar o pacote instalável (.zip) em build/distributions/
.\gradlew.bat buildPlugin
```

## Publicação (JetBrains Marketplace & GitHub Releases)

* O workflow [ci.yml](.github/workflows/ci.yml) valida testes e build a cada `push` ou `pull_request` na branch `main`.
* O workflow [release.yml](.github/workflows/release.yml) é disparado ao enviar uma tag `v*` (ex.: `v1.0.0`), gerando o GitHub Release com o `.zip` anexado e publicando no JetBrains Marketplace caso os secrets `PUBLISH_TOKEN` (e opcionalmente `CERTIFICATE_CHAIN`, `PRIVATE_KEY`, `PRIVATE_KEY_PASSWORD` para assinatura) estejam configurados no repositório.

## Licença

Distribuído sob a licença [MIT](LICENSE).
