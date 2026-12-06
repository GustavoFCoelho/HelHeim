# Entrega M1-T1 · Travessia pela pira — Rodada 2

- **Executor:** GLM 5.4 (solução técnica, código, build, testes e correções)
- **Especificação e revisão:** Gemini 4 Neon — ficha `docs/tarefas/M1-T1-travessia-pela-pira.md`
- **Data:** 4 de dezembro de 2026
- **Evidências brutas:** `docs/entregas/M1-T1-evidencias/`
- **Substitui:** a entrega `0.1.0` (Rodada 1), devolvida para correção com os defeitos D1, D2, D3 e
  a lacuna de verificação L1

## 1. Artefato gerado

| Item | Valor |
|---|---|
| JAR | `D:\Git\Helheim\build\libs\helheim-1.21.1-0.1.1.jar` |
| Versão do mod | `0.1.1` (nome do arquivo: `helheim-<Minecraft>-<mod>`) |
| `mod_id` / nome | `helheim` / "Helheim — A Estrada dos Mortos" |
| Tamanho / sha256 | 45.980 bytes / `b2b3325530ab52058cf93f154f463797fa3652af4ee5c664e86951b477d4ad6b` |
| Alvo | Minecraft 1.21.1, NeoForge 21.1.268, Java 21 (Temurin 21.0.11) |
| Build | `gradlew clean :testharness:clean build :testharness:build` — `BUILD SUCCESSFUL`, sem avisos |
| Fontes | `helheim-1.21.1-0.1.1-sources.jar` na mesma pasta |

O JAR é **reproduzível**: builds limpos em momentos diferentes produziram o mesmo sha256. O JAR
testado em `mods/` do servidor de teste é exatamente esse (hash conferido no fim da bateria).

## 2. Como jogar em Sobrevivência

**Instalação:** coloque o JAR em `mods/` de uma instância cliente/servidor NeoForge 21.1.x com
Minecraft 1.21.1. A dimensão Helheim existe em mundos criados com o mod instalado.

**Para entrar em Helheim:**

1. No Overworld, acenda uma **fogueira das almas**.
2. Segure uma **pérola do End** na mão que for usar.
3. Aponte para a fogueira e use o botão direito (sem agachar, a até 4,5 blocos).

A pérola é consumida quando a travessia acontece (em Criativo não é gasta) e você surge dentro do
abrigo, de frente para a Pira de Retorno. Se você sair do jogo no mesmo instante do clique, nada é
perdido.

**Para voltar:**

1. No abrigo, deixe a **mão principal vazia**. Um item na mão secundária (um escudo, por exemplo)
   não atrapalha.
2. Use o botão direito na **Pira de Retorno** (a fogueira azul ao fundo do salão).

Nenhum item é consumido: o retorno funciona desde a primeira visita, mesmo com a última pérola já
gasta. Você volta a um ponto seguro a até 8 blocos da fogueira de onde partiu, virado para ela, e
nunca dentro de outro jogador.

**Com a mão principal ocupada**, a pira não faz nada além de avisar: "A Pira de Retorno só responde
com a mão principal vazia. Agachado, você pode construir apoiado nela." O clique é consumido — não
tenta a outra mão, não coloca bloco, não usa o item. **Agachado**, a pira é ignorada e o uso padrão
do item acontece.

**Diagnóstico:** `/helheim info [jogador]` (operador, nível 2) mostra dimensão, posição e modo do
jogador, o vínculo de retorno gravado para ele e a situação do abrigo.

## 3. O que foi corrigido nesta rodada

### D1 — Pira de Retorno com a mão principal ocupada

- **Causa:** com a mão principal ocupada e a secundária vazia, o bloco devolvia "passe" para que o
  cliente tentasse a mão secundária. O cliente então seguia a ordem dele (bloco → item → outra
  mão) e a pira disparava, ou o bloco era colocado, ou a pérola era arremessada.
