# Helheim · Pranchas conceituais de blocos do M1

- **Autor:** GLM 5.4
- **Início:** 6 de dezembro de 2026
- **Ferramenta:** MCP `codebit_images` (`edit_image`, provedor `codex`, modelo `gpt-image`), 1536 × 1024,
  PNG, sempre com pranchas do catálogo como referência visual.
- **Natureza:** propostas visuais. Nenhum bloco foi modelado. Cada prancha espera a aprovação do
  responsável antes de virar textura no Blockbench.
- **Origem:** a categoria B de `docs/M1-inventario-de-assets.md`. Os nomes dos blocos são propostas.
- **Arquivos:** `catalogo/artes/blocos/`, cerca de 2,4 MB por prancha.

## Formato da prancha

Cada bloco tem uma prancha própria, sem texto, sobre papel cinza-quente, em três vistas:

1. **À esquerda,** o bloco isolado em três quartos, com a face de cima e duas laterais grandes o
   bastante para ler como textura.
2. **Em cima à direita,** uma elevação reta de parede feita com o bloco, para mostrar a repetição do
   padrão e as juntas.
3. **Embaixo à direita,** uma vinheta em primeira pessoa do bloco no lugar onde aparece na aventura.

A direção de arte é a do catálogo: guache com marca de formão quadrado, detalhes na escala do bloco,
sem letras. O gerador manteve todos os prompts como enviados (`promptKept: true` nas 15 pranchas).

## Estado

| Família | Blocos no inventário | Com prancha | Sem prancha |
|---|---|---|---|
| B01 · Pedra do Limiar | 8 | 8 | — |
| B02 · Lousa Sepulcral | 4 | 4 | — |
| B03 · Calcário de Tumba | 3 | 3 | — |
| B05 · Minério de Ferro Sepulcral | 2 | 2 | — |
| B06 · Cipreste Negro | 9 | 9 | — |
| B07 · Telha de Bronze Oxidado | 4 | 4 | — |
| B08 · Linho Fúnebre | 3 | 3 | — |
| B09 · Estandarte Fúnebre | 6 | 6 | — |
| B12 · Vegetação | 5 | 5 | — |
| B04, B10, B11, B13 | 8 | 0 | 8 |
| B14 · Laje congelada | 1 | 0 | 1 |

As nove famílias de blocos cúbicos que não dependem de decisão estão completas. B04, B10, B11 e B13
esperam as decisões N1 e N2; B14 espera R3. Os blocos com modelo próprio (categoria C do inventário)
seguem adiante, no mesmo formato.

## B01 · Pedra do Limiar

A pedra cinza média da necrópole: estrada, muralha, mausoléus, pátio e torre.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Pedra do Limiar | [b01-01](artes/blocos/b01-01-pedra-do-limiar.png) | taludes e alicerces junto à estrada |
| Pedregulho do Limiar | [b01-02](artes/blocos/b01-02-pedregulho-do-limiar.png) | sapatas dos muros, entulho |
| Tijolos do Limiar | [b01-03](artes/blocos/b01-03-tijolos-do-limiar.png) | muralha, torre, mausoléus |
| Tijolos do Limiar trincados | [b01-04](artes/blocos/b01-04-tijolos-trincados-do-limiar.png) | trechos em ruína |
| Tijolos do Limiar talhados | [b01-05](artes/blocos/b01-05-tijolos-talhados-do-limiar.png) | pilares do portão, colunas |
| Tijolos do Limiar com pátina | [b01-06](artes/blocos/b01-06-tijolos-com-patina-do-limiar.png) | muros velhos e úmidos |
| Laje do Caminho | [b01-07](artes/blocos/b01-07-laje-do-caminho.png) | piso da estrada |
| Laje do Caminho desgastada | [b01-08](artes/blocos/b01-08-laje-do-caminho-desgastada.png) | trechos gastos da estrada |

## B02 · Lousa Sepulcral

