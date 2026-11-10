# Projeto-base dos alunos — distribuição controlada

**Status:** pré-publicação. O esqueleto é um conjunto de arquivos curados e um script exportador **no repositório privado**. Nenhum repositório público foi criado; nenhuma solução foi compartilhada.

## Escolha pedagógica

O projeto do aluno usa exatamente o mesmo desenho, relógio e infraestrutura do TrafficLab de referência, mas abre inicialmente a **Aula 3**. Os semáforos ficam cinzas e rotulados PENDENTE até a classe `Semaforo` ser implementada. Esse comportamento é intencional: um exercício incompleto não é apresentado como solução funcional.

### Distribuição dos exercícios (para respeitar a duração das aulas)

| Aula | O aluno completa | O pacote entrega pronto |
|---|---|---|
| 1 e 2 | Modelagem em papel, conforme documentos instrucionais | Não há código obrigatório |
| 3 | Atributo/estado, construtor, `getEstado`, `setEstado`, `avancar` | Enumeração, interface, temporizador e demonstração de objetos |
| 4 | Fase inicial, `avancarFase`, `aplicarFase`, reinício | Enumeração de fases, consulta por direção, duração de fases, desenho |
| 5 | `mover`, `parar`, `retomar` | Atributos/getters/construtor de `Veiculo` como apoio, geração, lista e gráficos |
| 6 | `observarSemaforo` | Linha de parada, controlador, espaçamento, motor e parâmetros de velocidade |
| 7 | Planejamento de pedestres, implementação parcial ou completa por nível | Nenhum gabarito antecipado |
| 8 | Testar, demonstrar, discutir | Comandos de execução e roteiros |

O construtor e os getters de `Veiculo` foram mantidos prontos intencionalmente: isso reduz a quantidade de código exigida dos alunos na Aula 5 e deixa a atividade centrada no comportamento do objeto. Se o professor quiser alterar essa decisão, revisar explicitamente o roteiro da Aula 5 antes da publicação.

Os comentários `TODO` são metas; nenhuma resposta é fornecida para os métodos-alvo. `EstadoSemaforo` e `FaseCruzamento` incluem constantes para que o projeto compile desde o início.

## Estrutura e exportação

- `templates/aluno/src`: sete arquivos curados, incluindo os exercícios e um smoke test.
- `src`: somente seis classes de **infraestrutura explicitamente autorizadas** pelo exportador.
- `templates/aluno/README.md`: instruções destinadas aos estudantes.
- `scripts/exportar_aluno.py`: cria pasta nova, valida whitelist, proíbe conteúdo interno, compila com Java 17, executa smoke test e registra SHA-256.

O script **não gera commits, não copia `.git`, não faz push, não cria repositório público e não usa regex para apagar respostas privadas**. Uma lista positiva torna arquivos futuros do projeto privado invisíveis ao pacote até autorização explícita. Falhas de validação não publicam nada.

No checkout privado da branch aprovada, executar:

```sh
python3 -m unittest discover -s scripts -p 'test_exportar_aluno.py' -v
python3 scripts/exportar_aluno.py --destino dist/trafficlab-aluno
```

O exportador exige uma pasta de destino ainda inexistente, para evitar sobrescrever trabalho. Depois, verificar:

```sh
cd dist/trafficlab-aluno
sh testar.sh
sh executar.sh
```

A versão pública, **caso seja posteriormente aprovada**, deve nascer em outro repositório Git, inicializado a partir do pacote exportado, sem histórico compartilhado. Não fazer fork/mirror do privado.

## Aceite para distribuição

- [ ] O pacote gerado compila e abre na Aula 3 com sinais pendentes, sem travar.
- [ ] O pacote não contém testes docentes, soluções, gabaritos, links ao Drive restrito, `.git` ou chaves.
- [ ] Os `TODO` de Semaforo, ControladorTrafego e Veiculo permanecem presentes.
- [ ] O aluno não precisa programar Swing, temporizador, `Iterator`, `List`, lambda, banco de dados nem frameworks.
- [ ] Testes adversariais de whitelist, links, cópia de resposta, modificações indevidas e repetibilidade passaram.
- [ ] Professor avaliou se o roteiro de cada aula corresponde ao esqueleto efetivamente publicado.
- [ ] Revisão humana final e autorização expressa **antes** de qualquer push público.

## Apresentação em vídeo ao professor

Para **demonstrar o desenho e o simulador funcionando**, grave a **solução privada** (modo padrão Aula 6, após atualização da PR #26), não o esqueleto. O esqueleto aparece inicialmente com indicadores pendentes porque os alunos deverão implementar as regras.

Se quiser demonstrar a proposta didática, mostre em momentos separados:
1. o simulador docente concluído;
2. a versão do aluno, com `TODO` e indicadores cinzas;
3. como as atividades progridem das Aulas 3 à 6.

Não compartilhar link, código-fonte, histórico ou vídeo que exponha gabarito do repositório privado aos estudantes.