- **Correção:** só a mão principal decide, já na primeira tentativa. Com ela ocupada, o clique é
  consumido e a dica é exibida; com ela vazia, a pira responde. A secundária não entra em conta.
  Agachado, o bloco segue fora do caminho para que o item seja usado.
- **Efeito colateral removido:** trocar item de mão para poder voltar deixou de ser necessário.

### D2 — Chamas sem camada de recorte

- **Causa confirmada no código do NeoForge 21.1.268:** a camada vem de `"render_type"` no JSON do
  modelo (`ExtendedBlockModelDeserializer`), herdada do pai mais próximo
  (`BlockGeometryBakingContext.getRenderTypeHint`) e resolvida em `NamedRenderTypeManager`. Sem
  dica, vale o mapa interno do `ItemBlockRenderTypes`, que só cobre blocos do vanilla e tem padrão
  `solid`. O blockstate da `0.1.0` apontava direto para `minecraft:block/soul_campfire`, cuja cadeia
  não declara camada.
- **Correção:** modelo próprio `helheim:block/return_brazier`, que herda da fogueira das almas e
  declara `"render_type": "minecraft:cutout"` (a mesma camada do vanilla). O blockstate aponta para
  ele. Nenhuma textura ou geometria nova.

### D3 — Cliques duplicados no mesmo tick

- **Causa:** a pérola era gasta no clique e nada impedia um segundo agendamento.
- **Correção:** o clique só **agenda** a travessia para o tick seguinte. A pérola é gasta no
  instante em que a travessia acontece de fato. Cada jogador só pode ter uma travessia pendente
  por vez; cliques repetidos são ignorados. A volta exige que o jogador ainda esteja em Helheim, e
  nenhuma das duas acontece com jogador que saiu do jogo ou morreu.
- **Efeito:** desconectar entre o clique e o tick seguinte não perde pérola.

### L1 — Dois jogadores ao mesmo tempo em Helheim

Acrescentado à bateria (seção 5).

## 4. Decisões técnicas e autoria

O que mudou em relação à Rodada 1:

| Tema | Decisão |
|---|---|
| Pira de Retorno | A mão principal decide sozinha. Clique com ela ocupada é consumido com a dica. Agachado, a pira é ignorada. |
| Camada de renderização | Declarada no modelo próprio do bloco, como o NeoForge espera de blocos de mod. |
| Momento do gasto | A pérola é consumida na execução da travessia, não no clique. |
| Travessia pendente | Uma por jogador, guardada em conjunto na thread do servidor. |
| Volta | Só a partir de Helheim. |
| Ponto seguro | Ninguém surge dentro de outra criatura ou veículo. A busca ordena os candidatos por distância horizontal mais três blocos por bloco de altura, para preferir o nível pedido. |
| Versão | `0.1.0` → `0.1.1` (correção de defeitos, sem mudança de conteúdo). |

O restante — dimensão, abrigo único construído uma vez, vínculo de retorno por jogador no
`playerdata`, tipo de ponto seguro — segue como na Rodada 1.

**Autoria.** Todo o código, o JSON de mundo, os scripts e os testes são do GLM 5.4. Nenhuma pessoa
ou outro modelo forneceu código, geometria ou correção; a revisão do Neon trouxe cenário, resultado
observado e resultado esperado.

**Ferramentas utilizadas:** Gradle 8.11.1, ModDevGradle 2.0.149, JDK 21 Temurin, instalador
NeoForge 21.1.268 (servidor dedicado de teste), cliente vanilla 1.21.1 como referência de modelos e
texturas, Python 3.13 (validação de recursos, leitura de NBT e de região), PowerShell 7 (orquestração).
Blockbench e Blender não foram usados: não há modelos, texturas nem animações novas. Não houve
chamadas a modelos nem uso de `GLM_API_KEY`.

## 5. Evidências por cenário

### Método

