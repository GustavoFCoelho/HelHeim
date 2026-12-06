# M1 · Mapa de lacunas — o que falta para fechar "Da pira à necrópole"

- **Autor:** GLM 5.4
- **Data:** 5 de dezembro de 2026
- **Natureza:** diagnóstico do estado real do repositório e proposta de decomposição. Não altera o
  escopo do marco, não abre tarefas e não inicia implementação. Os pontos marcados como
  **DECISÃO DO RESPONSÁVEL** pertencem a quem autoriza o início e define o jogo.
- **Fonte do escopo:** a linha "M1 · Da pira à necrópole" de `docs/BRIEFING.md`, complementada por
  `DESIGN.md` ("Primeira visita e ciclo de jogo") e pela seção "Marco 1" de `CATALOGO.md`.
- **Acompanhamento:** `docs/M1-checklist.md` mantém o estado de cada item até o aceite do marco.
  As recomendações daqui são propostas e só passam a valer quando o responsável decide.

## 1. Resumo

O briefing lista sete entregáveis para o M1. Dois estão prontos: o primeiro build (`0.1.1`) e a
entrada e retorno pela pira (`M1-T1`, aceita com 82/82 verificações em servidor dedicado). O que
torna o marco um ciclo jogável — região, chefe, recompensa, arma e três estruturas menores — ainda
não começou: o JAR não tem nenhuma entidade, item, estrutura em arquivo ou textura própria.

Fora do conteúdo, faltam três coisas para que o marco possa ser aceito:

1. **Verificação jogada.** Nunca foi aberto um cliente Minecraft com o mod. O aceite do M1 exige
   "ler a antecipação da investida", e legibilidade só se avalia em jogo.
2. **Decisões de escopo e de desenho** que condicionam todas as próximas tarefas.
3. **Controle de versão.** `D:\Git\Helheim` não é um repositório Git.

## 2. Método

- **Lidos:** `AGENTS.md`, `README.md`, `DESIGN.md`, `CATALOGO.md`, `docs/BRIEFING.md`,
  `docs/tarefas/M1-T1-travessia-pela-pira.md`, `docs/entregas/M1-T1-entrega.md`,
  `tests/README.md` e as pranchas `m1-01`, `m1-02`, `m1-03`, `m1-07` e `m1-12`.
- **Inspecionados:** as 14 classes de `src/main/java`, o conteúdo do JAR `0.1.1`, os arquivos de
  build, `testharness/`, `testenv/` e as ferramentas instaladas na máquina.
- **Conferido:** o hash do JAR em disco é o da entrega (`b2b33255…ad6b`).
- **Não executado:** build, bateria de testes e cliente do jogo. Esta sessão é de mapeamento.

## 3. Onde estamos

| Item | Estado | Evidência |
|---|---|---|
| JAR do mod | `0.1.1`, 45.980 bytes | `build/libs/helheim-1.21.1-0.1.1.jar`, hash conferido |
| Código | 14 classes, 1.141 linhas | 1 bloco, 1 dimensão, 1 bioma, abrigo, travessia, comando de diagnóstico |
| Entidades, itens, estruturas em arquivo, conquistas | 0 | — |
| Recursos próprios | nenhum | o JAR não tem `textures/`, `models/item`, `items/`, `entities/`, `advancements/`, `recipes/`, `structure/` nem `sounds.json` |
| `M1-T1 · Travessia pela pira` | aceita em `0.1.1` | 82/82 verificações em dois processos de servidor dedicado, com leitura em disco |
| Verificação em tela e em rede real | pendente | registrada na própria entrega |
| Controle de versão | ausente | sem `.git`; `git rev-parse` falha |
| Ferramentas | Blockbench 5.2.4, Blender 5.2, Java 21.0.11 | instaladas |
| Ponte com o Blockbench | não comprovada | a pasta de plugins só contém `cyber_nator.js` |
| Pranchas do M1 | 12 | `catalogo/artes/m1-01` a `m1-12` |

### O ciclo de evidência do marco

O briefing descreve a evidência do M1 em oito passos. Hoje:

| Passo | Estado |
|---|---|
| Começar em sobrevivência | parcial: a travessia funciona em qualquer fogueira das almas, mas nada no jogo ensina o ritual |
| Atravessar | pronto |
| Ler a antecipação da investida | não existe |
| Vencer o Cão da Pira | não existe |
| Obter a recompensa | não existe |
| Voltar | pronto (mecanismo da Pira de Retorno) |
| Reiniciar dentro da dimensão | pronto |
| Conferir inventário e alteração de terreno | pronto |

## 4. Lacunas de conteúdo

| # | Entregável | Exigido por | Hoje | O que falta |
|---|---|---|---|---|
| A1 | Região: Necrópole do Limiar | Briefing; `m1-02`, `m1-03` | dimensão infinita de bioma único, sem construções; abrigo de chegada em código no chunk (0, 0) | torre sineira, fila de lápides, muralha com grade, túmulo rachado com escada lateral, interior (claustro, galeria de ossos, nichos), pátio das lápides, mausoléus, braseiros e a estrada do abrigo até a grade |
| A2 | Cão da Pira com fonte editável | Briefing | nada | fonte `.bbmodel`, textura, pivôs, animações, entidade, IA, convocação, limites e reinício da arena |
| A3 | Antecipação legível da investida | Briefing (evidência); DESIGN | nada | pegadas reveladas pelos braseiros e, depois, pela lanterna; tempos de antecipação e de atordoamento |
| A4 | Alma caminhante e grade | DESIGN; `m1-12` | nada | entidade, percurso até a grade, estado da grade segundo a conquista do mundo |
| A5 | Lanterna de Vigília | Briefing; DESIGN | nada | item para a mão secundária, luz, revelação de inscrições, rastros e caminhos, obtenção, perda e recuperação |
| A6 | Ferro Sepulcral | DESIGN; CATALOGO | nada | minério e geração, item, textura, onde é encontrado |
| A7 | Lança de Cortejo | Briefing ("uma arma") | nada | item, alcance, acerto em alvos alinhados, receita, durabilidade |
| A8 | Três estruturas menores | Briefing; seleção do CATALOGO: abrigo de coveiro, marco funerário, túmulo rachado | nenhuma em arquivo | autoria, regra de colocação, função e recompensa de cada uma |
| A9 | Túmulo do Overworld (relevo e bacia de cinzas) | DESIGN; `m1-01` | nada | **DECISÃO DO RESPONSÁVEL** |
| A10 | Encontros intermediários (Carpideira, Palmas, Besouro) | só como proposta no CATALOGO | nada | **DECISÃO DO RESPONSÁVEL** |
| A11 | Progressão por conquista do mundo | AGENTS.md (critério 3); DESIGN | o único estado de mundo é a posição do abrigo | conquista, estado persistido, gatilhos, reinício entre etapas, entrada tardia |
| A12 | Texturas e modelos próprios | A2, A5 a A8 | nenhum | texturas do chefe, da lanterna, da lança, do ferro sepulcral e das pegadas, ou decisão explícita de paleta vanilla |

Notas sobre os itens mais delicados:

- **A2 — Cão da Pira.** É o maior risco técnico do marco porque junta três coisas que o projeto
  nunca fez: modelo com fonte editável, animação e combate. As pranchas `m1-07` a `m1-11` fixam as
  poses: focinho baixo e patas firmes, salto esticado em linha, impacto na lápide com a pedra
  rachando e o cão atordoado.
- **A3 — Rastro.** A leitura do golpe depende de um sistema que não existe: pegadas que aparecem
  na luz dos braseiros antes de o jogador ter a lanterna. Sem ele, a investida é invisível até o
  impacto e o aceite do M1 falha.
- **A5 — Lanterna.** O design pede duas funções em uma peça: luz e leitura, ocupando a mão
  secundária. "Revelar" precisa virar uma definição observável: o que aparece com a lanterna e não
  aparece sem ela, a que distância e em que condição.
- **A11 — Progressão.** O vínculo de retorno é por jogador e, pela leitura de `ModAttachments`
  (sem `copyOnDeath`), não sobrevive à morte; quem morre em Helheim volta pelo ponto de
  renascimento do Overworld. O comportamento é seguro, mas não foi testado e precisa entrar no
  desenho da morte no M1.

## 5. Lacunas de verificação

