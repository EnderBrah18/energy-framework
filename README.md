# Energy Framework

Primeira API para os mods de Esperanza. O núcleo oferece registro de tipos de energia, armazenamento com capacidade definida, consumo e transferência entre reservatórios.

## Núcleo inicial

O [código Java](src/main/java/esperanza/energy/EnergyFramework.java) funciona em memória. Cada tipo tem um identificador no formato `namespace:nome`. Um reservatório aceita um único tipo, mede quantidades em unidades inteiras e começa vazio. Inserção e consumo devolvem a quantidade efetivamente processada. Uma transferência respeita o saldo da origem e o espaço no destino, devolvendo a quantidade movida. Tipos diferentes exigirão uma regra explícita de conversão.

O núcleo foi projetado para ser chamado pela thread de jogo. A primeira integração poderá usar um gerador e um consumidor para verificar o fluxo completo dentro do Minecraft.

## Ambiente reproduzível

- Minecraft Java Edition **1.21.1**, NeoForge **21.1.268**, JDK **21 de 64 bits**, Gradle Wrapper **9.2.1** e ModDevGradle **2.0.149**.
- No Codex, obtenha um JDK 21 portátil de um distribuidor oficial e extraia em uma pasta temporária. Aponte `JAVA_HOME` para essa pasta e `GRADLE_USER_HOME` para um cache fora do projeto. O Wrapper baixa a distribuição do Gradle e resolve as dependências. A Java Toolchain controla a versão usada para compilar e testar.
- Da raiz deste projeto, execute `gradlew.bat --no-daemon build` no Windows ou `bash gradlew --no-daemon build` no Linux. O build executa testes JUnit e grava o mod em `build/libs/`.
- O [workflow](.github/workflows/build.yml) provisiona JDK 21 no GitHub, roda o build e publica o JAR após a aprovação dos testes. A pasta do Energy Framework precisa ser a raiz do repositório GitHub. Em **Actions → Energy Framework CI → execução aprovada → Artifacts**, baixe o ZIP, extraia o JAR e coloque-o na pasta `mods` de uma instância 1.21.1 com NeoForge compatível.

## API pública (0.2.0)

Use `EnergyFramework.globalRegistry()` para integrações entre mods. Registre cada identificador uma única vez no mod proprietário; consumidores consultam com `find`. Registros isolados continuam disponíveis para testes. Tipos com o mesmo identificador são equivalentes, mesmo em registros distintos. `EnergyStorage` permite implementações personalizadas de armazenamento de um único tipo. Todas as operações devem ocorrer na thread de jogo.

```java
var registry = EnergyFramework.globalRegistry();
var type = registry.register("example:power");
EnergyStorage battery = new EnergyFramework.Storage(type, 1000);
battery.insert(100);
```

## Operações avançadas (0.3.0)

`Storage(type, capacity, maxInsert, maxConsume)` define limites por chamada, não por tick. O construtor anterior continua sem limites adicionais. `SimulatableEnergyStorage` é uma extensão opcional da interface anterior, com `simulateInsert` e `simulateConsume` sem mutação. `Storage.simulateTransferTo` prevê transferências entre reservatórios nativos; a execução respeita ambos os limites e conserva energia. Transferências genéricas entre implementações externas exigirão um contrato transacional futuro.

```java
var source = new EnergyFramework.Storage(type, 1000, 100, 50);
var target = new EnergyFramework.Storage(type, 500, 20, 100);
source.insert(100);
long preview = source.simulateTransferTo(target, 80); // 20
long moved = source.transferTo(target, 80); // 20
```

## Estado atual

Consulte as etapas abaixo e o [guia de integração](docs/integration.md) para contratos e limitações atuais.

## Testmod (0.4.0)

O subprojeto `testmod` produz um JAR separado. Instale ambos os JARs apenas na instância de testes. Com permissões de operador, use `/energytest reset`, `/energytest generate 100`, `/energytest preview 100`, `/energytest charge 100`, `/energytest deliver 100`, `/energytest consume 100` e `/energytest status`. O cenário é compartilhado no servidor e reiniciado ao encerrar; não há persistência nem ticks automáticos. O JAR principal não contém o testmod.

