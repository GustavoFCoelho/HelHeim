# M1 · Inventário de assets — o que precisa ser construído

- **Autor:** GLM 5.4
- **Data:** 6 de dezembro de 2026
- **Natureza:** levantamento. Nada foi construído, exportado ou integrado ao jogo. Não altera o
  escopo do marco nem abre tarefa.
- **Pedido do responsável (6/12/2026):** o mod terá um conjunto completo de assets novos, e a dimensão
  deve evitar ao máximo reaproveitar conteúdo do Minecraft. As pranchas do catálogo são ponto de
  partida, não limite.
- **Fontes:** `docs/M1-checklist.md`, `docs/M1-mapa-de-lacunas.md`, 22 pranchas do catálogo (as 12 do
  M1 e 10 da campanha, listadas na seção 12), o código e os recursos em `src/`, e quatro leituras da
  ponte do Blockbench, nenhuma delas alterando o editor.
- **Acompanhamento:** a checklist mantém o estado de cada item. Este documento diz o que existe e o
  que falta; as propostas daqui só passam a valer depois da decisão do responsável.

## 1. Resumo

- **Fontes editáveis existentes: nenhuma.** Não há um só `.bbmodel`, textura própria, item, entidade
  ou estrutura em arquivo. O JAR `0.1.1` tem um bloco, a Pira de Retorno, e ela usa o modelo e as
  texturas da fogueira das almas do Minecraft.
- **O inventário tem 76 entradas** em seis categorias: 7 criaturas, 14 famílias de blocos da dimensão,
  21 blocos com modelo próprio e adereços, 7 itens, 13 estruturas e 14 efeitos e sinais.
- **Reutilização do Minecraft hoje:** o abrigo inteiro, o visual da Pira, o terreno, os minérios do
  subsolo e o ambiente sonoro do bioma (seção 3).
- **Dá para começar sem esperar decisão:** paleta, famílias de blocos, a maioria dos adereços, a
  lança, o ferro sepulcral, a lanterna e a geometria da alma e do Cão (seção 8).
- **Espera decisão:** 27 entradas têm alguma parte que espera R1 a R7. Das decisões novas, N1 e N2
  foram decididas em 6/12/2026; N3 ainda trava duas entradas e N4 nenhuma (seção 9).

## 2. Como ler

- **Hoje** descreve o que existe no repositório. `nada` significa que não há arquivo algum.
- **Falta criar** usa cinco letras: **T** textura, **M** modelo editável, **A** animação, **E** estados
  ou variantes, **S** projeto em blocos (estrutura). **V** marca efeito ou partícula.
- **Referência** cita pranchas pelo código (`m1-07`, `03-1`); a seção 12 dá o arquivo de cada uma.
- **Arte de referência não é modelo editável.** Todas as pranchas são pinturas de pré-produção do
  Codex. Nenhuma delas vira asset sem passar pelo Blockbench.
- *Nomes em itálico são propostas minhas.* Os demais vêm do `DESIGN.md` ou do catálogo.
- **Negrito** em "Depende de" é decisão do responsável (seção 9). "TD3" é a decisão técnica da
  animação, ainda por provar.

## 3. Ponto de partida: o que existe e o que é vanilla

| Elemento | Hoje | Evidência |
|---|---|---|
| Pira de Retorno | bloco próprio, sem item e sem textura; o modelo herda `minecraft:block/soul_campfire` | `assets/helheim/models/block/return_brazier.json` |
| Abrigo de chegada | salão de 11 × 11 erguido em código, só com blocos do Minecraft: tijolos de pedra, ardósia polida, tijolos e lajes de ardósia, barras de ferro, lampiões, barril, mesa de trabalho, cerca de carvalho escuro | `world/ShelterStructure.java` |
| Terreno | pedra, ardósia, cascalho, tufo, calcita, bloco de neve, terra de almas, gelo empacotado e água; minérios do jogo no subsolo (carvão, ferro, ouro, redstone, diamante, lápis); fogo de almas em manchas | `worldgen/noise_settings/helheim.json`, `worldgen/biome/threshold.json` |
| Ambiente | céu `#7D8FB3`, névoa `#AAB8CC`, água `#2B5F8A`; efeitos visuais `minecraft:overworld`; partícula `minecraft:ash`; som ambiente e música do vale de areia das almas | `dimension_type/helheim.json`, `biome/threshold.json` |
| Texturas, itens, entidades, receitas, conquistas, sons | nenhum arquivo | `src/main/resources/` |

Consequência para o M1: cada coisa que o jogador vê hoje, fora da chama azul, é material do
Minecraft. O inventário abaixo trata isso como trabalho a fazer, não como base a manter.

## 4. Direção de arte comum

Toda textura do conjunto deve conversar com as pranchas. Medi os tons classificando 1 de cada 4
pixels das 12 pranchas do M1 por faixa de cor; os limites das faixas são meus, então os valores servem
de matiz de referência, não de amostra final.

