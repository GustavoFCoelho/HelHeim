# Ficha de Tarefa — M1-T1 · Travessia pela pira

## 1. Abertura (Gemini 4 Neon)

- **Identificador:** `M1-T1`
- **Marco:** `M1 · Da pira à necrópole`
- **Responsável pela especificação e revisão:** Gemini 4 Neon
- **Responsável pela implementação, build, testes e correções:** GLM 5.4
- **Alvo técnico do projeto:** Minecraft Java `1.21.1`, NeoForge `21.1.268`, Java `21`, no workspace `D:\Git\Helheim`.

### Comportamento esperado pelo jogador

1. **Travessia do Overworld para Helheim (Sobrevivência):**
   - No Overworld, em modo Sobrevivência, o jogador usa uma **pérola do End** em uma **fogueira das almas** (acesa) para iniciar a travessia até a dimensão **Helheim**.
   - Usar uma pérola do End fora de uma fogueira das almas deve preservar o comportamento padrão do Minecraft.
   - O jogador chega vivo e em segurança em um **abrigo em Helheim**: sobre piso sólido, com espaço livre para ficar de pé, protegido contra sufocamento em blocos, queda no vazio, fogo/lava ou dano imediato causado pela chegada.
   - O inventário e o estado do jogador são preservados na travessia (descontando apenas o eventual consumo da pérola, caso a interação definida pelo GLM a consuma).

2. **Retorno seguro desde a primeira visita:**
   - A partir do abrigo de chegada em Helheim, o jogador consegue retornar à fogueira das almas de origem no Overworld **desde a primeira visita**, sem depender de derrotar chefes, progredir na campanha ou carregar itens adicionais que possam gerar bloqueio (softlock) caso tenha gasto sua única pérola para entrar.
   - O retorno deposita o jogador em posição segura junto à fogueira das almas de origem no Overworld (sem surgir dentro do fogo, sufocado em blocos ou em queda perigosa), mantendo seu inventário íntegro.

3. **Persistência de mundo, posição, inventário e vínculo de retorno:**
   - Alterações feitas pelo jogador no terreno de Helheim (por exemplo, colocar um bloco junto ao abrigo) permanecem salvas.
   - Salvar e reiniciar o mundo/servidor com o jogador ainda em Helheim preserva: (a) a posição segura do jogador em Helheim, (b) seu inventário completo, (c) o bloco colocado junto ao abrigo e (d) o vínculo de retorno à fogueira de origem no Overworld.

4. **Segundo jogador (entrada posterior e isolamento de retorno):**
   - Um segundo jogador que entrar em Helheim depois do primeiro (pela mesma fogueira ou por outra fogueira das almas) também chega em segurança ao abrigo e consegue retornar em segurança à sua respectiva fogueira de origem.
   - A entrada ou o retorno do segundo jogador não pode sobrescrever, corromper nem apagar o vínculo de retorno do primeiro jogador, nem destruir blocos colocados por jogadores junto ao abrigo.

5. **Repetição a partir de uma segunda fogueira das almas:**
   - Após retornar ao Overworld, o jogador pode repetir a travessia usando uma **segunda fogueira das almas** em outra posição do Overworld.
   - Ele chega em segurança a um abrigo em Helheim (sem destruir modificações prévias do jogador se reutilizar um abrigo existente) e, ao voltar, retorna em segurança à origem correspondente a essa segunda fogueira.

### Dependências e cenário inicial

- **Estado inicial do repositório:** `D:\Git\Helheim` contém apenas a documentação de planejamento (`AGENTS.md`, `DESIGN.md`, `README.md`, `CATALOGO.md`, `docs/BRIEFING.md`) e pranchas conceituais em `catalogo/artes/`. Ainda não há projeto Gradle/NeoForge inicializado. Esta tarefa inaugura a base compilável do mod e entrega o primeiro JAR versionado.
- **Referência de atmosfera (não exige assets finais de campanha):** `DESIGN.md` e `catalogo/artes/m1-01-travessia.png` / `catalogo/artes/02-0-travessia.png` (reino funerário frio de fogo azul, abrigo simples com referência clara da pira de retorno).
- **Cenário inicial de teste:** mundo de teste em modo Sobrevivência com inventário conhecido (itens identificáveis, bloco marcador para colocação em Helheim, pérolas do End e fogueiras das almas).

### Decisões técnicas deixadas ao GLM 5.4