## Persistência e blocos (0.5.0)

A API fornece `snapshot()` e `restore(snapshot)` com validação de tipo e capacidade. O Testmod salva os saldos dos blocos em NBT versionado. Use /give @s energy_framework_testmod:generator, /give @s energy_framework_testmod:battery e /give @s energy_framework_testmod:consumer. Coloque-os adjacentes nessa ordem. A cada 20 ticks o gerador produz até 100 E, cada emissor transfere até 100 E e o consumidor utiliza até 20 E. Clique com a mão vazia para inspecionar. Quebrar o bloco descarta a energia; o item não carrega NBT energético. Para verificar persistência, isole uma bateria carregada, salve e reabra o mundo. Comandos virtuais anteriores continuam temporários.

## Integração NeoForge (0.6.0)

EnergyCapabilities define contratos BLOCK (com face), ENTITY e ITEM. O Testmod registra o provedor de bloco; geradores só exportam, consumidores só importam, baterias fazem ambos. As faces têm a mesma política por enquanto. EnergyData registra um attachment e um componente persistente de Snapshot, que mods consumidores devem atualizar explicitamente; não são reservatórios mutáveis nem provedores automáticos. Não há integração automática com Forge Energy. GameTests de transferência, round trip NBT e capability são executados com :testmod:runGameTestServer no CI. O teste NBT não substitui um teste de fechamento real do mundo.

## Comportamentos energéticos (0.7.0)

EnergyBehaviors oferece regeneração explícita por chamada, multiplicadores racionais (eficiência ou bônus), conversão em lotes inteiros entre tipos distintos e preview sem mutação. Conversões respeitam os limites de ambos os reservatórios nativos. Eventos são callbacks por operação, após a alteração, apenas quando há movimento; exceções do listener não revertem a operação. O consumidor define frequência, regras e persistência. Não há tick global, conversão automática, modificadores persistentes ou integração transacional com implementações externas. A validação manual 0.6 confirmou persistência na própria versão e abertura do mundo anterior; migração dos saldos antigos não foi verificada.

## Sincronização (0.8.0)

EnergySync fornece payload NBT validado, pacote vanilla de block entity e publicação para clientes que acompanham o chunk. O Testmod envia o saldo inicial no carregamento e publica alterações a cada 5 ticks, sem enviar saldos inalterados. Capabilities de bloco rejeitam mutações no cliente. Clique com mão vazia: actionbar Client mostra réplica local e chat Server mostra saldo autoritativo. Compare em bateria isolada após 5 ticks. Não há pacotes de escrita do cliente. Entidades, itens, GUIs e sincronização privada por jogador ficam a cargo de integrações futuras. O quarto GameTest valida payload e pacote, não uma conexão real de dois clientes.

Validação 0.8.0: CI #98 aprovado (quatro GameTests); 13 testes manuais singleplayer aprovados. Multiplayer real com dois clientes permanece pendente, não certificado.

## Estabilização (0.9.0)

Multiplicadores usam aritmética long quando segura e BigInteger quando necessário; resultados permanecem idênticos. EnergySync rejeita payload nulo. Testmod reutiliza wrapper de capability e impede mutações após remoção; valida tipo do campo de versão NBT. Quatro novos JUnit (incluindo 12 mil casos determinísticos) e um GameTest de capability obsoleta. Consulte o [guia de integração](docs/integration.md). Não há benchmark nem certificação multiplayer de dois clientes.

## Preparação 1.0.0

0.9.0: CI #112 e 21 testes manuais aprovados. Multiplayer com dois clientes permanece pendente. Consulte [versionamento e distribuição](docs/versioning.md), [integração](docs/integration.md) e [changelog](CHANGELOG.md). O CI gera JAR principal e Testmod separado. Maven staging é opcional e não validado. A licença declarada permanece All Rights Reserved; publicação externa não autorizada. 1.0.0 integrada após CI #124 e cinco testes manuais finais aprovados. Multiplayer com dois clientes permanece pendente.