| Material | Tom médio | Do escuro ao claro | Onde aparece | Participação |
|---|---|---|---|---|
| Pedra cinza média | `#6B686C` | `#555256` a `#8C898D` | muralhas, lápides, lajes | 22,8% |
| Carvão | `#2D2A2C` | `#1D1C1D` a `#373436` | corpo do Cão, ferro, sombras | 8,5% |
| Céu pálido | `#A5B5C8` | `#9BA3B2` a `#B9CAD9` | céu e névoa | 6,9% |
| Pedra clara | `#BAB2B2` | `#ACA4A4` a `#CBC6C8` | lajes iluminadas, calcário | 4,6% |
| Pátina verde-azul | `#6391A2` | `#47737E` a `#7FAABD` | cobre oxidado, estandartes, telhas | 3,4% |
| Madeira escura | `#5D4133` | `#473025` a `#6D4E3C` | abrigo, torre, arcos, cabo da lança | 2,7% |
| Marfim | `#DECCC0` | `#D3C1B6` a `#F1DFCE` | linho, osso, crânio, velas | 2,6% |
| Bronze e cobre | `#9A694B` | `#85573C` a `#B77D52` | braseiros, lanterna, sino, anéis da lança | 1,1% |
| Branco de geada | `#E5EBE9` | — | neve, erva-de-geada, geada nas costelas | 0,8% |
| Fogo das almas | `#58DBE2` | `#3FD0D9` a `#68EDF0` | chamas, brasas dos ombros, pegadas, cristais | 0,4% |
| Oxblood | `#995534` | `#8A482D` a `#A85C39` | arbustos, bandeiras | 0,1% |

Regras que valem para todos os assets:

1. **A pedra é a base; o azul é raro.** O ciano aparece em menos de 1% das pranchas e é o que indica
   "isto é importante". Nada decorativo pode usar o ciano do fogo das almas.
2. **Silhueta antes de detalhe.** A direção do catálogo pede leitura no tamanho de uma miniatura. Em
   textura de 16 pixels, isso significa dois ou três tons por face e uma forma reconhecível.
3. **Nada de letras.** As inscrições são pictogramas (barco, fornalha, a mão com a pérola).
4. **Motivos repetidos nas pranchas:** cruz em relevo, coroa de louros, caveira, pano de barra
   rasgada. Eles dão unidade entre blocos, adereços e criaturas.
5. **O céu configurado no bioma (`#7D8FB3`) é mais escuro e mais azul do que o das pranchas.** A
   névoa (`#AAB8CC`) já está perto. Fica registrado para T2.8c e para F13.

## 5. Inventário por categoria

### A. Criaturas

Todas são entidades com modelo animado. Nenhuma tem arquivo, textura ou animação.

| # | Criatura | Onde aparece | Referência | Falta criar | Depende de |
|---|---|---|---|---|---|
| A01 | Cão da Pira, fase cinza | pátio das lápides; silhueta à espera no fim da galeria | `03-1`, `m1-07`, `m1-08`, `m1-03` | **M** esqueleto com pivôs: crânio, mandíbula, pescoço, tórax, coluna, quatro patas com garras, costelas, cauda segmentada com ponta de osso; **T** carvão, marfim, chamas dos ombros; **A** parada, antecipação, investida, impacto, atordoamento, recuperação, ceifa da cauda | TD3, só para a animação |
| A02 | Cão da Pira, visual da geada | depois da primeira colisão bem-sucedida | `m1-09`, `m1-10`, `m1-11` | **T** máscara trincada com luz ciano, geada nas costelas e na cauda; **A** muda, sopro, salto. O modelo é o de A01 | **R3** |
| A03 | Alma caminhante | espera junto à grade; atravessa depois da vitória | `m1-01`, `m1-12`, `02-0`, `02-1`, `03-14` | **M** figura envolta em linho, cabeça cúbica com dois olhos escuros, sem pernas; **T** linho; **A** espera, caminhada | TD3, só para a animação |
| A04 | Vultos de alma | flutuando sobre o pátio e o horizonte | `m1-07` a `m1-11`, `02-1`, `03-1`, `01` | **M** e **T** simples, **A** de flutuação; ou apenas uma partícula, em F12 | **N3** |
| A05 | Carpideira do Véu | claustro | `m1-04` | **M** sino de tecido marfim sem pernas, véu escuro; **T**; **A** inspirar, lamento em leque, queda | **R2** |
| A06 | Palmas do Ossário | galeria de ossos | `m1-05` | **M** mão de marfim com cinco dedos, punho com braçadeira de bronze; **T**; **A** agachar, salto horizontal, recompor | **R2** |
| A07 | Besouro do Incensário | nichos funerários | `m1-06` | **M** casco de bronze perfurado com cruz, seis patas; **T**; **A** abrir os élitros, soltar cinza, descansar | **R2** |

Notas:

- **A01 é o maior risco do marco.** As pranchas fixam quatro poses com clareza (focinho baixo e patas
  firmes, corpo esticado em linha, ombro contra a lápide, cauda rígida varrendo baixo). A caixa de
  colisão e a escala saem do modelo.
- **A03 é a criatura de prova.** É a mais simples e a primeira a passar pela ponte e pela animação.
- **A04 não está no `DESIGN.md` nem no briefing.** Aparece em oito pranchas como vida ambiente.

### B. Blocos da dimensão