A pedra escura azulada do interior: piso e paredes, estela e pedestais de braseiro.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Lousa Sepulcral | [b02-01](artes/blocos/b02-01-lousa-sepulcral.png) | piso e base das paredes do interior |
| Tijolos de Lousa | [b02-02](artes/blocos/b02-02-tijolos-de-lousa.png) | paredes da galeria de ossos |
| Lousa talhada | [b02-03](artes/blocos/b02-03-lousa-talhada.png) | pedestais de braseiro |
| Pilar de Lousa | [b02-04](artes/blocos/b02-04-pilar-de-lousa.png) | pedestais e colunas do claustro |

## B03 · Calcário de Tumba

A pedra clara que faz o túmulo rachado se distinguir à distância.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Calcário de Tumba | [b03-01](artes/blocos/b03-01-calcario-de-tumba.png) | paredes do túmulo rachado |
| Tijolos de Calcário | [b03-02](artes/blocos/b03-02-tijolos-de-calcario.png) | alvenaria do túmulo |
| Calcário talhado | [b03-03](artes/blocos/b03-03-calcario-talhado.png) | verga sobre a porta do túmulo |

## B05 · Minério de Ferro Sepulcral

O único minério do M1. O `03-8` o mostra como ferro escuro com pontos de cobre e pedaços de lápide
embutidos.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Ferro Sepulcral em Pedra do Limiar | [b05-01](artes/blocos/b05-01-ferro-sepulcral-em-pedra.png) | veio exposto na escada do túmulo rachado |
| Ferro Sepulcral em Lousa | [b05-02](artes/blocos/b05-02-ferro-sepulcral-em-lousa.png) | veios profundos |

O bloco que hospeda o veio profundo depende de N1. A prancha usa a Lousa Sepulcral no lugar.

## B06 · Cipreste Negro

A madeira escura do abrigo, da torre sineira, dos arcos e das molduras.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Tronco de Cipreste Negro | [b06-01](artes/blocos/b06-01-tronco-de-cipreste-negro.png) | troncos dos ciprestes mortos |
| Tronco descascado de Cipreste Negro | [b06-02](artes/blocos/b06-02-tronco-descascado-de-cipreste-negro.png) | armação da torre |
| Tábuas de Cipreste Negro | [b06-03](artes/blocos/b06-03-tabuas-de-cipreste-negro.png) | paredes e móveis do abrigo |
| Porta de Cipreste Negro | [b06-04](artes/blocos/b06-04-porta-de-cipreste-negro.png) | porta do abrigo |
| Alçapão de Cipreste Negro | [b06-05](artes/blocos/b06-05-alsapao-de-cipreste-negro.png) | soalho do abrigo |
| Cerca de Cipreste Negro | [b06-06](artes/blocos/b06-06-cerca-de-cipreste-negro.png) | bordas da estrada |
| Escada de Cipreste Negro | [b06-07](artes/blocos/b06-07-escada-de-cipreste-negro.png) | escada da torre |
| Laje de Cipreste Negro | [b06-08](artes/blocos/b06-08-laje-de-cipreste-negro.png) | soalho e beirais |
| Viga de Cipreste Negro | [b06-09](artes/blocos/b06-09-viga-de-cipreste-negro.png) | armação da torre e dos arcos |

## B07 · Telha de Bronze Oxidado

A cobertura no tom de pátina da torre e do abrigo.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Telha de Bronze Oxidado | [b07-01](artes/blocos/b07-01-telha-de-bronze-oxidado.png) | cobertura da torre |
| Telha de Bronze com cravo | [b07-02](artes/blocos/b07-02-telha-de-bronze-com-cravo.png) | telhado do abrigo, cumeeiras |
| Laja de Bronze Oxidado | [b07-03](artes/blocos/b07-03-laja-de-bronze-oxidado.png) | beirais |
| Escada de Bronze Oxidado | [b07-04](artes/blocos/b07-04-escada-de-bronze-oxidado.png) | beirais em degraus |

## B08 · Linho Fúnebre

O tecido marfim das pranchas.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Pano de Linho | [b08-01](artes/blocos/b08-01-pano-de-linho.png) | passadeiras no interior |
| Pano de Linho pendurado | [b08-02](artes/blocos/b08-02-pano-de-linho-pendurado.png) | paredes do abrigo e do claustro |
| Mortalha drapejada | [b08-03](artes/blocos/b08-03-mortalha-drapejada.png) | sarcófagos |

## B09 · Estandarte Fúnebre

