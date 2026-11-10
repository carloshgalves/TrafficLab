# Checkpoint 5 — Veículos e movimento básico

**Situação:** solução de referência da Aula 5, já integrada; demonstração preservada no modo `--aula5`. **Acesso:** repositório privado do professor. A versão do aluno será exportada separadamente, com os métodos a desenvolver substituídos por esqueletos.

## Objetivo pedagógico

O estudante cria a classe `Veiculo` e demonstra que objetos da mesma classe mantêm **posição, velocidade, direção e movimento independentes**. O carro existe e se move, mas **ainda ignora o semáforo**, que é o problema da Aula 6.

## Código que o aluno precisa compreender e completar

`Veiculo` usa somente elementos básicos de Java: uma classe com quatro atributos privados (`Direcao direcao`, `int posicao`, `int velocidade`, `boolean emMovimento`), construtor, getters e métodos `mover()`, `parar()` e `retomar()`. O método `mover()` soma a velocidade à posição quando o objeto está em movimento. O controle do semáforo será conectado na Aula 6.

A validação de argumentos inválidos no construtor poderá ser fornecida no esqueleto; **não é objetivo exigir tratamento de exceções dos estudantes**. Nenhum aluno precisará criar listas, pintar a tela, usar lambdas, threads, JPA, banco de dados, interfaces Java ou frameworks.

## Infraestrutura pronta: CenarioVeiculos

`CenarioVeiculos` cria e remove veículos, preserva uma lista de instâncias e evita sobreposição entre carros da **mesma faixa**. A visualização (`PainelTransito`) converte a posição em coordenadas de tela e desenha formas simples. Essas classes são fornecidas, não exercícios.

`Direcao` significa o **lado de entrada no cruzamento**: NORTE entra por cima e avança para baixo; SUL entra por baixo e sobe; LESTE entra pela direita e vai à esquerda; OESTE entra pela esquerda e vai à direita. `posicao` representa a distância longitudinal, em unidades gráficas, a partir da borda de entrada. `velocidade` representa unidades por passo lógico de 250 ms. Não há física realista nem conversões de pista.

Para tornar o comportamento reproduzível, o cenário gera dois veículos de sentidos opostos a cada 24 passos, alternando eixos: N/S no passo 1, L/O no passo 25, N/S novamente no 49 e assim sucessivamente. Os carros seguem a 6 unidades por passo. Veículos que saem da área visual são removidos. Há um limite simples de instâncias para evitar carga crescente.

**Segurança da demonstração:** o cenário impede que um veículo alcance outro parado na mesma faixa, sem pedir ao aluno que programe a fila. Ainda **não existe obediência ao semáforo**; carros atravessando o vermelho são o problema intencional para a Aula 6, não uma aprovação do simulador final. O CP6 deverá validar fila, parada antes da linha, retomada, saída da interseção e duração dos intervalos de segurança.

## Modos do programa

Na base privada, `sh executar.sh` agora abre a Aula 6 por padrão; `sh testar.sh` compila e executa toda a regressão. A Aula 5 continua acessível com `java -cp out Main --aula5`.

Para rever etapas anteriores depois de compilar com `sh testar.sh`:

```sh
java -cp out Main --aula3
java -cp out Main --aula4
java -cp out Main --aula5
```

Aula 3 demonstra quatro semáforos independentes; Aula 4 demonstra sinais coordenados sem veículos; Aula 5 acrescenta veículos que ignoram os sinais. Em todos os modos, Iniciar, Pausar, Passo e Reiniciar continuam disponíveis.

## Homologação manual do CP5

1. Abrir a Aula 5. Inicialmente não há veículos, mas o controlador e os semáforos funcionam.
2. Avançar **1 passo**: aparecem dois veículos (Norte e Sul).
3. No **passo 25**, aparecem dois novos veículos (Leste e Oeste), em faixas diferentes.
4. Usar Iniciar e observar vários carros avançando continuamente, atravessando sinais vermelhos propositalmente.
5. Pausar e confirmar que posições e contador não mudam.
6. Reiniciar e confirmar que os carros somem, o relógio volta a zero e a fase inicial do controlador é restaurada.
7. Rever `--aula4` e confirmar que não há veículos; `--aula3` mantém a demonstração independente.

## Testes e evidências

- `VeiculoTest`: construção válida/inválida, independência, movimentação e pausa/retomada.
- `CenarioVeiculosTest`: sequência de geração, remoção, limite de instâncias, 1.500 passos sem sobreposição entre carros gerados e fila de mesma direção quando um veículo é parado manualmente.
- `VeiculoInterfaceTest`: cores/posições dos carros em pixels, início, geração no passo 25, reinício e isolamento do modo Aula 4.
- Toda a regressão de CP3 e CP4 também é executada por `testar.sh`.

**Ressalva de implementação:** o CP5 não é uma simulação viária real e não atende ainda aos critérios funcionais do CP6; a integração de obediência ao sinal ficará na issue #7. Não publicar a solução docente diretamente no repositório público.