Blocos cúbicos: uma textura de 16 × 16 por variante. Formas como escada, laje fina e muro reaproveitam
as texturas da família. As famílias em itálico têm nome proposto.

| # | Família | Blocos a criar | Onde aparece | Hoje, no lugar | Depende de |
|---|---|---|---|---|---|
| B01 | *Pedra do Limiar* | pedra, pedregulho, tijolos, tijolos trincados, tijolos talhados com cruz, tijolos com pátina, laje do caminho, laje desgastada | estrada, muralha, mausoléus, pátio, torre | tijolos de pedra no abrigo; pedra comum no terreno | — |
| B02 | *Lousa Sepulcral* | pedra escura, tijolos escuros, talhada com cruz, pilar com relevo | piso e paredes do interior, estela, pedestais de braseiro | ardósia e ardósia polida | — |
| B03 | *Calcário de Tumba* | bloco, tijolos, talhado com caveira | túmulo rachado | nada | — |
| B04 | Terreno base | pedra-do-limiar bruta, lousa profunda, cascalho de cinza, terra de almas | todo o subsolo e a superfície | pedra, ardósia, cascalho, tufo, calcita, terra de almas | — |
| B05 | Minério de Ferro Sepulcral | veio em pedra-do-limiar, veio em lousa profunda | subsolo da região; veio exposto na escada do túmulo rachado | nada | — |
| B06 | *Cipreste Negro* | tronco, tronco descascado, tábuas, porta, alçapão, cerca, escada, laje, viga | abrigo, torre sineira, arcos, arcada, postes, molduras de porta | cerca de carvalho escuro | — |
| B07 | *Telha de Bronze Oxidado* | telha, telha com cravo, laja fina, escada | telhado do abrigo, cobertura da torre | lajes e tijolos de ardósia | — |
| B08 | *Linho Fúnebre* | pano em camada fina, pano pendurado, mortalha drapejada | paredes do abrigo, sarcófagos, nichos, portais | nada | — |
| B09 | *Estandarte Fúnebre* | marfim, pátina e oxblood; liso e com cruz | colunas do claustro, arcos, postes da estrada | nada | — |
| B10 | Solos | cinza compacta, terra de almas; e a neve | terreno aberto | bloco de neve, terra de almas | — |
| B11 | *Gelo de Limiar* | gelo; a água continua do jogo com a cor do bioma | costa e rios congelados | gelo empacotado | — |
| B12 | Vegetação | erva-de-geada em duas alturas, restolho de cinza, arbusto de cobre, limo pendente | bordas das lápides, muros, estrada | nenhuma planta própria | — |
| B13 | *Cristal de Limiar* | cristal luminoso | fissura do túmulo rachado, veios no terreno | nada | — |
| B14 | Laje congelada | variante da laje do caminho | faixa deixada pelo sopro | nada | **R3** |

Notas:

- **Contagem:** cerca de 55 texturas de bloco cúbico se todas as famílias entrarem. É estimativa minha,
  a fechar em T3.5.
- **B04 é a família que mais muda a dimensão.** Trocar a pedra do terreno exige refazer o
  `noise_settings` com `tools/worldgen/make_noise_settings.py`; vale só para chunks novos.
- **B05 é o único bloco do M1 que o briefing e o `DESIGN.md` nomeiam.** O `03-8` o mostra como ferro
  escuro com pontos de cobre e pedaços de lápide embutidos.
- **Pranchas conceituais dos blocos:** uma por bloco, reunidas em `catalogo/BLOCOS.md`. Em 6/12/2026
  foram feitas 77: as famílias de blocos cúbicos já liberadas, de B01 a B13 menos B14, e 27 blocos com
  modelo próprio da categoria C. Formato e tom foram aprovados pelo responsável.

### C. Blocos com modelo próprio e adereços

São os blocos que não são cubos. Cada um precisa de um modelo editável no Blockbench, além da textura.

