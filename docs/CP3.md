# Checkpoint 3 — Semáforo em Java

**Status:** implementação docente para revisão. **Aula:** 3 de 8. **Acesso:** apenas à base privada até a criação do projeto do aluno.

## Objetivo da aula

O estudante transforma o diagrama da Aula 2 em código orientado a objetos, demonstrando que um mesmo modelo (`Semaforo`) pode gerar objetos diferentes, cada um com seu estado próprio.

### Código que o estudante desenvolverá

- `EstadoSemaforo.java`: enumeração com `VERMELHO`, `AMARELO`, `VERDE`.
- `Semaforo.java`: `private EstadoSemaforo estado`, construtor, `getEstado()`, `setEstado(EstadoSemaforo)` e `avancar()`.
- A transição de `avancar()` é: `VERDE → AMARELO → VERMELHO → VERDE`.

São exigidos **apenas conceitos do roteiro**: classe, objeto, atributo, construtor, enumeração, método, encapsulamento, condicionais e referência a objetos. Nenhum aluno precisará escrever Swing, lambdas, threads, `Runnable`, frameworks ou código de desenho.

### Código que o material fornecerá

`Main`, `PainelTransito`, `MotorSimulacao`, `ConfiguracaoTrafficLab`, `Direcao` e `TesteSemaforo` são infraestrutura pronta. O exportador futuro trocará a implementação docente de `Semaforo` e `EstadoSemaforo` por esqueletos pedagógicos — **não se deve publicar diretamente esta pasta**.

## Demonstração visual temporária

O `TesteSemaforo` instancia Norte, Sul, Leste e Oeste como **quatro objetos distintos**. O motor executa um passo de 250 ms; a rotina fornecida avança automaticamente:

| Objeto | Frequência de mudança | Estado inicial |
|---|---|---|
| Norte | a cada 8 passos (2 s) | VERDE |
| Sul | a cada 12 passos (3 s) | VERDE |
| Leste | a cada 16 passos (4 s) | VERMELHO |
| Oeste | a cada 20 passos (5 s) | VERMELHO |

A interface obtém as cores pela leitura de `semaforo.getEstado()`; rótulos N/S/L/O identificam as quatro instâncias. **Esta sequência NÃO é um controlador de trânsito seguro.** Por exemplo, no passo 24 pode haver verde em direções conflitantes. Essa falha intencional é a situação-problema da Aula 4. Não apresentar o CP3 como um simulador já seguro ou funcional para uso no trânsito real.

## Critérios de aceitação

1. Quatro objetos separados, estados próprios e métodos funcionando.
2. Modificar o estado do Norte não altera automaticamente o do Sul.
3. A interface reflete o retorno de `getEstado()`, inclusive após Passo, Iniciar e Reiniciar.
4. Estado nulo é recusado por `Semaforo` no código de referência; o desenho possui cor neutra para um getter ainda pendente no projeto do aluno.
5. Não existem `ControladorTrafego`, `FaseCruzamento`, `Veiculo` ou lógica de obediência ao semáforo nesta etapa.

## Comandos de teste

```sh
sh testar.sh
java -cp out Main --aula3
```

`testar.sh` inclui o smoke test gráfico, regressões do motor, `SemaforoTest` e `SemaforoInterfaceTest`. Os testes de domínio são sem Swing; os visuais produzem imagens em memória e verificam pixel central dos indicadores em função das mudanças reais. Os testes de Swing rodam no thread de eventos.

**Para homologação manual:** abrir a aplicação no modo `--aula3` (pois o padrão agora é a Aula 5), confirmar verdes em N/S e vermelhos em L/O, clicar em Passo 8 vezes (N amarelo), chegar ao 12.º passo (S amarelo), ao 16.º passo (L verde), ao 20.º (O verde), e reiniciar (restaura as quatro cores iniciais). O próximo estágio implementará o controlador coordenado.
