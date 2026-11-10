# Checkpoint 4 — Cruzamento coordenado

**Status:** solução de referência da Aula 4 para revisão e homologação. **Distribuição:** somente no repositório privado; a solução não deve ser publicada para os estudantes.

## Situação-problema e objetivo

Na Aula 3, quatro semáforos funcionam individualmente, mas podem liberar eixos conflitantes ao mesmo tempo. A Aula 4 introduz um **ControladorTrafego** que decide a fase global, evitando combinações proibidas.

O aluno pratica **classes, objetos, enumerações, atributos privados, construtores, métodos, condicionais e coordenação entre objetos**. Não se exige lambda, thread, temporizador, Swing, JPA, framework, estrutura sofisticada ou física veicular.

## Classes e responsabilidades

- `FaseCruzamento`: enumeração com seis fases globais.
- `ControladorTrafego`: guarda quatro objetos `Semaforo`, avança fases e define suas cores.
- `Semaforo`: permanece responsável somente pelo estado individual (Aula 3).
- `MotorSimulacao` e `PainelTransito`: fornecidos prontos; chamam `controlador.atualizar()` e exibem seus estados. O controlador não desenha.
- `Direcao`: enum já fornecido, usado para consulta da cor e do fluxo liberado.

**Contrato simples:** `getFase()`, `getEstado(Direcao)`, `fluxoLiberado(Direcao)`, `atualizar()` e `reiniciar()`. A interface lê estados sem receber referências mutáveis aos semáforos internos.

## Fases e tempo lógico

Um passo equivale a 250 ms, definido na infraestrutura. Os valores abaixo são ilustrativos para aula, não parâmetros de engenharia viária real:

| Fase | Duração | Norte/Sul | Leste/Oeste |
|---|---:|---|---|
| NORTE_SUL_VERDE | 8 passos = 2 s | VERDE | VERMELHO |
| NORTE_SUL_AMARELO | 4 passos = 1 s | AMARELO | VERMELHO |
| TODOS_VERMELHOS_1 | 2 passos = 0,5 s | VERMELHO | VERMELHO |
| LESTE_OESTE_VERDE | 8 passos = 2 s | VERMELHO | VERDE |
| LESTE_OESTE_AMARELO | 4 passos = 1 s | VERMELHO | AMARELO |
| TODOS_VERMELHOS_2 | 2 passos = 0,5 s | VERMELHO | VERMELHO |

**Ciclo total: 28 passos (7 s).** `fluxoLiberado` só retorna `true` para a direção pertencente ao eixo VERDE, nunca no AMARELO ou em TODOS_VERMELHOS.

O tempo de todos vermelhos e o deslocamento dos futuros veículos deverão ser considerados conjuntamente na implementação CP6; nesta etapa **não há veículos nem simulação física**.

## Escopo a entregar ao estudante

A versão pública CP4 deverá fornecer a infraestrutura gráfica e a mecânica de atualização, inclusive o trecho não pedagógico que consulta direções. O aluno deverá completar um **esqueleto guiado**, principalmente:

1. O atributo que guarda a fase global, a enumeração e a relação com os quatro semáforos.
2. A transição `avancarFase()` entre as seis fases por `if/else`.
3. A aplicação das cores `aplicarFase()` para os dois eixos.

O restante do código de apoio pode estar pronto no esqueleto para caber em 50 minutos. Esta é uma **proposta para o exportador #10 e o starter #9**, não indica que o projeto público já foi gerado.

## Como executar

Na versão privada atual:

```sh
sh testar.sh
java -cp out Main --aula4
```

A aplicação abre na **Aula 6** por padrão. Para homologar a Aula 4, depois de compilar com `sh testar.sh`, execute `java -cp out Main --aula4`. Para rever a demonstração sem coordenação da Aula 3:

```sh
java -cp out Main --aula3
```

## Roteiro de homologação (modo --aula4)

- Passos 0–7: Norte/Sul VERDE e Leste/Oeste VERMELHO.
- Passos 8–11: Norte/Sul AMARELO.
- Passos 12–13: todos VERMELHOS.
- Passos 14–21: Leste/Oeste VERDE.
- Passos 22–25: Leste/Oeste AMARELO.
- Passos 26–27: todos VERMELHOS.
- Passo 28: retorno ao Norte/Sul VERDE.
- Reiniciar: retorna ao passo zero e ao estado inicial.

Verificar também que Iniciar/Pausar/Passo continuam funcionando, sem veículos aparecendo.

## Evidências e limites

- `ControladorTrafegoTest` verifica limites, cores, consultas inválidas, independência, reinício e **100 ciclos completos** sem verde simultâneo.
- `ControladorInterfaceTest` verifica pixels dos quatro indicadores em todas as transições e após reset.
- Os testes existentes da Aula 3 continuam rodando no modo de demonstração anterior.
- O código desta etapa não inclui `Veiculo` nem geração de carros.
- A duração dos intervalos poderá ser ajustada em CP6, após definição da velocidade e do tempo necessário para liberar o cruzamento.