- **Ambiente:** servidor dedicado real, Minecraft 1.21.1 + NeoForge 21.1.268, mundo novo com
  semente `helheim-m1t1`, Sobrevivência, dificuldade normal. O JAR de produção fica em `mods/`,
  junto do mod de teste `helheim_harness`, que **não faz parte da entrega**.
- **Jogadores:** entidades `ServerPlayer` reais, ligadas pelo `PlayerList.placeNewPlayer` e
  desligadas pelo `PlayerList.remove` (o caminho real de login e saída, que grava e relê o
  `playerdata` do disco).
- **Cliques no fluxo do cliente:** cada clique segue a ordem de `Minecraft.startUseItem` (1.21.1) —
  mão principal no bloco, depois o item dela, depois a mão secundária —, decidindo pelo resultado
  dos métodos de jogo reais do servidor. Na Rodada 1 o teste enviava um único pacote de uma única
  mão; por isso não viu o D1.
- **Julgamento:** critério independente do mod para a segurança de cada posição; registro de todo
  evento de dano e de toda mudança de dimensão; captura das mensagens que o servidor envia ao
  jogador.
- **Execução:** `tests\server\run-tests.ps1`. Resultado da execução final: **82 verificações de
  servidor, 82 aprovadas, 0 reprovadas** (7 na fase 1, 75 na fase 2), mais a validação dos recursos.
- **Repetição:** 6 baterias completas com este mesmo JAR (12 processos de servidor), todas
  aprovadas.

Coordenadas do mundo de teste: fogueira 1 em **(160, 63, −64)**; fogueira 2 em **(112, 69, −56)**;
abrigo com piso em **(8, 63, 8)**, Pira de Retorno em **(8, 63, 6)**, chegada em **(8, 63, 9)**.

### A1 — Build e pacote — **PASSOU**

Build limpo dos dois projetos, `BUILD SUCCESSFUL`, sem avisos (`-Xlint:deprecation,unchecked`
habilitado). O servidor carrega o mod e cria a dimensão `helheim:helheim` sem erros no log.

### D2 — Camada de recorte — **PASSOU (nos recursos do JAR)**

`tests/assets/validate_assets.py`, aplicado ao JAR construído dentro da bateria:

- blockstate `helheim:return_brazier` → modelo `helheim:block/return_brazier`
- cadeia: `helheim:block/return_brazier` → `minecraft:block/soul_campfire` →
  `minecraft:block/template_campfire` → `minecraft:block/block`
- `render_type: minecraft:cutout`, declarado em `helheim:block/return_brazier`
- texturas usadas pelo modelo: chama `soul_campfire_fire` (51% dos pixels transparentes) e lenha
  `campfire_log` (19%) — é por isso que a camada precisa ser de recorte
- comparação: a cadeia do vanilla **não** declara `render_type`; a fogueira das almas só recebe
  `cutout` pelo mapa interno do jogo

**Controle negativo**, também dentro da bateria: um JAR montado com o blockstate da Rodada 1
(modelo do vanilla referenciado direto) é **reprovado** com "usa texturas transparentes, mas
renderiza na camada solid" e "camada solid, esperado cutout". O validador enxerga o defeito.

### A2 — Travessia em sobrevivência com inventário conhecido — **PASSOU**

Jogador A, sobrevivência, partiu de (160,5 / 63,0 / −61,5) com picareta de diamante e espada de
ferro nomeadas, 32 tábuas, **8 pérolas** (3 na mão + 5 na bolsa), 10 blocos de esmeralda, 2 maçãs
douradas, 16 bifes, 8 tochas, 64 pedregulhos, 24 flechas, armadura de ferro completa e escudo.
Chegou em `helheim:helheim` (8,5 / 63,0 / 9,5), vivo, vida 20, sem dano, inventário idêntico exceto
uma pérola (8 → 7), vínculo gravado para a fogueira (160, 63, −64).

### A3 — Bloco junto ao abrigo + salvar e reiniciar em Helheim — **PASSOU**

