# M1 · Fontes editáveis no Blockbench

- **Autor:** GLM 5.4
- **Data:** 6 de dezembro de 2026
- **Natureza:** início da criação dos assets no Blockbench, pela ponte. Cobre a prova da ponte
  (item T4.2 da checklist) e as primeiras fontes editáveis. Nada foi exportado para o jogo nem
  integrado ao mod.
- **Autorização do responsável (6/12/2026):** começar a modelagem e registrar a ponte para este
  projeto no Claude Code.
- **Origem:** `docs/M1-inventario-de-assets.md` (categoria B) e as pranchas de `catalogo/BLOCOS.md`.

## 1. Resumo

- **A ponte está provada nas seis operações** que a produção precisa: criar arquivo, criar osso e
  pivô, criar cubo, aplicar textura, criar animação e exportar. Uma delas tem um defeito conhecido
  (seção 3).
- **Oito fontes editáveis criadas:** os oito blocos da Pedra do Limiar (B01), em
  `assets/blockbench/blocos/`, com a captura do Blockbench de cada uma em
  `assets/blockbench/previas/`.
- **As texturas são um primeiro rascunho gerado por código**, a partir da paleta medida nas pranchas.
  Servem de base para retocar à mão no Blockbench.
- **Ainda falta criar:** 42 blocos cúbicos com prancha e os 27 blocos com modelo próprio, além das
  criaturas, dos itens e dos efeitos.

## 2. A prova da ponte (T4.2)

Projeto descartável em formato Bedrock, executado por `tools/blockbench/provas.py`. Saída da última
execução:

| Operação | Resultado | Observação |
|---|---|---|
| Criar arquivo | funcionou | formato bedrock |
| Criar osso e pivô | funcionou | raízes ['corpo'], com `cabeca` filho de `corpo` |
| Criar cubo | funcionou | 2 cubos, cada um com a textura |
| Aplicar textura | funcionou | pixels enviados como data URL viraram textura; 1 imagem devolvida |
| Criar animação | funcionou, com ressalva | três quadros-chave de rotação em `cabeca`; `manage_keyframes` acrescentou o quarto, mas devolveu erro depois |
| Exportar | funcionou | fonte no formato bedrock; geometria Bedrock com dois ossos; quatro quadros-chave gravados |

O que a prova comprova e o que não comprova:

- **Comprova** que cada operação funciona nesta máquina, com o Blockbench 5.2.4 e o plugin 1.6.1.
- **Não comprova** que o resultado carrega no servidor de teste nem que a animação toca no jogo. Isso
  continua sendo a decisão técnica TD3 (itens T4.3 e T4.4 da checklist).
- **Não comprova** a qualidade visual: isso é conferido na captura de cada fonte.

## 3. Regras da ponte

Aprendidas na prova e na primeira leva de fontes:

1. **A ponte só existe com o Blockbench aberto.** Fechar o programa derruba a porta 3000; abrir de
   novo a traz de volta. Aconteceu às 18 h de 6/12, entre uma consulta e outra.
2. **O cubo só é criado se a textura já existir.** A ferramenta de criar cubo exige uma textura.
3. **A textura recebida como caminho de arquivo leva o nome do arquivo** (`tijolos.png`); recebida
   como data URL, leva o nome pedido. Por isso os pixels são enviados como data URL.
4. **Trocar de projeto descarta o que não foi salvo, sem aviso.** Cada projeto é gravado antes de o
   próximo ser aberto.
5. **No formato Bedrock a animação recebe o prefixo `animation.`** no nome.
6. **`manage_keyframes` tem um defeito:** só aceita osso que já tem quadro na animação e, mesmo
   assim, acrescenta o quadro e devolve erro depois. O caminho seguro é entregar todos os quadros em
   `create_animation`.
7. **As quatro ferramentas desabilitadas na configuração do responsável** (`risky_eval`,
   `trigger_action`, `emulate_clicks`, `fill_dialog`) não existem nesta versão da ponte, e o cliente
   recusa qualquer uma delas pelo nome.

## 4. Como as fontes são criadas

Quatro roteiros em `tools/blockbench/`, todos com a biblioteca padrão do Python, exceto o gerador de
texturas, que usa a Pillow:

| Roteiro | O que faz |
|---|---|
| `ponte.py` | Cliente da ponte: abre a sessão, lista ferramentas, chama uma operação e grava imagens |
| `texturas.py` | Gera as texturas 16 × 16 em pixel art, sempre iguais para a mesma semente |
| `criar_fontes.py` | Para cada bloco: abre o projeto, carrega as texturas, monta o cubo, grava o `.bbmodel` e tira a captura |
| `provas.py` | A prova da ponte da seção 2 |

Comandos, a partir da raiz do repositório e com o Blockbench aberto:

```
python tools/blockbench/criar_fontes.py --provas
python tools/blockbench/texturas.py
python tools/blockbench/criar_fontes.py b01
```

## 5. Fontes criadas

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

Cada fonte é um projeto no formato *Java Block/Item Model*, com um cubo de 16 × 16 × 16 e resolução
16 × 16. A Pedra do Limiar e os Tijolos talhados têm textura própria para a face de cima.

Minha leitura das capturas:

- **Conferi quatro das oito em tela:** Pedra do Limiar, Tijolos do Limiar, Tijolos talhados e Tijolos
  com pátina. Todas renderizam com a textura esperada em cada face.
- **Tijolos talhados:** a cruz se lê com relevo, mas o fundo ficou mais escuro do que na prancha, que
  mostra pedra cinza. É ajuste fino da textura.
- **Pedregulho:** a junta ficou grossa na primeira tentativa e foi afinada. Ainda pode melhorar.
- **As outras quatro** (Pedregulho, Tijolos trincados e as duas Lajes) foram conferidas só na folha de
  texturas, não na captura do cubo.

## 6. O que ainda falta

| O quê | Quantidade | Observação |
|---|---|---|
| Blocos cúbicos com prancha e sem fonte | 42 | famílias B02 a B13 |
| Blocos com modelo próprio | 27 | pedem geometria além do cubo |
| Criaturas | 7 | geometria, pivôs e animação; a animação espera TD3 |
| Itens | 7 | lança, lanterna, ferro sepulcral e ícones |
| Efeitos e sinais | 14 | pegadas, lascas, geada e ambiente |

## 7. Registro desta sessão

- **Tempo:** não medido.
- **Execuções da prova:** quatro. As três primeiras revelaram as regras 2, 3, 5 e 6; a última passou.
- **Fontes criadas:** 8 de 8 na primeira execução completa, depois de duas fontes de teste.
- **Rodadas de correção de textura:** uma, antes de criar as fontes (pedregulho, cruz, pátina).
- **Intervenções:** as três respostas do responsável em 6/12/2026.
- **Cota:** consumo não observável a partir desta sessão.
- **Limitação:** nesta sessão as ferramentas da ponte não carregaram como ferramentas do Claude Code;
  usei o cliente de `tools/blockbench/ponte.py`. A ponte foi registrada no escopo local deste projeto
  e passou a constar como conectada, de modo que nas próximas sessões ela deve carregar sozinha.
