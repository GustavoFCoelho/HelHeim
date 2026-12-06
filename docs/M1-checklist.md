# M1 · Checklist até o aceite

- **Autor:** GLM 5.4
- **Criada em:** 5 de dezembro de 2026
- **Origem:** `docs/M1-mapa-de-lacunas.md`, diagnóstico do mesmo dia
- **Ponto de partida:** `M1-T1` aceita em servidor (`0.1.1`, 82/82 verificações). A verificação
  visual da travessia fica como pendência e entra na T2.
- **Estado em 5/12/2026:** 128 itens. 3 concluídos (T2.1 a T2.3); 40 são `[JOGO]`; 15 esperam
  decisão sua.

## Como ler

- **Quem faz o item:** `[JOGO]` é você no cliente; `[DECISÃO]` é uma resposta sua antes de o item
  começar; sem marca, é do GLM.
- **Formato:** uma ação e um resultado. **Verificar** diz o que precisa estar registrado para o item
  ser marcado. O registro fica em `docs/entregas/M1-T<n>-evidencias/`.
- **Nos itens `[JOGO]`:** *Quando jogar*, *O que fazer* e *O que observar*. Sua observação é a
  verificação; não há teste automatizado que a substitua.
- **Ordem:** tarefas de T2 a T8; dentro de cada tarefa, de cima para baixo. "Depende de" aponta
  vínculo fora dessa ordem.
- **Propostas:** tudo escrito como "proposta" é recomendação do GLM e só vale depois que você
  decidir.

## Ordem das tarefas

| Tarefa | Depende de | Observação |
|---|---|---|
| T2 · Linha de base | nada | |
| T3 · Estrada do Limiar | T2 | |
| T4 · Casca da Necrópole | T3 | primeiro uso do Blockbench e da animação |
| T5 · Ferro Sepulcral e Lança | T3 | poderia vir antes da T4; fica depois para tirar o risco das entidades logo cedo |
| T6 · Cão da Pira | T4, T5 | o modelo do chefe (T6.2) pode começar depois de T4.3 |
| T7 · Lanterna de Vigília | T6 | o item (T7.2) pode começar depois de T4.3 |
| T8 · Fechamento do M1 | T7 | |

## Decisões

As decisões R1 a R9 são as do mapa. As que estão abertas são propostas minhas e não começam sem a
sua resposta.

| # | Decisão | Estado | Proposta (aguarda decisão) | Itens que esperam a resposta | Precisa de resposta até |
|---|---|---|---|---|---|
| R1 | O túmulo do Overworld entra no M1? | aberta | entra em versão mínima: tumba, relevo, bacia de cinzas e fogueira das almas | T3.12, T3.13, T3.16 | o meio da T3 |
| R2 | Quantos encontros intermediários entram no M1? | aberta | um: Palmas do Ossário | T6.12; o mobiliário dos encontros em T4.6 | o fim da T4 |
| R3 | O Cão da Pira tem uma ou duas fases? | aberta | só a fase cinza; a geada fica como extensão | T6.11; a faixa de gelo do pátio em T4.7 | o fim da T4 |
| R4 | O abrigo de chegada e o abrigo de coveiro são o mesmo lugar? | aberta | são o mesmo: o de coveiro, em madeira, é o ponto de chegada | T3.6, T3.9 | o início da T3 |
| R5 | A lanterna e a lança são únicas ou podem ser obtidas de novo? E quem chega depois da vitória? | aberta | conquista do mundo, com uma reivindicação por jogador, repetível depois de perda | T6.13, T7.5, T7.11, T8.6, T8.7 | o fim da T5 |
| R6 | Como a luta começa e como reinicia? | aberta | braseiro central no pátio; reinício quando o pátio fica sem combatentes | T6.10 | o fim da T5 |
| R7 | Pode fixar o renascimento em Helheim com uma cama? | aberta | pode; hoje o tipo de dimensão já permite | T3.6; o fluxo de morte em T8.6 | o início da T3 |
| R8 | Quem faz a verificação jogada? | **decidida em 5/12:** você | — | — | — |
| R9 | Inicializar o Git? | **decidida em 5/12:** sim | — | — | — |
| — | Enviar o repositório ao GitHub? | aguarda confirmação | — | T2.4 | quando você quiser |

## T2 · Linha de base

*Resolve as lacunas D1, D2 e B1 do mapa. Não depende de outra tarefa.*
*Aceite: a `0.1.1` reconstrói com o hash registrado; a travessia está conferida em tela; README,
DESIGN e BRIEFING coerentes com o `AGENTS.md`; a bateria do T1 continua verde.*

- [x] **T2.1** Inicializar o repositório Git em `D:\Git\Helheim`, branch `main`, com um `.gitattributes`
  que guarda cada arquivo byte a byte (o JAR reproduzível depende disso). **Verificar:** `.git`
  presente e `git status` limpo depois do commit. *Concluído em 5/12/2026.*
- [x] **T2.2** Registrar a linha de base `0.1.1`: commit com o estado da entrega aceita, tag anotada
  `v0.1.1` e cópia do JAR aceito em `docs/entregas/M1-T1-evidencias/`. **Verificar:** `git rev-list
  -n 1 v0.1.1` devolve `e6df79a`; a mensagem da tag traz o SHA-256 `b2b33255…ad6b`; o JAR
  guardado tem esse hash. *Concluído em 5/12/2026.*
