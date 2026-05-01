# Project (Second Part) – QSOFT

## 2 Description
This chapter describes the business and academic contexts for the second part of the QSOFT project.

### 2.1 Business context
A software engineering company is developing a new project, P. The T1 team has been
analysing an existing project, P1, to determine whether it can be repurposed for a small
part of P. However, P is expected to have a much broader scope and include several additional functionalities that will form the core of the application. This analysis is still
in progress. Meanwhile, the T2 team has been tasked with evaluating an alternative
option: the P2 project. Both T1 and T2 have received a set of important features (SF) for
the P project, although these sets are not identical.

P2 is the initial JHipster (see JHipster JDL example in Figure 2.1) monolithic application that includes both backend and frontend code. It serves merely as a starting
point and will be customised according to specific requirements before being deployed
to production, should a favourable decision be made to adopt it. The team is required to
evaluate the application with respect to the following quality attributes:
- Accessibility,
- Visual compatibility,
- Performance,
- Security,
as outlined in detail in Section 3.1.

### 2.1.1 Goal Question Metric approach
The measurements must be goal-oriented, following the Goal Question Metric (GQM)
approach. Each goal to be achieved is associated with a set of questions that guide
the identification and selection of the most appropriate metrics. Key metrics and the
corresponding tools for collecting the required measurements must be identified. All
thresholds should be clearly presented and justified.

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

### 2.2.3 ARIA
The WAI-ARIA specification [7] is part of the Accessible Rich Internet Applications
Suite. This suite comprises several web standards and "defines a way to make Web
content and Web applications more accessible to people with disabilities" [12].

Each team member must modify the project to introduce a specific situation in
which ARIA can enhance accessibility by applying appropriate semantics to a selected
element. The modification must be implemented within the React, Vue, or Angular component, depending on the frontend framework chosen during the application’s generation. The alteration must not compromise the existing tests or the overall functionality
of the application.

The individual report must include a detailed explanation of the implemented ARIA
feature, demonstrating how it improves accessibility by adding semantic meaning to the
selected element.

### 2.2.4 Accessibility statement
In addition to the measurement plan, the team must publish a provisional accessibility
statement. This statement will later be presented to others, as the organisation aims to
comply with mandatory accessibility requirements.

The accessibility statement must follow the Decree-Law No. 83/2018 of 19 October 2018,
which transposes Directive (EU) 2016/2102 of the European Parliament and of the Council on the accessibility of websites and mobile applications.

However, instead of producing a single accessibility statement, students must generate an accessibility statement specific to their domain. For example, if student A is responsible for the Books domain, there must be a corresponding accessibility statement
available at http://[appEndpoint]/books/acessibilidade, and a similar statement
for each of the remaining N −1 domains, where N represents the total number of group
members

## 3 More details
This chapter provides additional details on the key aspects intended to guide the application analysis under individual responsibility, mainly, and proposes a structured working
process.

### 3.1 Key concerns
This chapter provides additional details on the key aspects intended to guide the application analysis under individual responsibility, mainly, and proposes a structured working
process.

#### 3.1.1 Accessibility
The system must be accessible and easy to use for people with disabilities. Its compliance should preferably be verified using automated auditing tools to assess whether the relevant accessibility standards are met. Particular attention should be given to the Web Content Accessibility Guidelines (WCAG) 2.2, and the level of conformance must be evaluated or estimated accordingly

For the accessibility evaluation, the team must assign to each member a specific page
to assess, such as the list, view, edit, create, or delete page. For example, if student A
evaluates the books list page, student B may not evaluate the authors list page but may
instead assess the authors edit page. If the delete page is not available, one of the group
elements can analyse the login page.

#### 3.1.2 Visual compatibility
Visual elements should be displayed consistently across different browsers. The options
considered must be justified and aligned with the target audience and the project’s business objectives. One or more visual testing tools must be employed for this purpose.
The team must define the testing conditions, such as the devices to be used, and each
member must test two specific web pages to identify any significant visual discrepancies
across browsers. Metrics related to these aspects must be presented and discussed in the
reports.

