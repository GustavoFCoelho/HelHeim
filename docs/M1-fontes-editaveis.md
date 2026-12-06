# M1 · Fontes editáveis no Blockbench

- **Autor:** GLM 5.4
- **Data:** 6 de dezembro de 2026 (atualizado à noite)
- **Natureza:** criação dos blocos no Blockbench, pela ponte. Cobre a prova da ponte (item T4.2 da
  checklist) e as fontes editáveis. Nada foi exportado para o jogo nem integrado ao mod.
- **Origem:** `docs/M1-inventario-de-assets.md` (categoria B) e as pranchas de `catalogo/BLOCOS.md`.

## 1. Resumo

- **Receita definida pelo responsável em 6/12/2026:** face lisa, textura de 32 × 32, desenho feito
  pixel a pixel. Foi escolhida depois de dois testes com os Tijolos do Limiar (seção 2).
- **Oito fontes prontas:** os oito blocos da Pedra do Limiar (B01), em `assets/blockbench/blocos/`,
  com a captura do editor em `assets/blockbench/previas/` e a folha da família em
  `assets/blockbench/previas/folha-b01.png`.
- **A ponte está provada** nas seis operações que a produção precisa (seção 3).
- **Ainda falta:** 42 blocos cúbicos, os 27 blocos com modelo próprio, as criaturas, os itens e os
  efeitos (seção 6).

## 2. Como a receita foi escolhida

| Etapa | Resultado |
|---|---|
| Primeira leva: textura gerada por código | rejeitada pelo responsável: "Não gostei" |
| Teste com os Tijolos do Limiar, versão lisa e versão com relevo | os dois feitos; folha em `assets/blockbench/testes/comparacao-tijolos.png` |
| Decisão | versão lisa; resolução 32 × 32 ("a atual"); desenho como está |

Dois achados dessa etapa:

- **A prancha é desenhada a cerca de 32 pixels por face.** Medidos na elevação da prancha `b01-03`:
  cada tijolo tem uns 16 × 8 pixels. Por isso a resolução é 32 × 32.
- **O relevo custa cerca de 70 vezes mais faces:** 426 visíveis contra 6 do bloco liso, e ficou mais
  longe da prancha, que mostra tijolos quase alinhados.

## 3. A prova da ponte (T4.2)

Projeto descartável em formato Bedrock, executado por `tools/blockbench/provas.py`. Resultado da
última execução:

| Operação | Resultado | Observação |
|---|---|---|
| Criar arquivo | funcionou | formato bedrock |
| Criar osso e pivô | funcionou | raízes ['corpo'], com `cabeca` filho de `corpo` |
| Criar cubo | funcionou | 2 cubos, cada um com a textura |
| Aplicar textura | funcionou | desenho pintado pelo pincel |
| Criar animação | funcionou, com ressalva | três quadros-chave em `cabeca`; `manage_keyframes` acrescenta o quarto, mas devolve erro depois |
| Exportar | funcionou | fonte no formato bedrock; geometria Bedrock com dois ossos |

A prova comprova que cada operação funciona nesta máquina, com o Blockbench 5.2.4 e o plugin 1.6.1.
Não comprova que o resultado carrega no servidor de teste nem que a animação toca no jogo: isso
continua sendo a decisão técnica TD3 (itens T4.3 e T4.4 da checklist).

## 4. Regras da ponte

1. **A ponte só existe com o Blockbench aberto.** Fechar o programa derruba a porta 3000; reabrir
   traz de volta. A ponte está registrada no escopo local deste projeto no Claude Code.
2. **O cubo só é criado se a textura já existir.**
3. **A textura recebida como caminho de arquivo leva o nome do arquivo**; recebida como data URL,
   leva o nome pedido.
4. **A textura criada em branco só sai no tamanho do projeto (16 × 16).** Por isso a tela de 32 × 32
   vai como imagem vazia e é pintada depois.
5. **O pincel de tamanho 1 pinta exatamente o pixel pedido.** Uma chamada carrega todos os pixels de
   uma mesma cor.
6. **Cada pixel de uma textura de 32 vale meia unidade** nas coordenadas de textura.
7. **`place_cube` com coordenadas de textura uma a uma não associa a textura**; é preciso um
   `apply_texture` depois.
8. **Trocar de projeto descarta o que não foi salvo, sem aviso.**
9. **No formato Bedrock a animação recebe o prefixo `animation.`**, e `manage_keyframes` só aceita
   osso que já tem quadro. O caminho seguro é entregar todos os quadros em `create_animation`.
10. **As quatro ferramentas desabilitadas na configuração do responsável** (`risky_eval`,
    `trigger_action`, `emulate_clicks`, `fill_dialog`) não existem nesta versão da ponte, e o cliente
    recusa qualquer uma delas pelo nome.

## 5. Como as fontes são criadas

Quatro roteiros em `tools/blockbench/`:

| Roteiro | O que faz |
|---|---|
| `ponte.py` | Cliente da ponte: abre a sessão, lista ferramentas, chama uma operação e grava imagens |
| `desenhos.py` | As texturas como mapas de 32 linhas de 32 pixels, escritos à mão; uma linha é lida em notação de corridas (`"d3 e f2"`), e a soma tem de dar 32 |
| `pincel.py` | Pinta cada pixel no Blockbench pelo pincel da ponte e recorta as capturas |
| `criar_fontes.py` | Para cada bloco: pinta, monta o cubo, grava o `.bbmodel`, tira a captura e monta a folha da família |

