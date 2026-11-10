# Arquitetura técnica

## Restrições

- Um cruzamento, eixos Norte–Sul e Leste–Oeste, quatro semáforos, fluxo sem conversões.
- Java com compatibilidade mínima proposta para JDK 17; Swing/Java2D da biblioteca padrão; execução sem rede, sem dependências externas obrigatórias.
- A interface e o motor de execução são infraestrutura **fornecida**; o aluno implementa principalmente o domínio.
- Alunos não devem programar paintComponent, Graphics2D, gerenciamento de threads, temporizador, geração de veículos ou transformação gráfica de coordenadas.

## Camadas

| Componente | Responsabilidade | Distribuição |
|---|---|---|
| Main | inicialização | fornecido |
| PainelTransito | desenho, indicadores e comandos simples | fornecido |
| MotorSimulacao | relógio lógico, atualizações e controles da simulação | fornecido |
| CenarioVeiculos | geração, lista, espaçamento e remoção simplificados de veículos | fornecido |
| ConfiguracaoTrafficLab | dimensões, linha de parada e parâmetros fixos | fornecido |
| Direcao | lado de entrada no cruzamento: norte, sul, leste ou oeste | fornecido |
| TesteSemaforo | demonstra estados independentes antes do controlador | fornecido, aula 3 |
| EstadoSemaforo | enum VERMELHO/AMARELO/VERDE | aluno, aula 3 |
| Semaforo | estado individual, construtor e métodos | aluno, aula 3 |
| FaseCruzamento | enum fases globais | aluno, aula 4 |
| ControladorTrafego | ordena fases, altera semáforos, informa fluxos liberados | aluno, aula 4 |
| Veiculo | atributos e comportamento de deslocamento | aluno, aulas 5–6 |

Nomes e assinaturas finais serão congelados após um protótipo de ponta a ponta. Evitar expor múltiplas versões incompatíveis ao estudante.

## Máquina de estados de referência

NORTE_SUL_VERDE → NORTE_SUL_AMARELO → TODOS_VERMELHOS_1 → LESTE_OESTE_VERDE → LESTE_OESTE_AMARELO → TODOS_VERMELHOS_2 → repetir.

**Invariante:** não é permitido liberar simultaneamente os eixos conflitantes. O `Semaforo` não decide a fase global. O `ControladorTrafego` não desenha pixels e oferece consulta de estado/fluxo por `Direcao`, sem expor referências mutáveis aos sinais internos. O modo de demonstração independente da Aula 3 continua acessível com `Main --aula3`.

## Modelagem da movimentação

Cada Veiculo mantém posição longitudinal, direção, velocidade e eventual condição de parada. A visualização projeta direção + posição em coordenadas de tela. Antes da linha de parada, veículos não devem avançar para o cruzamento se o fluxo estiver bloqueado; veículos que já iniciaram a travessia não podem parar no meio. O motor fornecido controla geração e espaçamento mínimos, evitando tornar física/colisão um requisito de POO.

A simulação deve permitir execução contínua, pausa, avanço manual de um passo e reinício. Preferir tempo lógico determinístico para testes repetíveis. Eventuais callbacks Swing não devem atualizar a lógica de forma não controlada.

## Progressão didática e compatibilidade

- Aula 1: modelagem em papel; sem programa.
- Aula 2: diagrama e tabela de transições; sem programa.
- Aula 3: janela com semáforos lidos de Semaforo e rotina temporária TesteSemaforo (ver [CP3](CP3.md)). Sem coordenação global: eventuais verdes conflitantes são intencionais nesta aula.
- Aula 4: entrada de ControladorTrafego; seis fases coordenadas sem veículos (ver [CP4](CP4.md)).
- Aula 5: Veiculo e movimento básico propositalmente sem obedecer aos sinais (ver [CP5](CP5.md)); o cenário fornecido gera e remove os objetos.
- Aula 6: veículo observa o controlador e só ultrapassa a linha durante o verde, retomando após liberação e terminando a travessia iniciada (ver [CP6](CP6.md)). A lista, os intervalos e o desenho continuam fornecidos.

**Ponto crítico a provar tecnicamente:** garantir que todos os estágios compilarão. O projeto distribuído pode conter stubs ou modos de execução restritos por aula, mas nunca deve conter antecipadamente a implementação-alvo. Não entregar `return null` como falha silenciosa se isso impedir a janela de abrir: fornecer feedback claro de exercício pendente.

## Testes

- Testes de lógica e transições sem Swing (headless).
- Teste de invariantes, linha de parada, retomada, independência de instâncias e execução por dois ciclos.
- Smoke tests de janela e modos de execução quando houver ambiente gráfico.
- Cada CP deve compilar e executar sem depender de classes futuras.

## Relógio e controles do simulador

O tempo lógico, os quatro controles da janela, as regras de tratamento de erro e o limite das responsabilidades do motor estão especificados em [Motor de Simulação](MOTOR.md). O motor não conhece as classes do domínio nem implementa respostas. A geração e a lista de veículos foram isoladas na infraestrutura `CenarioVeiculos` (issue #19). Na Aula 6, esse cenário chama `Veiculo.observarSemaforo(ControladorTrafego)` antes de mover. Para reduzir a velocidade visual (#25), o controlador oferece uma configuração fornecida de duração 5× maior por fase **apenas na Aula 6**; o cenário usa deslocamento de seis unidades por passo e geração mais espaçada. Durante `Iniciar`, apenas o desenho interpola posições entre passos em um temporizador Swing de 50 ms; a lógica de `Veiculo` continua atualizando em passos de 250 ms. O método pedagógico de `Veiculo` e as fases da Aula 4 não mudam. Os alunos não precisam editar ou compreender o cenário interno.