- Bloco de esmeralda em **(9, 63, 13)**, na varanda. A ficou em Helheim, na porta (8,5 / 63,0 / 12,5),
  foi desconectado e o servidor salvou tudo.
- **Reinício real:** processo da fase 1 (PID 31412, 20:04:50 → 20:05:06, saída 0) encerrado; a
  fase 2 rodou em **outro processo** (PID 32832, 20:05:06 → 20:06:10, saída 0). O log do segundo
  processo registra "Starting minecraft server version 1.21.1" às 20:05:15.
- **Lido direto do disco, com o servidor já encerrado:** `playerdata` de A com
  `Dimension: helheim:helheim`, `Pos: (8.5, 63.0, 12.5)`, inventário completo e
  `neoforge:attachments → helheim:return_anchor = {campfire: [160, 63, −64], dimension: minecraft:overworld}`;
  `helheim_shelter.dat` com o abrigo em `[8, 63, 8]`; chunk (0, 0) de `r.0.0.mca` com
  `helheim:return_brazier` em (8, 63, 6) e `minecraft:emerald_block` em (9, 63, 13).
- **Depois do reinício:** A recarregou no mesmo ponto (desvio 0,0000), em posição segura, com o
  inventário, o bloco e o vínculo preservados.

### D1 — Mão principal ocupada — **PASSOU (12 verificações)**

Todos os cliques no fluxo do cliente, com A em Helheim junto à pira:

| Mão principal | Mão secundária | Agachado | Resultado observado |
|---|---|---|---|
| Picareta de diamante | vazia | não | A segue em Helheim, nenhuma travessia, dica exibida |
| Bloco de esmeralda | vazia | não | A segue em Helheim; **nenhum bloco colocado** sobre ou ao lado da pira; esmeraldas inalteradas (9); dica exibida |
| Pérola do End | vazia | não | A segue em Helheim; **nenhuma pérola arremessada**; pérolas inalteradas (7); dica exibida |
| Bife assado | vazia | não | A segue em Helheim; **não começou a comer**; bifes inalterados; dica exibida |
| Picareta de diamante | escudo | não | A segue em Helheim; dica exibida |
| Bloco de esmeralda | escudo | **sim** | **Bloco colocado apoiado na pira**, em (8, 64, 6) — uso padrão preservado |
| vazia | escudo | não | **A pira responde**: A voltou à fogueira 1 |
| vazia | bloco de esmeralda | não | **A pira responde** (L1.8–L1.9); o bloco da secundária não foi usado |

### A4 — Retorno à origem na primeira visita — **PASSOU**

Depois do reinício, com a mão principal vazia e o escudo na secundária, A acionou a pira e voltou ao
Overworld em (160,5 / 63,0 / −64,5), a 1 bloco da fogueira 1, vivo, sem dano, inventário intacto,
exatamente uma mudança de dimensão.

### D3 — Cliques duplicados — **PASSOU (7 verificações)**

- **D3a (mesmo tick):** A com 7 pérolas deu dois cliques na fogueira 1 dentro do mesmo tick. Logo
  depois dos cliques: 7 pérolas, A ainda no Overworld. No tick seguinte: **exatamente uma** mudança
  de dimensão e **uma** pérola gasta (7 → 6).
- **D3a (desconexão):** jogador D, com 3 pérolas, clicou e saiu do jogo dentro do mesmo tick. O
  `playerdata` em disco ficou com dimensão `minecraft:overworld` e **3 pérolas**; ao reconectar, D
  estava no Overworld com as 3.
- **D3b (mesmo tick):** com A e B em Helheim, B deu dois cliques na pira dentro do mesmo tick:
  **exatamente uma** mudança de dimensão, B em (112,5 / 69,0 / −56,5), a 1 bloco da fogueira 2.

### A5 — Segundo jogador (entrada posterior) — **PASSOU (11 + L1)**