Comandos, a partir da raiz do repositório e com o Blockbench aberto:

```
python tools/blockbench/criar_fontes.py --provas
python tools/blockbench/criar_fontes.py b01
```

Cada fonte é conferida duas vezes: a textura pintada é comparada pixel a pixel com o desenho (tem de
dar zero de diferença), e o `.bbmodel` gravado é relido para conferir formato, cubo e texturas.

## 6. Fontes prontas: Pedra do Limiar (B01)

| Bloco | Fonte editável | Captura |
|---|---|---|
| Pedra do Limiar | [b01-01](../assets/blockbench/blocos/b01-01-pedra-do-limiar.bbmodel) | [previa](../assets/blockbench/previas/b01-01-pedra-do-limiar.png) |
| Pedregulho do Limiar | [b01-02](../assets/blockbench/blocos/b01-02-pedregulho-do-limiar.bbmodel) | [previa](../assets/blockbench/previas/b01-02-pedregulho-do-limiar.png) |
| Tijolos do Limiar | [b01-03](../assets/blockbench/blocos/b01-03-tijolos-do-limiar.bbmodel) | [previa](../assets/blockbench/previas/b01-03-tijolos-do-limiar.png) |
| Tijolos do Limiar trincados | [b01-04](../assets/blockbench/blocos/b01-04-tijolos-trincados-do-limiar.bbmodel) | [previa](../assets/blockbench/previas/b01-04-tijolos-trincados-do-limiar.png) |
| Tijolos do Limiar talhados | [b01-05](../assets/blockbench/blocos/b01-05-tijolos-talhados-do-limiar.bbmodel) | [previa](../assets/blockbench/previas/b01-05-tijolos-talhados-do-limiar.png) |
| Tijolos do Limiar com pátina | [b01-06](../assets/blockbench/blocos/b01-06-tijolos-com-patina-do-limiar.bbmodel) | [previa](../assets/blockbench/previas/b01-06-tijolos-com-patina-do-limiar.png) |
| Laje do Caminho | [b01-07](../assets/blockbench/blocos/b01-07-laje-do-caminho.bbmodel) | [previa](../assets/blockbench/previas/b01-07-laje-do-caminho.png) |
| Laje do Caminho desgastada | [b01-08](../assets/blockbench/blocos/b01-08-laje-do-caminho-desgastada.bbmodel) | [previa](../assets/blockbench/previas/b01-08-laje-do-caminho-desgastada.png) |

A folha `folha-b01.png` mostra a prancha de cada bloco ao lado do que ficou pronto.

Minha leitura, bloco a bloco, contra a prancha:

- **Tijolos do Limiar:** a amostra aprovada, idêntica.
- **Tijolos trincados, talhados e com pátina:** derivados da amostra, com a fenda, a cruz em relevo e
  o verdete no lugar. Correspondem à estrutura das pranchas.
- **Pedra:** ficou próxima depois de subir um tom; a prévia sombreia as faces laterais.
- **Pedregulho:** os seixos são mais angulosos e mais frios do que os da prancha, que são arredondados
  e quentes. As juntas são cinza-escuras e finas.
- **Laje e Laje desgastada:** correspondem à estrutura (quatro placas, juntas finas, fendas e neve),
  mas as placas são mais lisas e mais frias do que as da prancha.
- **Limite geral:** a pintura das pranchas tem volume e mancha que 32 pixels por face não carregam por
  inteiro. O que se aproxima é a estrutura, a paleta e as manchas principais.

## 7. O que ainda falta

| O quê | Quantidade | Observação |
|---|---|---|
| Blocos cúbicos com prancha e sem fonte | 42 | famílias B02 a B13; B14 espera R3 |
| Blocos com modelo próprio | 27 | pedem geometria além do cubo |
| Criaturas | 7 | geometria, pivôs e animação; a animação espera TD3 |
| Itens | 7 | lança, lanterna, ferro sepulcral e ícones |
| Efeitos e sinais | 14 | pegadas, lascas, geada e ambiente |

A ordem proposta é a das famílias do inventário: Lousa Sepulcral, Calcário de Tumba, terreno base,
Ferro Sepulcral, Cipreste Negro, Telha de Bronze, Linho, Estandartes, Vegetação, Gelo e Cristal. Cada
familia sai com a folha de prancha ao lado do resultado.

## 8. Registro desta sessão

- **Tempo:** não medido.
- **Execuções da prova:** quatro. As três primeiras revelaram as regras; a última passou.
- **Testes de abordagem:** dois, com três rodadas de ajuste do desenho e do relevo.
- **Pedra do Limiar:** uma primeira leva gerada por código (rejeitada) e a leva desenhada, com três
  rodadas de ajuste de tom e de junta conferidas na folha da família.
- **Intervenções:** as respostas do responsável em 6/12/2026: "Não gostei", o pedido dos dois testes,
  e a escolha "A lisa; A atual; está bom".
- **Cota:** consumo não observável a partir desta sessão.
- **Git:** cada fonte e cada teste têm commit próprio, feitos logo depois de prontos. Nada foi enviado
  ao GitHub depois dos 75 commits iniciais.
