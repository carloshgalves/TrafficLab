# Critérios de aceitação e homologação

## Regras funcionais

- [ ] Semáforos são objetos distintos; estados independentes.
- [ ] A máquina de estados percorre fases na ordem especificada.
- [ ] Nunca há verde simultâneo em Norte–Sul e Leste–Oeste.
- [ ] Veículos param antes da linha de parada quando seu eixo está bloqueado.
- [ ] Veículos retomam quando o fluxo é liberado.
- [ ] Veículos que já entraram no cruzamento não congelam na interseção.
- [ ] Geração básica de veículos evita sobreposição de veículos da mesma faixa.
- [ ] Dois ciclos completos transcorrem sem violação de invariantes.
- [ ] Pausar, avançar um passo e reiniciar têm efeitos definidos e testáveis.

## Ambiente

- [ ] Compilação e execução locais com JDK 17 ou superior, sem dependência externa.
- [ ] Execução offline no VS Code ou via script.
- [ ] Interface legível em resolução modesta e modo de carga reduzida.
- [ ] Testes do domínio executáveis sem interface gráfica.

## Ensino

- [ ] CP1/CP2 possuem fichas e critérios; sem código.
- [ ] CP3/CP4/CP5/CP6 completos compilam e rodam de forma isolada.
- [ ] Cada recuperação é distinta, específica da etapa e não revela solução de fases futuras.
- [ ] Projeto-base compila/abre e sinaliza claramente os exercícios pendentes.
- [ ] O aluno não precisa editar Swing ou motor para cumprir objetivos.
- [ ] Roteiro cronometrado de aula foi experimentado ou limitações foram explicitadas.

## Publicação

- [ ] Repositório de referência continua privado.
- [ ] Exportador com whitelist e stubs-curados gera pacote público sem solução.
- [ ] Verificação de ausência de `.git`, chaves, gabaritos e artefatos restritos.
- [ ] Testes e manifesto do pacote de distribuição disponíveis.
- [ ] Publicação revisada manualmente e feita em Git independente.
- [ ] Nenhum endereço/arquivo privado aparece no README público.

Registrar evidências e eventuais bloqueios nas issues correspondentes. Este checklist ainda **não** certifica homologação.
