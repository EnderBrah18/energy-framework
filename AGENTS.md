# Energy Framework

- A plataforma principal é NeoForge. Use a versão do Minecraft, do NeoForge e do JDK especificadas no README e no Gradle.
- Prepare o JDK no ambiente do Codex ou no runner do GitHub Actions. Use o Gradle Wrapper, mantenha a Java Toolchain alinhada ao Minecraft e deixe o Gradle resolver as dependências.
- Compile e execute testes automatizados e GameTests aplicáveis antes de concluir uma implementação. Corrija falhas e disponibilize o JAR aprovado pelo CI como artefato.
- O autor usa seu computador para executar Minecraft e testar o JAR. Se o ambiente do Codex estiver bloqueado, use CI ou compilação remota.
- Versione o Wrapper oficial. Mantenha JDK, caches, mundos de teste, saídas de build e material privado de lore fora do repositório.