#### 3.1.3 Performance
An integrative approach to performance is required, focusing on user experience and
guided by the Response, Animation, Idle, and Load (RAIL) model [9, 8], which is inherently reflected in the Core Web Vitals [13]. Each team member must evaluate one screen or page from their section of the project against these key metrics, which assess user
experience in terms of specific performance characteristics.
As the application is not deployed and real data is unavailable, use laboratory data.
Define the network and device conditions for the testing environment (lab environment)
and perform measurements under those conditions to obtain lab data. The individual
report must describe the lab environment in sufficient detail to allow replication. For
example, the network, device, and type and sequence of user interactions performed
during the evaluation may influence the results

#### 3.1.4 Security
The security concern covers two distinct parts discussed in separate sections. They target complementary layers of the application’s attack surface. Section 3.1.4 is related to
risks (injection, broken access control, insecure design, among others) that threaten any
web application. Sections 3.1.4 and 3.1.4 are related to the technology stack.

All deliverables must be included in the repository. The findings shall be interpreted
and reported according to the GQM plan.

Note: Some tools and tasks will not be covered in dedicated classes. It will be up to
the team to investigate the topic independently. Research and find credible, authoritative sources to guide the work. Use peer-reviewed articles, industry white papers, and reputable technical documentation to support your analysis and decisions.

##### OWASP Top Ten
An authenticated security check using an appropriate penetration testing tool is mandatory, regardless of whether the test is fully automated or not. The presence of vulnerabilities related to the Open Worldwide Application Security Project (OWASP) Top Ten
2025 Release Candidate risks [4] must be evaluated.

Each team member must analyse one distinct OWASP Top Ten: 2025 RC1 web application security risk and map it to Common Weakness Enumerations. Two weaknesses
must be explained with a discussion of possible consequences. The existence of potential mitigations must be verified in the application manually or using a tool.

The work developed for this part must not serve for the tasks of the other sections.

##### Supply chain problems
To complete the security assessment of the generated application, a focused audit of the
client-side dependency chain must be conducted. The objective is to identify high-risk packages, understand their impact, and propose appropriate remediation.

Retire.js [5], or an alternative, shall be used to produce a CycloneDX [2] inventory of
every JavaScript/TypeScript component consumed by the application (retire –outputformat
cyclonedx –exitwith 0 –outputpath retire-report.cdx.json — executed without restricting the scan scope). The Software Bill of Materials (SBOM) establishes the
official record of the components included in the bundle and is required for downstream
tooling and compliance verification. The report only records each component and its
exact version; it is therefore necessary to verify whether each version is outdated.

An SBOM is essential for detecting software supply chain smells, as it provides transparency by listing all components, including transitive dependencies (dependencies of
dependencies). One such smell involves the use of deprecated packages [10], which lack
maintenance and may introduce security vulnerabilities.

Each student must analyse one component listed in the SBOM (see retire-report.
cdx.json):
1. Record the package URL (purl) and version from the corresponding SBOM entry.
2. Verify whether that version represents the most recent release, regardless of its
deprecation status.

##### Vulnerabilities scanners
Vulnerabilities must be cross-checked using two independent scanners. Software Composition Analysis (SCA) tools, such as OSV-Scanner and npm audit, scan a project’s dependencies for known vulnerabilities in third-party components.

1. OSV-Scanner on the lockfile (osv-scanner--lockfile=package-lock.json --format=json>osv-report.json) to detect open-source dependency vulnerabilities [3].
2. npm advisory scan (npm audit –json > npm-audit-report.json) [1].

Each student must select one dependency flagged in OSV and the same dependency
flagged in npm audit, if available, or an alternative if necessary. For the chosen package, the associated Common Vulnerabilities and Exposures (CVE) or GitHub Security Advisory (GHSA) identifiers, exploit impact, and the existence of fixed versions must
be documented. Coordination within the group is required to avoid duplication; no two
students may analyse the same package/version pair.
Running both OSV-Scanner and npm audit ensures broader coverage, as each tool relies on distinct advisory feeds and heuristics. OSV aggregates records published under
the Open Source Vulnerability schema (including ecosystem-specific sources) and resolves them against the exact versions appearing in the lockfile, making it particularly
effective for identifying normalised transitive vulnerabilities.
In contrast, npm audit relies on npm’s proprietary advisories and incorporates npmspecific vulnerability metadata such as ecosystem scoring and remediation guidance.
Using both tools minimises the risk of missing issues that one ecosystem has published
but the other has not yet synchronised.
The npm audit process relies on the npm Advisory Database curated by GitHub Security Lab. Many entries share matching GHSAs and are periodically exported to OSV;
however, synchronisation between the two sources is not immediate. Consequently,
overlapping results are expected.
When both tools report the same upstream record – e.g., a GHSA also published in
OSV – the duplicated package/version vulnerability should be treated as corroboration
rather than redundancy. Such findings must be reconciled by matching the identifiers
(CVE, GHSA, OSV IDs) and recording that the risk was independently confirmed. If a finding appears in only one report, this must also be noted, as the discrepancy may indicate a coverage gap or a delay in data synchronisation, warranting manual verification
before dismissal.

