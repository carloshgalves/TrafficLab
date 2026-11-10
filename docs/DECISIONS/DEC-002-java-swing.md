# DEC-002 — Linguagem Java e interface Swing fornecida

**Status:** aprovada quanto à linguagem e separação de responsabilidades; versão mínima do JDK proposta

## Contexto
O ensino é de POO e máquinas de estados, não de programação gráfica. Os estudantes já têm contato com Java e usam VS Code.

## Decisão
Usar Java como linguagem dos alunos e Swing/Java2D como infraestrutura visual fornecida pelo material, sem bibliotecas externas obrigatórias. Alunos criam ou completam EstadoSemaforo, Semaforo, FaseCruzamento, ControladorTrafego e Veiculo. A infraestrutura lê estados por métodos públicos.

## Consequências
- Manter compatibilidade mínima proposta de JDK 17, a confirmar no laboratório.
- Separar lógica do domínio da interface para testes headless.
- O código gráfico deve compilar e demonstrar estados mesmo com exercícios pendentes, sem embutir resposta.
- A legibilidade dos métodos/contratos para a turma prevalece sobre abstração excessiva.