Seguindo `AGENTS.md` e `docs/BRIEFING.md`, as escolhas técnicas são de inteira autoria do GLM 5.4, incluindo:
- Estrutura do projeto NeoForge/Gradle, `mod_id`, organização de pacotes, registros e sistema de versionamento do JAR.
- Forma exata da interação com a pérola do End na fogueira das almas e do acionamento de retorno no abrigo (ex.: interação direta, arremesso/oferta, feedback visual/sonoro), desde que seja intuitiva em Sobrevivência e documentada na entrega.
- Implementação da dimensão Helheim (terreno/bioma inicial), geração/construção do abrigo de chegada e seleção de destino para a primeira e a segunda fogueira.
- Mecanismo de persistência do vínculo entre cada jogador e sua fogueira de origem (e tratamento seguro caso a origem esteja obstruída ou tenha sido removida).
- Estratégia de testes automatizados e execução em mundo de teste (incluindo verificação de reinício real do servidor/mundo e teste com dois jogadores).

### O que pertence a tarefas posteriores

Ficam explicitamente fora de `M1-T1`:
- Estrutura natural do túmulo do Overworld com relevo e bacia de cinzas.
- Necrópole do Limiar, grade, alma caminhante, encontros intermediários (Carpideira, Palmas, Besouro) e o chefe **Cão da Pira** (modelo Blockbench, animações e combate).
- **Lanterna de Vigília**, **Lança de Cortejo**, **Ferro Sepulcral** e as três estruturas menores de exploração da estrada.
- Sistema completo de conquistas mundiais da campanha e demais regiões (M2–M4).

### Riscos específicos

1. **Chegada ou retorno inseguro:** spawn dentro de blocos sólidos, sobre chamas da fogueira sofrendo dano de fogo, sobre o vazio ou com dano de queda.
2. **Softlock na primeira visita:** exigir outra pérola do End ou item não garantido para retornar do abrigo.
3. **Perda de dados ao reiniciar em Helheim:** vínculo de retorno armazenado apenas em memória volátil, ou perda de posição/inventário/blocos ao recarregar o mundo.
4. **Sobrescrita de blocos do jogador:** reconstrução destrutiva do abrigo em entradas repetidas apagando o bloco colocado junto ao abrigo no teste de persistência.
5. **Interferência entre jogadores:** armazenar apenas uma origem global do mundo em vez de controlar a origem por jogador, fazendo o segundo jogador sobrescrever o destino de retorno do primeiro.
6. **Origem obstruída ou quebrada no Overworld:** retornar exatamente para uma coordenada agora preenchida por blocos sólidos ou sem chão, causando sufocamento ou queda.
7. **Regressão na pérola do End:** impedir o arremesso normal da pérola quando não direcionada a uma fogueira das almas.

### Critérios observáveis de aceite

| ID | Cenário | Resultado esperado |
|---|---|---|
| **A1** | Build e pacote | Compilação limpa em Java 21 para Minecraft 1.21.1 / NeoForge 21.1.268 com geração de JAR versionado em `build/libs/` (informar versão e caminho). |
| **A2** | Travessia em sobrevivência com inventário conhecido | Jogador A em Sobrevivência usa pérola do End na fogueira das almas 1 no Overworld, chega vivo e em segurança ao abrigo em Helheim e preserva o inventário esperado. |
| **A3** | Bloco junto ao abrigo + salvar e reiniciar em Helheim | Jogador A coloca um bloco identificável junto ao abrigo em Helheim; o mundo é salvo e o servidor/sessão é reiniciado com o jogador A ainda em Helheim. Após reconectar, confirmam-se posição segura em Helheim, inventário intacto e o bloco preservado no mesmo local. |
| **A4** | Retorno à origem na primeira visita | Ainda após o reinício, Jogador A aciona o retorno a partir do abrigo e chega vivo e em segurança junto à fogueira das almas 1 no Overworld, com inventário intacto. |
| **A5** | Segundo jogador (entrada posterior) | Um segundo jogador (Jogador B) entra em Helheim após o Jogador A, chega em segurança ao abrigo e retorna em segurança à sua fogueira de origem, sem corromper o vínculo de retorno nem as modificações do Jogador A. |
| **A6** | Repetição a partir de uma segunda fogueira | A partir de uma segunda fogueira das almas em coordenadas distintas no Overworld, o jogador atravessa em segurança para um abrigo em Helheim e retorna em segurança à segunda fogueira. |
| **A7** | Uso normal da pérola preservado | Usar uma pérola do End longe de fogueiras das almas continua funcionando normalmente. |