### 3.2 Suggested process
Table summarises the main points of some tasks that must be performed.

| Key Concern      | Task Requirement (One per Student)                                         | Source        |
|------------------|----------------------------------------------------------------------------|---------------|
| Accessibility    | Modify one component to implement a specific ARIA feature.                  | Sec. 2.2.3    |
| Accessibility    | Assess one specific page type (e.g., list, view, edit, create).             | Sec. 3.1.1    |
| Accessibility    | Generate an accessibility statement for one domain.                         | Sec. 2.2.4    |
| Visual Comp.     | Test two specific web pages for visual discrepancies.                       | Sec. 3.1.2    |
| Performance      | Evaluate one screen or page against key metrics (RAIL model).               | Sec. 3.1.3    |
| Security         | Analyze one distinct OWASP Top Ten risk.                                    | Sec. 3.1.4    |
| Security         | Analyze one component from the ‘retire-report.cdx.json’ SBOM.               | Sec. 3.1.4    |
| Security         | Select and analyze one dependency flagged by both OSV and npm audit.        | Sec. 3.1.4    |

The following proposed process comprises several activities to be performed by the
team. These activities may be carried out either in parallel or sequentially, for instance,
one per week. The team should organise and distribute the work as deemed appropriate,
but without work repetitions

#### Activity 1:
– Use JHipster to generate an application that closely resembles the one evaluated in the first part of the project, while complying with the requirements
stated in Section 2.2.1. All changes must be detailed and justified.
– In parallel, perform a temporary task distribution among all group members and record it in the global report within the group repository using
an appropriate commit message. Create corresponding issues in the group
repository (later, reference the issues in the respective commit messages).
Give particular attention to tasks that must be distributed evenly among all team members, such as:
∗ Preparation of the group and individual report templates;
∗ Find how to publish the accessibility statements, ensuring their visibility within the application;
∗ Generation of the security reports mentioned in Section 3.1.4, ensuring
that every member is able to use all relevant tools.
– Specify the Set of Features (SF), as indicated in Section 2.1.
– Define the conditions for the visual compatibility tests, and ensure that each
member evaluates the designated pages according to these conditions.
– Draft a provisional Measurement Plan (MP) using the Goal Question Metric
(GQM) approach, explicitly indicating how each measurement will be used
to address the corresponding questions.

 #### Activity 2:
– Performance: Agree on the specific components or pages to be analysed
by each team member, and document both the procedures and the results,
including a detailed analysis.
– Update the Measurement Plan (MP) accordingly.

#### Activity 3:
– Accessibility: Each team member should focus on a distinct part of the
application. Check ARIA requirements as well. Each team member must
also define an accessibility statement for the application domain under their
analysis.
– Update the Measurement Plan (MP) accordingly.

#### Activity 4:
– Security: Specify the metrics related to security vulnerabilities and risks, as
described in Section 3.1.4, and define how data will be collected using appropriate tools. Perform an authenticated security scan and the other security
tasks.
– Review the Measurement Plan (MP), ensuring that the defined goals exhibit
the key characteristics suggested by the GQM approach, and verify how the
selected metrics will be aggregated to address the corresponding questions.
Update the MP accordingly
– Complete any remaining tasks.
All activities must be thoroughly documented and made visible in the group repository to enable effective monitoring of progress whenever necessary or upon request.
Both the global and individual reports should be updated regularly.
Describe in individual report what under individual responsibility for key concern
(see Section 3.1), informing the goal, the related questions, metrics used and their
values, with partial response to questions. This partial analysis must be used for the
aggregated summary presented in the global report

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