| # | Asset | Onde aparece | Referência | Hoje | Falta criar | Depende de |
|---|---|---|---|---|---|---|
| C01 | Pira de Retorno | fundo do abrigo | `m1-01`, `02-0` | o bloco existe, com o visual da fogueira das almas | **M** braseiro baixo de pedra; **T** chama animada e lenha; **E** acesa | — |
| C02 | *Braseiro do Limiar* | estrada, interior, pátio, portas dos mausoléus; taça no topo dos pilares | `m1-03`, `m1-07`, `m1-09`, `03-1`, `02-0` | nada | **M** cesto de cobre com faixa de pátina sobre a pedra; **T** cobre, pátina, chama; **E** aceso, taça, apagado | estado apagado: **R3** |
| C03 | Braseiro de convocação | centro do pátio | sem prancha própria | nada | **M** e **T**: variante maior de C02 | **R6** |
| C04 | *Grade da Necrópole* | portão frontal da muralha | `m1-01`, `m1-02`, `03-1`, `m1-12` | nada | **M** portão de ferro com arco e pontas de lança; **T** ferro; **E** fechada, aberta | — |
| C05 | Cerca de ferro e pilares do muro | dos lados do portão | `03-1`, `02-1`, `m1-12` | nada | **M** e **T** | — |
| C06 | Lápides | estrada e pátio; a de entalhe em forquilha é o marco da arena | `m1-02`, `m1-03`, `m1-07`, `m1-11`, `03-1`, `02-0` | nada | **M** laje com cruz, laje alta com entalhe, cruz de pedra, laje inclinada, laje baixa; **T** duas pedras; **E** trincada | forma baixa: **R3** |
| C07 | Marco funerário | bifurcação da estrada | `m1-02`, `03-11-1`, `03-9` | nada | **M** estela alta com sulco inclinado, relevo de caveira e nicho com chama; **T** lousa; **E** lisa, com inscrição | — |
| C08 | Lápide das duas rotas | além da grade | `m1-12`, `01` | nada | **M** marcador musgoso; **T** pictogramas de barco e fornalha; **E** oculta, revelada | — |
| C09 | *Sino do Limiar* | torre sineira | `m1-01`, `m1-02`, `03-1` | nada | **M** e **T**: sino de bronze pendurado | — |
| C10 | Relevo do ritual | túmulo do Overworld | `m1-01`, `02-0` | nada | **M** placa em relevo; **T** mão, pérola e chama | **R1** |
| C11 | Bacia de cinzas | túmulo do Overworld | `m1-01`, `02-0` | nada | **M** e **T**: tigela de bronze com cinza | **R1** |
| C12 | Sarcófago e efígie | mausoléus e interior | `m1-03`, `02-1` | nada | **M** e **T**: tumba de pedra com efígie envolta; variante com estátua | — |
| C13 | Nicho funerário | galeria de ossos e claustro | `m1-05`, `m1-06`, `m1-04` | nada | **M** e **T**: nicho embutido na parede; **E** vazio, com corpo, com velas | — |
| C14 | *Vela Fúnebre* | portas dos mausoléus, nichos, abrigo | `m1-04`, `m1-06`, `m1-03` | nada | **M** e **T**: vela de marfim, de uma a quatro | — |
| C15 | Coroa de louros e corda em rolo | paredes do claustro, portal do abrigo | `m1-04`, `m1-06`, `m1-02`, `02-1` | nada | **M** e **T** | — |
| C16 | Cruz de remate | topo de pilares e arcos | `m1-06`, `03-11-2`, `03-1` | nada | **M** e **T** | — |
| C17 | *Lampião de Ferro* | abrigo, claustro, postes da estrada | `m1-02`, `m1-04`, `01`, `03-11-1` | lampião do jogo no abrigo | **M** lampião pendurado e poste; **T** ferro e vidro quente | — |
| C18 | Mobiliário do abrigo de coveiro | abrigo | `m1-02`, `02-1`, `03-11-2` | barril, mesa de trabalho e cerca do jogo | **M** e **T**: bancada de trabalho, caixote, estrado, prateleira, pá, vaso | **R4**; a cama depende de **R7** |
| C19 | Janela com treliça | abrigo | `m1-02` | barras de ferro do jogo | **M** e **T** | **R4** |
| C20 | Plinto da recompensa | pátio, depois da vitória | `m1-12` | nada | **M** e **T**: pedra com louros e pano | **R5**, **R6** |
| C21 | Arco de procissão (peça) | estrada | `03-11-1`, `m1-02` | nada | **M** junta de madeira com bronze; monta com B06, B08 e C17 | **R4** |

Notas:

- **C02 é o adereço mais importante depois do Cão.** A antecipação da investida depende do círculo de
  luz dele: as pegadas só aparecem dentro desse círculo.
- **C06 e C02 são também peças de combate.** A lápide recebe o impacto e ganha um estado trincado; o
  braseiro se apaga na segunda fase.
- **C07 e C08 nascem com duas faces**, lisa e revelada, para a lanterna ter o que mostrar (T7.4).

### D. Itens

| # | Item | Onde aparece | Referência | Hoje | Falta criar | Depende de |
|---|---|---|---|---|---|---|
| D01 | Lança de Cortejo | na mão do jogador durante todo o M1 | `m1-04` a `m1-11`, `03-8` | nada | **T** ícone; **M** arma em primeira pessoa (cabo, anéis, ponta, fitas de linho) e em terceira pessoa | — |
| D02 | Lanterna de Vigília | mão secundária, depois da vitória | `03-9`, `m1-12` | nada | **T** ícone e chama; **M** lanterna na mão, em terceira pessoa e no chão | — |
| D03 | Ferro Sepulcral, matéria-prima | inventário e receita da lança | `03-8` | nada | **T** ícone | — |
| D04 | Ovos de invocação | aba criativa | sem prancha | nada | **T** um ícone por criatura | **R2** (quantas) |
| D05 | Ícones dos blocos não cúbicos | inventário | derivam da categoria C | nada | **T** ou **M**, um por bloco da categoria C | — |
| D06 | Ícones de conquista | aviso de conquista, se as conquistas do mundo aparecerem como avanços do jogo | sem prancha | nada | **T** um por conquista | **R5** |
| D07 | Ícone do mod | lista de mods do jogo | sem prancha | nada | **T** 64 × 64 | — |

Nota: o visual da lança e o da lanterna estão definidos pelas pranchas e não dependem de nenhuma
decisão. O que depende de decisão é como se obtém cada um.

