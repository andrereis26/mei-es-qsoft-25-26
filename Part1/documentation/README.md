# Project (First Part) – QSOFT

# 1. Description

This chapter describes the business and academic contexts for the first part of the QSOFT project.

---

## 1.1 Business context

A team from a software engineering company has been assigned a new project.  
It is possible that a previously developed project could be useful and reused.  
However, important documentation is missing, including details on how its quality was assessed.

Swagger documentation might not mirror the real payload structure and constraints.  
Therefore, the old project will be analyzed according to current requirements.

Key aspects identified to guide the decision:

- Functional correctness  
- Maintainability  
- Performance  
- Security vulnerabilities and weaknesses  
- Architectural compliance with previous design decisions  

---

### 1.1.1 Goal Question Metric approach

Measurements must be **goal-oriented**, following the **GQM (Goal Question Metric)** approach.  
Each goal is associated with guiding questions and metrics. Thresholds must be defined and justified.

**Provisional Goal:**

> Analyze the [Java application under study] for the purpose of deciding on its potential for reuse in a new project, with respect to its functional correctness, maintainability, performance, security, and architectural compliance, from the viewpoint of the development team, in the context of meeting the company’s current quality requirements and business needs.

**Proposed Questions:**

1. To what extent do existing automated tests and new manual test results provide sufficient confidence in functional correctness?  
2. How many violations of identified architectural rules (e.g., illegal layer access, cyclic dependencies) are detected by the fitness functions?  
3. What is the number and severity of known vulnerabilities in dependencies, and what is the estimated effort to remediate them?  
4. What percentage of public API endpoints enforce input validation, and how many critical weaknesses exist?  
5. What is the quantity and type of test smells present, and do they exceed thresholds for acceptable maintainability?  
6. What are the measured values for key maintainability metrics, and how do they compare to standard thresholds?  
7. How does the system perform under typical user load?  
8. What is the maximum load before degradation occurs?  
9. Does the system maintain consistent performance over time?

Groups must refine these goals and questions, adding/removing as needed, and identify tools and metrics.

---

## 1.2 Academic context and requirements

The GQM approach relates to business requirements. Academic tasks (like manual metric calculations) serve to ensure understanding and provide evidence for business-related conclusions.

### 1.2.1 Group composition and application to use

- Groups: 3–5 members from the same PL class (approved by teacher).
- Application: Java project.
- Ensure the app builds and runs; justify modifications.
- Do not simplify functionality.
- Each member must handle tasks from section 3.1.
- Code may contain misleading names or inconsistent conventions.

---

### 1.2.2 Artefacts in the repository

Each group works in a dedicated repository.  
Consistency and proper naming conventions are valued.

Requirements:
- All artefacts must be committed.
- Follow good commit message practices ([1]).
- Reports and tool scripts must be included.
- Images must reference tool reports.

**Reports:**
- **Global report:** Group-wide summary (answers GQM questions, conclusions).
- **Individual report:** Detailed logbook per student (raw data, step-by-step analysis).

Reports must be plain text (Markdown or LaTeX).  
**DOCX is forbidden.**  
The repository must show all individual contributions.  
If Overleaf is used, commits must reflect all edits.

---

### 1.2.3 Testing schools

Each student identifies whether **Classic/Detroit** or **London/mockist** approaches are used.

Requirements:
- Implement two tests illustrating the difference between both schools.
- Ensure tests don’t overlap among members.

---

# 2. More details

This chapter provides further detail on the main evaluation points and the suggested process.

---

## 2.1 Key concerns

Each member focuses on different metrics for their analysis.

### 2.1.1 Functional correctness

Functional correctness measures how well software behaves as specified.

- Ensure tests cover various inputs and paths.
- Manual API tests must complement automated ones.
- **Test Plan** must specify:
  - Features tested
  - Pass/fail criteria
  - Results and traceability matrix

Generative AI may help **draft** test cases, but:
- Prompts must be shared with the teacher.
- Include them in reports.
- Document critical analysis and modifications.

---

### 2.1.2 Maintainability

Evaluate both production and test code.

**Production code:**
- Measure coupling, size, and complexity.
- Each student manually computes:
  - Cyclomatic complexity (3 methods)
  - Instability (1 class)
- Compare manual and tool-based results.

**Test code:**
- Analyze test smells using tools.

---

### 2.1.3 Performance

Define performance requirements and test 2 HTTP operations (GET + POST/PUT).  
Use **two different tools** (e.g., JMeter, k6).  
Justify ramp-up patterns and use CSV datasets.

---

### 2.1.4 Security

Assess:
- Vulnerabilities and severity
- Effort to remediate
- Input validation metrics

Each member analyzes **two distinct dependencies**.

---

### 2.1.5 Architectural compliance

Implement **fitness functions** (as Java unit tests) for:
- Package/class dependency
- Containment
- Inheritance
- Annotations
- Layering
- Cycles

Each student implements two distinct functions.

---

## 2.2 Suggested process

The process consists of **five main activities**:

### Activity 1
- Define fictional project requirements.
- Identify architectural styles/rules (e.g., UML diagrams).
- Assign roles per concern.
- Create issues in repository.
- Set commit message conventions.
- Define test plan and traceability matrix.
- Create a provisional GQM-based **Measurement Plan (MP)**.

### Activity 2
- Describe architectural rules visually (see [ArchUnit use cases](https://www.archunit.org/use-cases)).
- Implement fitness functions.
- Assess tests and develop manual tests.
- Identify testing schools and implement comparison tests.
- Review and refine GQM and metrics.

### Activity 3
- Define and execute performance test scenarios.
- Use two tools; justify choice.
- Update Measurement Plan.

### Activity 4
- Specify maintainability and security metrics.
- Collect data with tools.
- Evaluate test code maintainability.
- Update Measurement Plan.

### Activity 5
- Consolidate all metrics and findings.
- Produce final group conclusions.
- Review all artefacts for consistency.

All activities must be traceable in the repository.
