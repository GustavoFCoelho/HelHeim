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
| B05 · Minério de Ferro Sepulcral | 2 | 0 | 2 |
| B06 · Cipreste Negro | 9 | 0 | 9 |
| B07 · Telha de Bronze Oxidado | 4 | 0 | 4 |
| B08 · Linho Fúnebre | 3 | 0 | 3 |
| B09 · Estandarte Fúnebre | 6 | 0 | 6 |
| B12 · Vegetação | 5 | 0 | 5 |
| B04, B10, B11, B13 | 8 | 0 | 8 |
| B14 · Laje congelada | 1 | 0 | 1 |

As três primeiras famílias foram feitas primeiro porque não dependem de decisão nenhuma e são a base
visual de todas as estruturas. B04, B10, B11 e B13 esperam as decisões N1 e N2; B14 espera R3.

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

## Minha leitura das quinze

Conferi cada prancha contra o formato e contra a direção do catálogo.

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

## Como as pranchas foram pedidas

Todo prompt tem uma parte fixa e três trechos que mudam de bloco para bloco. O gerador não alterou
nenhum prompt.

**Direção comum** (a mesma do `PROMPTS.md`, em todos os prompts):

> Helheim, original visual development for a Minecraft Java underworld expansion. Art direction: hand-painted gouache, square-chisel brush marks, readable block-scale construction. Restrained frost cyan and oxidised teal, dark iron, old ivory, rust bronze; luminous blue soul fire is precious. Enough soft grey daylight and warm/cool separation for exceptional readability at thumbnail size. No text, type, numbers, labels, UI, logos or watermark.

**Papel das referências**, em uma frase depois da direção comum: a primeira imagem é sempre o layout
da prancha (e, quando indicado na tabela, também o bloco ou o motivo); as demais são "design and
palette reference". Todas terminam com "Paint an entirely NEW image."

**Modelo fixo** (a primeira prancha traz "laid out on" antes de "plain"; nas talhadas, "the relief" ou
"the carving" ocupam o lugar de "each face"):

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

## Registro da sessão

- **Tempo:** não medido.
- **Gerações:** 15, nenhuma repetida. A primeira (b01-03) serviu de calibração do formato e ficou
  como referência de layout das demais.
- **Rodadas de correção:** nenhuma até agora.
- **Intervenções:** nenhuma.
- **Cota:** consumo não observável a partir desta sessão.
- **Git:** as pranchas e este documento ainda não têm commit.