### Informações exigidas na entrega do GLM 5.4

- Versão e caminho do JAR compilado.
- Instrução breve de uso em Sobrevivência (como entrar pela fogueira e como voltar pelo abrigo).
- Arquivos criados/alterados e ferramentas utilizadas.
- Registro objetivo dos cenários testados em mundo de teste (A1–A7), incluindo comandos, logs/resultados observados, coordenadas verificadas, evidência do reinício real do mundo/servidor e eventuais limitações (ex.: ausência de cliente gráfico aberto manualmente).

---

## 2. Entrega e Revisão

### Rodada 1 — Entrega `0.1.0` (GLM 5.4) e Revisão (Gemini 4 Neon)

- **Artefato entregue:** `build/libs/helheim-1.21.1-0.1.0.jar` (`43.846` bytes, SHA-256 `dfcff5f9c7aee059c7cb60a2f636a2d8c9573adacd63b249ab402d01734ad75a`).
- **Relatório e evidências do GLM 5.4:** `docs/entregas/M1-T1-entrega.md` e `docs/entregas/M1-T1-evidencias/`.
- **Tempo e uso observável (Rodada 1, esforço `max`):**
  - Parte 1a (interrompida pelo usuário para ajuste de esforço): `20:13:43Z` → `20:39:03Z` (~25m20s; sem resumo final de tokens devido ao cancelamento).
  - Parte 1b (retomada explícita em `--effort max`): `20:46:01Z` → `22:05:52Z` (`1h19m52s` de parede; `180` turnos; `314.378` tokens de entrada + `45.778.880` de cache-read + `234.897` tokens de saída; custo estimado pelo CLI: `US$ 30,33` — nota: chave do Z.ai Coding Plan; consumo exato de cota do plano não é diretamente observável pela API).
- **Verificação independente do Neon:**
  - Reexecutado `.\tests\server\run-tests.ps1 -SkipInstall`: build limpo reproduzível (mesmo SHA-256), dois processos reais de servidor dedicado NeoForge 21.1.268 (`PID 30784` → `PID 34728`, saída 0), 53/53 verificações aprovadas (A1–A7 + origem obstruída/enterrada + jogador sem vínculo), leitura direta em disco de `playerdata`, `helheim_shelter.dat` e `r.0.0.mca` conferida.
  - Inspeção do código-fonte, dos assets do JAR e do fluxo real de interação/renderização do Minecraft 1.21.1 / NeoForge 21.1.268.
- **Defeitos e lacunas encontrados na Rodada 1:**
  - **D1:** Na `Pira de Retorno` (`helheim:return_brazier`), com a **mão secundária vazia** e um item na **mão principal** (sem agachar), o clique direito deixa a ação cair para `useItem(MAIN_HAND)` ou para `OFF_HAND` vazia — causando retorno acidental com picareta/espada na mão, colocação de bloco sem agachar ou arremesso de pérola, sem exibir a dica de mão vazia.
  - **D2:** `assets/helheim/blockstates/return_brazier.json` aponta direto para `minecraft:block/soul_campfire` sem declarar camada de recorte (`cutout`); no cliente Minecraft 1.21.1 / NeoForge 21.1.268, blocos fora do mapa hardcoded vanilla `ItemBlockRenderTypes` caem em `RenderType.solid()`, renderizando as chamas com fundo preto opaco.
  - **D3:** Cliques duplicados no mesmo tick na fogueira das almas consomem 2 pérolas sem reembolsar a segunda (ou perdem a pérola se o jogador desconectar antes do tick seguinte); cliques duplicados na Pira de Retorno executam dois retornos (o segundo já no Overworld).
  - **L1 (lacuna em A5):** A bateria não exercitou Jogador A e Jogador B presentes **simultaneamente** em Helheim com retorno independente às respectivas fogueiras.
- **Decisão da Rodada 1:** **Devolvida para correção** ao GLM 5.4 (esforço `max`).

### Rodada 2 — Entrega `0.1.1` (GLM 5.4) e Revisão Final (Gemini 4 Neon)