- [x] **T2.3** Apontar o remoto `origin` para `https://github.com/GustavoFCoelho/HelHeim.git`.
  **Verificar:** `git remote -v` mostra o endereço e `git ls-remote origin` responde.
  *Concluído em 5/12/2026.*
- [ ] **T2.4** `[DECISÃO]` Enviar a branch `main` e a tag `v0.1.1` ao GitHub. **Verificar:**
  `git ls-remote origin` lista `refs/heads/main` e `refs/tags/v0.1.1`. *Aguarda sua confirmação:
  o repositório é público (ver "Envio ao GitHub", no fim).*
- [ ] **T2.5** Abrir a ficha `docs/tarefas/M1-T2-linha-de-base.md`. **Verificar:** comportamento
  esperado, cenário, riscos e critérios escritos antes de qualquer alteração de código.
- [ ] **T2.6** Reconstruir a linha de base do zero: numa cópia limpa do repositório posta em
  `v0.1.1`, rodar `gradlew clean build`. **Verificar:** o JAR gerado tem o SHA-256 `b2b33255…ad6b`.
  *Requer sessão de desenvolvimento (execução de build).*
- [ ] **T2.7** Preparar o cliente dos seus testes: validar o caminho A (`.\gradlew runClient`) e
  documentar os dois caminhos em `tests/README.md`. **Verificar:** o log do cliente registra
  `Helheim 0.1.1 carregado`, sem erro, e a dimensão `helheim:helheim` existe. *Requer sessão de
  desenvolvimento.*
- [ ] **T2.8** `[JOGO]` Verificação visual da travessia, a pendência da T1. Marque este item quando
  T2.8a a T2.8g estiverem marcados.

  *Preparação, uma só vez.* Há dois caminhos para abrir o jogo com o mod:

  - **Caminho A, sem instalar nada:** na raiz `D:\Git\Helheim`, rode `.\gradlew runClient`. A
    primeira execução baixa dependências e demora. Eu ainda não validei este caminho; é o item T2.7.
  - **Caminho B, se você já tem um cliente NeoForge 21.1.x para Minecraft 1.21.1:** copie
    `docs\entregas\M1-T1-evidencias\helheim-1.21.1-0.1.1.jar` para a pasta `mods` desse cliente.

  *Cenário:* mundo novo em Sobrevivência. No Overworld, monte com comandos ou em Criativo e depois
  volte a Sobrevivência: uma fogueira das almas acesa e, no inventário, 8 pérolas do End, 10 blocos
  de esmeralda, um escudo e comida. As capturas de tela (F2) ficam na pasta `screenshots` do jogo;
  no fim, me diga qual é a pasta.

- [ ] **T2.8a** `[JOGO]` **Chama da Pira de Retorno** (o defeito D2 da T1, conferido até agora só
  nos arquivos).
  - Quando jogar: pelo caminho B, agora; pelo caminho A, depois de T2.7.
  - O que fazer: atravesse e olhe a Pira de Retorno de perto e de longe.
  - O que observar: a chama azul aparece recortada, sem quadrado opaco atrás, como a fogueira das
    almas do Overworld.
  - Verificar: captura de tela.
- [ ] **T2.8b** `[JOGO]` **Ida.**
  - Quando jogar: na mesma sessão.
  - O que fazer: em Sobrevivência, use a pérola do End na fogueira das almas, sem agachar.
  - O que observar: a mensagem aparece na tela; há partículas e som na partida e na chegada; você
    surge de pé, dentro do abrigo, de frente para a Pira; sem dano; uma só pérola foi consumida.
    Com F3, a dimensão é `helheim:helheim`.
  - Verificar: captura da chegada e uma linha com o que aconteceu.
- [ ] **T2.8c** `[JOGO]` **Visual da dimensão.**
  - Quando jogar: na mesma sessão.
  - O que fazer: saia do abrigo e olhe o entorno em várias direções.
  - O que observar: céu, névoa, cor da água, cinzas no ar e a paleta de neve, cinza e fogo azul. O
    lugar lê como um reino funerário frio? Algo quebra a leitura: escuro demais, névoa fechada,
    terreno estranho, abrigo mal encaixado no terreno?
  - Verificar: duas ou três capturas, uma delas mostrando onde o abrigo se apoia. Servem de
    referência para a T3.
- [ ] **T2.8d** `[JOGO]` **Volta.**
  - Quando jogar: na mesma sessão.
  - O que fazer: com a mão principal vazia e o escudo na secundária, use a Pira de Retorno.
  - O que observar: mensagem e partículas; você surge ao lado da fogueira de origem, de frente para
    ela, sem dano e com o inventário intacto.
  - Verificar: captura.
- [ ] **T2.8e** `[JOGO]` **Mão ocupada na Pira.**
  - Quando jogar: antes de voltar, ainda em Helheim.
  - O que fazer: clique na Pira com um bloco na mão principal; depois com uma pérola; depois
    agachado, com o bloco.
  - O que observar: nos dois primeiros casos nada acontece além da dica na tela; agachado, o bloco
    é colocado apoiado na Pira. A dica é legível no tamanho da sua tela?
  - Verificar: captura da dica.
