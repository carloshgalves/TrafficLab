# DEC-004 — Exportador de lista positiva

**Status:** aprovada quanto à necessidade e à separação; mecanismo de implementação a validar

## Contexto
Manter duas bases manualmente cria divergência e aumenta o risco de vazar respostas ao público.

## Decisão
Construir exportador a partir da base privada que gera diretório público independente, **copiando apenas caminhos previamente permitidos** e substituindo implementações por esqueletos-curados. A exportação será testada e auditada antes de qualquer publicação manual.

## Invariantes de distribuição
- Nunca exportar `.git` ou histórico privado.
- Nunca incluir código-resposta, gabarito, testes docentes ou configurações sigilosas.
- Arquivos desconhecidos bloqueiam a exportação ou ficam de fora por padrão.
- Manifesto de exportação e smoke tests exigidos antes de publicação.
- Não fazer push automático na primeira versão do fluxo.

## Consequências
O exportador se torna uma peça fundamental da entrega; uma falha de exportação deve bloquear a liberação pública.
