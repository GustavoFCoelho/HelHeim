# Bateria de teste do Helheim (M1-T1)

Testa os critérios de aceite **A1–A7** da tarefa `M1-T1 · Travessia pela pira`, os defeitos
devolvidos pela revisão da Rodada 1 (**D1**, **D2**, **D3**) e a lacuna de verificação **L1**, num
**servidor dedicado real** (Minecraft 1.21.1 + NeoForge 21.1.268 + Java 21), com o **JAR de
produção do mod** em `mods/`, num mundo de teste com semente fixa.

Autoria: GLM 5.4. Tudo nesta pasta e em `testharness/` é ferramenta de teste. **Não faz parte do
JAR do mod.**

## Como executar

```powershell
# na raiz do repositório: build limpo + validação dos recursos + fases 1 e 2
.\tests\server\run-tests.ps1

# sem rebuild e sem reinstalar o servidor (iteração rápida)
.\tests\server\run-tests.ps1 -SkipBuild -SkipInstall
```

Saída: `exit 0` e `BATERIA APROVADA` quando tudo passa. Os artefatos de cada execução ficam em
`testenv\results\<data-hora>\` (relatórios das fases, logs do servidor, validação dos recursos,
build). A entrega tem uma cópia em `docs/entregas/M1-T1-evidencias/`.

Requisitos: Java 21 (`JAVA_HOME`), Python 3 (validação de recursos e leitura de NBT), acesso a
`maven.neoforged.net` e, na primeira vez, a `piston-meta.mojang.com` (cliente vanilla de
referência). O servidor de teste fica em `testenv\server-m1t1\` (pasta ignorada pelo Git). O
script grava `eula=true` **apenas** nesse servidor de teste local.

## O que a bateria faz

São **82 verificações de servidor** (7 na fase 1, 75 na fase 2), mais a conferência dos recursos.

| Etapa | Processo | Cenários |
|---|---|---|
| Recursos | nenhum | **D2**: cada bloco do mod precisa declarar a camada de renderização (`render_type`), e ela precisa ser compatível com as texturas transparentes que usa. Regra do NeoForge aplicada aos arquivos reais do JAR. Inclui um **controle negativo**: um JAR com o blockstate da Rodada 1 é reprovado. |
| Fase 1 | primeiro, mundo novo (seed `helheim-m1t1`) | **A2**: A em sobrevivência usa a pérola na fogueira das almas 1 e chega ao abrigo em Helheim com o inventário esperado. **A3** (até o desligamento): A coloca um bloco de esmeralda na varanda, fica em Helheim, é salvo e o servidor é encerrado. |
| — | nenhum | Entre as fases o script confere que o processo **saiu de verdade** e lê direto do disco o `playerdata` de A, o dado do abrigo e o chunk de Helheim (pira, bloco marcador). |
| Fase 2 | novo, mundo recarregado do disco | **A3**: A reconecta em Helheim, na mesma posição, com inventário, bloco e vínculo preservados. **A4**: retorno à fogueira 1. **A5**: jogador B entra depois (pela fogueira 2 e, extra, pela mesma fogueira 1) e volta sem tocar em nada de A. **A6**: A repete a travessia por outra fogueira e volta a ela, reutilizando o abrigo. **A7**: arremesso normal da pérola preservado. |
| Fase 2 | mesmo processo | **D1**: clique na pira com a mão principal ocupada (picareta, bloco, pérola, comida; mão secundária vazia ou com escudo) — nada acontece além da dica. Mão principal vazia com escudo ou bloco na secundária — a pira responde. Agachado com bloco — o bloco é colocado apoiado na pira. |
| Fase 2 | mesmo processo | **D3**: dois cliques no mesmo tick (ida e volta) executam uma única travessia e gastam no máximo uma pérola; jogador que clica e sai do jogo no mesmo tick não perde pérola. |
| Fase 2 | mesmo processo | **L1**: A entra e fica em Helheim; B entra pela outra fogueira com A ainda lá; B volta para a fogueira 2 e depois A volta para a fogueira 1, sem dano, perda ou corrupção. |
| Fase 2 | mesmo processo | **Guardas e riscos**: fogueira apagada e uso agachado não abrem a travessia; origem obstruída e origem totalmente enterrada; jogador em Helheim sem vínculo consegue voltar. |

## Como os jogadores de teste funcionam

O mod de teste `helheim_harness` (`testharness/`, subprojeto Gradle) roda **dentro do
servidor** e:

- liga cada jogador pelo `PlayerList.placeNewPlayer` real e o desliga pelo
  `PlayerList.remove` real — é o mesmo caminho de login/saída, que grava e recarrega o
  `playerdata/<uuid>.dat` do disco;
- age pelos métodos de jogo reais do servidor, seguindo a **ordem de tentativas do cliente**
  (`Minecraft.startUseItem` do 1.21.1): mão principal no bloco, depois o item dela, depois a mão
  secundária. Enviar um único pacote de uma única mão deixaria passar defeitos de interação — foi
  assim que a Rodada 1 perdeu o D1;
- não tem cliente de rede nem gráfico: a conexão de teste é anexada a um canal Netty embutido e
  descarta o que seria enviado ao cliente, exceto as mensagens de interface, que ficam
  registradas para o roteiro conferir o que o jogador teria visto;
- confirma cada teleporte do servidor como um cliente faria, e registra todo evento de dano e
  toda mudança de dimensão dos jogadores de teste;
- julga a segurança de uma chegada com critérios próprios (`Checks.java`), sem usar o
  `SafeSpot` do mod, para que um erro do mod não se esconda atrás do próprio código.

O cenário só roda quando existe `hxt/phase.txt` na pasta do servidor. Sem esse arquivo o
servidor sobe em modo normal e pode receber clientes comuns (porta 25599).

## Ferramentas

| Arquivo | Uso |
|---|---|
| `server/run-tests.ps1` | orquestrador: build, validação dos recursos, servidor, mundo novo, fases 1 e 2, resumo |
| `server/TestServer.ps1` | sobe, consulta e encerra o processo do servidor |
| `server/nbt_dump.py` | lê um NBT do Minecraft direto do disco (playerdata ou dado salvo) |
| `server/region_dump.py` | decodifica um chunk de um `.mca`: blocos em posições dadas, cortes em texto, contagem |
| `assets/validate_assets.py` | confere a camada de renderização dos blocos nos recursos do JAR (D2) |

## Limitações

- **Não há cliente gráfico interativo.** Renderização (modelo da Pira de Retorno, céu, névoa,
  partículas), mensagens na tela e a sensação de uso precisam de conferência jogada.
- **D2 é conferido nos recursos, não na tela.** A camada de renderização é decidida no cliente a
  partir dos JSON; o validador aplica essa regra aos arquivos reais do JAR. Tentamos também
  executar o código real do cliente fora do jogo, mas os registros do jogo só inicializam junto
  com o carregador de mods, então não há como assar modelos sem iniciar o cliente.
- A física dos jogadores de teste não simula entrada de cliente (eles não caem nem andam sozinhos).
- A semente do mundo de teste é fixa. Outras sementes mudam o terreno ao redor do abrigo.
