# Motor de Simulação — infraestrutura fornecida

O motor mantém um **relógio lógico simples**: um passo representa 250 ms de tempo simulado. A UI Swing usa um `javax.swing.Timer` para solicitar passos automaticamente, ou o professor pode executá-los manualmente.

## Responsabilidade

`MotorSimulacao` faz somente três coisas: inicia/pausa a execução, chama a ação de atualização uma vez por passo e controla o contador/tempo lógico. Não contém fases, semáforos, veículos, carros ou respostas de atividades.

A infraestrutura liga o motor ao restante da aplicação com três ações do tipo `Runnable`:

- `atualizarCenario`: futuramente chamará as atualizações dos objetos do domínio; ainda está intencionalmente vazia.
- `reiniciarCenario`: recriará os objetos e o estado inicial, quando existirem.
- `notificarMudanca`: atualiza os botões e solicita redesenho da tela.

O estudante não precisa implementar `Runnable`, temporizadores ou eventos gráficos. Ele trabalhará com os métodos das classes didáticas e a infraestrutura fará a ligação.

## Comandos da janela

| Comando | Comportamento |
|---|---|
| Iniciar | liga o temporizador; não avança imediatamente |
| Pausar | interrompe o temporizador e mantém o estado |
| Passo | interrompe a execução contínua e executa **um** passo |
| Reiniciar | interrompe, zera o relógio e solicita restauração do cenário |

O relógio simulado deriva da contagem de passos, não do horário real do computador. Se a interface atrasar, o temporizador não tenta processar dezenas de atualizações acumuladas de uma vez (eventos coalescidos).

## Falhas

Se um erro de execução (`RuntimeException`) ocorrer durante a atualização, o motor para, não contabiliza o passo com erro e exibe estado de erro na janela. O detalhe é impresso no console uma única vez por falha. Novo passo ou Iniciar ficam bloqueados até Reiniciar. Um erro na própria restauração também é sinalizado.

## Limite desta entrega

O cruzamento continua estático com indicadores de semáforo desativados; somente os controles e o relógio são funcionais. A geração/remoção de veículos só será integrada quando existir a classe `Veiculo`. Não entregar funcionalidades que antecipem a lógica dos alunos.

## Testes

```sh
sh testar.sh
```

A suíte executa `SmokeTest` e `MotorSimulacaoTest` em modo headless. Requer `javac` com suporte a `--release 17`. O teste inclui contagem de passos, reinício, callbacks, estados dos botões, falhas simuladas e um disparo real do temporizador.