### E. Estruturas

Estruturas não são modelos do Blockbench: são conjuntos de blocos, desenhados em texto e convertidos
em arquivo de estrutura (decisão técnica TD1). Entram aqui porque cada uma consome os blocos e os
adereços das categorias B e C, e é isso que define o que precisa existir antes dela.

| # | Estrutura | Onde aparece | Referência | Hoje | Falta criar | Depende de |
|---|---|---|---|---|---|---|
| E01 | Abrigo de coveiro | ponto de chegada | `m1-02`, `03-11-2`, `m1-01` | salão de pedra em código, com blocos do jogo | **S** planta em texto; consome B01, B06, B07, C01, C17, C18, C19 | **R4** |
| E02 | Estrada do Limiar | do abrigo à grade | `m1-02`, `01`, `02-1` | nada | **S** piso contínuo, lápides inclinadas, braseiros, postes | — |
| E03 | Marco funerário | bifurcação da estrada | `m1-02`, `03-11-1` | nada | **S** monta C07 sobre B01 e B02 | — |
| E04 | Túmulo rachado com escada lateral | antes da muralha | `m1-02`, `03-11-3` | nada | **S** câmara de B03 rachada, escada até dentro, veio de B05 à vista | — |
| E05 | Arco de procissão em ruínas | estrada | `03-11-1`, `m1-02` | nada | **S** fila de arcos com C21 | **R4** |
| E06 | Torre sineira | destino da visada da porta do abrigo | `m1-01`, `m1-02`, `03-1` | nada | **S** base de B01, corpo aberto de B06, cobertura de B07, C09 | — |
| E07 | Muralha e grade frontal | entrada da necrópole | `03-1`, `02-1` | nada | **S** muro de B01 com C04 e C05 | — |
| E08 | Interior: claustro, galeria de ossos, nichos | caminho da escada ao pátio | `m1-03` a `m1-06`, `02-1` | nada | **S** claustro com colunas talhadas e corredor de nichos; consome C12 a C16 | mobiliário dos encontros: **R2** |
| E09 | Mausoléus | interior e pátio | `m1-03`, `03-1` | nada | **S** duas variantes: com frontão e câmara quadrada | — |
| E10 | Pátio das lápides | arena do Cão | `m1-03`, `m1-07` a `m1-11` | nada | **S** arcada, lápides altas, braseiros fixos, túmulos baixos | faixa de gelo: **R3** |
| E11 | Túmulo do Overworld | ponto de partida | `m1-01`, `02-0` | nada | **S** tumba com C10, C11 e a fogueira das almas | **R1** |
| E12 | Ruínas de fundo | horizonte | `03-1`, `02-1`, `01` | nada | **S** arcadas e muros em silhueta | — |
| E13 | Ciprestes mortos | estrada e pátio | `m1-07`, `03-1` | nada | **S** árvores sem folhas feitas de B06 | — |

Nota: os marcos do horizonte de `m1-12` e `01` (mastros do rio e chaminés da forja) pertencem ao M2.
No M1 eles só aparecem como pictogramas em C08.

### F. Efeitos e sinais

| # | Efeito | Onde aparece | Referência | Hoje | Falta criar | Depende de |
|---|---|---|---|---|---|---|
| F01 | Pegadas do Cão | piso dentro da luz dos braseiros; reveladas de longe pela lanterna | `m1-03`, `m1-07`, `m1-09` | nada | **T** pegada com coxim largo e três ou quatro dedos | — |
| F02 | Impacto na lápide | investida interrompida | `m1-07`, `03-1` | nada | **V** lascas de pedra no ar; **E** lápide trincada em C06 | — |
| F03 | Atordoamento | depois do impacto | `m1-07`, `m1-09`, `03-1` | nada | **V** brasas de cinza em volta do crânio | — |
| F04 | Brasas dos ombros | sempre visíveis no Cão | todas as do Cão | nada | **T** chama animada presa ao modelo | TD3 |
| F05 | Sombra do salto | aviso do ponto de aterrissagem | `m1-11` | nada | **V** sombra no chão | **R3** |
| F06 | Sopro de geada | ataque da segunda fase | `m1-10` | nada | **V** vapor; **T** faixa de piso em B14 | **R3** |
| F07 | Muda de cinza | passagem de fase | `m1-09` | nada | **V** rajada de geada | **R3** |
| F08 | Braseiro apagado | um braseiro se apaga na muda | `m1-09`, `m1-10` | nada | **V** fio de fumaça; estado em C02 | **R3** |
| F09 | Nuvem de cinza | ataque do Besouro | `m1-06` | nada | **V** nuvem baixa e densa | **R2** |
| F10 | Anéis do lamento | ataque da Carpideira | `m1-04` | nada | **V** arcos translúcidos em leque | **R2** |
| F11 | Rastro da alma | chão por onde a alma passou | `03-14` | nada | **T** marca alongada de arrasto | — |
| F12 | Ambiente | dimensão inteira | todas | partícula `minecraft:ash` | **T** flocos de cinza próprios; vultos em A04 | **N3** |
| F13 | Céu, névoa e luz | dimensão inteira | todas | cores no bioma; efeitos `minecraft:overworld` | ajuste de cores; decisão sobre sol, nuvens e estrelas | — |
| F14 | Sinal da travessia | partida e chegada | `02-0` | partículas e som da fogueira do jogo | **V** chama que desce os degraus | proposta: não está na checklist |