| # | Lacuna | Detalhe |
|---|---|---|
| B1 | Verificação jogada | O `build.gradle` já define a execução `client`, nunca usada. O `.minecraft` local é vanilla. Faltam o procedimento para abrir o cliente com o mod, a forma de captura (tela ou vídeo) e quem joga. |
| B2 | Harness limitado a jogadores | Os jogadores de teste não andam nem caem, e não há cenário com criaturas. Faltam cenários de entidade (invocação, tempos, dano, atordoamento, reinício da luta), movimento simulado e leitura de conquista e de estado de mundo. |
| B3 | Bateria do M1 | Não existe a bateria ponta a ponta: atravessar, percorrer, obter a lança, lutar, receber a recompensa e voltar, com reinício entre etapas e a regressão do T1 verde. |
| B4 | Sementes | O mundo de teste usa uma semente fixa. O requisito formal de três sementes é do M3, mas o M1 já depende do encaixe das estruturas no terreno. |
| B5 | Multiplayer real | A rede cliente ↔ servidor nunca foi exercitada. No M1, ao menos uma sessão com dois clientes. |

## 6. Lacunas de processo e infraestrutura

| # | Lacuna | Detalhe |
|---|---|---|
| D1 | Sem repositório Git | O `.gitignore` existe, mas sem efeito. A entrega `0.1.1` afirma um JAR reproduzível por hash sem um commit ao qual ancorar. Sem histórico não há como voltar atrás nem provar qual fonte gerou aquele JAR. |
| D2 | Documentação fora do estado real | O `README.md` diz que o estado é "planejamento", que "nenhum marco tem aceite", que o Neon especifica e revisa e que a pasta só reúne planejamento. `DESIGN.md` ("Produção") e `docs/BRIEFING.md` (título e colunas) mantêm a atribuição ao Neon. O `AGENTS.md` já transferiu a atribuição ao GLM. |
| D3 | Auto-revisão | Os defeitos D1 a D3 e a lacuna L1 da T1 só apareceram por causa de um revisor independente. Daqui em diante o GLM especifica, implementa e revisa. |
| D4 | Ponte com o Blockbench não comprovada | As permissões do Blockbench guardam `blockbench_mcp_hardened_1.6.1` e `mcp`, mas esses plugins não estão na pasta. Nenhuma operação de ponte pode ser presumida. |
| D5 | Higiene | `CrossTravel.PENDING` não é esvaziado em `ServerStoppedEvent` (já registrado na entrega). |
| D6 | Regra de renascimento em Helheim | O tipo de dimensão tem `bed_works: true`: o jogador pode fixar o ponto de renascimento dentro da dimensão com uma cama. **DECISÃO DO RESPONSÁVEL**: é pretendido? |
| D7 | Sem testes de unidade ou GameTest | O build configura `gameTestServer`, mas não há `src/test`. Opcional. |

## 7. Decisões em aberto

### 7.1 Do responsável pelo projeto

> **Atualização de 5/12/2026:** R8 decidida (a verificação jogada é feita pelo responsável) e R9
> decidida (Git autorizado e inicializado). As demais continuam propostas até decisão.

| # | Decisão | Opções | Recomendação |
|---|---|---|---|
| R1 | O túmulo do Overworld entra no M1? | fora; versão mínima (tumba, relevo, bacia, fogueira); versão completa | **versão mínima.** Sem ele o jogador não tem como deduzir o ritual dentro do jogo, e a evidência do marco começa por "começar em sobrevivência". |
| R2 | Quantos encontros intermediários entram? | 0, 1 ou 3 | **1 (Palmas do Ossário).** Justifica a lança antes do chefe. Carpideira e Besouro ficam para um passeio posterior; eles repetem o pipeline em vez de validá-lo. |
| R3 | O Cão da Pira tem uma ou duas fases? | só cinza; cinza e geada | **cinza como compromisso** (é o que o briefing e a tabela de campanha descrevem); geada como extensão, se sobrar margem. |
| R4 | O abrigo de chegada atual e o "abrigo de coveiro" das pranchas são o mesmo lugar? | o salão de pedra fica e o abrigo de coveiro é outra parada; o abrigo de coveiro **é** o ponto de chegada | **o abrigo de coveiro é o ponto de chegada**, como nas pranchas `m1-01` e `m1-02`. Nesse caso as três estruturas menores passam a ser marco, túmulo rachado e mais uma da lista do DESIGN. |
| R5 | Regras de perda e de entrada tardia | a lanterna e a lança são únicas; são reivindicáveis de novo | **conquista do mundo com reivindicação individual repetível**: venceu uma vez no mundo, qualquer jogador resgata a sua; quem morreu resgata de novo. |
| R6 | Convocação e reinício da luta | entra no pátio e a luta começa; interação com um braseiro | **interação com o braseiro central**, com reinício completo se todos os combatentes morrerem ou saírem do pátio. |
| R7 | Ponto de renascimento em Helheim | permitir cama; proibir | decidir e registrar. |
| R8 | Quem faz a verificação jogada | o GLM tenta automatizar o cliente e capturar a tela; o responsável joga com roteiro | **primeiro o GLM tenta**; se não for estável, o responsável joga nas tarefas com percepção visual (T2, T6, T7). |
| R9 | Iniciar o Git | sim; não | **sim, antes de qualquer código novo**, com commit da linha de base e marca `v0.1.1`. |

