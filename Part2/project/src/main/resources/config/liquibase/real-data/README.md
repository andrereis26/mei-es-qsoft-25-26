# README – WorkTrack360 Dataset Fictício

## 1. Visão Geral

Este dataset simula um ambiente corporativo de gestão de projetos para a aplicação interna **WorkTrack360** da fictícia empresa **NovaConsult Global**. Ele inclui informações de **projetos, tasks, logs de trabalho, relatórios e comentários de relatório**, com dados coerentes e realistas para fins de teste, desenvolvimento e demonstração.

O dataset foi construído considerando **regras de consistência entre horas estimadas, horas trabalhadas, orçamento e alocação de recursos**.

---

## 2. Tabelas

### 2.1 Project

| Campo                 | Tipo       | Regras / Observações                                  |
| --------------------- | ---------- | ----------------------------------------------------- |
| id                    | Long       | Identificador interno sequencial                      |
| public_id             | String     | Único, padrão `PRJ001` → `PRJ050`                     |
| name                  | String     | Compatível com regex `^[A-Za-z0-9_-]+$`               |
| deadline              | LocalDate  | Entre novembro 2025 e fevereiro 2026                  |
| budget                | BigDecimal | Consistente com `hourly_rate * total_estimated_hours` |
| hourly_rate           | BigDecimal | Taxa por hora do projeto                              |
| total_estimated_hours | BigDecimal | Horas estimadas do projeto                            |
| total_worked_hours    | BigDecimal | ±2–5% de `total_estimated_hours` para realismo        |
| manager_id            | Long       | Alternando entre 1 e 2                                |

**Observações:**

- Cada projeto possui **3 a 5 tasks** relacionadas.
- Os nomes são curtos, alfanuméricos e sem caracteres especiais além de `_` e `-`.
- Orçamento calculado para refletir horas estimadas multiplicadas pelo `hourly_rate`.

---

### 2.2 Task

| Campo                | Tipo       | Regras / Observações                                                  |
| -------------------- | ---------- | --------------------------------------------------------------------- |
| id                   | Long       | Identificador interno sequencial                                      |
| public_id            | String     | Único, padrão `TASK001` → `TASK150`                                   |
| title                | String     | Compatível com regex `^[A-Za-z0-9_-]+$`                               |
| estimated_hours      | BigDecimal | Proporcional ao `totalEstimatedHours` do projeto pai                  |
| total_logged_hours   | BigDecimal | ±15% do `estimated_hours`                                             |
| status               | Enum       | Valores coerentes: `PENDING`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| assigned_employee_id | Long       | Entre 1 e 10, distribuídos entre tasks                                |
| project_id           | Long       | Referência ao projeto pai                                             |

**Observações:**

- Cada projeto tem 3–5 tasks.
- As tasks refletem uma distribuição realista de horas de trabalho.
- Status reflete o progresso da task.

---

### 2.3 WorkLog

| Campo        | Tipo       | Regras / Observações                                          |
| ------------ | ---------- | ------------------------------------------------------------- |
| id           | Long       | Identificador interno sequencial                              |
| public_id    | String     | Único, padrão `WL001` → `WLxxx`                               |
| date         | LocalDate  | Datas entre `2025-11-20` e `2025-11-24`                       |
| hours_worked | BigDecimal | Distribuído proporcionalmente ao `total_logged_hours` da task |
| employee_id  | Long       | Referência ao empregado que realizou o trabalho               |
| task_id      | Long       | Referência à task correspondente                              |

**Observações:**

- Cada task possui múltiplos work logs (1–3 ou mais).
- `hours_worked` somados se aproximam do `total_logged_hours` da task.
- Datas e distribuição de horas simulam dias de trabalho consecutivos.

---

### 2.4 Report

| Campo                 | Tipo       | Regras / Observações                                     |
| --------------------- | ---------- | -------------------------------------------------------- |
| id                    | Long       | Identificador interno sequencial                         |
| public_id             | String     | Único, padrão `RPT001` → `RPT050`                        |
| total_estimated_hours | BigDecimal | Copiado do projeto pai                                   |
| total_worked_hours    | BigDecimal | Copiado do projeto pai, ± 2–5%                           |
| remaining_budget      | BigDecimal | Calculado: `budget - (total_worked_hours * hourly_rate)` |
| over_budget           | Boolean    | `true` se gasto > budget, `false` caso contrário         |
| project_id            | Long       | Referência ao projeto correspondente                     |

**Observações:**

- Cada projeto tem **um relatório** associado.
- Relatórios resumem o progresso e finanças do projeto.

---

### 2.5 ReportComment

| Campo     | Tipo    | Regras / Observações                                |
| --------- | ------- | --------------------------------------------------- |
| id        | Long    | Identificador interno sequencial                    |
| timestamp | Instant | Entre `2025-11-20T00:00:00` e `2025-11-24T23:59:59` |
| text      | String  | Texto curto, fictício, estilo livre                 |
| report_id | Long    | Referência ao report correspondente                 |

**Observações:**

- Cada report tem 1–3 comentários.
- Comentários simulam feedback, observações ou notas de projeto.

---

## 3. Principais Características do Dataset

1. **Consistência interna**:

- `budget`, `hourly_rate`, `total_estimated_hours` e `total_worked_hours` são coerentes.
- Status de tasks e `over_budget` de reports refletem lógica realista.

2. **Distribuição de recursos**:

- Managers alternados entre 1 e 2.
- Employees distribuídos entre tasks (IDs 1–10).

3. **Datas realistas**:

- Projetos com deadlines entre nov/2025 e fev/2026.
- WorkLogs e comentários distribuídos entre `2025-11-20` e `2025-11-24`.

4. **Identificadores únicos**:

- `public_id` consistente e sequencial para Project, Task, WorkLog e Report.

5. **Realismo nos dados de horas**:

- WorkLogs somam aproximadamente o total de horas das tasks.
- Tasks somam aproximadamente as horas do projeto.
- Pequenas variações ±2–5% ou ±15% simulam desvios naturais.

---

## 4. Observações Gerais

- Este dataset é **fictício**, mas segue padrões realistas de gestão de projetos corporativos.
- Pode ser usado para **testes de performance, integração e demonstração** de relatórios de projetos.
- Segue **restrições de integridade referencial** para facilitar importação em bancos SQL ou simulações JPA.
