# TrafficLab

Material instrucional para estudantes do Ensino Médio Técnico em Informática: construção orientada de um simulador de trânsito de um cruzamento para estudar **Programação Orientada a Objetos (POO)** e **máquinas de estados**.

> **Repositório privado de desenvolvimento e referência docente.** Não distribuir o endereço, os arquivos deste repositório ou seu histórico aos estudantes. O projeto do aluno será exportado para um repositório público **independente**, com implementações substituídas por esqueletos.

## Objetivos e público

- Público previsto: 2ª série do Ensino Médio Técnico em Informática da ECIT Dom Marcelo Pinto Carvalheira (Guarabira/PB), sujeito à confirmação no momento de aplicação.
- Organização: duplas ou trios, com alternância de papéis.
- Sequência proposta: **oito aulas de 50 minutos**, preferencialmente quatro encontros duplos.
- Conteúdos: classes, objetos, construtores, atributos privados, métodos, encapsulamento, enumerações, estado, evento, transição, coordenação, interação e testes.

## Caminho de aprendizagem

| Aula | Entrega |
|---|---|
| 1 | CP1: modelagem inicial, sem código |
| 2 | CP2: diagrama e tabela de transições, sem código |
| 3 | CP3: classe `Semaforo` em Java |
| 4 | CP4: cruzamento coordenado por `ControladorTrafego` |
| 5 | CP5: classe `Veiculo` e movimentação |
| 6 | CP6: versão mínima funcional com parada e retomada |
| 7 | desafio de pedestres (plano de implementação; implementação parcial/completa conforme desempenho) |
| 8 | testes, demonstração e avaliação |

Os CP3–CP6 terão versões de recuperação **reservadas ao professor**. O desafio final não terá uma solução entregue previamente aos alunos.

## Tecnologia

- Java, com **compatibilidade mínima proposta de JDK 17** (confirmar JDK disponível na escola antes da aplicação).
- Interface gráfica simples em Swing/Java2D, entregue pronta aos estudantes.
- Simulação local e sem dependências externas obrigatórias.
- Classes do domínio e comportamento construídos progressivamente pelos alunos.

## Estado atual

**Fase: implementação técnica da referência privada.** A infraestrutura, o CP3 (semáforos), o CP4 (controlador) e o CP5 (veículos) foram integrados. O CP6 acrescenta parada antes da linha, retomada no verde e saída da interseção, preservando as demonstrações anteriores. **A lógica do CP6 foi homologada; a melhoria de velocidade e suavização visual (#25) aguarda nova homologação. Ainda faltam os checkpoints de recuperação, o projeto público do aluno e o exportador.** A aplicação é um modelo educacional simplificado, não um simulador de engenharia de tráfego.

## Documentação interna

- [Plano de trabalho](docs/PROJECT_PLAN.md)
- [Arquitetura](docs/ARCHITECTURE.md)
- [Distribuição professor/aluno e segurança](docs/DISTRIBUTION.md)
- [Critérios de homologação](docs/ACCEPTANCE.md)
- [Decisões registradas](docs/DECISIONS/README.md)
- [Rastreabilidade com os documentos do Drive](docs/SOURCE_OF_TRUTH.md)
- [Checkpoint 3 — Semáforo e demonstração](docs/CP3.md)
- [Checkpoint 4 — Controlador e fases coordenadas](docs/CP4.md)
- [Checkpoint 5 — Veículos em movimento](docs/CP5.md)
- [Checkpoint 6 — Obediência aos semáforos](docs/CP6.md)

**Regra de publicação:** nenhum código-resposta ou checkpoint resolvido é publicado diretamente a partir deste histórico. A distribuição pública será gerada a partir de uma lista positiva de arquivos, verificada antes do envio e inicializada em repositório Git limpo.

## Projeto inicial do aluno (pré-publicação)

O [esqueleto pedagógico](docs/STARTER_ALUNO.md) e o gerador por lista positiva estão em desenvolvimento nesta base privada. Os arquivos da pasta `templates/aluno` **não são o gabarito**; a solução de referência permanece em `src`. A distribuição do aluno só deve ser feita após a compilação, revisão humana e aprovação do professor. A documentação explica como mostrar o simulador completo no vídeo de avaliação e o starter incompleto em separado.