### 7.2 Técnicas, do GLM (cada uma fica valendo depois de comprovada na primeira tarefa que a usa)

| # | Decisão | Escolha proposta | Motivo |
|---|---|---|---|
| TD1 | Formato das estruturas | arquivos de estrutura do jogo, gerados a partir de texto por script | dá para editar, comparar e refazer sem cliente; a construção em código fica só no que se adapta à altura do terreno |
| TD2 | Região | desenhada em posição fixa a partir do abrigo, com ajuste ao terreno | garante "do abrigo se vê a torre" em qualquer semente; a colocação procedural fica para as doze famílias do M3 |
| TD3 | Modelo e animação das entidades | formato do Blockbench para geometria e animação, com biblioteca de animação; sem biblioteca, modelo Java e um interpretador de quadros-chaves | o AGENTS.md pede fonte editável também para animação. A disponibilidade da biblioteca para NeoForge 21.1.268 não foi verificada e é o primeiro ponto a provar. |
| TD4 | Pegadas | marcas temporárias no piso, sem colisão, colocadas dentro do raio dos braseiros acesos; a lanterna amplia o raio | é uma regra espacial, testável no servidor, e combina com o aspecto de carimbo das pranchas |
| TD5 | Origem da lança | ferro sepulcral encontrado na região e lança fabricada no abrigo | o abrigo já tem mesa de trabalho; mantém o ciclo "explorar, voltar, fabricar" |

## 8. Riscos

1. **Construir sobre uma base nunca vista em tela.** Tudo o que o M1 cria depende de renderização
   (chefe, lanterna, pegadas). Abrir o cliente custa pouco e deve vir antes do chefe.
2. **Pipeline de entidade animada.** É o caminho crítico: chefe, alma e encontros dependem dele.
   Se falhar, arrasta três tarefas.
3. **Legibilidade depende de alguém jogar.** Se a verificação jogada for rara, o aceite trava na
   tarefa do chefe. Precisa de um acordo de disponibilidade.
4. **Escopo inflado pelas propostas do catálogo.** Três encontros e duas fases são propostas. Se
   entrarem todas, o M1 deixa de ser "uma aventura menor" (AGENTS.md, critério 5).
5. **Terreno.** O entorno do abrigo hoje depende da semente; no mundo de teste ele ficou sobre um
   pilar na costa de um mar congelado. A região desenhada precisa se encaixar em qualquer semente.
6. **Auto-revisão.** Sem revisor independente, cresce o risco de defeito de interação ou de visual
   não visto. Compensações: critério observável escrito antes de implementar, testes com julgamento
   próprio (como `Checks.java`) e verificação jogada.
7. **Custo.** A T1, o menor pedaço do M1, levou duas rodadas e 17 execuções da bateria. Pela
   estimativa do CLI anotada na ficha, as duas rodadas somaram cerca de US$ 90 (estimativa local
   sobre chave do plano; a cota real não é observável). O restante tem quatro subsistemas que o
   projeto nunca construiu. Não há base para estimar; fica o registro para planejamento.

## 9. Proposta de decomposição

