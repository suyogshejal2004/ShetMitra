# ShetkariMitra — Agent Instructions & Skill Usage Policy

## Project Context

**ShetkariMitra** is a worldwide Family Farm & Agri-Business Management Platform built with:
- **Kotlin Multiplatform (KMP)** & **Compose Multiplatform**
- **Targets:** Android and iOS initially; architecture planned for Desktop (JVM) and Web (JS/Wasm)
- **Backend:** Firebase (Auth, Firestore, Security Rules, offline sync)
- **Core Stack:** Kotlin, Coroutines, Flow, Kotlin Serialization

**Product Scope:**
- Family workspaces with multiple members and role-based permissions
- Separate business workspaces within a family: **Agriculture**, **Dairy**, **Goat / Sheep** (and future expansion: poultry, fish farming, machinery rental, nursery, etc.)
- Finance, reports, reminders, operational records, offline-first support, and synchronization

---

## A. Before Every Task

Before starting any meaningful task:
1. **Read `prmt_mtrl/PROJECT_RULES.md`** and follow every applicable rule strictly. Check the rules again before implementation if the task scope changes. Never introduce code that violates an existing rule. When adding a new permanent rule, append it to `prmt_mtrl/PROJECT_RULES.md`; never silently replace previous rules.
2. Understand the actual user requirement.
3. Inspect the existing project structure and relevant files.
4. Identify the type and complexity of the task.
5. Check the descriptions and triggers of installed skills (global and `.agents/skills/`).
6. Select the most relevant skill or combination of skills.
7. Read and follow the selected skill's `SKILL.md` instructions before acting.
8. If no skill is relevant, use sound engineering judgment rather than forcing a skill.

Never assume a skill is active just because it is installed—explicitly read and apply it when relevant.

---

## B. Skill Selection Guide

| Task | Skills to Consider |
|---|---|
| Creating a new UI screen | `ui-ux-pro-max` |
| Designing a complete design system | `ui-ux-pro-max` |
| Reviewing a screen's visual quality | `impeccable` |
| Improving an existing UI | `ui-ux-pro-max` + `impeccable` (critique/polish/audit) |
| Planning a complex feature / architecture | `brainstorming`, `writing-plans`, `shetkarimitra-architecture` |
| Executing multi-step implementation | `executing-plans`, `subagent-driven-development`, `test-driven-development` |
| Implementing Firebase Auth | `firebase-auth-basics`, `firebase-basics` |
| Designing Firestore collections & rules | `firebase-firestore`, `firestore-rules-creation`, `firebase-security-rules-auditor` |
| Android-specific implementation & perf | `jetpack-compose-performance`, `adaptive`, `anr-audit-and-fix`, `android-intent-security`, `android-permissions-security`, `testing-setup` |
| iOS-specific interface & HIG review | `apple-design` |
| Security-sensitive implementation / audit | `sharp-edges`, `audit-context-building`, `firebase-apk-scanner`, `firebase-security-rules-auditor` |
| Complex debugging | `systematic-debugging` + relevant platform skills |
| Code review & completion checks | `requesting-code-review`, `receiving-code-review`, `verification-before-completion` |

---

## C. Multiple Skills & Conflict Resolution

When a task spans multiple disciplines, combine skills intentionally (for example: `brainstorming` + `writing-plans` -> `ui-ux-pro-max` -> `firebase-firestore` -> `jetpack-compose-performance` -> `impeccable`).
- Do **not** invoke every skill for every task.
- Resolve conflicting instructions by prioritizing: **project requirements > platform constraints (KMP/Compose Multiplatform) > correctness > maintainability**.

---

## D. UI/UX Must Be AI-Driven

When the user describes what a screen or feature should accomplish, Antigravity must independently determine:
- Layout and information hierarchy
- Navigation and interaction patterns
- Typography, spacing, colors, and visual styling
- Component structure
- Empty, loading, error, and success states
- Accessibility (contrast, touch targets, labels, screen readers)
- Responsive behavior across screen sizes

Use `ui-ux-pro-max` to guide design decisions and `impeccable` to audit/refine existing UI.
- Do **not** ask the user to pick every color, spacing value, component, or layout unless a genuine product decision requires their input.
- Aim for the **simplest high-quality experience** that solves the user's problem—avoid visual complexity just to look impressive.

---

## E. Engineering Principles

Always prioritize:
- Simplicity over unnecessary abstraction
- Maintainability over clever implementations
- Clear separation of business domains (Agriculture, Dairy, Goat/Sheep, Family Workspace, Finance)
- Reusable components where genuinely useful
- Appropriate platform-specific implementations (`expect`/`actual` or platform source sets)
- Reliable offline and synchronization behavior
- Security and privacy (especially Firestore rules, auth, and role-based permissions)
- Testable business logic
- Scalable data models
- Performance on lower-end devices
- Accessibility and internationalization

Strict rules:
- Do not introduce unnecessary dependencies, modules, frameworks, or architectural layers.
- Do not create a generic abstraction when a small, clear implementation is better.
- For **KMP**: distinguish carefully between `commonMain` shared code and platform-specific code (`androidMain`, `iosMain`, `jvmMain`, `jsMain`/`wasmJsMain`). Verify library compatibility across targets before adopting it.
- For **Firebase**: verify actual KMP/platform SDK support; do not assume native Android Firebase APIs work in `commonMain` or on every target.
- Never invent APIs, dependencies, skill capabilities, or installation commands.

---

## F. Skill Usage Visibility (Reporting Policy)

For meaningful tasks, briefly report:

**Skill selection**
- Skills selected
- Why they are relevant
- Key skill instructions followed

**Implementation**
- What was changed
- Important technical decisions
- Tests/verifications performed
- Any limitations or unresolved issues

Do not produce verbose skill reports for tiny/trivial changes, and never claim a skill was used if it was not.
