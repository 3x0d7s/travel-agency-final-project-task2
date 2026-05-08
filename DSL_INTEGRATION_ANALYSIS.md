# DSL Integration Analysis for Travel Agency

## Scope

This worktree introduces `business-logic-dsl` into the Travel Agency project to support side-by-side evaluation of:

- traditional imperative business logic (existing Java service conditions),
- declarative DSL-based policy handling (external `.dsl` rules + action methods).

## What Was Integrated

### 1) DSL runtime wiring

- Added dependency: `dev.kyut:business-logic-dsl:1.0-SNAPSHOT` in `pom.xml`.
- Added Spring import bridge:
  - `com.epam.finaltask.dsl.DslEngineConfiguration`
- Added DSL lifecycle and operations:
  - `DslLifecycleService` (load/replace rules, status snapshot)
  - `DslRulesBootstrap` (startup loading)
  - `DslManagementController` (`/internal/dsl/status`, `/internal/dsl/reload`)
  - `DslRuleExecutionAspect` (execution timing/logging)

### 2) Rule source

- Added classpath rule file:
  - `src/main/resources/rules/travel-rules.dsl`
- Added configuration:
  - `travel.dsl.enabled`
  - `travel.dsl.rules-path`
  - `travel.dsl.execution-logging.enabled`

### 3) Business event bridge (imperative -> DSL)

The imperative services still execute the core business workflow, and now publish domain events after successful state changes:

- `VoucherServiceImpl`
  - publishes `VoucherOrderedEvent` from `order(...)`
  - publishes `VoucherStatusChangedEvent` from `changeStatus(...)`
- `UserServiceImpl`
  - publishes `UserAccountStatusChangedEvent` from `changeAccountStatus(...)`

These events are consumed by `DslEventListener` (`@TransactionalEventListener(AFTER_COMMIT)`) and transformed into `RuleContext` for `RuleEngine.execute(...)`.

### 4) Security hardening for operations endpoint

- `SecurityConfig` now restricts `"/internal/dsl/**"` to `ROLE_ADMIN`.

## Imperative vs Declarative Comparison

## Imperative approach (existing project baseline)

Rules are implemented in Java methods with `if/else`, exceptions, and manual flow orchestration in service classes.

### Strengths

- Strong compile-time checks.
- Easy local debugging in IDE.
- Simple to reason about for single method flows.

### Weaknesses

- Rule changes require Java edits, rebuild, and redeploy.
- Policy and orchestration are tightly coupled inside services.
- Similar rule patterns repeat across methods and classes.

## Declarative DSL approach (integrated)

Rules are represented in `travel-rules.dsl` and interpreted by a rule engine, while actions are mapped to Spring beans (`RuleActions`).

### Strengths

- Rule updates are centralized in one DSL file.
- Operational reload is available via `/internal/dsl/reload`.
- Business analysts/maintainers can modify conditions without changing service code.

### Weaknesses / limits in current DSL grammar

- Condition grammar is intentionally minimal and does not support full logical expression syntax.
- Complex predicates should be precomputed in Java and exposed as context flags.
- Poorly governed rule changes can affect runtime behavior globally.

## Modifiability Impact Assessment

Expected impact on software modifiability is positive when policy churn is high.

### Improvements

- **Lower change surface for policy tweaks**: update `.dsl` rules instead of multiple services.
- **Faster iteration**: reload rules without full app rebuild.
- **Better separation of concerns**: service methods handle transactions/data; rules handle policy decisions and notifications.

### Trade-offs

- **Governance cost**: rules need review/versioning discipline.
- **Observability requirement**: rule execution logs/metrics become mandatory.
- **Dual-source risk**: imperative and DSL logic can drift if ownership is unclear.

## Suggested Experimental Design for Your Thesis/Research Goal

To compare imperative vs DSL objectively:

1. Choose 3-5 policy change scenarios (for example: high-value voucher threshold, status transition policy, refund policy notifications).
2. Measure for each scenario:
   - number of files changed,
   - lines changed,
   - time to implement,
   - tests affected.
3. Implement once in imperative code path and once in DSL rule file.
4. Compare defect rate and review effort.
5. Repeat for both simple and medium-complex policy changes.

This integration now provides the baseline needed for that comparative study.