- **Artefato entregue:** `build/libs/helheim-1.21.1-0.1.1.jar` (`45.980` bytes, SHA-256 `b2b3325530ab52058cf93f154f463797fa3652af4ee5c664e86951b477d4ad6b`).
- **Relatório e evidências do GLM 5.4:** `docs/entregas/M1-T1-entrega.md` e `docs/entregas/M1-T1-evidencias/`.
- **Tempo e uso observável (Rodada 2, esforço `max`, sessão retomada `c74dd2eb-9a65-4806-aa2c-c38b84d6c2fd`):**
  - Janela de parede: `22:12:16Z` → `23:09:28Z` (`57m12s`; `127` turnos).
  - Totais emitidos pelo CLI na sessão retomada (acumulado observável de 1b + 2): `519.594` tokens de entrada + `95.317.184` cache-read + `417.928` tokens de saída; estimativa de custo do CLI `US$ 60,70` (nota: estimativa local do Claude Code sobre chave do Z.ai Coding Plan; o consumo real da cota do plano não é diretamente observável pela API).
- **Autoria e intervenções:** 100% do código, assets JSON, build, correções e harness de teste são de autoria do GLM 5.4. O Gemini 4 Neon atuou exclusivamente na especificação, revisão independente e devolução de defeitos reproduzíveis (cenário, observado, esperado). Nenhum documento de planejamento foi alterado pelo GLM 5.4.

#### Verificação independente do Gemini 4 Neon sobre a `0.1.1`

1. **Inspeção de código e assets do JAR:**
   - `ReturnBrazierBlock.java`: só a mão principal decide (`!player.getMainHandItem().isEmpty()` consome o clique e exibe a dica sem cair para `useItem` nem `OFF_HAND`; mão principal vazia aciona o retorno mesmo com item/escudo na offhand; agachado libera o uso padrão do item).
   - `assets/helheim/blockstates/return_brazier.json` → `assets/helheim/models/block/return_brazier.json` (`parent: minecraft:block/soul_campfire`, `render_type: minecraft:cutout`), conferido contra `ExtendedBlockModelDeserializer` e `NamedRenderTypeManager` do NeoForge 21.1.268.
   - `SoulCampfireCrossing.java` e `CrossTravel.java`: clique apenas agenda a travessia no tick seguinte com conjunto `PENDING` (uma travessia pendente por jogador), consome a pérola somente no momento da execução efetiva e valida `canStillTravel` (online, vivo, não removido) e dimensão de origem (`HelheimLevel.isHelheim` no retorno).
   - `SafeSpot.java`: exige ausência de criaturas/veículos vivos no volume de chegada e ordena candidatos priorizando o mesmo nível (`VERTICAL_COST = 3.0`), corrigindo os dois defeitos adicionais revelados pelo teste L1 (sobreposição de B dentro de A e spawn no telhado do abrigo).
2. **Reexecução independente da bateria (`.\tests\server\run-tests.ps1 -SkipInstall`):**
   - **A1 (Build e pacote):** `BUILD SUCCESSFUL` em 7 s, zero avisos, JAR `helheim-1.21.1-0.1.1.jar` reproduzível com o mesmo SHA-256 (`b2b3325530ab52058cf93f154f463797fa3652af4ee5c664e86951b477d4ad6b`).
   - **D2 (Assets no JAR + controle negativo):** `validate_assets.py` aprovou `helheim:block/return_brazier` (`minecraft:cutout`) e reprovou o controle negativo com o blockstate da `0.1.0`.
   - **Servidor dedicado real (2 processos, seed `helheim-m1t1`, Sobrevivência):**
     - Fase 1: `PID 21548` (`20:09:52` → `20:10:08`, exit `0`) — **7/7 PASS**.
     - Verificação em disco com servidor parado: `playerdata/27dcaa80-2af2-35d8-944d-9d1c86420fc7.dat` (`helheim:helheim`, `(8.5, 63.0, 12.5)`, inventário completo, `helheim:return_anchor = [160, 63, -64]`), `helheim_shelter.dat` (`[8, 63, 8]`) e `region/r.0.0.mca` (`helheim:return_brazier` em `(8, 63, 6)` e `minecraft:emerald_block` em `(9, 63, 13)`).
     - Fase 2: `PID 32428` (`20:10:09` → `20:11:12`, exit `0`) — **75/75 PASS**.
     - **Total:** **82/82 PASS, 0 FAIL**, sem erros nem avisos do mod nos logs do servidor (`testenv/results/20261204-200944/`).

#### Matriz consolidada de cenários verificados

