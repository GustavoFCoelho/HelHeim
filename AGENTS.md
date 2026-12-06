# Regras do projeto Helheim

## Escopo da sessão

Um pedido de documentação autoriza editar documentos. A implementação do mod, a instalação de ferramentas e a execução de builds começam na sessão de desenvolvimento autorizada pelo responsável.

## Responsabilidades

| Participante | Responsabilidade |
|---|---|
| Responsável pelo projeto | Autoriza o início, define a direção do jogo e decide mudanças relevantes de escopo. |
| GLM 5.4 | É o único agente do projeto. Planeja os marcos, especifica e prioriza as tarefas, define os critérios de aceite e escolhe a solução técnica. Cria e integra código, arte, modelos, animações e conteúdo de mundo. Executa builds e testes, revisa as próprias entregas, corrige defeitos e mantém a documentação. |

Esta atribuição vale para todo o trabalho futuro, inclusive tarefas que documentos anteriores atribuíam ao Neon. Os materiais existentes conservam seus créditos originais, incluindo as artes de pré-produção do Codex.

Ao abrir uma tarefa, o GLM registra o comportamento esperado e como verificá-lo. Ao revisar a entrega, compara o resultado observado com o critério definido. Se encontrar um defeito, registra como reproduzi-lo, faz a correção e repete a verificação. Se o GLM ficar indisponível, a tarefa fica pendente para retomada pelo próprio GLM.

## Ferramentas e autoria

- O GLM usa Blockbench para geometria, pivôs, textura e animação quando apropriado. Pode usar Blender para modelagem, inspeção de proporções, animação ou vistas de revisão. Escolher a ferramenta conforme o asset. Não é preciso duplicar todo modelo em dois formatos.
- A capacidade da ponte deve ser verificada por operação. Abrir o Blockbench, gerar um arquivo ou acionar uma geometria predefinida comprova apenas aquela operação. Para avaliar criação, conservar a fonte editável criada pelo GLM e a evidência do resultado dentro do Minecraft.
- Usar a chave do Coding Plan a partir de GLM_API_KEY no ambiente do processo. Manter valores de credenciais fora de prompts, configurações versionadas, logs e commits.
- Trabalhar em D:\Git\Helheim. Usar mundos de teste para ensaios que modificam terreno ou progresso. Publicação externa e distribuição do mod dependem de pedido do responsável.

## Critérios de revisão

1. Avaliar o compromisso definido para a tarefa. Um build confirma compilação. Um teste de registro confirma carregamento. Legibilidade de um golpe exige observação em jogo.
2. Distinguir o que o GLM entregou, o que foi executado, o que falhou e o que ainda precisa de verificação. Relatar limitações de acesso ao cliente ou ao multiplayer.
3. Ao revisar progressão, conferir os pré-requisitos por conquista do mundo, incluindo entrada tardia de um jogador, recuperação de ferramenta perdida e reinício entre duas etapas.
4. Registrar tempo, rodadas de correção, intervenções e consumo de cota quando observável. Se o painel for compartilhado ou o consumo não puder ser atribuído à tarefa, anotar isso.
5. Manter sete dungeons e sete chefes como escopo da campanha. O primeiro marco entrega uma aventura menor para validar a produção. Mudanças no total de regiões, na estrutura de progressão ou na atribuição do projeto ao GLM cabem ao responsável.