Ordem escolhida para tirar o risco da frente: primeiro a linha de base e a tela, depois as
ferramentas de produção com as peças mais simples (estrutura, item, entidade passiva), e só então
o chefe. Tamanho e risco são julgamento, não medida.

| Tarefa | Entrega | Resolve | Depende de | Tamanho / risco |
|---|---|---|---|---|
| T2 · Linha de base | Git com a `0.1.1` marcada; cliente aberto com o mod e travessia conferida em tela; README, DESIGN e BRIEFING corrigidos | D1, D2, B1 | R8, R9 | pequeno / baixo |
| T3 · Estrada do Limiar | estrada do abrigo à grade, abrigo de coveiro, marco funerário, túmulo rachado com escada lateral; túmulo do Overworld se aprovado | A8, A9, A1 (exterior) | T2, R1, R4 | médio / médio |
| T4 · Casca da Necrópole | torre, muralha, grade, interior, pátio, braseiros; alma caminhante | A1, A4 | T3 | médio / médio |
| T5 · Ferro Sepulcral e Lança | minério, item, lança, receita | A6, A7 | T3 | pequeno / baixo |
| T6 · Cão da Pira | fonte editável, animações, combate, pegadas, conquista do mundo | A2, A3, A11 | T4, T5, R2, R3, R6 | grande / alto |
| T7 · Lanterna de Vigília | item, revelação, reivindicação da recompensa, grade aberta, a alma atravessa | A5, A11 | T6, R5 | médio / médio |
| T8 · Fechamento do M1 | bateria ponta a ponta, partida jogada completa, revisão do marco | B2, B3, B4, B5 | T7 | médio / médio |

Esboço de aceite. O critério definitivo é registrado ao abrir cada tarefa.

- **T2:** o commit marcado corresponde ao JAR com o hash registrado; captura da Pira de Retorno
  com a chama sem fundo opaco; a dica de mão vazia visível; ida e volta feitas por um jogador real;
  os três documentos coerentes com o `AGENTS.md`.
- **T3:** da porta do abrigo, a torre e a fila de lápides estão visíveis; o marco aponta para a
  torre; a escada do túmulo rachado conduz para dentro da muralha; nada flutua nem afunda em três
  sementes; o reinício preserva tudo.
- **T4:** percurso a pé do abrigo ao pátio em sobrevivência, sem cavar; a grade frontal impede a
  passagem; a alma anda até a grade e para; com a conquista simulada por comando, ela atravessa e a
  grade abre.
- **T5:** ferro sepulcral encontrado em quantidade útil em três sementes; a lança atinge dois alvos
  alinhados e não um terceiro fora da linha; durabilidade e reinício conferidos.
- **T6:** antecipação com sinal próprio antes de cada investida; investida em linha reta; colisão
  com a lápide causa atordoamento; quem sai da linha não é atingido; a morte do jogador reinicia a
  luta; a vitória grava a conquista do mundo e sobrevive ao reinício; a leitura do sinal confirmada
  em tela. Os tempos saem dos testes.
- **T7:** pegadas e inscrições invisíveis sem a lanterna e visíveis com ela na mão secundária;
  presente na vitória, quem chega depois e quem perdeu a lança conseguem obtê-la pelas regras
  definidas; reinício entre a vitória e a reivindicação.
- **T8:** uma partida completa em sobrevivência com evidência gravada; bateria ampliada, com a
  regressão do T1 verde.

## 10. Registro desta sessão

- **Tempo:** não medido.
- **Rodadas de correção:** não se aplicam.
- **Intervenções externas:** nenhuma.
- **Cota:** consumo não observável a partir desta sessão.

## 11. Atualizações

- **5/12/2026, sessão seguinte:** Git inicializado em `D:\Git\Helheim` (branch `main`). A linha de
  base `0.1.1` está no commit `e6df79a`, com a tag anotada `v0.1.1` e uma cópia do JAR aceito em
  `docs/entregas/M1-T1-evidencias/`. O remoto `origin` aponta para
  `https://github.com/GustavoFCoelho/HelHeim.git` e está configurado, mas nada foi enviado: o
  repositório remoto é público e o envio aguarda confirmação do responsável. A lacuna D1 está
  resolvida no repositório local. A conferência de que a tag reconstrói o JAR com o hash registrado
  ainda não foi feita (item T2.6 da checklist).