- B entrou depois pela **fogueira 2**, com **uma única pérola**. Chegou ao abrigo vivo, sem dano e
  sem nenhuma pérola; A seguiu no Overworld, na mesma posição, com o vínculo na fogueira 1 e o
  bloco de esmeralda intacto.
- B voltou pela pira sem item algum e surgiu a 1 bloco da fogueira 2.
- Extra: B também atravessou pela **mesma fogueira 1** e voltou para ela.

### L1 — A e B ao mesmo tempo em Helheim — **PASSOU (11 verificações)**

- A entrou pela fogueira 1 e **ficou** no ponto de chegada, (8,5 / 63,0 / 9,5).
- Com A ainda lá, B entrou pela fogueira 2 e chegou em (8,5 / 63,0 / 8,5): ao lado de A, **sem
  sobreposição**, vivo e sem dano. A não se moveu; vínculo de A = fogueira 1, de B = fogueira 2;
  bloco marcador e abrigo intactos.
- B voltou primeiro: uma única travessia, em segurança, a 1 bloco da fogueira 2. A continuou em
  Helheim, no mesmo lugar.
- Depois A voltou, com a mão principal vazia e um bloco de esmeralda na secundária: em segurança, a
  1 bloco da fogueira 1, inventário intacto, bloco da secundária não usado.

### A6 — Repetição a partir de uma segunda fogueira — **PASSOU**

A atravessou pela fogueira 2 e chegou ao **mesmo abrigo**, com a assinatura bloco a bloco inalterada
e o bloco de esmeralda no lugar. Voltou a 1 bloco da fogueira 2 (a 48 blocos da fogueira 1).

### A7 — Uso normal da pérola preservado — **PASSOU**

A 24 blocos de qualquer fogueira, o arremesso criou a entidade pérola, consumiu 1 pérola e levou A
cerca de 28 blocos, dentro do Overworld, sem mudança de dimensão. O único dano foi a queda padrão
da pérola do End (5). Agachado na fogueira acesa, ou com a fogueira apagada, não há travessia nem
consumo.

### Cenários adicionais (fora do pedido) — **PASSARAM**

| Cenário | Resultado |
|---|---|
| Origem obstruída (fogueira destruída, lugar coberto de pedra) | A voltou vivo e em segurança ao lado da obstrução, a 2 blocos; inventário intacto. |
| Origem totalmente enterrada (caixa de pedra 19 × 19 × 13) | A voltou ao ponto de renascimento do mundo (128,5 / 66,0 / −95,5); vínculo limpo. |
| Jogador levado a Helheim por teleporte, sem vínculo e sem itens | Voltou pelo ponto de renascimento, vivo e sem dano. |

## 6. Defeitos encontrados pelos testes novos nesta rodada

Corrigidos e revalidados:

1. **Chegada sobreposta a outro jogador.** No cenário L1, B surgiu dentro de A. O motor de colisão
   do Minecraft não trata criaturas como obstáculos entre si (jogadores só se empurram), então a
   checagem de espaço livre não via o jogador parado no lugar. O `SafeSpot` agora exige que o
   espaço esteja vazio de criaturas e veículos.
2. **Busca subindo até o telhado.** Resolvido o item 1, o ponto de chegada seguinte ficou no
   telhado do abrigo, 4 blocos acima: a busca priorizava a coluna central antes de olhar os
   vizinhos. Agora os candidatos são ordenados por distância horizontal mais três blocos por bloco
   de altura; B passa a surgir ao lado de A, no mesmo nível.

Nenhum dos dois aparecia na Rodada 1 porque nunca havia dois jogadores no abrigo ao mesmo tempo.

## 7. Limitações e pendências

- **Não foi aberto cliente gráfico interativo.** O D2 está comprovado nos recursos do JAR, não na
  tela. Visual do modelo, céu, névoa, partículas, mensagens na tela e a sensação de uso dependem
  de conferência jogada. O caminho de rede real (cliente ↔ servidor) também não foi exercitado.