- [ ] **T2.8f** `[JOGO]` **Orientação.**
  - Quando jogar: ao longo da sessão.
  - O que fazer: jogue sem reler as instruções.
  - O que observar: ao chegar, você entende para onde ir? Ao voltar, entende onde está? Alguma
    mensagem confusa ou sobrando?
  - Verificar: suas respostas em duas ou três linhas.
- [ ] **T2.8g** `[JOGO]` **Dois jogadores** (opcional; só se você puder abrir dois clientes em rede
  local).
  - Quando jogar: depois de T2.8d.
  - O que fazer: com um jogador em Helheim, o segundo atravessa e volta.
  - O que observar: os dois chegam sem se sobrepor; cada um volta para a própria fogueira; os blocos
    colocados pelo primeiro continuam lá.
  - Verificar: resposta e captura.
- [ ] **T2.9** Guardar as capturas da T2.8 em `docs/entregas/M1-T2-evidencias/`, uma por sub-item.
  **Verificar:** cada sub-item de T2.8 tem a captura ou o defeito registrado.
- [ ] **T2.10** Corrigir o que a verificação visual encontrar. **Verificar:** cada defeito com
  reprodução, correção e reconferência sua em jogo.
- [ ] **T2.11** Atualizar o `README.md`: estado real do projeto (M1-T1 aceita, M1 em andamento),
  atribuição conforme o `AGENTS.md` e tabela de documentos incluindo o mapa e esta checklist.
  **Verificar:** não restam "estado: planejamento" nem "o Neon especifica e revisa"; os links abrem.
- [ ] **T2.12** Atualizar `DESIGN.md` ("Produção") e `docs/BRIEFING.md` com uma nota de atribuição
  que preserve os créditos do que já foi feito. **Verificar:** as duas seções coerentes com o
  `AGENTS.md`, sem apagar a história da T1.
- [ ] **T2.13** Esvaziar `CrossTravel.PENDING` quando o servidor encerra. **Verificar:** cenário de
  teste com uma travessia pendente no encerramento; sem resíduo no reinício seguinte.
- [ ] **T2.14** Reexecutar a bateria do T1 sobre o código alterado. **Verificar:** 82/82 aprovadas e
  o JAR novo, na versão `0.1.2`, com o hash registrado.
- [ ] **T2.15** Registrar a entrega da T2 e a revisão em `docs/entregas/M1-T2-entrega.md`.
  **Verificar:** arquivos alterados, versão do JAR, evidências de cada item, defeitos, tempo,
  rodadas de correção, intervenções e cota.

## T3 · Estrada do Limiar

*Resolve as lacunas A8 e A9, e a parte externa de A1. Depende da T2.*
*Decisões: R4 e R7 logo no início; R1 até o meio da tarefa.*
*Aceite: da porta do abrigo, a torre e a fila de lápides estão visíveis; o marco aponta para a
torre; a escada do túmulo rachado conduz para dentro da muralha; nada flutua nem afunda em três
sementes; o reinício preserva tudo.*

- [ ] **T3.1** Abrir a ficha `docs/tarefas/M1-T3-estrada-do-limiar.md`. **Verificar:** comportamento
  esperado, cenário inicial, riscos e critérios escritos antes do código.
- [ ] **T3.2** Provar o caminho das estruturas (decisão técnica TD1): escrever uma estrutura
  pequena em texto, convertê-la em arquivo de estrutura e colocá-la no mundo. **Verificar:** com o
  servidor parado, `region_dump.py` encontra os blocos nas posições esperadas.
- [ ] **T3.3** Desenhar a planta da região em arquivo-texto versionado: abrigo, estrada, marco,
  túmulo rachado, muralha, grade, torre e pátio, com posições relativas ao abrigo. **Verificar:**
  a torre está na linha de visada da porta do abrigo; as distâncias constam na planta.
- [ ] **T3.4** Definir o ajuste ao terreno: como estrada e edificações se acomodam à altura e o que
  acontece no entorno imediato do abrigo. **Verificar:** regra escrita e aplicada em três sementes
  escolhidas pelo relevo no ponto: plana, inclinada e junto à água.
- [ ] **T3.5** Fixar a paleta de blocos do M1. **Verificar:** lista dos blocos de cada elemento e
  quais precisam de textura própria.
- [ ] **T3.6** `[DECISÃO R4, R7]` Construir o abrigo de coveiro. *Proposta: ele é o ponto de
  chegada, em madeira, com cama, mesa de trabalho, baú e barril, como na prancha `m1-02`.*
  **Verificar:** estrutura em arquivo; a travessia deposita o jogador dentro dele, de frente para a
  Pira de Retorno; blocos colocados por jogadores são preservados na reentrada.
- [ ] **T3.7** Construir o marco funerário. **Verificar:** estrutura em arquivo; a face com a
  inscrição aponta para a torre.
- [ ] **T3.8** Construir o túmulo rachado com a escada lateral. **Verificar:** estrutura em arquivo;
  a escada vai do lado de fora ao interior da muralha sem cavar.
- [ ] **T3.9** `[DECISÃO R4]` Construir a terceira estrutura menor. *Proposta: arco de procissão em
  ruínas, como na prancha `m1-02`.* **Verificar:** estrutura em arquivo, com a função definida
  (orientação da estrada).
