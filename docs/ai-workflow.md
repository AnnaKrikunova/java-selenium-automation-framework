# AI-assisted test development

Hanna Krykunova owns this portfolio. AI can draft and review work against the repository, public SauceDemo behavior and its documentation. The repository owner reviews substantive changes and publication decisions.

| Activity | AI contribution | Human review |
| --- | --- | --- |
| Requirements analysis | Extract acceptance criteria, ambiguities and risks from the live app and documented scope. | Confirm that each behavior belongs to the intended scope and matches the observed app. |
| Test scenario generation | Propose positive, negative, boundary, transition and end-to-end cases. | Validate expected outcomes, test data and the value of each case. |
| Coverage analysis | Compare requirement IDs to case IDs, methods and run results. | Check the coverage denominator, priorities and differences between implementation and execution. |
| Missing scenario identification | Flag uncovered acceptance criteria, data partitions and transitions. | Decide whether to implement, defer or exclude each gap. |
| Automated test generation | Draft Page Objects, test data, assertions and metadata using existing components. | Inspect actual locators, isolate tests and confirm whether assertions would catch the targeted defect. |
| Code review | Look for weak assertions, duplication, credential exposure and lifecycle errors. | Review the diff and decide which findings require changes. |
| Refactoring | Suggest consolidation and lifecycle or reporting improvements. | Approve substantial behavior changes and verify the affected suites. |
| Failure investigation | Compare the screenshot, URL, exception and browser versions with the expected state. | Reproduce on the relevant browser and classify the failure as product, framework or environment. |
| Documentation updates | Sync requirements, test cases, traceability and run commands. | Verify commands and execution claims against observed output. |

## Review workflow

1. Record the requirement, affected flow and assumptions. Confirm actual behavior in the browser before authoring selectors and expected UI results.
2. Review the proposed tests against the acceptance criteria. Discuss significant changes to existing test behavior with the owner before implementation.
3. Inspect the patch and run affected tests and regression. Verify results against the raw reports and separate verified findings from open assumptions.
4. Have the owner review the final diff, evidence and any residual risk before publication.

Use the public demo accounts and synthetic inputs. Share only context needed for the task. Review evidence for credentials, personal information and sensitive configuration before external sharing.

## AI mistake and correction record

Add an entry when a real error and its correction can be verified. Link the supporting evidence or diff and record the corresponding [AGENTS.md](../AGENTS.md) change where a persistent instruction is warranted.

| Date | AI mistake and impact | Evidence | Correction | AGENTS.md update | Human reviewer and status |
| --- | --- | --- | --- | --- | --- |
| 2026-12-13 | The initial image check evaluated visibility before the asset finished loading, causing INV-002 to fail in both browsers. | The initial Surefire reports recorded the failures. The Chrome screenshot showed loaded images shortly afterward, and a live DOM probe observed zero-width images before load completion. | Wait for the image load to finish, then check visibility and natural width. | Added an image readiness rule under WebDriver, locators and synchronization. | Owner review pending. |
