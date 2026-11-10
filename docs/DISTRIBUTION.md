# Distribuição segura: referência privada e projeto público do aluno

## Decisão

`carloshgalves/TrafficLab` é o **repositório privado canônico**, contendo implementação docente, checkpoints de recuperação e processo de exportação. O repositório público do aluno será criado **depois**, de modo independente e com histórico Git novo, apenas com os arquivos permitidos.

Não fazer fork, mirror, push de branches privadas, alteração de visibilidade do repositório de referência ou cópia de `.git` para o público. Não criar o segundo repositório antes da validação do exportador.

## Pacotes resultantes

**Professor (restrito):** solução completa; testes de referência; snapshots CP3–CP6; orientações de mediação; chave de correção dos materiais conceituais; scripts de geração.

**Aluno/público:** Main, PainelTransito, MotorSimulacao, ConfiguracaoTrafficLab, Direcao, TesteSemaforo, stubs explicitamente autorizados, testes educativos e instruções; sem respostas, sem CP3–CP6 resolvidos, sem avaliações com gabarito.

## Exportador (a construir)

1. Partir de um diretório temporário **vazio** fora do Git.
2. Copiar via **lista positiva** apenas os arquivos explicitamente aprovados (não exportar tudo e depois apagar).
3. Substituir classes de exercício por esqueletos-curados e contratos, não por remoção heurística de código-fonte.
4. Não exportar `.git`, credenciais, configuração privada, testes docentes, soluções, avaliações com respostas ou históricos.
5. Executar varredura de conteúdo e caminhos proibidos; falhar fechado se um caminho desconhecido surgir.
6. Compilar o projeto inicial e executar smoke tests de abertura/etapas; confirmar que lacunas didáticas permanecem.
7. Gerar relatório/manifesto: arquivos, hashes, data, versão de origem, testes executados.
8. Exigir **aprovação manual** para criar/publicar o repositório público e para cada atualização de distribuição. Não publicar automaticamente nem usar token de escrita público no pipeline inicial.
9. Inicializar o pacote validado em um **novo repositório Git sem pais comuns** com o repositório privado.

## Política de checkpoints

CP1/CP2 são artefatos conceituais, não código. CP3–CP6 resolvidos são **exclusivos do professor**. A distribuição para alunos contém apenas exercícios, estrutura inicial e testes públicos. O desafio dos pedestres não possui checkpoint resolvido distribuído.

## Regras de conferência

- Comparar a lista produzida com whitelist versionada.
- Testar que nenhum código-resposta ou texto docente proibido aparece no conteúdo.
- Validar que README público não linka a repositório ou materiais restritos.
- Inspecionar o histórico de commits do repositório público em busca de objetos da solução.
- Auditar diferenças entre pacote exportado e repositório público antes de push.
- Acesso a repositório privado/soluções por colaboradores apenas quando necessário; compartilhamento docente por mecanismo autorizado.

**A exclusão posterior de arquivos públicos não recupera confidencialidade.** O segredo deve ser preservado antes do primeiro push.

## Implementação do exportador (pré-publicação)

A pasta `templates/aluno` contém os arquivos de exercício curados, e `scripts/exportar_aluno.py` copia seis classes de infraestrutura explicitamente permitidas, sem incorporar respostas do diretório privado `src` nos arquivos pedagógicos. O pacote é compilado e validado em um diretório temporário antes de ser entregue em pasta nova, com hashes SHA-256 dos arquivos permitidos. Testes adversariais ficam em `scripts/test_exportar_aluno.py`. **Até a aprovação do usuário e do professor, não criar nem publicar o repositório público**; consultar [STARTER_ALUNO.md](STARTER_ALUNO.md).
