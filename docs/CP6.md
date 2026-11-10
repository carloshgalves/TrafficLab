# Checkpoint 6 — Veículos obedecem aos semáforos

**Status:** solução de referência homologada quanto à lógica. A redução de velocidade visual da issue #25 está em homologação. **Somente no repositório privado**. A versão para estudantes será produzida pelo exportador com exercícios incompletos, sem gabarito.

## Objetivo e problema

Na Aula 5 os veículos se movimentam, mas atravessam com sinal vermelho. Na Aula 6, o estudante utiliza a interação entre os objetos `Veiculo` e `ControladorTrafego` para **parar antes da linha e retomar quando a direção recebe verde**.

A alteração pedagógica principal está em **um método de `Veiculo`**:

- `observarSemaforo(ControladorTrafego controlador)`: consulta `controlador.fluxoLiberado(direcao)`, verifica se o *próximo movimento* ultrapassaria a linha de parada e chama `parar()` ou `retomar()`.
- `mover()`, `parar()`, `retomar()`, os atributos e os getters permanecem os da Aula 5.
- O estudante utiliza somente objeto, chamada de método, comparação de inteiros, operadores lógicos, variável local e `if/else`.

**Não exigir:** programação gráfica, listas, `Iterator`, lambda, threads, temporizadores, JPA, persistência, física, fórmula de engenharia de tráfego ou configuração da geração. A verificação de argumento nulo pode ser fornecida pronta no esqueleto.

## Contrato do comportamento

1. Um veículo **ainda antes da linha** pode aproximar-se durante vermelho/amarelo; não pode realizar o passo que ultrapassaria a linha.
2. Quando o sinal fica verde, o veículo volta a se movimentar.
3. Um veículo **que já cruzou a linha no verde** deve concluir a travessia mesmo que o semáforo passe a amarelo ou vermelho.
4. Em cada faixa, o cenário fornecido garante distância entre os veículos e impede sobreposições.
5. O controlador da Aula 4 mantém as seis fases já homologadas; não pode haver verde simultâneo em eixos conflitantes.

O semáforo **amarelo não autoriza novas entradas** nesta simplificação educativa. Esta não é uma reprodução completa das regras reais de trânsito.

## Infraestrutura entregue pronta

- `ConfiguracaoTrafficLab.LIMITE_PARADA` define a posição máxima permitida ao centro do carro antes da linha, incluindo o comprimento visual do veículo e uma margem.
- `CenarioVeiculos(true)` faz a geração, a lista, o espaçamento, a movimentação e a remoção, chamando `veiculo.observarSemaforo(controlador)` antes do movimento.
- O cenário do CP6 utiliza velocidade de **6 unidades por passo**, dois veículos a cada **28 passos** (alternando eixos) e entrada na posição 14. Esses valores são controlados pela infraestrutura, **não são exercícios**.
- A velocidade do CP6 e a duração proporcionalmente maior das fases permitem que um veículo que entre no último passo verde saia da zona de conflito durante os vinte passos amarelos e os dez passos de todos vermelhos, antes do verde oposto. O teste de longa duração valida essa propriedade com as dimensões atuais.
- O modo `--aula5` continua com velocidade 6, geração a cada 24 passos e carros que ignoram os sinais; as Aulas 3 e 4 também permanecem acessíveis.

Na **Aula 6 apenas**, as fases duram **40/20/10/40/20/10 passos** (respectivamente verde, amarelo e todos vermelhos em cada eixo); um ciclo tem **140 passos ou 35 segundos**. Cada passo continua simulando 250 ms. Na **Aula 4**, as durações originais de 8/4/2/8/4/2 permanecem inalteradas. Se alterarmos dimensões, velocidades ou durações futuramente, **devemos repetir os testes de segurança**. Esses valores são apenas ilustrativos para a atividade educacional.

## Como executar no repositório privado

```sh
sh testar.sh
sh executar.sh
```

