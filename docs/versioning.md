# Versionamento e distribuição

Proposta de contrato 1.x: SemVer para EnergyFramework, EnergyRegistry, EnergyStorage, SimulatableEnergyStorage, EnergyBehaviors, EnergyCapabilities, EnergyData e EnergySync. Mudanças incompatíveis exigem major; adições compatíveis minor; correções compatíveis patch. Testmod não é API estável. Minecraft/NeoForge suportados são declarados no metadata; compatibilidade com outras versões não é presumida.

O CI produz JAR principal e Testmod separado. Maven staging é opcional, não executado nem validado no CI atual. Para consumir, extraia o artefato Maven em um diretório e configure no projeto consumidor:

```groovy
repositories {
    maven { url = uri('path/to/extracted/maven-repository') }
}
dependencies {
    implementation 'esperanza.energy:energy-framework:1.0.0'
}
```

Declare também energy_framework como dependência obrigatória no metadata NeoForge e instale o JAR principal no cliente e servidor. O caminho é exemplo e deve ser ajustado. A resolução em um projeto consumidor independente ainda precisa ser validada.

Repositório privado; metadata existente All Rights Reserved mantido. Nenhuma licença aberta, publicação externa ou alteração de visibilidade autorizada. CI #124 e cinco testes manuais finais aprovados; versão integrada à main. Tag e Release ainda precisam ser criadas. Multiplayer de dois clientes pendente; sem benchmark formal.
