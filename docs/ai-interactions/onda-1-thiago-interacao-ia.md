# Registro de Interação com IA — Onda 1 (BDD e Cucumber) — Thiago Medeiros

Registro exigido pela disciplina ([Trabalho_em_grupo.pdf](../requisitos/Trabalho_em_grupo.pdf), item "IA: entregar interações com IAs").

## 1. Identificação

- **Data:** 02/12/2026
- **Integrante:** Thiago Medeiros (subdomínio `adm`)
- **Ferramenta:** Claude Code (modelo Claude Opus 5.5), na extensão do VS Code, em sessão única. Os papéis `architect`, `qa-engineer`, `backend-developer` e `supervisor` foram executados em sequência pelo mesmo agente, seguindo as skills de `.agents/skills/`.
- **Relatório de auditoria:** [onda-1-bdd-cucumber-thiago.md](../reports/onda-1-bdd-cucumber-thiago.md)

## 2. Pedido do integrante (resumo)

1. Configurar a equipe de 6 agentes em `.agents/skills/` e um `AGENTS.md` na raiz, válido também para agentes de outras equipes, com stack obrigatória, arquitetura (Clean Architecture + DDD nos 4 níveis), escopo de funcionalidades completas, tabela de trava de padrões GoF (mínimo 4, sem repetição, `Observer` exclusivo de Ricardo) e workflow de 5 etapas.
2. Transformar as funcionalidades, os cenários e as RNs enviadas em `.feature` (Gherkin).
3. Configurar o Cucumber no projeto Java/Spring Boot, com runner e esqueletos de Step Definitions.
4. Fazer a auditoria do Supervisor, gerar o relatório e este registro.
5. Reservar espaço para a linguagem onipresente e o `.cml`, que serão enviados depois.
6. **Restrição:** não implementar código de negócio.

**Material de entrada:** `Funcionalidades_AdmOnePieceTCG.pdf` (11 páginas: RNs atualizadas e telas das Funcionalidades 1, 3, 4 e 10), salvo como [TCGHub_Funcionalidades_Thiago.pdf](../requisitos/TCGHub_Funcionalidades_Thiago.pdf).

## 3. O que a IA encontrou antes de agir

- O repositório já tinha as skills dos 6 papéis (+ `repo-guardian`), `tcghub/AGENTS.md`, os 4 `.feature` de Thiago (commit `ba2001e`) com esqueletos `PendingException` e o runner `CucumberTests` configurado.
- Os `.feature` já refletiam a versão atualizada do PDF, inclusive a RN6 do catálogo (nova) e a RN1 do dashboard (alterada).
- Faltavam: o `AGENTS.md` na raiz, a trava GoF de Thiago (registrada como "pendente"), skills ainda redigidas só para Lucas, o documento de telas de Thiago em `docs/requisitos/` e os espaços reservados para a linguagem onipresente e o `.cml`.
- Ambiente: sem Maven instalado e com o daemon do Docker parado. A IA baixou o Maven 3.9.11 para uma pasta temporária da sessão, sem alterar a máquina.

## 4. Decisões tomadas pela IA (sujeitas à revisão do integrante)

| # | Decisão | Motivo |
| :---: | :--- | :--- |
| 1 | Interpretar "8 funcionalidades" como as **4 de Thiago** enviadas no PDF. A tabela de trava cobre as 12 do grupo. | O PDF contém 4 funcionalidades; as 8 de Lucas e Ricardo já tinham passado pela Onda 1 em 21/11/2026. |
| 2 | Travar **`Strategy`** para Thiago, com uma família de estratégias por funcionalidade. | É o único padrão livre que se aplica às 4 funcionalidades; `Observer`, `Proxy` e `Template Method` já tinham dono. |
| 3 | Criar `AGENTS.md` na raiz como ponto de entrada comum, mantendo `tcghub/AGENTS.md` para as convenções técnicas. | Atende ao pedido sem duplicar nem quebrar as regras já usadas pelas outras equipes. |
| 4 | Marcar os 4 `.feature` com `@esqueleto`, sem mudar o runner compartilhado. | Os 110 cenários pendentes derrubavam `mvn test -pl dominio-adm`, bloqueando a regressão obrigatória de `abertura.feature` (Lucas). |
| 5 | Adicionar 2 cenários (edição de estoque) e ampliar 1 (comparação com o período anterior para 30 dias). | Lacunas encontradas no cruzamento com as telas e com a RN1 alterada. |
| 6 | Gravar o relatório como `onda-1-bdd-cucumber-thiago.md`, e não `onda-1-bdd-cucumber.md`. | O nome pedido já era o relatório da Onda 1 de Lucas e Ricardo; sobrescrevê-lo apagaria histórico de auditoria. |
| 7 | Não alterar `wishlist.feature` (Ricardo), que também está pendente. | Pertence a outra equipe; registrado como recomendação no relatório. |

## 5. Verificações executadas (resultados reais)

- Dry-run Cucumber nos 3 módulos de domínio: `BUILD SUCCESS`, com 0 steps indefinidos ou ambíguos.
- Regressão do `dominio-adm` sem `@esqueleto`: 19/19 cenários de `abertura.feature` aprovados.
- Execução completa: 110 `PendingException` de Thiago (esperado), 82/82 em `comunidade` e 31/42 em `loja` (11 pendentes da Wishlist, anteriores a esta onda).
- 0 arquivos alterados em `src/main` e 0 ocorrências de `Observer` em `tcghub/dominio-adm/src`.

## 6. Pontos que dependem do integrante

- Confirmar ou trocar o padrão `Strategy` antes da Etapa 3 da `T1`.
- Enviar a linguagem onipresente e o `.cml` definitivos para os espaços reservados.
- Revisar e commitar as alterações. A IA **não fez commit nem push**.