- [ ] **T3.10** Pôr a estrada do abrigo à grade: piso contínuo, braseiros e lápides ao longo.
  **Verificar:** um script confirma o percurso livre do abrigo à grade, sem degrau maior que um
  bloco.
- [ ] **T3.11** Colocar as estruturas no mundo em posições fixas relativas ao abrigo, uma única vez
  por mundo. **Verificar:** presentes em três sementes; sem duplicação depois do reinício; edições
  de jogadores não são reconstruídas.
- [ ] **T3.12** `[DECISÃO R1]` Construir o túmulo do Overworld. *Proposta: versão mínima, com
  tumba, relevo, bacia de cinzas e fogueira das almas, como na prancha `m1-01`.* **Verificar:**
  estrutura em arquivo; relevo com textura própria.
- [ ] **T3.13** `[DECISÃO R1]` Colocar o túmulo no Overworld. **Verificar:** em três sementes há um
  túmulo ao alcance do ponto de renascimento (distância medida); os demais respeitam o
  espaçamento definido na ficha.
- [ ] **T3.14** Ampliar a bateria com as verificações da T3. **Verificar:** relatório aprovado nas
  três sementes, com a regressão do T1 verde.
- [ ] **T3.15** `[JOGO]` Percorrer a estrada em Sobrevivência. Marque este item quando T3.15a a
  T3.15e estiverem marcados.
  - Quando jogar: depois que eu avisar que T3.14 passou.
  - O que fazer: num mundo novo em Sobrevivência, atravesse e saia do abrigo. Vá até a grade sem
    cavar nem construir. Entre pela escada do túmulo rachado.
- [ ] **T3.15a** `[JOGO]` Da porta do abrigo, sem se mover: você vê a torre? E a fila de lápides?
  Verificar: captura.
- [ ] **T3.15b** `[JOGO]` A estrada se explica sozinha? Onde você hesitou ou errou o caminho?
- [ ] **T3.15c** `[JOGO]` O marco aponta para a torre? Você o notou antes de já saber o caminho?
- [ ] **T3.15d** `[JOGO]` Você encontraria a escada do túmulo rachado sem a dica? Ela conduz para
  dentro sem cavar?
- [ ] **T3.15e** `[JOGO]` Nada flutua nem afunda; os braseiros são visíveis de longe; a escala dos
  edifícios é confortável. Verificar: captura de um ponto alto.
- [ ] **T3.16** `[JOGO]` `[DECISÃO R1]` Túmulo do Overworld.
  - Quando jogar: junto com T3.15.
  - O que fazer: num mundo novo em Sobrevivência, encontre o túmulo partindo do ponto de
    renascimento. Se puder, peça a alguém que não leu o `DESIGN.md` para tentar também.
  - O que observar: o relevo (a mão soltando a pérola na chama) e a bacia de cinzas entregam o que
    fazer? O relevo é legível de perto e de longe?
  - Verificar: tempo até a travessia e o que no cenário entregou a solução.
- [ ] **T3.17** Corrigir os defeitos encontrados em jogo e na bateria. **Verificar:** cada um com
  reprodução, correção e reconferência.
- [ ] **T3.18** Registrar a entrega da T3 e a revisão. **Verificar:** `docs/entregas/M1-T3-entrega.md`
  completo, com tempo, rodadas, intervenções e cota.

## T4 · Casca da Necrópole

*Resolve as lacunas A1 e A4, e a D4. Depende da T3.*
*Decisões: R2 define o mobiliário dos encontros em T4.6; R3 define a faixa de gelo do pátio em
T4.7.*
*Aceite: percurso a pé do abrigo ao pátio em Sobrevivência sem cavar; a grade frontal impede a
passagem; a alma anda até a grade e para; com a conquista simulada por comando, ela atravessa e a
grade abre.*

- [ ] **T4.1** Abrir a ficha `docs/tarefas/M1-T4-casca-da-necropole.md`. **Verificar:** critérios
  escritos antes do código.
- [ ] **T4.2** Provar a ponte com o Blockbench operação por operação: criar arquivo, criar cubo,
  criar osso e pivô, aplicar textura, criar animação, exportar. **Verificar:** tabela com cada
  operação e o que de fato funcionou; para o que não funcionar, o caminho alternativo registrado
  (arquivo `.bbmodel` escrito por script).
- [ ] **T4.3** Provar o tempo de execução das animações (decisão técnica TD3). *Proposta: formato do
  Blockbench com biblioteca de animação; sem biblioteca disponível para o NeoForge 21.1.268, modelo
  Java com interpretador de quadros-chaves.* **Verificar:** decisão registrada com a evidência de
  carga no servidor de teste, sem erros.
- [ ] **T4.4** Modelar a alma: fonte editável, textura e animação de caminhar. **Verificar:**
  `.bbmodel` e textura versionados; a exportação carrega no servidor de teste sem erro.
- [ ] **T4.5** Registrar a entidade alma e fazê-la caminhar do ponto de partida até a grade, onde
  para. **Verificar:** cenário no harness com a posição final a até um bloco da grade e sem
  atravessá-la.
- [ ] **T4.6** Construir o interior: claustro, galeria de ossos, nichos e mausoléus, como na prancha
  `m1-03`. O mobiliário dos encontros aguarda R2. **Verificar:** estruturas em arquivo; um script
  confirma o percurso livre da escada lateral ao pátio.