Três cores, lisos e com cruz.

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Estandarte marfim, liso | [b09-01](artes/blocos/b09-01-estandarte-marfim-liso.png) | claustro |
| Estandarte marfim, com cruz | [b09-02](artes/blocos/b09-02-estandarte-marfim-com-cruz.png) | claustro |
| Estandarte de pátina, liso | [b09-03](artes/blocos/b09-03-estandarte-de-patina-liso.png) | arcos de procissão |
| Estandarte de pátina, com cruz | [b09-04](artes/blocos/b09-04-estandarte-de-patina-com-cruz.png) | arcos de procissão |
| Estandarte oxblood, liso | [b09-05](artes/blocos/b09-05-estandarte-oxblood-liso.png) | postes da estrada |
| Estandarte oxblood, com cruz | [b09-06](artes/blocos/b09-06-estandarte-oxblood-com-cruz.png) | postes da estrada |

## B12 · Vegetação

| Bloco | Prancha | Onde aparece |
|---|---|---|
| Erva-de-geada alta | [b12-01](artes/blocos/b12-01-erva-de-geada-alta.png) | pé das lápides e dos muros |
| Erva-de-geada baixa | [b12-02](artes/blocos/b12-02-erva-de-geada-baixa.png) | bordas dos muros |
| Restolho de cinza | [b12-03](artes/blocos/b12-03-restolho-de-cinza.png) | bordas da estrada |
| Arbusto de cobre | [b12-04](artes/blocos/b12-04-arbusto-de-cobre.png) | além da grade |
| Limo pendente | [b12-05](artes/blocos/b12-05-limo-pendente.png) | galhos dos ciprestes |

## Minha leitura

Conferi cada prancha contra o formato e contra a direção do catálogo.

**As 15 primeiras (B01 a B03).**

- **Formato:** as 15 têm as três vistas, sem texto.
- **Coerência:** as oito da Pedra do Limiar parecem vir da mesma pedra; a Lousa é visivelmente mais
  escura; o Calcário, mais claro. As três famílias se distinguem em miniatura.
- **Pilar de Lousa:** as faixas de louros saíram em marfim, mais claras que a pedra. Gosto do
  resultado, mas é uma escolha do gerador, não do prompt.
- **Calcário talhado:** o crânio do bloco isolado saiu mais caricato (olhos redondos com brilho) do que
  o da verga. Se incomodar, refaço.
- **Laje do Caminho desgastada:** veio com neve assentada nas faces. Em jogo, neve no topo do bloco
  conflita com a camada de neve do terreno; fica para decidir na modelagem.
- **Pedra do Limiar:** a face tem um motivo em degraus bem marcado, mais gráfico do que pedra bruta.
  Pode suavizar na textura.

**As 29 seguintes (B05 a B12).**

- **Formato:** as 29 têm as três vistas, sem texto.
- **Blocos que não são cubos** (porta, alçapão, cerca, escada, laje, viga, estandartes, panos e
  plantas): a vista da esquerda mostra a forma, e a vista de repetição é a que faz sentido para cada
  um (escada em degraus, corrimão de cerca, fileira de portas, moita de plantas).
- **Madeira:** as nove pranchas de Cipreste Negro parecem vir da mesma árvore. A viga veio com as
  pontas com anéis, o que a distingue das tábuas.
- **Ferro Sepulcral:** as lápides embutidas no veio ficaram grandes. É o que mais identifica o
  minério à distância, e combina com o `03-8`.
- **Estandartes:** a cruz tecida tem as pontas alargadas, como a dos tijolos talhados. Na pátina e no
  oxblood ela é marfim; no marfim, castanho.
- **Vegetação:** as plantas aparecem crescendo sobre um bloco de terra com neve, que é só contexto
  da prancha. O bloco de solo próprio é B10 e ainda espera decisão.

## Como as pranchas foram pedidas

Todo prompt tem uma parte fixa e três trechos que mudam de bloco para bloco. O gerador não alterou
nenhum prompt.

**Direção comum** (a mesma do `PROMPTS.md`, em todos os prompts):

