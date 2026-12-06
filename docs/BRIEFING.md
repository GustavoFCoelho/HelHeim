# Briefing para a sessão com o Neon

O briefing inicial emitido pelo Gemini 4 Neon cobre fundação e persistência, recursos e estruturas, campanha ramificada e revisão em servidor dedicado. Os marcos abaixo distribuem essas frentes em entregas jogáveis para que a criação e o retrabalho do GLM possam ser comparados.

| Marco | Entrega esperada do GLM | Evidência para o Neon |
|---|---|---|
| M1 · Da pira à necrópole | Primeiro build, entrada e retorno, uma região, Cão da Pira com fonte editável e integração, lanterna, uma arma e três estruturas menores. | Começar em sobrevivência, atravessar, ler a antecipação da investida, vencer, obter a recompensa e voltar. Reiniciar dentro da dimensão e conferir inventário e alteração de terreno. |
| M2 · As duas estradas | Estaleiro e Forja, Barqueiro e Ferreiro, corrente e tenaz, recursos e usos fora das arenas. | Usar dois mundos para começar pelas rotas opostas. Verificar que as recompensas mudam a exploração e que nenhuma rota exige a ferramenta da outra. |
| M3 · Repetição em escala | Prisão, Mosteiro, encontros completos, quatro minérios, armas e doze famílias de estruturas menores. | Abrir um save do M2 e encontrar o conteúdo novo em chunks novos. Comparar tempo e correções por dungeon. Em três sementes, conferir acesso físico, loot, encaixe no terreno e orientação dos marcos. |
| M4 · Campanha integral | Cidadela, Salão, recompensas finais, restauração visível e viagem aos santuários. | Concluir as duas ordens num servidor dedicado com o JAR distribuído. Verificar morte durante combate, reinício, entrada tardia e disputa simultânea por recompensas. Inspecionar recursos ausentes ou provisórios. |

## Primeira tarefa sugerida

**Travessia pela pira.** Um jogador em sobrevivência usa uma pérola do End na fogueira das almas e chega a um abrigo em Helheim. Ele consegue voltar desde a primeira visita. O jogador que entra em seguida também tem retorno seguro. O GLM escolhe como implementar a interação, o vínculo com a origem e a seleção do destino.

**Aceite observável.** Com inventário conhecido, entrar, colocar um bloco junto ao abrigo, salvar e reiniciar ainda na dimensão. Confirmar posição segura, inventário e bloco. Voltar ao ponto de origem e repetir com uma segunda fogueira. Guardar a versão do JAR e o registro dos cenários executados.

## Ficha breve de tarefa

| Na abertura, pelo Neon | Na entrega, pelo GLM e pelo revisor |
|---|---|
| Identificador, marco e comportamento esperado pelo jogador | Arquivos alterados, autoria e ferramentas utilizadas |
| Dependências, cenário inicial e critérios observáveis | Versão testada e evidência de cada cenário |
| O que pertence a uma tarefa posterior | Defeitos, correções, intervenções, tempo e cota observável |
| Riscos específicos, como perda da recompensa ao morrer | Decisão do Neon: aceita, devolvida para correção ou pendente de verificação |

As notas de revisão devem permitir que outra pessoa reproduza o problema. Por exemplo, se a corrente falhar depois de relogar, registrar o mundo, o ponto de ancoragem, o estado anterior e o que aconteceu na segunda tentativa.