Notas:

- **F01 é a evidência do marco.** Sem a pegada, a investida é invisível até o impacto.
- **F02 e F03 são a recompensa visual de ter lido o sinal.** Usam a textura da lápide e a do Cão.
- **F13 é o único item que já existe pela metade:** as cores estão no bioma, os efeitos ainda são os
  do Overworld.

## 6. Divergências entre as pranchas e leitura proposta

As pranchas não são coerentes entre si em seis pontos. São escolhas de desenho, portanto minhas, mas
ficam registradas aqui porque mudam o que será criado.

| Tema | O que as pranchas mostram | Leitura proposta |
|---|---|---|
| Cor da pegada | ciano luminoso no interior (`m1-03`, `m1-09`); marrom-escura na arena a céu aberto (`m1-07`) | uma única pegada ciano e luminosa, porque precisa ser legível também no escuro; conferir em tela em T6.9 |
| Ponta da lança | folha larga, cinza-clara (`m1-04` a `m1-11`); lâmina longa de ferro escuro com farpas (`03-8`) | folha larga, que é a silhueta das pranchas de jogo, na cor do ferro sepulcral |
| Portão | grade de ferro trabalhado com arco (`m1-01`, `m1-02`, `03-1`); palissada alta entre pilares com louros (`m1-12`) | o portão trabalhado, que é o que se vê de longe; os pilares com louros entram nele |
| Pedra do túmulo rachado | cinza como a necrópole (`m1-02`); calcário claro (`03-11-3`) | calcário claro, para a estrutura se distinguir à distância |
| Relevo na lápide | cruz em quase todas as pranchas; cravo circular em `m1-12` | cruz nas lápides; cravo só no plinto da recompensa |
| Telhado do abrigo | tábuas escuras (`m1-02`); telhas de bronze oxidado (`03-11-2`) | telhas de bronze oxidado, no mesmo tom de pátina da torre |

## 7. Forma das fontes editáveis

O que conferi na ponte nesta sessão, só por leitura:

- **Editor:** Blockbench 5.2.4, aberto desde 10:52 de 6/12, sem projeto aberto.
- **Ponte:** plugin v1.6.1 em `%LOCALAPPDATA%\BlockbenchMCP\mcp.js`, no ar em
  `http://127.0.0.1:3000/bb-mcp`, com 90 ferramentas. As quatro desabilitadas na sua configuração
  (`risky_eval`, `trigger_action`, `emulate_clicks`, `fill_dialog`) não constam da lista.
- **Exportadores registrados: 16.** Os que interessam: projeto do Blockbench (`.bbmodel`), modelo de
  bloco e item Java, três formatos de geometria Bedrock, classe Java, e GLTF, OBJ, FBX, Collada e STL
  para o Blender.
- **Não há exportador GeckoLib instalado.** O projeto irmão `D:\Git\Arcane-mod` declara GeckoLib 5.5.2
  no artefato `geckolib-neoforge-26.1.2`, que não é o Minecraft 1.21.1, e o cache do Gradle não tem
  nenhuma outra versão. A decisão técnica TD3 continua por provar.

Caminho proposto para cada tipo de asset:

| Tipo | Fonte editável | Observação |
|---|---|---|
| Bloco cúbico (B) | um projeto `.bbmodel` por família, formato livre, de onde saem os PNG | a textura é o asset; o projeto guarda a paleta e a prévia |
| Bloco não cúbico e item com modelo (C, D) | projeto no formato *Java Block/Item Model* | exporta o JSON de modelo |
| Criatura (A) | geometria e pivôs no formato Bedrock, que é o que uma biblioteca de animação lê | a animação espera a prova de TD3 |
| Estrutura (E) | não passa pelo Blockbench | texto e arquivo de estrutura, conforme TD1 |
| Efeito e sinal (F) | texturas soltas | as regras de quando aparecem são código |

Pasta proposta para as fontes: `assets/blockbench/<categoria>/`. Os arquivos prontos para o jogo só
entram em `src/main/resources/` na integração.

**Atualização de 6/12/2026:** a ponte está provada operação por operação (T4.2) e as oito primeiras
fontes, as da Pedra do Limiar, estão criadas em `assets/blockbench/blocos/`. O encadeamento, a prova
e as regras da ponte estão em `docs/M1-fontes-editaveis.md`. A pasta real é
`assets/blockbench/blocos/`, com as capturas em `assets/blockbench/previas/`.

## 8. Ordem de criação e o que está liberado

Ordem por dependência. O que está em "liberado" não espera nenhuma decisão sua.

