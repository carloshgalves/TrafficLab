# Plano de desenvolvimento — entrega prevista para 20/11/2026

## Resultado esperado

Até 20/11: (1) solução Java de referência funcional; (2) projeto do aluno com interface pronta e lacunas adequadas à aula; (3) CP3–CP6 executáveis para recuperação; (4) exportador privado → pacote público seguro; (5) testes, instruções e evidências de homologação.

**Não incluso como obrigação do MVP:** cidade com múltiplos cruzamentos, rotas, colisões realistas, banco de dados, IA, rede, jogo 3D e implementação completa de pedestres pelo aluno.

## Plano por data (proposta)

| Data | Trabalho | Evidência de conclusão |
|---|---|---|
| 10/11 | documentos, decisões, backlog e contratos | decisões versionadas, issues |
| 11/11 | janela, cruzamento, sinais e renderização | interface abre offline |
| 12/11 | interface integrada ao motor; pontos de extensão | base de execução estável |
| 13/11 | classes Semaforo e ControladorTrafego | CP3/CP4 demonstráveis |
| 14/11 | modelo de veículo, movimento, eixo e posição | CP5 demonstrável |
| 15/11 | parada e retomada; controlador | CP6 demonstrável |
| 16/11 | invariantes, geração e testes de longa execução | simulação de referência estável |
| 17/11 | extração e testes dos checkpoints | CP3–CP6 compilam isoladamente |
| 18/11 | exportador whitelist e projeto público validado | pacote sem respostas |
| 19/11 | testes em ambiente limpo, roteiro do professor | evidências de homologação |
| 20/11 | correções finais e pacote de entrega | release interno versionado |

As datas são metas de planejamento, não afirmação de trabalho concluído. Se faltar tempo, priorizar CP3–CP6 e documentação de aplicação em vez de recursos cosméticos.

## Dependências técnicas

**Infraestrutura e contratos → lógica de domínio → motor integrado → checkpoints → exportador → homologação.**

A lógica de domínio deve poder ser testada sem carregar Swing. A camada gráfica não decidirá regras de trânsito.

## Critério para avançar

Nenhuma etapa é considerada concluída somente por existir um commit. Cada issue deve registrar: execução/teste realizado, resultado, limitações e relação com a aula/checkpoint.

## Etapas posteriores

Confirmação de JDK e calendário com a escola; simulação pedagógica cronometrada; adaptação do guia e do caderno à assinatura real dos métodos; aplicação e coleta de evidências no Estágio IV.