- [ ] **T4.7** Construir o pátio das lápides: arena com lápides altas para abrigar o jogador e
  braseiros fixos. A faixa de gelo aguarda R3. **Verificar:** estrutura em arquivo; pelo menos quatro
  lápides na linha de investida.
- [ ] **T4.8** Construir torre sineira, muralha e grade frontal. **Verificar:** a torre está na linha
  de visada da porta do abrigo em três sementes; a grade fecha a passagem (geometria conferida por
  script).
- [ ] **T4.9** Estado da grade por conquista do mundo, mais um comando de teste que simula a
  conquista. **Verificar:** com a conquista a grade abre e a alma atravessa; sem ela, não; o estado
  sobrevive ao reinício.
- [ ] **T4.10** Ampliar o harness com cenários de entidade (surgimento, percurso, parada) e leitura
  de estado de mundo e de conquista. **Verificar:** o julgamento de cada cenário é independente do
  código do mod, como `Checks.java`.
- [ ] **T4.11** Rodar a bateria nas três sementes. **Verificar:** necrópole completa nas posições
  esperadas; percurso a pé livre; regressão verde.
- [ ] **T4.12** `[JOGO]` Percurso em Sobrevivência. Marque este item quando T4.12a a T4.12f estiverem
  marcados.
  - Quando jogar: depois que eu avisar que T4.11 passou.
  - O que fazer: atravesse, siga a estrada, entre pela escada lateral e chegue ao pátio sem cavar.
    Na volta, tente passar pela grade frontal.
- [ ] **T4.12a** `[JOGO]` O caminho da escada ao pátio é legível sem instrução? Onde você hesitou?
- [ ] **T4.12b** `[JOGO]` A grade frontal: você conseguiu passar por algum jeito (pulando,
  contornando, escalando)? Não deve dar.
- [ ] **T4.12c** `[JOGO]` A alma caminha e para na grade. Ela parece parada ali de propósito, ou
  travada? Verificar: captura.
- [ ] **T4.12d** `[JOGO]` Compare o claustro, a galeria de ossos e os nichos com a prancha `m1-03`:
  proporção, largura dos corredores, altura. Algum espaço parece apertado ou vazio demais?
- [ ] **T4.12e** `[JOGO]` Luz: os braseiros iluminam o que precisam? Há trecho escuro demais, que
  exija tocha?
- [ ] **T4.12f** `[JOGO]` Nada flutua nem afunda no terreno, por dentro e por fora.
- [ ] **T4.13** `[JOGO]` Modelo e animação da alma em jogo.
  - Quando jogar: na mesma sessão de T4.12.
  - O que fazer: acompanhe a alma andando, de perto e de longe.
  - O que observar: aparência, movimento contínuo, sem partes esticadas ou tremendo, escala
    coerente com a de um jogador.
  - Verificar: captura e resposta.
- [ ] **T4.14** Corrigir os defeitos encontrados. **Verificar:** reprodução, correção e
  reconferência.
- [ ] **T4.15** Registrar a entrega da T4 e a revisão. **Verificar:**
  `docs/entregas/M1-T4-entrega.md` completo.

## T5 · Ferro Sepulcral e Lança de Cortejo

*Resolve as lacunas A6 e A7. Depende da T3.*
*Decisões do responsável: nenhuma. A decisão técnica TD5 fixa a origem da lança (proposta: minério
na região, lança fabricada no abrigo).*
*Aceite: ferro sepulcral em quantidade útil em três sementes; a lança atinge dois alvos alinhados e
  não um terceiro fora da linha; durabilidade e reinício conferidos.*

- [ ] **T5.1** Abrir a ficha `docs/tarefas/M1-T5-ferro-sepulcral-e-lanca.md`. **Verificar:**
  critérios escritos antes do código.
- [ ] **T5.2** Provar o caminho dos itens: um item com textura própria, modelo, nome traduzido e
  aba criativa. **Verificar:** `validate_assets.py` ampliado aprova os recursos do JAR; o item
  aparece no jogo.
- [ ] **T5.3** Criar as texturas e o item do ferro sepulcral (minério e matéria-prima). **Verificar:**
  sem textura ausente em jogo.
- [ ] **T5.4** Gerar o minério no bioma. **Verificar:** contagem por chunk em três sementes dentro
  da faixa definida na ficha.
- [ ] **T5.5** Deixar ferro sepulcral à vista na região. *Proposta: veios expostos ao longo da estrada
  e recompensa garantida nos túmulos.* **Verificar:** quem percorre a estrada encontra sem cavar;
  medido em três sementes.
- [ ] **T5.6** Criar a lança: textura, modelo em primeira e terceira pessoa, nome. **Verificar:**
  sem modelo ausente em jogo.
- [ ] **T5.7** Dar alcance maior à lança. *Proposta: 3,5 blocos, contra cerca de 3 da espada.*
  **Verificar:** no harness, um alvo a 3,5 blocos é atingido pela lança e não pela espada de ferro.
- [ ] **T5.8** Fazer a lança atingir alvos alinhados. **Verificar:** no harness, dois alvos na mesma
  linha caem num golpe só; um terceiro fora da linha não é atingido.
- [ ] **T5.9** Definir dano, velocidade de ataque e durabilidade iniciais. **Verificar:** tabela de
  dano por segundo comparada com a espada de ferro; valores registrados como iniciais.