`sh executar.sh` abre **Aula 6** por padrão. Depois de compilar com `sh testar.sh`, os modos anteriores ficam disponíveis:

```sh
java -cp out Main --aula3
java -cp out Main --aula4
java -cp out Main --aula5
```

## Roteiro de homologação visual

1. Abrir Aula 6: ainda não há carros; os sinais começam N/S verdes, L/O vermelhos.
2. Clicar em **Passo** até **60–69**: o veículo vindo da **direita (Leste, roxo)** deve estar parado antes da linha, esperando o verde de L/O.
3. No **passo 70**, L/O fica verde e esse veículo volta a avançar.
4. Por volta do **passo 85**, um veículo vindo do **Norte (azul)** espera antes da linha enquanto N/S está vermelho. Até o **passo 139**, deve continuar esperando; no **140**, o verde de N/S permite a retomada.
5. Em **Iniciar**, observar filas de veículos na mesma faixa sem sobreposição. Carros já na interseção continuam saindo mesmo depois que seu sinal fecha.
6. **Pausar** preserva o estado. **Reiniciar** restaura zero passos, zero veículos e N/S verde.
7. Conferir `java -cp out Main --aula5`: no modo anterior, os carros continuam ignorando os sinais (erro intencional do CP5).

## Testes privados

- `ObedienciaSemaforoTest`: fronteira exata da linha, aproximação no vermelho, amarelo sem nova entrada, retomada, travessia já iniciada e quatro direções.
- `SegurancaCruzamentoTest`: **500 ciclos completos (70.000 passos na configuração lenta)**, proibição de entradas no vermelho/amarelo, nenhuma ocupação conflitante quando outro eixo está verde, distância na mesma faixa, ausência de sobreposições nos quadros simulados, filas, progressão nos dois eixos e reinício determinístico.
- `ObedienciaInterfaceTest`: verifica os pixels dos carros parados e retomando no modo Aula 6, remoção após reinício e preservação da Aula 5.
- Regressões anteriores (motor, CP3, CP4 e CP5) continuam no `testar.sh`.
- Revisão adversarial da lógica: três mutações intencionais (ignorar sinal; congelar após cruzar; impedir retomada) foram detectadas pelos testes. Na correção de velocidade #25, mais três cenários (fase encurtada, velocidade antiga e geração antiga) foram detectados pela regressão.

**Limites:** o modelo não inclui curvas, colisões físicas contínuas, pedestres, prioridade de emergência ou semântica de tráfego real. A ausência de colisões é validada para o cenário configurado e suas posições discretas, não uma garantia para parâmetros arbitrariamente modificados.

## Próximas etapas

O CP6 constitui a **versão mínima funcional para fins didáticos**. Após homologação e merge, preparar as versões de recuperação CP3–CP6 e o projeto público com esqueletos; o desafio de pedestres é opcional/por níveis, não condição de conclusão para todos.

## Qualidade da visualização no modo Iniciar

A velocidade do CP6 foi reduzida para aproximadamente **24 unidades gráficas por segundo**, mantendo a duração lógica de 250 ms por passo. Para evitar saltos visíveis a cada passo, a **interface fornecida** redesenha os carros aproximadamente a cada **50 ms (20 quadros por segundo)** e interpola somente as coordenadas de exibição entre a posição anterior e a nova. A posição real de `Veiculo` não é alterada por essa interpolação. Ao usar **Passo** ou **Pausar**, a tela apresenta imediatamente a posição lógica exata. Os desenhos extras são interrompidos fora do modo de execução contínua, limitando o consumo de recursos. Na Aula 6, a geração de pares a cada 28 passos evita aglomeração visual; as demais aulas preservam seu ritmo anterior.

A suavização pertence ao código gráfico **pronto**, não integra os exercícios dos estudantes. A homologação docente deve verificar se a fila pode ser observada sem confundir os quatro sentidos.