| Passo | O que | Entradas | Situação |
|---|---|---|---|
| 1 | Paleta (seção 4) e prova da ponte, operação por operação (T4.2) | — | liberado; é a primeira coisa a fazer |
| 2 | Famílias de blocos | B01, B02, B03, B06, B07, B08, B09, B12 | liberado |
| 3 | Adereços | C01, C02 (aceso), C04, C05, C06 (menos a forma baixa), C07, C08, C09, C12 a C17 | liberado; precisa do passo 2 |
| 4 | Itens | D01, D02, D03, D07 | liberado |
| 5 | Ferro sepulcral e terreno | B05; depois B04, B10, B11, B13 | liberado (N1 e N2 decididas em 6/12/2026) |
| 6 | Alma | A03 | geometria e textura liberadas; animação espera TD3 |
| 7 | Cão de cinza | A01, F01, F04 | geometria, textura e pivôs liberados; animação espera TD3 |
| 8 | Abrigo de coveiro | C18, C19, C21, E01, E05 | espera R4 (e R7 para a cama) |
| 9 | Túmulo do Overworld | C10, C11, E11 | espera R1 |
| 10 | Convocação e recompensa | C03, C20, D06 | espera R6 e R5 |
| 11 | Geada | A02, B14, F05 a F08, e os estados de C02 e C06 | espera R3 |
| 12 | Encontros | A05 a A07, F09, F10, D04 | espera R2 |

As estruturas de E02 a E13 não têm passo próprio porque são montagem do que vem antes; a ordem delas
é a da checklist (T3 e T4).

## 9. Decisões e a parte da criação que cada uma afeta

### 9.1 Decisões já abertas no mapa

As recomendações seguem as do mapa e continuam propostas até você decidir.

| # | Decisão | Entradas que esperam | A parte da criação que ela afeta | Precisa de resposta até |
|---|---|---|---|---|
| R1 | O túmulo do Overworld entra no M1? | C10, C11, E11 | só estas três; mais nada espera | meio da T3 |
| R2 | Quantos encontros intermediários? | A05, A06, A07, F09, F10, D04; mobiliário em E08 | quais criaturas são feitas. Com um encontro (proposta), só A06 e a parte dela em E08 | fim da T4 |
| R3 | O Cão tem uma ou duas fases? | A02, B14, F05 a F08; estado apagado de C02; forma baixa de C06; faixa de gelo em E10 | o Cão de cinza (A01) é criado por inteiro. A geada é uma segunda textura, três animações e um estado a mais no braseiro | fim da T4 |
| R4 | O abrigo de chegada e o abrigo de coveiro são o mesmo lugar? | C18, C19, C21, E01, E05 | define se o abrigo de madeira substitui o salão de pedra atual e se o arco de procissão entra | início da T3 |
| R5 | Lanterna e lança: únicas ou readquiríveis? | C20, D06 | a forma de reivindicar; se há ícone de conquista | fim da T5 |
| R6 | Como a luta começa e reinicia? | C03, C20 | se a convocação é num braseiro central, C03 entra e o plinto deixa de ser o ponto de reivindicação | fim da T5 |
| R7 | Pode fixar renascimento em Helheim com cama? | C18 | só a peça da cama no mobiliário | início da T3 |

### 9.2 Decisões novas que o inventário levanta

Todas mudam o tamanho do M1 ou o que a dimensão contém, por isso são suas.

> **Atualização de 6/12/2026:** N1 e N2 decididas pelo responsável, seguindo a recomendação. N1 =
> opção (b): o percurso, mais o terreno base, o gelo, os cristais e as ruínas de fundo. N2 = neve,
> água, fogueira das almas, pérola do End e escudo. N3 e N4 continuam propostas.

| # | Decisão | Opções | Entradas que esperam | Recomendação (proposta) | Precisa de resposta até |
|---|---|---|---|---|---|
| N1 | Até onde vai o conjunto próprio no M1? | (a) só o que o jogador vê no percurso; (b) mais o terreno base, o gelo, os cristais e as ruínas de fundo; (c) tudo, com minérios próprios além do ferro sepulcral | B04, B11, B13, E12 | (b). O terreno é o que mais denuncia reutilização: pedra e ardósia comuns aparecem em qualquer encosta | antes de T3.5 |
| N2 | Que reutilizações do Minecraft são admitidas? | uma lista curta, ou nenhuma | B10, B11, E11 | neve, água, fogueira das almas, pérola do End e escudo. A fogueira das almas é o próprio ritual; trocá-la muda a travessia já aceita na T1 | antes de T3.5 |
| N3 | Vultos de alma e flocos de cinza próprios entram no M1? | não; só a partícula; vulto como criatura | A04, F12 | só a partícula; o vulto como criatura fica para depois | antes da T6 |
| N4 | Os minérios do Minecraft continuam no subsolo de Helheim? | manter; retirar | nenhuma entrada nova; muda a geração do bioma | retirar no M1: o ferro sepulcral passa a ser o motivo para minerar lá | antes da T5 |

## 10. O que a checklist ainda não cobre

Não alterei a checklist. Estes nove pontos surgiram do inventário e hoje não têm item próprio:

1. **Visual próprio da Pira de Retorno** (C01): nenhum item do checklist a substitui.
2. **Criação das famílias de blocos** (B01 a B13): T3.5 apenas fixa a paleta.
3. **Terreno base próprio e minérios** (B04, N4): refazer o `noise_settings`.
4. **Ambiente da dimensão** (F12, F13): céu, efeitos e partícula própria.
5. **Adereços com modelo próprio** (C06, C12 a C16): T3.7, T3.8 e T4.6 a T4.8 falam em "estrutura em
   arquivo", sem separar os blocos que precisam de modelo.