- [ ] **T5.10** Criar a receita e a sua descoberta. **Verificar:** a receita carrega sem erro no log
  do servidor; a fabricação é conferida em jogo em T5.12.
- [ ] **T5.11** Conferir a persistência. **Verificar:** depois do reinício a lança continua no
  inventário; na morte, ela cai como qualquer item.
- [ ] **T5.12** `[JOGO]` Minerar, fabricar e usar a lança.
  - Quando jogar: depois que eu avisar que T5.11 passou.
  - O que fazer: reúna ferro sepulcral na região, fabrique a lança no abrigo e ataque duas
    criaturas em fileira e uma isolada.
  - O que observar: a textura da lança na mão, o peso do golpe, o alcance que você sente, o retorno
    visual quando a fileira é atingida. Ela parece feita de ferro sepulcral?
  - Verificar: capturas e resposta.
- [ ] **T5.13** Corrigir os defeitos encontrados. **Verificar:** reprodução, correção e
  reconferência.
- [ ] **T5.14** Registrar a entrega da T5 e a revisão. **Verificar:**
  `docs/entregas/M1-T5-entrega.md` completo.

## T6 · Cão da Pira

*Resolve as lacunas A2, A3 e A11. Depende da T4 e da T5.*
*Decisões: R6 antes de T6.10, R3 antes de T6.11, R2 antes de T6.12, R5 antes de T6.13.*
*Aceite: há um sinal próprio antes de cada investida; a investida é em linha reta; a colisão com a
lápide causa atordoamento; quem sai da linha não é atingido; a morte do jogador reinicia a luta; a
vitória grava a conquista do mundo e sobrevive ao reinício; você confirma, em jogo, que o sinal se
lê.*

- [ ] **T6.1** Abrir a ficha `docs/tarefas/M1-T6-cao-da-pira.md`, com os critérios de legibilidade
  escritos antes da implementação. *Proposta inicial: antecipação de 12 a 20 ticks e atordoamento de
  60 a 100 ticks, a ajustar nos testes.* **Verificar:** os critérios na ficha antes de qualquer
  código do chefe.
- [ ] **T6.2** Modelar o Cão da Pira: fonte editável com pivôs e textura, conforme as pranchas
  `m1-07` a `m1-11`. **Verificar:** `.bbmodel` e textura versionados; a exportação carrega sem erro.
- [ ] **T6.3** Animar a fase cinza: parada, antecipação, investida, impacto e atordoamento,
  recuperação e ceifa. **Verificar:** cada animação nomeada na fonte; a conferência em jogo fica em
  T6.16.
- [ ] **T6.4** Registrar a entidade: vida, dano, velocidade e caixa de colisão. **Verificar:** surge
  no servidor de teste sem erro; a caixa é compatível com o modelo.
- [ ] **T6.5** Criar o sistema de pegadas (decisão técnica TD4). *Proposta: marcas temporárias no
  piso, sem colisão, dentro do raio dos braseiros acesos.* **Verificar:** no harness, marcas perto
  do braseiro aceso, nenhuma longe dele nem com ele apagado, e todas sumindo no tempo previsto.
- [ ] **T6.6** Programar a antecipação: postura, som e pegadas na linha antes de cada investida.
  **Verificar:** no harness, o tempo entre o início do sinal e o movimento fica na faixa da ficha.
- [ ] **T6.7** Programar a investida: linha reta; colisão com lápide causa atordoamento; colisão com
  jogador causa dano. **Verificar:** no harness, duração do atordoamento medida; jogador fora da
  linha não recebe dano.
- [ ] **T6.8** Programar a ceifa: aviso e varredura quando o jogador fica no flanco. **Verificar:**
  no harness, janela de aviso medida; dano só dentro do arco.
- [ ] **T6.9** `[JOGO]` Ler a antecipação. É o item central do marco. Marque quando T6.9a a T6.9f
  estiverem marcados.
  - Quando jogar: assim que eu avisar que T6.6 e T6.7 passaram no harness. Jogue antes de ler a
    ficha.
  - O que fazer: entre no pátio e provoque cinco investidas: fique na linha em duas e saia em três.
- [ ] **T6.9a** `[JOGO]` Você percebeu o aviso antes de o cão se mover? O que o entregou: postura,
  som ou pegadas?
- [ ] **T6.9b** `[JOGO]` As pegadas dizem para onde vai a investida?
- [ ] **T6.9c** `[JOGO]` Nas três em que você tentou sair, deu tempo?
- [ ] **T6.9d** `[JOGO]` A batida na lápide é legível (pedra rachando, cão atordoado)? Quanto tempo
  você teve para revidar?
- [ ] **T6.9e** `[JOGO]` Alguma investida pareceu injusta, sem aviso ou com aviso que você não viu?
- [ ] **T6.9f** `[JOGO]` O cão se parece com o das pranchas `m1-07` a `m1-11`? Verificar: captura.
- [ ] **T6.10** `[DECISÃO R6]` Programar a convocação e os limites da arena. *Proposta: braseiro
  central no pátio; a luta reinicia quando o pátio fica sem combatentes.* **Verificar:** no harness,
  a luta não começa sem a convocação; ao esvaziar o pátio, o chefe volta ao estado inicial com a
  vida cheia.