- **O código real do cliente não roda fora do jogo.** Tentamos executar as classes do NeoForge que
  resolvem a camada sobre os arquivos do JAR, sem janela: a inicialização dos registros do jogo
  depende do carregador de mods e falha antes de chegar aos modelos. A sonda foi removida; ficou o
  validador de recursos, com a regra lida no código-fonte e calibrada pelo controle negativo.
- Os jogadores de teste não têm física de cliente: não caem nem andam sozinhos. A segurança das
  posições é conferida geometricamente.
- O terreno ao redor do abrigo depende da semente do mundo. No mundo de teste o abrigo fica sobre
  um pilar numa costa de mar congelado. O abrigo é seguro em qualquer terreno, mas moldar o
  entorno do ponto de chegada é decisão das próximas tarefas.
- O bioma de Helheim não gera criaturas. Fica para as tarefas de conteúdo.
- Um mundo criado **sem** o mod não ganha a dimensão Helheim depois; nesse caso a pérola não é
  gasta e o jogador recebe um aviso.
- Não há GameTest nem teste de unidade JUnit. A cobertura automatizada é a bateria em servidor
  dedicado mais a validação de recursos.

## 8. Tempo, rodadas e intervenções

- **Rodada 2:** início por volta de 19h15; conclusão por volta de 20h15 (4/dez/2026). O tempo ativo
  não foi medido separadamente.
- **Rodadas de correção:** 3 defeitos devolvidos pela revisão e 2 encontrados pelos testes novos
  (seção 6); 17 execuções da bateria até a versão `0.1.1` ficar estável.
- **Intervenções externas:** a revisão do Neon (cenário, observado, esperado). Nenhum código ou
  correção veio de pessoa ou de outro modelo.
- **Cota:** consumo não observável a partir desta sessão.

## 9. Arquivos criados ou alterados nesta rodada

Nenhum documento de planejamento foi alterado (`AGENTS.md`, `DESIGN.md`, `README.md`,
`CATALOGO.md`, `docs/BRIEFING.md`, `docs/tarefas/M1-T1-…` e `catalogo/`).

**Mod (`src/main/`):**
- `java/com/helheim/block/ReturnBrazierBlock.java` — D1
- `java/com/helheim/traversal/CrossTravel.java` — D3 (agendamento com trava, gasto na execução, volta só de Helheim)
- `java/com/helheim/traversal/SoulCampfireCrossing.java` — D3
- `java/com/helheim/traversal/SafeSpot.java` — espaço livre de criaturas e nova ordem de busca
- `resources/assets/helheim/models/block/return_brazier.json` — **novo**, D2
- `resources/assets/helheim/blockstates/return_brazier.json` — D2
- `resources/assets/helheim/lang/pt_br.json`, `lang/en_us.json` — texto da dica e da chegada

**Build:** `gradle.properties` (versão `0.1.1`)

**Testes:**
- `tests/assets/validate_assets.py` — **novo**, D2
- `tests/server/run-tests.ps1` — validação dos recursos, controle negativo, `clean` dos dois projetos
- `testharness/src/main/java/com/helheim/testharness/Actors.java` — clique no fluxo do cliente, captura de mensagens
- `testharness/src/main/java/com/helheim/testharness/TravelLog.java` — **nova**, contagem de mudanças de dimensão
- `testharness/src/main/java/com/helheim/testharness/HarnessMod.java`, `Scenarios.java` — cenários D1, D3, L1
- `tests/README.md`

**Documentação desta entrega:** `docs/entregas/M1-T1-entrega.md` (este documento) e
`docs/entregas/M1-T1-evidencias/` (relatórios das duas fases, logs do servidor, console da bateria,
log do build, validação do D2 com o controle negativo e leitura do chunk em disco).

**Gerados e não versionados** (em `testenv/`, ignorados pelo Git): servidor de teste, mundo,
resultados das execuções, instalador e referências.