6. **Lápide trincada e lascas de impacto** (F02).
7. **Rastro da alma** (F11): T7.3 fala em "trilhas", sem listar a textura.
8. **Ícones auxiliares** (D04, D05, D07): ovos de invocação, blocos não cúbicos e o ícone do mod.
9. **Cama no abrigo** (R7, em C18).

Fora deste inventário, por não serem visuais: som ambiente, música e sons de ataque e de bloco. Hoje
são todos do jogo. Se a regra de evitar o vanilla valer também para o áudio, é preciso um inventário de
sons separado.

## 11. Registro desta sessão

- **Tempo:** não medido.
- **Rodadas de correção:** não se aplicam; nada foi construído.
- **Intervenções:** o responsável limitou a sessão ao levantamento. Na sessão anterior, interrompeu o
  controle da interface com o Esc.
- **Cota:** consumo não observável a partir desta sessão.
- **Executado:** leitura do repositório, das 22 pranchas e das configurações; medição da paleta sobre as
  pranchas; quatro chamadas de leitura à ponte do Blockbench. A última, `get_project_info`, devolveu
  erro porque não há projeto aberto, que é a resposta esperada.
- **Ponte nesta sessão:** as ferramentas dela não carregaram. No Claude Code a ponte está registrada
  só para `D:/Git/Arcane-mod` e para um projeto de rascunho, não para Helheim. Acessei o endereço
  diretamente, apenas para leitura. Para a sessão de criação, preciso registrar a ponte para este
  projeto.
- **Modelos antigos no Blockbench:** os quatro backups de 23/11 (`pyre_prowler`, `cinder_wisp`,
  `ember_serpent`, `ember_sentinel`) são de `D:\Git\Arcane-mod`, onde esses nomes são criaturas com
  efeitos próprios. O backup `cristal` de 4/12 é um cubo branco de teste. Nenhum é fonte do Helheim.

Limitações:

- A paleta foi medida sobre pinturas, com faixas de cor definidas por mim; orienta o matiz, não
  substitui conferir a textura pronta em tela.
- A contagem de texturas por família é estimativa.
- Examinei 22 das 38 pranchas. As 16 restantes são de outros marcos.

## 12. Pranchas consultadas

| Código | Arquivo em `catalogo/artes/` | O que fixa para o M1 |
|---|---|---|
| `m1-01` | `m1-01-travessia.png` | relevo do ritual, bacia de cinzas, interior do abrigo, Pira de Retorno, lápides inclinadas, torre, grade, alma |
| `m1-02` | `m1-02-estrada.png` | abrigo de coveiro por dentro, marco funerário, túmulo rachado, estrada, braseiros |
| `m1-03` | `m1-03-mausoleus.png` | interior dos mausoléus, sarcófago com efígie, pegadas ciano, porta baixa, arcada do pátio, lápide com entalhe |
| `m1-04` | `m1-04-carpideira.png` | Carpideira; claustro, colunas com cruz, estandartes, nichos, velas |
| `m1-05` | `m1-05-palmas.png` | Palmas do Ossário; corredor de nichos, braseiro de cesto |
| `m1-06` | `m1-06-besouro.png` | Besouro; nichos com corpo e velas, coroa de louros |
| `m1-07` | `m1-07-investida.png` | antecipação, investida em linha, impacto na lápide, pegadas, arena |
| `m1-08` | `m1-08-ceifa.png` | ceifa da cauda; anatomia do Cão em close |
| `m1-09` | `m1-09-muda.png` | visual da geada, braseiro apagado |
| `m1-10` | `m1-10-sopro.png` | sopro de geada, faixa de piso gelado |
| `m1-11` | `m1-11-salto.png` | salto, sombra de aterrissagem, lápide baixa |
| `m1-12` | `m1-12-lanterna.png` | Lanterna de Vigília, plinto da recompensa, alma atravessando, lápide com pictogramas |
| `02-0` | `02-0-travessia.png` | relevo, bacia, travessia, abrigo, cruzes de pedra, torre, grade |
| `02-1` | `02-1-necropole.png` | abrigo, grade, torre, interior com efígie, arena, lampião |
| `03-1` | `03-1-necropole.png` | folha do Cão em três poses; necrópole de frente, com mausoléus e lápides |
| `03-8` | `03-8-armas.png` | minério de ferro sepulcral e Lança de Cortejo |
| `03-9` | `03-9-ferramentas.png` | Lanterna de Vigília; inscrição revelada numa estela |
| `03-11-1` | `03-11-1-orientacao.png` | marco funerário, arcos de procissão, torre sineira |
| `03-11-2` | `03-11-2-apoio.png` | abrigo de coveiro |
| `03-11-3` | `03-11-3-descoberta.png` | túmulo rachado |
| `03-14` | `03-14-almas.png` | alma junto à grade |
| `01` | `01-saida-da-necropole.png` | horizonte das duas rotas; postes, estandartes, arbustos |