- [ ] **T6.11** `[DECISÃO R3]` Fase geada. *Proposta: extensão, com muda, sopro e salto, e um
  braseiro que se apaga.* **Verificar:** critérios próprios na ficha e cenários no harness.
- [ ] **T6.12** `[DECISÃO R2]` Encontros intermediários. *Proposta: só Palmas do Ossário, com
  modelo, animação e ataque em fileira.* **Verificar:** critérios próprios na ficha e cenários no
  harness.
- [ ] **T6.13** `[DECISÃO R5]` Ligar a vitória à conquista do mundo. *Proposta: nenhum item único cai
  do chefe; a recompensa é reivindicada depois, em T7.5.* **Verificar:** no harness, a vitória grava
  a conquista; ela sobrevive ao reinício; o chefe não reaparece.
- [ ] **T6.14** Montar o harness de combate: cenários com tempos, dano, reinício da luta e
  persistência da conquista. **Verificar:** relatório aprovado, com a regressão verde.
- [ ] **T6.15** `[JOGO]` Luta completa em Sobrevivência, com a lança.
  - Quando jogar: depois de T6.9 e de T6.14.
  - O que fazer: convoque, lute até vencer; depois repita e deixe-se morrer uma vez.
  - O que observar: duração da luta, dificuldade, se aproximar do flanco é punido pela ceifa, e o
    que acontece depois da morte.
  - Verificar: duração anotada, capturas e resposta.
- [ ] **T6.16** `[JOGO]` Modelo e animações do chefe em jogo.
  - Quando jogar: na mesma sessão.
  - O que fazer: observe o cão parado, na antecipação, na investida e atordoado.
  - O que observar: partes esticadas, tremido, pés afundando no chão, caixa de colisão maior ou
    menor que o modelo.
  - Verificar: captura de cada pose.
- [ ] **T6.17** Corrigir os defeitos encontrados. **Verificar:** reprodução, correção e
  reconferência.
- [ ] **T6.18** Registrar a entrega da T6 e a revisão. **Verificar:**
  `docs/entregas/M1-T6-entrega.md` completo.

## T7 · Lanterna de Vigília

*Resolve as lacunas A5 e A11. Depende da T6.*
*Decisões: R5 antes de T7.5.*
*Aceite: pegadas e inscrições invisíveis sem a lanterna e visíveis com ela na mão secundária; quem
lutou, quem chegou depois e quem perdeu a lanterna conseguem obtê-la; o reinício entre a vitória e a
reivindicação não perde nada.*

- [ ] **T7.1** Abrir a ficha `docs/tarefas/M1-T7-lanterna-de-vigilia.md`, com a definição observável
  de "revelar": o quê, a que distância e em que condição. **Verificar:** a definição na ficha antes
  do código.
- [ ] **T7.2** Criar a lanterna: textura, modelo na mão e no chão, nome; funciona na mão secundária;
  ilumina ao redor de quem a carrega. **Verificar:** nível de luz medido no servidor com e sem a
  lanterna na mão secundária.
- [ ] **T7.3** Programar a revelação: pegadas, inscrições e caminhos que só aparecem com a lanterna
  por perto, além do que os braseiros já revelam. **Verificar:** no harness, o estado revelado muda
  conforme a lanterna e a distância definida na ficha.
- [ ] **T7.4** Criar as inscrições: blocos de parede com inscrição na necrópole e no marco, com as
  duas rotas (barco e fornalha, como na prancha `m1-12`). **Verificar:** versões apagada e revelada,
  sem textura ausente.
- [ ] **T7.5** `[DECISÃO R5]` Programar a reivindicação da recompensa. *Proposta: um ponto de
  reivindicação (o braseiro central) depois da conquista; uma lanterna por jogador; repetível depois
  de perda; sem duplicar.* **Verificar:** no harness, quem lutou e quem não lutou recebem cada um a
  sua; reivindicar duas vezes não duplica.
- [ ] **T7.6** Abrir a grade depois da vitória e fazer a alma atravessar. **Verificar:** cenário com
  a alma do lado de dentro depois da conquista.
- [ ] **T7.7** Conferir a persistência entre a vitória e a reivindicação. **Verificar:** leitura em
  disco com o servidor parado e reconexão sem perda.
- [ ] **T7.8** Rodar a bateria com os cenários da T7. **Verificar:** relatório aprovado, com a
  regressão verde.
- [ ] **T7.9** `[JOGO]` Revelar com e sem a lanterna.
  - Quando jogar: depois que eu avisar que T7.8 passou.
  - O que fazer: percorra a necrópole duas vezes, sem a lanterna e com ela na mão secundária.
  - O que observar: o que muda de uma vez para a outra; as pegadas e as inscrições ficam legíveis;
    abrir mão do escudo pesa na decisão; a inscrição das duas rotas se entende.
  - Verificar: capturas dos dois percursos no mesmo ponto.
- [ ] **T7.10** `[JOGO]` A alma atravessa e a grade abre.
  - Quando jogar: na mesma sessão.
  - O que fazer: vença o chefe, reivindique a lanterna e volte à grade.
  - O que observar: você percebe que a alma passou? A transformação comunica que a estrada foi
    restaurada? Verificar: captura.