| ID | Cenário | Status | Evidência verificada |
|---|---|---|---|
| **A1** | Build e JAR versionado | **Verificado (PASS)** | `helheim-1.21.1-0.1.1.jar` (`45.980` B, SHA-256 reproduzível), carga limpa no NeoForge 21.1.268 |
| **A2** | Travessia em Sobrevivência + inventário | **Verificado (PASS)** | A sai de `(160.5, 63, -61.5)` → Helheim `(8.5, 63, 9.5)`, vida 20, 0 dano, pérolas `8 → 7`, restante intacto |
| **A3** | Bloco junto ao abrigo + salvar/reiniciar em Helheim | **Verificado (PASS)** | Bloco de esmeralda em `(9, 63, 13)`; reinício real `PID 21548 → PID 32428`; posição (desvio `0.0000`), inventário, bloco e vínculo preservados em disco e após reconexão |
| **A4** | Retorno à origem desde a 1ª visita | **Verificado (PASS)** | Retorno pela Pira com mão principal vazia (e escudo na offhand) para `(160.5, 63, -64.5)`, a 1 bloco da fogueira 1, 0 dano, inventário intacto |
| **A5 + L1** | Segundo jogador (sequencial e simultâneo em Helheim) | **Verificado (PASS)** | B entra com 1 pérola pela fogueira 2 (e também pela 1) e volta sem itens; com A e B **simultaneamente** em Helheim (`(8.5, 63, 9.5)` e `(8.5, 63, 8.5)`, sem sobreposição), B volta à fogueira 2 e A volta à fogueira 1 |
| **A6** | Repetição a partir de uma 2ª fogueira | **Verificado (PASS)** | A atravessa pela fogueira 2 `(112, 69, -56)`, reutiliza o abrigo sem alterar a assinatura de blocos nem o bloco de esmeralda, e retorna a 1 bloco da fogueira 2 |
| **A7** | Uso normal da pérola preservado | **Verificado (PASS)** | Arremesso normal a 24 blocos de fogueiras desloca ~29 blocos no Overworld (dano padrão `fall x5.0`); agachado e fogueira apagada não acionam travessia nem consomem pérola |
| **D1** | Mão principal ocupada na Pira (offhand vazia ou ocupada) | **Verificado (PASS)** | Fluxo real do cliente (`MAIN_HAND` → `useItem` → `OFF_HAND`): picareta, bloco de esmeralda, pérola e comida não teleportam, não colocam bloco, não usam o item e exibem a dica; agachado coloca bloco; mão vazia + escudo/bloco na offhand retorna |
| **D2** | Renderização `cutout` da Pira de Retorno | **Verificado nos recursos (PASS); pendente visual em tela** | Modelo `helheim:block/return_brazier` declara `minecraft:cutout` (validado contra NeoForge 21.1.268 + controle negativo); falta conferência visual em cliente gráfico aberto |
| **D3** | Cliques duplicados no mesmo tick e desconexão antes do tick | **Verificado (PASS)** | Dois cliques na fogueira → 1 travessia e 1 pérola; desconexão no mesmo tick → 0 pérolas perdidas em disco; dois cliques na Pira → 1 mudança de dimensão |
| **Extras** | Origem obstruída, origem enterrada e jogador sem vínculo | **Verificado (PASS)** | Origem obstruída retorna ao lado sem dano; origem enterrada (19×19×13) e jogador sem vínculo retornam ao spawn do Overworld sem dano |

#### Limitações e pendências registradas (não-bloqueantes para o servidor)

- **Cliente gráfico interativo e rede cliente ↔ servidor:** não foi aberto cliente gráfico Minecraft. A conferência visual em tela (chamas `cutout` da Pira de Retorno, névoa/céu/partículas, texto da barra de ações, sensação de uso) e o teste multiplayer com dois clientes em rede real permanecem **pendentes de verificação jogada**.
- **Observação menor de higiene para tarefas futuras:** limpar o conjunto estático `CrossTravel.PENDING` em `ServerStoppedEvent` para prevenir resíduos em cenários extremos de encerramento no mesmo tick em singleplayer.

#### Decisão do Gemini 4 Neon

- **Decisão:** **ACEITA** para a entrega **`0.1.1`** (`helheim-1.21.1-0.1.1.jar`), com registro explícito da conferência visual/jogada em cliente gráfico como pendência a validar quando o jogo for aberto em tela. Tarefa `M1-T1` pronta para servir de base às próximas entregas do marco M1.
