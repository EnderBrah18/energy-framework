# Guia de integração — Energy Framework 1.0.0

Plataforma: Minecraft 1.21.1, NeoForge 21.1.268, Java 21. Dependência de compilação e runtime: JAR principal, nunca o Testmod. Para desenvolvimento local de outro mod, declare o JAR principal como dependência Gradle e declare energy_framework como dependência obrigatória no neoforge.mods.toml. Coordenadas Maven: `esperanza.energy:energy-framework:1.0.0`. Maven staging é opcional e não validado no CI atual; utilize o JAR principal aprovado como dependência local. Não há publicação em servidor Maven público.

## Contratos
- Registre tipos namespaced uma vez no mod proprietário; consulte pelo registro global. Não registre tipos de outros mods.
- Storage aceita um tipo, saldo inteiro não negativo e capacidade fixa. Limites são por operação, não por tick. Todas as operações ocorrem na thread de jogo.
- EnergyStorage é o contrato mínimo; SimulatableEnergyStorage é opcional. Transferência e conversão atômicas do núcleo só aceitam Storage nativo.
- EnergyBehaviors oferece regeneração explícita, multiplicadores racionais e conversão em lotes. Callbacks executam após commit; exceções não desfazem a alteração.
- Snapshot guarda tipo e saldo; capacidade e limites são configuração do consumidor. Valide dados antes de restaurar. Não use restore para contornar limites de gameplay.
- EnergyCapabilities define BLOCK, ENTITY e ITEM; consumidores registram seus próprios provedores e políticas de acesso. EnergyData oferece snapshots persistentes, não reservatórios automáticos.
- EnergySync oferece encode/apply e publicação vanilla de block entity. O consumidor controla autoridade, frequência, persistência e visibilidade. Não envie dados privados em pacotes de chunk. Não aceite saldos enviados pelo cliente.
- Ao alterar um bloco no servidor, marque setChanged para persistência e publique alterações conforme necessário. Não mantenha referências de capability após invalidação.

## Limites de certificação
0.8.0: CI #98 e 13 testes singleplayer aprovados; dois clientes reais ainda não testados. Sincronização dedicada de entidades, itens e GUIs privadas, Forge Energy, transações externas e modificadores persistentes não implementados. Não há benchmark de desempenho certificado. A partir de 1.0, alterações incompatíveis nos contratos públicos exigem versão major.

## Validação
CI executa build, JUnit e GameTests; artefatos somente após sucesso. Testmod é exclusivamente experimental. Antes de atualizar mundos, faça backup. Validação 0.9.0: CI #112 e 21 testes manuais aprovados. A publicação externa depende de autorização do proprietário.
