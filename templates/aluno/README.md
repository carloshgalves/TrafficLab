# TrafficLab — projeto inicial do aluno

**Material de exercício, não uma simulação pronta.** Use este projeto nas Aulas 3–6, conforme orientação do professor. Nas Aulas 1 e 2, trabalhe primeiro com os diagramas e as fichas de papel.

## Começar

Instale um JDK 17 ou superior e abra esta pasta no VS Code. Não precisa de Maven, banco de dados, internet ou bibliotecas adicionais.

Linux:
```sh
sh testar.sh
sh executar.sh
```

Windows (Prompt de Comando):
```bat
executar.bat
```

O projeto **compila antes da resolução**, e a janela abre no modo **Aula 3**. Os sinais aparecem neutros/cinzas enquanto `Semaforo` estiver incompleto. Isso é esperado: não representa um semáforo funcionando.

## O que editar

| Aula | Arquivos | O que praticar |
|---|---|---|
| 3 | `src/Semaforo.java` | estado privado, construtor, getter, setter e avanço |
| 4 | `src/ControladorTrafego.java` | fase inicial, transições e cores dos quatro sinais |
| 5 | `src/Veiculo.java` | `mover()`, `parar()` e `retomar()` |
| 6 | `src/Veiculo.java` | `observarSemaforo()`: parar antes da linha e retomar no verde |

As enumerações `EstadoSemaforo` e `FaseCruzamento` e o construtor/getters de `Veiculo` são **apoios fornecidos** para a turma concentrar o tempo nos comportamentos da atividade.

## O que não editar

`Main`, `PainelTransito`, `MotorSimulacao`, `CenarioVeiculos`, `ConfiguracaoTrafficLab`, `Direcao` e `TesteSemaforo` são infraestrutura gráfica ou de execução **pronta**. Você não precisa programar desenho, temporizador, lista de veículos ou interpolação.

## Executar etapas posteriores

Depois de compilar com `sh testar.sh`, no Linux:
```sh
java -cp out Main --aula3
java -cp out Main --aula4
java -cp out Main --aula5
java -cp out Main --aula6
```

Os modos 4–6 só mostrarão comportamentos completos **depois** que os exercícios correspondentes estiverem resolvidos. Até lá, podem aparecer indicadores pendentes, carros parados ou comportamentos incompletos — isso é parte da tarefa, não uma falha na instalação.

**Não compare o starter com um gabarito.** Seu professor fornecerá os pontos de recuperação quando necessário. O método `observarSemaforo()` e as transições de `ControladorTrafego` estão propositalmente sem solução.

## Se a janela não abrir

1. Confira `java -version` e `javac -version`.
2. Rode `sh testar.sh` (Linux) para verificar a compilação e o desenho sem janela.
3. Abra o projeto em um ambiente desktop gráfico; servidores sem vídeo não exibem Swing.
4. Leia as mensagens no terminal. Os `TODO` são exercícios pendentes, não instruções para alterar a infraestrutura.