- [ ] **T7.11** `[JOGO]` `[DECISÃO R5]` Perder a lanterna e obtê-la de novo.
  - Quando jogar: na mesma sessão.
  - O que fazer: morra com a lanterna e siga o caminho de recuperação.
  - O que observar: você soube o que fazer para recuperá-la? O caminho é curto demais ou longo
    demais?
- [ ] **T7.12** Corrigir os defeitos encontrados. **Verificar:** reprodução, correção e
  reconferência.
- [ ] **T7.13** Registrar a entrega da T7 e a revisão. **Verificar:**
  `docs/entregas/M1-T7-entrega.md` completo.

## T8 · Fechamento do M1

*Resolve as lacunas B2 a B5. Depende da T7.*
*Aceite: uma partida completa em Sobrevivência, do mundo novo ao retorno, com evidência gravada;
bateria ampliada com a regressão do T1 verde; decisão de aceite do marco registrada.*

- [ ] **T8.1** Abrir a ficha `docs/tarefas/M1-T8-fechamento.md` com a lista de conferência do
  marco: a linha do briefing e os oito passos do ciclo de evidência.
- [ ] **T8.2** Montar o roteiro único ponta a ponta na bateria: atravessar, percorrer, obter a
  lança, vencer, reivindicar e voltar, com reinício entre etapas. **Verificar:** relatório aprovado.
- [ ] **T8.3** Rodar a bateria estrutural nas três sementes. **Verificar:** um relatório por semente,
  todos aprovados.
- [ ] **T8.4** Inspecionar o JAR final. **Verificar:** `validate_assets.py` ampliado e varredura das
  chaves de tradução sem nenhuma falta; nenhum recurso provisório.
- [ ] **T8.5** `[JOGO]` Partida completa em Sobrevivência, do mundo novo ao retorno.
  - Quando jogar: depois que eu avisar que T8.2 a T8.4 passaram.
  - O que fazer, na ordem: comece um mundo novo; encontre o túmulo e atravesse; siga a estrada e
    entre na necrópole; reúna ferro sepulcral e fabrique a lança; vença o Cão da Pira; reivindique a
    lanterna; veja a alma atravessar; volte pela Pira de Retorno. Grave em vídeo ou tire captura de
    cada etapa.
  - O que observar: algum momento em que você não sabia o que fazer; algo que precisou fazer fora do
    previsto (cavar, construir, usar comando); o trecho mais divertido e o mais cansativo.
  - Verificar: gravação ou capturas, e as suas respostas.
- [ ] **T8.6** `[JOGO]` `[DECISÃO R5, R7]` Morte e recuperação.
  - Quando jogar: depois de T8.5.
  - O que fazer: morra durante a luta; depois morra com a lanterna no inventário.
  - O que observar: o que acontece com a luta e com os itens; você consegue voltar a Helheim e
    recuperar o que perdeu?
- [ ] **T8.7** `[JOGO]` `[DECISÃO R5]` Entrada tardia.
  - Quando jogar: depois de T8.5, com um segundo jogador que nunca lutou.
  - O que fazer: faça o segundo jogador atravessar depois da vitória.
  - O que observar: ele consegue a lanterna sem repetir a luta? Entende o que já aconteceu no mundo?
- [ ] **T8.8** `[JOGO]` Dois clientes em rede real.
  - Quando jogar: junto com T8.7, se você puder abrir dois clientes.
  - O que fazer: os dois atravessam, lutam juntos e cada um volta pela própria fogueira.
  - O que observar: atraso, dessincronia da investida ou da lanterna, e se cada um voltou ao lugar
    certo.
- [ ] **T8.9** Atualizar a documentação do marco: `README.md`, mapa e checklist; novo número de
  versão do mod. **Verificar:** versão do JAR final registrada e marcada com tag no Git.
- [ ] **T8.10** `[DECISÃO DO RESPONSÁVEL]` Aceite do M1 contra a linha do briefing. **Verificar:**
  decisão registrada na entrega da T8.
- [ ] **T8.11** Registrar a entrega da T8 com tempo, rodadas de correção, intervenções e cota.

## O que vem em seguida

1. **Com você agora:** T2.4 (confirmar ou não o envio ao GitHub) e T2.8 (a verificação visual da
   travessia, se você já tiver um cliente NeoForge 21.1.x).
2. **Com você antes da T3:** as decisões R4 e R7.
3. **Comigo, assim que você abrir a sessão de desenvolvimento:** T2.5 a T2.7, depois T2.9 na
   sequência da checklist.

## Envio ao GitHub (T2.4)

O repositório `https://github.com/GustavoFCoelho/HelHeim` existe, está vazio e é **público**. Parei
antes de enviar porque o `AGENTS.md` condiciona publicação externa a pedido seu, e tornar algo
público não tem volta prática. O que seria publicado:

- todo o código do mod e do harness de teste;
- os documentos, inclusive as entregas com tempo, custo estimado e consumo de tokens;
- as 38 pranchas conceituais (cerca de 104 MB);
- o JAR `0.1.1` guardado junto às evidências.

Antes do primeiro commit fiz uma varredura de padrões de chave e de token nos arquivos versionados:
nada encontrado. O repositório não tem arquivo de licença; o `neoforge.mods.toml` declara "All
Rights Reserved".

Para eu enviar: confirme aqui, ou avise se preferir tornar o repositório privado antes.
