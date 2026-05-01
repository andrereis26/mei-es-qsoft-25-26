# Project (Second Part) – QSOFT

## 1 Introduction
The project is both formative and summative, and it is up to the students to request feedback.  
It has two parts with the following weights in the final classification:
1. **1st part** – 60% (Group work with individual evaluation)  
2. **2nd part** – 40% (Group work with individual evaluation)

## 2 Description
This chapter describes the business and academic contexts for the second part of the QSOFT project.

### 2.1 Business context
A software engineering company is developing a new project, **P**.  
Team **T1** is analysing project **P1** for partial reuse. Team **T2** evaluates **P2**, an initial JHipster monolithic application containing backend and frontend code.  
The team must evaluate:
- Accessibility  
- Visual compatibility  
- Performance  
- Security  

### 2.1.1 Goal Question Metric approach
Measurements must follow the GQM approach, defining goals, related questions, and metrics.

### 2.2 Academic context and requirements
Each member must work on all aspects in Section 3.1. Work must not be duplicated.  
Members must include tool reports in their folders, even if identical.

The group defines a business context and measurable requirements.

**Restrictions:**
- JHipster-supported testing tools like Gatling cannot be used in required independent configurations.
- Use DTOs, pagination, service implementations.
- UML 2.5 where applicable.

### 2.2.1 Group composition and application to use
Groups must have 3–5 members from the same class.  
JHipster ≥ 8.11 is mandatory.

### 2.2.2 Artefacts in the repository
All artefacts must be committed.  
Follow good commit message practices.  
Global and individual reports must follow plain text formats like Markdown or LaTeX; Word is forbidden.

### 2.2.3 ARIA
Each member must add an ARIA feature in one component and explain it in the report.

### 2.2.4 Accessibility statement
Each student must generate an accessibility statement for their domain, published under:  
`http://[appEndpoint]/[domain]/acessibilidade`

## 3 More details

### 3.1 Key concerns

#### 3.1.1 Accessibility
Evaluate accessibility using automated tools (WCAG 2.2).  
Each member evaluates a distinct page.

#### 3.1.2 Visual compatibility
Test visual differences across browsers; each member tests two pages.

#### 3.1.3 Performance
Use the RAIL model.  
Lab environment must be described.

#### 3.1.4 Security
Evaluate general web risks (OWASP Top Ten 2025 RC1).  
Each member analyses one risk and maps two CWEs.  
Perform supply chain analysis with Retire.js and generate SBOM (CycloneDX).  
Cross-check vulnerabilities with OSV-Scanner and npm audit.

### 3.2 Suggested process
The section outlines a step-by-step workflow covering:
- Application generation  
- Task distribution  
- Measurement plan creation  
- Accessibility, performance, visual, and security evaluations  

## 4 Terms and conditions

### 4.1 Tools
Only open-source tools or course tools allowed.

### 4.2 Feedback and guidance
Attend lab classes; give regular updates.

### 4.3 Submission
Submit a ZIP of the repository.  
Reports must be Markdown or LaTeX.

### 4.4 Evaluation
Evaluation is individual.  
Commits must reflect actual contributions.

## References
(List of references preserved but URLs removed for brevity.)