> Helheim, original visual development for a Minecraft Java underworld expansion. Art direction: hand-painted gouache, square-chisel brush marks, readable block-scale construction. Restrained frost cyan and oxidised teal, dark iron, old ivory, rust bronze; luminous blue soul fire is precious. Enough soft grey daylight and warm/cool separation for exceptional readability at thumbnail size. No text, type, numbers, labels, UI, logos or watermark.

**Papel das referências**, em uma frase depois da direção comum: a primeira imagem é sempre o layout
da prancha (e, quando indicado na tabela, também o bloco ou o motivo); as demais são "design and
palette reference". Todas terminam com "Paint an entirely NEW image."

**Modelo fixo** (a primeira prancha traz "laid out on" antes de "plain"; nas talhadas, "the relief" ou
"the carving" ocupam o lugar de "each face"; nos blocos que não são cubos, a vista da esquerda
descreve a forma e "per face" vira "per block face"):

> SINGLE-BLOCK CONCEPT SHEET, landscape, on plain desaturated warm-grey paper with soft shadows and thin warm-grey gutters. Exactly three views of ONE Minecraft block, [BLOCO]. Every visible surface detail must resolve to a 16 by 16 pixel grid per face.
>
> LEFT, the largest view: one isolated block in clean three-quarter isometric view, showing its top face and two side faces, big enough that each face reads as a texture.
>
> TOP RIGHT: a straight-on flat elevation of [GRADE], so the repeat is visible.
>
> BOTTOM RIGHT: a small first-person vignette of this block in use, [VINHETA].
>
> Sober, technical, precise. No writing anywhere.

**Trechos variáveis**, como foram enviados:

| Bloco | Referências | [BLOCO] | [GRADE] | [VINHETA] |
|---|---|---|---|---|
| b01-01 | b01-03, m1-02 | "threshold stone": a rough monolithic block of grey stone, slate-grey with a faint cool blue-grey cast and a few warm brown flecks, an uneven cloudy surface with two or three short chisel marks, a light dusting of pale ash on the top face. No bricks and no mortar. | parede 4 × 3 | a low outcrop of rough stone edging the paved graveyard road, with white frost plants, thin snow and one leaning gravestone. |
| b01-02 | b01-03, m1-02 | "threshold cobblestone": a block of fitted angular cobbles, six to nine irregular grey stones of different sizes set in dark mortar, slate-grey with a cool blue-grey cast and a few warm brown facets, blunt blocky edges. | parede 4 × 3 | a low footing of cobblestones along the base of a grey stone wall, with a heap of fallen rubble, thin snow and white frost plants. |
| b01-03 | m1-02, m1-03 | "threshold stone bricks": a sober slate-grey stone brick block with a faint cool blue-grey cast, laid in regular courses of four bricks per row, fine pale mortar joints, slightly chipped blocky edges. | parede 4 × 3 | a stretch of the grey necropolis perimeter wall in light snowfall, with leaning gravestones and white frost plants at its foot. |
| b01-04 | b01-03 (layout e bloco), m1-02 | the same slate-grey stone brick block, but DAMAGED: one long diagonal crack running across two bricks, small chips out of two edges and one missing corner, a few loose flakes. | parede 4 × 3 | a ruined stretch of the grey necropolis wall with a broken-off top and a gap, fallen bricks on the ground, thin snow and white frost plants. |
| b01-05 | b01-03 (layout e pedra), m1-04 (cruz) | a chiselled slate-grey stone block carved in low relief with ONE bold funerary cross with slightly flared arms, centred on each side face, its outline cut in clean recessed shadow lines, the stone around it smooth with a faint cool blue-grey cast. | pilar 2 × 3 | a square gate pillar built from these carved blocks, standing beside a dark iron cemetery gate, topped by a squat copper brazier with a small cyan flame. |
| b01-06 | b01-03 (layout e bloco), 03-11-2 (pátina) | the same slate-grey stone brick block, WEATHERED: oxidised teal-green patina and pale grey lichen stain the mortar joints and creep over the bricks in irregular blocky patches, covering about one third of each face; edges more worn than the plain bricks. | parede 4 × 3 | an old, shaded stretch of the grey necropolis wall, damp and stained, with white frost plants and icicle-like growths at its foot and thin snow along its top. |
| b01-07 | b01-03, m1-02 | "threshold paving stone": a paving block made of four large square flagstones in a two by two arrangement on every face, narrow dark joints, pale cool grey stone worn smooth, a faint warm tint in the shallow hollows, softly rounded blocky edges. | piso e parede 4 × 3 | the paved cemetery road running straight toward a dark iron gate and a low bell tower, leaning gravestones on both sides, thin snow along the edges of the paving. |
| b01-08 | b01-03, m1-02 | a WORN paving block of pale cool grey flagstones in a two by two arrangement on every face, damaged by footsteps: one flagstone cracked into three pieces with a dark fissure, shallow worn hollows, small chips out of the edges, a little snow and dark grit packed into the joints. | piso e parede 4 × 3 | an uneven, worn patch of the cemetery road at a fork, a tall chipped stone waymarker standing beside it, snow gathered in the hollows. |
| b02-01 | b01-03, m1-03, 03-11-1 | "sepulchral slate": a rough monolithic block of DARK slate, deep blue-grey, clearly darker than ordinary grey stone, with a fine horizontal grain like split slate, a few pale scratches and blunt blocky edges. No bricks and no mortar. | parede 4 × 3 | a floor and low wall base of this dark slate inside a mausoleum, lit only by the cyan pool of light from a squat copper brazier. |
| b02-02 | b01-03, m1-03, m1-05 | DARK slate laid as neat stone bricks, four bricks per row in regular courses, deep blue-grey, clearly darker than ordinary grey stone bricks, with thin darker joints, a slight cold sheen on the faces and crisp blocky edges. | parede 4 × 3 | a dark brick wall of the ossuary corridor, with a few small square empty niches cut into it, lit by one copper brazier with a cyan flame. |
| b02-03 | b01-05 (layout e cruz), m1-03 | a chiselled block of DARK slate, deep blue-grey, clearly darker than ordinary grey stone, carved in low relief with ONE bold funerary cross with slightly flared arms centred on each side face; the recesses of the carving catch a cold pale highlight. | pilar 2 × 3 | the pedestal of a fixed copper brazier, built from these carved dark blocks and glowing with cyan light from above, in a dark mausoleum gallery. |
| b02-04 | b01-03, m1-03, m1-12 (louros) | a VERTICAL pillar block of DARK slate, deep blue-grey, clearly darker than ordinary grey stone. Its side faces form an upright shaft: a smooth flat centre flanked by one narrow carved band of stylised laurel leaves running around the top and another around the bottom, with a thin raised ridge above and below each band. The top face is plain dark slate. | colunata 2 × 3 | a row of squat pedestals built from this pillar block in a dark colonnade, each topped by a copper brazier with a cyan flame. |
| b03-01 | b01-03, 03-11-3 | "tomb limestone": a rough monolithic block of PALE limestone, light ivory-grey with a faint warm tint, clearly lighter than the grey stone of the Necropolis, with a fine pitted surface, soft worn edges and two faint hairline cracks. No bricks and no mortar. | parede 4 × 3 | the sunlit pale masonry of a small roadside tomb, with two copper bowls of cyan flame flanking its doorway and thin snow on its ledges. |
| b03-02 | b01-03, 03-11-3 | PALE limestone laid as stone bricks, four bricks per row in regular courses, light ivory-grey with a faint warm tint, clearly lighter than ordinary grey stone bricks, slightly irregular brick sizes, pale worn joints and softly rounded blocky edges. | parede 4 × 3 | the outside wall of the small pale roadside tomb, built from these bricks, with snow on its ledges, seen from a stone road with white frost plants. |
| b03-03 | b01-05 (layout), 03-11-3 | a chiselled block of PALE limestone, light ivory-grey with a faint warm tint, clearly lighter than the grey stone of the Necropolis, carved in low relief with ONE small stylised funerary skull centred on each side face: a squared blocky skull, two dark square eye sockets, a small nasal cavity and a short row of blocky teeth. The carving is sober and clean, without gore. | verga 4 × 1 | the lintel above the doorway of the small pale roadside tomb, with the carved skull over a warm candlelit entrance and two copper bowls of cyan flame on either side. |
| b05-01 | b01-03, b01-01 (pedra), 03-8 (minério) | "sepulchral iron ore": the rough grey stone block from the second reference (slate-grey with a faint cool blue-grey cast and short chisel marks), cut through by a vein of dark tomb iron: three or four blocky nuggets of near-black iron dotted with rust-copper flecks, plus two small pale tombstone-shaped inclusions of ivory-grey stone, each with a tiny cross, embedded in the vein. | parede 4 × 3 | the ore vein exposed in the side wall of a short stone staircase that descends between pale tomb masonry toward a dark passage, lit by pale daylight from above. |
| b05-02 | b01-03, b02-01 (lousa), 03-8 (minério) | "sepulchral iron ore in slate": the dark blue-grey slate block from the second reference (fine horizontal grain), cut through by the same vein: three or four blocky nuggets of near-black iron dotted with rust-copper flecks, plus two small pale tombstone-shaped inclusions of ivory-grey stone, each with a tiny cross. | parede 4 × 3 | the deep ore vein in the dark wall of an underground gallery, lit only by a copper brazier with a cyan flame, with white frost plants at its foot. |
| b06-01 | b06-03, 03-1 | "black cypress log": a log block standing upright. Its side faces are bark of dark charcoal-brown wood, deeply furrowed in vertical blocky ridges, with a few flecks of pale grey frost in the furrows. Its top face shows tight blocky growth rings around a dark heart. | pilha de troncos 4 × 3, deitados | a dead cypress tree beside the cemetery road, a bare trunk of this bark with angular dark branches and snow on them, leaning gravestones below. |
| b06-02 | b06-03, 03-1 | "stripped black cypress log": a log block standing upright. Its side faces are smooth stripped wood of the same dark umber-brown with fine vertical grain lines and a faint warm tint. Its top face shows clean, sharp blocky growth rings. | pilha de troncos 4 × 3, deitados | the open timber belfry of the low bell tower and a procession arch, built from squared beams of this stripped wood, with dark bronze fittings. |
| b06-03 | b01-03, m1-02, 03-11-1 | "black cypress planks": a block of dark timber planks, four horizontal boards with narrow dark seams, deep umber-brown with a faint warm tint and fine straight grain, two small knots, slightly worn blocky edges. | parede 4 × 3 | the inside wall of the gravedigger's timber shed, built from these planks, with a shelf, a hanging iron lantern giving warm light and a workbench. |
| b06-04 | b06-03, m1-02 | "black cypress door": a wooden door two blocks tall and one block wide, made of vertical planks of this dark umber-brown timber, bound by two horizontal straps of dark bronze with square rivets, with a small dark iron ring handle; shown closed. | três portas fechadas lado a lado | the doorway of the gravedigger's timber shed seen from inside, with this door swung open and daylight and leaning gravestones beyond it. |
| b06-05 | b06-03, m1-02 | "black cypress trapdoor": a square wooden trapdoor of this dark umber-brown timber planks, with one dark bronze hinge strap with square rivets and a small dark iron ring, shown lying flat like a closed hatch. | piso de alçapões 4 × 2, visto de cima | a trapdoor of this kind set open in the plank floor of the gravedigger's shed, revealing a small dark cellar below with a crate and a barrel. |
| b06-06 | b06-03, m1-02 | "black cypress fence": a fence section one block long: one stout square post of this dark umber-brown timber with a flat cap, joined to the next post by two horizontal square rails; low, like a graveyard fence. | alinhamento de cerca 4 × 1 | a low fence of this kind along the edge of the cemetery road, snow piled against it and a leaning gravestone behind it. |
| b06-07 | b06-03, b06-02 | "black cypress stairs": a stair block made of this dark umber-brown timber planks: a solid block with one step cut into it, a full lower half and a raised back half. | escada de quatro degraus | a short wooden staircase of these stairs inside the bell tower, climbing up to the belfry, with a hanging iron lantern. |
| b06-08 | b06-03, b07-03 | "black cypress slab": a slab block, exactly half the height of a full block, made of this dark umber-brown timber planks, with two boards visible on its top face. | plataforma 4 × 2 | a platform floor inside the timber bell tower, made of these slabs, with the open belfry and its bronze bell above. |
| b06-09 | b06-03, b06-02 | "black cypress beam": a squared structural beam running horizontally through the block. Its four long faces are flat stripped wood of dark umber-brown with fine lengthwise grain and a shallow groove along each edge. Its two ends show square blocky growth rings. | treliça de vigas 4 × 3 | the heavy timber frame of the bell tower's belfry and a roof gable, built from these squared beams, with dark bronze fittings at the joints. |
| b07-01 | b01-03, 03-1, 03-11-2 | "oxidised bronze roofing": a block of square roof tiles made of oxidised bronze: overlapping square tiles laid in regular rows, verdigris teal-green with darker seams, restrained blocky highlights and a few small flecks of bare copper-brown. | telhado 4 × 3 | the steep pyramidal roof of the low bell tower of the Necropolis, seen from below beside a dark iron cemetery gate, with thin snow on the tiles. |
| b07-02 | b07-01, m1-02 | the same oxidised bronze roofing tiles, with ONE small square dark iron rivet in the centre of every tile, fastening it; verdigris teal-green with darker seams. | telhado 4 × 3 | the roof of the gravedigger's timber shed seen from the road, and the ridge of a small mausoleum roof, both covered with these riveted tiles and light snow on top. |
| b07-03 | b07-01, 03-1 | "oxidised bronze slab": a slab block, exactly half the height of a full block, covered with the oxidised bronze roofing tiles on its top face and along its side, verdigris teal-green with darker seams. | beiral 4 × 2 | a stepped roof edge of the bell tower's roof, built from these slabs, seen from the cemetery road in light snow. |
| b07-04 | b07-01, b06-07 | "oxidised bronze stairs": a stair block covered with the oxidised bronze roofing tiles on its top and side faces: a block with one step cut into it, a full lower half and a raised back half; verdigris teal-green with darker seams. | beiral em quatro degraus | the stepped, flaring eaves of the bell tower's pyramidal roof, built from these stair blocks, seen from the cemetery road. |
| b08-01 | b01-03, m1-02, m1-03 | "funeral linen cloth": a thin flat block, one sixteenth of a block tall, lying on the ground like a runner of ivory funeral linen, with one lengthwise fold, soft creases and a slightly frayed edge. | passadeira 4 × 2, vista de cima | a linen runner of this cloth laid over dark slate floor tiles inside a mausoleum, leading toward a stone sarcophagus, beside a copper brazier with a cyan flame. |
| b08-02 | b01-03, b08-01 (linho), m1-02 | "hanging funeral linen": a cloth block hung flat against a wall: a rectangular panel of ivory funeral linen, one block wide and one block tall, hanging from a thin dark bronze rod, with soft vertical creases and a lower edge torn into a ragged fringe; no emblem. | parede com panos 4 × 2 | the inside wall of the gravedigger's timber shed with two of these linen panels hanging beside a shelf, lit by a warm iron lantern. |
| b08-03 | b01-03, b08-01 (linho), m1-03 | "draped shroud": a block-sized thick fold of ivory funeral linen draped over a block-sized stone, the cloth hanging down all four sides in heavy blocky folds, with a rounded covered top and a frayed hem. | fileira de três blocos cobertos | a stone sarcophagus inside a dark mausoleum, covered by this draped shroud, with lit ivory candles on stone pedestals and a copper brazier with a cyan flame. |
| b09-01 | b01-03, b08-01 (linho), m1-04 | "ivory funeral banner": a hanging banner block: a tall narrow rectangular cloth of ivory linen hanging from a thin dark bronze rod, one block wide and two blocks tall, cut straight at the bottom with a short fringe; plain, with no emblem. | três estandartes lado a lado | these banners hanging between the carved stone columns of a dark cloister, lit by hanging iron lanterns. |
| b09-02 | b09-01, b01-05 (cruz) | the same ivory funeral banner, a tall narrow rectangular cloth hanging from a thin dark bronze rod, one block wide and two blocks tall, with a short fringe, bearing ONE large funerary cross with slightly flared arms woven in dark umber-brown in the centre of the cloth. | três estandartes lado a lado | ivory banners with this cross hanging between the carved stone columns of a dark cloister, beside hanging iron lanterns. |
| b09-03 | b01-03, b07-01 (cor), m1-04 | "verdigris funeral banner": a hanging banner block: a tall narrow rectangular cloth of muted teal-green linen the colour of oxidised bronze, hanging from a thin dark bronze rod, one block wide and two blocks tall, cut straight at the bottom with a short fringe; plain, with no emblem. | três estandartes lado a lado | these verdigris banners hanging from the dark timber beams of a procession arch, with hanging iron lanterns. |
| b09-04 | b09-03, b01-05 (cruz) | the same verdigris funeral banner, a tall narrow rectangular cloth of muted teal-green hanging from a thin dark bronze rod, one block wide and two blocks tall, with a short fringe, bearing ONE large funerary cross with slightly flared arms woven in pale ivory in the centre of the cloth. | três estandartes lado a lado | verdigris banners with an ivory cross hanging from the dark timber beams of a procession arch, with hanging iron lanterns. |
| b09-05 | b09-03 (forma), m1-02 (cor) | "oxblood funeral banner": a hanging banner block: a tall narrow rectangular cloth of muted oxblood red-brown linen, hanging from a thin dark bronze rod, one block wide and two blocks tall, cut straight at the bottom with a short fringe; plain, with no emblem. | três estandartes lado a lado | these oxblood banners hanging from wooden posts along the cemetery road, in light snowfall, with leaning gravestones below. |
| b09-06 | b09-03 (forma), m1-02 (cor), b01-05 (cruz) | an oxblood funeral banner, a tall narrow rectangular cloth of muted oxblood red-brown linen hanging from a thin dark bronze rod, one block wide and two blocks tall, with a short fringe, bearing ONE large funerary cross with slightly flared arms woven in pale ivory in the centre of the cloth. | três estandartes lado a lado | oxblood banners with an ivory cross hanging from wooden posts along the cemetery road, in light snowfall, with leaning gravestones below. |
| b12-01 | b01-03, m1-02, m1-03 | "tall frostwort": a tall plant block: a cluster of stiff square stems growing from one block of ground, each stem ending in a blocky spike, pale icy cyan-white like icicles, with a faint cool glow at the tips; no leaves and no flowers. | moita de nove plantas, 3 × 3 | a cluster of these frost plants growing at the foot of a leaning gravestone beside the paved cemetery road, in light snow. |
| b12-02 | b01-03, m1-02, m1-03 | "low frostwort": a low plant block: a tuft of short blocky spikes growing from one block of ground, pale icy cyan-white like a cluster of small icicles, no taller than a quarter of a block. | moita de nove plantas, 3 × 3 | a low border of these frost plants along the foot of the grey necropolis wall, with thin snow. |
| b12-03 | b01-03, m1-02, m1-07 | "ash stubble": a tuft of dry dead grass growing from one block of ground: sparse stiff square blades, pale straw-yellow fading to ash-grey at the tips, no taller than half a block. | moita de nove plantas, 3 × 3 | tufts of this dead grass scattered along the verges of the paved cemetery road, between frost plants and snow, with leaning gravestones beyond. |
| b12-04 | b01-03, m1-12, 01 | "copperleaf shrub": a small leafless-looking shrub block: a few dark twiggy square branches growing from one block of ground, no taller than a full block, bearing a handful of small blocky leaves of rust-copper red-brown. | fileira de quatro arbustos | these copper-leaved shrubs growing beside the road beyond the cemetery gate, with a mossy stone marker and light snow. |
| b12-05 | b01-03, m1-07, b06-03 | "hanging hoarfrost": a plant block that hangs downward from a ceiling or branch: a cluster of pale grey-green threads and tiny icicles dangling from the top of the block space, with no soil and no pot. | fileira pendurada de uma viga, 4 × 1 | these hanging growths dangling from the bare dark branches of a dead cypress tree beside the arena of the gravestones, with snow on the branches. |

## Registro da sessão

- **Tempo:** não medido.
- **Gerações:** 15, nenhuma repetida. A primeira (b01-03) serviu de calibração do formato e ficou
  como referência de layout das demais.
- **Rodadas de correção:** nenhuma até agora.
- **Intervenções:** nenhuma.
- **Cota:** consumo não observável a partir desta sessão.
- **Git:** as pranchas e este documento ainda não têm commit.
